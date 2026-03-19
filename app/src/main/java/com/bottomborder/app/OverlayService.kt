package com.bottomborder.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.core.app.NotificationCompat

class OverlayService : Service() {

    companion object {
        var isRunning = false
        const val CHANNEL_ID = "BottomBorderChannel"
        const val NOTIFICATION_ID = 1
        
        // Color del borde (blanco por defecto, puedes cambiar aquí)
        // Ejemplos: Color.WHITE, Color.RED, Color.CYAN, Color.parseColor("#FF6200EE")
        val BORDER_COLOR = Color.WHITE
        
        // Grosor del borde en píxeles
        const val BORDER_HEIGHT_PX = 5
    }

    private var windowManager: WindowManager? = null
    private var borderView: View? = null

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        showBorder()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY // Se reinicia automáticamente si el sistema lo mata
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        removeBorder()
    }

    private fun showBorder() {
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        // Crear la vista del borde (rectángulo de 5px de alto)
        borderView = View(this).apply {
            setBackgroundColor(BORDER_COLOR)
        }

        // Determinar el tipo de ventana según versión de Android
        val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_SYSTEM_ALERT
        }

        // Parámetros del overlay
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,  // Ancho: toda la pantalla
            BORDER_HEIGHT_PX,                          // Alto: 5 píxeles exactos
            windowType,
            // FLAGS:
            // NOT_FOCUSABLE     → no interrumpe el foco de otras apps
            // NOT_TOUCHABLE     → los toques pasan a través de él
            // LAYOUT_IN_SCREEN  → se posiciona relativo a toda la pantalla
            // LAYOUT_NO_LIMITS  → permite posicionarse en los bordes exactos
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.START  // Anclado al borde inferior
            x = 0
            y = 0
        }

        try {
            windowManager?.addView(borderView, params)
        } catch (e: Exception) {
            e.printStackTrace()
            stopSelf()
        }
    }

    private fun removeBorder() {
        try {
            borderView?.let { windowManager?.removeView(it) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        borderView = null
        windowManager = null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Borde Inferior Activo",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Servicio del borde inferior permanente"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Borde Inferior")
            .setContentText("El borde inferior está activo")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentIntent(openAppIntent)
            .setOngoing(true)  // No se puede deslizar para cerrar
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setSilent(true)
            .build()
    }
}
