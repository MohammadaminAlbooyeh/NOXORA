package it.privapic.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

object Share {
    private fun Context.authority() = "$packageName.fileprovider"

    /** Converts file:// cache URIs to content:// via FileProvider; passes content:// through. */
    fun shareable(context: Context, uri: Uri): Uri =
        if (uri.scheme == "file") FileProvider.getUriForFile(context, context.authority(), File(uri.path!!)) else uri

    fun intent(context: Context, uris: List<Uri>, mimeType: String = "image/*"): Intent {
        val shareable = uris.map { shareable(context, it) }
        val intent = if (shareable.size == 1) {
            Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, shareable.first())
        } else {
            Intent(Intent.ACTION_SEND_MULTIPLE).putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(shareable))
        }
        intent.type = mimeType
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        return Intent.createChooser(intent, null)
    }
}
