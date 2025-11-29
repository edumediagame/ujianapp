package com.sekolah.ujianApp.ui.exit

import android.app.Activity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.sekolah.ujianApp.MainActivity
import com.sekolah.ujianApp.utils.AlarmHelper

@Composable
fun ExitDialog(
    correctPassword: String,
    onExitConfirmed: () -> Unit,
    onDismiss: () -> Unit
) {
    var inputPassword by remember { mutableStateOf("") }
    val context = LocalContext.current
    val activity = context as? Activity

    // 🚩 Tandai bahwa ExitDialog sedang tampil
    LaunchedEffect(Unit) {
        MainActivity.isExitDialogShown = true
    }

    AlertDialog(
        onDismissRequest = {
            MainActivity.isExitDialogShown = false // reset kalau ditutup tanpa konfirmasi
            onDismiss()
        },
        title = { Text("Masukkan Password Keluar") },
        text = {
            Column {
                OutlinedTextField(
                    value = inputPassword,
                    onValueChange = { inputPassword = it },
                    label = { Text("Password") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (inputPassword == correctPassword) {
                        // reset flag → biar MainActivity tahu dialog sudah selesai
                        MainActivity.isExitDialogShown = false
                        // bunyikan alarm
                        AlarmHelper.startAlarm(context)
                        // panggil exit
                        onExitConfirmed()
                    } else {
                        activity?.let {
                            android.widget.Toast.makeText(
                                it,
                                "Password salah!",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            ) { Text("Keluar") }
        },
        dismissButton = {
            TextButton(onClick = {
                MainActivity.isExitDialogShown = false
                onDismiss()
            }) { Text("Batal") }
        }
    )
}
