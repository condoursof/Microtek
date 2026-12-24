package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName



data class PaymentDetailErrorModel(

    @SerializedName("code")
    @Expose
    var code: String? = null,

    @SerializedName("help")
    @Expose
    var help: String? = null,

    @SerializedName("message")
    @Expose
    var message: String? = null,

    @SerializedName("type")
    @Expose
    var type: String? = null

)
