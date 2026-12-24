package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.SerializedName

data class PaymentStatusDetailModel (

    @SerializedName("job_no"          ) var jobNo          : String? = "",
    @SerializedName("payment_status"  ) var paymentStatus  : String? = "",
    @SerializedName("payment_method"  ) var paymentMethod  : String? = "",
    @SerializedName("txn_id"          ) var txnId          : String? = "",
    @SerializedName("amount"          ) var amount         : String? = "",
    @SerializedName("payment_channel" ) var paymentChannel : String? = "",
    @SerializedName("payment_url_expiry" ) var paymentUrlExpiry : String? = "",
    @SerializedName("txn_date" ) var txnDate : String? = ""

)
