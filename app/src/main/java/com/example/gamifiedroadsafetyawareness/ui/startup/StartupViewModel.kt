package com.example.gamifiedroadsafetyawareness.ui.startup

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamifiedroadsafetyawareness.audit.AuditManager
import com.example.gamifiedroadsafetyawareness.auth.AuthManager
import com.example.gamifiedroadsafetyawareness.auth.LoginResult
import com.example.gamifiedroadsafetyawareness.auth.Permission
import com.example.gamifiedroadsafetyawareness.auth.UserRole
import com.example.gamifiedroadsafetyawareness.firebase.FirebaseInitializer
import com.example.gamifiedroadsafetyawareness.firebase.FirebaseSyncManager
import com.example.gamifiedroadsafetyawareness.model.GamificationConstants
import com.example.gamifiedroadsafetyawareness.model.LanguageManager
import com.example.gamifiedroadsafetyawareness.model.XpManager
import com.example.gamifiedroadsafetyawareness.model.db.AppDatabase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Real initialization stages reflected on the RoadSafe AI loading screen.
 */
enum class StartupStage(val progress: Float, val defaultMessage: String) {
    INITIALIZING(0.20f, "Initializing RoadSafe AI..."),
    PREPARING_RESOURCES(0.50f, "Preparing application resources..."),
    CHECKING_ACCOUNT(0.80f, "Checking your account..."),
    PREPARING_DASHBOARD(1.0f, "Preparing your dashboard...")
}

/**
 * Strongly typed navigation destinations resolved during startup.
 */
sealed class StartupDestination {
    data object Login : StartupDestination()

    data class UserDashboard(
        val username: String,
        val displayName: String,
        val permissions: Set<Permission>
    ) : StartupDestination()

    data class AdminDashboard(
        val username: String,
        val displayName: String,
        val role: UserRole,
        val permissions: Set<Permission>
    ) : StartupDestination()
}

/**
 * Core app services initialized off the main thread during startup.
 */
data class StartupServices(
    val authManager: AuthManager,
    val auditManager: AuditManager,
    val xpManager: XpManager,
    val languageManager: LanguageManager,
    val initialLanguage: String
)

/**
 * Lifecycle-aware startup state exposed to the SplashScreen and root navigation host.
 */
sealed class StartupUiState {
    data class Loading(
        val stage: StartupStage,
        val isOffline: Boolean = false
    ) : StartupUiState()

    data class Ready(
        val destination: StartupDestination,
        val services: StartupServices? = null,
        val isOffline: Boolean = false
    ) : StartupUiState()

    data class Error(
        val title: String,
        val message: String
    ) : StartupUiState()
}

/**
 * Abstraction over startup operations so initialization, error recovery, and
 * role-based routing can be verified both in production and in pure unit tests.
 */
interface StartupGateway {
    fun isNetworkConnected(): Boolean
    suspend fun initializeCoreResources(): StartupServices?
    suspend fun initializeDatabase(): Unit
    suspend fun initializeCloudServices(): Unit
    suspend fun getSavedSession(): LoginResult?
    fun getLoggedInUsername(): String?
    suspend fun fetchCloudRole(username: String): FirebaseSyncManager.RoleFetchResult
    fun resolvePermissions(username: String, role: UserRole): Set<Permission>
    fun updateCachedRole(username: String, role: UserRole)
}

/**
 * Coordinates sequential, offline-first initialization without blocking the UI thread
 * or enforcing artificial loading delays.
 */
class StartupCoordinator(
    private val gateway: StartupGateway,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val cloudRoleTimeoutMs: Long = 1200L
) {
    suspend fun executeStartup(
        onStageChanged: (StartupStage, Boolean) -> Unit
    ): StartupUiState {
        val isOnline = try {
            withContext(ioDispatcher) { gateway.isNetworkConnected() }
        } catch (_: Exception) {
            false
        }

        // 1. Core resources & preferences
        onStageChanged(StartupStage.INITIALIZING, !isOnline)
        val services = try {
            withContext(ioDispatcher) { gateway.initializeCoreResources() }
        } catch (e: Exception) {
            return StartupUiState.Error(
                title = "Startup Interrupted",
                message = e.localizedMessage ?: "Unable to initialize RoadSafe AI resources."
            )
        }

        // 2. Local Room database & optional cloud listeners
        onStageChanged(StartupStage.PREPARING_RESOURCES, !isOnline)
        try {
            withContext(ioDispatcher) { gateway.initializeDatabase() }
        } catch (e: Exception) {
            return StartupUiState.Error(
                title = "Database Unavailable",
                message = "Unable to prepare local training storage. Please tap Retry."
            )
        }

        // Optional Firebase setup must never block or fail startup
        try {
            withContext(ioDispatcher) { gateway.initializeCloudServices() }
        } catch (_: Exception) {
            // Offline-first fallback continues seamlessly
        }

        // 3. Authentication session & role verification
        onStageChanged(StartupStage.CHECKING_ACCOUNT, !isOnline)
        val savedSession = try {
            withContext(ioDispatcher) { gateway.getSavedSession() }
        } catch (e: Exception) {
            return StartupUiState.Error(
                title = "Account Check Failed",
                message = "Could not verify saved session. Please retry."
            )
        }

        val destination = when (savedSession) {
            is LoginResult.Success -> {
                val username = gateway.getLoggedInUsername().orEmpty()
                var effectiveRole = savedSession.role
                var effectivePermissions = savedSession.permissions

                if (isOnline && username.isNotBlank()) {
                    val cloudResult = withTimeoutOrNull(cloudRoleTimeoutMs) {
                        withContext(ioDispatcher) { gateway.fetchCloudRole(username) }
                    }
                    if (cloudResult is FirebaseSyncManager.RoleFetchResult.Success) {
                        effectiveRole = cloudResult.role
                        effectivePermissions = gateway.resolvePermissions(username, effectiveRole)
                        withContext(ioDispatcher) {
                            gateway.updateCachedRole(username, effectiveRole)
                        }
                    }
                }

                when (effectiveRole) {
                    UserRole.ADMIN, UserRole.SUPER_ADMIN -> StartupDestination.AdminDashboard(
                        username = username,
                        displayName = savedSession.displayName,
                        role = effectiveRole,
                        permissions = effectivePermissions
                    )
                    UserRole.USER -> StartupDestination.UserDashboard(
                        username = username,
                        displayName = savedSession.displayName,
                        permissions = effectivePermissions
                    )
                }
            }
            else -> StartupDestination.Login
        }

        // 4. Destination prepared — navigate immediately with zero artificial delay
        onStageChanged(StartupStage.PREPARING_DASHBOARD, !isOnline)
        return StartupUiState.Ready(
            destination = destination,
            services = services,
            isOffline = !isOnline
        )
    }
}

