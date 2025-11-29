package com.sekolah.ujianApp.ui.navigation

sealed class Screen(val route: String) {
    object Commitment : Screen("commitment")
    object KodeGuru : Screen("kode_guru")
    object Token : Screen("token")
    object Exam : Screen("examWebView")
}
