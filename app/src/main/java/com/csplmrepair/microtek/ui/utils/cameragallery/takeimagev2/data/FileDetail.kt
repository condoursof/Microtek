package com.csplmrepair.microtek.ui.utils.cameragallery.takeimagev2.data

import android.net.Uri
import android.util.Log
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimagev2.model.Detail
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimagev2.name.ImageFileName
import java.io.File
import java.util.EnumMap


class FileDetail private constructor(){

    private var map: EnumMap<ImageFileName, Detail> = EnumMap(ImageFileName::class.java)

    companion object {

        @Volatile private var fileDetails: FileDetail? = null

        fun obj(): FileDetail {
            return fileDetails ?: synchronized(this) {
                fileDetails ?: FileDetail().also { fileDetails = it }
            }
        }
    }

    fun map(): EnumMap<ImageFileName, Detail> = map

    fun get(imageName: ImageFileName): Detail?{
        return map[imageName]
    }

    fun set(imageName: ImageFileName, fileDetail: Detail?) {
        map[imageName] = fileDetail
        Log.d("FileDetail", "set: $map")
    }

    fun updatePath(imageName: ImageFileName, path: String) {
        val detail = map[imageName]
        val updatedDetail = detail?.copy(path = path)
        map[imageName] = updatedDetail
    }

    fun updatePathUri(imageName: ImageFileName, path: String, uri: Uri) {
        val detail = map[imageName]
        val updatedDetail = detail?.copy(path = path)
        val updatedDetail1 = updatedDetail?.copy(uri = uri)
        map[imageName] = updatedDetail1
    }

    fun updatePathFile(imageName: ImageFileName, path: String, file: File) {
        val detail = map[imageName]
        val updatedDetail = detail?.copy(path = path)
        val updatedDetail1 = updatedDetail?.copy(file = file)
        map[imageName] = updatedDetail1
    }

     fun updateEncodedString(imageName: ImageFileName, encodeFile: String) {
        val detail = map[imageName]
        val updatedDetail = detail?.copy(encodedString = encodeFile)
        map[imageName] = updatedDetail
        Log.d("FileDetail", "updateEncodedString: $map")

    }
}

