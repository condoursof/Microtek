package com.csplmrepair.microtek.data.model

data class AttendanceStatusResponse(
    val userid: String,
    val status_in: String,
    val in_datetime: String,
    val status_out: String,
    val out_datetime: String,
    val longitude_in: String,
    val latitude_in: String,
    val latitude_out: String,
    val address_in: String,
)