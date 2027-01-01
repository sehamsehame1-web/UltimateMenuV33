package com.strike.menu

import android.app.*
import android.os.*
import android.graphics.Color
import android.graphics.PixelFormat
import android.content.Intent
import android.view.*
import android.widget.*
import android.graphics.Typeface

class OverlayService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var bubble: TextView
    private lateinit var panel: LinearLayout
    private var opened = false

    private val prefs by lazy { getSharedPreferences("menu", MODE_PRIVATE) }

    private fun params(w: Int, h: Int) =
        WindowManager.LayoutParams(
            w, h,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

    override fun onCreate() {
        super.onCreate()

        val channel = "ultimate_menu"
        val nc = NotificationChannel(
            channel, "Ultimate Menu", NotificationManager.IMPORTANCE_LOW
        )
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(nc)

        val notification = Notification.Builder(this, channel)
            .setContentTitle("ULTIMATE MENU V3")
            .setContentText("Floating menu is running")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .build()

        startForeground(1, notification)

        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        createBubble()
        createPanel()
    }

    private fun createBubble() {
        bubble = TextView(this).apply {
            text = "V3"
            textSize = 19f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(120, 20, 180))
            gravity = Gravity.CENTER
            setPadding(16, 12, 16, 12)
        }

        val p = params(90, 65).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 20
            y = 250
        }

        wm.addView(bubble, p)

        bubble.setOnTouchListener(object : View.OnTouchListener {
            var sx = 0f
            var sy = 0f
            var ox = 0
            var oy = 0
            var moved = false

            override fun onTouch(v: View, e: MotionEvent): Boolean {
                val lp = bubble.layoutParams as WindowManager.LayoutParams

                when (e.action) {
                    MotionEvent.ACTION_DOWN -> {
                        sx = e.rawX
                        sy = e.rawY
                        ox = lp.x
                        oy = lp.y
                        moved = false
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (e.rawX - sx).toInt()
                        val dy = (e.rawY - sy).toInt()
                        if (kotlin.math.abs(dx) + kotlin.math.abs(dy) > 10) moved = true
                        lp.x = ox + dx
                        lp.y = oy + dy
                        wm.updateViewLayout(bubble, lp)
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        if (!moved) togglePanel()
                        return true
                    }
                }
                return false
            }
        })
    }

    private fun createPanel() {
        panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            setBackgroundColor(Color.rgb(20, 20, 29))
        }

        val title = TextView(this).apply {
            text = "ULTIMATE MENU V3"
            textSize = 22f
            setTextColor(Color.CYAN)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        panel.addView(title)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        panel.addView(content)

        listOf("ESP", "AIM", "PLAYER", "WEAPON", "VISUAL", "EXTRA").forEach { tab ->
            val button = Button(this).apply {
                text = tab
                setOnClickListener { showTab(content, tab) }
            }
            panel.addView(button)
        }

        val close = Button(this).apply {
            text = "CLOSE MENU"
            setOnClickListener { togglePanel() }
        }
        panel.addView(close)

        showTab(content, "ESP")
    }

    private fun showTab(box: LinearLayout, tab: String) {
        box.removeAllViews()

        val options = when (tab) {
            "ESP" -> listOf(
                "2D Box ESP", "3D Box ESP", "Skeleton ESP", "Head ESP",
                "Health ESP", "Distance ESP", "Name ESP", "Snapline ESP",
                "Corner ESP", "3D Glow", "Team ESP", "Radar ESP",
                "Crosshair ESP", "Visibility ESP"
            )
            "AIM" -> listOf(
                "Aim Assist", "Aim FOV", "Aim Smoothness", "Head Target",
                "Body Target", "Closest Target", "Aim Prediction", "Custom Aim Range"
            )
            "PLAYER" -> listOf("God Mode", "Super Speed", "Super Jump", "Infinite Health")
            "WEAPON" -> listOf(
                "Infinite Ammo", "No Recoil", "No Spread",
