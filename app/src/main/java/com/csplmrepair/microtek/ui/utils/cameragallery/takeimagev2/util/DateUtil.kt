package com.csplmrepair.microtek.ui.utils.cameragallery.takeimagev2.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DateUtil {

    private val DEFAULT_DATE_FORMAT = "yyyy-MM-dd_HH:mm:ss"

    companion object{
       val obj =DateUtil()
    }

    fun dateTime() :String {
        return SimpleDateFormat(DEFAULT_DATE_FORMAT, Locale.getDefault()).format(Date())
    }


    fun dateTime(format:String) :String {
        return SimpleDateFormat(format, Locale.getDefault()).format(Date())
    }

}