package com.example.gamifiedroadsafetyawareness.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import com.example.gamifiedroadsafetyawareness.ui.components.AppNavigationDrawer
import com.example.gamifiedroadsafetyawareness.ui.components.AppTopBar
import com.example.gamifiedroadsafetyawareness.ui.components.FocusTopBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamifiedroadsafetyawareness.audit.ActionType
import com.example.gamifiedroadsafetyawareness.audit.AuditManager
import com.example.gamifiedroadsafetyawareness.audit.Module
import com.example.gamifiedroadsafetyawareness.audit.RiskLevel
import com.example.gamifiedroadsafetyawareness.auth.AuthManager
import com.example.gamifiedroadsafetyawareness.auth.Permission
import com.example.gamifiedroadsafetyawareness.auth.RolePermissions
import com.example.gamifiedroadsafetyawareness.auth.UserRole
import com.example.gamifiedroadsafetyawareness.model.DecisionOption
import com.example.gamifiedroadsafetyawareness.model.LearningModule
import com.example.gamifiedroadsafetyawareness.model.MockData
import com.example.gamifiedroadsafetyawareness.model.UserAccount
import com.example.gamifiedroadsafetyawareness.model.XpManager
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import com.example.gamifiedroadsafetyawareness.ui.screens.AccessDeniedScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AdminAnswerReviewScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AdminDashboardScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AuditDashboardScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AnalyticsScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AssessmentScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.DashboardScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.FeedbackScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.LoginScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.MyProgressScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.ProfileScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.IdVerificationScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AdminIdVerificationScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.IdOwnerProfile
import com.example.gamifiedroadsafetyawareness.idverification.IdVerificationRepository
import com.example.gamifiedroadsafetyawareness.idverification.VerificationStatus
import com.example.gamifiedroadsafetyawareness.auth.FirebaseIdentity
import com.example.gamifiedroadsafetyawareness.ui.screens.rememberFirebaseUsername
import com.example.gamifiedroadsafetyawareness.ui.screens.QuizScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.SignUpScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.SimulationScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AdminModuleManagementScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AdminReportsScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AccountSecurityScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AdminUserManagementScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AiTutorScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.ModuleReviewScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.LearningHistoryScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.ModuleSummaryScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AdminModuleAnalyticsScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AdminQuizAttemptsScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AdminManagementScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AdminQuestionManagementScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AdminSimulationManagementScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AdminAiActivityScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AdminSystemSettingsScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.SuperAdminSecurityScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.SettingsScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.CloudMonitoringScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.KnowledgeLevelScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AdminKnowledgeLevelScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.RoadSafeSplashScreen
import com.example.gamifiedroadsafetyawareness.ui.startup.StartupDestination
import com.example.gamifiedroadsafetyawareness.ui.startup.StartupUiState
import com.example.gamifiedroadsafetyawareness.ui.startup.StartupViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gamifiedroadsafetyawareness.model.db.QuizAttemptEntity
import com.example.gamifiedroadsafetyawareness.model.LanguageManager
import com.example.gamifiedroadsafetyawareness.security.ScreenCaptureProtectionEffect
import com.example.gamifiedroadsafetyawareness.security.ScreenCaptureProtectionManager
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.School
import com.example.gamifiedroadsafetyawareness.ui.theme.NavyPrimary
import com.example.gamifiedroadsafetyawareness.ui.theme.PoliceBlue
import com.example.gamifiedroadsafetyawareness.ui.theme.BadgeGold
import com.example.gamifiedroadsafetyawareness.ui.theme.PureWhite

