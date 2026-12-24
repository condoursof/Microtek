package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class EngStockDTO(

    @SerializedName("partcode")
    @Expose
    private var _partcode: String? = null,


    @SerializedName("partname")
    @Expose
    private var _partname: String? = null,


    @SerializedName("sale_price")
    @Expose
    private var _salePrice: String? = null,


    @SerializedName("sale_price_ext")
    @Expose
    private var _salePriceExt: String? = null,


    @SerializedName("Category")
    @Expose
    private var _category: String? = null,


    @SerializedName("model_id")
    @Expose
    private var _modelId: String? = null,


    @SerializedName("Fresh Qty")
    @Expose
    private var _freshQty: String? = null,


    @SerializedName("Faulty Qty")
    @Expose
    private var _faultyQty: String? = null,


    @SerializedName("salepricegst")
    @Expose
    private var _salePriceGst: String? = null,


    @SerializedName("part_searilized")
    @Expose
    private var _partSerialized: String? = null,


    @SerializedName("part_group")
    @Expose
    private var _partGroup: String? = null,

    @SerializedName("uom")
    @Expose
    private var _uom: String? = null,

    @SerializedName("additional_price")
    @Expose
    private var _additionalPrice: String? = null,

    @SerializedName("job_type")
    @Expose
    private var _jobType: String? = null,

    @SerializedName("rpt_flg")
    @Expose
    private var _rptFlg: String? = null,

    @SerializedName("eng_ok_stock")
    @Expose
    private var _engOkStock: String? = null,


    @SerializedName("repair_under_days")
    @Expose
    private var _repairUnderDays: String? = null,


    @SerializedName("repair_under_days_sr")
    @Expose
    private var _repairUnderDaysSr: String? = null,


    @SerializedName("serialdetails")
    @Expose
    val serialDetail: List<SerialDetail>? = null,

) {

    data class SerialDetail(
        @SerializedName("imei1")
        @Expose
        private var _imei1: String? = null,

        @SerializedName("part")
        @Expose
        private var _part: String? = null,
    ){
        var imei1: String
            get() = _imei1?: ""
            set(value) {
                _imei1 = value
            }

        var part: String
            get() = _part?: ""
            set(value) {
                _part = value
            }

    }

    var partcode: String
        get() = _partcode?: ""
        set(value) {
            _partcode = value
        }

    var partname: String
        get() = _partname?: ""
        set(value) {
            _partname = value
        }

    var salePrice: String
        get() = _salePrice?: ""
        set(value) {
            _salePrice = value
        }

    var salePriceExt: String
        get() = _salePriceExt?: ""
        set(value) {
            _salePriceExt = value
        }

    var category: String
        get() = _category?: ""
        set(value) {
            _category = value
        }

    var modelId: String
        get() = _modelId?: ""
        set(value) {
            _modelId = value
        }

    var freshQty: String
        get() = _freshQty?: ""
        set(value) {
            _freshQty = value
        }

    var faultyQty: String
        get() = _faultyQty?: ""
        set(value) {
            _faultyQty = value
        }

    var salePriceGst: String
        get() = _salePriceGst?: ""
        set(value) {
            _salePriceGst = value
        }

    var partSerialized: String
        get() = _partSerialized?: ""
        set(value) {
            _partSerialized = value
        }

    var partGroup: String
        get() = _partGroup?: ""
        set(value) {
            _partGroup = value
        }

    var uom: String
        get() = _uom?: ""
        set(value) {
            _uom = value
        }

    var additionalPrice: String
        get() = _additionalPrice?: ""
        set(value) {
            _additionalPrice = value
        }

    var jobType: String
        get() = _jobType?: ""
        set(value) {
            _jobType = value
        }

     var rptFlg: String
        get() = _rptFlg?: ""
        set(value) {
            _rptFlg = value
        }

     var engOkStock: String
        get() = _engOkStock?: ""
        set(value) {
            _engOkStock = value
        }

     var repairUnderDays: String
        get() = _repairUnderDays?: ""
        set(value) {
            _repairUnderDays = value
        }

     var repairUnderDaysSr: String
        get() = _repairUnderDaysSr?: ""
        set(value) {
            _repairUnderDaysSr = value
        }


    override fun toString(): String {
        if(partname=="Please Select") return partname
        return " $partname | $partcode"
    }


}