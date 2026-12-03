package com.Eyeveil.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.ExperimentalGetImage
import androidx.core.content.ContextCompat

@ExperimentalGetImage
class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private var notifAsked = false

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) startProtection() else toast("Camera permission is required")
        }

    private val notifLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            notifAsked = true
            startProtection()
        }

    private val overlayLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (Settings.canDrawOverlays(this)) startProtection()
            else toast("Overlay permission is required to hide the screen")
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        findViewById<Button>(R.id.startButton).setOnClickListener { startProtection() }
        findViewById<Button>(R.id.stopButton).setOnClickListener { stopProtection() }
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
    }

    private fun has(permission: String) =
        ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

    private fun startProtection() {
        if (!has(Manifest.permission.CAMERA)) {
            cameraLauncher.launch(Manifest.permission.CAMERA); return
        }
        if (Build.VERSION.SDK_INT >= 33 && !notifAsked &&
            !has(Manifest.permission.POST_NOTIFICATIONS)
        ) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS); return
        }
        if (!Settings.canDrawOverlays(this)) {
            toast("Turn ON 'Display over other apps' for EyeVeil")
            overlayLauncher.launch(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            )
            return
        }
        ContextCompat.startForegroundService(this, Intent(this, EyeVeilService::class.java))
        statusText.text = "Protection ON\nNow press Home and open any app to test."
    }

    private fun stopProtection() {
        stopService(Intent(this, EyeVeilService::class.java))
        statusText.text = "Protection OFF"
    }

    private fun updateStatus() {
        statusText.text = if (EyeVeilService.isRunning) "Protection ON" else "Protection OFF"
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
}