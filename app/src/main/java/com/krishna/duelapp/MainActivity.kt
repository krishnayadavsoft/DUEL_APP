package com.krishna.duelapp

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

/** Host UI: imported APKs are staged files, not virtualized applications. */
class MainActivity : Activity() {
    private lateinit var importsContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        renderImports()
    }

    private fun buildScreen() {
        val background = Color.rgb(12, 16, 27)
        val surface = Color.rgb(25, 32, 48)
        val secondary = Color.rgb(177, 190, 210)
        val root = LinearLayout(this).apply {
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
            setTextColor(Color.WHITE)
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
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        })
        statusCard.addView(TextView(this).apply {
            text = "Not integrated — virtual cloning is not active."
            textSize = 14f
            setTextColor(Color.rgb(255, 204, 128))
            setPadding(0, 8, 0, 8)
        })
        statusCard.addView(TextView(this).apply {
            text = "Import APK stores a private copy for evaluation. It does not install or clone the app."
            textSize = 13f
            setTextColor(secondary)
        })
        root.addView(statusCard, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 22 })

        root.addView(Button(this).apply {
            text = "＋  Import APK"
            setOnClickListener { openApkPicker() }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 18 })

        root.addView(TextView(this).apply {
            text = "Imported APK files"
            textSize = 18f
            setTextColor(Color.WHITE)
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
            text = "Separate app data, multiple accounts, pause/resume, clone launcher and virtual uninstall require a validated virtualization engine."
            textSize = 12f
            setTextColor(secondary)
            setPadding(0, 20, 0, 0)
        })
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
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
            ApkImportManager(this).import(uri)
            Toast.makeText(this, "APK copied to private storage", Toast.LENGTH_LONG).show()
            renderImports()
        } catch (error: Exception) {
            Toast.makeText(this, "Import failed: ${error.message ?: "unknown error"}", Toast.LENGTH_LONG).show()
        }
    }

    private fun renderImports() {
        importsContainer.removeAllViews()
        val manager = ApkImportManager(this)
        val items = manager.list()
        val storedBytes = items.sumOf { it.sizeBytes }
        importsContainer.addView(TextView(this).apply {
            text = "${items.size}/20 files • ${formatSize(storedBytes)} / 500 MB used"
            textSize = 12f
            setTextColor(Color.rgb(177, 190, 210))
            setPadding(0, 4, 0, 12)
        })
        if (items.isEmpty()) {
            importsContainer.addView(TextView(this).apply {
                text = "No APK imported yet."
                setTextColor(Color.LTGRAY)
                setPadding(0, 8, 0, 8)
            })
            return
        }
        items.forEach { item ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, 8, 0, 8)
            }
            val info = TextView(this).apply {
                text = "${item.label}\n${item.packageName}\nStored only • ${formatSize(item.sizeBytes)}"
                textSize = 12f
                setTextColor(Color.WHITE)
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            }
            row.addView(info)
            row.addView(Button(this).apply {
                text = "Remove"
                setOnClickListener {
                    if (manager.remove(item.id)) {
                        Toast.makeText(this@MainActivity, "Imported APK removed", Toast.LENGTH_SHORT).show()
                        renderImports()
                    }
                }
            })
            importsContainer.addView(row)
            if (item != items.last()) {
                importsContainer.addView(android.view.View(this).apply {
                    setBackgroundColor(Color.rgb(55, 65, 81))
                    layoutParams = LinearLayout.LayoutParams(-1, 1)
                })
            }
        }
    }

    private fun formatSize(bytes: Long): String = when {
        bytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", bytes / (1024f * 1024f))
        bytes >= 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024f)
        else -> "$bytes B"
    }

    companion object {
        private const val REQUEST_APK = 4102
    }
}
