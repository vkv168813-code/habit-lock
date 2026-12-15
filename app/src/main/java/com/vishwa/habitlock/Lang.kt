package com.vishwa.habitlock

import android.content.Context

object Lang {

    fun isTamil(c: Context): Boolean =
        Store.prefs(c).getString("lang", "ta") == "ta"

    fun toggle(c: Context) {
        val next = if (isTamil(c)) "en" else "ta"
        Store.prefs(c).edit().putString("lang", next).apply()
    }

    fun t(c: Context, ta: String, en: String): String =
        if (isTamil(c)) ta else en

    fun trackerLabel(c: Context, key: String, fallback: String): String = when (key) {
        "study" -> t(c, "படிப்பு", "Study")
        "morning" -> t(c, "காலை workout", "Morning workout")
        "evening" -> t(c, "மாலை workout", "Evening workout")
        "english" -> t(c, "English", "English practice")
        else -> fallback
    }
}
