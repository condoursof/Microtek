package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class GstDTO(
 @SerializedName("status")
 @Expose
 var status: String? = null,

 @SerializedName("msgg")
@Expose
var msgg: String? = null,

@SerializedName("cust_typ")
@Expose
var custTyp: String? = null,

@SerializedName("trade_name")
@Expose
var tradeName: String? = null,

@SerializedName("principal_address")
@Expose
var principalAddress: String? = null,

@SerializedName("pincode")
@Expose
var pincode: String? = null,

@SerializedName("city_id")
@Expose
var cityId: String? = null,

@SerializedName("city_name")
@Expose
var cityName: String? = null,

@SerializedName("state_id")
@Expose
var stateId: String? = null,

@SerializedName("state_name")
@Expose
var stateName: String? = null,

@SerializedName("addresslist")
@Expose
var addressList: List<AddressList>? = null

){

 open class AddressList(
  @SerializedName("address")
  @Expose
  var address: String? = null
 ){

  override fun toString(): String {
   return address!!
  }
 }
}


