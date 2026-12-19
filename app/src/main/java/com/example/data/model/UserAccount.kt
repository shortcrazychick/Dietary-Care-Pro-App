package com.example.data.model

enum class UserRole {
    MANAGER,   // Dietary Manager & System Administrator (Full admin access)
    EMPLOYEE   // Cooks, Dietary Aides, Dishwashers
}

const val MANAGER_ACCOUNT_ID = "mgr_sarah"
const val ADMIN_ACCOUNT_ID = "admin_account"

val UserAccount.isAdminAccount: Boolean
    get() = id == ADMIN_ACCOUNT_ID

val UserAccount.isManagerAccount: Boolean
    get() = role == UserRole.MANAGER && id != ADMIN_ACCOUNT_ID

val UserAccount.accessRoleLabel: String
    get() = when {
        isAdminAccount -> "ADMIN"
        role == UserRole.MANAGER -> "MANAGER"
        else -> "STAFF"
    }

val UserAccount.accessModeDescription: String
    get() = when {
        isAdminAccount -> "Admin Access"
        role == UserRole.MANAGER -> "Manager Access"
        else -> "Employee Access"
    }

