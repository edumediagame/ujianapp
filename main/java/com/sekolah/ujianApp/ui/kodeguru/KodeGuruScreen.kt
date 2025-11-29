package com.sekolah.ujianApp.ui.kodeguru

import androidx.compose.ui.graphics.Color

import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.sekolah.ujianApp.data.SpreadsheetHelperJSON
import kotlinx.coroutines.launch
import com.sekolah.ujianApp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KodeGuruScreen(
    navController: NavController,
    adminSpreadsheetUrl: String
) {
    var kodeGuru by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Input Kode Guru") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // 🔹 Teks di atas Card
            Text(
                text = "Masukkan Kode Guru",
                fontSize = 24.sp,                // custom ukuran teks
                fontWeight = FontWeight.Bold,    // biar tebal
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f), // agak redup
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // 🔹 Panel Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE3F2FD),   // warna latar card
                )
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = kodeGuru,
                        onValueChange = { kodeGuru = it },
                        label = { Text("Kode Guru") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            scope.launch {
                                isLoading = true
                                errorMessage = null

                                val adminList =
                                    SpreadsheetHelperJSON.fetchAdminData(adminSpreadsheetUrl)
                                val validData =
                                    SpreadsheetHelperJSON.validateKodeGuru(kodeGuru, adminList)

                                if (validData != null) {
                                    // simpan link spreadsheet guru
                                    KodeGuruSession.setSpreadsheetUrl(validData.spreadsheetUrl)
                                    navController.navigate("token") {
                                        popUpTo("kode_guru") { inclusive = true }
                                    }
                                } else {
                                    errorMessage = "Kode guru tidak ditemukan"
                                }

                                isLoading = false
                            }
                        },
                        enabled = !isLoading && kodeGuru.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isLoading) "Memeriksa..." else "Lanjut")
                    }

                    errorMessage?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
