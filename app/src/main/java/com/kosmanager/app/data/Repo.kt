package com.kosmanager.app.data

import org.json.JSONArray
import org.json.JSONObject

private fun JSONArray?.objects(): List<JSONObject> {
    if (this == null) return emptyList()
    val list = ArrayList<JSONObject>()
    for (i in 0 until length()) {
        list.add(getJSONObject(i))
    }
    return list
}

private fun briefs(arr: JSONArray?): List<BillBrief> =
    arr.objects().map { BillBrief(it.optString("periode_label"), it.optString("status")) }

object Repo {

    suspend fun ping(base: String): String {
        val j = Api.get("ping.php", base)
        return j.optString("message", "Terhubung")
    }

    private fun parseUser(u: JSONObject): User = User(
        u.optInt("id"), u.optString("nama"), u.optString("email"), u.optString("no_hp"),
        u.optString("peran"), u.optInt("kos_id"), u.optString("kos_nama"),
        u.optInt("sewa_id"), u.optString("kamar_nomor")
    )

    suspend fun login(email: String, password: String, peran: String): User {
        val body = JSONObject().put("email", email.trim()).put("password", password).put("peran", peran)
        return parseUser(Api.post("login.php", body).getJSONObject("user"))
    }

    suspend fun register(
        nama: String, email: String, noHp: String, password: String, namaKos: String, alamat: String
    ): User {
        val body = JSONObject()
            .put("nama", nama.trim())
            .put("email", email.trim())
            .put("no_hp", noHp.trim())
            .put("password", password)
            .put("nama_kos", namaKos.trim())
            .put("alamat", alamat.trim())
        return parseUser(Api.post("daftar.php", body).getJSONObject("user"))
    }

    suspend fun updateAccount(
        userId: Int, nama: String, email: String, noHp: String, passwordBaru: String
    ): User {
        val body = JSONObject()
            .put("user_id", userId)
            .put("nama", nama.trim())
            .put("email", email.trim())
            .put("no_hp", noHp.trim())
            .put("password_baru", passwordBaru)
        val u = Api.post("update_akun.php", body).getJSONObject("user")
        val old = Session.user
        return User(
            userId, u.optString("nama"), u.optString("email"), u.optString("no_hp"),
            old?.peran ?: "", old?.kosId ?: 0, old?.kosNama ?: "", old?.sewaId ?: 0, old?.kamarNomor ?: ""
        )
    }

    suspend fun dashboard(kosId: Int): DashboardData {
        val j = Api.get("dashboard.php?kos_id=" + kosId)
        val due = j.optJSONArray("jatuh_tempo").objects().map {
            DueItem(
                it.optInt("tagihan_id"), it.optString("kamar"), it.optString("nama"),
                it.optString("jatuh_tempo"), it.optString("status")
            )
        }
        return DashboardData(
            j.optString("kos_nama"), j.optString("periode_label"), j.optLong("pendapatan"),
            j.optLong("target"), j.optInt("kamar_total"), j.optInt("kamar_terisi"),
            j.optInt("belum_bayar"), due
        )
    }

    suspend fun rooms(kosId: Int, status: String = ""): List<RoomItem> {
        var path = "kamar.php?kos_id=" + kosId
        if (status.isNotEmpty()) path = path + "&status=" + status
        val j = Api.get(path)
        return j.optJSONArray("kamar").objects().map {
            RoomItem(
                it.optInt("id"), it.optString("nomor"), it.optString("tipe"), it.optLong("harga"),
                it.optString("status"), it.optInt("sewa_id"), it.optString("penyewa")
            )
        }
    }

    suspend fun addRoom(kosId: Int, nomor: String, tipe: String, harga: String): String {
        val digits = harga.filter { it.isDigit() }
        val body = JSONObject()
            .put("kos_id", kosId)
            .put("nomor", nomor.trim())
            .put("tipe", tipe)
            .put("harga_bulanan", if (digits.isEmpty()) 0L else digits.toLong())
        return Api.post("kamar.php", body).optString("message", "Kamar ditambahkan")
    }

    suspend fun tenantDetail(sewaId: Int): TenantDetail {
        val j = Api.get("penyewa_detail.php?sewa_id=" + sewaId)
        return TenantDetail(
            j.optInt("sewa_id"), j.optString("nama"), j.optString("no_hp"), j.optString("kamar"),
            j.optString("tanggal_masuk"), j.optLong("deposit"), j.optString("status"),
            briefs(j.optJSONArray("tagihan"))
        )
    }

