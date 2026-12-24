package com.csplmrepair.microtek.ui.utils.datetime

import android.app.DatePickerDialog
import android.app.DatePickerDialog.OnDateSetListener
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale


const val APP_DATE_FORMAT_APP = "yyyy-MM-dd"

fun dateSimpleDateFormat():SimpleDateFormat = SimpleDateFormat(APP_DATE_FORMAT_APP, Locale.getDefault())

@RequiresApi(Build.VERSION_CODES.O)
fun dateDateTimeFormatter():DateTimeFormatter = DateTimeFormatter.ofPattern(APP_DATE_FORMAT_APP)

fun getAfterDate( mfd: String, years: Int, months: Int, days: Int): Date {

    val baseDate = dateSimpleDateFormat().parse(mfd)

    val calendar = Calendar.getInstance()
    if (baseDate != null) {
        calendar.time = baseDate
        calendar.add(Calendar.YEAR, years)
        calendar.add(Calendar.MONTH, months)
        calendar.add(Calendar.DAY_OF_MONTH, days)

        return calendar.time
    }

    return Date()
}


fun getAfterDate(afterNumberOfYears: Int, afterNumberOfMonths: Int, afterNumberOfDays: Int): Date {

    val calendar = Calendar.getInstance()

    calendar.add(Calendar.YEAR, afterNumberOfYears)
    calendar.add(Calendar.MONTH, afterNumberOfMonths)
    calendar.add(Calendar.DAY_OF_MONTH, afterNumberOfDays)

    return calendar.time
}

sealed class MinMaxDateFrom{
    object NoNeed: MinMaxDateFrom()
    object CalenderInstance: MinMaxDateFrom()
    data class DynamicDate(val date: Date): MinMaxDateFrom()
}

data class DateRestrictionsAndSettingConfig(
   val restrictMinDate: MinMaxDateFrom?=null,
   val plusDaysInMinRestrictDate: Int=0,
   val restrictMaxDate: MinMaxDateFrom?=null,
   val plusDaysInMaxRestrictDate: Int=0,
   val alreadySelectedDate: String? = "",
)

fun pickDate(
    context: Context,
    config: DateRestrictionsAndSettingConfig,
    onDateSelected: (String) -> Unit
) {

    val(restrictMinDate, plusDaysInMinRestrictDate, restrictMaxDate, plusDaysInMaxRestrictDate, alreadySelectedDate) = config

    val calendar = Calendar.getInstance()

    if (!alreadySelectedDate.isNullOrEmpty() && alreadySelectedDate!="0000-00-00" ) { calendar.time = dateSimpleDateFormat().parse(alreadySelectedDate)!! }

    val listener = OnDateSetListener { _, year, month, day ->
        val selectedDate = "$year-${month + 1}-$day"
        onDateSelected(selectedDate)
    }

    val dialog = DatePickerDialog(
        context,
        listener,
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    restrictMinDate.let{
        if(it==null) return@let
        if(it is MinMaxDateFrom.DynamicDate){ setMaxMin(true, plusDaysInMinRestrictDate, dialog, it.date) }
        else{ setMaxMin(true, plusDaysInMinRestrictDate, dialog) }
    }

    restrictMaxDate.let {
        if(it==null) return@let
        if(it is MinMaxDateFrom.DynamicDate){ setMaxMin(false, plusDaysInMaxRestrictDate, dialog, it.date) }
        else{ setMaxMin(false, plusDaysInMaxRestrictDate, dialog) }
    }

    dialog.show()
}

fun isValidString(str: String?): String{
    if(str!=null && str.isNotEmpty() && str != "NA" && str != "null" && str!="na" && str !="Na"){
       return str
    }
    return "";
}
@RequiresApi(Build.VERSION_CODES.O)
fun pickDateUsingModernAPILocal(
    context: Context,
    todayDate: String,
    config: DateRestrictionsAndSettingConfig,
    onDateSelected: (String) -> Unit
) {
    val (
        restrictMinDate,
        plusDaysInMinRestrictDate,
        restrictMaxDate,
        plusDaysInMaxRestrictDate,
        alreadySelectedDate
    ) = config

    val formatter = DateTimeFormatter.ISO_LOCAL_DATE
    val zoneId = ZoneId.systemDefault()

    val initialDate: LocalDate =
        alreadySelectedDate
            ?.takeIf { it.isNotEmpty() }
            ?.takeIf { it!="0000-00-00" }
            ?.let { LocalDate.parse(it, formatter) }
            ?: LocalDate.now()

    val listener = OnDateSetListener { _, year, month, day ->
        val selectedDate = LocalDate.of(year, month + 1, day)
        onDateSelected(selectedDate.format(formatter))
    }

    val dialog = DatePickerDialog(
        context,
        listener,
        initialDate.year,
        initialDate.monthValue - 1,
        initialDate.dayOfMonth
    )

    if(restrictMinDate is MinMaxDateFrom.DynamicDate || restrictMinDate is MinMaxDateFrom.CalenderInstance){
        restrictMinDate?.let {

            val baseDate = getBaseDate(it,todayDate)

            val minDate = baseDate.plusDays(plusDaysInMinRestrictDate.toLong())

            dialog.datePicker.minDate = minDate
                .atStartOfDay(zoneId)
                .toInstant()
                .toEpochMilli()
        }
    }


    restrictMaxDate?.let {

        val baseDate = getBaseDate(it,todayDate)

        val maxDate = baseDate.plusDays(plusDaysInMaxRestrictDate.toLong())
        dialog.datePicker.maxDate = maxDate.atStartOfDay(zoneId).toInstant().toEpochMilli()

    }

    dialog.show()
}
@RequiresApi(Build.VERSION_CODES.O)
fun getBaseDate(from: MinMaxDateFrom,todayDate : String): LocalDate{
    return when(from) {
        is MinMaxDateFrom.DynamicDate ->
            from.date
            .toInstant()
            .atZone(ZoneId.systemDefault())
            .toLocalDate()

        else -> {
            return if(todayDate.isEmpty()){
                LocalDate.now()
            }else{
                LocalDate.parse(todayDate, dateDateTimeFormatter())
            }

        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun pickDate(context: Context, alreadySelectedDate: String? = "", onDateSelected: (String) -> Unit) {

    val calendar = Calendar.getInstance()

    if (!alreadySelectedDate.isNullOrEmpty()) { calendar.time = dateSimpleDateFormat().parse(alreadySelectedDate)!! }

    val listener = OnDateSetListener { _, year, month, day ->
        val selectedDate = "$year-${month + 1}-$day"
        onDateSelected(selectedDate)
    }

    val dialog = DatePickerDialog(
        context,
        listener,
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    dialog.show()

}


private fun setMaxMin(isMin: Boolean, addDays: Int, dialog:DatePickerDialog,dynamicDate: Date?=null){

    val date = Calendar.getInstance()

    if (dynamicDate != null) {
        date.setTime(dynamicDate)
    }

    date.add(Calendar.DAY_OF_MONTH, addDays)

    if(isMin){
        dialog.datePicker.minDate = date.timeInMillis
    }else{
        dialog.datePicker.maxDate = date.timeInMillis
    }

}











