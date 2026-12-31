package com.krishna.duelapp
import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import androidx.core.content.FileProvider
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class MainActivity : Activity() {
    private lateinit var list: LinearLayout
    private lateinit var status: TextView
    private lateinit var search: EditText
    private var dark = true
    private val bg get() = if (dark) Color.rgb(15,18,28) else Color.rgb(245,247,250)
    private val panel get() = if (dark) Color.rgb(29,34,48) else Color.WHITE
    private val fg get() = if (dark) Color.WHITE else Color.rgb(25,30,42)
    private val muted get() = if (dark) Color.LTGRAY else Color.DKGRAY
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); render() }
    override fun onResume() { super.onResume(); if (::status.isInitialized) updateStatus() }
    // CrossProfileApps.targetUserProfiles requires a platform-restricted permission
    // on many Android builds. Remember successful provisioning instead of relying on it.
    private fun hasWorkProfile(): Boolean =
        getSharedPreferences("duel_app_state", Context.MODE_PRIVATE)
            .getBoolean("work_profile_created", false)

    private fun render() {
        val root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(20,28,20,16); setBackgroundColor(bg) }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        content.addView(TextView(this).apply { text="DUEL APP"; textSize=27f; setTextColor(fg); typeface=Typeface.DEFAULT_BOLD })
        content.addView(TextView(this).apply { text="Work Profile App Cloner"; textSize=14f; setTextColor(muted); setPadding(0,4,0,18) })
        status = TextView(this).apply { textSize=14f; setTextColor(fg); setPadding(14,14,14,14); setBackgroundColor(panel) }
        content.addView(status, matchWrap()); updateStatus()
        addButton(content,"Set up Work Profile","Create Android's separate app space") { provisionProfile() }
        addButton(content,"Pause / Resume Work Profile","Use the Work Profile switch in Quick Settings") {
            toast("Quick Settings खोलें और Work Profile switch का उपयोग करें")
            try { startActivity(Intent(Settings.ACTION_SETTINGS)) } catch (_: Exception) { }
        }
        addButton(content,"Manage DUEL APP Notifications","Open this app's notification settings") {
            startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,packageName))
        }
        addButton(content,if(dark) "Switch to Light Mode" else "Switch to Dark Mode","Change appearance") { dark=!dark; render() }
        content.addView(TextView(this).apply { text="Installed apps"; textSize=19f; typeface=Typeface.DEFAULT_BOLD; setTextColor(fg); setPadding(0,22,0,10) })
        search=EditText(this).apply { hint="Search installed apps"; setSingleLine(true); setTextColor(fg); setHintTextColor(muted); setPadding(14,8,14,8); setBackgroundColor(panel) }
        content.addView(search,matchWrap())
        list=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }; content.addView(list)
        search.addTextChangedListener(SimpleTextWatcher { showApps(it) }); showApps("")
        scroll.addView(content); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f)); setContentView(root)
    }
    private fun updateStatus() {
        status.text = if (hasWorkProfile())
            "Work Profile: detected\nClone shares the selected app's APK bundle to Work Profile. Android will ask you to approve installation."
        else "Work Profile: not detected\nSet up the Work Profile first. Android must finish creating it before cloning can work."
    }
    private fun provisionProfile() {
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        if (hasWorkProfile()) { toast("Work Profile already detected"); return }
        if (!dpm.isProvisioningAllowed(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE)) { toast("Android says Work Profile setup is unavailable on this device right now."); return }
        try {
            val admin=android.content.ComponentName(this,AdminReceiver::class.java)
            val intent=Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE).apply { putExtra(DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,admin) }
            startActivityForResult(intent,410)
        } catch(e:Exception) { toast("Could not start Work Profile setup: "+(e.message ?: "Unknown error")) }
    }
    @Deprecated("Deprecated by Android")
    override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?) {
        super.onActivityResult(requestCode,resultCode,data)
        if (requestCode == 410) {
            val created = resultCode == Activity.RESULT_OK
            getSharedPreferences("duel_app_state", Context.MODE_PRIVATE)
                .edit().putBoolean("work_profile_created", created).apply()
            updateStatus()
            toast(if (created) "Work Profile created. Try Clone on an app." else "Work Profile setup was not completed.")
        }
    }
    private fun requestClone(targetPackage:String,appName:String) {
        if (!hasWorkProfile()) { toast("पहले Work Profile setup करें"); return }
        toast("Preparing $appName APK bundle…")
        Thread {
            try {
                val info = packageManager.getApplicationInfo(targetPackage, PackageManager.GET_META_DATA)
                val apkFiles = mutableListOf(File(info.sourceDir)); info.splitSourceDirs?.forEach { apkFiles.add(File(it)) }
                val folder = File(cacheDir, "shared_apks").apply { mkdirs() }
                val bundle = File(folder, "$targetPackage.zip")
                ZipOutputStream(BufferedOutputStream(FileOutputStream(bundle))).use { zip ->
                    apkFiles.forEachIndexed { index, apk ->
                        if (!apk.isFile || !apk.canRead()) throw IllegalStateException("Cannot read APK file")
                        val entryName = if (index == 0) "base.apk" else apk.name
                        zip.putNextEntry(ZipEntry(entryName)); apk.inputStream().use { it.copyTo(zip) }; zip.closeEntry()
                    }
                }
                val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", bundle)
                runOnUiThread {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "application/zip"; putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_TEXT, targetPackage); putExtra(Intent.EXTRA_SUBJECT, appName)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    try { startActivity(Intent.createChooser(send, "Choose DUEL APP in Work Profile (briefcase badge)")) }
                    catch (e: Exception) { toast("Could not open Work Profile share target: " + (e.message ?: "Unknown error")) }
                }
            } catch (e: Exception) { runOnUiThread { toast("Could not prepare app package: " + (e.message ?: "Unknown error")) } }
        }.start()
    }
    private fun showApps(query:String) {
        if(!::list.isInitialized) return
        list.removeAllViews()
        val launcher=Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps=packageManager.queryIntentActivities(launcher,PackageManager.MATCH_ALL)
            .filter { it.activityInfo.packageName!=packageName }.distinctBy { it.activityInfo.packageName }
            .filter { it.loadLabel(packageManager).toString().contains(query,true) }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
        if(apps.isEmpty()) { list.addView(TextView(this).apply { text="No matching apps found"; setTextColor(muted); setPadding(4,16,4,16) }); return }
        apps.forEach { info ->
            val pkg=info.activityInfo.packageName; val name=info.loadLabel(packageManager).toString()
            val row=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL; setPadding(12,10,12,10); setBackgroundColor(panel) }
            row.addView(TextView(this).apply { text=name; textSize=16f; setTextColor(fg) },LinearLayout.LayoutParams(0,-2,1f))
            row.addView(Button(this).apply { text="Clone"; isAllCaps=false; setOnClickListener { requestClone(pkg,name) } })
            val params=LinearLayout.LayoutParams(-1,-2); params.setMargins(0,0,0,7); list.addView(row,params)
        }
    }
    private fun addButton(parent:LinearLayout,label:String,detail:String,action:()->Unit) {
        parent.addView(Button(this).apply { text="$label\n$detail"; isAllCaps=false; gravity=Gravity.CENTER_VERTICAL; setTextColor(fg); setBackgroundColor(panel); setOnClickListener { action() } },LinearLayout.LayoutParams(-1,-2).apply { setMargins(0,8,0,0) })
    }
    private fun toast(message:String)=Toast.makeText(this,message,Toast.LENGTH_LONG).show()
    private fun matchWrap()=LinearLayout.LayoutParams(-1,-2)
}
private class SimpleTextWatcher(val changed:(String)->Unit):android.text.TextWatcher {
    override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int) {}
    override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int) { changed(s?.toString() ?: "") }
    override fun afterTextChanged(s:android.text.Editable?) {}
}
