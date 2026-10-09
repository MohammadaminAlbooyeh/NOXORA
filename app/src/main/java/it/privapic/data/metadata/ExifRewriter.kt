package it.privapic.data.metadata

import androidx.exifinterface.media.ExifInterface
import it.privapic.domain.model.CleanOptions
import it.privapic.domain.model.TagGroups
import java.io.File
import java.io.InputStream
import javax.inject.Inject

/**
 * Second pass after the streaming cleaner has removed every EXIF block.
 *
 * - Full strip: only the orientation tag is written back (if [CleanOptions.preserveOrientation]).
 * - Selective: all tags from the source EXCEPT the groups the user chose to remove are copied back.
 *
 * ExifInterface can write JPEG, PNG and WebP, which covers every format we output.
 */
class ExifRewriter @Inject constructor() {

    fun supports(mimeType: String) = mimeType in WRITABLE

    fun rewrite(source: InputStream, output: File, outputMimeType: String, options: CleanOptions) {
        if (!supports(outputMimeType)) return
        val src = ExifInterface(source)
        val dst = ExifInterface(output)

        val toCopy: List<String> = if (options.isFullStrip) {
            if (options.preserveOrientation) listOf(ExifInterface.TAG_ORIENTATION) else emptyList()
        } else {
            val removed = TagGroups.removedBy(options)
            ALL_TAGS.filter { it !in removed } +
                (if (options.preserveOrientation) listOf(ExifInterface.TAG_ORIENTATION) else emptyList())
        }

        var wroteAny = false
        toCopy.distinct().forEach { tag ->
            src.getAttribute(tag)?.let { value ->
                if (tag == ExifInterface.TAG_ORIENTATION && value == ExifInterface.ORIENTATION_NORMAL.toString()) return@let
                dst.setAttribute(tag, value); wroteAny = true
            }
        }
        if (wroteAny) dst.saveAttributes()
    }

    private companion object {
        val WRITABLE = setOf("image/jpeg", "image/jpg", "image/png", "image/webp")

        /** Tags worth preserving when the user keeps a group. Unknown/maker-note tags are never restored. */
        val ALL_TAGS: List<String> = listOf(
            ExifInterface.TAG_ORIENTATION, ExifInterface.TAG_IMAGE_WIDTH, ExifInterface.TAG_IMAGE_LENGTH,
            ExifInterface.TAG_X_RESOLUTION, ExifInterface.TAG_Y_RESOLUTION, ExifInterface.TAG_RESOLUTION_UNIT,
            ExifInterface.TAG_COLOR_SPACE, ExifInterface.TAG_EXPOSURE_TIME, ExifInterface.TAG_F_NUMBER,
            ExifInterface.TAG_ISO_SPEED_RATINGS, ExifInterface.TAG_FOCAL_LENGTH, ExifInterface.TAG_FLASH,
            ExifInterface.TAG_WHITE_BALANCE, ExifInterface.TAG_EXPOSURE_PROGRAM, ExifInterface.TAG_METERING_MODE,
            // Date group
            ExifInterface.TAG_DATETIME, ExifInterface.TAG_DATETIME_ORIGINAL, ExifInterface.TAG_DATETIME_DIGITIZED,
            ExifInterface.TAG_SUBSEC_TIME, ExifInterface.TAG_SUBSEC_TIME_ORIGINAL, ExifInterface.TAG_SUBSEC_TIME_DIGITIZED,
            ExifInterface.TAG_OFFSET_TIME, ExifInterface.TAG_OFFSET_TIME_ORIGINAL, ExifInterface.TAG_OFFSET_TIME_DIGITIZED,
            // Device group
            ExifInterface.TAG_MAKE, ExifInterface.TAG_MODEL, ExifInterface.TAG_SOFTWARE, ExifInterface.TAG_LENS_MAKE,
            ExifInterface.TAG_LENS_MODEL, ExifInterface.TAG_ARTIST, ExifInterface.TAG_COPYRIGHT,
            ExifInterface.TAG_USER_COMMENT, ExifInterface.TAG_IMAGE_DESCRIPTION,
            // GPS group
            ExifInterface.TAG_GPS_LATITUDE, ExifInterface.TAG_GPS_LATITUDE_REF, ExifInterface.TAG_GPS_LONGITUDE,
            ExifInterface.TAG_GPS_LONGITUDE_REF, ExifInterface.TAG_GPS_ALTITUDE, ExifInterface.TAG_GPS_ALTITUDE_REF,
            ExifInterface.TAG_GPS_TIMESTAMP, ExifInterface.TAG_GPS_DATESTAMP, ExifInterface.TAG_GPS_PROCESSING_METHOD,
        )
    }
}
