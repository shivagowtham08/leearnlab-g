package com.learnlab.g.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.learnlab.g.ui.chapters.ChaptersScreen
import com.learnlab.g.ui.home.HomeScreen
import com.learnlab.g.ui.lab.VirtualLabScreen
import com.learnlab.g.ui.lesson.LessonScreen
import com.learnlab.g.ui.settings.SettingsScreen
import com.learnlab.g.ui.subject.SubjectScreen

@Composable
fun AppNavGraph() {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Screen.Home.route) {

        // ── Home: pick a class (6–10) ────────────────────────────────────────
        composable(Screen.Home.route) {
            HomeScreen(
                onClassSelected = { classId ->
                    nav.navigate(Screen.Subject.go(classId))
                },
                onSettingsClick = { nav.navigate(Screen.Settings.route) }
            )
        }

        // ── Subject: pick Science or Maths for the selected class ────────────
        composable(
            Screen.Subject.route,
            arguments = listOf(navArgument("classId") { type = NavType.StringType })
        ) { back ->
            val classId = back.arguments?.getString("classId").orEmpty()
            SubjectScreen(
                classId           = classId,
                onSubjectSelected = { subjectId ->
                    nav.navigate(Screen.Chapters.go(classId, subjectId))
                },
                onBack     = { nav.popBackStack() },
                onSettings = { nav.navigate(Screen.Settings.route) }
            )
        }

        // ── Chapters ─────────────────────────────────────────────────────────
        composable(
            Screen.Chapters.route,
            arguments = listOf(
                navArgument("classId")   { type = NavType.StringType },
                navArgument("subjectId") { type = NavType.StringType }
            )
        ) { back ->
            ChaptersScreen(
                classId   = back.arguments?.getString("classId").orEmpty(),
                subjectId = back.arguments?.getString("subjectId").orEmpty(),
                onChapterSelected = { c, s, ch ->
                    nav.navigate(Screen.Lesson.go(c, s, ch))
                },
                onBack = { nav.popBackStack() }
            )
        }

        // ── Lesson ───────────────────────────────────────────────────────────
        composable(
            Screen.Lesson.route,
            arguments = listOf(
                navArgument("classId")   { type = NavType.StringType },
                navArgument("subjectId") { type = NavType.StringType },
                navArgument("chapterId") { type = NavType.StringType }
            )
        ) { back ->
            LessonScreen(
                classId   = back.arguments?.getString("classId").orEmpty(),
                subjectId = back.arguments?.getString("subjectId").orEmpty(),
                chapterId = back.arguments?.getString("chapterId").orEmpty(),
                onHome = {
                    nav.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onBack     = { nav.popBackStack() },
                onSettings = { nav.navigate(Screen.Settings.route) },
                onStartLab = { labId -> nav.navigate(Screen.VirtualLab.go(labId)) }
            )
        }

        // ── Virtual Lab ──────────────────────────────────────────────────────
        composable(
            Screen.VirtualLab.route,
            arguments = listOf(navArgument("labId") { type = NavType.StringType })
        ) { back ->
            VirtualLabScreen(
                labId  = back.arguments?.getString("labId").orEmpty(),
                onBack = { nav.popBackStack() }
            )
        }

        // ── Settings ─────────────────────────────────────────────────────────
        composable(Screen.Settings.route) {
            SettingsScreen(onBack = { nav.popBackStack() })
        }
    }
}
