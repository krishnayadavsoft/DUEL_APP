package com.krishna.duelapp

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class AccountProfile(
    val id: String,
    val name: String,
    val createdAt: Long,
    val dataDirectory: File
)

/**
 * Manages isolated host-side profile directories for future virtualization integration.
 * These profiles are NOT Android user accounts and cannot run third-party APKs by themselves.
 */
class VirtualAccountManager(context: Context) {
    private val appContext = context.applicationContext
    private val root = File(appContext.filesDir, "virtual_accounts").apply { mkdirs() }
    private val prefs = appContext.getSharedPreferences("virtual_account_profiles", Context.MODE_PRIVATE)

    @Synchronized
    fun list(): List<AccountProfile> {
        val raw = prefs.getString(KEY_ITEMS, "[]") ?: "[]"
        val array = try { JSONArray(raw) } catch (_: Exception) { JSONArray() }
        val base = root.canonicalFile
        val profiles = (0 until array.length()).mapNotNull { index ->
            val obj = array.optJSONObject(index) ?: return@mapNotNull null
            val id = obj.optString("id")
            if (!id.matches(ID_PATTERN)) return@mapNotNull null
            val dir = File(root, id)
            if (dir.canonicalFile.parentFile != base) return@mapNotNull null
            AccountProfile(
                id = id,
                name = obj.optString("name", "Account").take(MAX_NAME_LENGTH),
                createdAt = obj.optLong("createdAt", 0L),
                dataDirectory = dir
            )
        }
        return profiles
    }

    @Synchronized
    fun ensureDefault(): AccountProfile {
        val existing = list()
        if (existing.isNotEmpty()) {
            if (selectedId() !in existing.map { it.id }) select(existing.first().id)
            existing.forEach { it.dataDirectory.mkdirs() }
            return existing.first { it.id == selectedId() }
        }
        return create("Account 1")
    }

    @Synchronized
    fun create(name: String): AccountProfile {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "Account name is required" }
        require(cleanName.length <= MAX_NAME_LENGTH) { "Account name must be 24 characters or less" }
        require(list().size < MAX_ACCOUNTS) { "Maximum 5 account profiles allowed" }
        val id = UUID.randomUUID().toString()
        val directory = File(root, id)
        check(directory.mkdirs()) { "Could not create private account storage" }
        val profile = AccountProfile(id, cleanName, System.currentTimeMillis(), directory)
        try {
            save(list() + profile)
            if (selectedId().isBlank()) select(id)
            return profile
        } catch (error: Exception) {
            directory.deleteRecursively()
            throw error
        }
    }

    @Synchronized
    fun select(id: String): Boolean {
        if (list().none { it.id == id }) return false
        return prefs.edit().putString(KEY_SELECTED, id).commit()
    }

    fun selectedId(): String = prefs.getString(KEY_SELECTED, "") ?: ""

    @Synchronized
    fun rename(id: String, name: String): Boolean {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "Account name is required" }
        require(cleanName.length <= MAX_NAME_LENGTH) { "Account name must be 24 characters or less" }
        val current = list()
        if (current.none { it.id == id }) return false
        save(current.map { if (it.id == id) it.copy(name = cleanName) else it })
        return true
    }

    @Synchronized
    fun delete(id: String): Boolean {
        val current = list()
        if (current.size <= 1) throw IllegalStateException("At least one account profile must remain")
        val target = current.firstOrNull { it.id == id } ?: return false
        val base = root.canonicalFile
        val dir = target.dataDirectory.canonicalFile
        require(dir.parentFile == base && dir.name == id) { "Invalid account storage path" }
        val remaining = current.filterNot { it.id == id }
        save(remaining)
        if (selectedId() == id) select(remaining.first().id)
        if (dir.exists() && !dir.deleteRecursively()) {
            throw IllegalStateException("Profile removed, but its private data could not be fully deleted")
        }
        return true
    }

    private fun save(profiles: List<AccountProfile>) {
        val array = JSONArray()
        profiles.forEach { profile ->
            array.put(JSONObject().apply {
                put("id", profile.id)
                put("name", profile.name)
                put("createdAt", profile.createdAt)
            })
        }
        check(prefs.edit().putString(KEY_ITEMS, array.toString()).commit()) {
            "Could not save account profiles"
        }
    }

    private companion object {
        const val KEY_ITEMS = "profiles"
        const val KEY_SELECTED = "selected_id"
        const val MAX_ACCOUNTS = 5
        const val MAX_NAME_LENGTH = 24
        val ID_PATTERN = Regex("[0-9a-fA-F-]{36}")
    }
}
