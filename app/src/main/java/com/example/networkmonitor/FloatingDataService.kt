package com.example.networkmonitor

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.ImageView

class FloatingDataService : Service() {

    private var windowManager: WindowManager? = null
    private var floatingView: ImageView? = null

    private var clickCount = 0
    private var lastClickTime = 0L

    private val handler = Handler(Looper.getMainLooper())

    private val resetRunnable = Runnable {
        clickCount = 0
    }

    override fun onCreate() {
        super.onCreate()

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        floatingView = ImageView(this).apply {
            setImageResource(android.R.drawable.ic_menu_info_details)

            setOnClickListener {
                handleTripleClick()
            }
        }

        val layoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100
            y = 100
        }

        floatingView?.let {
            windowManager?.addView(it, layoutParams)
        }
    }

    private fun handleTripleClick() {
        val currentTime = System.currentTimeMillis()

        if (currentTime - lastClickTime < 1000) {
            clickCount++
        } else {
            clickCount = 1
        }

        lastClickTime = currentTime

        if (clickCount >= 3) {
            openNetworkSettings()
            clickCount = 0
            handler.removeCallbacks(resetRunnable)
        } else {
            handler.removeCallbacks(resetRunnable)
            handler.postDelayed(resetRunnable, 1000)
        }
    }

    private fun openNetworkSettings() {
        val intent = Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }

        startActivity(intent)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()

        floatingView?.let {
            windowManager?.removeView(it)
        }

        handler.removeCallbacks(resetRunnable)
    }
}
