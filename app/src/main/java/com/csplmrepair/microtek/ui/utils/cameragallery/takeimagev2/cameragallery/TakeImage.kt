package com.csplmrepair.microtek.aabrandutils.takeimage

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.FileProvider
import java.io.File

 class TakeImage {

    class FromGallery {
        fun take(launcher: ActivityResultLauncher<Intent>) {

            val intent = Intent(Intent.ACTION_PICK).apply {
                type = "image/*"
            }

            launcher.launch(intent)

        }
    }

    class FromCamera() {

        fun take(context: Context,file: File, launcher: ActivityResultLauncher<Intent>): Uri {

            if (file.exists()) return takePictures(context,file,launcher)

            return Uri.EMPTY
        }


        private fun takePictures(
            context: Context,
            file: File,
            launcher: ActivityResultLauncher<Intent>
        ): Uri {

            val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)

            if (takePictureIntent.resolveActivity(context.packageManager) == null) {
                Log.e("CameraUtils", "No activity found to handle camera intent")
                return Uri.EMPTY
            }

            val photoUri: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
            } else {
                Uri.fromFile(file)
            }

            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                takePictureIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            }

            launcher.launch(takePictureIntent)

            return photoUri
        }


    }



}
