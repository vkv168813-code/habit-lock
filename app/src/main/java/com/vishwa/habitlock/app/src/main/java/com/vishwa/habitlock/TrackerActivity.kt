package com.vishwa.habitlock

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class TrackerActivity : Activity() {

    private lateinit var tracker: Tracker
    private lateinit var body: LinearLayout

    private val bg = Color.parseColor("#000000")
    private val red = Color.parseColor("#E50914")
    private val card = Color.parseColor("#14181D")
    private val line = Color.parseColor("#333A42")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val key = intent.getStringExtra("key") ?: ""
        val found = Store.trackers(this).firstOrNull { it.key == key }
        if (found == null) {
            finish()
            return
        }
        tracker = found

        val scroll = ScrollView(this)
        scroll.setBackgroundColor(bg)
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(40, 70, 40, 60)
        scroll.addView(root)

        val back = Button(this)
        back.text = "< பின்னால்"
        back.setTextColor(Color.WHITE)
        back.background = rounded(card, line)
        back.setOnClickListener { finish() }
        root.addView(back)

        val title = TextView(this)
        title.text = tracker.label
        title.textSize = 26f
        title.setTextColor(Color.WHITE)
        title.typeface = Typeface.DEFAULT_BOLD
        title.setPadding(8, 40, 8, 6)
        root.addView(title)

        val sub = TextView(this)
        sub.id = 1001
        sub.textSize = 15f
        sub.setTextColor(Color.parseColor("#B0B7BF"))
        sub.setPadding(8, 0, 8, 24)
        root.addView(sub)

        val doneBtn = Button(this)
        doneBtn.id = 1002
        doneBtn.setTextColor(Color.WHITE)
        doneBtn.setOnClickListener {
            Store.complete(this, tracker)
            refresh()
        }
        root.addView(doneBtn)

        body = LinearLayout(this)
        body.orientation = LinearLayout.VERTICAL
        body.setPadding(0, 30, 0, 0)
        root.addView(body)

        if (tracker.custom) {
            val del = Button(this)
            del.text = "இந்த டிராக்கரை நீக்கு"
            del.setTextColor(Color.WHITE)
            del.background = rounded(card, red)
            del.setOnClickListener {
                AlertDialog.Builder(this)
                    .setTitle("நீக்கணுமா?")
                    .setMessage("இந்த டிராக்கரும் அதன் நாட்களும் போயிடும்.")
                    .setPositiveButton("நீக்கு") { _, _ ->
                        Store.deleteTracker(this, tracker.key)
                        finish()
                    }
                    .setNegativeButton("வேண்டாம்", null)
                    .show()
            }
            val p = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            p.topMargin = 40
            root.addView(del, p)
        }

        setContentView(scroll)
        refresh()
    }

    override fun onResume() {
        super.onResume()
        if (::body.isInitialized) refresh()
    }

    private fun rounded(fill: Int, stroke: Int): GradientDrawable {
        val g = GradientDrawable()
        g.setColor(fill)
        g.cornerRadius = 28f
        g.setStroke(3, stroke)
        return g
    }

    private fun cell(text: String, weight: Float, color: Int, bold: Boolean): TextView {
        val t = TextView(this)
        t.text = text
        t.textSize = 15f
        t.setTextColor(color)
        t.gravity = Gravity.CENTER
        if (bold) t.typeface = Typeface.DEFAULT_BOLD
        t.setPadding(8, 18, 8, 18)
        t.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight)
        return t
    }

    private fun refresh() {
        val today = Store.dayIndex(this)
        val total = Store.doneCount(this, tracker)

        val sub = findViewById<TextView>(1001)
        sub.text = "முடிச்சது $total / ${tracker.days} நாள்  |  +${tracker.minutes} நிமிஷம் unlock"

        val doneBtn = findViewById<Button>(1002)
        val doneToday = Store.isDone(this, tracker.key, today)
        doneBtn.text = if (doneToday) "இன்னைக்கு முடிஞ்சது ✅" else "டாஸ்க் முடிச்சேன்"
        doneBtn.isEnabled = !doneToday
        doneBtn.background = rounded(if (doneToday) card else red, red)

        body.removeAllViews()

        val header = LinearLayout(this)
        header.orientation = LinearLayout.HORIZONTAL
        header.setBackgroundColor(red)
        header.addView(cell("நாள்", 1f, Color.WHITE, true))
        header.addView(cell("நிலை", 1f, Color.WHITE, true))
        body.addView(header)

        for (d in 1..tracker.days) {
            val done = Store.isDone(this, tracker.key, d)
            val mark = when {
                done -> "✅"
                d < today -> "❌"
                else -> "☐"
            }
            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.setBackgroundColor(
                if (d == today) Color.parseColor("#2A0E10")
                else if (d % 2 == 0) card else bg
            )
            row.addView(cell("நாள் $d", 1f, Color.WHITE, d == today))
            row.addView(cell(mark, 1f, Color.WHITE, false))
            body.addView(row)
        }
    }
}
