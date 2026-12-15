package com.vishwa.habitlock

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class LockService : AccessibilityService() {

    private val lockedApps = setOf(
        "com.instagram.android",
        "com.facebook.katana",
        "com.google.android.youtube"
    )

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg !in lockedApps) return

        val prefs = getSharedPreferences("habit", Context.MODE_PRIVATE)
        val unlockUntil = prefs.getLong("unlock_until", 0L)
        if (System.currentTimeMillis() < unlockUntil) return

        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        intent.putExtra("locked_app", pkg)
        startActivity(intent)
    }

    override fun onInterrupt() {}
}
