package com.samkit.agent.core.timer

import android.app.Notification
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.CountDownTimer
import android.os.IBinder
import androidx.core.app.NotificationCompat

class TimerService : Service() {

    private var timer: CountDownTimer? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val duration = intent?.getLongExtra("duration", 60000L) ?: 60000L

        startForeground(2, buildNotification(duration))

        timer?.cancel()
        timer = object : CountDownTimer(duration, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val notification = buildNotification(millisUntilFinished)
                val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.notify(2, notification)
            }

            override fun onFinish() {
                showFinishedNotification()
                stopSelf()
            }
        }.apply { start() }

        return START_NOT_STICKY
    }

    private fun buildNotification(timeLeft: Long): Notification {
        val seconds = timeLeft / 1000
        return NotificationCompat.Builder(this, "alarm_channel")
            .setContentTitle("Timer Running")
            .setContentText("Time left: $seconds seconds")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
    }

    private fun showFinishedNotification() {
        val notification = NotificationCompat.Builder(this, "alarm_channel")
            .setContentTitle("Timer Finished")
            .setContentText("Your timer has ended")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(3, notification)
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
