package it.privapic.data.metadata

import it.privapic.domain.model.CleanOptions
import java.io.InputStream
import java.io.OutputStream

/** Format-specific metadata stripper. Implementations must be streaming and pure (no Android UI). */
interface MetadataCleaner {
    fun supports(mimeType: String): Boolean
    fun clean(input: InputStream, output: OutputStream, options: CleanOptions)
}
