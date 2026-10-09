package it.privapic.data.metadata

import it.privapic.domain.model.CleanOptions
import java.io.BufferedOutputStream
import java.io.DataOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.CRC32
import javax.inject.Inject

/** Re-writes a PNG without tEXt / iTXt / zTXt / eXIf / tIME chunks. */
class PngCleaner @Inject constructor() : MetadataCleaner {

    override fun supports(mimeType: String) = mimeType == "image/png"

    override fun clean(input: InputStream, output: OutputStream, options: CleanOptions) {
        val out = DataOutputStream(BufferedOutputStream(output))
        out.write(PngChunkScanner.SIGNATURE)
        PngChunkScanner.forEach(input) { type, data ->
            if (type in DROP || (options.removeAll && type == "iCCP") ||
                (!options.keepIccProfile && type == "iCCP")
            ) return@forEach
            writeChunk(out, type, data)
        }
        out.flush()
    }

    private fun writeChunk(out: DataOutputStream, type: String, data: ByteArray) {
        val typeBytes = type.toByteArray(Charsets.US_ASCII)
        out.writeInt(data.size)
        out.write(typeBytes)
        out.write(data)
        val crc = CRC32().apply { update(typeBytes); update(data) }
        out.writeInt(crc.value.toInt())
    }

    private companion object {
        val DROP = setOf("tEXt", "iTXt", "zTXt", "eXIf", "tIME")
    }
}
