package com.example.gamifiedroadsafetyawareness

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.gamifiedroadsafetyawareness.ui.ProvideLocalizedContext
import com.example.gamifiedroadsafetyawareness.ui.screens.IdOwnerProfile
import com.example.gamifiedroadsafetyawareness.ui.screens.IdVerificationScreen
import com.example.gamifiedroadsafetyawareness.ui.theme.GamifiedRoadSafetyAwarenessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Regression test for the crash "No ActivityResultRegistryOwner was provided via
 * LocalActivityResultRegistryOwner" when opening ID Verification: the language wrapper replaced
 * LocalContext with a context that was not linked to the Activity.
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = LayoutTestApp::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LocalizedContextTest {

    @get:Rule val compose = createComposeRule()

    @Test fun activityStaysReachableInsideLanguageWrapper() {
        var owner: Any? = null
        var language: String? = null
        compose.setContent {
            ProvideLocalizedContext(languageCode = "tl") {
                owner = LocalActivityResultRegistryOwner.current
                language = LocalContext.current.resources.configuration.locales[0].language
            }
        }
        compose.waitForIdle()
        assertNotNull("Activity result owner must be found through the localized context", owner)
        assertEquals("tl", language)
    }

    @Test fun idVerificationOpensInsideLanguageWrapper() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            GamifiedRoadSafetyAwarenessTheme(darkTheme = false) {
                ProvideLocalizedContext(languageCode = "en") {
                    IdVerificationScreen(
                        username = "juan_test",
                        owner = IdOwnerProfile("Juan", null, "Dela Cruz", java.time.LocalDate.of(2005, 3, 14)),
                        onRelogin = {}
                    )
                }
            }
        }
        compose.mainClock.advanceTimeBy(2_000)
        compose.waitForIdle() // threw IllegalStateException before the fix
    }
}
