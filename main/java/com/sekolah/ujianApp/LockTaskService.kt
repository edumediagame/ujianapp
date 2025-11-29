package com.sekolah.ujianApp

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.app.ActivityManager

class LockTaskService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Di sini kita bisa aktifkan lock task mode dari MainActivity
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        // Catatan: lockTask biasanya dipanggil langsung di Activity,
        // service ini hanya untuk deklarasi agar aplikasi diizinkan LockTask.
        return START_NOT_STICKY
    }
}
