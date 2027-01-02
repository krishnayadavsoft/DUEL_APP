package com.krishna.duelapp

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

/** Host UI: imported APKs are staged files, not virtualized applications. */
class MainActivity : Activity() {
    private lateinit var importsContainer: LinearLayout
    private lateinit var accountsContainer: LinearLayout
    private val accountManager by lazy { VirtualAccountManager(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        accountManager.ensureDefault()
        buildScreen()
        renderAccounts()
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

        root.addView(TextView(this).apply {
            text = "Account profiles"
            textSize = 19f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 24, 0, 10)
        })
        root.addView(TextView(this).apply {
            text = "Create configurable private profile folders. The number of profiles is limited by available device storage; these are preparation profiles only, and third-party APKs do not run inside them until a real virtualization engine is integrated."
            textSize = 12f
            setTextColor(secondary)
        })
        root.addView(Button(this).apply {
            text = "＋  Create account profile"
            setOnClickListener { showAccountNameDialog("Create account") { name ->
                try {
                    accountManager.create(name)
                    renderAccounts()
                } catch (error: Exception) {
                    Toast.makeText(this@MainActivity, error.message ?: "Could not create profile", Toast.LENGTH_LONG).show()
                }
            } }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 10 })
        accountsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 8, 14, 8)
            setBackgroundColor(surface)
        }
        root.addView(accountsContainer, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 8 })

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
            text = "Separate data for cloned apps, multiple app instances, pause/resume, clone launcher and virtual uninstall still require a validated virtualization engine."
            textSize = 12f
            setTextColor(secondary)
            setPadding(0, 20, 0, 0)
        })
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
    }

    private fun renderAccounts() {
        accountsContainer.removeAllViews()
        val profiles = accountManager.list()
        val selected = accountManager.selectedId()
        accountsContainer.addView(TextView(this).apply {
            text = "${profiles.size} profiles • Selected profile data stays in its own app-private folder"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(0, 4, 0, 10)
        })
        profiles.forEach { profile ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, 10, 0, 10)
            }
            row.addView(TextView(this).apply {
                text = (if (profile.id == selected) "●  " else "○  ") + profile.name + if (profile.id == selected) "  (Selected)" else ""
                textSize = 15f
                setTextColor(if (profile.id == selected) Color.rgb(117, 167, 255) else Color.WHITE)
                typeface = Typeface.DEFAULT_BOLD
            })
            row.addView(TextView(this).apply {
                text = "Private profile storage • created ${java.text.SimpleDateFormat("dd MMM yyyy", Locale.US).format(java.util.Date(profile.createdAt))}"
                textSize = 11f
                setTextColor(Color.LTGRAY)
            })
            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            if (profile.id != selected) actions.addView(Button(this@MainActivity).apply {
                text = "Select"
                setOnClickListener {
                    if (accountManager.select(profile.id)) { renderAccounts(); renderImports() }
                }
            })
            actions.addView(Button(this@MainActivity).apply {
                text = "Rename"
                setOnClickListener { showAccountNameDialog("Rename account", profile.name) { name ->
                    try {
                        accountManager.rename(profile.id, name)
                        renderAccounts()
                    } catch (error: Exception) {
                        Toast.makeText(this@MainActivity, error.message ?: "Rename failed", Toast.LENGTH_LONG).show()
                    }
                } }
            })
            actions.addView(Button(this@MainActivity).apply {
                text = "Delete"
                isEnabled = profiles.size > 1
                setOnClickListener {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Delete ${profile.name}?")
                        .setMessage("This permanently deletes this profile's private folder. Other profiles are not affected.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Delete") { _, _ ->
                            try {
                                accountManager.delete(profile.id)
                                renderAccounts()
                                // Deleting the selected profile changes the active APK index.
                                // Refresh it so files from the removed profile are never shown.
                                renderImports()
                            } catch (error: Exception) {
                                Toast.makeText(this@MainActivity, error.message ?: "Delete failed", Toast.LENGTH_LONG).show()
                            }
                        }.show()
                }
            })
            row.addView(actions)
            accountsContainer.addView(row)
            if (profile != profiles.last()) accountsContainer.addView(android.view.View(this).apply {
                setBackgroundColor(Color.rgb(55, 65, 81))
                layoutParams = LinearLayout.LayoutParams(-1, 1)
            })
        }
    }

    private fun showAccountNameDialog(title: String, initial: String = "", onSave: (String) -> Unit) {
        val field = EditText(this).apply {
            setSingleLine(true)
            setText(initial)
            hint = "Account name"
            setPadding(32, 20, 32, 20)
        }
        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(field)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ -> onSave(field.text.toString()) }
            .show()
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
            ApkImportManager(this, accountManager.selectedId()).import(uri)
            Toast.makeText(this, "APK copied to private storage", Toast.LENGTH_LONG).show()
            renderImports()
        } catch (error: Exception) {
            Toast.makeText(this, "Import failed: ${error.message ?: "unknown error"}", Toast.LENGTH_LONG).show()
        }
    }

    private fun renderImports() {
        importsContainer.removeAllViews()
        val manager = ApkImportManager(this, accountManager.selectedId())
        val items = manager.list()
        val storedBytes = items.sumOf { it.sizeBytes }
        importsContainer.addView(TextView(this).apply {
            text = "${items.size}/20 files in selected profile • ${formatSize(storedBytes)} / 500 MB used"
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
