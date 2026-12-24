package com.csplmrepair.microtek.data.model

data class UPIQRRequest(
    val job_no: String,
    val customer_id: String,
    val amount: String,
    val eng_id: String
)