package com.csplmrepair.microtek.ui.service.complaints.pending.addon.part

import android.util.Log
import com.csplmrepair.microtek.data.model.JobDetailModel
import org.json.JSONArray
import org.json.JSONObject

fun getServiceCharge(jobDetailModel:JobDetailModel): String? {
    if(false) return "0.00"
    if(jobDetailModel.serviceCharge.isNullOrEmpty()) return jobDetailModel.serviceChargeExt
    return jobDetailModel.serviceCharge
}

object JsonSaver {

    private var mSaveArrayString: String = ""
    val getSaveArrayString: String get() = mSaveArrayString

    fun setSaveJson(saveJson: JSONObject) {
       this.mSaveArrayString = ""
       this.mSaveArrayString = JSONArray().put(saveJson).toString()
       Log.e("JsonSaverRRRR", "setSaveJson: ${this.mSaveArrayString}")
    }
}

val modelSaver = object  {

    private var mList: Any? = null

    fun <T> setSaveJson(saveJson: T) {
        mList = saveJson
        Log.e("JsonSaverRRRR", "Saved Json: $saveJson")
    }

    @Suppress("UNCHECKED_CAST")
    fun <T> getSaveJson(): T? {
        return mList as? T
    }

    fun clear() {
        mList = null
    }
}









