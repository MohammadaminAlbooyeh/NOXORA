package it.privapic.domain.model

data class GpsLocation(val latitude: Double, val longitude: Double, val altitude: Double? = null)

data class Metadata(
    val gps: GpsLocation? = null,
    val dateTime: String? = null,
    val make: String? = null,
    val model: String? = null,
    val software: String? = null,
    val orientation: Int? = null,
    val width: Int? = null,
    val height: Int? = null,
    /** Raw tag → value map for the "all metadata" view. */
    val rawTags: Map<String, String> = emptyMap(),
) {
    val hasSensitiveData: Boolean
        get() = gps != null || dateTime != null || make != null || model != null || software != null

    companion object {
        val EMPTY = Metadata()
    }
}
