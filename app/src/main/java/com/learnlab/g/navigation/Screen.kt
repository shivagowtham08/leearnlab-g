package com.learnlab.g.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")

    data object Subject : Screen("subject/{classId}") {
        fun go(classId: String) = "subject/$classId"
    }

    data object Chapters : Screen("chapters/{classId}/{subjectId}") {
        fun go(classId: String, subjectId: String) = "chapters/$classId/$subjectId"
    }

    data object Lesson : Screen("lesson/{classId}/{subjectId}/{chapterId}") {
        fun go(classId: String, subjectId: String, chapterId: String) =
            "lesson/$classId/$subjectId/$chapterId"
    }

    data object VirtualLab : Screen("lab/{labId}") {
        fun go(labId: String) = "lab/$labId"
    }

    data object Settings : Screen("settings")
}
