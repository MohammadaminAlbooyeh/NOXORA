package it.privapic.domain.model

sealed interface CleanResult {
    data class Success(
        val source: MediaItem,
        val outputUri: String,
        val before: Metadata,
        val after: Metadata,
        val bytesSaved: Long,
    ) : CleanResult

    data class Failure(val source: MediaItem, val error: Throwable) : CleanResult
}
