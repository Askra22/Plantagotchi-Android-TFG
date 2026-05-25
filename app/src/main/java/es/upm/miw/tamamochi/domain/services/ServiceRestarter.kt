package es.upm.miw.tamamochi.domain.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

class ServiceRestarter : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        Log.i("Broadcast Listened", "Service tried to stop")

        val pollingIntent = Intent(context, TamamochiPollingService::class.java)
        val notificationIntent = Intent(context, TamamochiNotificationManager::class.java)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(pollingIntent)
            context.startForegroundService(notificationIntent)
        } else {
            context.startService(pollingIntent)
            context.startService(notificationIntent)
        }
    }
}