package it.privapic.data.media

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import it.privapic.data.metadata.ExifRewriter
import it.privapic.data.metadata.MetadataCleaner
import it.privapic.data.metadata.MetadataReader
import it.privapic.domain.model.CleanOptions
import it.privapic.domain.model.MediaItem
import it.privapic.domain.model.Metadata
import it.privapic.domain.repository.MediaRepository
import it.privapic.util.displayName
import it.privapic.util.sizeBytes
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MediaRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val reader: MetadataReader,
    private val cleaners: Set<@JvmSuppressWildcards MetadataCleaner>,
    private val exifRewriter: ExifRewriter,
    private val saver: MediaStoreSaver,
) : MediaRepository {

    private val resolver get() = context.contentResolver

    override suspend fun resolve(uri: String): MediaItem = withContext(Dispatchers.IO) {
        val u = Uri.parse(uri)
        MediaItem(
            uri = uri,
            mimeType = resolver.getType(u) ?: guessMime(u),
            sizeBytes = u.sizeBytes(context),
            displayName = u.displayName(context),
        )
    }

    override suspend fun readMetadata(item: MediaItem): Metadata = withContext(Dispatchers.IO) {
        resolver.openInputStream(Uri.parse(item.uri))?.use { reader.read(it, item.mimeType) } ?: Metadata.EMPTY
    }

    override suspend fun clean(item: MediaItem, options: CleanOptions, saveToGallery: Boolean): String =
        withContext(Dispatchers.IO) {
            val cleaner = cleaners.firstOrNull { it.supports(item.mimeType) }
                ?: throw UnsupportedOperationException("Unsupported type: ${item.mimeType}")
            val outMime = cleaner.outputMimeType(item.mimeType)
            val outDir = File(context.cacheDir, "cleaned").apply { mkdirs() }
            val outFile = File(outDir, outputName(item.displayName, outMime))

            // Pass 1: streaming strip of every metadata block.
            resolver.openInputStream(Uri.parse(item.uri))!!.use { input ->
                outFile.outputStream().use { output -> cleaner.clean(input, output, options) }
            }
            // Pass 2: restore orientation and any tag groups the user chose to keep.
            if (exifRewriter.supports(outMime)) {
                resolver.openInputStream(Uri.parse(item.uri))!!.use { src ->
                    exifRewriter.rewrite(src, outFile, outMime, options)
                }
            }

            if (saveToGallery) saver.save(outFile, outMime).toString()
            else Uri.fromFile(outFile).toString()
        }

    private fun outputName(original: String, mime: String): String {
        val base = original.substringBeforeLast('.')
        val ext = when (mime) {
            "image/jpeg", "image/jpg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            "video/mp4" -> "mp4"
            else -> original.substringAfterLast('.', "bin")
        }
        return "${base}_clean_${System.currentTimeMillis()}.$ext"
    }

    private fun guessMime(uri: Uri): String = when (uri.toString().substringAfterLast('.').lowercase()) {
        "jpg", "jpeg" -> "image/jpeg"
        "png" -> "image/png"
        "webp" -> "image/webp"
        "heic", "heif" -> "image/heic"
        "mp4" -> "video/mp4"
        else -> "application/octet-stream"
    }
}
