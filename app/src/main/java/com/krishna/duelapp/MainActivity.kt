package com.krishna.duelapp

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {
    private lateinit var policy: DevicePolicyManager
    private lateinit var list: LinearLayout
    private lateinit var search: EditText
    private lateinit var status: TextView
    private var dark = true
    private val bg get() = if (dark) Color.rgb(15, 18, 28) else Color.rgb(245, 247, 250)
    private val panel get() = if (dark) Color.rgb(29, 34, 48) else Color.WHITE
    private val fg get() = if (dark) Color.WHITE else Color.rgb(25, 30, 42)
    private val muted get() = if (dark) Color.LTGRAY else Color.DKGRAY

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        policy = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        render()
    }

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 28, 20, 16)
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val title = TextView(this).apply {
            text = "KRISHNA APPS"
            textSize = 26f
            setTextColor(fg)
            typeface = Typeface.DEFAULT_BOLD
        }
        content.addView(title)
        content.addView(TextView(this).apply {
            text = "App Twin  •  Work Profile Manager"
            textSize = 14f
            setTextColor(muted)
            setPadding(0, 4, 0, 18)
        })
        status = TextView(this).apply {
            textSize = 14f
            setTextColor(fg)
            setPadding(14, 14, 14, 14)
            setBackgroundColor(panel)
        }
        content.addView(status, matchWrap())
        updateStatus()
        addButton(content, "Set up Work Profile", "Create Android's separate managed profile") { provisionProfile() }
        addButton(content, "Pause / Resume Work Apps", "Open Android work profile controls") {
            openSettings("android.settings.SYNC_SETTINGS")
        }
        addButton(content, "Manage Notifications", "Open notification settings") {
            startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName))
        }
        addButton(content, if (dark) "Switch to Light Mode" else "Switch to Dark Mode", "Change appearance") {
            dark = !dark
            render()
        }
        content.addView(TextView(this).apply {
            text = "Apps on this device"
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(fg)
            setPadding(0, 22, 0, 10)
        })
        search = EditText(this).apply {
            hint = "Search installed apps"
            setSingleLine(true)
            setTextColor(fg)
            setHintTextColor(muted)
            setPadding(14, 8, 14, 8)
            setBackgroundColor(panel)
        }
        content.addView(search, matchWrap())
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(list)
        search.addTextChangedListener(SimpleTextWatcher { showApps(it) })
        showApps("")
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun updateStatus() {
        val owner = policy.isProfileOwnerApp(packageName)
        status.text = if (owner) "Work Profile: Active\nThis app is the profile owner." else
            "Work Profile: Not configured\nCreate a managed profile to enable separate app installs and data."
    }

    private fun provisionProfile() {
        if (policy.isProfileOwnerApp(packageName)) {
            toast("Work Profile is already active")
            return
        }
        if (!policy.isProvisioningAllowed(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE)) {
            toast("Profile provisioning is not available on this device right now.")
            return
        }
        try {
            val admin = ComponentName(this, AdminReceiver::class.java)
            val intent = Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE).apply {
                putExtra(DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME, admin)
            }
            startActivityForResult(intent, 410)
        } catch (e: Exception) {
            toast("Could not start Work Profile setup: " + (e.message ?: "Unknown error"))
        }
    }

    @Deprecated("Deprecated by Android")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 410) {
            updateStatus()
            toast(if (resultCode == RESULT_OK) "Work Profile setup completed" else "Work Profile setup was not completed")
        }
    }

    private fun showApps(query: String) {
        if (!::list.isInitialized) return
        list.removeAllViews()
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(launcher, PackageManager.MATCH_ALL)
            .filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .filter { it.loadLabel(packageManager).toString().contains(query, true) }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
        if (apps.isEmpty()) {
            list.addView(TextView(this).apply { text = "No matching apps found"; setTextColor(muted); setPadding(4, 16, 4, 16) })
            return
        }
        apps.forEach { info ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(12, 10, 12, 10)
                setBackgroundColor(panel)
            }
            val label = TextView(this).apply {
                text = info.loadLabel(packageManager).toString()
                textSize = 16f
                setTextColor(fg)
            }
            row.addView(label, LinearLayout.LayoutParams(0, -2, 1f))
            val launch = Button(this).apply {
                text = "Open"
                setOnClickListener {
                    val i = packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)
                    if (i != null) startActivity(i) else toast("App cannot be opened")
                }
            }
            row.addView(launch)
            val params = LinearLayout.LayoutParams(-1, -2)
            params.setMargins(0, 0, 0, 7)
            list.addView(row, params)
        }
    }

    private fun addButton(parent: LinearLayout, label: String, detail: String, action: () -> Unit) {
        val button = Button(this).apply {
            text = label + "\n" + detail
            isAllCaps = false
            gravity = Gravity.CENTER_VERTICAL
            setTextColor(fg)
            setBackgroundColor(panel)
            setOnClickListener { action() }
        }
        val p = LinearLayout.LayoutParams(-1, -2)
        p.setMargins(0, 8, 0, 0)
        parent.addView(button, p)
    }

    private fun openSettings(action: String) {
        try { startActivity(Intent(action)) } catch (_: Exception) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
    }
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
}

private class SimpleTextWatcher(val changed: (String) -> Unit) : android.text.TextWatcher {
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { changed(s?.toString() ?: "") }
    override fun afterTextChanged(s: android.text.Editable?) {}
}
