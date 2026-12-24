package com.csplmrepair.microtek.data.model

data class PartQuotationModel(
    val estimate_no :String?="",
    val job_no:String?="",
    val entry_date:String?="",
    val partcode :String?="",
    val part_name  :String?="",
    val qty :String?="",
    val basic_amount :String?="",
    val total_amount :String?="",
    val part_status :String?="",
    val part_searilized :String?="",
    val gst:String?=""
)