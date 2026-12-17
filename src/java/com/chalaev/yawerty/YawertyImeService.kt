// SPDX-FileCopyrightText: 2026 Oleg Shalaev <oleg@chalaev.com>
// SPDX-License-Identifier: GPL-3.0-or-later

package com.chalaev.yawerty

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
private val letterButtons = mutableMapOf<Int, Pair<String, String>>()
private var btnShift: Button? = null

override fun onCreateInputView(): View {
    val view = layoutInflater.inflate(R.layout.input_view, null)
letterButtons[R.id.btn1_0] = Pair("ю","Ю")
letterButtons[R.id.btn1_1] = Pair("1","!")
letterButtons[R.id.btn1_2] = Pair("2","ё")
letterButtons[R.id.btn1_3] = Pair("3","ъ")
letterButtons[R.id.btn1_4] = Pair("4","Ё")
letterButtons[R.id.btn1_5] = Pair("5","%")
letterButtons[R.id.btn1_6] = Pair("6","^")
letterButtons[R.id.btn1_7] = Pair("7","&")
letterButtons[R.id.btn1_8] = Pair("8","*")
letterButtons[R.id.btn1_9] = Pair("9","(")
letterButtons[R.id.btn1_10] = Pair("0",")")
letterButtons[R.id.btn1_11] = Pair("-","_")
letterButtons[R.id.btn1_12] = Pair("=","Ч")
letterButtons[R.id.btn2_1] = Pair("я","Я")
letterButtons[R.id.btn2_2] = Pair("в","В")
letterButtons[R.id.btn2_3] = Pair("е","Е")
letterButtons[R.id.btn2_4] = Pair("р","Р")
letterButtons[R.id.btn2_5] = Pair("т","Т")
letterButtons[R.id.btn2_6] = Pair("ы","Ы")
letterButtons[R.id.btn2_7] = Pair("у","У")
letterButtons[R.id.btn2_8] = Pair("и","И")
letterButtons[R.id.btn2_9] = Pair("о","О")
letterButtons[R.id.btn2_10] = Pair("п","П")
letterButtons[R.id.btn2_11] = Pair("ш","Ш")
letterButtons[R.id.btn2_12] = Pair("щ","Щ")
letterButtons[R.id.btn2_13] = Pair("э","Э")
letterButtons[R.id.btn3_0] = Pair("а","А")
letterButtons[R.id.btn3_1] = Pair("с","С")
letterButtons[R.id.btn3_2] = Pair("д","Д")
letterButtons[R.id.btn3_3] = Pair("ф","Ф")
letterButtons[R.id.btn3_4] = Pair("г","Г")
letterButtons[R.id.btn3_5] = Pair("х","Х")
letterButtons[R.id.btn3_6] = Pair("й","Й")
letterButtons[R.id.btn3_7] = Pair("к","К")
letterButtons[R.id.btn3_8] = Pair("л","Л")
letterButtons[R.id.btn3_9] = Pair(";",":")
letterButtons[R.id.btn3_10] = Pair("'","\"")
letterButtons[R.id.btn4_1] = Pair("з","З")
letterButtons[R.id.btn4_2] = Pair("ь","Ь")
letterButtons[R.id.btn4_3] = Pair("ц","Ц")
letterButtons[R.id.btn4_4] = Pair("ж","Ж")
letterButtons[R.id.btn4_5] = Pair("б","Б")
letterButtons[R.id.btn4_6] = Pair("н","Н")
letterButtons[R.id.btn4_7] = Pair("м","М")
letterButtons[R.id.btn4_8] = Pair(",","<")
letterButtons[R.id.btn4_9] = Pair(".",">")
letterButtons[R.id.btn4_10] = Pair("/","?")

btnShift = view.findViewById(R.id.btnShift)

for ((id, pair) in letterButtons) {
    val btn = view.findViewById<Button>(id)
    btn?.setOnClickListener {
        val textToCommit = if (shiftState != ShiftState.OFF) pair.second else pair.first
        currentInputConnection?.commitText(textToCommit, 1)

        if (shiftState == ShiftState.SHIFTED) {
            shiftState = ShiftState.OFF
            updateKeyboardUI(view)}}}

btnShift?.setOnClickListener {
    shiftState = when (shiftState) {
        ShiftState.OFF -> ShiftState.SHIFTED
        ShiftState.SHIFTED -> ShiftState.LOCKED
        ShiftState.LOCKED -> ShiftState.OFF}

    updateKeyboardUI(view)}

view.findViewById<Button>(R.id.btnSpace)?.setOnClickListener { currentInputConnection?.commitText(" ", 1)}
view.findViewById<Button>(R.id.btnBackspace)?.setOnClickListener { currentInputConnection?.deleteSurroundingText(1, 0)}
view.findViewById<Button>(R.id.btnEnter)?.setOnClickListener { currentInputConnection?.performEditorAction(EditorInfo.IME_ACTION_DONE)}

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
	        btnShift?.setBackgroundColor(0xFFDDDDDD.toInt())}
	    ShiftState.SHIFTED -> {
	        btnShift?.text = "⇧"
	        btnShift?.setBackgroundColor(0xFFBBBBBB.toInt())}
	    ShiftState.LOCKED -> {
	        btnShift?.text = "⇪"
	        btnShift?.setBackgroundColor(0xFF999999.toInt())}}}
override fun onEvaluateInputViewShown(): Boolean {
   val config = resources.configuration
   return config.hardKeyboardHidden != Configuration.HARDKEYBOARDHIDDEN_NO}

override fun onConfigurationChanged(newConfig: Configuration) {
   super.onConfigurationChanged(newConfig)
   updateInputViewShown()}

override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
	super.onStartInputView(info, restarting)
	lastCommittedLength = 0}
override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
	if (event == null) return super.onKeyDown(keyCode, event)

	// Language switch shortcut: Shift + Space or Ctrl + Space
	if (keyCode == KeyEvent.KEYCODE_SPACE && (event.isShiftPressed || event.isCtrlPressed)) {
	    toggleLanguage()
	    return true}

	if (!isRussianEnabled) { return super.onKeyDown(keyCode, event)}

	if (keyCode == KeyEvent.KEYCODE_DEL) {
	    lastCommittedLength = 0
	    return super.onKeyDown(keyCode, event)}

	val unicodeChar = event.getUnicodeChar(event.metaState)
	if (unicodeChar != 0) {
	    val ch = unicodeChar.toChar()
	    val conn = currentInputConnection
	    if (conn != null) {
	        val isShift = event.isShiftPressed || (event.metaState and KeyEvent.META_CAPS_LOCK_ON != 0)
	        val result = engine.translate(ch, isShift, false)
	        if (result != null) {
	            if (result.isDigraphCompletion && lastCommittedLength > 0) {
	                conn.deleteSurroundingText(lastCommittedLength, 0)}
	            conn.commitText(result.text, 1)
	            lastCommittedLength = result.text.length
	            return true} else { lastCommittedLength = 0}}}

	return super.onKeyDown(keyCode, event)}
private fun toggleLanguage() {
	isRussianEnabled = !isRussianEnabled
	lastCommittedLength = 0
	val msg = if (isRussianEnabled) "Yawerty" else "English"
	Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()}}
