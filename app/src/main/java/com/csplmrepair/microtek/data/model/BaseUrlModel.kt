package com.csplmrepair.microtek.data.model
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import javax.annotation.processing.Generated


class BaseUrlModel {
    @SerializedName("message")
    @Expose
    var message: String? = null

    @SerializedName("domain")
    @Expose
    var domain: String? = null

    @SerializedName("dir")
    @Expose
    var dir: String? = null
}