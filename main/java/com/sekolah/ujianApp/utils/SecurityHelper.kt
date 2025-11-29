package com.sekolah.ujianApp.utils

import android.app.Activity
import android.os.Build
import android.view.WindowManager

/**
 * Utility untuk mengurangi celah keluar dari aplikasi saat ujian.
 * Catatan: di Android modern, tidak semua tombol bisa 100% diblokir
 * tapi setidaknya kita bisa cegah screenshot, split screen, dsb.
 */
object SecurityHelper {

    fun applySecureFlags(activity: Activity) {
        activity.window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            activity.setShowWhenLocked(true)
            activity.setTurnScreenOn(true)
        }
    }
}
