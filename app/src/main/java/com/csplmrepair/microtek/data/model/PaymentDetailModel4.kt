package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import javax.annotation.processing.Generated

class PaymentDetailModel4(
    @SerializedName("status")
    @Expose
    var status: String? = null,

    @SerializedName("id")
@Expose
var id: String? = null,

@SerializedName("order_id")
@Expose
var orderId: String? = null,

@SerializedName("payment_links")
@Expose
var paymentLinks: PaymentLinks? = null,

@SerializedName("sdk_payload")
@Expose
var sdkPayload: SdkPayload? = null,

@SerializedName("order_expiry")
@Expose
var orderExpiry: String? = null,

@SerializedName("payment_gateway_response")
@Expose
var paymentGatewayResponse: PaymentGatewayResponse? = null

){


    @Generated("jsonschema2pojo")
    inner class Payload {
        @SerializedName("firstName")
        @Expose
        var firstName: String? = null

        @SerializedName("clientId")
        @Expose
        var clientId: String? = null

        @SerializedName("customerId")
        @Expose
        var customerId: String? = null

        @SerializedName("displayBusinessAs")
        @Expose
        var displayBusinessAs: String? = null

        @SerializedName("orderId")
        @Expose
        var orderId: String? = null

        @SerializedName("returnUrl")
        @Expose
        var returnUrl: String? = null

        @SerializedName("currency")
        @Expose
        var currency: String? = null

        @SerializedName("customerEmail")
        @Expose
        var customerEmail: String? = null

        @SerializedName("customerPhone")
        @Expose
        var customerPhone: String? = null

        @SerializedName("service")
        @Expose
        var service: String? = null

        @SerializedName("description")
        @Expose
        var description: String? = null

        @SerializedName("environment")
        @Expose
        var environment: String? = null

        @SerializedName("lastName")
        @Expose
        var lastName: String? = null

        @SerializedName("merchantId")
        @Expose
        var merchantId: String? = null

        @SerializedName("amount")
        @Expose
        var amount: String? = null

        @SerializedName("clientAuthTokenExpiry")
        @Expose
        var clientAuthTokenExpiry: String? = null

        @SerializedName("clientAuthToken")
        @Expose
        var clientAuthToken: String? = null

        @SerializedName("action")
        @Expose
        var action: String? = null

        @SerializedName("collectAvsInfo")
        @Expose
        var collectAvsInfo: Boolean = false
    }

    @Generated("jsonschema2pojo")
    inner class PaymentGatewayResponse {
        @SerializedName("resp_code")
        @Expose
        var respCode: Any? = null

        @SerializedName("rrn")
        @Expose
        var rrn: String? = null

        @SerializedName("created")
        @Expose
        var created: String? = null

        @SerializedName("epg_txn_id")
        @Expose
        var epgTxnId: String? = null

        @SerializedName("resp_message")
        @Expose
        var respMessage: Any? = null

        @SerializedName("auth_id_code")
        @Expose
        var authIdCode: Any? = null

        @SerializedName("txn_id")
        @Expose
        var txnId: Any? = null

        @SerializedName("network_error_message")
        @Expose
        var networkErrorMessage: Any? = null

        @SerializedName("network_error_code")
        @Expose
        var networkErrorCode: Any? = null

        @SerializedName("arn")
        @Expose
        var arn: Any? = null

        @SerializedName("gateway_merchant_id")
        @Expose
        var gatewayMerchantId: String? = null

        @SerializedName("eci")
        @Expose
        var eci: Any? = null

        @SerializedName("auth_ref_num")
        @Expose
        var authRefNum: Any? = null

        @SerializedName("umrn")
        @Expose
        var umrn: Any? = null

        @SerializedName("current_blocked_amount")
        @Expose
        var currentBlockedAmount: Any? = null

        @SerializedName("payer_ifsc")
        @Expose
        var payerIfsc: Any? = null

        @SerializedName("xid")
        @Expose
        var xid: Any? = null

        @SerializedName("cvv_check")
        @Expose
        var cvvCheck: Any? = null
    }

    @Generated("jsonschema2pojo")
    inner class PaymentLinks {
        @SerializedName("web")
        @Expose
        var web: String? = null

        @SerializedName("expiry")
        @Expose
        var expiry: String? = null
    }


    @Generated("jsonschema2pojo")
    inner class SdkPayload {
        @SerializedName("requestId")
        @Expose
        var requestId: String? = null

        @SerializedName("service")
        @Expose
        var service: String? = null

        @SerializedName("payload")
        @Expose
        var payload: Payload? = null

        @SerializedName("expiry")
        @Expose
        var expiry: String? = null

        @SerializedName("currTime")
        @Expose
        var currTime: String? = null
    }
}