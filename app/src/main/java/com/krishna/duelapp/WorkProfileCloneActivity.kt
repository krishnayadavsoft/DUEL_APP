package com.krishna.duelapp

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class WorkProfileCloneActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val message = TextView(this).apply {
            text = "DUEL APP\nPreparing app copy in Work Profile…"
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
        }
        setContentView(LinearLayout(this).apply {
            gravity = Gravity.CENTER
            addView(message, LinearLayout.LayoutParams(-1, -1))
        })
        handleCloneIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleCloneIntent(intent)
    }

    private fun handleCloneIntent(request: Intent?) {
        if (request?.action != Intent.ACTION_SEND) {
            finishWithMessage("Open DUEL APP from the Work Profile share sheet.")
            return
        }
        val targetPackage = request.getStringExtra(Intent.EXTRA_TEXT)?.trim().orEmpty()
        val appName = request.getStringExtra(Intent.EXTRA_SUBJECT)?.trim().orEmpty().ifBlank { targetPackage }
        if (!targetPackage.matches(Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+"))) {
            finishWithMessage("Invalid app selection.")
            return
        }
        val policy = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val admin = ComponentName(this, AdminReceiver::class.java)
        if (!policy.isProfileOwnerApp(packageName)) {
            finishWithMessage("This action must run in the managed Work Profile. Choose the DUEL APP icon with the briefcase badge.")
            return
        }
        try {
            val installed = policy.installExistingPackage(admin, targetPackage)
            finishWithMessage(
                if (installed) "$appName added to Work Profile. Find its briefcase-badge icon in the app drawer."
                else "Android could not install $appName in Work Profile. The app may not support managed profiles."
            )
        } catch (e: Exception) {
            finishWithMessage("Clone failed: " + (e.message ?: "Android restricted this app."))
        }
    }

    private fun finishWithMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        finish()
    }
}
