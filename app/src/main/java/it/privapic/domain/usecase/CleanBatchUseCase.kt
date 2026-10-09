package it.privapic.domain.usecase

import it.privapic.domain.model.CleanOptions
import it.privapic.domain.model.CleanResult
import it.privapic.domain.model.MediaItem
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class CleanBatchUseCase @Inject constructor(
    private val cleanMetadata: CleanMetadataUseCase,
) {
    data class Progress(val index: Int, val total: Int, val result: CleanResult)

    operator fun invoke(
        items: List<MediaItem>,
        options: CleanOptions = CleanOptions.DEFAULT,
        saveToGallery: Boolean = false,
    ): Flow<Progress> = flow {
        items.forEachIndexed { i, item ->
            emit(Progress(i + 1, items.size, cleanMetadata(item, options, saveToGallery)))
        }
    }
}
