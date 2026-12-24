package com.csplmrepair.microtek.ui.utils.cameragallery.takeimageV1.cameralibrary1.filemanager

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.util.Log
import com.csplmrepair.microtek.ui.utils.Constant
import com.csplmrepair.microtek.ui.utils.DataSingleton
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CGUtils {

    companion object {


        private val EmptyString = ""

        fun appFiles(dir:String, appFileName: String): File {

            val directory = getDir(dir)

            if (directory.exists()) {
                return File.createTempFile(appFileName, ".jpg", directory)
            }

            if (directory.mkdirs()) {
                return File.createTempFile(appFileName, ".jpg", directory)
            } else {
                throw IOException("Unable to create directory: ${directory.absolutePath}")
            }
        }

        private fun getDir(dir: String): File = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).absolutePath, "/$dir")

        fun <T> appFileName(fileType: T): String = appFileName(fileType, EmptyString)

        fun <T> appFileName(name: T, prefix: String): String {

            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())

            when (name) {

                CGName.TRANSACTION -> {

                    return "${timeStamp}_${prefix}_${Constant.TRANSATICTION}"
                }

                CGName.CHEQUE -> {
                    return "${timeStamp}_${prefix}_${Constant.CHEQUE}"
                }

                CGName.SERIAL_IMG -> {
                    return "${timeStamp}_${prefix}_${Constant.SERIAL_NO_IMAGE_NAME}"
                }


                CGName.PRO_IMG -> {
                    return "${timeStamp}_${prefix}_${Constant.SERIAL_PRODUCT_IMAGE_NAME}"
                }

                CGName.INVOICE_IMG -> {
                    return "${timeStamp}_${prefix}_${Constant.SERIAL_INVOICE_IMAGE_NAME}"
                }

                CGName.PCB_IMG -> {
                    return "${timeStamp}_${prefix}_${Constant.PCB_IMG}"
                }
                CGName.SIGN_GL -> {
                    return "IMG_${timeStamp}_${prefix}_${Constant.SIGN_GL}"
                }

                else -> return EmptyString

            }
        }


        fun directoryName():String = "MicrotekImages"

        fun getFile(appDirName:String,fileName: String): File {
            val file:File = appFiles(appDirName,fileName)
            Log.e("FileSystemTesting", " File Exist=" + file.exists() + " path:" + file.getAbsolutePath())
            return file
        }

        @Throws(IOException::class)
        private fun createTempFile(context: Context, fileName: String): File {
            val storageDir = context.cacheDir
            return File.createTempFile(fileName, null, storageDir)
        }

        fun convertContentUriToFile(context: Context, uri: Uri,fileName: String): File? {
            if (uri.scheme == ContentResolver.SCHEME_CONTENT) {
                val contentResolver = context.contentResolver

                try {
                    contentResolver.openInputStream(uri)?.use { inputStream ->

                        val tempFile = createTempFile(context,fileName)

                        FileOutputStream(tempFile).use { outputStream ->
                            inputStream.copyTo(outputStream)
                        }
                        return tempFile
                    }
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
            return null
        }

        fun getPath(file: File): String {
            return file.absolutePath
        }

        fun getPath(fileName: CGName, prefix: String): String {
            return appFileName(fileName,prefix)+".jpg"
        }

        fun getFileName(fileName: CGName): String {
            return DataSingleton.getInstance().filePathMap.getOrDefault(fileName,"")+".jpg"
        }

        fun getPath(uri: Uri): String? {
            return uri.path
        }


    }

}