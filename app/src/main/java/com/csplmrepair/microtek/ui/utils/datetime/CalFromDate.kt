package com.csplmrepair.microtek.ui.utils.datetime

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.Objects
import java.util.concurrent.TimeUnit
import kotlin.math.abs


/*NC = Not Calculated*/
private var warrantyStatus= "NC"
private var warrantyBalDays= "NC"
private var error= "NA"
val DopMfdIsNotFound= "WTY Status can't be cal - DOP and MFd is 0000-00-00 Or Empty"
val Mfd_Strictly_Apllied= "Wty Status Strictly from MFD"


fun getWtyStatus() = warrantyStatus
fun getWtyBalDays() = warrantyBalDays
fun getError() = error

fun isWtyStatusIn(): Boolean = warrantyStatus=="IN"




@RequiresApi(Build.VERSION_CODES.O)
fun psDPlusDaysIsWtyOUT(date: String, days: Long, openDate: String): Boolean {
    val baseDate = LocalDate.parse(date)
    val newDate = baseDate.plusDays(days)
    val open = LocalDate.parse(openDate)

    return open.isAfter(newDate)
}

@RequiresApi(Build.VERSION_CODES.O)
fun plusDaysToDate(date: String, days: Long): String?{
    val baseDate = LocalDate.parse(date)
    val newDate = baseDate.plusDays(days)

    return newDate.format(dateDateTimeFormatter())
}

