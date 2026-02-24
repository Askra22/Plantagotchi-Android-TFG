package es.upm.miw.tamamochi.domain.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

class ServiceRestarter : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        Log.i("Broadcast Listened", "Service tried to stop")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(Intent(context, TamamochiPollingService::class.java))
            context.startForegroundService(
                Intent(
                    context,
                    TamamochiNotificationManager::class.java
                )
            )
        } else {
            context.startService(Intent(context, TamamochiPollingService::class.java))
            context.startService(Intent(context, TamamochiNotificationManager::class.java))
        }
    }
}
