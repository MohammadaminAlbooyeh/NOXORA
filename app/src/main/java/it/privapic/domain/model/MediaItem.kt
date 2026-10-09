package it.privapic.domain.model

data class MediaItem(
    val uri: String,
    val mimeType: String,
    val sizeBytes: Long,
    val displayName: String,
) {
    val isVideo: Boolean get() = mimeType.startsWith("video/")
}