    suspend fun addTenant(
        kamarId: Int, nama: String, noHp: String, tanggal: String, deposit: String,
        email: String = "", password: String = ""
    ): String {
        val body = JSONObject()
            .put("email", email.trim())
            .put("password", password)
            .put("kamar_id", kamarId)
            .put("nama", nama.trim())
            .put("no_hp", noHp.trim())
            .put("tanggal_masuk", tanggal.trim())
            .put("deposit", deposit.filter { it.isDigit() })
        return Api.post("penyewa_tambah.php", body).optString("message", "Penyewa disimpan")
    }

    suspend fun endLease(sewaId: Int): String {
        val body = JSONObject().put("sewa_id", sewaId)
        return Api.post("sewa_akhiri.php", body).optString("message", "Sewa diakhiri")
    }

    suspend fun remind(tagihanId: Int = 0, sewaId: Int = 0): String {
        val body = JSONObject().put("tagihan_id", tagihanId).put("sewa_id", sewaId)
        return Api.post("pengingat.php", body).optString("message", "Pengingat tercatat")
    }

    suspend fun report(kosId: Int): ReportData {
        val j = Api.get("laporan.php?kos_id=" + kosId)
        val series = j.optJSONArray("series").objects().map { ReportPoint(it.optString("label"), it.optLong("jumlah")) }
        val items = j.optJSONArray("pengeluaran_item").objects().map { ExpenseItem(it.optString("kategori"), it.optLong("jumlah")) }
        return ReportData(
            j.optString("periode_label"), j.optLong("pemasukan"), j.optLong("pengeluaran"), series, items
        )
    }

    suspend fun bill(sewaId: Int): BillData {
        val j = Api.get("tagihan.php?sewa_id=" + sewaId)
        val t = j.optJSONObject("tagihan")
        val bill = if (t == null) null else Bill(
            t.optInt("tagihan_id"), t.optString("kamar"), t.optString("periode_label"),
            t.optLong("total"), t.optLong("sewa"), t.optLong("listrik_air"),
            t.optString("jatuh_tempo"), t.optString("status")
        )
        return BillData(bill, briefs(j.optJSONArray("riwayat")))
    }

    suspend fun pay(tagihanId: Int, metode: String): PaymentResult {
        val body = JSONObject().put("tagihan_id", tagihanId).put("metode", metode)
        val j = Api.post("bayar.php", body)
        return PaymentResult(
            j.optLong("jumlah"), j.optString("kamar"), j.optString("periode_label"),
            j.optString("metode_label"), j.optString("referensi"), j.optString("tanggal"),
            j.optString("status")
        )
    }

    suspend fun tickets(sewaId: Int): List<Ticket> {
        val j = Api.get("pengaduan.php?sewa_id=" + sewaId)
        return j.optJSONArray("pengaduan").objects().map {
            Ticket(it.optInt("id"), it.optString("judul"), it.optString("info"), it.optString("status"))
        }
    }

    suspend fun addTicket(sewaId: Int, kategori: String, judul: String, deskripsi: String): String {
        val body = JSONObject()
            .put("sewa_id", sewaId)
            .put("kategori", kategori)
            .put("judul", judul.trim())
            .put("deskripsi", deskripsi.trim())
        return Api.post("pengaduan.php", body).optString("message", "Pengaduan terkirim")
    }

    suspend fun profile(userId: Int): ProfileData {
        val j = Api.get("profil.php?user_id=" + userId)
        return ProfileData(
            j.optString("nama"), j.optString("email"), j.optString("no_hp"), j.optString("kamar"),
            j.optString("kos_nama"), j.optString("mulai_sewa"), j.optLong("deposit"),
            j.optInt("pengumuman")
        )
    }

    suspend fun ownerBills(kosId: Int): OwnerBillData {
        val j = Api.get("tagihan_pemilik.php?kos_id=" + kosId)
        val items = j.optJSONArray("tagihan").objects().map {
            OwnerBill(
                it.optInt("tagihan_id"), it.optString("kamar"), it.optString("nama"),
                it.optLong("total"), it.optString("jatuh_tempo"), it.optString("status")
            )
        }
        return OwnerBillData(j.optString("periode_label"), items)
    }

    suspend fun announcements(kosId: Int): List<Announcement> {
        val j = Api.get("pengumuman.php?kos_id=" + kosId)
        return j.optJSONArray("pengumuman").objects().map {
            Announcement(it.optString("judul"), it.optString("isi"), it.optString("tanggal"))
        }
    }
}
