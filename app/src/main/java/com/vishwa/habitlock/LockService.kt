package com.vishwa.habitlock

import android.app.*
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper

class LockService : Service() {

    private val lockedApps = setOf(
        "com.instagram.android",
        "com.facebook.katana",
        "com.google.android.youtube"
    )

    private val handler = Handler(Looper.getMainLooper())
    private var current = ""

    private val ticker = object : Runnable {
        override fun run() {
            updateCurrent()
            if (current in lockedApps) {
                val prefs = getSharedPreferences("habit", Context.MODE_PRIVATE)
                val left = prefs.getLong("remaining_ms", 0L)
                if (left <= 0L) {
                    current = ""
                    openLockScreen()
                } else {
                    prefs.edit().putLong("remaining_ms", maxOf(0L, left - 1000L)).apply()
                }
            }
            handler.postDelayed(this, 1000L)
        }
    }

    private fun updateCurrent() {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        val events = usm.queryEvents(now - 5000L, now)
        val e = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(e)
            if (e.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                current = e.packageName
            }
        }
    }

    private fun openLockScreen() {
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        intent.putExtra("locked", true)
        startActivity(intent)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val channelId = "habitlock"
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(
                NotificationChannel(channelId, "Habit Lock", NotificationManager.IMPORTANCE_MIN)
            )
        }
        val notif = Notification.Builder(this, channelId)
            .setContentTitle("Habit Lock running")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .build()
        startForeground(1, notif)
        handler.removeCallbacks(ticker)
        handler.post(ticker)
        return START_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
