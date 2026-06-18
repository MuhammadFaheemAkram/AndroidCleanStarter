package com.example.androidcleanstarter.core.navigation

/** Central route definitions keep navigation strings out of feature UI code. */
sealed interface AppRoute {
    val route: String

    data object Tasks : AppRoute {
        override val route = "tasks"
    }

    data object AddTask : AppRoute {
        override val route = "add_task"
    }

    data object Settings : AppRoute {
        override val route = "settings"
    }
}
