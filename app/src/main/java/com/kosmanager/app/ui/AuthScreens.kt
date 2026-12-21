package com.kosmanager.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import com.kosmanager.app.data.ApiConfig
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kosmanager.app.data.Repo
import com.kosmanager.app.data.RoomItem
import com.kosmanager.app.data.Session
import com.kosmanager.app.data.User
import kotlinx.coroutines.CancellationException

@Composable
private fun FeatureRow(number: String, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Soft),
            contentAlignment = Alignment.Center
        ) {
            Text(number, color = SoftInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Text(text, fontSize = 15.sp, color = Ink)
    }
}

@Composable
fun WelcomeScreen(onStart: () -> Unit, onHaveAccount: () -> Unit) {
    AppScreen(
        footer = {
            FooterButtons {
                PrimaryButton("Mulai", onStart)
                OutlineButton(
                    "Saya sudah punya akun",
                    onHaveAccount,
                    modifier = Modifier.fillMaxWidth(),
                    color = Ink,
                    borderColor = Line
                )
            }
        }
    ) {
        Spacer(Modifier.height(72.dp))
        Logo(72.dp, 34.sp)
        Text("Selamat datang", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Kelola kos dan bayar sewa dalam satu aplikasi.", fontSize = 16.sp, color = Muted)
        Spacer(Modifier.height(12.dp))
        FeatureRow("1", "Pantau kamar dan penyewa")
        FeatureRow("2", "Tagihan bulanan otomatis")
        FeatureRow("3", "Bayar lewat transfer, QRIS, atau dompet digital")
    }
}

@Composable
fun LoginScreen(onLoggedIn: (User) -> Unit, onRegister: () -> Unit) {
    val toast = rememberToast()
    val scope = rememberCoroutineScope()
    var role by remember { mutableStateOf("Pemilik") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val ctx = LocalContext.current
    var showServer by remember {
        mutableStateOf(!ApiConfig.hasSavedUrl(ctx) && !ApiConfig.isEmulator())
    }

    AppScreen {
        Spacer(Modifier.height(56.dp))
        Logo(64.dp, 30.sp)
        Text("Selamat datang", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Masuk untuk mengelola kos dan pembayaran sewa.", fontSize = 14.sp, color = Muted)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill("Pemilik", role == "Pemilik", { role = "Pemilik" }, Modifier.weight(1f))
            Pill("Penyewa", role == "Penyewa", { role = "Penyewa" }, Modifier.weight(1f))
        }
        LabeledField("Email", email, { email = it }, "nama@email.com", KeyboardType.Email)
        LabeledField(
            "Kata sandi", password, { password = it }, "Kata sandi",
            KeyboardType.Password, true
        )
        if (error.isNotEmpty()) {
            Text(error, fontSize = 13.sp, color = Danger)
        }
        PrimaryButton(
            if (loading) "Memproses..." else "Masuk",
            {
                if (!loading) {
                    loading = true
                    error = ""
                    scope.launchSafe({ msg ->
                        error = msg
                        loading = false
                    }) {
                        val peran = if (role == "Pemilik") "pemilik" else "penyewa"
                        val user = Repo.login(email, password, peran)
                        loading = false
                        onLoggedIn(user)
                    }
                }
            }
        )
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            TextButton(onClick = onRegister) {
                Text("Belum punya akun? Daftar sebagai pemilik kos", color = Accent, fontSize = 14.sp)
            }
        }
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            TextButton(onClick = { showServer = true }) {
                Text("Atur alamat server", color = Muted, fontSize = 13.sp)
            }
        }
    }

    if (showServer) {
        ServerDialog(
            onDismiss = { showServer = false },
            onSaved = { url ->
                showServer = false
                toast("Alamat server: " + url)
            }
        )
    }
}

@Composable
fun RegisterScreen(onRegistered: (User) -> Unit, onLogin: () -> Unit) {
    val scope = rememberCoroutineScope()
    var nama by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var kosName by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    AppScreen(
        footer = {
            FooterButtons {
                if (error.isNotEmpty()) {
                    Text(error, fontSize = 13.sp, color = Danger)
                }
                PrimaryButton(
                    if (loading) "Memproses..." else "Daftar",
                    {
                        if (!loading) {
                            loading = true
                            error = ""
                            scope.launchSafe({ msg ->
                                error = msg
                                loading = false
                            }) {
                                val user = Repo.register(nama, email, phone, password, kosName, address)
                                loading = false
                                onRegistered(user)
                            }
                        }
                    }
                )
                TextButton(onClick = onLogin, modifier = Modifier.fillMaxWidth()) {
                    Text("Sudah punya akun? Masuk", color = Accent, fontSize = 14.sp)
                }
            }
        }
    ) {
        ScreenTitle("Daftar Akun Pemilik", "Buat akun dan data kos Anda.")
        LabeledField("Nama lengkap", nama, { nama = it }, "Nama Anda")
        LabeledField("Email", email, { email = it }, "nama@email.com", KeyboardType.Email)
        LabeledField("Nomor WhatsApp", phone, { phone = it }, "08xxxxxxxxxx", KeyboardType.Phone)
        LabeledField(
            "Kata sandi", password, { password = it }, "Minimal 6 karakter",
            KeyboardType.Password, true
        )
        LabeledField("Nama kos", kosName, { kosName = it }, "Contoh: Kos Melati Indah")
        LabeledField("Alamat kos", address, { address = it }, "Jl. Melati No. 12")
    }
}
