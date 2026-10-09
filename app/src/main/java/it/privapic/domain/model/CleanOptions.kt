package it.privapic.domain.model

data class CleanOptions(
    val removeGps: Boolean = true,
    val removeDate: Boolean = true,
    val removeDevice: Boolean = true,
    val removeAll: Boolean = false,
    /** Keep ICC colour profile so colours don't shift. */
    val keepIccProfile: Boolean = true,
    /** Keep EXIF orientation by applying it to pixels or re-writing the single tag. */
    val preserveOrientation: Boolean = true,
) {
    companion object {
        val DEFAULT = CleanOptions()
        val EVERYTHING = CleanOptions(removeAll = true)
    }
}
