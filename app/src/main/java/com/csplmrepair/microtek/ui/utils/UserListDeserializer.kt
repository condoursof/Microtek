package com.csplmrepair.microtek.ui.utils

import com.csplmrepair.microtek.data.model.ValidateSerialImagesModel
import com.google.firebase.crashlytics.internal.model.CrashlyticsReport.Session.User
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import java.lang.reflect.Type
import kotlin.jvm.java

class UserListDeserializer : JsonDeserializer<List<ValidateSerialImagesModel>> {
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): List<ValidateSerialImagesModel>? {
        val list = mutableListOf<ValidateSerialImagesModel>()
        if (json?.isJsonArray!!) {
            json.asJsonArray?.forEach {
                list.add(context?.deserialize(it, User::class.java)!!)
            }
        } else if (json.isJsonObject) {
            list.add(context?.deserialize(json, User::class.java)!! )
        }
        return list
    }
}
