package com.giraso.fiscalis.data.local

import android.content.Context

class TokenStore(context: Context) {
    private val prefs = context.getSharedPreferences("fiscalis_auth", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }

    fun token(): String? = prefs.getString(KEY_TOKEN, null)

    fun clear() {
        prefs.edit().remove(KEY_TOKEN).apply()
    }

    private companion object {
        const val KEY_TOKEN = "jwt"
    }
}
