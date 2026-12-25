package com.novakeyboard.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val bg = 0xFF171923.toInt()
    private val panel = 0xFF222634.toInt()
    private val accent = 0xFF7768F8.toInt()
    private val muted = 0xFFB5B8C8.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(32), dp(24), dp(24))
            setBackgroundColor(bg)
        }

        val logo = TextView(this).apply {
            text = "NOVA  ✦"
            textSize = 30f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            letterSpacing = 0.08f
        }
        root.addView(logo, LinearLayout.LayoutParams(-1, dp(70)))

        val title = TextView(this).apply {
            text = "Твоя новая клавиатура"
            textSize = 23f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        root.addView(title, LinearLayout.LayoutParams(-1, dp(44)))

        val subtitle = TextView(this).apply {
            text = "Русский и English • эмодзи • подсказки\nМинималистичный дизайн и работа офлайн"
            textSize = 14f
            setTextColor(muted)
            gravity = Gravity.CENTER
            setLineSpacing(dp(4).toFloat(), 1f)
        }
        root.addView(subtitle, LinearLayout.LayoutParams(-1, dp(64)))

        val preview = TextView(this).apply {
            text = "й  ц  у  к  е  н  г  ш  щ  з  х\nф  ы  в  а  п  р  о  л  д  ж  э\n⇧   я  ч  с  м  и  т  ь  б  ю   ⌫\n?123       🌐       Пробел       ↵"
            textSize = 17f
            setTextColor(0xFFF3F3FA.toInt())
            gravity = Gravity.CENTER
            typeface = android.graphics.Typeface.MONOSPACE
            setBackgroundColor(panel)
            setPadding(dp(8), dp(16), dp(8), dp(16))
        }
        val previewParams = LinearLayout.LayoutParams(-1, dp(150))
        previewParams.setMargins(0, dp(20), 0, dp(26))
        root.addView(preview, previewParams)

        val enable = makeButton("1. Включить клавиатуру", accent)
        enable.setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }
        root.addView(enable, buttonParams())

        val choose = makeButton("2. Выбрать Нова Клавиатуру", 0xFF34394B.toInt())
        choose.setOnClickListener {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }
        root.addView(choose, buttonParams())

        val privacy = TextView(this).apply {
            text = "🔒  Конфиденциальность\nКлавиатура не запрашивает доступ к интернету и не отправляет набранный текст. Подсказки формируются локально."
            textSize = 13f
            setTextColor(muted)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            setBackgroundColor(panel)
            setLineSpacing(dp(3).toFloat(), 1f)
        }
        val privacyParams = LinearLayout.LayoutParams(-1, -2)
        privacyParams.setMargins(0, dp(18), 0, 0)
        root.addView(privacy, privacyParams)

        val note = TextView(this).apply {
            text = "После включения выбери её в меню смены клавиатуры."
            textSize = 12f
            setTextColor(0xFF858A9C.toInt())
            gravity = Gravity.CENTER
        }
        val noteParams = LinearLayout.LayoutParams(-1, dp(54))
        root.addView(note, noteParams)

        setContentView(root)
    }

    private fun makeButton(label: String, color: Int) = Button(this).apply {
        text = label
        textSize = 14f
        isAllCaps = false
        setTextColor(0xFFFFFFFF.toInt())
        backgroundTintList = android.content.res.ColorStateList.valueOf(color)
        minHeight = dp(54)
        stateListAnimator = null
    }

    private fun buttonParams(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(-1, dp(56)).apply { bottomMargin = dp(10) }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
