package com.creatorai.rblxcontrol

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Displays a movable visual gamepad. This prototype intentionally does not
 * inject touches into other applications or claim to control Roblox.
 */
class ControllerOverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var panel: View? = null
    private lateinit var params: WindowManager.LayoutParams

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showController()
    }

    private fun showController() {
        if (panel != null) return
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 14, 18, 14)
            background = rounded(0xDD171B2B.toInt(), 28)
        }
        val header = TextView(this).apply {
            text = "RBLX CONTROL  •  MOVE"
            setTextColor(Color.WHITE)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(4, 4, 4, 14)
        }
        root.addView(header)
        header.setOnTouchListener(DragListener())

        val row = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
        }
        val joystick = TextView(this).apply {
            text = "✥\nJOYSTICK"
            gravity = Gravity.CENTER
            textSize = 12f
            setTextColor(Color.WHITE)
            background = rounded(0x884D65A8.toInt(), 100)
        }
        row.addView(joystick, LinearLayout.LayoutParams(150, 150))
        row.addView(View(this), LinearLayout.LayoutParams(24, 1))

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER }
        top.addView(actionButton("Y"))
        buttons.addView(top)
        val middle = LinearLayout(this).apply { gravity = Gravity.CENTER }
        middle.addView(actionButton("X"))
        middle.addView(actionButton("B"))
        buttons.addView(middle)
        val bottom = LinearLayout(this).apply { gravity = Gravity.CENTER }
        bottom.addView(actionButton("A"))
        buttons.addView(bottom)
        row.addView(buttons)
        root.addView(row)

        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24
            y = 220
        }
        panel = root
        windowManager.addView(root, params)
    }

    private fun actionButton(label: String): TextView = TextView(this).apply {
        text = label
        gravity = Gravity.CENTER
        textSize = 17f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(Color.WHITE)
        background = rounded(0xCC7658D8.toInt(), 80)
        layoutParams = LinearLayout.LayoutParams(64, 64).apply {
            setMargins(5, 5, 5, 5)
        }
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
        setStroke(2, 0x665E6D9C)
    }

    private inner class DragListener : View.OnTouchListener {
        private var startX = 0
        private var startY = 0
        private var touchX = 0f
        private var touchY = 0f

        override fun onTouch(view: View, event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (event.rawX - touchX).toInt()
                    params.y = startY + (event.rawY - touchY).toInt()
                    panel?.let { windowManager.updateViewLayout(it, params) }
                    return true
                }
            }
            return true
        }
    }

    override fun onDestroy() {
        panel?.let { windowManager.removeView(it) }
        panel = null
        super.onDestroy()
    }
}
