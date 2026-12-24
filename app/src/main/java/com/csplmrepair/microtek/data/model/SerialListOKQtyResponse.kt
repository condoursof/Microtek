package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.SerializedName

data class SerialListOKQtyResponse(
    @SerializedName("sr_no")
    private var _srNo: String?=null,

    @SerializedName("partcode")
    private var _partcode: String?=null,

    @SerializedName("stock_type")
    private var _stockType: String?=null,


){

    var srNo: String?
        get() = _srNo
        set(value) {
            _srNo = value
        }

    var partcode: String?
        get() = _partcode
        set(value) {
            _partcode = value
        }

    var stockType: String?
        get() = _stockType
        set(value) {
            _stockType = value
        }



}