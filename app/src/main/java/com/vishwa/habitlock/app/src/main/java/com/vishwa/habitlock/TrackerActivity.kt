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
    private lateinit var summary: TextView

    private val red = Color.parseColor("#E50914")
    private val card = Color.parseColor("#14181D")
    private val line = Color.parseColor("#333A42")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val key = intent.getStringExtra("key")
        if (key == null) {
            finish()
            return
        }
        val found = Store.trackers(this).firstOrNull { it.key == key }
        if (found == null) {
            finish()
            return
        }
        tracker = found

        val scroll = ScrollView(this)
        scroll.setBackgroundColor(Color.BLACK)
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(40, 70, 40, 60)
        scroll.addView(root)

        val back = Button(this)
        back.text = Lang.t(this, "< பின்னால்", "< Back")
        back.setTextColor(Color.WHITE)
        back.background = rounded(card, line)
        back.setOnClickListener { finish() }
        root.addView(back)

        val title = TextView(this)
        title.text = Lang.trackerLabel(this, tracker.key, tracker.label)
        title.textSize = 26f
        title.setTextColor(Color.WHITE)
        title.typeface = Typeface.DEFAULT_BOLD
        title.setPadding(8, 40, 8, 8)
        root.addView(title)

        summary = TextView(this)
        summary.textSize = 15f
        summary.setTextColor(Color.parseColor("#B0B7BF"))
        summary.setPadding(8, 0, 8, 30)
        root.addView(summary)

        body = LinearLayout(this)
        body.orientation = LinearLayout.VERTICAL
        root.addView(body)

        if (tracker.custom) {
            val del = Button(this)
            del.text = Lang.t(this, "இந்த டிராக்கரை நீக்கு", "Delete this tracker")
            del.setTextColor(Color.WHITE)
            del.background = rounded(red, red)
            del.setOnClickListener {
                AlertDialog.Builder(this)
                    .setTitle(Lang.t(this, "நீக்கணுமா?", "Delete?"))
                    .setMessage(
                        Lang.t(
                            this,
                            "இந்த டிராக்கரும் அதன் நாள் பதிவுகளும் போயிடும்.",
                            "This tracker and its day records will be removed."
                        )
                    )
                    .setPositiveButton(Lang.t(this, "நீக்கு", "Delete")) { _, _ ->
                        Store.deleteTracker(this, tracker.key)
                        finish()
                    }
                    .setNegativeButton(Lang.t(this, "வேண்டாம்", "Cancel"), null)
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
    }

    override fun onResume() {
        super.onResume()
        if (::tracker.isInitialized) refresh()
    }

    private fun rounded(fill: Int, stroke: Int): GradientDrawable {
        val g = GradientDrawable()
        g.setColor(fill)
        g.cornerRadius = 20f
        g.setStroke(3, stroke)
        return g
    }

    private fun cell(text: String, color: Int, bold: Boolean): TextView {
        val t = TextView(this)
        t.text = text
        t.textSize = 16f
        t.setTextColor(color)
        t.gravity = Gravity.CENTER
        t.setPadding(10, 22, 10, 22)
        if (bold) t.typeface = Typeface.DEFAULT_BOLD
        t.layoutParams = LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1f
        )
        return t
    }

    private fun refresh() {
        val today = Store.dayIndex(this)
        val done = Store.doneCount(this, tracker)
        summary.text = Lang.t(
            this,
            "முடிச்சது $done / ${tracker.days} நாள்  |  ஒரு நாளுக்கு +${tracker.minutes} நிமிஷம்",
            "Done $done / ${tracker.days} days  |  +${tracker.minutes} min per day"
        )

        body.removeAllViews()

        val header = LinearLayout(this)
        header.orientation = LinearLayout.HORIZONTAL
        header.background = rounded(red, red)
        header.addView(cell(Lang.t(this, "நாள்", "Day"), Color.WHITE, true))
        header.addView(cell(Lang.t(this, "நிலை", "Status"), Color.WHITE, true))
        body.addView(header)

        for (d in 1..tracker.days) {
            val isDone = Store.isDone(this, tracker.key, d)
            val mark = when {
                isDone -> "✅"
                d < today -> "❌"
                else -> "☐"
            }
            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            val fill = if (d == today) Color.parseColor("#2A1013") else card
            row.background = rounded(fill, line)
            row.addView(
                cell(Lang.t(this, "நாள் $d", "Day $d"), Color.WHITE, d == today)
            )
            row.addView(cell(mark, Color.WHITE, false))
            val p = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            p.topMargin = 8
            body.addView(row, p)
        }
    }
}
