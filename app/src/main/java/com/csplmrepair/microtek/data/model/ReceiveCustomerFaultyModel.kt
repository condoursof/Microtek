package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName


data class ReceiveCustomerFaultyModel(
    @SerializedName("partcode")
    @Expose
    val partCode:String?,

    @SerializedName("partname")
    @Expose
    val partName:String?,

    val childIndex:String?
){
    override fun toString(): String {
        if(partName==null) return ""
        if(partName=="Please Selected") return ""
        return "$partName | ${partCode.orEmpty()}"
    }
}

