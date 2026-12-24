package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName



data class JobModelWiseWtyModel(
    @SerializedName("status")
    @Expose
    val status:String?="",

    @SerializedName("msgg")
    @Expose
    val msg:String?="",

    @SerializedName("jobno")
    @Expose
    val jobNo:String?="",

    @SerializedName("dop")
    @Expose
    val dop:String?="",

    @SerializedName("wed")
    @Expose
    val wed:String?="",

    @SerializedName("warranty_status")
    @Expose
    val warrantyStatus:String?="",

    val docAvailable: Boolean=false
)