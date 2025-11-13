package com.talha.quranapp.nativefeatures

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.talha.quranapp.R

class SettingsActivity : AppCompatActivity() {

    private val OVERLAY_PERMISSION_REQUEST_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val startFloatingWidgetButton: Button = findViewById(R.id.start_floating_widget_button)
        val stopFloatingWidgetButton: Button = findViewById(R.id.stop_floating_widget_button)

        startFloatingWidgetButton.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                // Request overlay permission
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivityForResult(intent, OVERLAY_PERMISSION_REQUEST_CODE)
            } else {
                startFloatingWidgetService()
            }
        }

        stopFloatingWidgetButton.setOnClickListener {
            stopFloatingWidgetService()
        }
    }

    private fun startFloatingWidgetService() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(Intent(this, FloatingWidgetService::class.java))
        } else {
            startService(Intent(this, FloatingWidgetService::class.java))
        }
        Toast.makeText(this, "Floating Widget Started", Toast.LENGTH_SHORT).show()
        Log.d("SettingsActivity", "Floating Widget service started.")
    }

    private fun stopFloatingWidgetService() {
        stopService(Intent(this, FloatingWidgetService::class.java))
        Toast.makeText(this, "Floating Widget Stopped", Toast.LENGTH_SHORT).show()
        Log.d("SettingsActivity", "Floating Widget service stopped.")
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == OVERLAY_PERMISSION_REQUEST_CODE) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.canDrawOverlays(this)) {
                startFloatingWidgetService()
            } else {
                Toast.makeText(this, "Overlay permission denied. Cannot start floating widget.", Toast.LENGTH_LONG).show()
            }
        }
    }
}
