package com.csplmrepair.microtek.data.model

import com.csplmrepair.microtek.ui.utils.ChildType
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class DummySerialModel(
    @SerializedName("status")
    @Expose
    var status: String? = null,

    @SerializedName("msgg")
    @Expose
    var msg: String? = null,

    @SerializedName("partcode")
    @Expose
    var partcode: String? = null,

    @SerializedName("dsrno")
    @Expose
    var dsrNo: String? = null,

    @SerializedName("job_no")
    @Expose
    var jobNo: String? = null,
    var childPos: Int = -1,

    var childType: ChildType? = null
)


