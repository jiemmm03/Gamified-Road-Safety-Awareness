package com.example.gamifiedroadsafetyawareness.auth

enum class UserRole(val backendValue: String, val displayLabel: String) {
    USER("user", "Driver / Learner (USER)"),
    ADMIN("admin", "Traffic Officer (ADMIN)"),
    SUPER_ADMIN("super_admin", "Super Administrator (SUPER ADMIN)");

    val isAdminRole: Boolean
        get() = this == ADMIN || this == SUPER_ADMIN

    companion object {
        /**
         * Safely parses the canonical role string. Returns null if the value is invalid/unrecognized.
         */
        fun parseRoleOrNull(raw: String?): UserRole? {
            if (raw.isNullOrBlank()) return null
            val normalized = raw.trim().lowercase()
            return when {
                normalized == "super_admin" || normalized == "superadmin" || normalized == "chief" ||
                        raw.equals("SUPER_ADMIN", ignoreCase = true) || raw.equals("SUPER ADMIN", ignoreCase = true) -> SUPER_ADMIN
                normalized == "admin" || normalized == "traffic_officer" || normalized == "officer" ||
                        raw.equals("ADMIN", ignoreCase = true) -> ADMIN
                normalized == "user" || normalized == "driver" || normalized == "learner" ||
                        raw.equals("USER", ignoreCase = true) -> USER
                else -> null
            }
        }

        fun fromRoleString(raw: String?): UserRole {
            return parseRoleOrNull(raw) ?: USER
        }

        fun getDisplayRoleName(role: UserRole): String = when (role) {
            SUPER_ADMIN -> "Super Administrator (SUPER ADMIN)"
            ADMIN -> "Traffic Officer (ADMIN)"
            USER -> "Driver / Learner (USER)"
        }

        fun getFriendlyTitle(role: UserRole): String = when (role) {
            SUPER_ADMIN -> "Super Administrator"
            ADMIN -> "Traffic Officer"
            USER -> "Driver / Learner"
        }
    }
}


