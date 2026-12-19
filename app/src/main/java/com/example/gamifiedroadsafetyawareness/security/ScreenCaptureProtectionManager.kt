package com.example.gamifiedroadsafetyawareness.security

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.Window
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Centralized manager for Android native screenshot and screen-recording protection
 * (`WindowManager.LayoutParams.FLAG_SECURE`) across RoadSafe AI's protected modules.
 *
 * Protected modules:
 * - Quiz & Assessment (`quiz_taking`, `assessment`, `knowledge_levels`)
 * - Driving Simulation & Feedback (`simulation`, `feedback`)
 * - Assessment Results & Answer Reviews (`module_summary`, `module_review`)
 */
object ScreenCaptureProtectionManager {

    const val PROTECTION_NOTICE_MESSAGE =
        "Screen capture protection is enabled. Screenshots and screen recording are restricted during this activity."

    private val protectedRoutes: Set<String> = setOf(
        "quiz_taking",
        "assessment",
        "knowledge_levels",
        "simulation",
        "feedback",
        "module_summary",
        "module_review",
        // Identity documents must never end up in screenshots or screen recordings.
        "id_verification",
        "admin_id_verification"
    )

    /**
     * Returns true if the given navigation route displays protected quiz, assessment,
     * simulation, or result/review content.
     */
    fun isProtectedRoute(route: String?): Boolean {
        if (route.isNullOrBlank()) return false
        return route in protectedRoutes
    }

    /**
     * Applies or clears `WindowManager.LayoutParams.FLAG_SECURE` on the given [Window].
     */
    fun applyWindowProtection(window: Window?, enabled: Boolean) {
        if (window == null) return
        val currentlySecure = isWindowProtected(window)
        if (enabled && !currentlySecure) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else if (!enabled && currentlySecure) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    /**
     * Returns true if `WindowManager.LayoutParams.FLAG_SECURE` is currently set on [window].
     */
    fun isWindowProtected(window: Window?): Boolean {
        if (window == null) return false
        return (window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE) != 0
    }

    /**
     * Resolves the hosting [Activity] from any Compose [Context].
     */
    tailrec fun findActivity(context: Context?): Activity? = when (context) {
        is Activity -> context
        is ContextWrapper -> findActivity(context.baseContext)
        else -> null
    }
}

/**
 * Lifecycle-aware composable effect that keeps `FLAG_SECURE` synchronized with
 * [isProtected] across navigation, recomposition, rotation, and background/foreground transitions.
 */
@Composable
fun ScreenCaptureProtectionEffect(isProtected: Boolean) {
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(view, lifecycleOwner, isProtected) {
        val window = ScreenCaptureProtectionManager.findActivity(view.context)?.window
        ScreenCaptureProtectionManager.applyWindowProtection(window, isProtected)

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START || event == Lifecycle.Event.ON_RESUME) {
                ScreenCaptureProtectionManager.applyWindowProtection(
                    ScreenCaptureProtectionManager.findActivity(view.context)?.window,
                    isProtected
                )
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (!isProtected) {
                ScreenCaptureProtectionManager.applyWindowProtection(window, false)
            }
        }
    }
}

/**
 * Applies `FLAG_SECURE` to a Jetpack Compose `Dialog` window (which has its own
 * separate Android [Window] independent of the host Activity's window).
 */
@Composable
fun SecureDialogWindowEffect(enabled: Boolean = true) {
    val view = LocalView.current
    SideEffect {
        val dialogWindow = (view.parent as? DialogWindowProvider)?.window
        ScreenCaptureProtectionManager.applyWindowProtection(dialogWindow, enabled)
    }
}
