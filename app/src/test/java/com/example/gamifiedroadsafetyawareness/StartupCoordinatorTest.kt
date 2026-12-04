package com.example.gamifiedroadsafetyawareness

import com.example.gamifiedroadsafetyawareness.auth.LoginResult
import com.example.gamifiedroadsafetyawareness.auth.Permission
import com.example.gamifiedroadsafetyawareness.auth.RolePermissions
import com.example.gamifiedroadsafetyawareness.auth.UserRole
import com.example.gamifiedroadsafetyawareness.firebase.FirebaseSyncManager
import com.example.gamifiedroadsafetyawareness.ui.startup.StartupCoordinator
import com.example.gamifiedroadsafetyawareness.ui.startup.StartupDestination
import com.example.gamifiedroadsafetyawareness.ui.startup.StartupGateway
import com.example.gamifiedroadsafetyawareness.ui.startup.StartupServices
import com.example.gamifiedroadsafetyawareness.ui.startup.StartupStage
import com.example.gamifiedroadsafetyawareness.ui.startup.StartupUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StartupCoordinatorTest {

    private class FakeStartupGateway(
        private val online: Boolean = true,
        private val savedSession: LoginResult? = null,
        private val username: String? = null,
        private val cloudRoleResult: FirebaseSyncManager.RoleFetchResult = FirebaseSyncManager.RoleFetchResult.MissingProfile,
        private val cloudDelayMs: Long = 0L,
        private val failDatabase: Boolean = false,
        private val failCloudInit: Boolean = false
    ) : StartupGateway {

        var cloudRoleFetchCount = 0
        var cachedRoleUpdates = mutableListOf<Pair<String, UserRole>>()

        override fun isNetworkConnected(): Boolean = online

        override suspend fun initializeCoreResources(): StartupServices? = null

        override suspend fun initializeDatabase() {
            if (failDatabase) throw IllegalStateException("Simulated SQLite open failure")
        }

        override suspend fun initializeCloudServices() {
            if (failCloudInit) throw IllegalStateException("Simulated Firebase init failure")
        }

        override suspend fun getSavedSession(): LoginResult? = savedSession

        override fun getLoggedInUsername(): String? = username

        override suspend fun fetchCloudRole(username: String): FirebaseSyncManager.RoleFetchResult {
            cloudRoleFetchCount++
            if (cloudDelayMs > 0L) delay(cloudDelayMs)
            return cloudRoleResult
        }

        override fun resolvePermissions(username: String, role: UserRole): Set<Permission> =
            RolePermissions.getPermissions(role)

        override fun updateCachedRole(username: String, role: UserRole) {
            cachedRoleUpdates.add(username to role)
        }
    }

    @Test
    fun `unauthenticated startup navigates to Login`() = runBlocking {
        val stages = mutableListOf<StartupStage>()
        val coordinator = StartupCoordinator(
            gateway = FakeStartupGateway(online = true, savedSession = null),
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = coordinator.executeStartup { stage, _ -> stages.add(stage) }

        assertTrue(result is StartupUiState.Ready)
        assertEquals(StartupDestination.Login, (result as StartupUiState.Ready).destination)
        assertEquals(
            listOf(
                StartupStage.INITIALIZING,
                StartupStage.PREPARING_RESOURCES,
                StartupStage.CHECKING_ACCOUNT,
                StartupStage.PREPARING_DASHBOARD
            ),
            stages
        )
    }

    @Test
    fun `authenticated USER navigates to UserDashboard`() = runBlocking {
        val perms = RolePermissions.getPermissions(UserRole.USER)
        val coordinator = StartupCoordinator(
            gateway = FakeStartupGateway(
                online = true,
                savedSession = LoginResult.Success(UserRole.USER, "Juan D.", perms),
                username = "user",
                cloudRoleResult = FirebaseSyncManager.RoleFetchResult.Success(UserRole.USER)
            ),
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = coordinator.executeStartup { _, _ -> }

        val ready = result as StartupUiState.Ready
        val dest = ready.destination as StartupDestination.UserDashboard
        assertEquals("user", dest.username)
        assertEquals("Juan D.", dest.displayName)
        assertEquals(perms, dest.permissions)
    }

    @Test
    fun `authenticated ADMIN navigates to AdminDashboard`() = runBlocking {
        val perms = RolePermissions.getPermissions(UserRole.ADMIN)
        val coordinator = StartupCoordinator(
            gateway = FakeStartupGateway(
                online = true,
                savedSession = LoginResult.Success(UserRole.ADMIN, "Traffic Officer", perms),
                username = "admin",
                cloudRoleResult = FirebaseSyncManager.RoleFetchResult.Success(UserRole.ADMIN)
            ),
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = coordinator.executeStartup { _, _ -> }

        val ready = result as StartupUiState.Ready
        val dest = ready.destination as StartupDestination.AdminDashboard
        assertEquals(UserRole.ADMIN, dest.role)
        assertEquals("admin", dest.username)
    }

    @Test
    fun `authenticated SUPER_ADMIN navigates to AdminDashboard with SUPER_ADMIN role`() = runBlocking {
        val perms = RolePermissions.getPermissions(UserRole.SUPER_ADMIN)
        val coordinator = StartupCoordinator(
            gateway = FakeStartupGateway(
                online = true,
                savedSession = LoginResult.Success(UserRole.SUPER_ADMIN, "Super Administrator", perms),
                username = "superadmin",
                cloudRoleResult = FirebaseSyncManager.RoleFetchResult.Success(UserRole.SUPER_ADMIN)
            ),
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = coordinator.executeStartup { _, _ -> }

        val ready = result as StartupUiState.Ready
        val dest = ready.destination as StartupDestination.AdminDashboard
        assertEquals(UserRole.SUPER_ADMIN, dest.role)
        assertEquals("superadmin", dest.username)
    }

    @Test
    fun `offline startup skips cloud role wait and preserves ADMIN role`() = runBlocking {
        val perms = RolePermissions.getPermissions(UserRole.ADMIN)
        val gateway = FakeStartupGateway(
            online = false,
            savedSession = LoginResult.Success(UserRole.ADMIN, "Traffic Officer", perms),
            username = "admin"
        )
        val coordinator = StartupCoordinator(gateway = gateway, ioDispatcher = Dispatchers.Unconfined)

        val result = coordinator.executeStartup { _, _ -> }

        val ready = result as StartupUiState.Ready
        assertTrue(ready.isOffline)
        assertEquals(0, gateway.cloudRoleFetchCount)
        val dest = ready.destination as StartupDestination.AdminDashboard
        assertEquals(UserRole.ADMIN, dest.role)
    }

    @Test
    fun `firebase init failure and slow cloud role check do not crash or demote SUPER_ADMIN`() = runBlocking {
        val perms = RolePermissions.getPermissions(UserRole.SUPER_ADMIN)
        val gateway = FakeStartupGateway(
            online = true,
            savedSession = LoginResult.Success(UserRole.SUPER_ADMIN, "Super Administrator", perms),
            username = "superadmin",
            cloudDelayMs = 500L,
            failCloudInit = true
        )
        val coordinator = StartupCoordinator(
            gateway = gateway,
            ioDispatcher = Dispatchers.Unconfined,
            cloudRoleTimeoutMs = 50L
        )

        val result = coordinator.executeStartup { _, _ -> }

        val ready = result as StartupUiState.Ready
        assertFalse(ready.isOffline)
        val dest = ready.destination as StartupDestination.AdminDashboard
        assertEquals(UserRole.SUPER_ADMIN, dest.role)
    }

    @Test
    fun `deactivated session navigates to Login`() = runBlocking {
        val coordinator = StartupCoordinator(
            gateway = FakeStartupGateway(
                online = true,
                savedSession = LoginResult.AccountDeactivated,
                username = "user"
            ),
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = coordinator.executeStartup { _, _ -> }

        val ready = result as StartupUiState.Ready
        assertEquals(StartupDestination.Login, ready.destination)
    }

    @Test
    fun `database failure emits Error state cleanly instead of crashing`() = runBlocking {
        val coordinator = StartupCoordinator(
            gateway = FakeStartupGateway(failDatabase = true),
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = coordinator.executeStartup { _, _ -> }

        assertTrue(result is StartupUiState.Error)
        assertEquals("Database Unavailable", (result as StartupUiState.Error).title)
    }
}
