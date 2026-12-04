// SPDX-FileCopyrightText: 2026 Oleg Shalaev <oleg@chalaev.com>
// SPDX-License-Identifier: GPL-3.0-or-later

package com.example.yawerty

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnEnable = findViewById<Button>(R.id.btnEnableKeyboard)
        val btnSelect = findViewById<Button>(R.id.btnSelectKeyboard)

        btnEnable.setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }

        btnSelect.setOnClickListener {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker() } }

    override fun onResume() {
        super.onResume()
        updateStatus()
    }

    private fun updateStatus() {
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        val enabledImes = imm.enabledInputMethodList
        val isEnabled = enabledImes.any { it.packageName == packageName }

        if (isEnabled) {
            tvStatus.text = "Status: Keyboard is enabled in system settings.\nUse 'Select Keyboard' if not active, then press Shift+Space to toggle Russian/English on your Bluetooth keyboard."
        } else {
            tvStatus.text = "Status: Keyboard is NOT enabled yet. Please click '1. Enable Keyboard'."  } } }
