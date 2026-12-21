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
fun TagihanScreen(onPay: () -> Unit, bottomBar: @Composable () -> Unit) {
    val toast = rememberToast()
    val scope = rememberCoroutineScope()
    val sewaId = Session.user?.sewaId ?: 0
    var method by remember { mutableStateOf("Transfer bank") }
    var paying by remember { mutableStateOf(false) }

    AppScreen(bottomBar = bottomBar) {
        ScreenTitle("Tagihan Saya")
        Loadable(load = { Repo.bill(sewaId) }) { data, _ ->
            val bill = data.tagihan
            if (bill == null) {
                Text("Belum ada tagihan.", fontSize = 14.sp, color = Muted)
            } else {
                HeroCard {
                    Text("Kamar " + bill.kamar + " · " + bill.periodeLabel, fontSize = 13.sp, color = Color.White)
                    Text(rupiah(bill.total), fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Jatuh tempo " + bill.jatuhTempo, fontSize = 13.sp, color = Color.White)
                }
                Panel {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Sewa kamar", fontSize = 14.sp, color = Ink)
                        Text(rupiah(bill.sewa), fontSize = 14.sp, color = Ink)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Listrik & air", fontSize = 14.sp, color = Ink)
                        Text(rupiah(bill.listrikAir), fontSize = 14.sp, color = Ink)
                    }
                }
                if (bill.status == "lunas") {
                    Panel {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Status tagihan bulan ini", fontSize = 14.sp, color = Ink)
                            StatusChip("Lunas", ChipKind.Good)
                        }
                    }
                } else {
                    SectionTitle("Metode pembayaran")
                    listOf("Transfer bank", "QRIS", "Dompet digital").forEach { m ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .clickable { method = m }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = method == m,
                                onClick = { method = m },
                                colors = RadioButtonDefaults.colors(selectedColor = Accent)
                            )
                            Text(m, fontSize = 14.sp, color = Ink)
                        }
                    }
                    PrimaryButton(
                        if (paying) "Memproses..." else "Bayar sekarang",
                        {
                            if (!paying) {
                                paying = true
                                val code = when (method) {
                                    "QRIS" -> "qris"
                                    "Dompet digital" -> "dompet_digital"
                                    else -> "transfer"
                                }
                                scope.launchSafe({ msg ->
                                    paying = false
                                    toast(msg)
                                }) {
                                    val result = Repo.pay(bill.tagihanId, code)
                                    Session.lastPayment = result
                                    paying = false
                                    onPay()
                                }
                            }
                        }
                    )
                }
            }
            SectionTitle("Riwayat")
            if (data.riwayat.isEmpty()) {
                Text("Belum ada riwayat pembayaran.", fontSize = 14.sp, color = Muted)
            }
            data.riwayat.forEach { h ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(h.periodeLabel, fontSize = 14.sp, color = Ink)
                    StatusChip(
                        billLabel(h.status),
                        if (h.status == "lunas") ChipKind.Good else ChipKind.Warn
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoLine(
    label: String,
    value: String,
    valueColor: Color = Ink,
    weight: FontWeight = FontWeight.Normal
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 14.sp, color = Muted)
        Text(value, fontSize = 14.sp, color = valueColor, fontWeight = weight)
    }
}

