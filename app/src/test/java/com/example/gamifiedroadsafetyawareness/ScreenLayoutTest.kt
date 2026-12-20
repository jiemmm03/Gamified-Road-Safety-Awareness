package com.example.gamifiedroadsafetyawareness

import android.app.Application
import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.gamifiedroadsafetyawareness.auth.AuthManager
import com.example.gamifiedroadsafetyawareness.auth.UserRole
import com.example.gamifiedroadsafetyawareness.model.DateTimeService
import com.example.gamifiedroadsafetyawareness.ui.screens.AccountSecurityScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AdminDashboardScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AdminIdVerificationScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AdminManagementScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AdminUserManagementScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AssessmentScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.AuditDashboardScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.DashboardScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.IdOwnerProfile
import com.example.gamifiedroadsafetyawareness.ui.screens.IdVerificationScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.LoginScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.ProfileScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.SettingsScreen
import com.example.gamifiedroadsafetyawareness.ui.screens.SignUpScreen
import com.example.gamifiedroadsafetyawareness.ui.theme.GamifiedRoadSafetyAwarenessTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Stand-in application for layout tests. It never starts the app's real Firebase project:
 * Firebase is set up with a made-up demo project whose servers are 127.0.0.1 port 1, where nothing
 * listens, so no request leaves this computer and no production data is read or written.
 */
class LayoutTestApp : Application() {
    override fun onCreate() {
        super.onCreate()
        DateTimeService.init(this)
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(
                this,
                FirebaseOptions.Builder()
                    .setProjectId("demo-layout-tests")
                    .setApplicationId("1:000000000000:android:0000000000000000")
                    .setApiKey("demo-offline-key")
                    .setStorageBucket("demo-layout-tests.appspot.com")
                    .build()
            )
            runCatching { FirebaseAuth.getInstance().useEmulator("127.0.0.1", 1) }
            runCatching { FirebaseFirestore.getInstance().useEmulator("127.0.0.1", 1) }
            runCatching { FirebaseFunctions.getInstance("asia-southeast1").useEmulator("127.0.0.1", 1) }
            runCatching { com.google.firebase.storage.FirebaseStorage.getInstance().useEmulator("127.0.0.1", 1) }
        }
    }
}

data class TestDevice(val name: String, val widthDp: Int, val heightDp: Int, val fontScale: Float) {
    override fun toString() = "$name ${widthDp}x${heightDp}dp font ${fontScale}x"
}

