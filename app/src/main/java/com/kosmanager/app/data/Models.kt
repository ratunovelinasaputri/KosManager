package com.kosmanager.app.data

data class User(
    val id: Int,
    val nama: String,
    val email: String,
    val noHp: String,
    val peran: String,
    val kosId: Int,
    val kosNama: String,
    val sewaId: Int,
    val kamarNomor: String
)

data class DueItem(val tagihanId: Int, val kamar: String, val nama: String, val jatuhTempo: String, val status: String)

data class DashboardData(
    val kosNama: String,
    val periodeLabel: String,
    val pendapatan: Long,
    val target: Long,
    val kamarTotal: Int,
    val kamarTerisi: Int,
    val belumBayar: Int,
    val jatuhTempo: List<DueItem>
)

data class RoomItem(
    val id: Int,
    val nomor: String,
    val tipe: String,
    val harga: Long,
    val status: String,
    val sewaId: Int,
    val penyewa: String
)

data class BillBrief(val periodeLabel: String, val status: String)

data class TenantDetail(
    val sewaId: Int,
    val nama: String,
    val noHp: String,
    val kamar: String,
    val tanggalMasuk: String,
    val deposit: Long,
    val status: String,
    val tagihan: List<BillBrief>
)

data class ReportPoint(val label: String, val jumlah: Long)

data class ExpenseItem(val kategori: String, val jumlah: Long)

data class ReportData(
    val periodeLabel: String,
    val pemasukan: Long,
    val pengeluaran: Long,
    val series: List<ReportPoint>,
    val pengeluaranItem: List<ExpenseItem>
)

data class Bill(
    val tagihanId: Int,
    val kamar: String,
    val periodeLabel: String,
    val total: Long,
    val sewa: Long,
    val listrikAir: Long,
    val jatuhTempo: String,
    val status: String
)

data class BillData(val tagihan: Bill?, val riwayat: List<BillBrief>)

data class PaymentResult(
    val jumlah: Long,
    val kamar: String,
    val periodeLabel: String,
    val metodeLabel: String,
    val referensi: String,
    val tanggal: String,
    val status: String
)

data class Ticket(val id: Int, val judul: String, val info: String, val status: String)

data class ProfileData(
    val nama: String,
    val email: String,
    val noHp: String,
    val kamar: String,
    val kosNama: String,
    val mulaiSewa: String,
    val deposit: Long,
    val pengumuman: Int
)

object Session {
    var user: User? = null
    var lastPayment: PaymentResult? = null
}

data class OwnerBill(
    val tagihanId: Int,
    val kamar: String,
    val nama: String,
    val total: Long,
    val jatuhTempo: String,
    val status: String
)

data class OwnerBillData(val periodeLabel: String, val tagihan: List<OwnerBill>)

data class Announcement(val judul: String, val isi: String, val tanggal: String)
