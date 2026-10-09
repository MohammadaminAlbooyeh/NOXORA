package it.privapic.domain.usecase

import it.privapic.domain.model.MediaItem
import it.privapic.domain.model.Metadata
import it.privapic.domain.repository.MediaRepository
import javax.inject.Inject

class ReadMetadataUseCase @Inject constructor(
    private val repository: MediaRepository,
) {
    suspend operator fun invoke(item: MediaItem): Metadata = repository.readMetadata(item)
}
