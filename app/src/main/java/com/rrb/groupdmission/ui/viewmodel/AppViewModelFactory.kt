package com.rrb.groupdmission.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.rrb.groupdmission.AppContainer

class AppViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(container.repository, container.preferencesRepository) as T
            modelClass.isAssignableFrom(StudyViewModel::class.java) ->
                StudyViewModel(container.repository, container.preferencesRepository) as T
            modelClass.isAssignableFrom(PracticeViewModel::class.java) ->
                PracticeViewModel(container.repository) as T
            modelClass.isAssignableFrom(RevisionViewModel::class.java) ->
                RevisionViewModel(container.repository) as T
            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                ProfileViewModel(container.repository, container.preferencesRepository, container.geminiClient) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
