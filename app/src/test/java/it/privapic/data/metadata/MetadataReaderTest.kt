package it.privapic.data.metadata

import com.google.common.truth.Truth.assertThat
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.util.zip.CRC32
import org.junit.Test

/**
 * PNG path is pure JVM. The EXIF path depends on androidx ExifInterface and is covered
 * by instrumented tests (see androidTest/CleanFlowTest).
 */
class MetadataReaderTest {

    private val reader = MetadataReader()

    private fun chunk(type: String, data: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        val d = DataOutputStream(out)
        val t = type.toByteArray(Charsets.US_ASCII)
        d.writeInt(data.size); d.write(t); d.write(data)
        d.writeInt(CRC32().apply { update(t); update(data) }.value.toInt())
        return out.toByteArray()
    }

    @Test
    fun readsPngTextChunksAsRawTags() {
        val png = PngChunkScanner.SIGNATURE +
            chunk("IHDR", ByteArray(13)) +
            chunk("tEXt", "Comment\u0000taken at home".toByteArray()) +
            chunk("eXIf", byteArrayOf(1, 2)) +
            chunk("IEND", ByteArray(0))

        val meta = reader.read(png.inputStream(), "image/png")

        assertThat(meta.rawTags.keys).containsExactly("tEXt:Comment", "eXIf")
        assertThat(meta.gps).isNull()
    }

    @Test
    fun cleanPngHasNoTags() {
        val png = PngChunkScanner.SIGNATURE + chunk("IHDR", ByteArray(13)) + chunk("IEND", ByteArray(0))
        val meta = reader.read(png.inputStream(), "image/png")
        assertThat(meta.rawTags).isEmpty()
        assertThat(meta.hasSensitiveData).isFalse()
    }
}
