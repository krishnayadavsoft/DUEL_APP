package com.krishna.duelapp

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.util.UUID
import java.util.zip.ZipFile

data class ImportedApk(
    val id: String,
    val label: String,
    val packageName: String,
    val fileName: String,
    val sizeBytes: Long,
    val sha256: String = "",
    val importedAt: Long = 0L
)

/** APK file staging scoped to one host profile; this does not run APKs virtually. */
class ApkImportManager(context: Context, accountId: String) {
    private val appContext = context.applicationContext
    private val accountKey = accountId.also {
        require(it.matches(ID_PATTERN)) { "Invalid account profile" }
    }
    private val accountRoot = File(appContext.filesDir, "virtual_accounts/$accountKey")
    private val directory = File(accountRoot, "staged_apks").apply {
        check(mkdirs() || isDirectory) { "Could not create profile APK storage" }
    }
    private val preferences = appContext.getSharedPreferences(
        "staged_apk_index_$accountKey", Context.MODE_PRIVATE
    )

    @Synchronized
    fun import(uri: Uri): ImportedApk {
        // Enforce profile quotas before opening/copying the source, not after consuming disk.
        val current = list()
        require(current.size < MAX_IMPORTS) { "You can store up to 20 APK files per profile" }
        val usedBytes = current.sumOf { it.sizeBytes }
        val remainingBytes = (MAX_TOTAL_BYTES - usedBytes).coerceAtLeast(0L)
        require(remainingBytes > 0L) { "Profile APK storage limit is 500 MB" }
        val id = UUID.randomUUID().toString()
        val destination = File(directory, "$id.apk")
        try {
            val input = appContext.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("Selected file could not be opened")
            val digest = MessageDigest.getInstance("SHA-256")
            input.use { source ->
                destination.outputStream().use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var total = 0L
                    while (true) {
                        val count = source.read(buffer)
                        if (count < 0) break
                        total += count
                        require(total <= MAX_APK_BYTES) { "APK is larger than the 200 MB import limit" }
                        require(total <= remainingBytes) { "Not enough profile storage remains (500 MB maximum)" }
                        digest.update(buffer, 0, count)
                        output.write(buffer, 0, count)
                    }
                }
            }
            require(destination.length() > 0L) { "Selected APK is empty" }
            // An APK is a ZIP archive containing the compiled Android manifest.
            // Check the archive before asking PackageManager to parse it.
            ZipFile(destination).use { archive ->
                require(archive.getEntry("AndroidManifest.xml") != null) {
                    "Selected file is not an Android APK (compiled manifest is missing)"
                }
            }
            val packageInfo = appContext.packageManager.getPackageArchiveInfo(destination.absolutePath, 0)
                ?: throw IllegalArgumentException("Android could not read this APK package")
            require(packageInfo.packageName.isNotBlank() && packageInfo.packageName.length <= 255) {
                "APK package name is missing or invalid"
            }
            val appInfo = packageInfo.applicationInfo
            appInfo?.sourceDir = destination.absolutePath
            appInfo?.publicSourceDir = destination.absolutePath
            val label = appInfo?.loadLabel(appContext.packageManager)?.toString()
                ?.takeIf { it.isNotBlank() } ?: packageInfo.packageName
            val item = ImportedApk(id, label, packageInfo.packageName, destination.name, destination.length())
            val updated = current.toMutableList()
            val completeItem = item.copy(
                sha256 = digest.digest().joinToString("") { "%02x".format(it) },
                importedAt = System.currentTimeMillis()
            )
            updated.add(completeItem)
            save(updated)
            return completeItem
        } catch (error: Exception) {
            destination.delete()
            throw error
        }
    }

    @Synchronized
    fun list(): List<ImportedApk> {
        val raw = preferences.getString("items", "[]") ?: "[]"
        val array = try { JSONArray(raw) } catch (_: Exception) { return emptyList() }
        val base = directory.canonicalFile
        return (0 until array.length()).mapNotNull { index ->
            val obj = array.optJSONObject(index) ?: return@mapNotNull null
            val id = obj.optString("id")
            val fileName = obj.optString("fileName")
            if (!id.matches(ID_PATTERN) || fileName != "$id.apk") return@mapNotNull null
            val file = File(directory, fileName)
            if (file.canonicalFile.parentFile != base || !file.isFile) return@mapNotNull null
            ImportedApk(
                id = id,
                label = obj.optString("label", obj.optString("packageName")),
                packageName = obj.optString("packageName"),
                fileName = fileName,
                sizeBytes = file.length(),
                sha256 = obj.optString("sha256"),
                importedAt = obj.optLong("importedAt", 0L)
            )
        }
    }

    @Synchronized
    fun remove(id: String): Boolean {
        if (!id.matches(ID_PATTERN)) return false
        val current = list()
        val item = current.firstOrNull { it.id == id } ?: return false
        val remaining = current.filterNot { it.id == id }
        val file = File(directory, item.fileName)
        // Delete first: if storage cleanup fails, keep the index entry so the UI
        // can retry instead of silently orphaning an untracked APK.
        check(!file.exists() || file.delete()) { "Could not delete imported APK; it remains listed for retry" }
        save(remaining)
        return true
    }

    private fun save(items: List<ImportedApk>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(JSONObject().apply {
                put("id", item.id)
                put("label", item.label)
                put("packageName", item.packageName)
                put("fileName", item.fileName)
                put("sha256", item.sha256)
                put("importedAt", item.importedAt)
            })
        }
        check(preferences.edit().putString("items", array.toString()).commit()) {
            "Could not save imported APK index"
        }
    }

    private companion object {
        const val MAX_APK_BYTES = 200L * 1024L * 1024L
        const val MAX_TOTAL_BYTES = 500L * 1024L * 1024L
        const val MAX_IMPORTS = 20
        val ID_PATTERN = Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")
    }
}
