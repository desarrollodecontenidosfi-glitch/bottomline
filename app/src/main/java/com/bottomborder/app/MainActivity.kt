package com.bottomborder.app

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    companion object {
        const val REQUEST_OVERLAY_PERMISSION = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val statusText = findViewById<TextView>(R.id.statusText)
        val btnPermission = findViewById<Button>(R.id.btnPermission)
        val btnToggle = findViewById<Button>(R.id.btnToggle)

        updateUI(statusText, btnPermission, btnToggle)

        // Botón para solicitar permiso de overlay
        btnPermission.setOnClickListener {
            requestOverlayPermission()
        }

        // Botón para activar/desactivar el borde
        btnToggle.setOnClickListener {
            if (Settings.canDrawOverlays(this)) {
                if (OverlayService.isRunning) {
                    stopOverlayService()
                    btnToggle.text = "▶ ACTIVAR BORDE"
                    statusText.text = "Estado: Desactivado"
                } else {
                    startOverlayService()
                    btnToggle.text = "⏹ DESACTIVAR BORDE"
                    statusText.text = "Estado: Activo ✓"
                }
            } else {
                Toast.makeText(this, "Primero otorga el permiso de superposición", Toast.LENGTH_SHORT).show()
                requestOverlayPermission()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val statusText = findViewById<TextView>(R.id.statusText)
        val btnPermission = findViewById<Button>(R.id.btnPermission)
        val btnToggle = findViewById<Button>(R.id.btnToggle)
        updateUI(statusText, btnPermission, btnToggle)

        // Si ya tenemos permiso, arrancar automáticamente
        if (Settings.canDrawOverlays(this) && !OverlayService.isRunning) {
            startOverlayService()
            btnToggle.text = "⏹ DESACTIVAR BORDE"
            statusText.text = "Estado: Activo ✓"
        }
    }

    private fun updateUI(statusText: TextView, btnPermission: Button, btnToggle: Button) {
        if (Settings.canDrawOverlays(this)) {
            btnPermission.text = "✓ Permiso concedido"
            btnPermission.isEnabled = false
            btnToggle.isEnabled = true
            if (OverlayService.isRunning) {
                btnToggle.text = "⏹ DESACTIVAR BORDE"
                statusText.text = "Estado: Activo ✓"
            } else {
                btnToggle.text = "▶ ACTIVAR BORDE"
                statusText.text = "Estado: Desactivado"
            }
        } else {
            btnPermission.text = "⚠ Conceder permiso de superposición"
            btnPermission.isEnabled = true
            btnToggle.isEnabled = false
            statusText.text = "Estado: Sin permiso"
        }
    }

    private fun requestOverlayPermission() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        startActivityForResult(intent, REQUEST_OVERLAY_PERMISSION)
    }

    private fun startOverlayService() {
        val intent = Intent(this, OverlayService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    private fun stopOverlayService() {
        val intent = Intent(this, OverlayService::class.java)
        stopService(intent)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_OVERLAY_PERMISSION) {
            val statusText = findViewById<TextView>(R.id.statusText)
            val btnPermission = findViewById<Button>(R.id.btnPermission)
            val btnToggle = findViewById<Button>(R.id.btnToggle)
            updateUI(statusText, btnPermission, btnToggle)
        }
    }
}
