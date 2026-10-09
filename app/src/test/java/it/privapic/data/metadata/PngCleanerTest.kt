package it.privapic.data.metadata

import com.google.common.truth.Truth.assertThat
import it.privapic.domain.model.CleanOptions
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.util.zip.CRC32
import org.junit.Test

class PngCleanerTest {

    private val cleaner = PngCleaner()

    private fun chunk(type: String, data: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        val d = DataOutputStream(out)
        val t = type.toByteArray(Charsets.US_ASCII)
        d.writeInt(data.size); d.write(t); d.write(data)
        d.writeInt(CRC32().apply { update(t); update(data) }.value.toInt())
        return out.toByteArray()
    }

    private fun png(vararg chunks: ByteArray): ByteArray =
        PngChunkScanner.SIGNATURE + chunks.fold(ByteArray(0)) { acc, c -> acc + c }

    private fun types(bytes: ByteArray): List<String> {
        val list = mutableListOf<String>()
        PngChunkScanner.forEach(bytes.inputStream()) { type, _ -> list += type }
        return list
    }

    private fun clean(input: ByteArray, options: CleanOptions = CleanOptions.DEFAULT): ByteArray =
        ByteArrayOutputStream().also { cleaner.clean(input.inputStream(), it, options) }.toByteArray()

    @Test
    fun dropsTextAndExifChunks() {
        val input = png(
            chunk("IHDR", ByteArray(13)),
            chunk("tEXt", "Author\u0000me".toByteArray()),
            chunk("iTXt", "XML:com.adobe.xmp\u0000".toByteArray()),
            chunk("eXIf", byteArrayOf(1, 2, 3)),
            chunk("IDAT", byteArrayOf(0)),
            chunk("IEND", ByteArray(0)),
        )
        assertThat(types(clean(input))).containsExactly("IHDR", "IDAT", "IEND").inOrder()
    }

    @Test
    fun keepsIccpByDefaultDropsOnRemoveAll() {
        val input = png(chunk("IHDR", ByteArray(13)), chunk("iCCP", byteArrayOf(9)), chunk("IEND", ByteArray(0)))
        assertThat(types(clean(input))).contains("iCCP")
        assertThat(types(clean(input, CleanOptions.EVERYTHING))).doesNotContain("iCCP")
    }

    @Test
    fun outputHasValidCrcs() {
        val input = png(chunk("IHDR", ByteArray(13)), chunk("IEND", ByteArray(0)))
        val output = clean(input)
        // Re-scanning without throwing and equal bytes proves CRCs were rewritten correctly.
        assertThat(output).isEqualTo(input)
    }
}
