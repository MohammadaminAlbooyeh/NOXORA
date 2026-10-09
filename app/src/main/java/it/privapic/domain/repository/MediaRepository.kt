package it.privapic.domain.repository

import it.privapic.domain.model.CleanOptions
import it.privapic.domain.model.MediaItem
import it.privapic.domain.model.Metadata

interface MediaRepository {
    suspend fun resolve(uri: String): MediaItem
    suspend fun readMetadata(item: MediaItem): Metadata
    /** Writes a cleaned copy and returns its URI (cache or MediaStore depending on [saveToGallery]). */
    suspend fun clean(item: MediaItem, options: CleanOptions, saveToGallery: Boolean): String
}
