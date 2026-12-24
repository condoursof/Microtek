package com.csplmrepair.microtek.ui.utils.enums

sealed class PaymentMethod {
    data class UPI(val cardNumber: String, val expiryDate: String, val cvv: String) : PaymentMethod()
    data class NetBanking(val cardNumber: String, val expiryDate: String, val cvv: String) : PaymentMethod()
    data class Cheque(val cardNumber: String, val expiryDate: String, val cvv: String) : PaymentMethod()
    data class Cash(val cardNumber: String, val expiryDate: String, val cvv: String) : PaymentMethod()
}