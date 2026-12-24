package com.csplmrepair.imageaccesslib.model

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.csplmrepair.imageaccesslib.converter.ImageConverter
import kotlinx.coroutines.runBlocking
import java.io.File
import java.io.InputStream

data class ImageResult(
    val uri: Uri,
    val fileName: String,
    val mimeType: String?,
    val sizeBytes: Long
) {
    /**
     * Legacy Path support: Returns absolute path ONLY if the Uri is a physical file Uri.
     * Never fakes a path for content:// URIs. Returns null if invalid.
     */
    val path: String?
        get() = if (uri.scheme == "file") uri.path else null

    /**
     * Lazy File creation: Converts Uri stream to an app-private cache file ONLY when requested.
     */
    suspend fun asFile(context: Context): File {
        return ImageConverter.uriToFile(context, uri, fileName)
    }

    /**
     * Java-friendly synchronous File accessor.
     */
    fun asFileBlocking(context: Context): File = runBlocking {
        asFile(context)
    }

    /**
     * Lazy Base64 conversion: Reads Uri stream and converts to Base64 ONLY when requested.
     */
    suspend fun asBase64(
        context: Context,
        format: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG,
        quality: Int = 90
    ): String {
        return ImageConverter.uriToBase64(context, uri, format, quality)
    }

    /**
     * Java-friendly synchronous Base64 accessor.
     */
    @JvmOverloads
    fun asBase64Blocking(
        context: Context,
        format: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG,
        quality: Int = 90
    ): String = runBlocking {
        asBase64(context, format, quality)
    }

    /**
     * Opens direct InputStream without saving to disk.
     */
    fun openInputStream(context: Context): InputStream? {
        return context.contentResolver.openInputStream(uri)
    }
}
