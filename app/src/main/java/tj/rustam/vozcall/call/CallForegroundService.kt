package tj.rustam.vozcall.call

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder

class CallForegroundService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                val peer = intent?.getStringExtra(EXTRA_PEER_PHONE) ?: "Ҳамсӯҳбат"
                val callType = intent?.getStringExtra(EXTRA_CALL_TYPE) ?: CallType.AUDIO.name
                createNotificationChannel()
                startForeground(NOTIFICATION_ID, buildNotification(peer, callType))
            }
        }
        return START_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Зангҳои VozCall",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(peer: String, callType: String): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("VozCall — Занги фаъол")
            .setContentText("$peer ($callType)")
            .setSmallIcon(android.R.drawable.stat_sys_phone_call)
            .setOngoing(true)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "vozcall_active_call"
        const val NOTIFICATION_ID = 1042
        const val ACTION_START = "tj.rustam.vozcall.action.START_CALL"
        const val ACTION_STOP = "tj.rustam.vozcall.action.STOP_CALL"
        const val EXTRA_PEER_PHONE = "extra_peer_phone"
        const val EXTRA_CALL_TYPE = "extra_call_type"

        fun start(context: Context, peerPhone: String, callType: CallType) {
            val intent = Intent(context, CallForegroundService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_PEER_PHONE, peerPhone)
                putExtra(EXTRA_CALL_TYPE, callType.name)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, CallForegroundService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
