package com.kosmanager.app

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kosmanager.app.data.Session
import com.kosmanager.app.ui.AkunScreen
import com.kosmanager.app.ui.BerandaPenyewaScreen
import com.kosmanager.app.ui.BerandaScreen
import com.kosmanager.app.ui.BerhasilScreen
import com.kosmanager.app.ui.BottomNav
import com.kosmanager.app.ui.BuatScreen
import com.kosmanager.app.ui.DetailScreen
import com.kosmanager.app.ui.KamarScreen
import com.kosmanager.app.ui.LaporanScreen
import com.kosmanager.app.ui.LoginScreen
import com.kosmanager.app.ui.PengaduanScreen
import com.kosmanager.app.ui.ProfilScreen
import com.kosmanager.app.ui.RegisterScreen
import com.kosmanager.app.ui.TagihanPemilikScreen
import com.kosmanager.app.ui.TagihanScreen
import com.kosmanager.app.ui.TambahScreen
import com.kosmanager.app.ui.WelcomeScreen

@Composable
fun OwnerNav(selected: String, onSelect: (String) -> Unit) {
    BottomNav(listOf("Beranda", "Kamar", "Tagihan", "Laporan"), selected, onSelect)
}

@Composable
fun TenantNav(selected: String, onSelect: (String) -> Unit) {
    BottomNav(listOf("Beranda", "Tagihan", "Pengaduan", "Profil"), selected, onSelect)
}

@Composable
fun AppNav() {
    val nav = rememberNavController()

    val goOwner: (String) -> Unit = { label ->
        val route = when (label) {
            "Kamar" -> "kamar"
            "Tagihan" -> "tagihan_pemilik"
            "Laporan" -> "laporan"
            else -> "beranda"
        }
        nav.navigate(route) { launchSingleTop = true }
    }
    val goTenant: (String) -> Unit = { label ->
        val route = when (label) {
            "Tagihan" -> "tagihan"
            "Pengaduan" -> "pengaduan"
            "Profil" -> "profil"
            else -> "beranda_penyewa"
        }
        nav.navigate(route) { launchSingleTop = true }
    }

    NavHost(navController = nav, startDestination = "welcome") {
        composable("welcome") {
            WelcomeScreen(
                onStart = { nav.navigate("daftar") },
                onHaveAccount = { nav.navigate("login") }
            )
        }
        composable("login") {
            LoginScreen(
                onLoggedIn = { user ->
                    Session.user = user
                    val dest = if (user.peran == "pemilik") "beranda" else "beranda_penyewa"
                    nav.navigate(dest) { popUpTo("welcome") { inclusive = true } }
                },
                onRegister = { nav.navigate("daftar") }
            )
        }
        composable("daftar") {
            RegisterScreen(
                onRegistered = { user ->
                    Session.user = user
                    nav.navigate("beranda") { popUpTo("welcome") { inclusive = true } }
                },
                onLogin = { nav.navigate("login") }
            )
        }
        composable("akun") {
            val isOwner = Session.user?.peran == "pemilik"
            AkunScreen(
                onLogout = {
                    Session.user = null
                    Session.lastPayment = null
                    nav.navigate("welcome") { popUpTo(nav.graph.id) { inclusive = true } }
                },
                bottomBar = {
                    if (isOwner) OwnerNav("Beranda", goOwner) else TenantNav("Profil", goTenant)
                }
            )
        }
        composable("beranda") {
            BerandaScreen(onAkun = { nav.navigate("akun") }, bottomBar = { OwnerNav("Beranda", goOwner) })
        }
        composable("kamar") {
            KamarScreen(
                onDetail = { sewaId -> nav.navigate("detail/" + sewaId) },
                onTambah = { kamarId -> nav.navigate("tambah/" + kamarId) },
                bottomBar = { OwnerNav("Kamar", goOwner) }
            )
        }
        composable(
            "detail/{sewaId}",
            arguments = listOf(navArgument("sewaId") { type = NavType.IntType })
        ) { entry ->
            val sewaId = entry.arguments?.getInt("sewaId") ?: 0
            DetailScreen(
                sewaId = sewaId,
                onEnded = { nav.popBackStack() },
                bottomBar = { OwnerNav("Kamar", goOwner) }
            )
        }
        composable(
            "tambah/{kamarId}",
            arguments = listOf(navArgument("kamarId") { type = NavType.IntType })
        ) { entry ->
            val kamarId = entry.arguments?.getInt("kamarId") ?: 0
            TambahScreen(
                kamarId = kamarId,
                onSaved = { nav.popBackStack() },
                bottomBar = { OwnerNav("Kamar", goOwner) }
            )
        }
        composable("laporan") {
            LaporanScreen(bottomBar = { OwnerNav("Laporan", goOwner) })
        }
        composable("tagihan_pemilik") {
            TagihanPemilikScreen(bottomBar = { OwnerNav("Tagihan", goOwner) })
        }
        composable("beranda_penyewa") {
            BerandaPenyewaScreen(
                onPay = { nav.navigate("tagihan") },
                bottomBar = { TenantNav("Beranda", goTenant) }
            )
        }
        composable("tagihan") {
            TagihanScreen(
                onPay = { nav.navigate("berhasil") },
                bottomBar = { TenantNav("Tagihan", goTenant) }
            )
        }
        composable("berhasil") {
            BerhasilScreen(onHome = { nav.popBackStack("beranda_penyewa", false) })
        }
        composable("pengaduan") {
            PengaduanScreen(
                onNew = { nav.navigate("buat") },
                bottomBar = { TenantNav("Pengaduan", goTenant) }
            )
        }
        composable("buat") {
            BuatScreen(
                onSent = { nav.popBackStack() },
                bottomBar = { TenantNav("Pengaduan", goTenant) }
            )
        }
        composable("profil") {
            ProfilScreen(
                onAkun = { nav.navigate("akun") },
                onLogout = {
                    Session.user = null
                    Session.lastPayment = null
                    nav.navigate("welcome") { popUpTo(nav.graph.id) { inclusive = true } }
                },
                bottomBar = { TenantNav("Profil", goTenant) }
            )
        }
    }
}
