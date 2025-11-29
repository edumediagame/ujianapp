package com.sekolah.ujianApp.ui.commitment

import androidx.compose.ui.Alignment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommitmentScreen(
    navController: NavController,
    onAllChecked: () -> Unit
) {
    var checked1 by remember { mutableStateOf(false) }
    var checked2 by remember { mutableStateOf(false) }
    var checked3 by remember { mutableStateOf(false) }
    var checked4 by remember { mutableStateOf(false) }

    val allChecked = checked1 && checked2 && checked3 && checked4

    Scaffold(
        topBar = { TopAppBar(title = { Text("Pernyataan Komitmen Ujian") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .padding(paddingValues),
            verticalArrangement = Arrangement.Top
        ) {
            CheckboxRow("Saya tidak akan mencontek", checked1) { checked1 = it }
            CheckboxRow("Saya tidak akan berbuat curang", checked2) { checked2 = it }
            CheckboxRow("Jika saya melanggar aturan, saya bersedia diberikan sanksi", checked3) { checked3 = it }
            CheckboxRow("Saya bertanggung jawab kepada Allah Tuhan Yang Maha Esa terhadap kejujuran ujian yang saya laksanakan", checked4) { checked4 = it }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { if (allChecked) onAllChecked() },
                enabled = allChecked,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Lanjut") }
            if (!allChecked) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Harap centang semua pernyataan", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun CheckboxRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically // ✅ ini yang penting

    ) {
        Checkbox(checked = checked,
            onCheckedChange = onCheckedChange)
        Spacer(modifier = Modifier.width(8.dp))
        Text(label)
    }
}