private class AndroidStartupGateway(private val appContext: Context) : StartupGateway {
    private val tag = "RoadSafeStartup"

    @Volatile
    private var authManager: AuthManager? = null

    override fun isNetworkConnected(): Boolean {
        return try {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (e: Exception) {
            Log.w(tag, "Network check fallback: ${e.message}")
            false
        }
    }

    override suspend fun initializeCoreResources(): StartupServices {
        FirebaseInitializer.ensureInitialized(appContext)
        GamificationConstants.init(appContext)
        val languageManager = LanguageManager(appContext)
        val initialLanguage = languageManager.getLanguage()
        val auth = AuthManager(appContext).also { authManager = it }
        val audit = AuditManager(appContext)
        val xp = XpManager(appContext)
        return StartupServices(
            authManager = auth,
            auditManager = audit,
            xpManager = xp,
            languageManager = languageManager,
            initialLanguage = initialLanguage
        )
    }

    override suspend fun initializeDatabase() {
        val db = AppDatabase.getInstance(appContext)
        db.openHelper.writableDatabase
    }

    override suspend fun initializeCloudServices() {
        try {
            FirebaseInitializer.ensureInitialized(appContext)
            FirebaseSyncManager.getInstance().listenToModuleSettings()
        } catch (e: Exception) {
            Log.w(tag, "Firebase cloud listener skipped during startup: ${e.message}")
        }
    }

    override suspend fun getSavedSession(): LoginResult? {
        val auth = authManager ?: AuthManager(appContext).also { authManager = it }
        return auth.getSavedSession()
    }

    override fun getLoggedInUsername(): String? = authManager?.getLoggedInUsername()

    override suspend fun fetchCloudRole(username: String): FirebaseSyncManager.RoleFetchResult {
        return try {
            FirebaseSyncManager.getInstance().fetchUserRoleDetailed(username)
        } catch (e: Exception) {
            FirebaseSyncManager.RoleFetchResult.NetworkFailure(e.message ?: "Firebase unavailable")
        }
    }

    override fun resolvePermissions(username: String, role: UserRole): Set<Permission> {
        val auth = authManager ?: AuthManager(appContext).also { authManager = it }
        return auth.getUserPermissions(username, role)
    }

    override fun updateCachedRole(username: String, role: UserRole) {
        authManager?.updateCachedRole(username, role)
    }
}

/**
 * ViewModel managing cold-start initialization, persistent login verification,
 * error handling, and single-shot navigation state for ROADSAFE AI.
 */
class StartupViewModel(application: Application) : AndroidViewModel(application) {

    private val coordinator = StartupCoordinator(
        gateway = AndroidStartupGateway(application.applicationContext)
    )

    private val _uiState = MutableStateFlow<StartupUiState>(
        StartupUiState.Loading(StartupStage.INITIALIZING)
    )
    val uiState: StateFlow<StartupUiState> = _uiState.asStateFlow()

    @Volatile
    private var initializationStarted = false

    init {
        startInitialization()
    }

    fun startInitialization() {
        if (initializationStarted) return
        initializationStarted = true
        runStartupPipeline()
    }

    fun retryInitialization() {
        if (_uiState.value is StartupUiState.Ready) return
        runStartupPipeline()
    }

    private fun runStartupPipeline() {
        viewModelScope.launch {
            _uiState.value = StartupUiState.Loading(StartupStage.INITIALIZING)
            val finalState = coordinator.executeStartup { stage, isOffline ->
                _uiState.value = StartupUiState.Loading(stage = stage, isOffline = isOffline)
            }
            _uiState.value = finalState
        }
    }
}
