package com.example.nutrilens.ui.navigation

object Routes {
    const val ONBOARDING = "onboarding"
    const val PROFILE_SETUP = "profile_setup"
    const val AUTH = "auth"
    const val MAIN_TABS = "main_tabs"
    const val HOME = "home"
    const val PROGRESS = "progress"
    const val SCAN = "scan"
    const val LOG = "log"
    const val PROFILE = "profile"

    val bottomBarRoutes = setOf(MAIN_TABS, HOME, PROGRESS, LOG, PROFILE)
}
