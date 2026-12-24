package com.csplmrepair.microtek.data.model

data class DopDetailModel<T>(
    val status:String?="",
    val complaintMasterModel: T?=null,
    val id:String?="",
    val serial_no:String?="",
    )
