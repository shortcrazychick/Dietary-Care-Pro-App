package com.example.data.model

import org.json.JSONArray
import org.json.JSONObject

enum class FeatureModule(
    val displayName: String,
    val description: String,
    val category: String
) {
    DAILY_SPARK_KUDOS(
        displayName = "Daily Spark & Kudos",
        description = "Daily quotes, fun facts, background themes, and team shout-outs",
        category = "Culture"
    ),
    TEMPERATURE_LOGS(
        displayName = "Temperature Logs",
        description = "Cooler, freezer, cooking, hot-holding & dish machine temperature logs",
        category = "Safety Logs"
    ),
    SANITATION_PPM(
        displayName = "Sanitation PPM Logs",
        description = "3-compartment sink and sanitizer bucket PPM verification logs",
        category = "Safety Logs"
    ),
    CLEANING_SCHEDULE(
        displayName = "Cleaning Schedules",
        description = "Daily, weekly, monthly, and as-needed kitchen cleaning checklists",
        category = "Operations"
    ),
    SHIFT_HUB(
        displayName = "Shifts & Time-Off",
        description = "Weekly work schedules, open shifts, and time-off requests",
        category = "Staffing"
    ),
    REGULATIONS_MANUAL(
        displayName = "State Health & Manuals",
        description = "50-state health codes, food safety rules, and dietary SOP manuals",
        category = "Compliance"
    ),
    TEAM_CHAT(
        displayName = "Team Chat & Alerts",
        description = "Department chat channels and viewing broadcast alerts",
        category = "Communication"
    ),
    EMERGENCY_ALERTS_POST(
        displayName = "Post Emergency Alerts",
        description = "Permission to publish urgent department-wide emergency alerts",
        category = "Communication"
    ),
    MY_PROFILE(
        displayName = "Profile & Settings",
        description = "Personal profile details, schedule tab, webinars, and PIN settings",
        category = "Account"
    )
}

data class RoleAccessPolicy(
    val employeeAllowed: Set<FeatureModule> = FeatureModule.values().toSet(),
    val managerAllowed: Set<FeatureModule> = FeatureModule.values().toSet(),
    val managerCanOpenAdminHub: Boolean = true,
    val userOverrides: Map<String, Set<FeatureModule>> = emptyMap(),
    val userAdminHubOverrides: Map<String, Boolean> = emptyMap()
) {
    fun canAccess(user: UserAccount?, module: FeatureModule): Boolean {
        if (user == null) return false
        if (user.isAdminAccount) return true
        userOverrides[user.id]?.let { overrideSet ->
            return module in overrideSet
        }
        return if (user.role == UserRole.MANAGER) {
            module in managerAllowed
        } else {
            module in employeeAllowed
        }
    }

    fun canOpenAdminHub(user: UserAccount?): Boolean {
        if (user == null) return false
        if (user.isAdminAccount) return true
        if (user.role != UserRole.MANAGER) return false
        return userAdminHubOverrides[user.id] ?: managerCanOpenAdminHub
    }

    fun hasCustomOverride(userId: String): Boolean =
        userOverrides.containsKey(userId) || userAdminHubOverrides.containsKey(userId)

    fun effectiveModulesForUser(user: UserAccount): Set<FeatureModule> {
        if (user.isAdminAccount) return FeatureModule.values().toSet()
        return userOverrides[user.id]
            ?: if (user.role == UserRole.MANAGER) managerAllowed else employeeAllowed
    }

    fun toJson(): String {
        val root = JSONObject()
        root.put("employeeAllowed", JSONArray(employeeAllowed.map { it.name }))
        root.put("managerAllowed", JSONArray(managerAllowed.map { it.name }))
        root.put("managerCanOpenAdminHub", managerCanOpenAdminHub)

        val overridesObj = JSONObject()
        userOverrides.forEach { (userId, modules) ->
            overridesObj.put(userId, JSONArray(modules.map { it.name }))
        }
        root.put("userOverrides", overridesObj)

        val adminOverridesObj = JSONObject()
        userAdminHubOverrides.forEach { (userId, allowed) ->
            adminOverridesObj.put(userId, allowed)
        }
        root.put("userAdminHubOverrides", adminOverridesObj)
        return root.toString()
    }

    companion object {
        val ALL_MODULES: Set<FeatureModule> = FeatureModule.values().toSet()

        fun fromJson(raw: String?): RoleAccessPolicy {
            if (raw.isNullOrBlank()) return RoleAccessPolicy()
            return runCatching {
                val root = JSONObject(raw)
                val emp = parseModuleSet(root.optJSONArray("employeeAllowed")) ?: ALL_MODULES
                val mgr = parseModuleSet(root.optJSONArray("managerAllowed")) ?: ALL_MODULES
                val mgrAdminHub = root.optBoolean("managerCanOpenAdminHub", true)

                val overrides = mutableMapOf<String, Set<FeatureModule>>()
                root.optJSONObject("userOverrides")?.let { obj ->
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val set = parseModuleSet(obj.optJSONArray(key)) ?: emptySet()
                        overrides[key] = set
                    }
                }

                val adminHubOverrides = mutableMapOf<String, Boolean>()
                root.optJSONObject("userAdminHubOverrides")?.let { obj ->
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        adminHubOverrides[key] = obj.optBoolean(key, true)
                    }
                }

                RoleAccessPolicy(
                    employeeAllowed = emp,
                    managerAllowed = mgr,
                    managerCanOpenAdminHub = mgrAdminHub,
                    userOverrides = overrides,
                    userAdminHubOverrides = adminHubOverrides
                )
            }.getOrDefault(RoleAccessPolicy())
        }

        private fun parseModuleSet(arr: JSONArray?): Set<FeatureModule>? {
            if (arr == null) return null
            val out = mutableSetOf<FeatureModule>()
            for (i in 0 until arr.length()) {
                val name = arr.optString(i)
                FeatureModule.values().firstOrNull { it.name == name }?.let { out.add(it) }
            }
            return out
        }
    }
}
