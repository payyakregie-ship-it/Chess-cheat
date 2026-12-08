package org.urclaim.chesscheat

import android.app.Activity
import android.app.ActivityOptions
import android.content.Intent
import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(14, 17, 23)
    private val panel = Color.rgb(28, 34, 44)
    private val accent = Color.rgb(70, 190, 145)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildDesktop()
    }

    private fun buildDesktop() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(this).apply {
            text = "URCLAIM DESKTOP"
            textSize = 22f
            setTextColor(Color.WHITE)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        val subtitle = TextView(this).apply {
            text = "  •  APP WINDOWS"
            textSize = 12f
            setTextColor(accent)
        }
        top.addView(title)
        top.addView(subtitle)
        root.addView(top)

        val hint = TextView(this).apply {
            text = "Choose an app. Android will open it in a floating window when your device supports freeform windows; otherwise it opens normally."
            textSize = 13f
            setTextColor(0xFFB7C0CC.toInt())
            setPadding(0, dp(10), 0, dp(14))
        }
        root.addView(hint)

        val scroll = ScrollView(this)
        val grid = GridLayout(this).apply {
            columnCount = 3
            useDefaultMargins = false
        }
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(launcherIntent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }

        if (apps.isEmpty()) {
            val empty = TextView(this).apply {
                text = "No launchable apps found."
                setTextColor(Color.WHITE)
                textSize = 16f
            }
            grid.addView(empty)
        } else {
            apps.forEach { info ->
                val tile = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setBackgroundColor(panel)
                    setPadding(dp(8), dp(14), dp(8), dp(14))
                    isClickable = true
                    isFocusable = true
                    val icon = info.loadIcon(packageManager)
                    val iconView = android.widget.ImageView(this@MainActivity).apply {
                        setImageDrawable(icon)
                    }
                    addView(iconView, LinearLayout.LayoutParams(dp(42), dp(42)))
                    val name = TextView(this@MainActivity).apply {
                        text = info.loadLabel(packageManager).toString()
                        textSize = 12f
                        gravity = Gravity.CENTER
                        setTextColor(Color.WHITE)
                        maxLines = 2
                        setPadding(0, dp(7), 0, 0)
                    }
                    addView(name)
                    setOnClickListener { openApp(info.activityInfo.packageName) }
                }
                val params = GridLayout.LayoutParams().apply {
                    width = 0
                    height = dp(100)
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(dp(5), dp(5), dp(5), dp(5))
                }
                grid.addView(tile, params)
            }
        }
        scroll.addView(grid)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val footer = TextView(this).apply {
            text = "WINDOW MODE DEPENDS ON ANDROID / DEVICE SUPPORT"
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(0xFF84909F.toInt())
            setPadding(0, dp(12), 0, 0)
        }
        root.addView(footer)
        setContentView(root)
    }

    private fun openApp(packageName: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch == null) {
            Toast.makeText(this, "This app cannot be launched.", Toast.LENGTH_SHORT).show()
            return
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            val bounds = Rect(dp(28), dp(70), resources.displayMetrics.widthPixels - dp(28), resources.displayMetrics.heightPixels - dp(90))
            val options = ActivityOptions.makeBasic().setLaunchBounds(bounds)
            startActivity(launch, options.toBundle())
        } catch (_: Exception) {
            try {
                startActivity(launch)
            } catch (_: Exception) {
                Toast.makeText(this, "Android could not open this app.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}