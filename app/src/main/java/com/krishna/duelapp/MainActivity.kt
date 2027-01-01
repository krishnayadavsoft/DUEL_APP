package com.krishna.duelapp

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

/**
 * First migration screen for KRISHNA Dual Space.
 * Clone controls stay hidden until a real virtualisation backend is integrated.
 */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val background = Color.rgb(12, 16, 27)
        val surface = Color.rgb(25, 32, 48)
        val primary = Color.WHITE
        val secondary = Color.rgb(177, 190, 210)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(28, 32, 28, 32)
            setBackgroundColor(background)
        }

        root.addView(TextView(this).apply {
            text = "KRISHNA"
            textSize = 14f
            letterSpacing = 0.22f
            setTextColor(Color.rgb(117, 167, 255))
            typeface = Typeface.DEFAULT_BOLD
        })

        root.addView(TextView(this).apply {
            text = "Dual Space"
            textSize = 32f
            setTextColor(primary)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 6, 0, 8)
        })

        root.addView(TextView(this).apply {
            text = "A fresh virtual-space rebuild focused on Android 13 stability."
            textSize = 15f
            setTextColor(secondary)
        })

        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            setBackgroundColor(surface)
        }
        val statusTitle = TextView(this).apply {
            text = "Virtual engine"
            textSize = 18f
            setTextColor(primary)
            typeface = Typeface.DEFAULT_BOLD
        }
        val statusBody = TextView(this).apply {
            text = "Not integrated yet"
            textSize = 15f
            setTextColor(Color.rgb(255, 204, 128))
            setPadding(0, 10, 0, 8)
        }
        val details = TextView(this).apply {
            text = "The cloning runtime is being evaluated. Clone actions will appear only after isolated installation, launch, and data separation pass Android 13 device tests."
            textSize = 13f
            setTextColor(secondary)
        }
        statusCard.addView(statusTitle)
        statusCard.addView(statusBody)
        statusCard.addView(details)
        val cardParams = LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = 28
        }
        root.addView(statusCard, cardParams)

        root.addView(TextView(this).apply {
            text = "Stability-first • Android 13 target"
            textSize = 12f
            setTextColor(secondary)
            setPadding(0, 24, 0, 0)
        })

        setContentView(root)
    }
}
