package com.krishna.duelapp

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class ImportedApk(
    val id: String,
    val label: String,
    val packageName: String,
    val fileName: String,
    val sizeBytes: Long
)

/**
 * Private APK staging only. It does not install apps into a virtual container.
 * Each copy is bounded in size and indexed in app-private preferences.
 */
class ApkImportManager(private val context: Context) {
    private val directory = File(context.filesDir, "staged_apks").apply { mkdirs() }
    private val preferences = context.getSharedPreferences("staged_apk_index", Context.MODE_PRIVATE)

    fun import(uri: Uri): ImportedApk {
        val id = UUID.randomUUID().toString()
        val destination = File(directory, "$id.apk")
        try {
            val input = context.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("Selected file could not be opened")
            input.use { source ->
                destination.outputStream().use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var total = 0L
                    while (true) {
                        val count = source.read(buffer)
                        if (count < 0) break
                        total += count
                        require(total <= MAX_APK_BYTES) { "APK is larger than the 200 MB import limit" }
                        output.write(buffer, 0, count)
                    }
                }
            }

            val packageInfo = context.packageManager.getPackageArchiveInfo(destination.absolutePath, 0)
                ?: throw IllegalArgumentException("Selected file is not a valid Android APK")
            val appInfo = packageInfo.applicationInfo
            appInfo?.sourceDir = destination.absolutePath
            appInfo?.publicSourceDir = destination.absolutePath
            val label = appInfo?.loadLabel(context.packageManager)?.toString()
                ?.takeIf { it.isNotBlank() } ?: packageInfo.packageName
            val item = ImportedApk(id, label, packageInfo.packageName, destination.name, destination.length())
            val current = list().toMutableList()
            current.add(item)
            save(current)
            return item
        } catch (error: Exception) {
            destination.delete()
            throw error
        }
    }

    fun list(): List<ImportedApk> {
        val raw = preferences.getString("items", "[]") ?: "[]"
        val array = JSONArray(raw)
        return (0 until array.length()).mapNotNull { index ->
            val obj = array.optJSONObject(index) ?: return@mapNotNull null
            val fileName = obj.optString("fileName")
            val file = File(directory, fileName)
            if (!file.isFile || file.parentFile != directory) return@mapNotNull null
            ImportedApk(
                id = obj.optString("id"),
                label = obj.optString("label"),
                packageName = obj.optString("packageName"),
                fileName = fileName,
                sizeBytes = file.length()
            )
        }
    }

    fun remove(id: String): Boolean {
        val current = list()
        val item = current.firstOrNull { it.id == id } ?: return false
        val remaining = current.filterNot { it.id == id }
        save(remaining)
        File(directory, item.fileName).delete()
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
            })
        }
        check(preferences.edit().putString("items", array.toString()).commit()) {
            "Could not save imported APK index"
        }
    }

    private companion object {
        const val MAX_APK_BYTES = 200L * 1024L * 1024L
    }
}
