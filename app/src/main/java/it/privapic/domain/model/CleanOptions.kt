package it.privapic.domain.model

data class CleanOptions(
    val removeGps: Boolean = true,
    val removeDate: Boolean = true,
    val removeDevice: Boolean = true,
    val removeAll: Boolean = false,
    /** Keep ICC colour profile so colours don't shift. */
    val keepIccProfile: Boolean = true,
    /** Re-write the EXIF orientation tag so the cleaned image is not shown rotated. */
    val preserveOrientation: Boolean = true,
) {
    /** True when every EXIF/XMP/IPTC block can be dropped wholesale (fast streaming path). */
    val isFullStrip: Boolean get() = removeAll || (removeGps && removeDate && removeDevice)

    /** Pure preview of what [metadata] looks like after cleaning with these options. */
    fun apply(metadata: Metadata): Metadata {
        if (isFullStrip) {
            return Metadata(
                orientation = if (preserveOrientation) metadata.orientation else null,
                width = metadata.width,
                height = metadata.height,
            )
        }
        val removedTags = TagGroups.removedBy(this)
        return metadata.copy(
            gps = if (removeGps) null else metadata.gps,
            dateTime = if (removeDate) null else metadata.dateTime,
            make = if (removeDevice) null else metadata.make,
            model = if (removeDevice) null else metadata.model,
            software = if (removeDevice) null else metadata.software,
            rawTags = metadata.rawTags.filterKeys { it !in removedTags },
        )
    }

    companion object {
        val DEFAULT = CleanOptions()
        val EVERYTHING = CleanOptions(removeAll = true)
    }
}

/** EXIF tag names grouped by what the user can toggle. Names match ExifInterface.TAG_* constants. */
object TagGroups {
    val GPS = setOf(
        "GPSLatitude", "GPSLatitudeRef", "GPSLongitude", "GPSLongitudeRef", "GPSAltitude", "GPSAltitudeRef",
        "GPSTimeStamp", "GPSDateStamp", "GPSProcessingMethod", "GPSSpeed", "GPSSpeedRef", "GPSImgDirection",
        "GPSImgDirectionRef", "GPSDestLatitude", "GPSDestLongitude", "GPSMapDatum", "GPSAreaInformation",
    )
    val DATE = setOf(
        "DateTime", "DateTimeOriginal", "DateTimeDigitized", "SubSecTime", "SubSecTimeOriginal",
        "SubSecTimeDigitized", "OffsetTime", "OffsetTimeOriginal", "OffsetTimeDigitized",
    )
    val DEVICE = setOf(
        "Make", "Model", "Software", "LensMake", "LensModel", "LensSerialNumber", "BodySerialNumber",
        "CameraOwnerName", "Artist", "Copyright", "ImageUniqueID", "UserComment", "ImageDescription",
    )

    fun removedBy(o: CleanOptions): Set<String> = buildSet {
        if (o.removeGps) addAll(GPS)
        if (o.removeDate) addAll(DATE)
        if (o.removeDevice) addAll(DEVICE)
    }
}
