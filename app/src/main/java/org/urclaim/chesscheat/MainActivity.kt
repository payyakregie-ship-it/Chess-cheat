package org.urclaim.chesscheat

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
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
            setBackgroundColor(0xFF101216.toInt())
        }
        val title = TextView(this).apply {
            text = "♟  CHESS CHEAT"
            textSize = 25f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "Enable overlay permission to show the floating chess tab over other apps."
            textSize = 16f
            setTextColor(0xFFB8C2CE.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 24)
        }
        val enable = Button(this).apply {
            text = "Allow display over other apps"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                    startActivity(intent)
                } else {
                    startFloatingTool()
                }
            }
        }
        val launch = Button(this).apply {
            text = "Show floating chess tab"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) startFloatingTool()
                else {
                    status.text = "Please allow Display over other apps first."
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                }
            }
        }
        root.addView(title)
        root.addView(status)
        root.addView(enable)
        root.addView(launch)
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized && Settings.canDrawOverlays(this)) {
            status.text = "Permission granted. Your floating chess tab is ready."
            startFloatingTool()
        }
    }

    private fun startFloatingTool() {
        if (Settings.canDrawOverlays(this)) {
            startService(Intent(this, FloatingChessService::class.java))
            status.text = "Floating tab is active. Tap the ♟ bubble on your screen."
        }
    }
}
