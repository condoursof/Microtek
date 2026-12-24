package com.csplmrepair.microtek.ui.utils.validation

sealed class ValidationResult {
    object Valid : ValidationResult()
    data class Invalid(val title: String="",val message: String="")  : ValidationResult()
}