sealed class Screen(
    val route: String,
    val title: String,
    val getIcon: @Composable () -> ImageVector,
    val requiredPermission: Permission
) {
    object Login : Screen("login", "Login", { Icons.Rounded.Person }, Permission.VIEW_DASHBOARD)
    object SignUp : Screen("signup", "Sign Up", { Icons.Rounded.Person }, Permission.VIEW_DASHBOARD)
    object Dashboard : Screen("dashboard", "Home", { Icons.Rounded.Home }, Permission.VIEW_DASHBOARD)
    object Simulation : Screen("simulation", "Simulation", { Icons.Rounded.Psychology }, Permission.LAUNCH_SIMULATION)
    object Feedback : Screen("feedback", "Feedback", { Icons.Rounded.Psychology }, Permission.LAUNCH_SIMULATION)
    object Assessment : Screen("assessment", "Learn", { Icons.AutoMirrored.Rounded.MenuBook }, Permission.VIEW_ASSESSMENT)
    object Gamification : Screen("gamification", "Learning Progress", { Icons.AutoMirrored.Rounded.TrendingUp }, Permission.VIEW_GAMIFICATION)
    object Analytics : Screen("analytics", "AI Coach", { Icons.Rounded.Psychology }, Permission.VIEW_ANALYTICS)
    object AiTutor : Screen("ai_tutor", "RoadSafe AI", { Icons.Rounded.AutoAwesome }, Permission.VIEW_ANALYTICS)
    object Profile : Screen("profile", "Profile", { Icons.Rounded.Person }, Permission.VIEW_PROFILE)
    object AccountSecurity : Screen("account_security", "Account & Security", { Icons.Rounded.Security }, Permission.VIEW_PROFILE)
    object Settings : Screen("settings", "Settings", { Icons.Rounded.Settings }, Permission.VIEW_PROFILE)
    object AdminDashboard : Screen("admin", "Dashboard", { Icons.Rounded.Dashboard }, Permission.VIEW_ADMIN_PANEL)
    object AdminManagement : Screen("admin_management", "Management", { Icons.Rounded.ManageAccounts }, Permission.VIEW_ADMIN_PANEL)
    object AuditDashboard : Screen("audit_dashboard", "Audit Trail", { Icons.Rounded.AdminPanelSettings }, Permission.VIEW_AUDIT_LOGS)
    object QuizTaking : Screen("quiz_taking", "Quiz", { Icons.Rounded.Quiz }, Permission.VIEW_ASSESSMENT)
    object ModuleReview : Screen("module_review", "Review Answers", { Icons.Rounded.RateReview }, Permission.VIEW_GAMIFICATION)
    object LearningHistory : Screen("learning_history", "Learning History", { Icons.Rounded.History }, Permission.VIEW_GAMIFICATION)
    object ModuleSummary : Screen("module_summary", "Module Summary", { Icons.Rounded.Quiz }, Permission.VIEW_GAMIFICATION)
    object AdminUserManagement : Screen("admin_users", "Users", { Icons.Rounded.ManageAccounts }, Permission.MANAGE_USERS)
    object AdminModuleManagement : Screen("admin_modules", "Modules", { Icons.AutoMirrored.Rounded.MenuBook }, Permission.MANAGE_CONTENT)
    object AdminReports : Screen("admin_reports", "Reports & Analytics", { Icons.Rounded.Analytics }, Permission.VIEW_SYSTEM_OVERVIEW)
    object AdminModuleAnalytics : Screen("admin_module_analytics", "Module Analytics", { Icons.Rounded.Analytics }, Permission.VIEW_SYSTEM_OVERVIEW)
    object AdminQuizAttempts : Screen("admin_quiz_attempts", "Quiz Attempts", { Icons.Rounded.Quiz }, Permission.VIEW_SYSTEM_OVERVIEW)
    object AdminAnswerReview : Screen("admin_answer_review", "Answer Review", { Icons.Rounded.RateReview }, Permission.VIEW_SYSTEM_OVERVIEW)
    object CloudMonitoring : Screen("cloud_monitoring", "Cloud Monitor", { Icons.Rounded.CloudSync }, Permission.VIEW_SYSTEM_OVERVIEW)
    object AdminQuestionManagement : Screen("admin_questions", "Question Bank", { Icons.Rounded.Quiz }, Permission.MANAGE_CONTENT)
    object AdminSimulationManagement : Screen("admin_simulations", "Simulations", { Icons.Rounded.Psychology }, Permission.MANAGE_CONTENT)
    object AdminAiActivity : Screen("admin_ai_activity", "AI Activity Feed", { Icons.Rounded.AutoAwesome }, Permission.VIEW_SYSTEM_OVERVIEW)
    object AdminSystemSettings : Screen("admin_system_settings", "System Control Center", { Icons.Rounded.Settings }, Permission.VIEW_ADMIN_PANEL)
    object SuperAdminSecurity : Screen("super_admin_security", "Super Admin Security", { Icons.Rounded.Security }, Permission.VIEW_ADMIN_PANEL)
    object KnowledgeLevelSelector : Screen("knowledge_levels", "Knowledge Levels", { Icons.Rounded.School }, Permission.VIEW_ASSESSMENT)
    object AdminKnowledgeLevel : Screen("admin_knowledge_levels", "Knowledge Level Admin", { Icons.Rounded.School }, Permission.MANAGE_CONTENT)
    object IdVerification : Screen("id_verification", "ID Verification", { Icons.Rounded.VerifiedUser }, Permission.VIEW_PROFILE)
    object AdminIdVerification : Screen("admin_id_verification", "ID Verification", { Icons.Rounded.VerifiedUser }, Permission.VIEW_ADMIN_PANEL)
}

// ─── Context-Aware Focus Mode ────────────────────────────────────────────────

/**
 * Describes the navigation chrome that should be visible for a given screen.
 *
 * - NAVIGATION    → full top bar (hamburger + streak + AI shortcut) + bottom nav bar
 * - FOCUS_QUIZ    → minimal FocusTopBar (Back + title) only; no bottom bar
 * - FOCUS_AI      → minimal FocusTopBar (Back + title) only; no bottom bar
 * - FOCUS_RESULTS → minimal FocusTopBar (Back + title) only; no bottom bar
 * - FOCUS_SETTINGS→ minimal FocusTopBar (Back + title) only; no bottom bar
 * - AUTH          → no bars at all (handled before the Scaffold)
 */
enum class FocusMode { NAVIGATION, FOCUS_QUIZ, FOCUS_AI, FOCUS_RESULTS, FOCUS_SETTINGS, AUTH }

val Screen.focusMode: FocusMode get() = when (this) {
    // Auth
    Screen.Login, Screen.SignUp -> FocusMode.AUTH
    // Full navigation screens
    Screen.Dashboard,
    Screen.Assessment,
    Screen.Gamification,
    Screen.Analytics,
    Screen.LearningHistory,
    Screen.Profile,
    Screen.AdminDashboard,
    Screen.AdminManagement,
    Screen.AdminReports,
    Screen.AuditDashboard -> FocusMode.NAVIGATION
    // Focused quiz / simulation screens
    Screen.QuizTaking,
    Screen.Simulation,
    Screen.Feedback -> FocusMode.FOCUS_QUIZ
    // AI assistant
    Screen.AiTutor -> FocusMode.FOCUS_AI
    // Results / review screens
    Screen.ModuleSummary,
    Screen.ModuleReview -> FocusMode.FOCUS_RESULTS
    // Settings / admin sub-screens
    else -> FocusMode.FOCUS_SETTINGS
}

@Composable
fun RoadSafetyApp(
    startupViewModel: StartupViewModel = viewModel()
) {
    val startupState by startupViewModel.uiState.collectAsStateWithLifecycle()
    var resolvedReadyState by remember { mutableStateOf<StartupUiState.Ready?>(null) }

    LaunchedEffect(startupState) {
        val ready = startupState as? StartupUiState.Ready
        if (ready != null && resolvedReadyState == null) {
            resolvedReadyState = ready
        }
    }

    Crossfade(
        targetState = resolvedReadyState,
        animationSpec = tween(durationMillis = 320),
        label = "startupToAppCrossfade"
    ) { readyState ->
        if (readyState == null) {
            RoadSafeSplashScreen(
                uiState = startupState,
                onRetry = { startupViewModel.retryInitialization() }
            )
        } else {
            RoadSafetyAuthenticatedHost(initialStartup = readyState)
        }
    }
}

