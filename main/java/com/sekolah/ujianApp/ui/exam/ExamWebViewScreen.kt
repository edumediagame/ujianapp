package com.sekolah.ujianApp.ui.exam

import com.sekolah.ujianApp.R
import androidx.compose.foundation.Image
import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.os.*
import android.webkit.*
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.sekolah.ujianApp.data.TokenSession
import com.sekolah.ujianApp.utils.AlarmHelper
import com.sekolah.ujianApp.ui.exit.ExitDialog
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamScreenWebView(
    navController: NavController,
    url: String,
    passwordKeluar: String
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var showExitDialog by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var lastUrl by remember { mutableStateOf(url) }

    AlarmHelper.isTestMode = true
    LaunchedEffect(Unit) { TokenSession.startSession() }

    // 🔹 State waktu
    var currentTime by remember { mutableStateOf(getCurrentTime()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60000) // update tiap 1 menit
            currentTime = getCurrentTime()
        }
    }

    // 🔹 State baterai
    var batteryLevel by remember { mutableStateOf(getBatteryLevel(context)) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60000) // update tiap 1 menit
            batteryLevel = getBatteryLevel(context)
        }
    }

    // 🔹 Pilih ikon baterai dinamis
    val batteryIcon = when {
        batteryLevel >= 80 -> Icons.Default.BatteryFull
        batteryLevel >= 30 -> Icons.Default.BatteryStd
        else -> Icons.Default.BatteryAlert
    }
    val batteryColor = when {
        batteryLevel < 30 -> MaterialTheme.colorScheme.error
        else -> LocalContentColor.current
    }

    // Tombol back di WebView
    BackHandler(enabled = true) {
        webViewRef?.let { web ->
            if (web.canGoBack()) web.goBack()
        }
    }

    // Lock task + cegah screenshot
    LaunchedEffect(Unit) {
        activity?.apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                try {
                    startLockTask()

                    // 🔹 Cek setelah 2 detik apakah lock task aktif
                    Handler(Looper.getMainLooper()).postDelayed({
                        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                        val isLocked = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            am.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE
                        } else {
                            true //
                        }

                        if (!isLocked) {
                            Toast.makeText(
                                this,
                                "Aplikasi tidak tersematkan",
                                Toast.LENGTH_LONG
                            ).show()

                            Handler(Looper.getMainLooper()).postDelayed({
                                finishAffinity()
                            }, 8000)
                        }
                    }, 8000)

                } catch (_: Exception) {
                }
            }
            window.setFlags(
                android.view.WindowManager.LayoutParams.FLAG_SECURE,
                android.view.WindowManager.LayoutParams.FLAG_SECURE
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    Image(
                        painter = painterResource(id = R.drawable.ikonujian), // logo di drawable
                        contentDescription = "Logo Ujian",
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(36.dp)
                    )
                },
                title = {
//                    Text("Safe Digital Exam")
                },
                actions = {
                    // Baterai
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(batteryIcon, contentDescription = "Baterai", modifier = Modifier.size(18.dp), tint = batteryColor)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("$batteryLevel%", style = MaterialTheme.typography.bodySmall)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Jam
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccessTime, contentDescription = "Jam", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(currentTime, style = MaterialTheme.typography.bodySmall)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Menu ⋮
                    var expanded by remember { mutableStateOf(false) }
                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Reload") },
                            onClick = {
                                webViewRef?.reload()
                                expanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Exit") },
                            onClick = {
                                showExitDialog = true
                                expanded = false
                            }
                        )
                    }
                }
            )

        }
    ) { paddingValues ->
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )

                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = true
                    settings.loadsImagesAutomatically = true
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = true
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    settings.setSupportZoom(true)
                    settings.builtInZoomControls = true
                    settings.displayZoomControls = false
                    setInitialScale(1)

                    // Nonaktifkan long press & drag
                    isLongClickable = false
                    setOnLongClickListener { true }
                    setOnCreateContextMenuListener { _, _, _ -> }
                    setOnDragListener { _, _ -> true }

                    setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)

                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            try {
                                lastUrl = request?.url.toString()
                            } catch (_: Exception) {
                            }
                            return false
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            if (!url.isNullOrBlank()) lastUrl = url
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            super.onReceivedError(view, request, error)
                            if (request?.isForMainFrame == true) {
                                val safeUrl = lastUrl.ifBlank { url }
                                val errorHtml = """
                                    <html>
                                      <head>
                                        <style>
                                          body { 
                                            font-family: sans-serif; 
                                            text-align: center; 
                                            padding: 60px; 
                                            background-color: #fafafa;
                                          }
                                          h1 { color: #d32f2f; margin-bottom: 20px; }
                                          p { color: #444; font-size: 16px; margin-bottom: 30px; }
                                          button {
                                            padding: 12px 24px;
                                            font-size: 16px;
                                            background-color: #1976d2;
                                            color: white;
                                            border: none;
                                            border-radius: 6px;
                                          }
                                        </style>
                                        <script>
                                          function retry() {
                                            window.location = "$safeUrl";
                                          }
                                        </script>
                                      </head>
                                      <body>
                                        <h1>Halaman tidak dapat dimuat</h1>
                                        <p>Silakan periksa koneksi internet Anda atau hubungi pengawas ujian.</p>
                                        <button onclick="retry()">Coba Lagi</button>
                                      </body>
                                    </html>
                                """.trimIndent()
                                try {
                                    view?.loadDataWithBaseURL(null, errorHtml, "text/html", "utf-8", null)
                                } catch (_: Exception) {
                                }
                            }
                        }
                    }

                    if (!url.isNullOrBlank()) {
                        try {
                            loadUrl(url)
                        } catch (_: Exception) {
                            loadData("<h1>URL tidak valid</h1>", "text/html", "utf-8")
                        }
                    } else {
                        loadData("<h1>URL kosong</h1>", "text/html", "utf-8")
                    }

                    webViewRef = this
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        )

        if (showExitDialog) {
            ExitDialog(
                correctPassword = passwordKeluar,
                onExitConfirmed = {
                    showExitDialog = false
                    TokenSession.invalidate()
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        try {
                            activity?.stopLockTask()
                        } catch (_: Exception) {
                        }
                    }
                    activity?.let { AlarmHelper.startAlarm(it) }
                    activity?.runOnUiThread { activity.finishAffinity() }
                },
                onDismiss = { showExitDialog = false }
            )
        }
    }
}

// 🔹 Fungsi ambil jam sekarang
private fun getCurrentTime(): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(Date())
}

// 🔹 Fungsi ambil level baterai
private fun getBatteryLevel(context: Context): Int {
    val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    return bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
}
