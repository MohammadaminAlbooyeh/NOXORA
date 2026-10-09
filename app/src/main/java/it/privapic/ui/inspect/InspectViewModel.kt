package it.privapic.ui.inspect

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import it.privapic.domain.model.MediaItem
import it.privapic.domain.model.Metadata
import it.privapic.domain.repository.MediaRepository
import it.privapic.domain.usecase.ReadMetadataUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class InspectItem(val item: MediaItem, val metadata: Metadata)

@HiltViewModel
class InspectViewModel @Inject constructor(
    private val repository: MediaRepository,
    private val readMetadata: ReadMetadataUseCase,
) : ViewModel() {

    private val _items = MutableStateFlow<List<InspectItem>>(emptyList())
    val items: StateFlow<List<InspectItem>> = _items

    fun load(uris: List<Uri>) {
        if (_items.value.isNotEmpty()) return
        viewModelScope.launch {
            _items.value = uris.map { uri ->
                val item = repository.resolve(uri.toString())
                InspectItem(item, readMetadata(item))
            }
        }
    }
}
