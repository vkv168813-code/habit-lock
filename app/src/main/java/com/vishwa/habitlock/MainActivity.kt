package com.vishwa.habitlock
logo.setImageResource(R.drawable.logo1)
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var cards: LinearLayout

    private val bg = Color.parseColor("#0B0B0D")
    private val card = Color.parseColor("#1A1A1F")
    private val red = Color.parseColor("#E5191F")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Store.startIfNeeded(this)
        Store.resetIfNewDay(this)

        val scroll = ScrollView(this)
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(bg)
        root.setPadding(36, 70, 36, 60)
        scroll.addView(root)

        val logo = ImageView(this)
        logo.setImageResource(R.drawable.logo)
        logo.adjustViewBounds = true
        root.addView(logo, LinearLayout.LayoutParams(-1, 520))

        status = TextView(this)
        status.textSize = 17f
        status.setTextColor(Color.WHITE)
        status.gravity = Gravity.CENTER
        status.setPadding(24, 36, 24, 36)
        status.background = box(Color.parseColor("#2A0E10"), red)
        val sp = LinearLayout.LayoutParams(-1, -2)
        sp.setMargins(0, 24, 0, 24)
        root.addView(status, sp)

        cards = LinearLayout(this)
        cards.orientation = LinearLayout.VERTICAL
        root.addView(cards)

        root.addView(button("+  புது டிராக்கர் சேர்", red) { addDialog() })
        root.addView(button("Accessibility settings திற", card) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })

        setContentView(scroll)
    }

    override fun onResume() {
        super.onResume()
        Store.resetIfNewDay(this)
        refresh()
    }

    private fun refresh() {
        val left = Store.remainingMs(this) / 60000L
        val day = Store.dayIndex(this)
        status.text = if (left > 0)
            "திறந்திருக்கு: மீதி $left நிமிஷம்\nநாள் $day"
        else
            "Instagram, Facebook, YouTube லாக்\nடாஸ்க் முடிச்சா திறக்கும்\nநாள் $day"

        cards.removeAllViews()
        for (t in Store.trackers(this)) {
            val done = Store.doneCount(this, t)
            val today = Store.isDone(this, t.key, day)
            val tv = TextView(this)
            tv.text = t.label + "\n" + done + " / " + t.days + " நாள்   |   " +
                t.minutes + " நிமிஷம்   " + (if (today) "✅ இன்று முடிஞ்சது" else "⭕ இன்று பாக்கி")
            tv.textSize = 16f
            tv.setTextColor(Color.WHITE)
            tv.setPadding(36, 34, 36, 34)
            tv.background = box(card, if (today) Color.parseColor("#2E8B57") else Color.parseColor("#33333A"))
            tv.setOnClickListener {
                val i = Intent(this, TrackerActivity::class.java)
                i.putExtra("key", t.key)
                startActivity(i)
            }
            val lp = LinearLayout.LayoutParams(-1, -2)
            lp.setMargins(0, 12, 0, 12)
            cards.addView(tv, lp)
        }
    }

    private fun addDialog() {
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.setPadding(48, 24, 48, 0)
        val name = EditText(this)
        name.hint = "டிராக்கர் பெயர்"
        val mins = EditText(this)
        mins.hint = "unlock நிமிஷம் (உதா: 20)"
        mins.inputType = InputType.TYPE_CLASS_NUMBER
        val days = EditText(this)
        days.hint = "எத்தனை நாள் (உதா: 30)"
        days.inputType = InputType.TYPE_CLASS_NUMBER
        box.addView(name)
        box.addView(mins)
        box.addView(days)
        AlertDialog.Builder(this)
            .setTitle("புது டிராக்கர்")
            .setView(box)
            .setPositiveButton("சேர்") { _, _ ->
                val m = mins.text.toString().toIntOrNull() ?: 15
                val d = days.text.toString().toIntOrNull() ?: 30
                Store.addTracker(this, name.text.toString(), m, d.coerceIn(1, 365))
                refresh()
            }
            .setNegativeButton("வேண்டாம்", null)
            .show()
    }

    private fun button(text: String, color: Int, action: () -> Unit): TextView {
        val b = TextView(this)
        b.text = text
        b.textSize = 16f
        b.gravity = Gravity.CENTER
        b.setTextColor(Color.WHITE)
        b.setPadding(24, 34, 24, 34)
        b.background = box(color, color)
        b.setOnClickListener { action() }
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.setMargins(0, 18, 0, 6)
        b.layoutParams = lp
        return b 
    }

    private fun box(fill: Int, stroke: Int): GradientDrawable {
        val g = GradientDrawable()
        g.setColor(fill)
        g.cornerRadius = 28f
        g.setStroke(3, stroke)
        return g
        logo.setImageResource(R.drawable.logo1)
        
    }
}
