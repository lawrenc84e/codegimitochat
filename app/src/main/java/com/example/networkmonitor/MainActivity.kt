package com.example.networkmonitor

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings

class MainActivity : Activity() {

    private var permissionScreenOpened = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startOverlayServiceIfAllowed()
    }

    override fun onResume() {
        super.onResume()
        if (permissionScreenOpened) {
            permissionScreenOpened = false
            if (Settings.canDrawOverlays(this)) {
                startOverlayService()
            } else {
                finish()
            }
        }
    }

    private fun startOverlayServiceIfAllowed() {
        if (Settings.canDrawOverlays(this)) {
            startOverlayService()
        } else {
            permissionScreenOpened = true
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }
    }

    private fun startOverlayService() {
        val intent = Intent(this, FloatingDataService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        finish()
    }
}