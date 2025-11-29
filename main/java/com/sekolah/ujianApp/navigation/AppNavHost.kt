package com.sekolah.ujianApp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sekolah.ujianApp.ui.commitment.CommitmentScreen
import com.sekolah.ujianApp.ui.exam.ExamScreenWebView
import com.sekolah.ujianApp.ui.token.TokenScreen
import com.sekolah.ujianApp.data.SpreadsheetHelperJSON
import com.sekolah.ujianApp.ui.home.HomeScreen
import com.sekolah.ujianApp.ui.kodeguru.KodeGuruScreen
import com.sekolah.ujianApp.ui.kodeguru.KodeGuruSession
import kotlinx.coroutines.runBlocking

@Composable
fun AppNavHost(adminSpreadsheetUrl: String) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {

        composable("home") { HomeScreen(navController) }

        // Halaman komitmen
        composable("commitment") {
            CommitmentScreen(navController) {
                navController.navigate("kode_guru")
            }
        }

        // Halaman input kode guru
        composable("kode_guru") {
            KodeGuruScreen(navController, adminSpreadsheetUrl)
        }

        // Halaman input kelas & token
        composable("token") {
            // Ambil spreadsheet guru dari session
            val guruSpreadsheetUrl = KodeGuruSession.currentSpreadsheetUrl
            if (guruSpreadsheetUrl != null) {
                TokenScreen(navController, guruSpreadsheetUrl)
            } else {
                // fallback kalau user langsung akses tanpa kode guru
                navController.navigate("kode_guru") {
                    popUpTo("kode_guru") { inclusive = true }
                }
            }
        }

        // Halaman web ujian
        composable(
            route = "examWebView?kelas={kelas}&token={token}",
            arguments = listOf(
                navArgument("kelas") { type = NavType.StringType },
                navArgument("token") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val kelasInput = backStackEntry.arguments?.getString("kelas") ?: ""
            val tokenInput = backStackEntry.arguments?.getString("token") ?: ""

            val guruSpreadsheetUrl = KodeGuruSession.currentSpreadsheetUrl
            if (guruSpreadsheetUrl != null) {
                val validData = runBlocking {
                    val list = SpreadsheetHelperJSON.fetchTokenData(guruSpreadsheetUrl)
                    SpreadsheetHelperJSON.validateToken(kelasInput, tokenInput, list)
                }

                if (validData != null) {
                    ExamScreenWebView(
                        navController = navController,
                        url = validData.link,
                        passwordKeluar = validData.passwordKeluar
                    )
                } else {
                    navController.navigate("token") {
                        popUpTo("token") { inclusive = true }
                    }
                }
            } else {
                navController.navigate("kode_guru") {
                    popUpTo("kode_guru") { inclusive = true }
                }
            }
        }
    }
}
