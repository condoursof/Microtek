package com.csplmrepair.microtek.ui.stock.serialList

interface StockItemListener {
    fun onOkQtyClick(okQty:String,position:Int,partCode:String)
    fun onFaultyQtyClick(faultyQty:String,position:Int,partCode:String)
}