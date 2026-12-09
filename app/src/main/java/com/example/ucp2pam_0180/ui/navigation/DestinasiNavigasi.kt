package com.example.ucp2pam_0180.ui.navigation

interface DestinasiNavigasi {
    val route: String
    val title: String
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val title = "Login"
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val title = "Daftar Akun"
}

object DestinasiHome : DestinasiNavigasi {
    override val route = "home"
    override val title = "Katalog TernakKU"
}

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail"
    override val title = "Detail Hewan"
    const val HEWAN_ID = "hewanId"
    val routeWithArgs = "$route/{$HEWAN_ID}"
    fun createRoute(id: Int) = "$route/$id"
}

/** Satu halaman form untuk Tambah (tanpa id) dan Edit (dengan id) */
object DestinasiForm : DestinasiNavigasi {
    override val route = "form"
    override val title = "Form Hewan"
    const val HEWAN_ID = "hewanId"
    const val TANPA_ID = -1
    val routeWithArgs = "$route?$HEWAN_ID={$HEWAN_ID}"
    fun createRoute(id: Int? = null) = if (id == null) route else "$route?$HEWAN_ID=$id"
}
