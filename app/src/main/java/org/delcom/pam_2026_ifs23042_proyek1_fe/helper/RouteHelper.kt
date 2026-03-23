package org.delcom.pam_2026_ifs23042_proyek1_fe.helper

sealed class RouteHelper(val route: String) {
    // Auth
    object Login : RouteHelper("login")
    object Register : RouteHelper("register")

    // Main
    object Home : RouteHelper("home")
    object WisataList : RouteHelper("wisata_list")
    object WisataDetail : RouteHelper("wisata_detail/{wisataId}") {
        fun createRoute(wisataId: String) = "wisata_detail/$wisataId"
    }
    object WisataAdd : RouteHelper("wisata_add")
    object WisataEdit : RouteHelper("wisata_edit/{wisataId}") {
        fun createRoute(wisataId: String) = "wisata_edit/$wisataId"
    }
    object Profile : RouteHelper("profile")
}