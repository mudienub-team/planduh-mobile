package com.hehe.planduh.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hehe.planduh.PlanduhApplication
import com.hehe.planduh.ui.screens.schedule.ScheduleViewModel
import com.hehe.planduh.ui.screens.schedule.add.AddScheduleViewModel

/** Builds ViewModels that need repositories, using the manual DI in [PlanduhApplication]. */
object PlanduhViewModelFactory {
    val Instance: ViewModelProvider.Factory = viewModelFactory {
        initializer { ScheduleViewModel(app().subjectRepository, app().scheduleRepository) }
        initializer { AddScheduleViewModel(app().subjectRepository, app().scheduleRepository) }
    }
}

private fun CreationExtras.app(): PlanduhApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PlanduhApplication
