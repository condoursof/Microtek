package com.csplmrepair.imageaccesslib.launcher

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import com.csplmrepair.imageaccesslib.model.ImageResult
import java.io.File

class ImageAccessPicker(
    private val activity: ComponentActivity,
    private val onResult: (ImageResult?) -> Unit
) {
    private var tempCameraUri: Uri? = null

    // Photo Picker (Android 13+ with legacy GetContent fallback)
    private val pickerLauncher: ActivityResultLauncher<PickVisualMediaRequest> =
        activity.registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            handleUriResult(uri)
        }

    // Camera Capture Launcher
    private val cameraLauncher: ActivityResultLauncher<Uri> =
        activity.registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success && tempCameraUri != null) {
                handleUriResult(tempCameraUri)
            } else {
                onResult(null)
            }
        }

    fun pickFromGallery() {
        pickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    fun captureFromCamera() {
        val cameraFile = createCameraFile(activity)
        val authority = "${activity.packageName}.imageaccesslib.provider"
        val uri = FileProvider.getUriForFile(activity, authority, cameraFile)
        tempCameraUri = uri
        cameraLauncher.launch(uri)
    }

    private fun handleUriResult(uri: Uri?) {
        if (uri == null) {
            onResult(null)
            return
        }
        val result = createImageResult(activity, uri)
        onResult(result)
    }

    private fun createCameraFile(context: Context): File {
        val storageDir = context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES)
            ?: context.cacheDir
        if (!storageDir.exists()) {
            storageDir.mkdirs()
        }
        return File.createTempFile("IMG_${System.currentTimeMillis()}_", ".jpg", storageDir)
    }

    private fun createImageResult(context: Context, uri: Uri): ImageResult {
        var fileName = "image_${System.currentTimeMillis()}.jpg"
        var sizeBytes = 0L
        val mimeType = context.contentResolver.getType(uri)

        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIndex != -1) {
                    val name = cursor.getString(nameIndex)
                    if (!name.isNullOrBlank()) fileName = name
                }
                if (sizeIndex != -1) sizeBytes = cursor.getLong(sizeIndex)
            }
        }
        return ImageResult(uri, fileName, mimeType, sizeBytes)
    }
}
