package es.upm.miw.tamamochi.domain.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.LifecycleService
import es.upm.miw.tamamochi.R
import es.upm.miw.tamamochi.activities.GameMainActivity
import es.upm.miw.tamamochi.domain.model.TamamochiViewModel

class TamamochiNotificationManager : LifecycleService() {
    private var nm: NotificationManagerCompat? = null
    private var nBuilder: NotificationCompat.Builder? = null
    private var tamamochiViewModel: TamamochiViewModel? = null
    private val mBinder: LocalBinder = LocalBinder()

    inner class LocalBinder : Binder() {
        val service: TamamochiNotificationManager
            get() = this@TamamochiNotificationManager
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return mBinder
    }

    override fun onCreate() {
        super.onCreate()
        setupStatusNotifications()
    }

    private fun setupStatusNotifications() {
        val tapIntent = Intent(this, GameMainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(this, 0, tapIntent, PendingIntent.FLAG_IMMUTABLE)

        nm = NotificationManagerCompat.from(applicationContext)
        nBuilder = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(getString(R.string.txtNotifAssistanceNeededTitle))
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Status Notification Channel",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            nm?.createNotificationChannel(channel)
            nBuilder?.setChannelId(CHANNEL_ID)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        tamamochiViewModel = TamamochiViewModel.getInstance()
        setupForegroundService()
        setupListeners()
        return START_STICKY
    }

    private fun setupForegroundService() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = "permanence"
            val chan = NotificationChannel(
                channelId,
                "Background Service",
                NotificationManager.IMPORTANCE_NONE
            ).apply {
                lightColor = Color.BLUE
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            }

            val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager?
            manager?.createNotificationChannel(chan)

            val notification = NotificationCompat.Builder(this, channelId)
                .setOngoing(true)
                .setContentTitle(getString(R.string.txtAppRunningInBackground))
                .setPriority(NotificationCompat.PRIORITY_MIN)
                .setCategory(Notification.CATEGORY_SERVICE)
                .build()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(2, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
            } else {
                startForeground(2, notification)
            }
        } else {
            @Suppress("DEPRECATION")
            startForeground(1, Notification())
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // ELIMINADO EL ENVÍO DEL BROADCAST RESTARTER PARA PREVENIR CRASHES EN ANDROID 12+
    }

    private fun setupListeners() {
        tamamochiViewModel?.characterStatusList?.observe(this) { characterStatusList ->
            if (!characterStatusList.isNullOrEmpty()) {
                // CORRECCIÓN: Agrupar todas las alertas en un solo mensaje para no sobrescribir la notificación
                val allIssuesText = characterStatusList.joinToString(separator = "\n") { statusItem ->
                    getString(statusItem.issueStringId)
                }

                val titleText = if (characterStatusList.size > 1) "Múltiples alertas detectadas" else getString(characterStatusList.first().issueStringId)

                nBuilder?.apply {
                    setContentText(titleText)
                    setStyle(NotificationCompat.BigTextStyle().bigText(allIssuesText))
                }

                nBuilder?.build()?.let { notification ->
                    notification.flags = notification.flags or Notification.FLAG_ONLY_ALERT_ONCE
                    try {
                        nm?.notify(NOTIFICATION_ID, notification)
                    } catch (ignored: SecurityException) {
                        Log.e("NotifManager", "Falta permiso de notificaciones")
                    }
                }
            }
        }
    }

    companion object {
        const val CHANNEL_ID: String = "12345"
        const val NOTIFICATION_ID: Int = 12345
    }
}