@Composable
fun BerhasilScreen(onHome: () -> Unit) {
    val toast = rememberToast()
    val pay = Session.lastPayment
    AppScreen(
        footer = {
            FooterButtons {
                PrimaryButton("Unduh bukti lunas", { toast("Unduh bukti belum tersedia") })
                OutlineButton(
                    "Kembali ke beranda",
                    onHome,
                    modifier = Modifier.fillMaxWidth(),
                    color = Ink,
                    borderColor = Line
                )
            }
        }
    ) {
        Spacer(Modifier.height(32.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier.size(80.dp).clip(CircleShape).background(Soft),
                contentAlignment = Alignment.Center
            ) {
                Text("OK", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = SoftInk)
            }
        }
        Text(
            "Pembayaran berhasil",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        if (pay != null) {
            Text(
                rupiah(pay.jumlah),
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Accent,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Panel {
                InfoLine("Kamar", pay.kamar)
                InfoLine("Periode", pay.periodeLabel)
                InfoLine("Metode", pay.metodeLabel)
                InfoLine("No. referensi", pay.referensi)
                InfoLine("Tanggal bayar", pay.tanggal)
                InfoLine("Status", pay.status, SoftInk, FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun PengaduanScreen(onNew: () -> Unit, bottomBar: @Composable () -> Unit) {
    val user = Session.user
    AppScreen(
        bottomBar = bottomBar,
        footer = {
            FooterButtons {
                PrimaryButton("Buat pengaduan baru", onNew)
            }
        }
    ) {
        ScreenTitle(
            "Pengaduan",
            "Kamar " + (user?.kamarNomor ?: "") + " · " + (user?.nama ?: "")
        )
        Loadable(load = { Repo.tickets(user?.sewaId ?: 0) }) { tickets, _ ->
            if (tickets.isEmpty()) {
                Text("Belum ada pengaduan.", fontSize = 14.sp, color = Muted)
            }
            tickets.forEach { t ->
                Panel {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            t.judul,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Ink,
                            modifier = Modifier.weight(1f)
                        )
                        val done = t.status == "selesai"
                        StatusChip(
                            if (done) "Selesai" else if (t.status == "diproses") "Diproses" else "Diajukan",
                            if (done) ChipKind.Good else ChipKind.Warn
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(t.info, fontSize = 13.sp, color = Muted)
                }
            }
        }
    }
}

@Composable
fun BuatScreen(onSent: () -> Unit, bottomBar: @Composable () -> Unit) {
    val toast = rememberToast()
    val scope = rememberCoroutineScope()
    val sewaId = Session.user?.sewaId ?: 0
    var category by remember { mutableStateOf("Air") }
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }

    AppScreen(
        bottomBar = bottomBar,
        footer = {
            FooterButtons {
                PrimaryButton(
                    if (sending) "Mengirim..." else "Kirim pengaduan",
                    {
                        if (!sending) {
                            sending = true
                            scope.launchSafe({ msg ->
                                sending = false
                                toast(msg)
                            }) {
                                val msg = Repo.addTicket(sewaId, category, title, desc)
                                sending = false
                                toast(msg)
                                onSent()
                            }
                        }
                    }
                )
            }
        }
    ) {
        ScreenTitle("Buat Pengaduan")
        DropdownField(
            "Kategori", listOf("Air", "Listrik", "Fasilitas kamar", "Lainnya"), category,
            { category = it }
        )
        LabeledField("Judul", title, { title = it }, "Contoh: Keran air bocor")
        LabeledField(
            "Deskripsi", desc, { desc = it }, "Jelaskan masalahnya",
            singleLine = false, modifier = Modifier.height(120.dp)
        )
        OutlineButton(
            "Unggah foto",
            { toast("Fitur unggah foto akan tersedia di versi berikutnya") },
            Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ProfilScreen(onAkun: () -> Unit, onLogout: () -> Unit, bottomBar: @Composable () -> Unit) {
    val toast = rememberToast()
    val userId = Session.user?.id ?: 0
    AppScreen(
        bottomBar = bottomBar,
        footer = {
            FooterButtons {
                PrimaryButton("Ubah data akun", onAkun)
                OutlineButton("Keluar", onLogout, modifier = Modifier.fillMaxWidth(), color = Danger)
            }
        }
    ) {
        Loadable(load = { Repo.profile(userId) }) { p, _ ->
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier.size(72.dp).clip(CircleShape).background(Accent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        p.nama.take(1).uppercase(),
                        fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White
                    )
                }
            }
            Text(
                p.nama,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "Kamar " + p.kamar + " · " + p.kosNama,
                fontSize = 14.sp,
                color = Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            InfoRow("Email", p.email)
            InfoRow("WhatsApp", p.noHp)
            InfoRow("Mulai sewa", p.mulaiSewa)
            InfoRow("Deposit", rupiah(p.deposit))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .clickable { toast("Pengumuman belum tersedia") }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Pengumuman", fontSize = 14.sp, color = Ink)
                StatusChip(p.pengumuman.toString() + " baru", ChipKind.Good)
            }
        }
    }
}

@Composable
fun BerandaPenyewaScreen(onPay: () -> Unit, bottomBar: @Composable () -> Unit) {
    val user = Session.user
    AppScreen(bottomBar = bottomBar) {
        Column {
            Text("Halo, " + (user?.nama ?: ""), fontSize = 14.sp, color = Muted)
            Text(
                "Kamar " + (user?.kamarNomor ?: "") + " · " + (user?.kosNama ?: ""),
                fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink
            )
        }
        Loadable(load = { Repo.bill(user?.sewaId ?: 0) }) { data, _ ->
            val bill = data.tagihan
            if (bill == null) {
                Text("Belum ada tagihan.", fontSize = 14.sp, color = Muted)
            } else {
                HeroCard {
                    Text("Tagihan " + bill.periodeLabel, fontSize = 13.sp, color = Color.White)
                    Text(rupiah(bill.total), fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(
                        billLabel(bill.status) + " · jatuh tempo " + bill.jatuhTempo,
                        fontSize = 13.sp, color = Color.White
                    )
                }
                if (bill.status != "lunas") {
                    PrimaryButton("Bayar sekarang", onPay)
                }
            }
        }
        SectionTitle("Pengumuman")
        Loadable(load = { Repo.announcements(user?.kosId ?: 0) }) { list, _ ->
            if (list.isEmpty()) {
                Text("Belum ada pengumuman.", fontSize = 14.sp, color = Muted)
            }
            list.forEach { a ->
                Panel {
                    Text(a.judul, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                    Text(a.isi, fontSize = 13.sp, color = Muted)
                    Spacer(Modifier.height(4.dp))
                    Text(a.tanggal, fontSize = 12.sp, color = Muted)
                }
            }
        }
    }
}
