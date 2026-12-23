package com.example.networkmonitor

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startOverlayServiceIfAllowed()
    }

    override fun onResume() {
        super.onResume()
        startOverlayServiceIfAllowed()
    }

    private fun startOverlayServiceIfAllowed() {
        if (Settings.canDrawOverlays(this)) {
            startService(Intent(this, FloatingDataService::class.java))
            finish()
        } else {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }
    }
}
