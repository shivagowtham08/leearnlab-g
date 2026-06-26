package com.learnlab.g.ui.chapters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnlab.g.domain.model.Chapter
import com.learnlab.g.domain.usecase.GetChaptersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class ChaptersUiState(
    val chapters: List<Chapter> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class ChaptersViewModel @Inject constructor(
    private val getChapters: GetChaptersUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ChaptersUiState())
    val state: StateFlow<ChaptersUiState> = _state.asStateFlow()

    private var loadedKey: String? = null

    fun load(classId: String, subjectId: String) {
        val key = "$classId/$subjectId"
        if (loadedKey == key && _state.value.chapters.isNotEmpty()) return
        loadedKey = key

        _state.value = ChaptersUiState(isLoading = true)
        viewModelScope.launch {
            // Asset read + JSON parse off the main thread so the list never blocks the UI.
            val chapters = withContext(Dispatchers.IO) { getChapters(classId, subjectId) }
            if (loadedKey != key) return@launch
            _state.value = ChaptersUiState(chapters = chapters, isLoading = false)
        }
    }
}
