package com.krishna.duelapp
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.io.File
import java.util.zip.ZipInputStream

class WorkProfileCloneActivity : Activity() {
    private var pendingBundle: File? = null
    private var pendingPackage = ""
    private var pendingName = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(LinearLayout(this).apply {
            gravity = Gravity.CENTER
            addView(TextView(this@WorkProfileCloneActivity).apply {
                text = "DUEL APP\nPreparing installation in Work Profile…"; textSize = 18f
                gravity = Gravity.CENTER; setPadding(28, 28, 28, 28)
            }, LinearLayout.LayoutParams(-1, -1))
        })
        pendingBundle = savedInstanceState?.getString("bundle_path")?.let { File(it) }
        pendingPackage = savedInstanceState?.getString("package") ?: ""
        pendingName = savedInstanceState?.getString("name") ?: ""
        if (pendingBundle == null) receiveShare(intent) else continueInstall()
    }
    override fun onSaveInstanceState(outState: Bundle) {
        pendingBundle?.let { outState.putString("bundle_path", it.absolutePath) }
        outState.putString("package", pendingPackage); outState.putString("name", pendingName)
        super.onSaveInstanceState(outState)
    }
    private fun receiveShare(request: Intent?) {
        if (request?.action != Intent.ACTION_SEND) { finishWithMessage("Open the selected app from DUEL APP in your Personal Profile."); return }
        pendingPackage = request.getStringExtra(Intent.EXTRA_TEXT)?.trim().orEmpty()
        pendingName = request.getStringExtra(Intent.EXTRA_SUBJECT)?.trim().orEmpty().ifBlank { pendingPackage }
        if (!pendingPackage.matches(Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+"))) { finishWithMessage("Invalid app selection."); return }
        val uri = request.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
        if (uri == null) { finishWithMessage("The app APK bundle was not shared."); return }
        try {
            val file = File(cacheDir, "incoming_${System.currentTimeMillis()}.zip")
            contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { input.copyTo(it) } }
                ?: throw IllegalStateException("Cannot read shared APK bundle")
            pendingBundle = file; continueInstall()
        } catch (e: Exception) { finishWithMessage("Could not receive APK bundle: " + (e.message ?: "Unknown error")) }
    }
    private fun continueInstall() {
        if (pendingBundle?.isFile != true) { finishWithMessage("APK bundle is missing. Please try Clone again."); return }
        if (!packageManager.canRequestPackageInstalls()) {
            val settings = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName"))
            try { startActivityForResult(settings, 620) }
            catch (e: Exception) { finishWithMessage("Allow DUEL APP to install apps in Work Profile in Android Settings.") }
            return
        }
        installBundle()
    }
    @Deprecated("Deprecated by Android")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 620) {
            if (packageManager.canRequestPackageInstalls()) installBundle()
            else finishWithMessage("Install unknown apps permission was not enabled for DUEL APP.")
        }
    }
    private fun installBundle() {
        val bundle = pendingBundle ?: run { finishWithMessage("APK bundle missing."); return }
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
        params.setAppPackageName(pendingPackage)
        var session: PackageInstaller.Session? = null
        try {
            val installer = packageManager.packageInstaller
            val sessionId = installer.createSession(params); val installSession = installer.openSession(sessionId); session = installSession
            ZipInputStream(bundle.inputStream().buffered()).use { zip ->
                var entry = zip.nextEntry; var count = 0
                while (entry != null) {
                    val name = entry.name
                    if (name.endsWith(".apk") && !name.contains("/") && !name.contains("\\")) {
                        installSession.openWrite(name, 0, -1).use { output -> zip.copyTo(output); installSession.fsync(output) }
                        count++
                    }
                    zip.closeEntry(); entry = zip.nextEntry
                }
                if (count == 0) throw IllegalStateException("No APK files found in bundle")
            }
            val callback = Intent(this, InstallStatusReceiver::class.java).setAction(InstallStatusReceiver.ACTION_INSTALL_STATUS)
            val pending = android.app.PendingIntent.getBroadcast(this, sessionId, callback,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_MUTABLE)
            installSession.commit(pending.intentSender)
            Toast.makeText(this, "Android installation confirmation will appear. Approve it to finish cloning.", Toast.LENGTH_LONG).show()
            finish()
        } catch (e: Exception) { finishWithMessage("Installation could not start: " + (e.message ?: "Unknown error")) }
        finally { try { session?.close() } catch (_: Exception) { } }
    }
    private fun finishWithMessage(message: String) { Toast.makeText(this, message, Toast.LENGTH_LONG).show(); finish() }
}
