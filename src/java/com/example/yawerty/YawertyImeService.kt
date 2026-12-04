// SPDX-FileCopyrightText: 2026 Oleg Shalaev <oleg@chalaev.com>
// SPDX-License-Identifier: GPL-3.0-or-later

package com.example.yawerty

import android.content.res.Configuration
import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.Toast

enum class ShiftState {OFF,SHIFTED,LOCKED}

class YawertyImeService : InputMethodService() {
    private var isRussianEnabled = true
    private val engine = PhoneticEngine()
    private var lastCommittedLength = 0
    private var shiftState = ShiftState.OFF

    private val letterButtons = mutableMapOf<Int, Pair<String, String>>() // buttonId -> (lower, upper)
    private var btnShift: Button? = null

    override fun onCreateInputView(): View {
        val view = layoutInflater.inflate(R.layout.input_view, null)

	letterButtons[R.id.btn_yu] = Pair("ю", "Ю")
	letterButtons[R.id.btn_2] = Pair("2", "ё")
	letterButtons[R.id.btn_3] = Pair("3", "ъ")
	letterButtons[R.id.btn_4] = Pair("4", "Ё")
	letterButtons[R.id.btn_5] = Pair("5", "%")
	letterButtons[R.id.btn_6] = Pair("6", "^")
	letterButtons[R.id.btn_7] = Pair("7", "&")
	letterButtons[R.id.btn_8] = Pair("8", "*")
	letterButtons[R.id.btn_9] = Pair("9", "(")
	letterButtons[R.id.btn_0] = Pair("0", ")")
	letterButtons[R.id.btn_minus] = Pair("-", "_")
	letterButtons[R.id.btn_equal] = Pair("=", "+")

	letterButtons[R.id.btn_q] = Pair("я", "Я")
	letterButtons[R.id.btn_v] = Pair("в", "В")
	letterButtons[R.id.btn_e] = Pair("е", "Е")
	letterButtons[R.id.btn_r] = Pair("р", "Р")
	letterButtons[R.id.btn_t] = Pair("т", "Т")
	letterButtons[R.id.btn_y] = Pair("ы", "Ы")
	letterButtons[R.id.btn_u] = Pair("у", "У")
	letterButtons[R.id.btn_i] = Pair("и", "И")
	letterButtons[R.id.btn_o] = Pair("о", "О")
	letterButtons[R.id.btn_p] = Pair("п", "П")
	letterButtons[R.id.btn_ch] = Pair("ч", "Ч")
	letterButtons[R.id.btn_lbr] = Pair("[", "{")
	letterButtons[R.id.btn_rbr] = Pair("]", "}")
	letterButtons[R.id.btn_bslash] = Pair("\\", "|")

	letterButtons[R.id.btn_a] = Pair("а", "А")
	letterButtons[R.id.btn_s] = Pair("с", "С")
	letterButtons[R.id.btn_d] = Pair("д", "Д")
	letterButtons[R.id.btn_f] = Pair("ф", "Ф")
	letterButtons[R.id.btn_g] = Pair("г", "Г")
	letterButtons[R.id.btn_h] = Pair("х", "Х")
	letterButtons[R.id.btn_j] = Pair("й", "Й")
	letterButtons[R.id.btn_k] = Pair("к", "К")
	letterButtons[R.id.btn_l] = Pair("л", "Л")
	letterButtons[R.id.btn_semicolon] = Pair(";", ":")
	letterButtons[R.id.btn_squote] = Pair("'", "\"")

	letterButtons[R.id.btn_z] = Pair("з", "З")
	letterButtons[R.id.btn_soft] = Pair("ь", "Ь")
	letterButtons[R.id.btn_c] = Pair("ц", "Ц")
	letterButtons[R.id.btn_zhe] = Pair("ж", "Ж")
	letterButtons[R.id.btn_b] = Pair("б", "Б")
	letterButtons[R.id.btn_n] = Pair("н", "Н")
	letterButtons[R.id.btn_m] = Pair("м", "М")
	letterButtons[R.id.btn_comma] = Pair(",", "<")
	letterButtons[R.id.btn_dot] = Pair(".", ">")
	letterButtons[R.id.btn_fslash] = Pair("/", "?")

	btnShift = view.findViewById(R.id.btn_shift)

	for ((id, pair) in letterButtons) {
	    val btn = view.findViewById<Button>(id)
	    btn?.setOnClickListener {
	        val textToCommit = if (shiftState != ShiftState.OFF) pair.second else pair.first
	        currentInputConnection?.commitText(textToCommit, 1)

	        if (shiftState == ShiftState.SHIFTED) {
	            shiftState = ShiftState.OFF
	            updateKeyboardUI(view) } } }

	btnShift?.setOnClickListener {
	    shiftState = when (shiftState) {
	        ShiftState.OFF -> ShiftState.SHIFTED
	        ShiftState.SHIFTED -> ShiftState.LOCKED
	        ShiftState.LOCKED -> ShiftState.OFF}

	    updateKeyboardUI(view)}

	view.findViewById<Button>(R.id.btn_space)?.setOnClickListener { currentInputConnection?.commitText(" ", 1) }
	view.findViewById<Button>(R.id.btn_backspace)?.setOnClickListener { currentInputConnection?.deleteSurroundingText(1, 0) }
	view.findViewById<Button>(R.id.btn_enter)?.setOnClickListener { currentInputConnection?.performEditorAction(EditorInfo.IME_ACTION_DONE) }

	updateKeyboardUI(view)
	return view}

