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
fun BerandaScreen(onAkun: () -> Unit, bottomBar: @Composable () -> Unit) {
    val toast = rememberToast()
    val scope = rememberCoroutineScope()
    val user = Session.user
    AppScreen(bottomBar = bottomBar) {
        Loadable(load = { Repo.dashboard(user?.kosId ?: 0) }) { d, _ ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Halo, " + (user?.nama ?: ""), fontSize = 14.sp, color = Muted)
                    Text(d.kosNama, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                }
                TextButton(onClick = onAkun) {
                    Text("Akun", color = Accent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            HeroCard {
                Text(if (d.periodeLabel.isEmpty()) "Pendapatan bulan ini" else "Pendapatan " + d.periodeLabel, fontSize = 13.sp, color = Color.White)
                Text(rupiah(d.pendapatan), fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("dari target " + rupiah(d.target), fontSize = 13.sp, color = Color.White)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Panel(Modifier.weight(1f)) {
                    Text("Kamar terisi", fontSize = 13.sp, color = Muted)
                    Text(
                        d.kamarTerisi.toString() + " / " + d.kamarTotal.toString(),
                        fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink
                    )
                }
                Panel(Modifier.weight(1f)) {
                    Text("Belum bayar", fontSize = 13.sp, color = Muted)
                    Text(
                        d.belumBayar.toString() + " penyewa",
                        fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Warn
                    )
                }
            }
            SectionTitle("Jatuh tempo terdekat")
            if (d.jatuhTempo.isEmpty()) {
                Text("Semua tagihan sudah lunas.", fontSize = 14.sp, color = Muted)
            }
            d.jatuhTempo.forEach { item ->
                val late = item.status == "terlambat"
                Panel {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Kamar " + item.kamar + " · " + item.nama,
                                fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink
                            )
                            Text(
                                if (late) "Terlambat · jatuh tempo " + item.jatuhTempo
                                else "Jatuh tempo " + item.jatuhTempo,
                                fontSize = 13.sp,
                                color = if (late) Warn else Muted
                            )
                        }
                        OutlineButton(
                            "Kirim pengingat",
                            {
                                scope.launchSafe(toast) {
                                    toast(Repo.remind(tagihanId = item.tagihanId))
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KamarScreen(
    onDetail: (Int) -> Unit,
    onTambah: (Int) -> Unit,
    bottomBar: @Composable () -> Unit
) {
    val toast = rememberToast()
    val scope = rememberCoroutineScope()
    val kosId = Session.user?.kosId ?: 0
    var filter by remember { mutableStateOf("Semua") }
    var version by remember { mutableStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }

    AppScreen(
        bottomBar = bottomBar,
        footer = {
            FooterButtons {
                PrimaryButton("Tambah kamar", { showAdd = true })
            }
        }
    ) {
        ScreenTitle("Daftar Kamar")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill("Semua", filter == "Semua", { filter = "Semua" })
            Pill("Terisi", filter == "Terisi", { filter = "Terisi" })
            Pill("Kosong", filter == "Kosong", { filter = "Kosong" })
        }
        Loadable(version = version, load = { Repo.rooms(kosId) }) { rooms, _ ->
            val shown = if (filter == "Semua") rooms else rooms.filter { it.status.equals(filter, ignoreCase = true) }
            if (shown.isEmpty()) {
                Text("Belum ada kamar.", fontSize = 14.sp, color = Muted)
            }
            shown.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { room ->
                        Panel(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                when (room.status) {
                                    "terisi" -> onDetail(room.sewaId)
                                    "kosong" -> onTambah(room.id)
                                    else -> toast("Kamar " + room.nomor + " sedang diperbaiki")
                                }
                            }
                        ) {
                            Text("Kamar " + room.nomor, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
                            Text(room.tipe + " · " + rupiah(room.harga), fontSize = 13.sp, color = Muted)
                            Spacer(Modifier.height(8.dp))
                            val kind = when (room.status) {
                                "terisi" -> ChipKind.Good
                                "perbaikan" -> ChipKind.Warn
                                else -> ChipKind.Neutral
                            }
                            val label = when (room.status) {
                                "terisi" -> "Terisi"
                                "perbaikan" -> "Perbaikan"
                                else -> "Kosong"
                            }
                            StatusChip(label, kind)
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddRoomDialog(
            onDismiss = { showAdd = false },
            onSave = { nomor, tipe, harga ->
                scope.launchSafe(toast) {
                    val msg = Repo.addRoom(kosId, nomor, tipe, harga)
                    showAdd = false
                    version = version + 1
                    toast(msg)
                }
            }
        )
    }
}

@Composable
fun DetailScreen(sewaId: Int, onEnded: () -> Unit, bottomBar: @Composable () -> Unit) {
    val toast = rememberToast()
    val scope = rememberCoroutineScope()
    var showConfirm by remember { mutableStateOf(false) }

    AppScreen(
        bottomBar = bottomBar,
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrimaryButton(
                    "Kirim pengingat",
                    { scope.launchSafe(toast) { toast(Repo.remind(sewaId = sewaId)) } },
                    Modifier.weight(1f)
                )
                OutlineButton(
                    "Akhiri sewa",
                    { showConfirm = true },
                    Modifier.weight(1f),
                    color = Danger
                )
            }
        }
    ) {
        Loadable(load = { Repo.tenantDetail(sewaId) }) { d, _ ->
            ScreenTitle(
                d.nama,
                "Kamar " + d.kamar + " · " + (if (d.status == "aktif") "Sewa aktif" else "Sewa selesai")
            )
            InfoRow("WhatsApp", d.noHp)
            InfoRow("Tanggal masuk", d.tanggalMasuk)
            InfoRow("Deposit", rupiah(d.deposit))
            SectionTitle("Tagihan terakhir")
            d.tagihan.forEach { b ->
                InfoRow(
                    b.periodeLabel,
                    billLabel(b.status),
                    valueColor = if (b.status == "lunas") SoftInk else WarnInk
                )
            }
        }
    }

    if (showConfirm) {
        ConfirmDialog(
            title = "Akhiri sewa?",
            text = "Kontrak penyewa akan diselesaikan dan kamar kembali kosong.",
            confirmText = "Akhiri",
            onConfirm = {
                showConfirm = false
                scope.launchSafe(toast) {
                    toast(Repo.endLease(sewaId))
                    onEnded()
                }
            },
            onDismiss = { showConfirm = false }
        )
    }
}

@Composable
fun TambahScreen(kamarId: Int, onSaved: () -> Unit, bottomBar: @Composable () -> Unit) {
    val toast = rememberToast()
    val scope = rememberCoroutineScope()
    val kosId = Session.user?.kosId ?: 0
    var rooms by remember { mutableStateOf<List<RoomItem>?>(null) }
    var loadError by remember { mutableStateOf("") }
    var selectedId by remember { mutableStateOf(kamarId) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var tenantEmail by remember { mutableStateOf("") }
    var tenantPass by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var deposit by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        try {
            rooms = Repo.rooms(kosId, "kosong")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            loadError = e.message ?: "Gagal memuat kamar"
        }
    }

    val list = rooms
    val effectiveId = if (list != null && list.any { it.id == selectedId }) {
        selectedId
    } else {
        list?.firstOrNull()?.id ?: 0
    }

    AppScreen(
        bottomBar = bottomBar,
        footer = {
            FooterButtons {
                PrimaryButton(
                    if (saving) "Menyimpan..." else "Simpan penyewa",
                    {
                        if (!saving) {
                            if (effectiveId == 0) {
                                toast("Pilih kamar kosong terlebih dahulu")
                            } else {
                                saving = true
                                scope.launchSafe({ msg ->
                                    saving = false
                                    toast(msg)
                                }) {
                                    val msg = Repo.addTenant(effectiveId, name, phone, date, deposit, tenantEmail, tenantPass)
                                    saving = false
                                    toast(msg)
                                    onSaved()
                                }
                            }
                        }
                    }
                )
            }
        }
    ) {
        ScreenTitle("Tambah Penyewa")
        if (loadError.isNotEmpty()) {
            Text(loadError, fontSize = 14.sp, color = Danger)
        } else if (list == null) {
            Text("Memuat kamar kosong...", fontSize = 14.sp, color = Muted)
        } else if (list.isEmpty()) {
            Text(
                "Tidak ada kamar kosong. Tambah kamar baru atau akhiri sewa penyewa lain.",
                fontSize = 14.sp,
                color = Warn
            )
        } else {
            val labels = list.map { "Kamar " + it.nomor + " · " + it.tipe }
            val selectedLabel = labels[list.indexOfFirst { it.id == effectiveId }.coerceAtLeast(0)]
            LabeledField("Nama lengkap", name, { name = it }, "Nama sesuai KTP")
            LabeledField("Nomor WhatsApp", phone, { phone = it }, "08xxxxxxxxxx", KeyboardType.Phone)
            LabeledField(
                "Email akun penyewa", tenantEmail, { tenantEmail = it },
                "Kosongkan = dibuat otomatis", KeyboardType.Email
            )
            LabeledField(
                "Kata sandi awal", tenantPass, { tenantPass = it },
                "Kosongkan = password123", KeyboardType.Text
            )
            DropdownField(
                "Kamar", labels, selectedLabel,
                { picked ->
                    val index = labels.indexOf(picked)
                    if (index >= 0) {
                        selectedId = list[index].id
                    }
                }
            )
            DateField("Tanggal masuk", date, { date = it })
            LabeledField("Deposit (Rp)", deposit, { deposit = it }, "1200000", KeyboardType.Number)
            OutlineButton(
                "Unggah foto KTP",
                { toast("Fitur unggah foto akan tersedia di versi berikutnya") },
                Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun LaporanScreen(bottomBar: @Composable () -> Unit) {
    val toast = rememberToast()
    val kosId = Session.user?.kosId ?: 0

    AppScreen(
        bottomBar = bottomBar,
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlineButton("Ekspor PDF", { toast("Ekspor PDF belum tersedia") }, Modifier.weight(1f))
                OutlineButton("Ekspor Excel", { toast("Ekspor Excel belum tersedia") }, Modifier.weight(1f))
            }
        }
    ) {
        Loadable(load = { Repo.report(kosId) }) { r, _ ->
            ScreenTitle("Laporan Keuangan", r.periodeLabel)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Panel(Modifier.weight(1f)) {
                    Text("Pemasukan", fontSize = 13.sp, color = Muted)
                    Text(jutaan(r.pemasukan), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Accent)
                }
                Panel(Modifier.weight(1f)) {
                    Text("Pengeluaran", fontSize = 13.sp, color = Muted)
                    Text(jutaan(r.pengeluaran), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Warn)
                }
            }
            val maxValue = (r.series.maxOfOrNull { it.jumlah } ?: 1L).coerceAtLeast(1L)
            Panel {
                Text(
                    "Pemasukan 5 bulan terakhir",
                    fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    r.series.forEachIndexed { index, point ->
                        val barHeight = (point.jumlah.toFloat() / maxValue.toFloat() * 80f).dp
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                String.format("%.1f", point.jumlah / 1000000.0).replace('.', ','),
                                fontSize = 11.sp, color = Ink
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(barHeight)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(if (index == r.series.size - 1) Accent else Color(0xFF99D5CF))
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    r.series.forEach { point ->
                        Text(
                            point.label,
                            fontSize = 12.sp,
                            color = Muted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(40.dp)
                        )
                    }
                }
            }
            SectionTitle("Pengeluaran bulan ini")
            if (r.pengeluaranItem.isEmpty()) {
                Text("Belum ada pengeluaran.", fontSize = 14.sp, color = Muted)
            }
            r.pengeluaranItem.forEach { e ->
                InfoRow(e.kategori, rupiah(e.jumlah), labelColor = Ink)
            }
        }
    }
}

@Composable
fun TagihanPemilikScreen(bottomBar: @Composable () -> Unit) {
    val toast = rememberToast()
    val scope = rememberCoroutineScope()
    val kosId = Session.user?.kosId ?: 0

    AppScreen(bottomBar = bottomBar) {
        Loadable(load = { Repo.ownerBills(kosId) }) { data, _ ->
            ScreenTitle("Tagihan", data.periodeLabel)
            if (data.tagihan.isEmpty()) {
                Text("Belum ada tagihan.", fontSize = 14.sp, color = Muted)
            }
            data.tagihan.forEach { b ->
                Panel {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Kamar " + b.kamar + " · " + b.nama,
                                fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink
                            )
                            Text(
                                rupiah(b.total) + " · jatuh tempo " + b.jatuhTempo,
                                fontSize = 13.sp, color = Muted
                            )
                        }
                        StatusChip(
                            billLabel(b.status),
                            if (b.status == "lunas") ChipKind.Good else ChipKind.Warn
                        )
                    }
                    if (b.status != "lunas") {
                        Spacer(Modifier.height(10.dp))
                        OutlineButton(
                            "Kirim pengingat",
                            {
                                scope.launchSafe(toast) {
                                    toast(Repo.remind(tagihanId = b.tagihanId))
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
