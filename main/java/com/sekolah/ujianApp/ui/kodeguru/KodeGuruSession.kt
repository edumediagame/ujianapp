package com.sekolah.ujianApp.ui.kodeguru

/**
 * Session sederhana untuk menyimpan link spreadsheet guru
 * setelah kode guru berhasil divalidasi.
 */
object KodeGuruSession {
    var currentSpreadsheetUrl: String? = null

    fun setSpreadsheetUrl(url: String) {
        currentSpreadsheetUrl = url
    }

    fun clear() {
        currentSpreadsheetUrl = null
    }
}
