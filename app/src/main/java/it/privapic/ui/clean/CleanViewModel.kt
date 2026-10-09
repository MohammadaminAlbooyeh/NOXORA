package it.privapic.ui.clean

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import it.privapic.data.prefs.SettingsStore
import it.privapic.domain.model.CleanResult
import it.privapic.domain.repository.MediaRepository
import it.privapic.domain.usecase.CleanBatchUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class CleanUiState(
    val total: Int = 0,
    val done: Int = 0,
    val results: List<CleanResult> = emptyList(),
    val finished: Boolean = false,
) {
    val outputUris: List<Uri> get() = results.filterIsInstance<CleanResult.Success>().map { Uri.parse(it.outputUri) }
}

@HiltViewModel
class CleanViewModel @Inject constructor(
    private val repository: MediaRepository,
    private val cleanBatch: CleanBatchUseCase,
    private val settings: SettingsStore,
) : ViewModel() {

    private val _state = MutableStateFlow(CleanUiState())
    val state: StateFlow<CleanUiState> = _state

    fun start(uris: List<Uri>) {
        if (_state.value.total > 0) return
        _state.value = CleanUiState(total = uris.size)
        viewModelScope.launch {
            val prefs = settings.settings.first()
            val items = uris.map { repository.resolve(it.toString()) }
            cleanBatch(items, prefs.cleanOptions, prefs.saveToGallery).collect { p ->
                _state.value = _state.value.copy(done = p.index, results = _state.value.results + p.result)
            }
            _state.value = _state.value.copy(finished = true)
        }
    }
}
