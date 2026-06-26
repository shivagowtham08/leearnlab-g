package com.learnlab.g.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * App-wide theme preference.  Defaults to dark mode.
 * Injected as a Hilt singleton so MainActivity and SettingsViewModel
 * share the same instance without any cross-screen ViewModel hacks.
 */
@Singleton
class ThemeRepository @Inject constructor() {
    private val _isDark = MutableStateFlow(true)
    val isDark: StateFlow<Boolean> = _isDark.asStateFlow()

    fun toggle() { _isDark.value = !_isDark.value }
}
