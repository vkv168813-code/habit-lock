package com.vishwa.habitlock

import android.content.Context
import android.content.SharedPreferences
import java.util.Calendar

data class Tracker(
    val key: String,
    val label: String,
    val minutes: Int,
    val days: Int,
    val custom: Boolean
)

object Store {

    private val defaults = listOf(
        Tracker("study", "படிப்பு", 60, 30, false),
        Tracker("morning", "காலை workout", 15, 30, false),
        Tracker("evening", "மாலை workout", 15, 30, false),
        Tracker("english", "English", 30, 30, false)
    )

    fun prefs(c: Context): SharedPreferences =
        c.getSharedPreferences("habit", Context.MODE_PRIVATE)

    fun trackers(c: Context): List<Tracker> {
        val list = ArrayList(defaults)
        val raw = prefs(c).getString("custom_trackers", "") ?: ""
        for (line in raw.split("\n")) {
            val p = line.split("|")
            if (p.size != 4) continue
            val m = p[2].toIntOrNull() ?: continue
            val d = p[3].toIntOrNull() ?: continue
            list.add(Tracker(p[0], p[1], m, d, true))
        }
        return list
    }

    fun addTracker(c: Context, label: String, minutes: Int, days: Int) {
        val clean = label.replace("|", " ").replace("\n", " ").trim()
        if (clean.isEmpty()) return
        val line = "c" + System.currentTimeMillis() + "|" + clean + "|" + minutes + "|" + days
        val raw = prefs(c).getString("custom_trackers", "") ?: ""
        val merged = if (raw.isEmpty()) line else raw + "\n" + line
        prefs(c).edit().putString("custom_trackers", merged).apply()
    }

    fun deleteTracker(c: Context, key: String) {
        val raw = prefs(c).getString("custom_trackers", "") ?: ""
        val kept = raw.split("\n").filter { it.isNotEmpty() && !it.startsWith("$key|") }
        prefs(c).edit().putString("custom_trackers", kept.joinToString("\n")).apply()
    }

    private fun todayNumber(): Long {
        val cal = Calendar.getInstance()
        return (cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)).toLong()
    }

    fun startIfNeeded(c: Context) {
        val p = prefs(c)
        if (p.getLong("start_num", 0L) == 0L) {
            p.edit().putLong("start_num", todayNumber()).apply()
        }
    }

    fun dayIndex(c: Context): Int {
        val start = prefs(c).getLong("start_num", todayNumber())
        val startCal = Calendar.getInstance()
        startCal.set(Calendar.YEAR, (start / 1000).toInt())
        startCal.set(Calendar.DAY_OF_YEAR, (start % 1000).toInt())
        val diff = (System.currentTimeMillis() - startCal.timeInMillis) / 86400000L
        return diff.toInt() + 1
    }

    fun resetIfNewDay(c: Context) {
        val today = todayNumber()
        val p = prefs(c)
        if (p.getLong("last_reset", 0L) != today) {
            p.edit()
                .putLong("remaining_ms", 0L)
                .putLong("last_reset", today)
                .apply()
        }
    }

    fun isDone(c: Context, key: String, day: Int): Boolean =
        prefs(c).getBoolean("done_${key}_$day", false)

    fun complete(c: Context, t: Tracker): Boolean {
        val today = dayIndex(c)
        if (today < 1 || today > t.days) return false
        if (isDone(c, t.key, today)) return false
        val p = prefs(c)
        val remaining = p.getLong("remaining_ms", 0L) + t.minutes * 60000L
        p.edit()
            .putBoolean("done_${t.key}_$today", true)
            .putLong("remaining_ms", remaining)
            .apply()
        return true
    }

    fun doneCount(c: Context, t: Tracker): Int {
        var n = 0
        for (d in 1..t.days) if (isDone(c, t.key, d)) n++
        return n
    }

    fun remainingMs(c: Context): Long = prefs(c).getLong("remaining_ms", 0L)

    fun streak(c: Context, t: Tracker): Int {
        val today = dayIndex(c)
        var d = if (isDone(c, t.key, today)) today else today - 1
        var n = 0
        while (d >= 1 && isDone(c, t.key, d)) {
            n++
            d--
        }
        return n
    }
}
