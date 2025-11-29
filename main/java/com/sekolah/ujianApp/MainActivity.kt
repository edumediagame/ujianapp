package com.sekolah.ujianApp

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.sekolah.ujianApp.ui.navigation.AppNavHost
import com.sekolah.ujianApp.ui.theme.UjianTheme
import com.sekolah.ujianApp.utils.AlarmHelper

class MainActivity : ComponentActivity() {

    // Flag deteksi tombol volume
    private var volumeUpPressed = false
    private var volumeDownPressed = false

    companion object {
        // Flag global untuk melacak apakah ExitDialog sedang tampil
        var isExitDialogShown: Boolean = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AlarmHelper.isTestMode = true

        setContent {
            UjianTheme {
                val adminSpreadsheetUrl =
                    "https://docs.google.com/spreadsheets/d/1uCvkbF-nk5glNFFx_MefpVwvMmY-0iiDRU8dElvdXXw/gviz/tq?tqx=out:json"

                AppNavHost(adminSpreadsheetUrl)
            }
        }
    }

    // User tekan Home/Recent → keluar aplikasi
    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        finishAffinity()
    }

    // Cadangan: tutup activity saat berhenti jika bukan lock task
    override fun onStop() {
        super.onStop()
        if (!isInLockTaskMode()) {
            finishAffinity()
        }
    }

    private fun isInLockTaskMode(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) { // API 23+
            val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            return am.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE
        }
        return false
    }

    // --- Tambahan: tombol volume darurat ---
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> volumeUpPressed = true
            KeyEvent.KEYCODE_VOLUME_DOWN -> volumeDownPressed = true
        }
        checkVolumeExit()
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> volumeUpPressed = false
            KeyEvent.KEYCODE_VOLUME_DOWN -> volumeDownPressed = false
        }
        return super.onKeyUp(keyCode, event)
    }

    private fun checkVolumeExit() {
        if (volumeUpPressed && volumeDownPressed) {
            // Hentikan lock task jika ada
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                try { stopLockTask() } catch (_: Exception) {}
            }
            AlarmHelper.startAlarm(this)
            finishAffinity()
        }
    }
}
