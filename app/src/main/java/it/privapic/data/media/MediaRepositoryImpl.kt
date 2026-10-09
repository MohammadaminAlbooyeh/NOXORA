package it.privapic.data.media

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import dagger.hilt.android.qualifiers.ApplicationContext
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
    private val saver: MediaStoreSaver,
) : MediaRepository {

    private val resolver get() = context.contentResolver

    override suspend fun resolve(uri: String): MediaItem = withContext(Dispatchers.IO) {
        val u = Uri.parse(uri)
        MediaItem(
            uri = uri,
            mimeType = resolver.getType(u) ?: "application/octet-stream",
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
            val outDir = File(context.cacheDir, "cleaned").apply { mkdirs() }
            val outFile = File(outDir, "clean_${System.currentTimeMillis()}_${item.displayName}")
            resolver.openInputStream(Uri.parse(item.uri))!!.use { input ->
                outFile.outputStream().use { output -> cleaner.clean(input, output, options) }
            }
            if (saveToGallery) saver.save(outFile, item.mimeType).toString()
            else Uri.fromFile(outFile).toString()
        }
}
