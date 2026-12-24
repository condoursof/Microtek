package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import javax.annotation.processing.Generated


data class PaymentDetailModel2(
    @SerializedName("cf_link_id")
                                @Expose
                                var cfLinkId: String? = null,

    @SerializedName("customer_details")
@Expose
var customerDetails: CustomerDetails? = null,

@SerializedName("enable_invoice")
@Expose
var enableInvoice: Boolean = false,

@SerializedName("entity")
@Expose
var entity: String? = null,

@SerializedName("link_amount")
@Expose
var linkAmount: Int = 0,

@SerializedName("link_amount_paid")
@Expose
var linkAmountPaid: Int = 0,

@SerializedName("link_auto_reminders")
@Expose
var linkAutoReminders: Boolean = false,

@SerializedName("link_created_at")
@Expose
var linkCreatedAt: String? = null,

@SerializedName("link_currency")
@Expose
var linkCurrency: String? = null,

@SerializedName("link_expiry_time")
@Expose
var linkExpiryTime: String? = null,

@SerializedName("link_id")
@Expose
var linkId: String? = null,

@SerializedName("link_meta")
@Expose
var linkMeta: LinkMeta? = null,

@SerializedName("link_minimum_partial_amount")
@Expose
var linkMinimumPartialAmount: Any? = null,

@SerializedName("link_notes")
@Expose
var linkNotes: LinkNotes? = null,

@SerializedName("link_notify")
@Expose
var linkNotify: LinkNotify? = null,

@SerializedName("link_partial_payments")
@Expose
var linkPartialPayments: Boolean = false,

@SerializedName("link_purpose")
@Expose
var linkPurpose: String? = null,

@SerializedName("link_qrcode")
@Expose
var linkQrcode: String? = null,

@SerializedName("link_status")
@Expose
var linkStatus: String? = null,

@SerializedName("link_url")
@Expose
var linkUrl: String? = null,

@SerializedName("order_splits")
@Expose
var orderSplits: MutableList<Any?>? = null,

@SerializedName("terms_and_conditions")
@Expose
var termsAndConditions: String? = null,

@SerializedName("thank_you_msg")
@Expose
var thankYouMsg: String? = null
){


    @Generated("jsonschema2pojo")
    class CustomerDetails {
        @SerializedName("customer_name")
        @Expose
        var customerName: String? = null

        @SerializedName("country_code")
        @Expose
        var countryCode: String? = null

        @SerializedName("customer_phone")
        @Expose
        var customerPhone: String? = null

        @SerializedName("customer_email")
        @Expose
        var customerEmail: String? = null
    }

    @Generated("jsonschema2pojo")
    class LinkMeta {
        @SerializedName("notify_url")
        @Expose
        var notifyUrl: String? = null

        @SerializedName("payment_methods")
        @Expose
        var paymentMethods: String? = null

        @SerializedName("return_url")
        @Expose
        var returnUrl: String? = null

        @SerializedName("upi_intent")
        @Expose
        var upiIntent: String? = null
    }


    @Generated("jsonschema2pojo")
    class LinkNotes {}

    class LinkNotify {
        @SerializedName("send_email")
        @Expose
        var sendEmail: Boolean = false

        @SerializedName("send_sms")
        @Expose
        var sendSms: Boolean = false
    }

}

