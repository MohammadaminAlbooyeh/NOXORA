package it.privapic.data.metadata

import com.google.common.truth.Truth.assertThat
import it.privapic.domain.model.CleanOptions
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import org.junit.Test

class Mp4CleanerTest {

    private val cleaner = Mp4Cleaner()

    private fun box(type: String, payload: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        DataOutputStream(out).apply { writeInt(payload.size + 8); write(type.toByteArray()); write(payload) }
        return out.toByteArray()
    }

    private fun concat(vararg parts: ByteArray) = parts.fold(ByteArray(0)) { a, b -> a + b }

    private fun clean(input: ByteArray) =
        ByteArrayOutputStream().also { cleaner.clean(input.inputStream(), it, CleanOptions.DEFAULT) }.toByteArray()

    /** Flat list of (type, payload) for top level and one nesting level. */
    private fun walk(bytes: ByteArray): List<Pair<String, ByteArray>> {
        val din = DataInputStream(bytes.inputStream())
        val list = mutableListOf<Pair<String, ByteArray>>()
        while (din.available() > 0) {
            val size = din.readInt()
            val type = ByteArray(4).also { din.readFully(it) }.toString(Charsets.US_ASCII)
            val data = ByteArray(size - 8).also { din.readFully(it) }
            list += type to data
        }
        return list
    }

    private val secret = "GPS=45.0,9.0 device=Pixel".toByteArray()

    @Test
    fun moovAfterMdat_dropsUdtaEntirely() {
        val input = concat(
            box("ftyp", ByteArray(8)),
            box("mdat", byteArrayOf(1, 2, 3, 4)),
            box("moov", concat(box("mvhd", ByteArray(4)), box("udta", secret))),
            box("meta", secret),
        )
        val out = clean(input)
        val top = walk(out)
        assertThat(top.map { it.first }).containsExactly("ftyp", "mdat", "moov").inOrder()
        assertThat(walk(top[2].second).map { it.first }).containsExactly("mvhd")
        assertThat(out.size).isLessThan(input.size)
        assertThat(String(out, Charsets.ISO_8859_1)).doesNotContain("Pixel")
    }

    @Test
    fun moovBeforeMdat_replacesWithFreeKeepingOffsets() {
        val mdat = box("mdat", byteArrayOf(9, 9, 9, 9))
        val input = concat(
            box("ftyp", ByteArray(8)),
            box("moov", concat(box("mvhd", ByteArray(4)), box("udta", secret))),
            mdat,
        )
        val out = clean(input)
        // Same length => every byte offset into mdat is unchanged.
        assertThat(out.size).isEqualTo(input.size)
        val mdatOffset = input.size - mdat.size
        assertThat(out.copyOfRange(mdatOffset, out.size)).isEqualTo(mdat)

        val moov = walk(walk(out)[1].second)
        assertThat(moov.map { it.first }).containsExactly("mvhd", "free").inOrder()
        assertThat(moov[1].second.all { it == 0.toByte() }).isTrue()
        assertThat(String(out, Charsets.ISO_8859_1)).doesNotContain("Pixel")
    }

    @Test
    fun stripsUdtaNestedInTrak() {
        val input = concat(
            box("mdat", byteArrayOf(1)),
            box("moov", box("trak", concat(box("tkhd", ByteArray(2)), box("udta", secret)))),
        )
        val out = clean(input)
        val trak = walk(walk(walk(out)[1].second)[0].second)
        assertThat(trak.map { it.first }).containsExactly("tkhd")
    }
}
