package com.krishna.duelapp

import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.OpenableColumns
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class ImportedApk(
    val id: String,
    val label: String,
    val packageName: String,
    val fileName: String
)

/**
 * Copies selected APKs into app-private storage and records basic package metadata.
 * This is staging only; Android's public SDK cannot install an APK into a virtual
 * container without a real virtualization runtime.
 */
class ApkImportManager(private val context: Context) {
    private val directory = File(context.filesDir, "staged_apks").apply { mkdirs() }
    private val preferences = context.getSharedPreferences("staged_apk_index", Context.MODE_PRIVATE)

    fun import(uri: Uri): ImportedApk {
        val id = UUID.randomUUID().toString()
        val destination = File(directory, "$id.apk")
        context.contentResolver.openInputStream(uri)?.use { input ->
            destination.outputStream().use { output -> input.copyTo(output) }
        } ?: throw IllegalStateException("Selected file could not be opened")

        val packageInfo = context.packageManager.getPackageArchiveInfo(destination.absolutePath, 0)
            ?: run {
                destination.delete()
                throw IllegalArgumentException("Selected file is not a valid Android APK")
            }
        val appInfo = packageInfo.applicationInfo
        appInfo?.sourceDir = destination.absolutePath
        appInfo?.publicSourceDir = destination.absolutePath
        val label = appInfo?.loadLabel(context.packageManager)?.toString()
            ?.takeIf { it.isNotBlank() } ?: packageInfo.packageName
        val item = ImportedApk(id, label, packageInfo.packageName, destination.name)
        val current = list().toMutableList()
        current.add(item)
        save(current)
        return item
    }

    fun list(): List<ImportedApk> {
        val raw = preferences.getString("items", "[]") ?: "[]"
        val array = JSONArray(raw)
        return (0 until array.length()).mapNotNull { index ->
            val obj = array.optJSONObject(index) ?: return@mapNotNull null
            ImportedApk(
                id = obj.optString("id"),
                label = obj.optString("label"),
                packageName = obj.optString("packageName"),
                fileName = obj.optString("fileName")
            ).takeIf { File(directory, it.fileName).isFile }
        }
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
}
