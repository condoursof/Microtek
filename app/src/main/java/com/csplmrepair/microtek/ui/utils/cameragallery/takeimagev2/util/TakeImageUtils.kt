package com.csplmrepair.microtek.ui.utils.cameragallery.takeimagev2.util

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Environment
import android.util.Base64
import android.util.Log
import com.csplmrepair.microtek.ui.utils.Utils
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimagev2.data.FileDetail
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimagev2.name.Register
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimagev2.name.ImageDirName
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimagev2.name.ImageFileName
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.math.ceil

class TakeImageUtils {

   private val executorService: ExecutorService = Executors.newSingleThreadExecutor()

   private fun getDir(dir: String): File {
      // val file = File(Environment.getExternalStorageDirectory(), "/$dir")
       val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).absolutePath, "/$dir")
       Log.d("TakeImageUtils", "getDir: ${file}")
       return file
   }

   companion object{
       val obj:TakeImageUtils=TakeImageUtils()
   }

   fun files(context:Context,path:String): File {
       val file:File = files(context,Register.Dir.value(ImageDirName.MICROTEK_IMG_DIR), path)
       return file
   }
    fun files(context:Context,dir: String, path: String): File {
        Log.d("TakeImageUtils", "Call Dir: $dir")

        val directory = context.getExternalFilesDir(dir) ?: context.filesDir
        Log.d("TakeImageUtils", "Using directory: ${directory.absolutePath}")

        if (!directory.exists() && !directory.mkdirs()) {
            throw IOException("Unable to create directory: ${directory.absolutePath}")
        }

        return File.createTempFile(path, ".jpg", directory)
    }


  /*  fun files(dir:String, path:String): File {
       Log.d("TakeImageUtils", "Call Dir")
        val directory = getDir(dir)

        if (directory.exists()) {
            return File.createTempFile(path, ".jpg", directory)
        }

        if (directory.mkdirs()) {
            return File.createTempFile(path, ".jpg", directory)
        } else {
            throw IOException("Unable to create directory: ${directory.absolutePath}")
        }
    }*/

   fun files(context: Context, uri: Uri, path: String?): File {

        if (uri.scheme == ContentResolver.SCHEME_CONTENT) {

            val contentResolver = context.contentResolver

            try {
                contentResolver.openInputStream(uri)?.use { inputStream ->

                    val tempFile = createTempFile(context,path?:"")

                    FileOutputStream(tempFile).use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                    return tempFile
                }
            } catch (e: IOException) {
                e.printStackTrace()

            }
        }

       return File(uri.path!!)
    }

   private fun createTempFile(context: Context, fileName: String): File {
        val storageDir = context.cacheDir
        return File.createTempFile(fileName, null, storageDir)
    }

    fun encodeFromPath(imageName: ImageFileName) {

        executorService.execute {

            val detail = FileDetail.obj().get(imageName)

            if (detail?.file?.exists() == true) {

               val encoded =base64(detail.file?:"")
               FileDetail.obj().updateEncodedString(imageName,encoded)
            }

        }
    }



    fun encodeFromUri(context: Context,imgName: ImageFileName) {

        executorService.execute {

            val detail = FileDetail.obj().get(imgName)

            if (detail?.file==null) {

            detail?.let {
                val file =   files(context, it.uri, detail.path)
                if (file.exists()) {
                    val encoded =base64(file.absolutePath)
                    FileDetail.obj().updateEncodedString(imgName,encoded)
                }
            }

            }

        }
    }

    private fun <T> base64(path: T): String {

        var file = File("")

        if(path is String){
            file = File(path)

        }else if(path is File){
            file = path
        }else{
            return ""
        }

        if (!file.exists()) {
            return ""
        }

        val bitmap: Bitmap = compBitmap(file.absolutePath) ?: return ""

        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)

        val byteArr = stream.toByteArray()
        val str = Base64.encodeToString(byteArr, Base64.DEFAULT)

        return str
    }

    private fun  compBitmap(path: String): Bitmap?{


        val bitOption: BitmapFactory.Options = BitmapFactory.Options()

        bitOption.inJustDecodeBounds = true


        BitmapFactory.decodeFile(path, bitOption)


        val h = ceil(bitOption.outHeight /  Utils.IMAGE_HEIGHT.toDouble())
        val w = ceil(bitOption.outWidth / Utils.IMAGE_WIDTH.toDouble())


        if (h > 1 || w > 1) {
            bitOption.inSampleSize = if (h > w) h.toInt() else w.toInt()
        }

        bitOption.inJustDecodeBounds = false

        val bitmap = BitmapFactory.decodeFile(path, bitOption)


        return bitmap?:null
    }



}