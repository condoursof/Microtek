package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable


data class CallForModel(
    @SerializedName("disc") val disc: String?,
    @SerializedName("name") val name: String?
) : Serializable {
    override fun toString(): String {
        return name ?: ""   // fallback if name is null
    }
}

