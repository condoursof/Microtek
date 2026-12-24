package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class PaymentDetailModel3(

 @SerializedName("cf_link_id")
    @Expose
    val cfLinkId: String? = null,

    @SerializedName("customer_details")
    @Expose
    val customerDetails: CustomerDetails? = null,

    @SerializedName("enable_invoice")
    @Expose
    val enableInvoice: Boolean = false,

    @SerializedName("entity")
    @Expose
    val entity: String? = null,

    @SerializedName("link_amount")
    @Expose
    val linkAmount: Int = 0,

    @SerializedName("link_amount_paid")
    @Expose
    val linkAmountPaid: Int = 0,

    @SerializedName("link_auto_reminders")
    @Expose
    val linkAutoReminders: Boolean = false,

    @SerializedName("link_created_at")
    @Expose
    val linkCreatedAt: String? = null,

    @SerializedName("link_currency")
    @Expose
    val linkCurrency: String? = null,

    @SerializedName("link_expiry_time")
    @Expose
    val linkExpiryTime: String? = null,

    @SerializedName("link_id")
    @Expose
    val linkId: String? = null,

    @SerializedName("link_meta")
    @Expose
    val linkMeta: LinkMeta? = null,

    @SerializedName("link_minimum_partial_amount")
    @Expose
    val linkMinimumPartialAmount: Any? = null,

    @SerializedName("link_notes")
    @Expose
    val linkNotes: LinkNotes? = null,

    @SerializedName("link_notify")
    @Expose
    val linkNotify: LinkNotify? = null,

    @SerializedName("link_partial_payments")
    @Expose
    val linkPartialPayments: Boolean = false,

    @SerializedName("link_purpose")
    @Expose
    val linkPurpose: String? = null,

    @SerializedName("link_qrcode")
    @Expose
    val linkQrcode: String? = null,

    @SerializedName("link_status")
    @Expose
    val linkStatus: String? = null,

    @SerializedName("link_url")
    @Expose
    val linkUrl: String? = null,

    @SerializedName("order_splits")
    @Expose
    val orderSplits: List<Any>? = null,

    @SerializedName("terms_and_conditions")
    @Expose
    val termsAndConditions: String? = null,

    @SerializedName("thank_you_msg")
    @Expose
    val thankYouMsg: String? = null
) {

    data class CustomerDetails(

        @SerializedName("customer_name")
        @Expose
        val customerName: String? = null,

        @SerializedName("country_code")
        @Expose
        val countryCode: String? = null,

        @SerializedName("customer_phone")
        @Expose
        val customerPhone: String? = null,

        @SerializedName("customer_email")
        @Expose
        val customerEmail: String? = null
    )

    data class LinkMeta(

        @SerializedName("notify_url")
        @Expose
        val notifyUrl: String? = null,

        @SerializedName("payment_methods")
        @Expose
        val paymentMethods: String? = null,

        @SerializedName("return_url")
        @Expose
        val returnUrl: String? = null,

        @SerializedName("upi_intent")
        @Expose
        val upiIntent: String? = null
    )

    class LinkNotes(
        // Empty for now, can add fields if required in future
    )

    data class LinkNotify(

        @SerializedName("send_email")
        @Expose
        val sendEmail: Boolean = false,

        @SerializedName("send_sms")
        @Expose
        val sendSms: Boolean = false
    )
}



