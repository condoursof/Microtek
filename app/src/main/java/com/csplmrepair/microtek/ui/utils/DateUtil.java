package com.csplmrepair.microtek.ui.utils;

import android.util.Log;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateUtil {
    public static String formateDate(String date_time) {

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                LocalDateTime localDateTime = LocalDateTime.parse(date_time, formatter);
                return localDateTime.format(formatter);
            } catch (Exception e) {
                Log.e("DateTimeError", "Error parsing date (Oreo+): " + e.getMessage());
                return date_time; // Return original string if parsing fails
            }
        } else {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                Date date = sdf.parse(date_time);
                return sdf.format(date);
            } catch (ParseException e) {
                Log.e("DateTimeError", "Error parsing date (Legacy): " + e.getMessage());
                return date_time;
            }
        }
    }

    public static String formateDate(String date_time,String pattern) {

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
                LocalDateTime localDateTime = LocalDateTime.parse(date_time, formatter);
                return localDateTime.format(formatter);
            } catch (Exception e) {
                Log.e("DateTimeError", "Error parsing date (Oreo+): " + e.getMessage());
                return date_time; // Return original string if parsing fails
            }
        } else {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.getDefault());
                Date date = sdf.parse(date_time);
                return sdf.format(date);
            } catch (ParseException e) {
                Log.e("DateTimeError", "Error parsing date (Legacy): " + e.getMessage());
                return date_time;
            }
        }
    }

    public static boolean isTimeOut(String startDate, String endDate) {

        // Start date equals and greater  to end date. its considered as time is out

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

        Date start,end;

        try
        {
            start = sdf.parse(startDate);
            end = sdf.parse(endDate);

            if(start==null || end==null) return true;

            if(start.equals(end)) return true;
            if(start.after(end)) return true;
        }
        catch(ParseException e) { Log.e("DateTimeError", "Error parsing date: " + e.getMessage());}


        return false;

    }

    public static boolean isTimeOut(String startDate, String endDate, String format) {

        // Start date equals and greater  to end date. its considered as time is out

        SimpleDateFormat sdf = new SimpleDateFormat(format, Locale.getDefault());

        Date start,end;

        try
        {
            start = sdf.parse(startDate);
            end = sdf.parse(endDate);

            if(start==null || end==null) return true;

            if(start.equals(end)) return true;

            if(start.after(end)) return true;
        }
        catch(ParseException e) { Log.e("DateTimeError", "Error parsing date: " + e.getMessage());}


        return false;

    }
    public static String calculate24HoursLater(String dateTime) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        try {

            Date date = sdf.parse(dateTime);

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(Calendar.HOUR, 24);

            return sdf.format(calendar.getTime());

        } catch (ParseException e) {
            return "Invalid date/time format";
        }
    }

    public static String calculate1HoursLater(String dateTime) {

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

        try {

            Date date = sdf.parse(dateTime);

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(Calendar.HOUR, 1);

            return sdf.format(calendar.getTime());

        } catch (ParseException e) {
            return "Invalid date/time format";
        }
    }

    public static String calculate24HoursLater(String dateTime,String pattern) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        try {

            Date date = sdf.parse(dateTime);

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(Calendar.HOUR, 24);

            return sdf.format(calendar.getTime());

        } catch (ParseException e) {
            return "Invalid date/time format";
        }
    }
}
