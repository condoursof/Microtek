package com.csplmrepair.microtek.ui.utils;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.DialogFragment;
import android.os.Bundle;

import java.util.Date;

/*Created by CSPL Android on 9/9/2016*/

public class DatePickerFragment extends DialogFragment {

    DatePickerDialog.OnDateSetListener ondateSet;
    private int year, month, day, mindate = 0;

    public DatePickerFragment() {
    }

    public void setCallBack(DatePickerDialog.OnDateSetListener ondate) {
        ondateSet = ondate;
    }

    @SuppressLint("NewApi")
    @Override
    public void setArguments(Bundle args) {
        super.setArguments(args);
        year = args.getInt("year");
        month = args.getInt("month");
        day = args.getInt("day");
        mindate = args.getInt("mindate");
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {

        DatePickerDialog datePickerDialog = new DatePickerDialog(getActivity(), ondateSet, year, month, day);
        //datePickerDialog.getDatePicker().setMinDate(Calendar.getInstance().getTimeInMillis()-10000);
        //datePickerDialog.getDatePicker().setMinDate(new Date().getTime()-518400000);
        if(mindate > 0){
            datePickerDialog.getDatePicker().setMinDate(new Date().getTime()-(1000*60*60*24*mindate));
        }
        datePickerDialog.getDatePicker().setMaxDate(new Date().getTime());
        return datePickerDialog;
    }
}