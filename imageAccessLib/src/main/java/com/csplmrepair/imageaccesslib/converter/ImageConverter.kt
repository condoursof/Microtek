package com.csplmrepair.imageaccesslib.converter

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

object ImageConverter {

    suspend fun uriToBase64(
        context: Context,
        uri: Uri,
        format: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG,
        quality: Int = 90
    ): String = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                val bitmap = BitmapFactory.decodeStream(inputStream) ?: return@withContext ""
                ByteArrayOutputStream().use { outputStream ->
                    bitmap.compress(format, quality, outputStream)
                    val bytes = outputStream.toByteArray()
                    Base64.encodeToString(bytes, Base64.DEFAULT)
                }
            } ?: ""
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    suspend fun uriToFile(
        context: Context,
        uri: Uri,
        preferredFileName: String
    ): File = withContext(Dispatchers.IO) {
        val cacheDir = File(context.cacheDir, "image_access_cache").apply { if (!exists()) mkdirs() }
        val safeFile = File(cacheDir, preferredFileName)

        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            FileOutputStream(safeFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }
        safeFile
    }
}
