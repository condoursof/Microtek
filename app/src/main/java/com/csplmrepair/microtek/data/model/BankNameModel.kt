package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName


class BankNameModel(
    @SerializedName("name") @Expose val name: String? = null,
    @SerializedName("bank_id") @Expose val bankId: String? = null
) {
    override fun toString(): String = name ?: ""
}
