package com.novakeyboard.app

import android.inputmethodservice.InputMethodService
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.text.TextUtils
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

class NovaKeyboardService : InputMethodService() {
    private val background = 0xFF171923.toInt()
    private val keyColor = 0xFF2A2E3B.toInt()
    private val specialColor = 0xFF3B4052.toInt()
    private val accentColor = 0xFF7768F8.toInt()
    private val textColor = 0xFFF4F4FA.toInt()
    private val secondaryText = 0xFFB9BDCC.toInt()

    private var language = Language.RU
    private var symbols = false
    private var emojiMode = false
    private var shifted = false
    private var root: LinearLayout? = null
    private var candidateRow: LinearLayout? = null
    private var keysArea: LinearLayout? = null

    private enum class Language { RU, EN }

    override fun onCreateInputView(): View {
        return buildKeyboard().also { root = it }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        symbols = false
        emojiMode = false
        shifted = false
        updateKeyboard()
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        refreshCandidates()
    }

    private fun buildKeyboard(): LinearLayout {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(5), dp(4), dp(6))
            setBackgroundColor(background)
            isClickable = true
        }
        candidateRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        container.addView(candidateRow, LinearLayout.LayoutParams(-1, dp(42)))
        keysArea = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        container.addView(keysArea, LinearLayout.LayoutParams(-1, -2))
        root = container
        updateKeyboard()
        return container
    }

    private fun updateKeyboard() {
        val area = keysArea ?: return
        area.removeAllViews()
        if (emojiMode) {
            buildEmojiPanel(area)
        } else if (symbols) {
            buildSymbolKeys(area)
        } else {
            buildLetterKeys(area)
        }
        refreshCandidates()
    }

    private fun buildLetterKeys(area: LinearLayout) {
        val first = if (language == Language.RU) "йцукенгшщзх" else "qwertyuiop"
        val second = if (language == Language.RU) "фывапролджэ" else "asdfghjkl"
        val third = if (language == Language.RU) "ячсмитьбю" else "zxcvbnm"
        addLetterRow(area, first.map { it.toString() }, 0)
        addLetterRow(area, second.map { it.toString() }, 1)

        val thirdRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        addKey(thirdRow, "⇧", 1.25f, specialColor) { shifted = !shifted; updateKeyboard() }
        third.forEach { char ->
            addKey(thirdRow, displayChar(char), 1f, keyColor) { typeCharacter(char.toString()) }
        }
        addKey(thirdRow, "⌫", 1.25f, specialColor) { deleteCharacter() }
        addRow(area, thirdRow)
        addBottomRow(area, false)
    }

    private fun addLetterRow(area: LinearLayout, letters: List<String>, row: Int) {
        val line = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        letters.forEach { key ->
            addKey(line, displayChar(key[0]), 1f, keyColor) { typeCharacter(key) }
        }
        addRow(area, line)
    }

    private fun buildSymbolKeys(area: LinearLayout) {
        val rows = listOf(
            listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
            listOf("@", "#", "$", "%", "&", "-", "+", "(", ")", "/"),
            listOf("=", "*", "\"", "'", ":", ";", "!", "?", "⌫")
        )
        rows.forEachIndexed { index, values ->
            val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
            values.forEach { value ->
                val special = value == "⌫"
                addKey(line, value, if (special) 1.25f else 1f, if (special) specialColor else keyColor) {
                    if (value == "⌫") deleteCharacter() else typeCharacter(value)
                }
            }
            addRow(area, line)
        }
        addBottomRow(area, true)
    }

    private fun addBottomRow(area: LinearLayout, isSymbols: Boolean) {
        val line = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        addKey(line, if (isSymbols) "АБВ" else "?123", 1.35f, specialColor, 13f) {
            symbols = !symbols
            updateKeyboard()
        }
        addKey(line, "🌐", 1f, specialColor, 16f) {
            language = if (language == Language.RU) Language.EN else Language.RU
            shifted = false
            updateKeyboard()
        }
        addKey(line, ",", 0.8f, keyColor) { typeCharacter(",") }
        addKey(line, if (language == Language.RU) "Русский" else "English", 4.2f, keyColor, 13f) {
            typeCharacter(" ")
        }
        addKey(line, ".", 0.8f, keyColor) { typeCharacter(".") }
        addKey(line, enterLabel(), 1.25f, accentColor, 17f) { handleEnter() }
        addRow(area, line, 51)
    }

    private fun buildEmojiPanel(area: LinearLayout) {
        val emojis = listOf(
            listOf("😀", "😃", "😄", "😁", "😆", "😅", "😂", "🤣"),
            listOf("😊", "😍", "🥰", "😘", "😎", "🤔", "😭", "😡"),
            listOf("👍", "👎", "👏", "🙏", "❤️", "🔥", "🎉", "💯"),
            listOf("🐱", "🐶", "🦊", "🐻", "🐼", "🌸", "⚡", "⭐"),
            listOf("🍕", "🍔", "🍟", "🍎", "🍓", "☕", "🎮", "🚀")
        )
        emojis.forEach { row ->
            val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
            row.forEach { emoji ->
                addKey(line, emoji, 1f, keyColor, 22f) { currentInputConnection?.commitText(emoji, 1) }
            }
            addRow(area, line, 43)
        }
        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        addKey(bottom, "ABC", 1.2f, accentColor, 13f) { emojiMode = false; updateKeyboard() }
        addKey(bottom, "⌫", 1f, specialColor) { deleteCharacter() }
        addKey(bottom, "Пробел", 4f, keyColor, 13f) { typeCharacter(" ") }
        addKey(bottom, enterLabel(), 1.3f, accentColor, 16f) { handleEnter() }
        addRow(area, bottom, 49)
    }

    private fun addRow(parent: LinearLayout, row: LinearLayout, height: Int = 47) {
        val params = LinearLayout.LayoutParams(-1, dp(height))
        params.setMargins(0, dp(2), 0, dp(2))
        parent.addView(row, params)
    }

    private fun addKey(
        row: LinearLayout,
        label: String,
        weight: Float,
        color: Int,
        size: Float = 19f,
        action: () -> Unit
    ) {
        val key = TextView(this).apply {
            text = label
            textSize = size
            setTextColor(textColor)
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            background = rounded(color, dp(7))
            isFocusable = false
            isClickable = true
            setOnClickListener {
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                action()
            }
        }
        val params = LinearLayout.LayoutParams(0, -1, weight)
        params.setMargins(dp(2), dp(1), dp(2), dp(1))
        row.addView(key, params)
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
    }

    private fun typeCharacter(value: String) {
        val ic = currentInputConnection ?: return
        val out = if (value.length == 1 && value[0].isLetter()) {
            if (shifted || shouldAutoCapitalize()) value.uppercase(Locale.getDefault()) else value.lowercase(Locale.getDefault())
        } else value
        ic.commitText(out, 1)
        if (shifted) shifted = false
        updateKeyboard()
    }

    private fun displayChar(char: Char): String {
        return if (shifted || shouldAutoCapitalize()) char.uppercaseChar().toString() else char.toString()
    }

    private fun shouldAutoCapitalize(): Boolean {
        val ic = currentInputConnection ?: return false
        return try {
            val capsMode = ic.getCursorCapsMode(TextUtils.CAP_MODE_SENTENCES)
            capsMode != 0
        } catch (_: Exception) {
            false
        }
    }

    private fun deleteCharacter() {
        val ic = currentInputConnection ?: return
        val before = ic.getTextBeforeCursor(2, 0)
        if (!before.isNullOrEmpty()) {
            val last = before.last()
            val count = if (Character.isLowSurrogate(last) && before.length >= 2 && Character.isHighSurrogate(before[before.length - 2])) 2 else 1
            ic.deleteSurroundingText(count, 0)
        }
        refreshCandidates()
    }

    private fun handleEnter() {
        val ic = currentInputConnection ?: return
        val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(action)
        } else {
            ic.commitText("\n", 1)
        }
    }

    private fun enterLabel(): String {
        return when (currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)) {
            EditorInfo.IME_ACTION_GO -> "➜"
            EditorInfo.IME_ACTION_SEARCH -> "⌕"
            EditorInfo.IME_ACTION_SEND -> "➤"
            EditorInfo.IME_ACTION_NEXT -> "↓"
            EditorInfo.IME_ACTION_DONE -> "✓"
            else -> "↵"
        }
    }

    private fun refreshCandidates() {
        val row = candidateRow ?: return
        row.removeAllViews()
        val emoji = TextView(this).apply {
            text = "☻"
            textSize = 22f
            gravity = Gravity.CENTER
            setTextColor(secondaryText)
            setOnClickListener {
                emojiMode = !emojiMode
                updateKeyboard()
            }
        }
        row.addView(emoji, LinearLayout.LayoutParams(dp(42), -1))

        if (emojiMode) {
            addCandidate(row, "Эмодзи", false) {}
        } else if (isPasswordField()) {
            addCandidate(row, "Защищённое поле", false) {}
        } else {
            val prefix = currentWord()
            val suggestions = suggestionsFor(prefix)
            if (suggestions.isEmpty()) {
                addCandidate(row, if (language == Language.RU) "Русский" else "English", false) {}
            } else {
                suggestions.forEach { word -> addCandidate(row, word, true) { replaceCurrentWord(word) } }
            }
        }
        val spacer = View(this)
        row.addView(spacer, LinearLayout.LayoutParams(0, 1, 1f))
        val settings = TextView(this).apply {
            text = "⚙"
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(secondaryText)
            setOnClickListener {
                val intent = android.content.Intent(this@NovaKeyboardService, MainActivity::class.java)
                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }
        }
        row.addView(settings, LinearLayout.LayoutParams(dp(38), -1))
    }

    private fun addCandidate(row: LinearLayout, value: String, clickable: Boolean, action: () -> Unit) {
        val view = TextView(this).apply {
            text = value
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(if (clickable) textColor else secondaryText)
            setPadding(dp(7), 0, dp(7), 0)
            if (clickable) setOnClickListener(action)
        }
        row.addView(view, LinearLayout.LayoutParams(0, -1, 1f))
    }

    private fun isPasswordField(): Boolean {
        val type = currentInputEditorInfo?.inputType ?: return false
        val variation = type and InputType.TYPE_MASK_VARIATION
        return variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
            variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
    }

    private fun currentWord(): String {
        val before = currentInputConnection?.getTextBeforeCursor(48, 0)?.toString().orEmpty()
        return before.takeLastWhile { it.isLetter() }
    }

    private fun suggestionsFor(prefix: String): List<String> {
        if (prefix.length < 2) return emptyList()
        val words = if (language == Language.RU) RU_WORDS else EN_WORDS
        return words.asSequence()
            .filter { it.startsWith(prefix.lowercase(Locale.getDefault())) && it != prefix.lowercase(Locale.getDefault()) }
            .take(3)
            .toList()
    }

    private fun replaceCurrentWord(word: String) {
        val ic = currentInputConnection ?: return
        val old = currentWord()
        if (old.isNotEmpty()) {
            ic.deleteSurroundingText(old.length, 0)
            ic.commitText(word, 1)
        }
        refreshCandidates()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private val RU_WORDS = listOf(
            "привет", "приветик", "приложение", "программа", "пожалуйста", "почему", "потом", "проверка", "просто", "прекрасно",
            "сегодня", "сейчас", "спасибо", "сделать", "сможешь", "хорошо", "хороший", "хотел", "хочу", "человек",
            "клавиатура", "компьютер", "телефон", "работает", "возможно", "вместе", "всё", "будет", "можно", "нужно",
            "давай", "когда", "который", "новый", "новая", "мне", "тебе", "только", "тоже", "очень"
        )
        private val EN_WORDS = listOf(
            "hello", "help", "here", "have", "happy", "how", "home", "hope", "keyboard", "keyboards",
            "computer", "cool", "could", "thanks", "thank", "there", "their", "this", "that", "the",
            "beautiful", "because", "good", "great", "google", "phone", "please", "people", "today", "tomorrow"
        )
    }
}
