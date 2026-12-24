package com.csplmrepair.microtek.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class SharedPere {


    companion object{

        private lateinit var mySharedPref: SharedPreferences

        fun getInstance(context: Context) {
            if (!::mySharedPref.isInitialized) {
                mySharedPref = context.getSharedPreferences("filename", Context.MODE_PRIVATE)
            }
        }

        fun setBaseUrl(baseUrl: String?) {
            mySharedPref.edit {
                putString("base_url",baseUrl)
            }
        }

        fun getBaseUrl(): String {
            return mySharedPref.getString("base_url", "") ?: ""
        }

    }






}