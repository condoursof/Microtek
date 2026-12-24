package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class CityStateModel(
    @SerializedName("state_name")
    @Expose
    var stateName: String? = null,

    @SerializedName("stateid")
    @Expose
    var stateId: String? = null,

    @SerializedName("city_name")
    @Expose
    var cityName: String? = null,

    @SerializedName("cityid")
    @Expose
    var cityid: String? = null,

    @SerializedName("pincode")
    @Expose
    var pincode: String? = null  ,

    @SerializedName("error_code")
    @Expose
    var errorCode: String? = null  ,

    @SerializedName("msg")
    @Expose
    var msg: String? = null

)