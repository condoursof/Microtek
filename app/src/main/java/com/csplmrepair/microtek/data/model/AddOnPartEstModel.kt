package com.csplmrepair.microtek.data.model

data class AddOnPartEstModel(
    val jobDetailModel: JobDetailModel?=null,
    val inventorStockList: List<InventorStockModel>?=null,
)
