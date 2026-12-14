// SPDX-FileCopyrightText: 2026 Oleg Shalaev <oleg@chalaev.com>
// SPDX-License-Identifier: GPL-3.0-or-later

package com.chalaev.yawerty

data class TranslitResult(val text: String, val isDigraphCompletion: Boolean)

class PhoneticEngine {
    private val singleMap = mapOf(
        'a' to 'а',
        'b' to 'б',
        'w' to 'в',
        'g' to 'г',
        'd' to 'д',
        'e' to 'е',
        '#' to 'ё',
        '$' to 'Ё',
        'v' to 'ж',
        'z' to 'з',
        'i' to 'и',
        'j' to 'й',
        'k' to 'к',
        'l' to 'л',
        'm' to 'м',
        'n' to 'н',
        'o' to 'о',
        'p' to 'п',
        'r' to 'р',
        's' to 'с',
        't' to 'т',
        'u' to 'у',
        'f' to 'ф',
        'h' to 'х',
        'c' to 'ц',
        '=' to 'ч',
        '[' to 'ш',
        ']' to 'щ',
        '{' to 'Ш',
        '}' to 'Щ',
        'x' to 'ь',
        '%' to 'ъ',
        '^' to 'Ъ',
        'y' to 'ы',
        '\\' to 'э',
        '|' to 'Э',
        '`' to 'ю',
        '~' to 'Ю',
        'q' to 'я'
    )


    fun translate(latChar: Char, isShift: Boolean, isCapsLocked: Boolean): TranslitResult? {
        val shift = isShift xor isCapsLocked
        val rusChar = singleMap[latChar.toLowerCase()]
        if (rusChar != null) {
            val text = if (shift && rusChar !in "ёъ") rusChar.toUpperCase().toString() else rusChar.toString()
            return TranslitResult(text, isDigraphCompletion = false)}
	else {return null}}}