/**
 * Renders real screens on simulated phones (small 320 dp to large 430 dp, portrait and landscape,
 * normal and enlarged system font) and fails if a screen crashes, if any label, button or field
 * extends past the screen edges, or if text is cut off without an ellipsis.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(application = LayoutTestApp::class, qualifiers = "w900dp-h1100dp")
// Real text measurement (Skia), so "cut off" checks reflect what a phone would draw.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenLayoutTest(private val device: TestDevice) {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun devices(): List<Array<Any>> {
            val sizes = listOf(
                Triple("small", 320, 640),
                Triple("standard", 360, 800),
                Triple("large", 412, 915),
                Triple("xlarge", 430, 932),
                Triple("landscape", 800, 360)
            )
            val list = mutableListOf<TestDevice>()
            for ((name, w, h) in sizes) {
                list += TestDevice(name, w, h, 1.0f)
                list += TestDevice(name, w, h, 1.3f)
            }
            list += TestDevice("small", 320, 640, 2.0f)
            return list.map { arrayOf<Any>(it) }
        }
    }

    @get:Rule val compose = createComposeRule()

    private val app get() = RuntimeEnvironment.getApplication()

    @Composable
    private fun OnDevice(content: @Composable () -> Unit) {
        val base = LocalConfiguration.current
        val config = Configuration(base).apply {
            screenWidthDp = device.widthDp
            screenHeightDp = device.heightDp
            orientation = if (device.widthDp > device.heightDp) Configuration.ORIENTATION_LANDSCAPE else Configuration.ORIENTATION_PORTRAIT
            fontScale = device.fontScale
        }
        val density = LocalDensity.current
        CompositionLocalProvider(
            LocalConfiguration provides config,
            LocalDensity provides Density(density.density, device.fontScale)
        ) {
            GamifiedRoadSafetyAwarenessTheme(darkTheme = false) {
                Box(Modifier.requiredSize(device.widthDp.dp, device.heightDp.dp).testTag("viewport")) {
                    Surface(color = MaterialTheme.colorScheme.background) { content() }
                }
            }
        }
    }

    private fun check(screen: String, content: @Composable () -> Unit) {
        compose.mainClock.autoAdvance = false // some screens animate forever
        compose.setContent { OnDevice(content) }
        compose.mainClock.advanceTimeBy(3_000)
        compose.waitForIdle()

        val viewport = compose.onNodeWithTag("viewport").fetchSemanticsNode().boundsInRoot
        val problems = mutableListOf<String>()
        visit(compose.onRoot(useUnmergedTree = true).fetchSemanticsNode(), viewport, false, problems)
        if (problems.isNotEmpty()) {
            fail("$screen on $device:\n" + problems.distinct().joinToString("\n") { "  - $it" })
        }
    }

    private fun visit(node: SemanticsNode, viewport: Rect, inHorizontalScroll: Boolean, problems: MutableList<String>) {
        val config = node.config
        val scrollsSideways = inHorizontalScroll || config.contains(SemanticsProperties.HorizontalScrollAxisRange)
        val text = config.getOrNull(SemanticsProperties.Text)?.joinToString(" ")
            ?: config.getOrNull(SemanticsProperties.EditableText)?.text
        val label = text ?: config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ")
        val interesting = label != null || config.contains(SemanticsActions.OnClick)
        val b = node.boundsInRoot

        if (interesting && !scrollsSideways && b.width > 0f && b.height > 0f) {
            val tolerance = 1f
            if (b.left < viewport.left - tolerance || b.right > viewport.right + tolerance) {
                val px = maxOf(viewport.left - b.left, b.right - viewport.right)
                problems += "\"${label ?: "(button)"}\" sticks out past the screen edge by ${px.toInt()} px"
            }
        }

        if (text != null && config.contains(SemanticsActions.GetTextLayoutResult)) {
            val results = mutableListOf<TextLayoutResult>()
            config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
            for (r in results) {
                if (r.layoutInput.overflow != TextOverflow.Clip || scrollsSideways) continue
                // Real clipping only: a line wider than the space the text was given, or more
                // lines than fit (height or maxLines) without an ellipsis to show it.
                val widest = (0 until r.lineCount).maxOfOrNull { r.getLineRight(it) - r.getLineLeft(it) } ?: 0f
                val tooWide = widest > r.size.width + 1f
                val tooTall = r.multiParagraph.didExceedMaxLines || r.multiParagraph.height > r.size.height + 1f
                if (tooWide || tooTall) {
                    problems += "\"${text.take(60)}\" is cut off (no ellipsis)"
                }
            }
        }

        node.children.forEach { visit(it, viewport, scrollsSideways, problems) }
    }

    private val auth by lazy { AuthManager(app) }

    @Test fun login() = check("Login") { LoginScreen(onLoginSuccess = { _, _, _ -> }, onNavigateToSignUp = {}, authManager = auth) }

    @Test fun signUp() = check("Sign up") { SignUpScreen(onSignUpSuccess = { _, _, _ -> }, onNavigateToLogin = {}, authManager = auth) }

    @Test fun profile() = check("Profile") {
        ProfileScreen(displayName = "Juan Dela Cruz", username = "juan_test", role = UserRole.USER, memberSince = 1_700_000_000_000L, onLogout = {})
    }

    @Test fun settings() = check("Settings") {
        SettingsScreen(currentLanguage = "en", onLanguageChange = {}, onNavigateToAccountSecurity = {}, onLogout = {}, onBackClick = {})
    }

    @Test fun adminSettings() = check("Admin settings") {
        SettingsScreen(isAdmin = true, currentLanguage = "en", onLanguageChange = {}, onNavigateToAccountSecurity = {}, onLogout = {}, onBackClick = {})
    }

    @Test fun accountSecurity() = check("Account & Security") {
        AccountSecurityScreen(currentDisplayName = "Juan Dela Cruz", authManager = auth, username = "juan_test", onLogout = {}, onBackClick = {})
    }

    @Test fun dashboard() = check("Dashboard") {
        DashboardScreen(userName = "Juan Dela Cruz", onLaunchSimulation = {}, onNavigateToGamification = {}, onNavigateToAnalytics = {})
    }

    @Test fun learn() = check("Learn") { AssessmentScreen(username = "juan_test", onLaunchSimulation = {}, onBackClick = {}) }

    @Test fun adminDashboard() = check("Admin dashboard") { AdminDashboardScreen(adminName = "Officer Test", authManager = auth, onLogout = {}) }

    @Test fun adminManagement() = check("Admin management") {
        AdminManagementScreen(onManageUsers = {}, onManageModules = {}, onSuperAdminSecurity = {})
    }

    @Test fun userManagement() = check("User management") {
        AdminUserManagementScreen(authManager = auth, currentAdminUsername = "admin", onViewFullHistory = {}, onBackClick = {})
    }

    @Test fun auditTrail() = check("Audit trail") { AuditDashboardScreen(onBackClick = {}) }

    @Test fun idVerification() = check("ID verification") {
        IdVerificationScreen(
            username = "juan_test",
            owner = IdOwnerProfile("Juan", "Santos", "Dela Cruz", java.time.LocalDate.of(2005, 3, 14)),
            onRelogin = {}
        )
    }

    @Test fun adminIdVerification() = check("Admin ID verification") { AdminIdVerificationScreen(username = "admin", onRelogin = {}) }
}
