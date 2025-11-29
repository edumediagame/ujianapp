package com.sekolah.ujianApp.ui.token

import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.sekolah.ujianApp.data.SpreadsheetHelperJSON
import com.sekolah.ujianApp.data.TokenSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TokenScreen(
    navController: NavController,
    spreadsheetUrl: String
) {
    val context = LocalContext.current
    var kelas by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val canSubmit = kelas.isNotBlank() && token.isNotBlank()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Input Kelas & Token") }) }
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
                text = "Masukkan Kelas dan Token",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // 🔹 Bungkus semua ke dalam Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE3F2FD),   // ganti warna latar card
                )
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = kelas,
                        onValueChange = { kelas = it },
                        label = { Text("Kelas") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = token,
                        onValueChange = { token = it },
                        label = { Text("Token") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (!canSubmit) return@Button
                            isLoading = true
                            CoroutineScope(Dispatchers.Main).launch {
                                val dataList = SpreadsheetHelperJSON.fetchTokenData(spreadsheetUrl)
                                val validData =
                                    SpreadsheetHelperJSON.validateToken(kelas, token, dataList)
                                isLoading = false
                                if (validData != null) {
                                    TokenSession.startSession()
                                    navController.navigate(
                                        "examWebView?kelas=${validData.kelas}&token=${validData.token}"
                                    )
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Kelas atau Token salah!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        enabled = canSubmit && !isLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        else Text("Lanjut")
                    }

//                    if (!canSubmit) {
//                        Text(
//                            "Harap isi Kelas dan Token sebelum melanjutkan",
//                            color = MaterialTheme.colorScheme.error
//                        )
//                    }
                }
            }
        }
    }
}