@RequiresApi(Build.VERSION_CODES.O)
fun getWtyDays(mgf: String, mgf_ex: String): String{

    try {

        val endDate = LocalDate.parse(mgf_ex)
        val startDate = LocalDate.parse(mgf)

        return ChronoUnit.DAYS.between(startDate, endDate).toString()
    }
    catch (e: Exception) {
        Log.d("TEST_TAG", "Catch Exception CalWtyStatus: ${e.message}")
        return ""
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun isWtyChanged(isDopChanged: Boolean, dop:String, mfd:String, dateAfter3MonthFromMfd:String, wtyDays:String, openDate: String):Boolean =
    calculateWtyOpenDate(isDopChanged, dop, mfd, dateAfter3MonthFromMfd, wtyDays, openDate)

@RequiresApi(Build.VERSION_CODES.O)
private fun calculateWtyOpenDate(isDopChanged: Boolean, dop:String, mfd:String, dateAfter3MonthFromMfd:String, wtyDays:String, openDate: String): Boolean{

    if(openDate.isEmpty()){
        val today = LocalDate.now().format(dateDateTimeFormatter())
        return isDopChanged(isDopChanged,dop, mfd, dateAfter3MonthFromMfd,wtyDays,today)
    }

    return isDopChanged(isDopChanged,dop, mfd, dateAfter3MonthFromMfd,wtyDays,openDate)
}



@RequiresApi(Build.VERSION_CODES.O)
private fun isDopChanged(isDopChanged: Boolean, dop:String, mfd:String, dateAfter3MonthFromMfd:String, wtyDays:String, openDate: String): Boolean {

    return if (isDopChanged) fromDop(mfd,dop,dateAfter3MonthFromMfd,wtyDays)
    else {
        if(dop.isEmpty() || dop == "0000-00-00") { fromMfd(mfd,dateAfter3MonthFromMfd,wtyDays); } else { fromDop(mfd,dop,dateAfter3MonthFromMfd,wtyDays) }
    }

}

@RequiresApi(Build.VERSION_CODES.O)
private fun fromDop(mfd: String, dop:String, dateAfter3MonthFromMfd:String, wtyDays:String): Boolean{

    if(mfd.isNotEmpty() && mfd != "0000-00-00"){

        val isWtyStatusChanged = calWtyStatusFromMdfEx(mfd,dateAfter3MonthFromMfd,wtyDays);

        if(isWtyINAndDopNotEmpty(isWtyStatusChanged,dop)){
            return calWtyStatusFromDOP(dop,wtyDays)
        }

        error = Mfd_Strictly_Apllied
        return false
    }
    else{

        return calWtyStatusFromDOP(dop,wtyDays)
    }
}
@RequiresApi(Build.VERSION_CODES.O)
private fun fromMfd(mfd: String, dateAfter3MonthFromMfd: String, wtyDays: String): Boolean {
    if(dateAfter3MonthFromMfd.isNotEmpty()){
        return calWtyStatusFromMdfEx(mfd,dateAfter3MonthFromMfd,wtyDays)
    }
    else if(mfd.isNotEmpty()){
        val dateAfter3Month = dateSimpleDateFormat().format(getAfterDate(mfd,3,3,0))
        return calWtyStatusFromMdfEx(mfd,dateAfter3Month,wtyDays)
    }

    error = DopMfdIsNotFound
    return false
}

private fun isWtyINAndDopNotEmpty(isWtyStatusChanged: Boolean, dop: String): Boolean {
    return  isWtyStatusChanged && isWtyStatusIn() && dop.isNotEmpty()
}

@RequiresApi(Build.VERSION_CODES.O)
private fun calWtyStatusFromMdfEx(mgf: String, mgf_ex: String, wtyDays:String): Boolean{
    try {

        val currentDate = LocalDate.now().format(dateDateTimeFormatter())

        val endDate = LocalDate.parse(mgf_ex)
        val startDate = LocalDate.parse(currentDate)

        if (endDate.isBefore(startDate)) {
            updateWtyStatusAndBalDays("OUT", "0")
        }
        else {
            val remainDays = ChronoUnit.DAYS.between(startDate, endDate)
            updateWtyStatusAndBalDays("IN", remainDays.toString())
        }

        return true
    }
    catch (e: Exception) {
        Log.d("TEST_TAG", "Catch Exception CalWtyStatus: ${e.message}");
        error = "CatchException CalWtyStatusFromMFD "+e.message.toString();
        return false
    }

}

@RequiresApi(Build.VERSION_CODES.O)
private fun calWtyStatusFromDOP(dop: String, wtyDays:String): Boolean{
    try {

        val currentDate = LocalDate.now().format(dateDateTimeFormatter())

        val endDate = LocalDate.parse(dop, dateDateTimeFormatter()).plusDays(wtyDays.toLong())
        val startDate = LocalDate.parse(currentDate)

        if (endDate.isBefore(startDate)) {
            updateWtyStatusAndBalDays("OUT", "0")
        }
        else {
            val remainDays = ChronoUnit.DAYS.between(startDate, endDate)
            updateWtyStatusAndBalDays("IN", remainDays.toString())
        }

        return true
    }
    catch (e: Exception) { Log.d("TEST_TAG", "Catch Exception CalWtyStatusFromDOP2: ${e.message}"); error = "CatchException CalWtyStatusFromDOP2 "+e.message.toString(); return false }

}

private fun calWtyStatusFromDop(dop: String,openDate: String,wtyDays:String): Boolean{
    try {

        val formatter = SimpleDateFormat("yyyy-MM-dd")
        val date2 = formatter.parse(dop)
        val date1 = formatter.parse(openDate)

        val dateCurrent = Objects.requireNonNull<Date?>(date1).time
        val dateBeforeInMs = Objects.requireNonNull<Date?>(date2).time

        val timeDiff = abs((dateBeforeInMs - dateCurrent).toDouble()).toLong()


        val daysDiff = TimeUnit.DAYS.convert(timeDiff, TimeUnit.MILLISECONDS)

        val a1 = daysDiff.toString()

        var lesedate = 0

        if (wtyDays.toInt() >= a1.toInt()) {
            lesedate = wtyDays.toInt() - a1.toInt()
        }

        val billingDate = a1.toInt()
        val wtyDays = wtyDays.toInt()

        if (billingDate <= wtyDays) {
            updateWtyStatusAndBalDays("IN",lesedate.toString())
        } else {
            updateWtyStatusAndBalDays("OUT",lesedate.toString());
        }


        return true
    }
    catch (e: Exception) {
        Log.d("TEST_TAG", "Catch Exception CalWtyStatus: ${e.message}")
        error = "CatchException CalWtyStatusFromDOP "+e.message.toString()
        return false
    }
}

private fun updateWtyStatusAndBalDays(wtyStatus: String, wtyBalDays: String) {
    warrantyStatus = wtyStatus
    warrantyBalDays = wtyBalDays

    Log.d("TEST_TAG", "CalWtyStatus: WtyStatus=$wtyStatus")
    Log.d("TEST_TAG", "CalWtyStatus: WtyBalDays$wtyBalDays")
}


fun calculateUnderAging(firstDate: String, openDate: String): String? {
    return try {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        val first = formatter.parse(firstDate)
        val open = formatter.parse(openDate)

        // Add firstDate (in days) to openDate
        val calendar = Calendar.getInstance()
        calendar.time = open!!

        val firstCalendar = Calendar.getInstance()
        firstCalendar.time = first!!

        val daysToAdd = firstCalendar.get(Calendar.DAY_OF_YEAR)

        calendar.add(Calendar.DAY_OF_YEAR, daysToAdd)

        // Return updated date as String
        formatter.format(calendar.time)

    } catch (e: Exception) {
        Log.d("TEST_TAG", "Exception in calculateUnderAging: ${e.message}")
        null
    }



}