    private fun updateKeyboardUI(view: View) {
	val isCaps = shiftState != ShiftState.OFF
	for ((id, pair) in letterButtons) {
	    val btn = view.findViewById<Button>(id)
	    btn?.text = if (isCaps) pair.second else pair.first
	}
	when (shiftState) {
	    ShiftState.OFF -> {
	        btnShift?.text = "⇧"
	        btnShift?.setBackgroundColor(0xFFDDDDDD.toInt()) }
	    ShiftState.SHIFTED -> {
	        btnShift?.text = "⇧"
	        btnShift?.setBackgroundColor(0xFFBBBBBB.toInt()) }
	    ShiftState.LOCKED -> {
	        btnShift?.text = "⇪"
	        btnShift?.setBackgroundColor(0xFF999999.toInt()) }}}

    override fun onEvaluateInputViewShown(): Boolean {
       val config = resources.configuration
       return config.hardKeyboardHidden != Configuration.HARDKEYBOARDHIDDEN_NO }

    override fun onConfigurationChanged(newConfig: Configuration) {
       super.onConfigurationChanged(newConfig)
       updateInputViewShown() }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
	super.onStartInputView(info, restarting)
	lastCommittedLength = 0 }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
	if (event == null) return super.onKeyDown(keyCode, event)

	// Language switch shortcut: Shift + Space or Ctrl + Space
	if (keyCode == KeyEvent.KEYCODE_SPACE && (event.isShiftPressed || event.isCtrlPressed)) {
	    toggleLanguage()
	    return true }

	if (!isRussianEnabled) { return super.onKeyDown(keyCode, event) }

	if (keyCode == KeyEvent.KEYCODE_DEL) {
	    lastCommittedLength = 0
	    return super.onKeyDown(keyCode, event) }

	val unicodeChar = event.getUnicodeChar(event.metaState)
	if (unicodeChar != 0) {
	    val ch = unicodeChar.toChar()
	    val conn = currentInputConnection
	    if (conn != null) {
	        val isShift = event.isShiftPressed || (event.metaState and KeyEvent.META_CAPS_LOCK_ON != 0)
	        val result = engine.translate(ch, isShift, false)
	        if (result != null) {
	            if (result.isDigraphCompletion && lastCommittedLength > 0) {
	                conn.deleteSurroundingText(lastCommittedLength, 0) }
	            conn.commitText(result.text, 1)
	            lastCommittedLength = result.text.length
	            return true } else { lastCommittedLength = 0 } } }

	return super.onKeyDown(keyCode, event) }

    private fun toggleLanguage() {
	isRussianEnabled = !isRussianEnabled
	lastCommittedLength = 0
	val msg = if (isRussianEnabled) "🇷🇺 Russian Phonetic (Yawerty)" else "🇬🇧 English"
	Toast.makeText(this, msg, Toast.LENGTH_SHORT).show() } }
