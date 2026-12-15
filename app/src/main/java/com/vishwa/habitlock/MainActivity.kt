package com.vishwa.habitlock

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Calendar

class MainActivity : Activity() {

    private val tasks = listOf(
        Triple("study", "படிப்பு (1 மணி)", 60),
        Triple("morning", "காலை workout (15 நிமிஷம்)", 15),
        Triple("evening", "மாலை workout (15 நிமிஷம்)", 15),
        Triple("english", "English (30 நிமிஷம்)", 30)
    )

    private lateinit var prefs: SharedPreferences
    private lateinit var status: TextView
    private lateinit var tables: LinearLayout
    private val buttons = HashMap<String, Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("habit", Context.MODE_PRIVATE)
        if (prefs.getLong("start_day", 0L) == 0L) {
            prefs.edit().putLong("start_day", todayNumber()).apply()
        }
        resetIfNewDay()

        val scroll = ScrollView(this)
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(32, 80, 32, 60)
        root.setBackgroundColor(Color.parseColor("#101418"))
        scroll.addView(root)

        status = TextView(this)
        status.textSize = 18f
        status.setTextColor(Color.WHITE)
        status.gravity = Gravity.CENTER
        status.setPadding(0, 0, 0, 30)
        root.addView(status)

        for ((key, label, minutes) in tasks) {
            val btn = Button(this)
            btn.text = label
            btn.setOnClickListener { completeTask(key, minutes) }
            buttons[key] = btn
            root.addView(btn)
        }

        val access = Button(this)
        access.text = "Accessibility settings திற"
        access.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        root.addView(access)

        tables = LinearLayout(this)
        tables.orientation = LinearLayout.VERTICAL
        root.addView(tables)

        setContentView(scroll)
        refresh()
    }

    override fun onResume() {
        super.onResume()
        resetIfNewDay()
        refresh()
    }

    private fun completeTask(key: String, minutes: Int) {
        val today = dayIndex()
        if (today !in 1..30) return
        val flag = "done_${key}_$today"
        if (prefs.getBoolean(flag, false)) return
        val remaining = prefs.getLong("remaining_ms", 0L) + minutes * 60000L
        prefs.edit()
            .putBoolean(flag, true)
            .putLong("remaining_ms", remaining)
            .apply()
        refresh()
    }

    private fun refresh() {
        val today = dayIndex()
        val leftMin = prefs.getLong("remaining_ms", 0L) / 60000L
        status.text = if (leftMin > 0)
            "Instagram, Facebook, YouTube பயன்படுத்த மீதி: $leftMin நிமிஷம்\nநாள் $today / 30"
        else
            "எல்லாம் லாக். டாஸ்க் முடிச்சா திறக்கும்.\nநாள் $today / 30"

        for ((key, label, _) in tasks) {
            val done = prefs.getBoolean("done_${key}_$today", false)
            buttons[key]?.isEnabled = !done && today in 1..30
        }

        tables.removeAllViews()
        for ((key, label, _) in tasks) {
            addTable(key, label)
        }
    }

    private fun addTable(key: String, label: String) {
        val today = dayIndex()
        var total = 0
        val rows = StringBuilder()
        for (d in 1..30) {
            val done = prefs.getBoolean("done_${key}_$d", false)
            if (done) total++
            val mark = when {
                done -> "✅"
                d < today -> "❌"
                else -> "☐"
            }
            rows.append("நாள் $d     $mark\n")
        }

        val title = TextView(this)
        title.text = "\n$label - முடிச்சது: $total / 30"
        title.textSize = 16f
        title.setTextColor(Color.parseColor("#7CD992"))
        tables.addView(title)

        val body = TextView(this)
        body.text = rows.toString()
        body.textSize = 14f
        body.setTextColor(Color.WHITE)
        tables.addView(body)
    }

    private fun todayNumber(): Long {
        val cal = Calendar.getInstance()
        return (cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)).toLong()
    }

    private fun dayIndex(): Int {
        val start = prefs.getLong("start_day", todayNumber())
        val cal = Calendar.getInstance()
        val startCal = Calendar.getInstance()
        startCal.set(Calendar.YEAR, (start / 1000).toInt())
        startCal.set(Calendar.DAY_OF_YEAR, (start % 1000).toInt())
        val diff = (cal.timeInMillis - startCal.timeInMillis) / 86400000L
        return diff.toInt() + 1
    }

    private fun resetIfNewDay() {
        val today = todayNumber()
        if (prefs.getLong("last_day", 0L) != today) {
            prefs.edit()
                .putLong("remaining_ms", 0L)
                .putLong("last_day", today)
                .apply()
        }
    }
}
