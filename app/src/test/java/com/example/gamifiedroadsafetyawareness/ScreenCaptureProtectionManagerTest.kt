package com.example.gamifiedroadsafetyawareness

import com.example.gamifiedroadsafetyawareness.security.ScreenCaptureProtectionManager
import org.junit.Assert.*
import org.junit.Test

class ScreenCaptureProtectionManagerTest {

    @Test
    fun protectedQuizAssessmentAndSimulationRoutesEnableProtection() {
        val expectedProtected = listOf(
            "quiz_taking",
            "assessment",
            "knowledge_levels",
            "simulation",
            "feedback",
            "module_summary",
            "module_review"
        )
        expectedProtected.forEach { route ->
            assertTrue(
                "Route '$route' must have screen capture protection enabled",
                ScreenCaptureProtectionManager.isProtectedRoute(route)
            )
        }
    }

    @Test
    fun unprotectedRoutesDisableProtection() {
        val expectedUnprotected = listOf(
            "login",
            "signup",
            "dashboard",
            "profile",
            "settings",
            "admin",
            "ai_tutor",
            "",
            null
        )
        expectedUnprotected.forEach { route ->
            assertFalse(
                "Route '$route' should not have screen capture protection enabled",
                ScreenCaptureProtectionManager.isProtectedRoute(route)
            )
        }
    }

    @Test
    fun nullWindowSafetyCheckDoesNotThrow() {
        ScreenCaptureProtectionManager.applyWindowProtection(null, true)
        ScreenCaptureProtectionManager.applyWindowProtection(null, false)
        assertFalse(ScreenCaptureProtectionManager.isWindowProtected(null))
        assertTrue(ScreenCaptureProtectionManager.PROTECTION_NOTICE_MESSAGE.isNotBlank())
    }
}
