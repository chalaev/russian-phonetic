// SPDX-FileCopyrightText: 2026 Oleg Shalaev <oleg@chalaev.com>
// SPDX-License-Identifier: GPL-3.0-or-later

package com.chalaev.yawerty

data class TranslitResult(val text: String, val isDigraphCompletion: Boolean)

class PhoneticEngine {
private val rusChars = "абвгдеёЁжзийклмнопрстуфхцчЧшШщЩъыьэЭюЮя"
private val engChars = "abwgde@\$vzijklmnoprstufhc=+[{]}#yx\\|`~q"

private val singleMap: Map<Char,Char> = engChars.indices.associate {engChars[it] to rusChars[it]}

    fun translate(latChar: Char, isShift: Boolean, isCapsLocked: Boolean): TranslitResult? {
        val shift = isShift xor isCapsLocked
        val rusChar = singleMap[latChar.toLowerCase()]
        if (rusChar != null) {
            val text = if (shift && rusChar !in "ёъ") rusChar.toUpperCase().toString() else rusChar.toString()
            return TranslitResult(text, isDigraphCompletion = false)}
	else {return null}}}
