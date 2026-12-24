package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class RegisterUserModel(

    @SerializedName("_id")
    @Expose
    var id: String? = null,

    @SerializedName("customer_id")

    @Expose
    var customerId: String? = null,

    @SerializedName("customer_name")
    @Expose
    var customerName: String? = null,

    @SerializedName("mobile")
    @Expose
    var mobile: String? = null,

    @SerializedName("alt_mobile")
    @Expose
    var altMobile: String? = null,

    @SerializedName("address1")
    @Expose
    var address1: String? = null,

    @SerializedName("city")
    @Expose
    var city: String? = null,

    @SerializedName("cityid")
    @Expose
    var cityid: String? = null,

    @SerializedName("state")
    @Expose
    var state: String? = null,

    @SerializedName("stateid")
    @Expose
    var stateid: String? = null,

    @SerializedName("pincode")
    @Expose
    var pincode: String? = null,

    @SerializedName("gst_no")
    @Expose
    var gst_no: String? = null,

    @SerializedName("email")
    @Expose
    var email: String? = null,

    @SerializedName("customer_or_vendor")
    @Expose
    var customerOrVendor: String? = null,

)



