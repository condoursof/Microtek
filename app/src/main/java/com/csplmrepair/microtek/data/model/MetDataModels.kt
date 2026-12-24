package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class MetDataModels(

    @SerializedName("cycle")
    @Expose
    val cycle: String? = null,

    @SerializedName("cycle_no")
    @Expose
    val cycleNo: String? = null,

    @SerializedName("start_date_time")
    @Expose
    val startDateTime: String? = null,

    @SerializedName("end_date_time")
    @Expose
    val endDateTime: String? = null,

    @SerializedName("total_time")
    @Expose
    val totalTime: String? = null,

    @SerializedName("Lowest_Voltage_V")
    @Expose
    val lowVoltage: String? = null,

    @SerializedName("ah")
    @Expose
    val ah: String? = null,

    @SerializedName("update_date")
    @Expose
    val updateDate: String? = null,

    @SerializedName("Start_Voltage_V")
    @Expose
    val startVoltage: String? = null,

    @SerializedName("Average_Current_A")
    @Expose
    val averageCurrent: String? = null,

    @SerializedName("Highest_Voltage_V")
    @Expose
    val highVoltage: String? = null,

    @SerializedName("temperature")
    @Expose
    var temp: String? = null,

    @SerializedName("Average_SOC_per2")
    @Expose
    val endSoc: String? = null,

    @SerializedName("Average_SOC_per1")
    @Expose
    val startSoc: String? = null,


)