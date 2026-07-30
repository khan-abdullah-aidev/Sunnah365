package com.sunnah365.learn

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sunnah365.learn.data.ContentRepository
import com.sunnah365.learn.data.ProgressStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val progressStore = ProgressStore(application)
    val content = ContentRepository.get(application)

    val progress: StateFlow<ProgressStore.State> = progressStore.state.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = ProgressStore.State(
            highestCompletedDay = 0,
            lastCompletionEpochDay = null,
            languageCode = "en",
            hasSeenWelcome = false,
        ),
    )

    fun todayEpochDay(): Long = ProgressStore.todayEpochDay()

    fun markDayCompleted(day: Int) {
        viewModelScope.launch { progressStore.markDayCompleted(day) }
    }

    fun toggleLanguage() {
        val next = if (progress.value.languageCode == "hi") "en" else "hi"
        viewModelScope.launch { progressStore.setLanguage(next) }
    }

    fun setHasSeenWelcome() {
        viewModelScope.launch { progressStore.setHasSeenWelcome() }
    }
}
