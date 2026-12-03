
package com.vehiclebill.calculator

import android.app.Activity
import android.os.Bundle
import android.graphics.Typeface
import android.view.ViewGroup
import android.widget.*
import android.text.InputType

class MainActivity : Activity() {

    private val starts = mutableListOf<EditText>()
    private val ends = mutableListOf<EditText>()
    private lateinit var nightsInput: EditText
    private lateinit var result: TextView

    private val dayRate = 1700.0
    private val kmRate = 12.0
    private val nightRate = 500.0
    private val gstRate = 0.05
    private val dailyLimit = 80.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(20, 20, 20, 20)

        val scroll = ScrollView(this)
        scroll.addView(layout)

        fun heading(text: String) {
            val t = TextView(this)
            t.text = text
            t.textSize = 20f
            t.setTypeface(null, Typeface.BOLD)
            t.setPadding(0, 18, 0, 12)
            layout.addView(t)
        }

        fun field(hint: String): EditText {
            val e = EditText(this)
            e.hint = hint
            e.inputType = InputType.TYPE_CLASS_NUMBER or
                InputType.TYPE_NUMBER_FLAG_DECIMAL
            e.textSize = 16f
            layout.addView(e)
            return e
        }

        heading("VEHICLE BILL CALCULATOR")

        val info = TextView(this)
        info.text = "Day Payment: Rs. 1700 | Rate/KM: Rs. 12\nDaily Limit: 80 KM | Night: Rs. 500 | GST: 5%"
        info.textSize = 15f
        layout.addView(info)

        heading("Daily KM Details")

        for (i in 1..4) {
            val title = TextView(this)
            title.text = "DAY $i"
            title.textSize = 17f
            title.setTypeface(null, Typeface.BOLD)
            layout.addView(title)

            starts.add(field("Day $i - Starting KM"))
            ends.add(field("Day $i - Closing KM"))
        }

        heading("Night Details")
        nightsInput = field("Total Nights (Enter 0 if none)")

        val calculate = Button(this)
        calculate.text = "CALCULATE BILL"
        layout.addView(calculate)

        result = TextView(this)
        result.textSize = 17f
        result.setPadding(0, 24, 0, 24)
        layout.addView(result)

        calculate.setOnClickListener {
            calculateBill()
        }

        val reset = Button(this)
        reset.text = "RESET"
        layout.addView(reset)

        reset.setOnClickListener {
            starts.forEach { it.text.clear() }
            ends.forEach { it.text.clear() }
            nightsInput.text.clear()
            result.text = ""
        }

        setContentView(scroll)
    }

    private fun calculateBill() {
        var totalDistance = 0.0
        var totalDays = 0
        var error = false

        for (i in starts.indices) {
            val s = starts[i].text.toString().toDoubleOrNull()
            val e = ends[i].text.toString().toDoubleOrNull()

            if (s == null && e == null) continue

            if (s == null || e == null || e < s) {
                error = true
                break
            }

            totalDistance += e - s
            totalDays++
        }

        if (error || totalDays == 0) {
            result.text = "Please enter valid Starting KM and Closing KM."
            return
        }

        val nights = nightsInput.text.toString()
            .toDoubleOrNull() ?: 0.0

        if (nights < 0) {
            result.text = "Please enter valid Nights."
            return
        }

        val limit = totalDays * dailyLimit
        val extraKm = maxOf(0.0, totalDistance - limit)

        val dayPayment = totalDays * dayRate
        val kmPayment = extraKm * kmRate
        val nightPayment = nights * nightRate

        val subtotal = dayPayment + kmPayment + nightPayment
        val gst = subtotal * gstRate
        val total = subtotal + gst

        result.text = """
            VEHICLE BILL SUMMARY
            ----------------------------
            Total Distance: ${"%.2f".format(totalDistance)} KM
            Total Days: $totalDays
            Daily Limit: ${"%.2f".format(limit)} KM
            Extra KM: ${"%.2f".format(extraKm)} KM

            Day Payment: Rs. ${"%.2f".format(dayPayment)}
            KM Payment: Rs. ${"%.2f".format(kmPayment)}
            Night Payment: Rs. ${"%.2f".format(nightPayment)}

            Total Payment: Rs. ${"%.2f".format(subtotal)}
            GST (5%): Rs. ${"%.2f".format(gst)}
            ----------------------------
            FINAL BILL: Rs. ${"%.2f".format(total)}
        """.trimIndent()
    }
}
