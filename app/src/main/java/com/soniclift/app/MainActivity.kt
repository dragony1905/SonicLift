package com.soniclift.app

import android.app.Activity
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.media.audiofx.LoudnessEnhancer
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import kotlin.math.log10

class MainActivity : Activity() {
    private var enhancer: LoudnessEnhancer? = null
    private lateinit var statusText: TextView
    private lateinit var statusDot: View
    private lateinit var percentValue: TextView
    private lateinit var dbValue: TextView
    private var percent = 100
    private var gainDb = 0

    private val bg = Color.rgb(10, 12, 20)
    private val panel = Color.rgb(22, 26, 40)
    private val muted = Color.rgb(151, 161, 183)
    private val accent = Color.rgb(111, 231, 211)
    private val gold = Color.rgb(245, 202, 116)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0

        val scroll = ScrollView(this).apply { setBackgroundColor(bg); isFillViewport = true }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(24), dp(22), dp(28))
        }
        scroll.addView(root)

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(LogoView(), LinearLayout.LayoutParams(dp(62), dp(62)))
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), 0, 0, 0) }
        brand.addView(text("SONICLIFT", 23f, Color.WHITE, true))
        brand.addView(text("AUDIO AMPLIFIER", 10f, muted, true).apply { letterSpacing = 0.18f })
        header.addView(brand, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(pill("ROOTSUZ", accent))
        root.addView(header)
        root.addView(space(26))

        root.addView(text("Sesin sınırlarını", 29f, Color.WHITE, true))
        root.addView(text("yeniden keşfet.", 29f, gold, true))
        root.addView(text("Ses seviyeni kontrol et, deneyimini kendine göre ayarla.", 13f, muted, false).apply {
            setPadding(0, dp(8), 0, 0)
        })
        root.addView(space(22))

        val statusCard = card()
        val statusRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        statusDot = View(this).apply { background = oval(if (enhancer == null) gold else accent) }
        statusRow.addView(statusDot, LinearLayout.LayoutParams(dp(9), dp(9)))
        val statusColumn = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(11), 0, 0, 0) }
        statusColumn.addView(text("SES MOTORU", 10f, muted, true).apply { letterSpacing = 0.12f })
        statusText = text("Bağlantı kontrol ediliyor…", 13f, Color.WHITE, true)
        statusColumn.addView(statusText)
        statusRow.addView(statusColumn, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        statusRow.addView(text("●", 14f, accent, true))
        statusCard.addView(statusRow)
        root.addView(statusCard)
        root.addView(space(16))

        val boostCard = card()
        boostCard.addView(sectionHeader("01", "YÜKSELTME SEVİYESİ"))
        val percentRow = LinearLayout(this).apply { gravity = Gravity.BOTTOM; orientation = LinearLayout.HORIZONTAL }
        percentValue = text("100%", 42f, gold, true)
        percentRow.addView(percentValue, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        percentRow.addView(text("MAKS. 2000%", 10f, muted, true).apply { setPadding(0, 0, 0, dp(8)) })
        boostCard.addView(percentRow)
        boostCard.addView(text("Ses genliği", 12f, muted, false))
        val percentSeek = SeekBar(this).apply {
            max = 1900
            progress = 0
            progressTintList = android.content.res.ColorStateList.valueOf(gold)
            thumbTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
        }
        boostCard.addView(percentSeek, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42)))
        percentSeek.setOnSeekBarChangeListener(listener { p ->
            percent = p + 100
            percentValue.text = "$percent%"
            applyGain()
        })
        root.addView(boostCard)
        root.addView(space(14))

        val gainCard = card()
        gainCard.addView(sectionHeader("02", "KAZANÇ AYARI"))
        val dbRow = LinearLayout(this).apply { gravity = Gravity.BOTTOM; orientation = LinearLayout.HORIZONTAL }
        dbValue = text("+0 dB", 34f, accent, true)
        dbRow.addView(dbValue, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        dbRow.addView(text("MAKS. +30 dB", 10f, muted, true).apply { setPadding(0, 0, 0, dp(7)) })
        gainCard.addView(dbRow)
        gainCard.addView(text("Ek kazanç", 12f, muted, false))
        val dbSeek = SeekBar(this).apply {
            max = 30
            progress = 0
            progressTintList = android.content.res.ColorStateList.valueOf(accent)
            thumbTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
        }
        gainCard.addView(dbSeek, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42)))
        dbSeek.setOnSeekBarChangeListener(listener { p ->
            gainDb = p
            dbValue.text = "+$gainDb dB"
            applyGain()
        })
        root.addView(gainCard)
        root.addView(space(18))

        val reset = TextView(this).apply {
            text = "↺     AYARLARI SIFIRLA"
            textSize = 12f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = rounded(Color.rgb(34, 40, 57), 16)
            setPadding(0, dp(16), 0, dp(16))
            setOnClickListener {
                percent = 100; gainDb = 0
                percentSeek.progress = 0; dbSeek.progress = 0
                percentValue.text = "100%"; dbValue.text = "+0 dB"
                applyGain()
            }
        }
        root.addView(reset)
        root.addView(space(20))

        val note = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(Color.rgb(42, 34, 26), 16)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        note.addView(text("⚠  DİKKATLİ KULLAN", 11f, gold, true))
        note.addView(text("Yüksek ses seviyeleri işitme duyuna zarar verebilir ve seste bozulmaya yol açabilir. Düşük seviyeden başlayarak dikkatlice artır.", 12f, Color.rgb(218, 205, 183), false).apply { setPadding(0, dp(7), 0, 0) })
        root.addView(note)
        root.addView(space(14))
        root.addView(text("Sistem genelinde çalışma Android sürümüne ve cihaz üreticisine bağlıdır. Her uygulamada çalışması garanti edilmez.", 11f, muted, false))
        root.addView(space(22))
        root.addView(text("SONICLIFT  •  MADE FOR YOUR SOUND", 9f, Color.rgb(91, 101, 124), true).apply {
            gravity = Gravity.CENTER
            letterSpacing = 0.12f
        })

        setContentView(scroll)
        startEffect()
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(18), dp(18), dp(16))
        background = rounded(panel, 22)
        elevation = dp(2).toFloat()
    }

    private fun sectionHeader(number: String, title: String): View {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, 0, 0, dp(16)) }
        row.addView(text(number, 11f, accent, true))
        row.addView(text("   $title", 11f, muted, true))
        return row
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }

    private fun pill(value: String, color: Int): TextView = text(value, 9f, color, true).apply {
        background = rounded(Color.rgb(24, 54, 54), 30)
        setPadding(dp(11), dp(8), dp(11), dp(8))
        letterSpacing = 0.08f
    }

    private fun space(height: Int): View = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(height)) }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }
    private fun oval(color: Int) = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(color)
    }

    private fun listener(onProgress: (Int) -> Unit) = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) { onProgress(progress) }
        override fun onStartTrackingTouch(seekBar: SeekBar?) {}
        override fun onStopTrackingTouch(seekBar: SeekBar?) {}
    }

    private fun dbFromPercent(value: Int): Double = 20.0 * log10(value / 100.0)

    private fun startEffect() {
        try {
            enhancer = LoudnessEnhancer(0).also { it.enabled = true }
            statusText.text = "Ses efekti başlatıldı • cihaz desteğine bağlı"
            statusDot.background = oval(accent)
        } catch (e: Exception) {
            statusText.text = "Bu cihazda ses efekti kullanılamıyor"
            statusDot.background = oval(gold)
        }
    }

    private fun applyGain() {
        val requested = maxOf(gainDb, dbFromPercent(percent).toInt())
        try {
            enhancer?.setTargetGain(requested * 100)
            if (enhancer == null) statusText.text = "Ses efekti kullanılamıyor"
        } catch (e: Exception) {
            statusText.text = "Kazanç uygulanamadı: ${e.javaClass.simpleName}"
        }
    }

    override fun onDestroy() {
        try { enhancer?.release() } catch (_: Exception) {}
        enhancer = null
        super.onDestroy()
    }

    private inner class LogoView : View(this@MainActivity) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat(); val h = height.toFloat()
            val rect = RectF(0f, 0f, w, h)
            paint.shader = LinearGradient(0f, 0f, w, h, Color.rgb(79, 219, 203), Color.rgb(86, 103, 205), Shader.TileMode.CLAMP)
            canvas.drawRoundRect(rect, dp(20).toFloat(), dp(20).toFloat(), paint)
            paint.shader = null
            paint.color = Color.argb(35, 255, 255, 255)
            canvas.drawCircle(w * .78f, h * .18f, w * .27f, paint)
            paint.color = Color.WHITE
            paint.strokeWidth = dp(3).toFloat()
            paint.strokeCap = Paint.Cap.ROUND
            val bars = floatArrayOf(.28f, .44f, .65f, .42f, .78f, .48f, .30f)
            for (i in bars.indices) {
                val x = w * (.22f + i * .095f)
                val half = h * bars[i] * .36f
                canvas.drawLine(x, h / 2f - half, x, h / 2f + half, paint)
            }
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = dp(1.5f.toInt()).toFloat()
            paint.color = Color.argb(180, 255, 255, 255)
            canvas.drawRoundRect(RectF(dp(1).toFloat(), dp(1).toFloat(), w - dp(1), h - dp(1)), dp(19).toFloat(), dp(19).toFloat(), paint)
            paint.style = Paint.Style.FILL
        }
    }
}
