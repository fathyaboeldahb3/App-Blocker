package com.fathy.appblocker.service

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.fathy.appblocker.utils.MotivationalQuotes

/**
 * Draws a full-screen black overlay with a "time's up" message on top of the
 * blocked app, using the SYSTEM_ALERT_WINDOW permission. This is more reliable
 * than just sending the user Home, because it visually blocks interaction with
 * the app immediately instead of allowing a re-open.
 */
class OverlayManager(private val context: Context) {

    private val windowManager =
        context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private var overlayView: View? = null

    fun isShowing(): Boolean = overlayView != null

    fun show(appLabel: String, onDismissRequest: () -> Unit) {
        if (overlayView != null) return // already showing

        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            android.graphics.PixelFormat.OPAQUE
        )

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#111111"))
        }

        val title = TextView(context).apply {
            text = "⏱ Time's up"
            setTextColor(Color.WHITE)
            textSize = 26f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(context).apply {
            text = "You've used your daily time for $appLabel.\nIt will unlock again tomorrow."
            setTextColor(Color.LTGRAY)
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(48, 24, 48, 48)
        }

        val quote = TextView(context).apply {
            text = "\"${MotivationalQuotes.getRandomQuote()}\""
            setTextColor(Color.parseColor("#FFD700")) // Gold
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            gravity = Gravity.CENTER
            setPadding(64, 0, 64, 48)
        }

        val closeButton = Button(context).apply {
            text = "Go Home"
            setOnClickListener {
                onDismissRequest()
                hide()
            }
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(quote)
        root.addView(closeButton)

        overlayView = root
        windowManager.addView(root, params)
    }

    fun hide() {
        overlayView?.let {
            windowManager.removeView(it)
            overlayView = null
        }
    }
}
