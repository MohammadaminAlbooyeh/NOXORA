package it.privapic.domain.usecase

import it.privapic.domain.model.CleanOptions
import it.privapic.domain.model.CleanResult
import it.privapic.domain.model.MediaItem
import it.privapic.domain.repository.MediaRepository
import javax.inject.Inject

class CleanMetadataUseCase @Inject constructor(
    private val repository: MediaRepository,
) {
    suspend operator fun invoke(
        item: MediaItem,
        options: CleanOptions = CleanOptions.DEFAULT,
        saveToGallery: Boolean = false,
    ): CleanResult = runCatching {
        val before = repository.readMetadata(item)
        val outputUri = repository.clean(item, options, saveToGallery)
        val output = repository.resolve(outputUri)
        val after = repository.readMetadata(output)
        CleanResult.Success(
            source = item,
            outputUri = outputUri,
            before = before,
            after = after,
            bytesSaved = item.sizeBytes - output.sizeBytes,
        )
    }.getOrElse { CleanResult.Failure(item, it) }
}
