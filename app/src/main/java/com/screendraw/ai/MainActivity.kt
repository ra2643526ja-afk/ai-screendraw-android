package com.screendraw.ai

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(32,32,32,32) }
        root.addView(TextView(this).apply { text = "AI ScreenDraw\n\nEnable Accessibility Service, then enable overlay permission to draw over other apps."; textSize = 18f; gravity = Gravity.CENTER })
        root.addView(Button(this).apply { text = "Enable Accessibility"; setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } })
        root.addView(Button(this).apply { text = "Allow Display Over Other Apps"; setOnClickListener {
            if (android.os.Build.VERSION.SDK_INT >= 23) startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        } })
        root.addView(Button(this).apply { text = "Start Drawing Overlay"; setOnClickListener { startService(Intent(this@MainActivity, ScreenDrawAccessibilityService::class.java)) } })
        setContentView(root)
    }
}