@Composable
private fun RoadSafetyAuthenticatedHost(
    initialStartup: StartupUiState.Ready
) {
    val context = LocalContext.current
    val prewarmed = initialStartup.services
    val authManager = remember(initialStartup) { prewarmed?.authManager ?: AuthManager(context) }
    val auditManager = remember(initialStartup) { prewarmed?.auditManager ?: AuditManager(context) }
    val xpManager = remember(initialStartup) { prewarmed?.xpManager ?: XpManager(context) }
    val languageManager = remember(initialStartup) { prewarmed?.languageManager ?: LanguageManager(context) }
    var languageCode by remember { mutableStateOf(prewarmed?.initialLanguage ?: languageManager.getLanguage()) }

    val initialDestination = initialStartup.destination
    val initialScreen = when (initialDestination) {
        is StartupDestination.AdminDashboard -> Screen.AdminDashboard
        is StartupDestination.UserDashboard -> Screen.Dashboard
        StartupDestination.Login -> Screen.Login
    }

    // Real back-navigation history.
    val screenStack = remember { mutableStateListOf<Screen>(initialScreen) }
    val currentScreen: Screen = screenStack.last()
    // Bumped on every login/logout so a new session never resumes a previous session's
    // retained screen state (see SaveableStateProvider key below).
    var sessionId by remember {
        mutableIntStateOf(if (initialDestination is StartupDestination.Login) 0 else 1)
    }

    var lastSubmittedOption by remember { mutableStateOf<DecisionOption?>(null) }
    var loggedInDisplayName by remember {
        mutableStateOf(
            when (initialDestination) {
                is StartupDestination.UserDashboard -> initialDestination.displayName
                is StartupDestination.AdminDashboard -> initialDestination.displayName
                StartupDestination.Login -> ""
            }
        )
    }
    var loggedInUsername by remember {
        mutableStateOf(
            when (initialDestination) {
                is StartupDestination.UserDashboard -> initialDestination.username
                is StartupDestination.AdminDashboard -> initialDestination.username
                StartupDestination.Login -> ""
            }
        )
    }
    var currentUserRole by remember {
        mutableStateOf(
            when (initialDestination) {
                is StartupDestination.AdminDashboard -> initialDestination.role
                is StartupDestination.UserDashboard, StartupDestination.Login -> UserRole.USER
            }
        )
    }
    var currentUserPermissions by remember {
        mutableStateOf(
            when (initialDestination) {
                is StartupDestination.UserDashboard -> initialDestination.permissions
                is StartupDestination.AdminDashboard -> initialDestination.permissions
                StartupDestination.Login -> emptySet()
            }
        )
    }
    var activeQuizModuleId by remember { mutableStateOf("") }
    var activeAttemptId by remember { mutableStateOf(0L) }
    var activeAnalyticsQuizId by remember { mutableStateOf("") }
    var historyFilterAccount by remember { mutableStateOf<UserAccount?>(null) }
    val coroutineScope = rememberCoroutineScope()

    // Centralized screenshot & screen-recording protection (FLAG_SECURE)
    val isProtectedScreen = ScreenCaptureProtectionManager.isProtectedRoute(currentScreen.route)
    ScreenCaptureProtectionEffect(isProtected = isProtectedScreen)

    var wasProtected by remember { mutableStateOf(false) }
    var showProtectionNotice by remember { mutableStateOf(false) }
    LaunchedEffect(isProtectedScreen) {
        if (isProtectedScreen && !wasProtected) {
            wasProtected = true
            showProtectionNotice = true
            kotlinx.coroutines.delay(3600L)
            showProtectionNotice = false
        } else if (!isProtectedScreen) {
            wasProtected = false
            showProtectionNotice = false
        }
    }

    fun homeScreen(): Screen = when (currentUserRole) {
        UserRole.ADMIN, UserRole.SUPER_ADMIN -> Screen.AdminDashboard
        UserRole.USER -> Screen.Dashboard
    }

    /** Clears history and starts fresh at [screen] — for terminal transitions (login, logout,
     *  sign-up success) where "go back into what came before" isn't meaningful. */
    fun resetStackTo(screen: Screen) {
        screenStack.clear()
        screenStack.add(screen)
    }

    fun performLogout() {
        authManager.logout()
        currentUserRole = UserRole.USER
        currentUserPermissions = emptySet()
        loggedInDisplayName = ""
        loggedInUsername = ""
        sessionId++
        resetStackTo(Screen.Login)
    }

    // Real-time synchronization of account role from Cloud Firestore
    LaunchedEffect(loggedInUsername) {
        if (loggedInUsername.isNotBlank()) {
            com.example.gamifiedroadsafetyawareness.firebase.FirebaseSyncManager.getInstance()
                .observeUserRole(loggedInUsername)
                .collect { liveRole ->
                    if (liveRole != currentUserRole) {
                        currentUserRole = liveRole
                        currentUserPermissions = authManager.getUserPermissions(loggedInUsername, liveRole)
                        authManager.updateCachedRole(loggedInUsername, liveRole)
                        if (!RolePermissions.hasPermission(liveRole, currentScreen.requiredPermission)) {
                            resetStackTo(homeScreen())
                        }
                    }
                }
        }
    }

    val userProgress by remember(loggedInUsername) {
        if (loggedInUsername.isNotBlank()) xpManager.observeProgress(loggedInUsername) else flowOf(null)
    }.collectAsStateWithLifecycle(initialValue = null)
    var lastSimXpEarned by remember { mutableIntStateOf(0) }
    var lastSimLeveledUp by remember { mutableStateOf(false) }
    var lastSimNewLevel by remember { mutableIntStateOf(1) }

    val appConfig by com.example.gamifiedroadsafetyawareness.firebase.FirebaseSyncManager.getInstance().appConfigFlow.collectAsStateWithLifecycle()

    fun logUserAction(
        actionType: ActionType,
        module: Module,
        description: String,
        riskLevel: RiskLevel = RiskLevel.LOW
    ) {
        auditManager.logAction(
            userId = loggedInUsername,
            fullName = loggedInDisplayName,
            username = loggedInUsername,
            role = currentUserRole.name,
            actionType = actionType,
            module = module,
            description = description,
            riskLevel = riskLevel
        )
    }

    fun navigateTo(screen: Screen) {
        if (screen == Screen.Login || screen == Screen.SignUp) {
            if (screenStack.lastOrNull() != screen) screenStack.add(screen)
            return
        }

        if (appConfig.maintenanceMode && currentUserRole == UserRole.USER && (screen == Screen.Assessment || screen == Screen.QuizTaking || screen == Screen.Simulation)) {
            Toast.makeText(context, appConfig.maintenanceMessage, Toast.LENGTH_LONG).show()
            return
        }

        if (currentUserPermissions.contains(screen.requiredPermission)) {
            if (screenStack.lastOrNull() != screen) screenStack.add(screen)
        } else {
            Toast.makeText(
                context,
                "ACCESS DENIED: ${screen.requiredPermission.name.replace("_", " ")}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    /** Bottom-nav tab taps reset history to a fresh root instead of pushing — otherwise hopping
     *  between tabs would grow the stack forever and back-mashing would walk through tab-switch
     *  history instead of behaving like a normal tab bar. */
    fun navigateToTab(screen: Screen) {
        if (screenStack.size == 1 && screenStack.last() == screen) return
        resetStackTo(screen)
    }

    fun goBack() {
        if (screenStack.size > 1) {
            screenStack.removeAt(screenStack.lastIndex)
            // Defense in depth: skip past any stale entry that's no longer permitted
            // (e.g. permissions changed mid-session) rather than exposing it.
            while (
                screenStack.size > 1 &&
                screenStack.last() != Screen.Login &&
                screenStack.last() != Screen.SignUp &&
                !currentUserPermissions.contains(screenStack.last().requiredPermission)
            ) {
                screenStack.removeAt(screenStack.lastIndex)
            }
        } else if (screenStack.last() != Screen.Login && screenStack.last() != homeScreen()) {
            screenStack[0] = homeScreen()
        }
        // Already at the true root (Login, or Home with nothing behind it) — nothing to do;
        // the system's native back behavior (exit/minimize) applies instead.
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val canGoBack = screenStack.size > 1 ||
        (screenStack.last() != Screen.Login && screenStack.last() != homeScreen())

    BackHandler(enabled = drawerState.isOpen) {
        coroutineScope.launch { drawerState.close() }
    }

    BackHandler(enabled = !drawerState.isOpen && canGoBack) {
        goBack()
    }

    val userPrimaryScreens = listOf(
        Screen.Dashboard,
        Screen.Assessment,
        Screen.Gamification,
        Screen.Profile
    )

    val adminPrimaryScreens = listOf(
        Screen.AdminDashboard,
        Screen.AdminReports,
        Screen.AuditDashboard,
        Screen.AdminManagement,
        Screen.Profile
    )

    val primaryScreens = when (currentUserRole) {
        UserRole.USER -> userPrimaryScreens
        UserRole.ADMIN, UserRole.SUPER_ADMIN -> adminPrimaryScreens
    }

    val windowInfo = com.example.gamifiedroadsafetyawareness.ui.theme.LocalResponsiveWindow.current
    val focusMode = currentScreen.focusMode
    val isAuthScreen   = focusMode == FocusMode.AUTH
    val isInFocusMode  = focusMode != FocusMode.NAVIGATION && !isAuthScreen
    val showUserPrimaryNav = !isAuthScreen && !isInFocusMode && currentUserRole == UserRole.USER
    val showNavigationRail = showUserPrimaryNav && windowInfo.useNavigationRail
    val showBottomBar  = showUserPrimaryNav && !windowInfo.useNavigationRail
    val showFullTopBar = !isAuthScreen && !isInFocusMode
    val showFocusTopBar= !isAuthScreen && isInFocusMode
    // Keep the original name so the rest of the file (drawer gesturesEnabled) still compiles
    val showTopBar = !isAuthScreen
    ProvideLocalizedContext(languageCode = languageCode) {
        when (currentScreen) {
            Screen.Login -> {
                if (authManager.hasActiveSession() && loggedInUsername.isNotBlank()) {
                    resetStackTo(homeScreen())
                    return@ProvideLocalizedContext
                }
                LoginScreen(
                    onLoginSuccess = { role, displayName, permissions ->
                        currentUserRole = role
                        loggedInDisplayName = displayName
                        currentUserPermissions = permissions
                        loggedInUsername = authManager.getLoggedInUsername() ?: ""
                        sessionId++
                        resetStackTo(homeScreen())
                    },
                    onNavigateToSignUp = { navigateTo(Screen.SignUp) },
                    authManager = authManager
                )
                return@ProvideLocalizedContext
            }
            Screen.SignUp -> {
                SignUpScreen(
                    onSignUpSuccess = { role, displayName, permissions ->
                        currentUserRole = role
                        loggedInDisplayName = displayName
                        currentUserPermissions = permissions
                        loggedInUsername = authManager.getLoggedInUsername() ?: ""
                        sessionId++
                        resetStackTo(homeScreen())
                    },
                    onNavigateToLogin = { resetStackTo(Screen.Login) },
                    authManager = authManager
                )
                return@ProvideLocalizedContext
            }
            else -> { /* Post-auth — handled below with scaffold */ }
        }

        if (!RolePermissions.hasPermission(currentUserRole, currentScreen.requiredPermission)) {
            AccessDeniedScreen(
                userRole = currentUserRole,
                requiredPermission = currentScreen.requiredPermission,
                onNavigateBack = { resetStackTo(homeScreen()) }
            )
            return@ProvideLocalizedContext
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            // Disable swipe-to-open during focused learning so users cannot accidentally
            // trigger the drawer mid-quiz or mid-AI conversation.
            gesturesEnabled = !isAuthScreen && !isInFocusMode,
            drawerContent = {
                AppNavigationDrawer(
                    currentScreen = currentScreen,
                    currentUserRole = currentUserRole,
                    displayName = loggedInDisplayName,
                    username = loggedInUsername,
                userProgress = userProgress,
                onNavigateTo = { screen ->
                    coroutineScope.launch {
                        drawerState.close()
                        if (primaryScreens.contains(screen)) {
                            navigateToTab(screen)
                        } else {
                            navigateTo(screen)
                        }
                    }
                },
                onLogout = {
                    coroutineScope.launch {
                        drawerState.close()
                        performLogout()
                    }
                },
                onClose = {
                    coroutineScope.launch { drawerState.close() }
                }
            )
        }
    ) {
    Scaffold(
        topBar = {
            // ── Full navigation top bar (Dashboard, Modules, Progress, Profile, Admin) ──
            AnimatedVisibility(
                visible = showFullTopBar,
                enter = slideInVertically(animationSpec = tween(300)) { -it } + fadeIn(tween(300)),
                exit  = slideOutVertically(animationSpec = tween(300)) { -it } + fadeOut(tween(300))
            ) {
                AppTopBar(
                    title = if (currentScreen == Screen.Dashboard) "RoadSafe AI"
                           else if (currentScreen == Screen.AdminDashboard) "Operations Command"
                           else currentScreen.title,
                    subtitle = when (currentScreen) {
                        Screen.Dashboard -> "Municipality of Dagami, Leyte"
                        Screen.AdminDashboard -> "Municipality of Dagami, Leyte"
                        Screen.Assessment -> "Rules & Certification"
                        Screen.Gamification -> "Curriculum & Assessment Records"
                        Screen.AdminManagement -> "Management Hub"
                        Screen.AdminReports -> "System Statistics & Trends"
                        Screen.AuditDashboard -> "Security & Activity Records"
                        Screen.AdminUserManagement -> "User Accounts & Roles"
                        Screen.AdminModuleManagement -> "Training Content & Quizzes"
                        Screen.AdminAnswerReview -> "Submitted Quiz Attempts"
                        else -> null
                    },
                    onOpenDrawer = {
                        coroutineScope.launch { drawerState.open() }
                    },
                    canGoBack = false,
                    onBackClick = null,
                    userProgress = userProgress,
                    onNavigateToAiTutor = if (currentUserPermissions.contains(Permission.VIEW_ANALYTICS)) {
                        { navigateTo(Screen.AiTutor) }
                    } else null
                )
            }
            // ── Focus top bar (Quiz, AI Tutor, Simulation, Results, Settings sub-screens) ──
            AnimatedVisibility(
                visible = showFocusTopBar,
                enter = slideInVertically(animationSpec = tween(300)) { -it } + fadeIn(tween(300)),
                exit  = slideOutVertically(animationSpec = tween(300)) { -it } + fadeOut(tween(300))
            ) {
                FocusTopBar(
                    title = when (currentScreen) {
                        Screen.QuizTaking   -> "Quiz"
                        Screen.Simulation   -> "Simulation"
                        Screen.Feedback     -> "Results"
                        Screen.AiTutor      -> "RoadSafe AI"
                        Screen.ModuleSummary -> "Module Summary"
                        Screen.ModuleReview  -> "Review Answers"
                        Screen.Settings      -> "Settings"
                        Screen.AccountSecurity -> "Account & Security"
                        Screen.CloudMonitoring -> "Cloud Monitor"
                        Screen.AdminUserManagement -> "Users"
                        Screen.AdminModuleManagement -> "Modules"
                        Screen.AdminModuleAnalytics -> "Module Analytics"
                        Screen.AdminQuizAttempts -> "Quiz Attempts"
                        Screen.AdminAnswerReview -> "Answer Review"
                        Screen.KnowledgeLevelSelector -> "Comprehensive Assessment"
                        Screen.AdminKnowledgeLevel -> "Question Bank & Assessments"
                        else -> currentScreen.title
                    },
                    subtitle = when (currentScreen) {
                        Screen.AiTutor     -> "AI Road Safety Assistant"
                        Screen.QuizTaking  -> "Focus Mode"
                        Screen.Simulation  -> "Decision Training"
                        else -> null
                    },
                    onBackClick = { goBack() }
                )
            }
        },
        bottomBar = {
            // Animate the bottom bar out when the user enters a focused learning activity.
            // AnimatedVisibility inside the Scaffold bottomBar slot is the correct pattern:
            // Scaffold recalculates innerPadding automatically, preventing layout jumps.
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(animationSpec = tween(300)) { it } + fadeIn(tween(300)),
                exit  = slideOutVertically(animationSpec = tween(300)) { it } + fadeOut(tween(300))
            ) {
                Surface(
                    shape = com.example.gamifiedroadsafetyawareness.ui.theme.AppShapeTokens.BottomNavSurface,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, BadgeGold.copy(alpha = 0.2f)),
                    shadowElevation = 8.dp
                ) {
                    NavigationBar(
                        containerColor = Color.Transparent,
                        tonalElevation = 0.dp,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        NavigationBarItem(
                            selected = currentScreen == Screen.Dashboard,
                            onClick = { navigateToTab(Screen.Dashboard) },
                            icon = { Icon(Icons.Rounded.Home, contentDescription = "Home") },
                            label = { Text("Home", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BadgeGold,
                                selectedTextColor = BadgeGold,
                                indicatorColor = BadgeGold.copy(alpha = 0.15f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        NavigationBarItem(
                            selected = currentScreen == Screen.Assessment,
                            onClick = { navigateToTab(Screen.Assessment) },
                            icon = { Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = "Modules") },
                            label = { Text("Modules", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BadgeGold,
                                selectedTextColor = BadgeGold,
                                indicatorColor = BadgeGold.copy(alpha = 0.15f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        NavigationBarItem(
                            selected = currentScreen == Screen.Simulation || currentScreen == Screen.QuizTaking,
                            onClick = { navigateTo(Screen.Simulation) },
                            icon = { Icon(Icons.Rounded.Quiz, contentDescription = "Quiz") },
                            label = { Text("Quiz", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BadgeGold,
                                selectedTextColor = BadgeGold,
                                indicatorColor = BadgeGold.copy(alpha = 0.15f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        NavigationBarItem(
                            selected = currentScreen == Screen.Gamification,
                            onClick = { navigateToTab(Screen.Gamification) },
                            icon = { Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = "Progress") },
                            label = { Text("Progress", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BadgeGold,
                                selectedTextColor = BadgeGold,
                                indicatorColor = BadgeGold.copy(alpha = 0.15f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        NavigationBarItem(
                            selected = currentScreen == Screen.Profile,
                            onClick = { navigateToTab(Screen.Profile) },
                            icon = { Icon(Icons.Rounded.Person, contentDescription = "Profile") },
                            label = { Text("Profile", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BadgeGold,
                                selectedTextColor = BadgeGold,
                                indicatorColor = BadgeGold.copy(alpha = 0.15f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { scaffoldPadding ->
        val innerPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
        val routeMaxWidth = if (isInFocusMode) windowInfo.focusedMaxWidth else windowInfo.dashboardMaxWidth
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(scaffoldPadding)
                // One keyboard rule for every screen: lift content above the on-screen keyboard,
                // minus the bottom bar space already reserved. Screens that also call imePadding()
                // get nothing extra, because the insets are consumed here.
                .consumeWindowInsets(scaffoldPadding)
                .imePadding(),
            color = MaterialTheme.colorScheme.background
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (showNavigationRail) {
                    val railColors = NavigationRailItemDefaults.colors(
                        selectedIconColor = BadgeGold,
                        selectedTextColor = BadgeGold,
                        indicatorColor = BadgeGold.copy(alpha = 0.15f),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .navigationBarsPadding()
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        NavigationRailItem(
                            selected = currentScreen == Screen.Dashboard,
                            onClick = { navigateToTab(Screen.Dashboard) },
                            icon = { Icon(Icons.Rounded.Home, contentDescription = "Home") },
                            label = { Text("Home", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) },
                            colors = railColors
                        )
                        NavigationRailItem(
                            selected = currentScreen == Screen.Assessment,
                            onClick = { navigateToTab(Screen.Assessment) },
                            icon = { Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = "Modules") },
                            label = { Text("Modules", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) },
                            colors = railColors
                        )
                        NavigationRailItem(
                            selected = currentScreen == Screen.Simulation || currentScreen == Screen.QuizTaking,
                            onClick = { navigateTo(Screen.Simulation) },
                            icon = { Icon(Icons.Rounded.Quiz, contentDescription = "Quiz") },
                            label = { Text("Quiz", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) },
                            colors = railColors
                        )
                        NavigationRailItem(
                            selected = currentScreen == Screen.Gamification,
                            onClick = { navigateToTab(Screen.Gamification) },
                            icon = { Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = "Progress") },
                            label = { Text("Progress", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) },
                            colors = railColors
                        )
                        NavigationRailItem(
                            selected = currentScreen == Screen.Profile,
                            onClick = { navigateToTab(Screen.Profile) },
                            icon = { Icon(Icons.Rounded.Person, contentDescription = "Profile") },
                            label = { Text("Profile", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) },
                            colors = railColors
                        )
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    VerticalDivider(
                        thickness = 1.dp,
                        color = BadgeGold.copy(alpha = 0.18f)
                    )
                }

                com.example.gamifiedroadsafetyawareness.ui.theme.ResponsiveContentContainer(
                    maxWidth = routeMaxWidth,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
            // Keeps each screen's entire composition (scroll position, form inputs, filters,
            // in-progress quiz state, ...) alive-but-deactivated when navigated away from, and
            // restores it exactly as left when navigated back to — the same mechanism Jetpack
            // Navigation Compose uses internally. Keyed by session so a new login never resumes
            // a previous session's retained state.
            val stateHolder = rememberSaveableStateHolder()
            stateHolder.SaveableStateProvider(key = "$sessionId:${currentScreen.route}") {
                when (currentScreen) {
                Screen.Dashboard -> {
                    DashboardScreen(
                        userName = loggedInDisplayName,
                        username = loggedInUsername,
                        xpManager = xpManager,
                        onLaunchSimulation = { navigateTo(Screen.Simulation) },
                        onNavigateToGamification = { navigateTo(Screen.Gamification) },
                        onNavigateToAnalytics = { navigateTo(Screen.Analytics) },
                        onNavigateToModules = { navigateTo(Screen.Assessment) },
                        onNavigateToKnowledgeLevels = { navigateTo(Screen.KnowledgeLevelSelector) },
                        onNavigateToQuiz = { navigateTo(Screen.Assessment) },
                        onNavigateToAiCoach = { navigateTo(Screen.AiTutor) },
                        onNavigateToLearningHistory = { navigateTo(Screen.LearningHistory) },
                        modifier = Modifier.padding(innerPadding),
                        userProgress = userProgress,
                        hoursUntilStreakExpires = xpManager.hoursUntilStreakExpires()
                    )
                }
                Screen.Simulation -> {
                    SimulationScreen(
                        username = loggedInUsername,
                        xpManager = xpManager,
                        onBackClick = { goBack() },
                        onSubmitDecision = { option ->
                            coroutineScope.launch {
                                logUserAction(
                                    actionType = ActionType.SIMULATION_DECISION,
                                    module = Module.CONTENT_DATA,
                                    description = "Simulation decision: chosen '${option.label}' (${if (option.isCorrect) "Correct" else "Incorrect"})",
                                    riskLevel = if (option.isCorrect) RiskLevel.LOW else RiskLevel.MEDIUM
                                )
                            }
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.Feedback -> {
                    FeedbackScreen(
                        selectedOption = lastSubmittedOption,
                        xpEarned = lastSimXpEarned,
                        leveledUp = lastSimLeveledUp,
                        newLevel = lastSimNewLevel,
                        onNextScenario = {
                            Toast.makeText(context, "Loading next scenario...", Toast.LENGTH_SHORT).show()
                            navigateTo(Screen.Simulation)
                        },
                        onRetry = { navigateTo(Screen.Simulation) },
                        onReturnHome = { resetStackTo(homeScreen()) },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.Assessment -> {
                    AssessmentScreen(
                        username = loggedInUsername,
                        xpManager = xpManager,
                        onLaunchSimulation = { navigateTo(Screen.Simulation) },
                        onOpenKnowledgeLevels = { navigateTo(Screen.KnowledgeLevelSelector) },
                        onStartQuiz = { moduleId ->
                            if (!com.example.gamifiedroadsafetyawareness.model.GamificationConstants.ContentSettings.isModuleEnabled(moduleId)) {
                                Toast.makeText(context, "This module is currently disabled by the administrator.", Toast.LENGTH_SHORT).show()
                            } else {
                                activeQuizModuleId = moduleId
                                navigateTo(Screen.QuizTaking)
                            }
                        },
                        onViewResults = { moduleId ->
                            coroutineScope.launch {
                                val latestAttempt = xpManager.getLatestAttemptForModule(loggedInUsername, moduleId)
                                if (latestAttempt != null) {
                                    activeAttemptId = latestAttempt.id
                                    navigateTo(Screen.ModuleSummary)
                                } else {
                                    activeQuizModuleId = moduleId
                                    navigateTo(Screen.QuizTaking)
                                }
                            }
                        },
                        onModuleComplete = { module ->
                            coroutineScope.launch {
                                val result = xpManager.awardModuleCompletion(
                                    username = loggedInUsername,
                                    moduleId = module.id,
                                    moduleType = module.moduleType,
                                    moduleTitle = module.title
                                )
                                if (result == null) {
                                    Toast.makeText(context, "Module already completed.", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Module completed!", Toast.LENGTH_SHORT).show()
                                    logUserAction(
                                        actionType = ActionType.QUIZ_COMPLETED,
                                        module = Module.CONTENT_DATA,
                                        description = "Completed ${module.moduleType.label.lowercase()} '${module.title}'"
                                    )
                                }
                            }
                        },
                        completedModuleIds = userProgress?.completedModuleIds
                            ?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: emptySet(),
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.QuizTaking -> {
                    QuizScreen(
                        quizId = activeQuizModuleId,
                        username = loggedInUsername,
                        xpManager = xpManager,
                        onNavigateBack = { goBack() },
                        onQuizFinished = { score, total, _ ->
                            logUserAction(
                                actionType = ActionType.QUIZ_COMPLETED,
                                module = Module.CONTENT_DATA,
                                description = "Completed quiz '$activeQuizModuleId' scoring $score/$total"
                            )
                        },
                        onReviewAnswers = { attemptId ->
                            activeAttemptId = attemptId
                            navigateTo(Screen.ModuleReview)
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.ModuleReview -> {
                    ModuleReviewScreen(
                        attemptId = activeAttemptId,
                        xpManager = xpManager,
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.LearningHistory -> {
                    LearningHistoryScreen(
                        username = loggedInUsername,
                        xpManager = xpManager,
                        onOpenAttempt = { attemptId ->
                            activeAttemptId = attemptId
                            navigateTo(Screen.ModuleSummary)
                        },
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.ModuleSummary -> {
                    var reopenedAttempt by remember(activeAttemptId) { mutableStateOf<QuizAttemptEntity?>(null) }
                    var reopenedHighest by remember(activeAttemptId) { mutableStateOf(0) }
                    LaunchedEffect(activeAttemptId) {
                        val loaded = xpManager.getAttempt(activeAttemptId)
                        reopenedAttempt = loaded
                        if (loaded != null) {
                            reopenedHighest = xpManager.getHighestScorePercent(loggedInUsername, loaded.quizId)
                        }
                    }
                    val loadedAttempt = reopenedAttempt
                    if (loadedAttempt == null) {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(innerPadding),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else {
                        ModuleSummaryScreen(
                            attempt = loadedAttempt,
                            awardResult = null,
                            highestScorePercentEver = reopenedHighest,
                            onReviewAnswers = { navigateTo(Screen.ModuleReview) },
                            onViewLearningHistory = { navigateTo(Screen.LearningHistory) },
                            onDone = { goBack() },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
                Screen.Gamification -> {
                    MyProgressScreen(
                        username = loggedInUsername,
                        xpManager = xpManager,
                        onNavigateToXpHistory = { navigateTo(Screen.LearningHistory) },
                        onNavigateToLearningHistory = { navigateTo(Screen.LearningHistory) },
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.Analytics -> {
                    AnalyticsScreen(
                        onBackClick = { goBack() },
                        onNavigateToAiTutor = { navigateTo(Screen.AiTutor) },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.AiTutor -> {
                    AiTutorScreen(
                        username = loggedInUsername,
                        xpManager = xpManager,
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.Profile -> {
                    val accountCreatedAt = remember(loggedInUsername) {
                        authManager.getAllAccounts().find { it.username == loggedInUsername }?.createdAt
                            ?: System.currentTimeMillis()
                    }
                    // Live ID-verification status for the badge; null until the Firebase login is linked.
                    val linkedUser = rememberFirebaseUsername()
                    val idUid = if (linkedUser == loggedInUsername) FirebaseIdentity.currentUid() else null
                    val idRecord by remember(idUid) {
                        idUid?.let { IdVerificationRepository().observeRecord(it) } ?: kotlinx.coroutines.flow.flowOf(null)
                    }.collectAsState(initial = null)
                    ProfileScreen(
                        displayName = loggedInDisplayName,
                        username = loggedInUsername,
                        role = currentUserRole,
                        memberSince = accountCreatedAt,
                        authManager = authManager,
                        onDisplayNameChanged = { loggedInDisplayName = it },
                        onNavigateToAccountSecurity = { navigateTo(Screen.AccountSecurity) },
                        onNavigateToSettings = { navigateTo(Screen.Settings) },
                        onLogout = { performLogout() },
                        idStatus = idRecord?.status ?: VerificationStatus.NOT_SUBMITTED,
                        onOpenIdVerification = { navigateTo(Screen.IdVerification) },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.IdVerification -> {
                    val owner = remember(loggedInUsername) {
                        val account = authManager.getAllAccounts().find { it.username == loggedInUsername }
                        IdOwnerProfile(
                            firstName = account?.firstName.orEmpty(),
                            middleName = account?.middleName,
                            lastName = account?.lastName.orEmpty(),
                            dateOfBirth = account?.dateOfBirth
                        )
                    }
                    IdVerificationScreen(
                        username = loggedInUsername,
                        owner = owner,
                        onRelogin = { performLogout() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.AdminIdVerification -> {
                    AdminIdVerificationScreen(
                        username = loggedInUsername,
                        onRelogin = { performLogout() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.Settings -> {
                    SettingsScreen(
                        isAdmin = currentUserRole == UserRole.ADMIN || currentUserRole == UserRole.SUPER_ADMIN,
                        currentLanguage = languageCode,
                        onLanguageChange = { code ->
                            languageManager.setLanguage(code)
                            languageCode = code
                        },
                        onNavigateToProfile = { navigateTo(Screen.Profile) },
                        onNavigateToAccountSecurity = { navigateTo(Screen.AccountSecurity) },
                        onNavigateToUserManagement = { navigateTo(Screen.AdminUserManagement) },
                        onNavigateToSystemSettings = { navigateTo(Screen.AdminSystemSettings) },
                        onNavigateToSecurity = { navigateTo(Screen.SuperAdminSecurity) },
                        onNavigateToAuditTrail = { navigateTo(Screen.AuditDashboard) },
                        onLogout = { performLogout() },
                        onDeleteAccount = {
                            authManager.deleteAccount(loggedInUsername)
                            performLogout()
                        },
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.AccountSecurity -> {
                    AccountSecurityScreen(
                        currentDisplayName = loggedInDisplayName,
                        authManager = authManager,
                        username = loggedInUsername,
                        onLogout = { performLogout() },
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.AdminDashboard -> {
                    AdminDashboardScreen(
                        adminName = loggedInDisplayName,
                        authManager = authManager,
                        xpManager = xpManager,
                        auditManager = auditManager,
                        onLogout = { performLogout() },
                        onNavigateToAudit = {
                            historyFilterAccount = null
                            navigateTo(Screen.AuditDashboard)
                        },
                        onViewReports = {
                            navigateTo(Screen.AdminReports)
                        },
                        onNavigateToProfile = {
                            navigateTo(Screen.Profile)
                        },
                        onNavigateToCloudMonitor = {
                            navigateTo(Screen.CloudMonitoring)
                        },
                        onManageUsers = {
                            navigateTo(Screen.AdminUserManagement)
                        },
                        onManageModules = {
                            navigateTo(Screen.AdminModuleManagement)
                        },
                        onReviewAnswers = {
                            navigateTo(Screen.AdminAnswerReview)
                        },
                        onManageQuestions = {
                            navigateTo(Screen.AdminQuestionManagement)
                        },
                        onManageKnowledgeLevels = {
                            navigateTo(Screen.AdminKnowledgeLevel)
                        },
                        onManageSimulations = {
                            navigateTo(Screen.AdminSimulationManagement)
                        },
                        onViewAiActivity = {
                            navigateTo(Screen.AdminAiActivity)
                        },
                        onSystemSettings = {
                            navigateTo(Screen.AdminSystemSettings)
                        },
                        onNavigateToManagement = {
                            navigateTo(Screen.AdminManagement)
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.AdminManagement -> {
                    AdminManagementScreen(
                        onManageUsers = {
                            navigateTo(Screen.AdminUserManagement)
                        },
                        onManageModules = {
                            navigateTo(Screen.AdminModuleManagement)
                        },
                        onManageQuestions = {
                            navigateTo(Screen.AdminQuestionManagement)
                        },
                        onManageKnowledgeLevels = {
                            navigateTo(Screen.AdminKnowledgeLevel)
                        },
                        onManageSimulations = {
                            navigateTo(Screen.AdminSimulationManagement)
                        },
                        onReviewAnswers = {
                            navigateTo(Screen.AdminAnswerReview)
                        },
                        onViewAiActivity = {
                            navigateTo(Screen.AdminAiActivity)
                        },
                        onSystemSettings = {
                            navigateTo(Screen.AdminSystemSettings)
                        },
                        onVerifyIds = {
                            navigateTo(Screen.AdminIdVerification)
                        },
                        onSuperAdminSecurity = if (currentUserRole == UserRole.SUPER_ADMIN) {
                            { navigateTo(Screen.SuperAdminSecurity) }
                        } else null,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.AdminAnswerReview -> {
                    AdminAnswerReviewScreen(
                        authManager = authManager,
                        xpManager = xpManager,
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.AdminUserManagement -> {
                    AdminUserManagementScreen(
                        authManager = authManager,
                        xpManager = xpManager,
                        currentAdminUsername = loggedInUsername,
                        onViewFullHistory = { account ->
                            historyFilterAccount = account
                            navigateTo(Screen.AuditDashboard)
                        },
                        onBackClick = { goBack() },
                        canExport = currentUserPermissions.contains(Permission.EXPORT_DATA),
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.AdminModuleManagement -> {
                    AdminModuleManagementScreen(
                        currentAdminUsername = loggedInUsername,
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.AdminReports -> {
                    AdminReportsScreen(
                        authManager = authManager,
                        xpManager = xpManager,
                        onOpenModuleAnalytics = { quizId ->
                            activeAnalyticsQuizId = quizId
                            navigateTo(Screen.AdminModuleAnalytics)
                        },
                        onOpenQuizAttempts = { navigateTo(Screen.AdminQuizAttempts) },
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.AdminModuleAnalytics -> {
                    AdminModuleAnalyticsScreen(
                        quizId = activeAnalyticsQuizId,
                        xpManager = xpManager,
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.AdminQuizAttempts -> {
                    AdminQuizAttemptsScreen(
                        xpManager = xpManager,
                        onReviewAttempt = { attemptId ->
                            activeAttemptId = attemptId
                            navigateTo(Screen.AdminAnswerReview)
                        },
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.AuditDashboard -> {
                    AuditDashboardScreen(
                        onBackClick = {
                            historyFilterAccount = null
                            goBack()
                        },
                        filterUsername = historyFilterAccount?.username,
                        filterDisplayName = historyFilterAccount?.displayName,
                        canExport = currentUserPermissions.contains(Permission.EXPORT_DATA),
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.CloudMonitoring -> {
                    CloudMonitoringScreen(
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.AdminQuestionManagement -> {
                    AdminQuestionManagementScreen(
                        currentAdminUsername = loggedInUsername,
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.AdminSimulationManagement -> {
                    AdminSimulationManagementScreen(
                        onLaunchSimulation = { scenarioId ->
                            navigateTo(Screen.Simulation)
                        },
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.AdminAiActivity -> {
                    AdminAiActivityScreen(
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.AdminSystemSettings -> {
                    AdminSystemSettingsScreen(
                        currentAdminUsername = loggedInUsername,
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.SuperAdminSecurity -> {
                    SuperAdminSecurityScreen(
                        currentSuperAdminUsername = loggedInUsername,
                        authManager = authManager,
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.KnowledgeLevelSelector -> {
                    KnowledgeLevelScreen(
                        username = loggedInUsername,
                        onStartLevel = { levelNumber ->
                            if (levelNumber <= 0) {
                                activeQuizModuleId = "comprehensive_quiz"
                            } else {
                                activeQuizModuleId = "knowledge_level_$levelNumber"
                            }
                            navigateTo(Screen.QuizTaking)
                        },
                        onStartComprehensive = {
                            activeQuizModuleId = "comprehensive_quiz"
                            navigateTo(Screen.QuizTaking)
                        },
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                Screen.AdminKnowledgeLevel -> {
                    AdminKnowledgeLevelScreen(
                        currentAdminUsername = loggedInUsername,
                        currentUserRole = currentUserRole,
                        onBackClick = { goBack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                else -> { /* Handled pre-auth */ }
                }
            }
                }
            }
        }
    }

        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedVisibility(
                visible = showProtectionNotice,
                enter = fadeIn(tween(220)) + slideInVertically(initialOffsetY = { -it }),
                exit = fadeOut(tween(220)) + slideOutVertically(targetOffsetY = { -it }),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NavyPrimary.copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, BadgeGold.copy(alpha = 0.65f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = "Screen Capture Protection",
                            tint = BadgeGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = ScreenCaptureProtectionManager.PROTECTION_NOTICE_MESSAGE,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                lineHeight = 16.sp
                            ),
                            color = PureWhite
                        )
                    }
                }
            }
        }
    }
    }
}
