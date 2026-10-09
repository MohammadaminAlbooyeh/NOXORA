package it.privapic.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CleanOptionsTest {

    private val meta = Metadata(
        gps = GpsLocation(45.0, 9.0),
        dateTime = "2026:10:09 12:00:00",
        make = "Google", model = "Pixel 8", software = "HDR+",
        orientation = 6, width = 4000, height = 3000,
        rawTags = mapOf(
            "GPSLatitude" to "45/1", "DateTimeOriginal" to "2026:10:09", "Make" to "Google",
            "FNumber" to "1.8", "Orientation" to "6",
        ),
    )

    @Test
    fun defaultOptionsAreFullStripButKeepOrientation() {
        val after = CleanOptions.DEFAULT.apply(meta)
        assertThat(CleanOptions.DEFAULT.isFullStrip).isTrue()
        assertThat(after.hasSensitiveData).isFalse()
        assertThat(after.rawTags).isEmpty()
        assertThat(after.orientation).isEqualTo(6)
        assertThat(after.width).isEqualTo(4000)
    }

    @Test
    fun removeAllWithoutOrientationDropsIt() {
        val after = CleanOptions(removeAll = true, preserveOrientation = false).apply(meta)
        assertThat(after.orientation).isNull()
    }

    @Test
    fun gpsOnlyKeepsDateDeviceAndCameraTags() {
        val o = CleanOptions(removeGps = true, removeDate = false, removeDevice = false)
        assertThat(o.isFullStrip).isFalse()
        val after = o.apply(meta)
        assertThat(after.gps).isNull()
        assertThat(after.dateTime).isEqualTo(meta.dateTime)
        assertThat(after.make).isEqualTo("Google")
        assertThat(after.rawTags.keys).containsExactly("DateTimeOriginal", "Make", "FNumber", "Orientation")
    }

    @Test
    fun dateOnlyRemovesDateGroup() {
        val after = CleanOptions(removeGps = false, removeDate = true, removeDevice = false).apply(meta)
        assertThat(after.gps).isNotNull()
        assertThat(after.dateTime).isNull()
        assertThat(after.rawTags).doesNotContainKey("DateTimeOriginal")
        assertThat(after.rawTags).containsKey("GPSLatitude")
    }
}
