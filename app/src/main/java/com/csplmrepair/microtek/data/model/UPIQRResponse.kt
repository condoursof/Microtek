package com.csplmrepair.microtek.data.model

data class UPIQRResponse(
    val status: Boolean ,
    val message: String ,
    val is_existing_qr: Boolean ,
    val order_no: String ,
    val job_no: String ,
    val customer_name: String ,
    val mobile_no: String ,
    val amount: String ,
    val payment_status: String ,
    val upi_string: String ,
    val qr_image: String ,
)