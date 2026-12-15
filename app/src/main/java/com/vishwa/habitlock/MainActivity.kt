package com.vishwa.habitlock

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var cards: LinearLayout

    private val bg = Color.parseColor("#000000")
    private val red = Color.parseColor("#E50914")
    private val card = Color.parseColor("#14181D")
    private val line = Color.parseColor("#333A42")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Store.startIfNeeded(this)
        Store.resetIfNewDay(this)

        val scroll = ScrollView(this)
        scroll.setBackgroundColor(bg)
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(40, 70, 40, 60)
        scroll.addView(root)

        val logo = ImageView(this)
        logo.setImageResource(R.drawable.logo1)
        logo.adjustViewBounds = true
        logo.scaleType = ImageView.ScaleType.FIT_CENTER
        root.addView(
            logo,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 520)
        )

        status = TextView(this)
        status.textSize = 17f
        status.setTextColor(Color.WHITE)
        status.gravity = Gravity.CENTER
        status.typeface = Typeface.DEFAULT_BOLD
        status.setPadding(24, 30, 24, 30)
        status.background = rounded(card, red)
        root.addView(status)

        val head = TextView(this)
        head.text = "என் டிராக்கர்கள்"
        head.textSize = 20f
        head.setTextColor(Color.WHITE)
        head.typeface = Typeface.DEFAULT_BOLD
        head.setPadding(8, 50, 8, 16)
        root.addView(head)

        cards = LinearLayout(this)
        cards.orientation = LinearLayout.VERTICAL
        root.addView(cards)

        val add = Button(this)
        add.text = "+ புது டிராக்கர்"
        add.setTextColor(Color.WHITE)
        add.background = rounded(red, red)
        add.setOnClickListener { showAddDialog() }
        val addParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        addParams.topMargin = 30
        root.addView(add, addParams)

        val access = Button(this)
        access.text = "Lock-ஐ ஆன் பண்ண: Accessibility settings"
        access.setTextColor(Color.WHITE)
        access.background = rounded(card, line)
        access.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        val accParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        accParams.topMargin = 20
        root.addView(access, accParams)

        setContentView(scroll)
    }

    override fun onResume() {
        super.onResume()
        Store.resetIfNewDay(this)
        refresh()
    }

    private fun rounded(fill: Int, stroke: Int): GradientDrawable {
        val g = GradientDrawable()
        g.setColor(fill)
        g.cornerRadius = 28f
        g.setStroke(3, stroke)
        return g
    }

    private fun refresh() {
        val day = Store.dayIndex(this)
        val leftMin = Store.remainingMs(this) / 60000L
        status.text = if (leftMin > 0)
            "Instagram, Facebook, YouTube திறந்திருக்கு\nமீதி: $leftMin நிமிஷம்"
        else
            "எல்லாம் லாக்\nடாஸ்க் முடிச்சா திறக்கும்"

        cards.removeAllViews()
        for (t in Store.trackers(this)) {
            val doneToday = Store.isDone(this, t.key, day)

            val box = LinearLayout(this)
            box.orientation = LinearLayout.VERTICAL
            box.setPadding(36, 30, 36, 30)
            box.background = rounded(card, line)

            val title = TextView(this)
            title.text = t.label
            title.textSize = 18f
            title.setTextColor(Color.WHITE)
            title.typeface = Typeface.DEFAULT_BOLD
            box.addView(title)

            val sub = TextView(this)
            sub.text = "முடிச்சது " + Store.doneCount(this, t) + " / " + t.days +
                " நாள்  |  +" + t.minutes + " நிமிஷம்"
            sub.textSize = 14f
            sub.setTextColor(Color.parseColor("#B0B7BF"))
            sub.setPadding(0, 6, 0, 14)
            box.addView(sub)

            val done = Button(this)
            done.text = if (doneToday) "இன்னைக்கு முடிஞ்சது ✅" else "டாஸ்க் முடிச்சேன்"
            done.isEnabled = !doneToday
            done.setTextColor(Color.WHITE)
            done.background = rounded(if (doneToday) card else red, red)
            done.setOnClickListener {
                Store.complete(this, t)
                refresh()
            }
            box.addView(done)

            box.setOnClickListener { openTracker(t.key) }

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = 24
            cards.addView(box, params)
        }
    }

    private fun openTracker(key: String) {
        val i = Intent(this, TrackerActivity::class.java)
        i.putExtra("key", key)
        startActivity(i)
    }

    private fun showAddDialog() {
        val form = LinearLayout(this)
        form.orientation = LinearLayout.VERTICAL
        form.setPadding(50, 30, 50, 10)

        val name = EditText(this)
        name.hint = "டிராக்கர் பெயர்"
        form.addView(name)

        val mins = EditText(this)
        mins.hint = "Unlock நிமிஷம்"
        mins.inputType = InputType.TYPE_CLASS_NUMBER
        form.addView(mins)

        val days = EditText(this)
        days.hint = "எத்தனை நாள் (எ.கா. 30)"
        days.inputType = InputType.TYPE_CLASS_NUMBER
        form.addView(days)

        AlertDialog.Builder(this)
            .setTitle("புது டிராக்கர்")
            .setView(form)
            .setPositiveButton("சேர்") { _, _ ->
                val m = mins.text.toString().toIntOrNull() ?: 15
                val d = days.text.toString().toIntOrNull() ?: 30
                Store.addTracker(this, name.text.toString(), m, d.coerceIn(1, 365))
                refresh()
            }
            .setNegativeButton("வேண்டாம்", null)
            .show()
    }
}
