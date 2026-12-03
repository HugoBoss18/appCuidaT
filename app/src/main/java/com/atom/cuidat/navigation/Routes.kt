package com.atom.cuidat.navigation

sealed class Routes(val route: String) {
    data object Onboarding : Routes("onboarding")
    data object Home : Routes("home")
    data object Records : Routes("records")
    data object Detail : Routes("detail/{id}") {
        const val ARG_ID = "id"
        fun createRoute(id: Long): String = "detail/$id"
    }
    data object Add : Routes("add")
}
