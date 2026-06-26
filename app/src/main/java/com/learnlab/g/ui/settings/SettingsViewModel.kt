package com.learnlab.g.ui.settings

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.learnlab.g.data.ThemeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

data class AppSettings(
    val lastBenchMode: Boolean     = false,
    val highContrast: Boolean      = false,
    val reducedAnimations: Boolean = false,
    val teacherPrompts: Boolean    = true,
    val autoReveal: Boolean        = false,
    val labLabels: Boolean         = true,
    val sound: Boolean             = false,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val themeRepository: ThemeRepository
) : ViewModel() {

    /** Observed by both SettingsScreen and MainActivity (shared singleton). */
    val isDark: StateFlow<Boolean> = themeRepository.isDark

    var settings by mutableStateOf(AppSettings())
        private set

    fun toggleDarkTheme()         { themeRepository.toggle() }
    fun toggleLastBenchMode()     { settings = settings.copy(lastBenchMode     = !settings.lastBenchMode) }
    fun toggleHighContrast()      { settings = settings.copy(highContrast      = !settings.highContrast) }
    fun toggleReducedAnimations() { settings = settings.copy(reducedAnimations = !settings.reducedAnimations) }
    fun toggleTeacherPrompts()    { settings = settings.copy(teacherPrompts    = !settings.teacherPrompts) }
    fun toggleAutoReveal()        { settings = settings.copy(autoReveal        = !settings.autoReveal) }
    fun toggleLabLabels()         { settings = settings.copy(labLabels         = !settings.labLabels) }
    fun toggleSound()             { settings = settings.copy(sound             = !settings.sound) }
}
