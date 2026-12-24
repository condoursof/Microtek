package com.csplmrepair.microtek.data.result


import com.csplmrepair.microtek.data.model.PaymentDetailModel4

sealed class PaymentApiResult<out T> {
    data class Success<T>(val data: T) : PaymentApiResult<T>()
    data class Error(val error: String) : PaymentApiResult<Nothing>()
}