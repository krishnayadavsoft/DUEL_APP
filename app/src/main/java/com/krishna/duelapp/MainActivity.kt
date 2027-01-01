package com.krishna.duelapp

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/**
 * Honest host UI. APK import here stages a private copy only; it is not a virtual install.
 */
class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private lateinit var importsContainer: LinearLayout
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        renderImports()
    }

    private fun buildScreen() {
        val background = Color.rgb(12, 16, 27)
        val surface = Color.rgb(25, 32, 48)
        val primary = Color.WHITE
        val secondary = Color.rgb(177, 190, 210)

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 28)
            setBackgroundColor(background)
        }
        root.addView(TextView(this).apply {
            text = "KRISHNA"
            textSize = 13f
            letterSpacing = 0.22f
            setTextColor(Color.rgb(117, 167, 255))
            typeface = Typeface.DEFAULT_BOLD
        })
        root.addView(TextView(this).apply {
            text = "Dual Space"
            textSize = 30f
            setTextColor(primary)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 4, 0, 6)
        })
        root.addView(TextView(this).apply {
            text = "Virtual Space • stability-first rebuild"
            textSize = 14f
            setTextColor(secondary)
        })

        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            setBackgroundColor(surface)
        }
        statusCard.addView(TextView(this).apply {
            text = "Virtual engine"
            textSize = 18f
            setTextColor(primary)
            typeface = Typeface.DEFAULT_BOLD
        })
        statusText = TextView(this).apply {
            text = "Not integrated — virtual cloning is not active."
            textSize = 14f
            setTextColor(Color.rgb(255, 204, 128))
            setPadding(0, 8, 0, 8)
        }
        statusCard.addView(statusText)
        statusCard.addView(TextView(this).apply {
            text = "APK import below securely copies an APK into this app's private storage for evaluation. It does not install or clone the app yet."
            textSize = 13f
            setTextColor(secondary)
        })
        root.addView(statusCard, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 22 })

        val importButton = Button(this).apply {
            text = "＋  Import APK"
            setOnClickListener { openApkPicker() }
        }
        root.addView(importButton, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 18 })

        root.addView(TextView(this).apply {
            text = "Imported APK files"
            textSize = 18f
            setTextColor(primary)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 24, 0, 10)
        })
        importsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 8, 14, 8)
            setBackgroundColor(surface)
        }
        root.addView(importsContainer, LinearLayout.LayoutParams(-1, -2))
        root.addView(TextView(this).apply {
            text = "Clone launcher, separate accounts, pause/resume and virtual uninstall remain locked until a real engine passes Android 13 device tests."
            textSize = 12f
            setTextColor(secondary)
            setPadding(0, 20, 0, 0)
        })
        setContentView(root)
    }

    private fun openApkPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/vnd.android.package-archive"
        }
        startActivityForResult(intent, REQUEST_APK)
    }

    @Deprecated("Uses the platform activity-result callback for broad device compatibility.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_APK || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        try {
            val item = ApkImportManager(this).import(uri)
            Toast.makeText(this, "APK copied to private storage", Toast.LENGTH_LONG).show()
            renderImports()
        } catch (error: Exception) {
            Toast.makeText(this, "Import failed: ${error.message ?: "unknown error"}", Toast.LENGTH_LONG).show()
        }
    }

    private fun renderImports() {
        importsContainer.removeAllViews()
        val items = ApkImportManager(this).list()
        if (items.isEmpty()) {
            importsContainer.addView(TextView(this).apply {
                text = "No APK imported yet."
                setTextColor(Color.LTGRAY)
                setPadding(0, 8, 0, 8)
            })
            return
        }
        items.forEach { item ->
            importsContainer.addView(TextView(this).apply {
                text = "${item.label}\nPackage: ${item.packageName}\nStatus: Stored only — not cloned"
                textSize = 13f
                setTextColor(Color.WHITE)
                setPadding(0, 10, 0, 10)
            })
        }
    }

    companion object {
        private const val REQUEST_APK = 4102
    }
}
