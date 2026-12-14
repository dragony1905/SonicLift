package com.soniclift.app

import android.app.Activity
import android.media.audiofx.LoudnessEnhancer
import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface
import kotlin.math.log10

class MainActivity : Activity() {
    private var enhancer: LoudnessEnhancer? = null
    private lateinit var status: TextView
    private lateinit var percentLabel: TextView
    private lateinit var dbLabel: TextView
    private var percent = 100
    private var gainDb = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(18, 19, 25)
        window.navigationBarColor = Color.rgb(18, 19, 25)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(28, 42, 28, 24); setBackgroundColor(Color.rgb(18, 19, 25)) }
        fun label(text: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false) = TextView(this).apply {
            this.text = text; textSize = size; setTextColor(color); if (bold) typeface = Typeface.DEFAULT_BOLD; setPadding(0, 12, 0, 12)
        }
        root.addView(label("SonicLift", 32f, Color.rgb(236, 213, 144), true))
        root.addView(label("ROOTSUZ SES YÜKSELTİCİ", 12f, Color.LTGRAY, true))
        status = label("Ses efekti başlatılıyor…", 14f, Color.rgb(170, 210, 170)); root.addView(status)
        root.addView(label("Yükseltme seviyesi", 18f, Color.WHITE, true))
        percentLabel = label("100%", 28f, Color.rgb(236, 213, 144), true); root.addView(percentLabel)
        val percentSeek = SeekBar(this).apply { max = 1900; progress = 0 }
        root.addView(percentSeek, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60))
        percentSeek.setOnSeekBarChangeListener(listener { p -> percent = p + 100; percentLabel.text = "$percent%  •  ${"%.1f".format(dbFromPercent(percent))} dB"; applyGain() })
        root.addView(label("Kazanç sınırı", 18f, Color.WHITE, true))
        dbLabel = label("0 dB", 24f, Color.rgb(236, 213, 144), true); root.addView(dbLabel)
        val dbSeek = SeekBar(this).apply { max = 30; progress = 0 }
        root.addView(dbSeek, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60))
        dbSeek.setOnSeekBarChangeListener(listener { p -> gainDb = p; dbLabel.text = "+$gainDb dB"; applyGain() })
        root.addView(label("Not: 2000% yaklaşık +26 dB'dir. +30 dB yaklaşık %3162 genlik demektir. Android sürümü sistem geneli efekt kullanımını engelleyebilir. Yüksek seviyeler işitmeye zarar verebilir; dikkatli kullan.", 13f, Color.LTGRAY))
        root.addView(label("Sistem sesini yükseltme denemesi: Başarılı olursa diğer uygulamalara da etki edebilir. Garanti değildir.", 13f, Color.LTGRAY))
        setContentView(root); startEffect()
    }

    private fun listener(onProgress: (Int) -> Unit) = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) { onProgress(progress) }
        override fun onStartTrackingTouch(seekBar: SeekBar?) {}
        override fun onStopTrackingTouch(seekBar: SeekBar?) {}
    }
    private fun dbFromPercent(value: Int): Double = 20.0 * log10(value / 100.0)
    private fun startEffect() {
        try { enhancer = LoudnessEnhancer(0).also { it.enabled = true }; status.text = "Ses efekti etkinleştirildi (sistem geneli davranış cihaza bağlı)." }
        catch (e: Exception) { status.text = "Bu cihaz sistem geneli ses efektine izin vermedi: ${e.javaClass.simpleName}" }
    }
    private fun applyGain() {
        val requested = maxOf(gainDb, dbFromPercent(percent).toInt())
        try { enhancer?.setTargetGain(requested * 100); if (enhancer == null) status.text = "Ses efekti kullanılamıyor; yükseltme uygulanmadı." }
        catch (e: Exception) { status.text = "Kazanç uygulanamadı: ${e.javaClass.simpleName}" }
    }
    override fun onDestroy() { try { enhancer?.release() } catch (_: Exception) {}; enhancer = null; super.onDestroy() }
}
