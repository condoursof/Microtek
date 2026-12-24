package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName


data class PaymentDetailModel(
    @SerializedName("cart_details")
    @Expose
    var cartDetails: Any? = null,

@SerializedName("cf_order_id")
@Expose
var cfOrderId: String? = null,

@SerializedName("created_at")
@Expose
var createdAt: String? = null,

@SerializedName("customer_details")
@Expose
var customerDetails: CustomerDetails? = null,

@SerializedName("entity")
@Expose
var entity: String? = null,

@SerializedName("order_amount")
@Expose
var orderAmount: Float = 0f,

@SerializedName("order_currency")
@Expose
var orderCurrency: String? = null,

@SerializedName("order_expiry_time")
@Expose
var orderExpiryTime: String? = null,

@SerializedName("order_id")
@Expose
var orderId: String? = null,

@SerializedName("order_meta")
@Expose
var orderMeta: OrderMeta? = null,

@SerializedName("order_note")
@Expose
var orderNote: Any? = null,

@SerializedName("order_splits")
@Expose
var orderSplits: MutableList<Any?>? = null,

@SerializedName("order_status")
@Expose
var orderStatus: String? = null,

@SerializedName("order_tags")
@Expose
var orderTags: Any? = null,

@SerializedName("payment_session_id")
@Expose
var paymentSessionId: String? = null,

@SerializedName("products")
@Expose
var products: Products? = null,

@SerializedName("terminal_data")
@Expose
var terminalData: Any? = null) {

    class CustomerDetails {
        @SerializedName("customer_id")
        @Expose
        var customerId: String? = null

        @SerializedName("customer_name")
        @Expose
        var customerName: String? = null

        @SerializedName("customer_email")
        @Expose
        var customerEmail: String? = null

        @SerializedName("customer_phone")
        @Expose
        var customerPhone: String? = null

        @SerializedName("customer_uid")
        @Expose
        var customerUid: Any? = null
    }


    class OneClickCheckout {
        @SerializedName("enabled")
        @Expose
        var enabled: Boolean = false

        @SerializedName("conditions")
        @Expose
        var conditions: MutableList<Any?>? = null
    }

    class OrderMeta {
        @SerializedName("notify_url")
        @Expose
        var notifyUrl: Any? = null

        @SerializedName("payment_methods")
        @Expose
        var paymentMethods: Any? = null

        @SerializedName("payment_methods_filters")
        @Expose
        var paymentMethodsFilters: Any? = null

        @SerializedName("return_url")
        @Expose
        var returnUrl: String? = null
    }

    class Products {
        @SerializedName("one_click_checkout")
        @Expose
        var oneClickCheckout: OneClickCheckout? = null

        @SerializedName("verify_pay")
        @Expose
        var verifyPay: VerifyPay? = null
    }

    public class VerifyPay {
        @SerializedName("enabled")
        @Expose
        var enabled: Boolean = false

        @SerializedName("conditions")
        @Expose
        var conditions: MutableList<Any?>? = null
    }

}

