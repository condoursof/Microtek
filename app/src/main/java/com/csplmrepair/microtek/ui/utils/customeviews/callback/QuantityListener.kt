package com.csplmrepair.microtek.ui.utils.customeviews.callback

interface QuantityListener {
    fun bomQty(key: String):Int?
    fun selectedQty(key: String):Int?
    fun quantityDifference(requiredQty: Int, selectedQty: Int): Boolean
}