package com.csplmrepair.microtek.ui.utils

/*Created by cs07 on 23/1/18.*/

import android.content.Context
import android.util.Log
import android.widget.Toast

object Logging {

    fun showLog(tag: String, message: String) {
        Log.d(tag, message)
    }

    fun showLongToast(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun showShortToast(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

}