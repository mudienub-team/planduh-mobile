package com.hehe.planduh.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.hehe.planduh.ui.screens.calendar.CalendarRoute
import com.hehe.planduh.ui.screens.home.HomeRoute
import com.hehe.planduh.ui.screens.notes.NotesRoute
import com.hehe.planduh.ui.screens.notes.form.FormNoteRoute
import com.hehe.planduh.ui.screens.profile.PeriodsRoute
import com.hehe.planduh.ui.screens.profile.ProfileRoute
import com.hehe.planduh.ui.screens.schedule.ScheduleRoute
import com.hehe.planduh.ui.screens.schedule.form.FormScheduleRoute
import com.hehe.planduh.ui.screens.tasks.TasksRoute
import com.hehe.planduh.ui.screens.tasks.form.FormTaskRoute

@Composable
fun PlanduhNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = PlanduhTab.Home.route,
        modifier = modifier,
    ) {
        composable(PlanduhTab.Home.route) { HomeRoute() }
        composable(PlanduhTab.Schedule.route) { ScheduleRoute() }
        composable(PlanduhRoutes.AddSchedule) { FormScheduleRoute() }
        composable(
            route = PlanduhRoutes.EditSchedule,
            arguments = listOf(navArgument(PlanduhRoutes.ScheduleIdArg) { type = NavType.IntType }),
        ) { FormScheduleRoute() }
        composable(PlanduhTab.Tasks.route) { TasksRoute() }
        composable(PlanduhRoutes.AddTask) { FormTaskRoute() }
        composable(
            route = PlanduhRoutes.EditTask,
            arguments = listOf(navArgument(PlanduhRoutes.TaskIdArg) { type = NavType.IntType }),
        ) { FormTaskRoute() }
        composable(PlanduhTab.Notes.route) { NotesRoute() }
        composable(PlanduhRoutes.AddNote) { FormNoteRoute() }
        composable(
            route = PlanduhRoutes.EditNote,
            arguments = listOf(navArgument(PlanduhRoutes.NoteIdArg) { type = NavType.IntType }),
        ) { FormNoteRoute() }
        composable(PlanduhTab.Profile.route) { ProfileRoute() }
        composable(PlanduhRoutes.Calendar) { CalendarRoute() }
        composable(PlanduhRoutes.Periods) { PeriodsRoute() }
    }
}
