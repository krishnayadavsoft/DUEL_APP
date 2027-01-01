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
        val seen = HashSet<String>()
        return (0 until array.length()).mapNotNull { index ->
            val obj = array.optJSONObject(index) ?: return@mapNotNull null
            val id = obj.optString("id")
            if (!id.matches(ID_PATTERN) || !seen.add(id)) return@mapNotNull null
            val dir = File(root, id)
            if (dir.canonicalFile.parentFile != base) return@mapNotNull null
            val cleanName = obj.optString("name", "Account").trim().take(MAX_NAME_LENGTH)
            AccountProfile(
                id = id,
                name = cleanName.ifBlank { "Account" },
                createdAt = obj.optLong("createdAt", 0L).coerceAtLeast(0L),
                dataDirectory = dir
            )
        }
    }

    @Synchronized
    fun ensureDefault(): AccountProfile {
        val existing = list()
        if (existing.isEmpty()) return create("Account 1")
        val selected = existing.firstOrNull { it.id == selectedId() } ?: existing.first()
        check(selected.dataDirectory.exists() || selected.dataDirectory.mkdirs()) {
            "Could not restore private account storage"
        }
        if (selectedId() != selected.id) {
            check(select(selected.id)) { "Could not save selected account" }
        }
        existing.filterNot { it.id == selected.id }.forEach {
            check(it.dataDirectory.exists() || it.dataDirectory.mkdirs()) {
                "Could not restore account storage"
            }
        }
        return selected
    }

    @Synchronized
    fun create(name: String): AccountProfile {
        val cleanName = validateName(name)
        val existing = list()
        require(existing.size < MAX_ACCOUNTS) { "Maximum 5 account profiles allowed" }
        val id = UUID.randomUUID().toString()
        val directory = File(root, id)
        check(directory.mkdirs()) { "Could not create private account storage" }
        val profile = AccountProfile(id, cleanName, System.currentTimeMillis(), directory)
        val editor = prefs.edit().putString(KEY_ITEMS, encode(existing + profile))
        if (selectedId().isBlank() || existing.none { it.id == selectedId() }) {
            editor.putString(KEY_SELECTED, id)
        }
        if (!editor.commit()) {
            directory.deleteRecursively()
            throw IllegalStateException("Could not save account profile")
        }
        return profile
    }

    @Synchronized
    fun select(id: String): Boolean {
        if (list().none { it.id == id }) return false
        return prefs.edit().putString(KEY_SELECTED, id).commit()
    }

    fun selectedId(): String = prefs.getString(KEY_SELECTED, "") ?: ""

    @Synchronized
    fun rename(id: String, name: String): Boolean {
        val cleanName = validateName(name)
        val current = list()
        if (current.none { it.id == id }) return false
        val updated = current.map { if (it.id == id) it.copy(name = cleanName) else it }
        check(prefs.edit().putString(KEY_ITEMS, encode(updated)).commit()) {
            "Could not save renamed account"
        }
        return true
    }

    @Synchronized
    fun delete(id: String): Boolean {
        val current = list()
        require(current.size > 1) { "At least one account profile must remain" }
        val target = current.firstOrNull { it.id == id } ?: return false
        val base = root.canonicalFile
        val dir = target.dataDirectory.canonicalFile
        require(dir.parentFile == base && dir.name == id) { "Invalid account storage path" }

        // Rename to a private tombstone first, so a failed metadata commit can roll back.
        val tombstone = File(root, ".deleting-$id")
        check(!tombstone.exists()) { "A profile cleanup operation is already pending" }
        if (dir.exists()) check(dir.renameTo(tombstone)) { "Could not prepare profile deletion" }

        val remaining = current.filterNot { it.id == id }
        val nextSelected = if (selectedId() == id) remaining.first().id else selectedId()
        val committed = prefs.edit()
            .putString(KEY_ITEMS, encode(remaining))
            .putString(KEY_SELECTED, nextSelected)
            .commit()
        if (!committed) {
            if (tombstone.exists()) tombstone.renameTo(dir)
            throw IllegalStateException("Could not save profile deletion")
        }
        if (tombstone.exists() && !tombstone.deleteRecursively()) {
            throw IllegalStateException("Profile removed, but its private data cleanup is incomplete")
        }
        return true
    }

    private fun validateName(name: String): String {
        val clean = name.trim()
        require(clean.isNotEmpty()) { "Account name is required" }
        require(clean.length <= MAX_NAME_LENGTH) { "Account name must be 24 characters or less" }
        return clean
    }

    private fun encode(profiles: List<AccountProfile>): String {
        val array = JSONArray()
        profiles.forEach { profile ->
            array.put(JSONObject().apply {
                put("id", profile.id)
                put("name", profile.name)
                put("createdAt", profile.createdAt)
            })
        }
        return array.toString()
    }

    private companion object {
        const val KEY_ITEMS = "profiles"
        const val KEY_SELECTED = "selected_id"
        const val MAX_ACCOUNTS = 5
        const val MAX_NAME_LENGTH = 24
        val ID_PATTERN = Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")
    }
}
