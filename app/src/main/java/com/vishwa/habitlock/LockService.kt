package com.vishwa.habitlock

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

class LockService : AccessibilityService() {

    private val lockedApps = setOf(
        "com.instagram.android",
        "com.facebook.katana",
        "com.google.android.youtube"
    )

    private val handler = Handler(Looper.getMainLooper())
    private var inLockedApp = false

    private val ticker = object : Runnable {
        override fun run() {
            if (!inLockedApp) return
            val prefs = getSharedPreferences("habit", Context.MODE_PRIVATE)
            val left = prefs.getLong("remaining_ms", 0L) - 1000L
            if (left <= 0L) {
                prefs.edit().putLong("remaining_ms", 0L).apply()
                inLockedApp = false
                openLockScreen()
            } else {
                prefs.edit().putLong("remaining_ms", left).apply()
                handler.postDelayed(this, 1000L)
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == "com.android.systemui" || pkg == packageName) return

        handler.removeCallbacks(ticker)
        if (pkg in lockedApps) {
            val prefs = getSharedPreferences("habit", Context.MODE_PRIVATE)
            if (prefs.getLong("remaining_ms", 0L) <= 0L) {
                inLockedApp = false
                openLockScreen()
            } else {
                inLockedApp = true
                handler.postDelayed(ticker, 1000L)
            }
        } else {
            inLockedApp = false
        }
    }

    private fun openLockScreen() {
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        intent.putExtra("locked", true)
        startActivity(intent)
    }

    override fun onInterrupt() {}
}
