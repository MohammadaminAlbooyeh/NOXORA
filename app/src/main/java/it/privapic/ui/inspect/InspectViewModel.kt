package it.privapic.ui.inspect

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import it.privapic.data.prefs.SettingsStore
import it.privapic.domain.model.CleanOptions
import it.privapic.domain.model.Limits
import it.privapic.domain.model.MediaItem
import it.privapic.domain.model.Metadata
import it.privapic.domain.repository.MediaRepository
import it.privapic.domain.usecase.ReadMetadataUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InspectItem(val item: MediaItem, val before: Metadata, val after: Metadata)

data class InspectUiState(
    val items: List<InspectItem> = emptyList(),
    val options: CleanOptions = CleanOptions.DEFAULT,
    val loading: Boolean = true,
    /** Non-null when the free tier truncated the selection; value = how many were dropped. */
    val droppedByFreeLimit: Int? = null,
    val isPro: Boolean = false,
)

@HiltViewModel
class InspectViewModel @Inject constructor(
    private val repository: MediaRepository,
    private val readMetadata: ReadMetadataUseCase,
    private val settings: SettingsStore,
) : ViewModel() {

    private val _state = MutableStateFlow(InspectUiState())
    val state: StateFlow<InspectUiState> = _state

    /** URIs that survive the free-tier cap; the Clean screen must use these, not the raw input. */
    val acceptedUris: List<Uri> get() = _state.value.items.map { Uri.parse(it.item.uri) }

    fun load(uris: List<Uri>) {
        if (_state.value.items.isNotEmpty()) return
        viewModelScope.launch {
            val prefs = settings.settings.first()
            val cap = if (prefs.isPro) Limits.PRO_MAX_ITEMS else Limits.FREE_MAX_ITEMS
            val accepted = uris.take(cap)
            val items = accepted.map { uri ->
                val item = repository.resolve(uri.toString())
                val before = readMetadata(item)
                InspectItem(item, before, prefs.cleanOptions.apply(before))
            }
            _state.value = InspectUiState(
                items = items,
                options = prefs.cleanOptions,
                loading = false,
                droppedByFreeLimit = (uris.size - accepted.size).takeIf { it > 0 },
                isPro = prefs.isPro,
            )
        }
    }

    fun dismissLimitDialog() = _state.update { it.copy(droppedByFreeLimit = null) }
}
