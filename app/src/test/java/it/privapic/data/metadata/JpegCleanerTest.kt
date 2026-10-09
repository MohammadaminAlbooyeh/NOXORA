package it.privapic.data.metadata

import com.google.common.truth.Truth.assertThat
import it.privapic.domain.model.CleanOptions
import java.io.ByteArrayOutputStream
import org.junit.Test

class JpegCleanerTest {

    private val cleaner = JpegCleaner()

    /** Builds a minimal JPEG: SOI, optional APP segments, SOS + fake scan, EOI. */
    private fun jpeg(vararg segments: Pair<Int, ByteArray>): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(0xFF); out.write(0xD8)
        segments.forEach { (marker, payload) ->
            val len = payload.size + 2
            out.write(0xFF); out.write(marker); out.write(len shr 8); out.write(len and 0xFF); out.write(payload)
        }
        out.write(0xFF); out.write(0xDA); out.write(0); out.write(2) // SOS, len 2
        out.write(byteArrayOf(1, 2, 3))
        out.write(0xFF); out.write(0xD9)
        return out.toByteArray()
    }

    private fun clean(input: ByteArray, options: CleanOptions = CleanOptions.DEFAULT): ByteArray =
        ByteArrayOutputStream().also { cleaner.clean(input.inputStream(), it, options) }.toByteArray()

    private fun ByteArray.hasMarker(marker: Int): Boolean =
        indices.any { i -> i + 1 < size && this[i] == 0xFF.toByte() && this[i + 1] == marker.toByte() }

    @Test
    fun stripsApp1Exif() {
        val input = jpeg(0xE1 to "Exif\u0000\u0000secret".toByteArray())
        val output = clean(input)
        assertThat(output.hasMarker(0xE1)).isFalse()
        assertThat(output.hasMarker(0xDA)).isTrue()
        assertThat(output.hasMarker(0xD9)).isTrue()
    }

    @Test
    fun keepsApp0Jfif() {
        val input = jpeg(0xE0 to "JFIF\u0000".toByteArray())
        assertThat(clean(input).hasMarker(0xE0)).isTrue()
    }

    @Test
    fun keepsIccWhenRequested() {
        val icc = "ICC_PROFILE\u0000".toByteArray() + byteArrayOf(1, 1, 9, 9)
        val input = jpeg(0xE2 to icc)
        assertThat(clean(input, CleanOptions(keepIccProfile = true)).hasMarker(0xE2)).isTrue()
        assertThat(clean(input, CleanOptions(keepIccProfile = false)).hasMarker(0xE2)).isFalse()
        assertThat(clean(input, CleanOptions.EVERYTHING).hasMarker(0xE2)).isFalse()
    }

    @Test
    fun dropsCommentSegment() {
        val input = jpeg(0xFE to "made by phone".toByteArray())
        assertThat(clean(input).hasMarker(0xFE)).isFalse()
    }

    @Test
    fun rejectsNonJpeg() {
        val result = runCatching { clean(byteArrayOf(0x00, 0x01)) }
        assertThat(result.isFailure).isTrue()
    }
}
