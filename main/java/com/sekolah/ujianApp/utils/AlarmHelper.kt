package com.sekolah.ujianApp.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri

object AlarmHelper {
    private var mediaPlayer: MediaPlayer? = null

    /**
     * Mode tester:
     * - true  → alarm tidak berbunyi (silent, untuk uji fitur lain)
     * - false → alarm berbunyi normal
     */
    var isTestMode: Boolean = true

    /**
     * Mulai alarm dengan jumlah pengulangan tertentu.
     * @param repeatCount berapa kali file diputar (default = 2)
     */
    fun startAlarm(context: Context, repeatCount: Int = 1) {
        stopAlarm() // pastikan tidak dobel

        if (isTestMode) return

        try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
            audioManager.setStreamVolume(AudioManager.STREAM_ALARM, maxVolume, 0)

            val alarmUri: Uri = Uri.parse("android.resource://${context.packageName}/raw/alarm")

            mediaPlayer = MediaPlayer().apply {
                setDataSource(context, alarmUri)
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .build()
                )
                isLooping = false
                prepare()

                var playCount = 1 // pertama kali start dianggap play ke-1
                setOnCompletionListener { mp ->
                    if (playCount < repeatCount) {
                        playCount++
                        mp.seekTo(0)
                        mp.start()
                    } else {
                        stopAlarm()
                    }
                }

                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopAlarm() {
        mediaPlayer?.let {
            try {
                if (it.isPlaying) {
                    it.stop()
                }
            } catch (_: Exception) {}
            it.release()
        }
        mediaPlayer = null
    }
}

// Default → 1 kali
//AlarmHelper.startAlarm(context)

// Kalau mau 2 kali
//AlarmHelper.startAlarm(context, repeatCount = 2)
