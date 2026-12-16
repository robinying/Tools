package com.robin.tools.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build

/** Content received through ACTION_SEND / ACTION_VIEW. */
internal data class SharedPayload(
    val uri: String?,
    val mimeType: String?,
    val text: String?
)

internal fun Intent?.toSharedPayload(context: Context): SharedPayload? {
    if (this == null) return null
    return when (action) {
        Intent.ACTION_SEND -> {
            val stream = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                getParcelableExtra(Intent.EXTRA_STREAM)
            }
            val sharedText = getStringExtra(Intent.EXTRA_TEXT)
            if (stream == null && sharedText.isNullOrBlank()) {
                null
            } else {
                SharedPayload(stream?.toString(), type, sharedText)
            }
        }

        Intent.ACTION_VIEW -> data?.let { uri ->
            SharedPayload(uri.toString(), type ?: context.contentResolver.getType(uri), null)
        }

        else -> null
    }
}
