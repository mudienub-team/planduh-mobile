package com.hehe.planduh.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hehe.planduh.PlanduhApplication
import com.hehe.planduh.ui.navigation.PlanduhRoutes
import com.hehe.planduh.ui.screens.account.AccountViewModel
import com.hehe.planduh.ui.screens.auth.AuthViewModel
import com.hehe.planduh.ui.screens.calendar.CalendarViewModel
import com.hehe.planduh.ui.screens.home.HomeViewModel
import com.hehe.planduh.ui.screens.notes.NotesViewModel
import com.hehe.planduh.ui.screens.notes.form.FormNoteViewModel
import com.hehe.planduh.ui.screens.notifications.NotificationsViewModel
import com.hehe.planduh.ui.screens.profile.ProfileViewModel
import com.hehe.planduh.ui.screens.schedule.ScheduleViewModel
import com.hehe.planduh.ui.screens.schedule.form.FormScheduleViewModel
import com.hehe.planduh.ui.screens.settings.SettingsViewModel
import com.hehe.planduh.ui.screens.tasks.TasksViewModel
import com.hehe.planduh.ui.screens.tasks.form.FormTaskViewModel

/** Builds ViewModels that need repositories, using the manual DI in [PlanduhApplication]. */
object PlanduhViewModelFactory {
    val Instance: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            HomeViewModel(
                userRepository = app().userRepository,
                periodRepository = app().periodRepository,
                subjectRepository = app().subjectRepository,
                scheduleRepository = app().scheduleRepository,
                taskRepository = app().taskRepository,
                reminderLogRepository = app().reminderLogRepository,
                userId = app().currentUserId(),
            )
        }
        initializer {
            NotificationsViewModel(
                taskRepository = app().taskRepository,
                subjectRepository = app().subjectRepository,
                scheduleRepository = app().scheduleRepository,
                reminderLogRepository = app().reminderLogRepository,
                userId = app().currentUserId(),
            )
        }
        initializer { AuthViewModel(app().userRepository, app().sessionRepository) }
        initializer {
            ScheduleViewModel(
                app().subjectRepository, app().scheduleRepository, app().settingsRepository,
                userId = app().currentUserId(),
            )
        }
        initializer {
            // The edit route carries the schedule id; the add route has none (null = new schedule).
            val handle = createSavedStateHandle()
            FormScheduleViewModel(
                subjectRepository = app().subjectRepository,
                scheduleRepository = app().scheduleRepository,
                periodRepository = app().periodRepository,
                settingsRepository = app().settingsRepository,
                scheduleId = handle.get<Int>(PlanduhRoutes.ScheduleIdArg),
                userId = app().currentUserId(),
            )
        }
        initializer { TasksViewModel(app().taskRepository, app().subjectRepository, userId = app().currentUserId()) }
        initializer {
            // The edit route carries the task id; the add route has none (null = new task).
            val handle = createSavedStateHandle()
            FormTaskViewModel(
                taskRepository = app().taskRepository,
                subjectRepository = app().subjectRepository,
                settingsRepository = app().settingsRepository,
                taskId = handle.get<Int>(PlanduhRoutes.TaskIdArg),
                userId = app().currentUserId(),
            )
        }
        initializer { NotesViewModel(app().noteRepository, app().subjectRepository, userId = app().currentUserId()) }
        initializer {
            // The edit route carries the note id; the add route has none (null = new note).
            val handle = createSavedStateHandle()
            FormNoteViewModel(
                noteRepository = app().noteRepository,
                subjectRepository = app().subjectRepository,
                noteId = handle.get<Int>(PlanduhRoutes.NoteIdArg),
                userId = app().currentUserId(),
            )
        }
        initializer {
            ProfileViewModel(
                userRepository = app().userRepository,
                periodRepository = app().periodRepository,
                subjectRepository = app().subjectRepository,
                scheduleRepository = app().scheduleRepository,
                taskRepository = app().taskRepository,
                settingsRepository = app().settingsRepository,
                backupService = app().backupService,
                sessionRepository = app().sessionRepository,
                userId = app().currentUserId(),
            )
        }
        initializer { SettingsViewModel(app().settingsRepository) }
        initializer { AccountViewModel(app().userRepository, userId = app().currentUserId()) }
        initializer {
            CalendarViewModel(
                subjectRepository = app().subjectRepository,
                scheduleRepository = app().scheduleRepository,
                taskRepository = app().taskRepository,
                userId = app().currentUserId(),
            )
        }
    }
}

private fun CreationExtras.app(): PlanduhApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PlanduhApplication
