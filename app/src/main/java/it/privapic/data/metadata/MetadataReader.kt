package it.privapic.data.metadata

import androidx.exifinterface.media.ExifInterface
import it.privapic.domain.model.GpsLocation
import it.privapic.domain.model.Metadata
import java.io.InputStream
import javax.inject.Inject

/**
 * Reads metadata from JPEG/HEIC/WebP via [ExifInterface] and PNG via chunk scanning.
 */
class MetadataReader @Inject constructor() {

    fun read(input: InputStream, mimeType: String): Metadata = when (mimeType) {
        "image/png" -> readPngChunks(input)
        else -> readExif(input)
    }

    private fun readExif(input: InputStream): Metadata {
        val exif = ExifInterface(input)
        val latLong = exif.latLong
        val raw = ALL_KNOWN_TAGS.mapNotNull { tag ->
            exif.getAttribute(tag)?.takeIf { it.isNotBlank() }?.let { tag to it }
        }.toMap()
        return Metadata(
            gps = latLong?.let { GpsLocation(it[0], it[1], exif.getAltitude(Double.NaN).takeUnless(Double::isNaN)) },
            dateTime = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL) ?: exif.getAttribute(ExifInterface.TAG_DATETIME),
            make = exif.getAttribute(ExifInterface.TAG_MAKE),
            model = exif.getAttribute(ExifInterface.TAG_MODEL),
            software = exif.getAttribute(ExifInterface.TAG_SOFTWARE),
            orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED),
            width = exif.getAttributeInt(ExifInterface.TAG_IMAGE_WIDTH, 0).takeIf { it > 0 },
            height = exif.getAttributeInt(ExifInterface.TAG_IMAGE_LENGTH, 0).takeIf { it > 0 },
            rawTags = raw,
        )
    }

    /** Scans tEXt / iTXt / zTXt / eXIf chunks. */
    private fun readPngChunks(input: InputStream): Metadata {
        val tags = mutableMapOf<String, String>()
        PngChunkScanner.forEach(input) { type, data ->
            when (type) {
                "tEXt", "iTXt", "zTXt" -> {
                    val key = String(data, Charsets.ISO_8859_1).substringBefore('\u0000')
                    tags[type + ":" + key] = "(${data.size} bytes)"
                }
                "eXIf" -> tags["eXIf"] = "(${data.size} bytes)"
            }
        }
        return Metadata(rawTags = tags)
    }

    private companion object {
        /** Every public TAG_* constant on ExifInterface, resolved once via reflection. */
        val ALL_KNOWN_TAGS: List<String> = ExifInterface::class.java.fields
            .filter { it.name.startsWith("TAG_") && it.type == String::class.java }
            .mapNotNull { runCatching { it.get(null) as String }.getOrNull() }
            .distinct()
    }
}
