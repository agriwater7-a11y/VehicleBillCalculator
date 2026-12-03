package com.vehiclebill.calculator

import android.app.Activity
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import java.text.NumberFormat
import java.util.Locale

class MainActivity : Activity() {
    private data class DayRow(val start: EditText, val end: EditText, val nights: EditText, val distance: TextView)
    private val rows = mutableListOf<DayRow>()
    private lateinit var daysContainer: LinearLayout
    private lateinit var result: TextView
    private lateinit var dayRate: EditText
    private lateinit var kmRate: EditText
    private lateinit var nightRate: EditText
    private lateinit var gstRate: EditText
    private lateinit var dailyLimit: EditText
    private lateinit var otherCharges: EditText
    private var lastSummary = ""
    private val currency = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        addDay("94040", "94338", "0")
        addDay("94338", "94529", "0")
        addDay()
        addDay()
        calculate()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20, 22, 20, 28) }
        scroll.addView(root)
        setContentView(scroll)

        root.addView(text("VEHICLE BILL CALCULATOR", 24f, true, 0xFF155E75.toInt()))
        root.addView(text("ਗੱਡੀ ਦੇ ਕਿਲੋਮੀਟਰ ਅਤੇ ਬਿੱਲ ਦੀ ਗਣਨਾ", 14f, false, 0xFF555555.toInt()))
        root.addView(section("1. DAILY KM DETAILS"))
        daysContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(daysContainer)
        val dayButtons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        dayButtons.addView(button("+ Add Day") { addDay(); calculate() }, LinearLayout.LayoutParams(0, -2, 1f))
        dayButtons.addView(button("Remove Last") { if (rows.size > 1) { rows.removeAt(rows.lastIndex); daysContainer.removeViewAt(daysContainer.childCount - 1); calculate() } }, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(dayButtons)

        root.addView(section("2. CHARGES SETTINGS"))
        dayRate = field(root, "Day Payment (₹)", "1700")
        kmRate = field(root, "Rate per Extra KM (₹)", "12")
        nightRate = field(root, "Night Payment (₹)", "500")
        gstRate = field(root, "GST (%)", "5")
        dailyLimit = field(root, "Daily Limit (KM)", "80")
        otherCharges = field(root, "Other Charges (₹)", "0")
        root.addView(section("3. BILL SUMMARY"))
        result = text("", 16f, false, 0xFF202020.toInt())
        result.setPadding(16, 16, 16, 16)
        result.setBackgroundColor(0xFFF1F5F9.toInt())
        root.addView(result)
        root.addView(button("CALCULATE BILL") { calculate() })
        root.addView(button("SAVE BILL AS PDF") { calculate(); createPdf() })
        root.addView(button("RESET KM ENTRIES") {
            rows.clear(); daysContainer.removeAllViews()
            repeat(4) { addDay() }
            calculate()
        })
        root.addView(text("Note: Extra KM = Total KM − (Working Days × Daily Limit). GST is calculated on total charges.", 12f, false, 0xFF666666.toInt()))
    }

    private fun section(s: String) = text(s, 16f, true, 0xFF155E75.toInt()).apply { setPadding(0, 22, 0, 10) }
    private fun text(s: String, size: Float, bold: Boolean, color: Int) = TextView(this).apply {
        text = s; textSize = size; setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }
    private fun button(label: String, action: () -> Unit) = Button(this).apply { text = label; setOnClickListener { action() } }
    private fun field(parent: LinearLayout, label: String, value: String): EditText {
        parent.addView(text(label, 13f, true, 0xFF444444.toInt()))
        val e = EditText(this).apply { setText(value); textSize = 16f; inputType = 8194; setSingleLine(true) }
        parent.addView(e)
        e.setOnFocusChangeListener { _, hasFocus -> if (!hasFocus && ::result.isInitialized) calculate() }
        return e
    }
    private fun addDay(startValue: String = "", endValue: String = "", nightValue: String = "0") {
        val card = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(12, 10, 12, 10); setBackgroundColor(0xFFE8F3F7.toInt()) }
        val title = text("DAY ${rows.size + 1}", 15f, true, 0xFF155E75.toInt())
        card.addView(title)
        val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        fun input(hint: String, value: String): EditText = EditText(this).apply {
            this.hint = hint; setText(value); textSize = 14f; inputType = 8194; setSingleLine(true)
        }
        val start = input("Starting KM", startValue)
        val end = input("Closing KM", endValue)
        line.addView(start, LinearLayout.LayoutParams(0, -2, 1f))
        line.addView(end, LinearLayout.LayoutParams(0, -2, 1f))
        card.addView(line)
        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val night = input("Night count", nightValue)
        val dist = text("0 KM", 14f, true, 0xFF166534.toInt())
        bottom.addView(night, LinearLayout.LayoutParams(0, -2, 1f))
        bottom.addView(dist, LinearLayout.LayoutParams(0, -2, 1f))
        card.addView(bottom)
        daysContainer.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 10 })
        val row = DayRow(start, end, night, dist); rows.add(row)
        val watcher = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, before: Int, count: Int) { calculate() }
            override fun afterTextChanged(s: android.text.Editable?) {}
        }
        start.addTextChangedListener(watcher); end.addTextChangedListener(watcher); night.addTextChangedListener(watcher)
    }
    private fun num(e: EditText): Double = e.text.toString().toDoubleOrNull() ?: 0.0
    private fun fmt(v: Double) = currency.format(v)

    private fun calculate() {
        if (!::result.isInitialized) return
        var workingDays = 0
        var totalKm = 0.0
        var nights = 0.0
        rows.forEach { r ->
            val a = r.start.text.toString().toDoubleOrNull()
            val b = r.end.text.toString().toDoubleOrNull()
            val valid = a != null && b != null && b >= a
            val km = if (valid) b!! - a!! else 0.0
            if (valid) workingDays++
            totalKm += km
            nights += r.nights.text.toString().toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            r.distance.text = if (valid) "$km KM" else "0 KM"
        }
        val limitKm = workingDays * num(dailyLimit).coerceAtLeast(0.0)
        val extraKm = (totalKm - limitKm).coerceAtLeast(0.0)
        val dayPay = workingDays * num(dayRate)
        val kmPay = extraKm * num(kmRate)
        val nightPay = nights * num(nightRate)
        val other = num(otherCharges)
        val subtotal = dayPay + kmPay + nightPay + other
        val tax = subtotal * num(gstRate) / 100.0
        val grand = subtotal + tax
        lastSummary = "VEHICLE BILL SUMMARY\nWorking Days: $workingDays\nTotal Distance: $totalKm KM\nDaily Limit: $limitKm KM\nExtra Distance: $extraKm KM\nDay Payment: ${fmt(dayPay)}\nKM Payment: ${fmt(kmPay)}\nNight Payment ($nights): ${fmt(nightPay)}\nOther Charges: ${fmt(other)}\nSubtotal: ${fmt(subtotal)}\nGST (${num(gstRate)}%): ${fmt(tax)}\nFINAL BILL: ${fmt(grand)}"
        result.text = "Working Days: $workingDays\nTotal Distance: $totalKm KM\nDaily Limit: $limitKm KM\nExtra KM: $extraKm KM\n\nDay Payment: ${fmt(dayPay)}\nKM Payment: ${fmt(kmPay)}\nNight Payment: ${fmt(nightPay)}\nOther Charges: ${fmt(other)}\nSubtotal: ${fmt(subtotal)}\nGST: ${fmt(tax)}\n\nFINAL BILL: ${fmt(grand)}"
    }

    private fun createPdf() {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val paint = Paint().apply { textSize = 16f; color = 0xFF111111.toInt(); isAntiAlias = true }
        var y = 60f
        lastSummary.lines().forEachIndexed { i, line ->
            paint.textSize = if (i == 0 || line.startsWith("FINAL BILL")) 20f else 15f
            paint.typeface = if (i == 0 || line.startsWith("FINAL BILL")) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            page.canvas.drawText(line, 48f, y, paint); y += 32f
        }
        doc.finishPage(page)
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE); type = "application/pdf"; putExtra(Intent.EXTRA_TITLE, "Vehicle_Bill.pdf")
        }
        pendingPdf = doc
        @Suppress("DEPRECATION")
        startActivityForResult(intent, 501)
    }
    private var pendingPdf: PdfDocument? = null
    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 501) {
            val doc = pendingPdf; pendingPdf = null
            if (resultCode == Activity.RESULT_OK && data?.data != null && doc != null) {
                contentResolver.openOutputStream(data.data!!)?.use { doc.writeTo(it) }
                Toast.makeText(this, "PDF saved successfully", Toast.LENGTH_LONG).show()
            }
            doc?.close()
        }
    }
}
