package com.csplmrepair.microtek.ui.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.provider.CallLog;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.ui.service.complaints.pending.batteryRepair.BatteryRepairEdit;
import com.csplmrepair.microtek.ui.service.complaints.pending.inverter.PendingEdit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CallDurationReceiver extends BroadcastReceiver {

    public static String start_time = "", end_time = "";
    RequestQueue requestQueue;

    @Override
    public void onReceive(Context context, Intent intent) {

        try {

            String state = intent.getStringExtra(TelephonyManager.EXTRA_STATE);

            Log.d("CAllTEST", "Phone State = " + state);

            if (TelephonyManager.EXTRA_STATE_OFFHOOK.equals(state)) {

                start_time = new SimpleDateFormat(
                        "HH:mm:ss",
                        Locale.getDefault()
                ).format(new Date());

                Log.d("CAllTEST", "Start Date = " + start_time);

            } else if (TelephonyManager.EXTRA_STATE_IDLE.equals(state)) {

                if (PendingEdit.callsave == 1) {

                    end_time = new SimpleDateFormat(
                            "HH:mm:ss",
                            Locale.getDefault()
                    ).format(new Date());

                    Log.d("CAllTEST", "End Date = " + end_time);

                    LastCall(context);
                }

            } else if (TelephonyManager.EXTRA_STATE_RINGING.equals(state)) {

                Log.d("CAllTEST", "Phone is ringing");

            }

        } catch (Exception e) {
            Log.e("CAllTEST", "Error in onReceive()", e);
        }
    }

    public String LastCall(Context context) {
        PendingEdit.callsave = 2;

        StringBuffer sb = new StringBuffer ();

        Cursor cur = context.getContentResolver().query (CallLog.Calls.CONTENT_URI, null, null, null, android.provider.CallLog.Calls.DATE + " DESC");


        int number = cur.getColumnIndex(CallLog.Calls.NUMBER);
        int duration = cur.getColumnIndex (CallLog.Calls.DURATION);
        int calltype = cur.getColumnIndex (CallLog.Calls.TYPE);
        int a = cur.getColumnIndex (CallLog.Calls.DATE);
        sb.append ("Call Details : \n");

        while (cur.moveToNext ()) {
            String phNumber = cur.getString (number);
            String Type = cur.getString (calltype);
            String callDate = cur.getString (a);

            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String dateString = formatter.format (new Date(Long.parseLong (callDate)));

            SimpleDateFormat formatter1 = new SimpleDateFormat("HH:mm:ss");
            String time = formatter1.format (new Date(Long.parseLong(callDate)));

            SimpleDateFormat formatter2 = new SimpleDateFormat("yyyy-MM-dd");
            String date = formatter2.format(new Date(Long.parseLong (callDate)));

            String _callDuration = PendingEdit.callDuration == null ? BatteryRepairEdit.callDuration : PendingEdit.callDuration;

            if (phNumber.equals(_callDuration)) {
                try {
                    if (Type.equals("2")){

                        String callDuration = secondsToTimeString (Long.parseLong (cur.getString (duration)));

                        try {
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                LocalTime time1 = LocalTime.parse (callDuration);
                                LocalTime updateTime = LocalTime.parse (end_time);
                                LocalTime startTime1 = updateTime.minusHours (time1.getHour ()).minusMinutes (time1.getMinute ()).minusSeconds (time1.getSecond ());
                                start_time = String.valueOf(startTime1);
                            }
                        } catch (Exception e) {
                            e.printStackTrace ();
                        }

                        if(start_time.isEmpty()){
                            try {
                                Calendar calendar = Calendar.getInstance();
                                SimpleDateFormat mdformat = new SimpleDateFormat("HH:mm:ss");
                                start_time = mdformat.format(calendar.getTime());
                            }catch (Exception ee){
                            }

                        }

                        JSONObject jsonObject = new JSONObject ();

                        if (duration != 0) {
                            try {
                                SharedPrefs sharedPrefs = new SharedPrefs (context);
                                jsonObject.put ("call_duration", callDuration);
                                jsonObject.put ("start_time", start_time);
                                jsonObject.put ("end_time", end_time);
                                jsonObject.put ("job_no", PendingEdit.call_jobno);
                                jsonObject.put ("eng_id", sharedPrefs.getEngId ());
                                jsonObject.put ("call_time", time);
                                jsonObject.put ("call_date", date);
                                Log.d("CAllTEST",""+jsonObject.toString());
                                postCallData (context, jsonObject);
                            } catch (JSONException e) {
                                e.printStackTrace ();
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace ();

                }
            }
            sb.append ("\nPhone Number:" + phNumber);
            break;
        }
        cur.close ();
        String str = sb.toString ();
        return str;
    }

    private void postCallData(Context context, JSONObject map) {
        PendingEdit.callsave = 2;
        requestQueue = Volley.newRequestQueue (context);
        if (NetUtils.checkConnection (context)) {
            JSONArray jsonArray = new JSONArray ();
            jsonArray.put (map);
            StringRequest request = new StringRequest (Request.Method.POST, SharedPere.Companion.getBaseUrl()+WebApi.calllog, response -> {

                if (response != null) {
                    try {
                        JSONArray jsonArray1 = new JSONArray (response);
                        for (int i = 0; i < jsonArray1.length (); i++) {
                            JSONObject jsonObject = jsonArray1.getJSONObject (i);
                            if (jsonObject.has ("status")) {
                                String status = jsonObject.getString ("status");
                                String msg = jsonObject.getString("msg");
                                if (status.equals ("1")) {
                                    Toast.makeText (context, ""+msg, Toast.LENGTH_SHORT).show ();
                                } else {
                                    Toast.makeText (context, ""+msg, Toast.LENGTH_SHORT).show ();
                                }
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace ();
                    }
                }
            }, error -> {
                Toast.makeText (context, " ", Toast.LENGTH_LONG).show ();
            }) {
                @Override
                protected Map<String, String> getParams() {
                    HashMap<String, String> map = new HashMap<> ();
                    map.put ("callJSON", jsonArray.toString ());
                    return map;
                }
            };
            request.setRetryPolicy (new DefaultRetryPolicy (
                    (1000 * 60) * 5,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add (request);
            requestQueue.getCache ().clear ();

        } else {
           //  Toast.makeText(this, "Please Connect to internet", Toast.LENGTH_SHORT).show();
        }
    }

    public static String secondsToTimeString(long time) {
        int seconds = (int) (time % 60);
        int minutes = (int) ((time / 60) % 60);
        int hours = (int) ((time / 3600) % 24);
        String secondsTxt = (seconds < 10 ? "0" : "") + seconds;
        String minutesTxt = (minutes < 10 ? "0" : "") + minutes;
        String hoursTxt = (hours < 10 ? "0" : "") + hours;
        return new String (hoursTxt + ":" + minutesTxt + ":" + secondsTxt);
    }


}
