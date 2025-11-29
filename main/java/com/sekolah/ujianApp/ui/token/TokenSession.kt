package com.sekolah.ujianApp.data

object TokenSession {
    var isTokenValid: Boolean = false
        private set

    fun startSession() {
        isTokenValid = true
    }

    fun invalidate() {
        isTokenValid = false
    }
}
