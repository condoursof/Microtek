package com.csplmrepair.microtek.ui.utils.cameragallery.takeimageV1.cameralibrary1.filemanager

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimageV1.cameralibrary1.filemanager.CGUtils.Companion.appFileName
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimageV1.cameralibrary1.filemanager.CGUtils.Companion.convertContentUriToFile
import com.csplmrepair.microtek.ui.utils.DataSingleton
import com.csplmrepair.microtek.ui.utils.Utils
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.math.ceil

class EncodeFile {

     companion object
     {
        fun  ins(): EncodeFile = EncodeFile()
     }

    private val executorService: ExecutorService = Executors.newSingleThreadExecutor()

    fun createEncodedString(context: Context?, fileName: CGName, uri: Uri?) {

        executorService.execute {

            var file: File? = null

            if (DataSingleton.getInstance().fileMap[fileName] == null) {
                file = convertContentUriToFile(
                    context!!,
                    uri!!,
                    appFileName(fileName)
                )
                if (file != null) {
                    if (file.exists()) DataSingleton.getInstance().fileMap[fileName] = file
                }
            } else {
                if (DataSingleton.getInstance().fileMap[fileName]?.exists() == true) {
                    file = DataSingleton.getInstance().fileMap[fileName]
                }
            }

            if (file == null) return@execute

            if (file.exists()) {
                val encoded = ins().encodedString(file.absolutePath)
                DataSingleton.getInstance().encodedMap[fileName] = encoded
                Log.e("TAG","Encoded String is $fileName: $encoded")
            }


        }
    }


    fun encodedString(path: String): String {

        val file = File(path)

        if (!file.exists()) {
            Log.e("encodedString", "File does not exist: $path")
            return ""
        }

        val bitmap: Bitmap? = ShrinkEncodedString(path)
        if (bitmap == null) {
            Log.e("encodedString", "Bitmap is null for path: $path")
            return ""
        }

        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)

        val byteArr = stream.toByteArray()
        val str = Base64.encodeToString(byteArr, Base64.DEFAULT)

        return str
    }


     private fun ShrinkEncodedString(path: String): Bitmap?{

        val file = File(path)

        if (!file.exists()) {
            Log.e("Shrinkmethod", "File does not exist: $path")
            return null
        }

        val BIT_OPTIONS:BitmapFactory.Options = BitmapFactory.Options()

        BIT_OPTIONS.inJustDecodeBounds = true


        BitmapFactory.decodeFile(path, BIT_OPTIONS)


        val h = ceil(BIT_OPTIONS.outHeight /  Utils.IMAGE_HEIGHT.toDouble())
        val w = ceil(BIT_OPTIONS.outWidth / Utils.IMAGE_WIDTH.toDouble())


        if (h > 1 || w > 1) {
            BIT_OPTIONS.inSampleSize = if (h > w) h.toInt() else w.toInt()
        }

        BIT_OPTIONS.inJustDecodeBounds = false

        val bitmap = BitmapFactory.decodeFile(path, BIT_OPTIONS)

        if (bitmap == null) {
            Log.e("Shrinkmethod", "Failed to decode file: $path")
        }

        return bitmap
    }

}