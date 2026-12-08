package org.urclaim.chesscheat

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class FloatingChessService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: View? = null
    private var panel: View? = null
    private var panelParams: WindowManager.LayoutParams? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showBubble()
    }

    private fun baseParams(width: Int, height: Int, flags: Int) = WindowManager.LayoutParams(
        width, height, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        flags, PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.TOP or Gravity.START; x = 12; y = 180 }

    private fun showBubble() {
        if (bubble != null) return
        val button = TextView(this).apply {
            text = "♟"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0xFF176B4A.toInt())
            elevation = 12f
            setOnClickListener { showPanel() }
        }
        bubble = button
        val params = baseParams(dp(56), dp(56), WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN)
        params.width = dp(56); params.height = dp(56)
        params.apply { this.x = dp(8); this.y = dp(190) }
        wm.addView(button, params)
        makeDraggable(button, params) { showPanel() }
    }

    private fun makeDraggable(view: View, params: WindowManager.LayoutParams, click: () -> Unit) {
        var sx = 0f; var sy = 0f; var ox = 0; var oy = 0; var moved = false
        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> { sx = event.rawX; sy = event.rawY; ox = params.x; oy = params.y; moved = false; true }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - sx).toInt(); val dy = (event.rawY - sy).toInt()
                    if (kotlin.math.abs(dx) + kotlin.math.abs(dy) > dp(5)) moved = true
                    params.x = ox + dx; params.y = oy + dy
                    wm.updateViewLayout(view, params); true
                }
                MotionEvent.ACTION_UP -> { if (!moved) click(); true }
                else -> true
            }
        }
    }

    private fun showPanel() {
        if (panel != null) return
        bubble?.let { wm.removeView(it) }; bubble = null

        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF101216.toInt())
            elevation = 18f
        }
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(5), dp(5), dp(5))
            setBackgroundColor(0xFF176B4A.toInt())
        }
        val heading = TextView(this).apply {
            text = "♟  CHESS ANALYSIS  •  DRAG HERE"
            textSize = 13f
            setTextColor(0xFFFFFFFF.toInt())
            layoutParams = LinearLayout.LayoutParams(0, dp(42), 1f)
        }
        val close = Button(this).apply {
            text = "×"
            textSize = 20f
            setPadding(0, 0, 0, 0)
            setOnClickListener { hidePanel() }
        }
        bar.addView(heading); bar.addView(close)
        val web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.allowFileAccessFromFileURLs = true
            settings.allowUniversalAccessFromFileURLs = true
            settings.javaScriptCanOpenWindowsAutomatically = true
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
            setBackgroundColor(0xFF101216.toInt())
            loadUrl("file:///android_asset/index.html")
        }
        outer.addView(bar, LinearLayout.LayoutParams(-1, dp(48)))
        outer.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        val params = baseParams(dp(350), dp(590), WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN)
        params.width = dp(350); params.height = dp(590)
        panel = outer; panelParams = params
        wm.addView(outer, params)
        makeDraggable(bar, params) { }
    }

    private fun hidePanel() {
        panel?.let { wm.removeView(it) }
        panel = null; panelParams = null
        showBubble()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        bubble?.let { wm.removeView(it) }
        panel?.let { wm.removeView(it) }
        bubble = null; panel = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
