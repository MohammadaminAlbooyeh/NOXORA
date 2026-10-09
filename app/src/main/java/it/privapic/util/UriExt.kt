package it.privapic.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

fun Uri.displayName(context: Context): String {
    if (scheme == "file") return lastPathSegment ?: "image"
    context.contentResolver.query(this, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst()) {
            val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (i >= 0) c.getString(i)?.let { return it }
        }
    }
    return lastPathSegment ?: "image"
}

fun Uri.sizeBytes(context: Context): Long {
    if (scheme == "file") return path?.let { java.io.File(it).length() } ?: 0L
    context.contentResolver.query(this, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
        if (c.moveToFirst()) {
            val i = c.getColumnIndex(OpenableColumns.SIZE)
            if (i >= 0 && !c.isNull(i)) return c.getLong(i)
        }
    }
    return context.contentResolver.openAssetFileDescriptor(this, "r")?.use { it.length } ?: 0L
}
