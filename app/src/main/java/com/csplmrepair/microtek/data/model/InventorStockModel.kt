package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import javax.annotation.processing.Generated


@Generated("jsonschema2pojo")
data class InventorStockModel(
@SerializedName("partcode")
@Expose
var partcode: String? = null,

@SerializedName("partname")
@Expose
var partname: String? = null,

@SerializedName("sale_price")
@Expose
var salePrice: String? = null,

@SerializedName("sale_price_ext")
@Expose
var salePriceExt: String? = null,

@SerializedName("Category")
@Expose
var category: String? = null,

@SerializedName("model_id")
@Expose
var modelId: String? = null,

@SerializedName("FreshQty")
@Expose
var freshQty: String? = null,

@SerializedName("FaultyQty")
@Expose
var faultyQty: String? = null,

@SerializedName("salepricegst")
@Expose
var salepricegst: String? = null,

@SerializedName("part_searilized")
@Expose
var partSearilized: String? = null,

@SerializedName("part_group")
@Expose
var partGroup: String? = null,

@SerializedName("uom")
@Expose
var uom: String? = null,

@SerializedName("additional_price")
@Expose
var additionalPrice: String? = null,

@SerializedName("job_type")
@Expose
var jobType: String? = null,

@SerializedName("rpt_flg")
@Expose
var rptFlg: String? = null,

@SerializedName("eng_ok_stock")
@Expose
var engOkStock: String? = null,

@SerializedName("repair_under_days")
@Expose
var repairUnderDays: String? = null,

@SerializedName("serialdetails")
@Expose
var serialDetails: List<SerialDetail>? = null,

@SerializedName("repair_under_days_sr")
@Expose
var repairUnderDaysSr: String? = null,) {

    override fun toString(): String {
        if(partname=="Please Select") return partname?:""
        return " ${partname?:""} | ${partcode?:""} "
    }

   data class SerialDetail(
       @SerializedName("imei1")
       @Expose
       val imei1: String? = null,

       @SerializedName("part")
       @Expose
       val part: String? = null,
   )
}