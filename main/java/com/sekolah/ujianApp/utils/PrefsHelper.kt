package com.sekolah.ujianApp.utils

import android.content.Context
import android.content.SharedPreferences

object PrefsHelper {

    private const val PREF_NAME = "ujian_prefs"

    fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun saveLastToken(context: Context, kelas: String, token: String) {
        getPrefs(context).edit()
            .putString("kelas", kelas)
            .putString("token", token)
            .apply()
    }

    fun getLastKelas(context: Context): String? {
        return getPrefs(context).getString("kelas", null)
    }

    fun getLastToken(context: Context): String? {
        return getPrefs(context).getString("token", null)
    }
}
