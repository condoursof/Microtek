package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.SerializedName

data class SaveReschedule(
    @SerializedName("msg")
    val msg: String?,

    @SerializedName("status")
    val status: Int,

    @SerializedName("change_flag")
    val changeFlag: String?
)
