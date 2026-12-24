package com.csplmrepair.imageaccesslib.adapter

import android.content.Context
import com.csplmrepair.imageaccesslib.model.ImageResult
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody

suspend fun ImageResult.asMultipart(context: Context, paramName: String): MultipartBody.Part {
    val file = this.asFile(context)
    val mediaType = (this.mimeType ?: "image/jpeg").toMediaTypeOrNull()
    val requestFile = file.asRequestBody(mediaType)
    return MultipartBody.Part.createFormData(paramName, file.name, requestFile)
}
