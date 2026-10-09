package it.privapic.data.metadata

import it.privapic.domain.model.CleanOptions
import java.io.InputStream
import java.io.OutputStream

/** Format-specific metadata stripper. Implementations must be streaming and pure (no Android UI). */
interface MetadataCleaner {
    fun supports(mimeType: String): Boolean

    /** Mime type of the produced file. Differs from input only when re-encoding (HEIC -> JPEG). */
    fun outputMimeType(inputMimeType: String): String = inputMimeType

    /**
     * Strips every metadata block the format allows. Selective options (keep date but drop GPS)
     * are applied afterwards by [ExifRewriter] on the output file.
     */
    fun clean(input: InputStream, output: OutputStream, options: CleanOptions)
}
