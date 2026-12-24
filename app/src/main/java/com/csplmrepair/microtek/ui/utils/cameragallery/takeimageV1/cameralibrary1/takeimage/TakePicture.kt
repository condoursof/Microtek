package com.csplmrepair.microtek.aabrandutils.takeimage

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.FileProvider
import androidx.lifecycle.LifecycleOwner
import java.io.File
import kotlin.random.Random


class TakePicture(
    private val lifecycleOwner: LifecycleOwner,
    private val launcher: ActivityResultLauncher<Intent>,
) {

    fun fromGallery() {

         GalleryUtil(lifecycleOwner as Context).takePicture(launcher)
    }

    fun fromCamera(file:File):Uri {
         return CameraUtil(lifecycleOwner as Context).takePicture(file, launcher)
    }

    fun fromCameraAndroid15(file:File,launcher: ActivityResultLauncher<Uri>):Uri {
         return CameraUtil(lifecycleOwner as Context).takePictureTest(file, launcher)
    }


   private class GalleryUtil(private val context: Context) {

        fun takePicture(launcher: ActivityResultLauncher<Intent>) {
            val intent = Intent(Intent.ACTION_PICK).apply {
                type  = "image/*"
            }
            launcher.launch(intent)
        }
    }

    /**
     * Camera Utility - capturing images using Camera.
     */
    private class CameraUtil(private val context: Context) {

        fun takePicture(file: File, launcher: ActivityResultLauncher<Intent>): Uri {

            if (file.exists()) return takePictures(file, launcher)
            else {
                Toast.makeText(context, "Camera Error: creating file", Toast.LENGTH_SHORT).show()
            }

            return Uri.EMPTY
        }

        fun takePictureTest(file: File, launcher: ActivityResultLauncher<Uri>): Uri {

            if (file.exists())  {

                val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file);

                val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                intent.putExtra(MediaStore.EXTRA_OUTPUT, uri)
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                context.grantUriPermission(
                    intent.resolveActivity(context.getPackageManager()).getPackageName(),
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )

                launcher.launch(uri);

                return uri
            }
            else {
                Toast.makeText(context, "Camera Error: creating file", Toast.LENGTH_SHORT).show()
            }

            return Uri.EMPTY
        }

        private fun random5DigitString(): String {
            // Generate a random integer between 10000 (inclusive) and 99999 (inclusive)
            val randomNumber = Random.nextInt(10000, 100000)

            // Convert the integer to a string
            return randomNumber.toString()
        }

        private fun takePictures(file: File, launcher: ActivityResultLauncher<Intent>): Uri {
            val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)

          /*  if (takePictureIntent.resolveActivity(context.packageManager) == null) {
                Log.e("CameraUtils", "No activity found to handle camera intent")
                return Uri.EMPTY
            }*/

            val photoUri: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
            } else {
                Uri.fromFile(file)
            }

            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                takePictureIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                takePictureIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            }

            launcher.launch(takePictureIntent)

            return photoUri
        }
    }



}
