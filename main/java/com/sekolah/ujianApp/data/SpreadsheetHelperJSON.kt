package com.sekolah.ujianApp.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

// Data untuk spreadsheet guru
data class TokenData(
    val kelas: String,
    val token: String,
    val link: String,
    val passwordKeluar: String
)

// Data untuk spreadsheet admin
data class AdminEntry(
    val kodeGuru: String,
    val spreadsheetUrl: String
)

object SpreadsheetHelperJSON {

    // --- Ambil data token dari spreadsheet guru ---
    suspend fun fetchTokenData(spreadsheetUrl: String): List<TokenData> = withContext(Dispatchers.IO) {
        val resultList = mutableListOf<TokenData>()
        try {
            val jsonString = URL(spreadsheetUrl).readText()
            val json = JSONObject(jsonString.substringAfter("setResponse(").substringBeforeLast(");"))
            val rows = json.getJSONObject("table").getJSONArray("rows")
            for (i in 0 until rows.length()) {
                val cells = rows.getJSONObject(i).getJSONArray("c")
                val kelas = cells.getJSONObject(0).optString("v")
                val token = cells.getJSONObject(1).optString("v")
                val link = cells.getJSONObject(2).optString("v")
                val passwordKeluar = cells.getJSONObject(3).optString("v")
                resultList.add(TokenData(kelas, token, link, passwordKeluar))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        resultList
    }

    fun validateToken(kelasInput: String, tokenInput: String, dataList: List<TokenData>): TokenData? {
        return dataList.find { it.kelas == kelasInput && it.token == tokenInput }
    }

    // --- Ambil data admin (kode guru + link spreadsheet guru) ---
    suspend fun fetchAdminData(spreadsheetUrl: String): List<AdminEntry> = withContext(Dispatchers.IO) {
        val resultList = mutableListOf<AdminEntry>()
        try {
            val jsonString = URL(spreadsheetUrl).readText()
            val json = JSONObject(jsonString.substringAfter("setResponse(").substringBeforeLast(");"))
            val rows = json.getJSONObject("table").getJSONArray("rows")
            for (i in 0 until rows.length()) {
                val cells = rows.getJSONObject(i).getJSONArray("c")
                val kodeGuru = cells.getJSONObject(0).optString("v")
                val spreadsheetLink = cells.getJSONObject(1).optString("v")
                resultList.add(AdminEntry(kodeGuru, spreadsheetLink))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        resultList
    }

    fun validateKodeGuru(kodeInput: String, dataList: List<AdminEntry>): AdminEntry? {
        return dataList.find { it.kodeGuru == kodeInput } // ✅ case-sensitive
    }
}
