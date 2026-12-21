package com.kosmanager.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kosmanager.app.data.ApiConfig
import com.kosmanager.app.data.Repo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

fun rupiah(v: Long): String {
    val s = v.toString().reversed().chunked(3).joinToString(".").reversed()
    return "Rp " + s
}

fun jutaan(v: Long): String {
    val x = v / 1000000.0
    return "Rp " + String.format("%.1f", x).replace('.', ',') + " jt"
}

fun billLabel(status: String): String = when (status) {
    "lunas" -> "Lunas"
    "terlambat" -> "Terlambat"
    else -> "Belum bayar"
}

fun CoroutineScope.launchSafe(onError: (String) -> Unit, block: suspend () -> Unit) {
    launch {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            onError(e.message ?: "Terjadi kesalahan")
        }
    }
}

@Composable
fun ErrorBox(message: String, onRetry: () -> Unit) {
    Panel {
        Text(message, fontSize = 14.sp, color = Danger)
        Spacer(Modifier.height(10.dp))
        OutlineButton("Coba lagi", onRetry)
    }
}

@Composable
fun <T> Loadable(
    version: Int = 0,
    load: suspend () -> T,
    content: @Composable (data: T, reload: () -> Unit) -> Unit
) {
    var data by remember { mutableStateOf<T?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var tick by remember { mutableStateOf(0) }

    LaunchedEffect(version, tick) {
        error = null
        try {
            data = load()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = e.message ?: "Terjadi kesalahan"
        }
    }

    val current = data
    val message = error
    if (current != null) {
        content(current) { tick = tick + 1 }
    } else if (message != null) {
        ErrorBox(message) { tick = tick + 1 }
    } else {
        Text("Memuat data...", fontSize = 14.sp, color = Muted)
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(confirmText, color = Danger) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = Muted) }
        },
        containerColor = Color.White
    )
}

@Composable
fun AddRoomDialog(onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var nomor by remember { mutableStateOf("") }
    var tipe by remember { mutableStateOf("AC") }
    var harga by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah kamar") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LabeledField("Nomor kamar", nomor, { nomor = it }, "Contoh: 17")
                DropdownField("Tipe", listOf("AC", "Non-AC"), tipe, { tipe = it })
                LabeledField(
                    "Harga per bulan (Rp)", harga, { harga = it }, "1500000", KeyboardType.Number
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(nomor, tipe, harga) }) { Text("Simpan", color = Accent) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = Muted) }
        },
        containerColor = Color.White
    )
}

@Composable
fun ServerDialog(onDismiss: () -> Unit, onSaved: (String) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf(ApiConfig.hostText()) }
    var result by remember { mutableStateOf("") }
    var good by remember { mutableStateOf(false) }
    var testing by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Alamat server") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Isi IP laptop yang menjalankan XAMPP, contoh 192.168.1.10 " +
                        "(lihat dengan perintah ipconfig). Untuk emulator Android Studio isi 10.0.2.2. " +
                        "HP dan laptop harus satu WiFi.",
                    fontSize = 13.sp,
                    color = Muted
                )
                LabeledField("IP atau alamat server", text, { text = it }, "192.168.1.10", KeyboardType.Uri)
                OutlineButton(
                    if (testing) "Menguji..." else "Tes koneksi",
                    {
                        if (!testing) {
                            testing = true
                            result = ""
                            scope.launchSafe({ msg ->
                                good = false
                                result = msg
                                testing = false
                            }) {
                                val msg = Repo.ping(ApiConfig.normalize(text))
                                good = true
                                result = msg
                                testing = false
                            }
                        }
                    },
                    Modifier.fillMaxWidth()
                )
                if (result.isNotEmpty()) {
                    Text(result, fontSize = 13.sp, color = if (good) SoftInk else Danger)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                ApiConfig.save(ctx, text)
                onSaved(ApiConfig.baseUrl)
            }) { Text("Simpan", color = Accent) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = Muted) }
        },
        containerColor = Color.White
    )
}
