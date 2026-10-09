package it.privapic.data.metadata

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import androidx.annotation.RequiresApi
import dagger.hilt.android.qualifiers.ApplicationContext
import it.privapic.domain.model.CleanOptions
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

/**
 * HEIC/HEIF has no simple chunk layout, so we decode via [ImageDecoder]
 * and re-encode to JPEG (lossless-ish at quality 95). Output mime becomes image/jpeg.
 */
class HeicCleaner @Inject constructor(
    @ApplicationContext private val context: Context,
) : MetadataCleaner {

    override fun supports(mimeType: String) = mimeType == "image/heic" || mimeType == "image/heif"

    override fun outputMimeType(inputMimeType: String) = "image/jpeg"

    @RequiresApi(Build.VERSION_CODES.P)
    override fun clean(input: InputStream, output: OutputStream, options: CleanOptions) {
        val tmp = File.createTempFile("heic", null, context.cacheDir)
        try {
            tmp.outputStream().use { input.copyTo(it) }
            val source = ImageDecoder.createSource(tmp)
            val bitmap = ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, output)
            output.flush()
        } finally {
            tmp.delete()
        }
    }
}
