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
fun AkunScreen(onLogout: () -> Unit, bottomBar: @Composable () -> Unit) {
    val toast = rememberToast()
    val scope = rememberCoroutineScope()
    val user = Session.user
    var nama by remember { mutableStateOf(user?.nama ?: "") }
    var email by remember { mutableStateOf(user?.email ?: "") }
    var phone by remember { mutableStateOf(user?.noHp ?: "") }
    var newPassword by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }

    AppScreen(
        bottomBar = bottomBar,
        footer = {
            FooterButtons {
                PrimaryButton(
                    if (saving) "Menyimpan..." else "Simpan perubahan",
                    {
                        if (!saving && user != null) {
                            saving = true
                            scope.launchSafe({ msg ->
                                saving = false
                                toast(msg)
                            }) {
                                val updated = Repo.updateAccount(user.id, nama, email, phone, newPassword)
                                Session.user = updated
                                newPassword = ""
                                saving = false
                                toast("Data akun disimpan")
                            }
                        }
                    }
                )
                OutlineButton("Keluar", onLogout, modifier = Modifier.fillMaxWidth(), color = Danger)
            }
        }
    ) {
        ScreenTitle("Data Akun", if (user?.peran == "pemilik") "Pemilik kos" else "Penyewa")
        LabeledField("Nama lengkap", nama, { nama = it }, "Nama lengkap")
        LabeledField("Email", email, { email = it }, "nama@email.com", KeyboardType.Email)
        LabeledField("Nomor WhatsApp", phone, { phone = it }, "08xxxxxxxxxx", KeyboardType.Phone)
        LabeledField(
            "Kata sandi baru", newPassword, { newPassword = it },
            "Kosongkan jika tidak diganti", KeyboardType.Password, true
        )
    }
}
