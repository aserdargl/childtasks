package com.example.data

import android.content.Context
import android.content.SharedPreferences

class ParentPrefs(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("parent_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_PIN = "parent_pin"
        private const val DEFAULT_PIN = "1234"
    }

    fun getPin(): String {
        return prefs.getString(KEY_PIN, DEFAULT_PIN) ?: DEFAULT_PIN
    }

    fun setPin(newPin: String): Boolean {
        if (newPin.length < 4) return false
        prefs.edit().putString(KEY_PIN, newPin).apply()
        return true
    }

    fun verifyPin(input: String): Boolean {
        return getPin() == input
    }
}
