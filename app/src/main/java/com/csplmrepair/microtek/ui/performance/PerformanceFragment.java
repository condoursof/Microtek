package com.csplmrepair.microtek.ui.performance;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.MainModel;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.NewSyncCallback;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class PerformanceFragment extends Fragment implements NewSyncCallback {
    View rootView;

    TextView warranty_collection, amt_collected, no_collection, total_calls, achievedTarget,
            total_call,respose_tat,respose_tat_same_day,c_sat,productivity_per_daye,attendance,amc,oow_collection,amt_pending;
    RequestQueue requestQueue;
    TextView fromDate, toDate;
    LinearLayout apply;
    Calendar calendar1;
    int year1, month1, day1;
    Calendar calendar2;
    int year2, month2, day2;
    ProgressDialog prgDialog;
    private LinearLayout linearLayout5, linearLayout6, linearLayout7, linearLayout8 ,layoutTo,layoutFrom;
    private MainModel model;
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor ed;
    private DatePickerDialog.OnDateSetListener myDateListener1 = (arg0, arg1, arg2, arg3) -> {
        showDate1(arg1, arg2 + 1, arg3);
    };

    private DatePickerDialog.OnDateSetListener myDateListener2 = (arg0, arg1, arg2, arg3) -> {
        showDate2(arg1, arg2 + 1, arg3);
    };

    private void showDate1(int year, int month, int day) {

        String s;
        String validMonth;
        String validDay;
        if (month <= 9) {
            validMonth = ("0" + month);
        } else {
            validMonth = String.valueOf(month);
        }
        if (day <= 9) {
            validDay = ("0" + day);
        } else {
            validDay = String.valueOf(day);
        }
        s = (new StringBuilder().append(year).append("-").append(validMonth).append("-").append(validDay)).toString();
        fromDate.setText(s);
    }

    private void showDate2(int year, int month, int day) {

        String s;
        String validMonth;
        String validDay;
        if (month <= 9) {
            validMonth = ("0" + month);
        } else {
            validMonth = String.valueOf(month);
        }
        if (day <= 9) {
            validDay = ("0" + day);
        } else {
            validDay = String.valueOf(day);
        }
        s = (new StringBuilder().append(year).append("-").append(validMonth).append("-").append(validDay)).toString();
        toDate.setText(s);
    }
    public static boolean checkDates(String date1, String date2) {
        boolean b = false;
        SimpleDateFormat dfDate = new SimpleDateFormat("yyyy-MM-dd");
        try {
            if (dfDate.parse(date1).before(dfDate.parse(date2))) {
                b = true;//If start date is before end date
            } else if (dfDate.parse(date1).equals(dfDate.parse(date2))) {
                b = true;//If two dates are equal
            } else {
                b = false; //If start date is after the end date
            }
        } catch (ParseException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return b;
    }

    SharedPrefs sharedPrefs;
    DataSync dataSyncService;
    Calendar myCalendar = Calendar.getInstance();

    public PerformanceFragment(){

    }
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             final Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_performance, container, false);

        sharedPrefs = new SharedPrefs(getContext());
        dataSyncService = new DataSync(getContext());
        DataSync.setSyncCallback(this);

        requestQueue = Volley.newRequestQueue(getContext());

        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.COMPLAINT_DATA_ENGWISE+sharedPrefs.getEngId(), 7);

        sharedPreferences = getContext().getSharedPreferences("users", Context.MODE_PRIVATE);
        ed = sharedPreferences.edit();
        prgDialog = new ProgressDialog(getContext());
        // Set Cancelable as False
        prgDialog.setCancelable(false);
        warranty_collection = rootView.findViewById(R.id.warranty_collection);
        amt_collected = rootView.findViewById(R.id.amc_amount_collected);
        no_collection = rootView.findViewById(R.id.no_of_amc_collected);
        total_calls = rootView.findViewById(R.id.total_calls);
        fromDate = rootView.findViewById(R.id.from_date);
        toDate = rootView.findViewById(R.id.to_date);
        apply = rootView.findViewById(R.id.apply);
        achievedTarget = rootView.findViewById(R.id.achievedTarget);
        total_call = rootView.findViewById(R.id.total_call);
        respose_tat = rootView.findViewById(R.id.respose_tat);
        respose_tat_same_day = rootView.findViewById(R.id.respose_tat_same_day);
        c_sat = rootView.findViewById(R.id.c_sat);
        productivity_per_daye = rootView.findViewById(R.id.productivity_per_daye);
        attendance = rootView.findViewById(R.id.attendance);
        amc = rootView.findViewById(R.id.amc);
        oow_collection = rootView.findViewById(R.id.oow_collection);
        amt_pending = rootView.findViewById(R.id.amt_pending);
        layoutTo = rootView.findViewById(R.id.layout_to);
        layoutFrom = rootView.findViewById(R.id.layout_from);

        CardView card1 = rootView.findViewById(R.id.card1);
        CardView card2 = rootView.findViewById(R.id.card2);
        CardView card3 = rootView.findViewById(R.id.card3);

        animateFloat(card1, 0);
        animateFloat(card2, 300);
        animateFloat(card3, 600);


        if (model == null) {
            warranty_collection.setText("0");
            amt_collected.setText("0");
            no_collection.setText("0");
            total_calls.setText("0");
            achievedTarget.setText("0");
            total_call.setText("0");
            respose_tat.setText("0");
            respose_tat_same_day.setText("0");
            c_sat.setText("0");
            productivity_per_daye.setText("0");
            attendance.setText("0");
            amc.setText("0");
            oow_collection.setText("0");
            amt_pending.setText("0");
        }
        calendar1 = Calendar.getInstance();
        calendar1.set(Calendar.DAY_OF_MONTH, 1);
        year1 = calendar1.get(Calendar.YEAR);
        month1 = calendar1.get(Calendar.MONTH);
        day1 = calendar1.get(Calendar.DAY_OF_MONTH);
        showDate1(year1, month1 + 1, day1);
        calendar2 = Calendar.getInstance();
        year2 = calendar2.get(Calendar.YEAR);
        month2 = calendar2.get(Calendar.MONTH);
        day2 = calendar2.get(Calendar.DAY_OF_MONTH);
        showDate2(year2, month2 + 1, day2);
    /*    fromDate.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP && v.getId() == R.id.from_date) {
                getActivity().showDialog(150);
                return true;
            }
            return false;
        });

        toDate.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP && v.getId() == R.id.to_date) {
                getActivity().showDialog(200);
                return true;
            }
            return false;
        });*/

        final DatePickerDialog.OnDateSetListener date = new DatePickerDialog.OnDateSetListener() {

            @Override
            public void onDateSet(DatePicker view, int year, int monthOfYear,
                                  int dayOfMonth) {
                // TODO Auto-generated method stub
                myCalendar.set(Calendar.YEAR, year);
                myCalendar.set(Calendar.MONTH, monthOfYear);
                myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                String myFormat = "dd-MM-yyyy"; //In which you need put here
                SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
                fromDate.setText(sdf.format(myCalendar.getTime()));
            }

        };

        layoutFrom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                myCalendar.add(Calendar.DATE, 0);
                DatePickerDialog datePickerDialog = new DatePickerDialog(getActivity(), date, myCalendar
                        .get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
                        myCalendar.get(Calendar.DAY_OF_MONTH));
                datePickerDialog.getDatePicker().setMaxDate(myCalendar.getTimeInMillis());
                datePickerDialog.show();
            }
        });

        final DatePickerDialog.OnDateSetListener dateTo = new DatePickerDialog.OnDateSetListener() {

            @Override
            public void onDateSet(DatePicker view, int year, int monthOfYear,
                                  int dayOfMonth) {
                // TODO Auto-generated method stub
                myCalendar.set(Calendar.YEAR, year);
                myCalendar.set(Calendar.MONTH, monthOfYear);
                myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                String myFormat = "dd-MM-yyyy"; //In which you need put here
                SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
                toDate.setText(sdf.format(myCalendar.getTime()));
            }

        };

        layoutTo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                myCalendar.add(Calendar.DATE, 0);
                DatePickerDialog datePickerDialog = new DatePickerDialog(getActivity(), dateTo, myCalendar
                        .get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
                        myCalendar.get(Calendar.DAY_OF_MONTH));
                datePickerDialog.getDatePicker().setMaxDate(myCalendar.getTimeInMillis());
                datePickerDialog.show();
            }
        });

        apply.setOnClickListener(v -> {
            if (NetUtils.checkConnection(getContext())) {
                if (checkDates(fromDate.getText().toString(), toDate.getText().toString())) {
                    postMethod(fromDate.getText().toString(), toDate.getText().toString());
                } else {
                    Toast.makeText(getContext(), "To Date can not be previous then From Date", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getContext(), "Please connect to internet", Toast.LENGTH_SHORT).show();
            }
        });

        return rootView;
    }

    private void animateFloat(View view, long delay) {

        ObjectAnimator animator = ObjectAnimator.ofFloat(view, "translationY", 0f, -12f);
        animator.setDuration(1000);
        animator.setRepeatMode(ValueAnimator.REVERSE);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setStartDelay(delay);
        animator.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());

        animator.start();
    }

    public void postMethod(final String fromDate, final String toDate) {
        prgDialog.show();
        StringRequest stringRequest = new StringRequest(Request.Method.POST, SharedPere.Companion.getBaseUrl()+WebApi.COMPLAINT_DATA_ENGWISE+sharedPrefs.getEngId()+"&from_date="+fromDate+"&to_date="+toDate, response -> {
            prgDialog.dismiss();
            parseCompleteEngData(response);
            System.out.println("WebApi.PERFORMANCE " +SharedPere.Companion.getBaseUrl()+WebApi.COMPLAINT_DATA_ENGWISE+sharedPrefs.getEngId()+"&from_date="+fromDate+"&to_date="+toDate + " response " + response);
        }, error -> {
            prgDialog.dismiss();
            Toast.makeText(getContext(),
                    "No response recieved from server", Toast.LENGTH_SHORT).show();
        }) {
            @Override
            protected Map<String, String> getParams() {
                String engID = sharedPrefs.getEngId();
                HashMap<String, String> map = new HashMap<>();
                /*map.put("eid", engID);
                map.put("from_date", fromDate);
                map.put("to_date", toDate);*/
                return map;
            }
        };
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                (1000 * 60) * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(stringRequest);
        requestQueue.getCache().clear();
    }

    private void parseCompleteEngData(String jsonArray) {

        Log.d("TAG", "parseCompleteEngDataResponse: "+jsonArray);

        try {
            MainModel model = new MainModel();
            JSONArray arr = new JSONArray(jsonArray);
            JSONObject jsonObject = arr.getJSONObject(0);
            String pending = jsonObject.getString("pending");
            String assigned = jsonObject.getString("assigned");
            String clos = jsonObject.getString("closed");
            int i = Integer.parseInt(pending) + Integer.parseInt(assigned);
            String war_collection = jsonObject.getString("wo_collection");
            String amt = jsonObject.getString("amc_collect");
            String no_collected = jsonObject.getString("total_amc");
            String pending_seven = jsonObject.getString("pending_seven");
            String achieved_target = jsonObject.has("achieved_target") ? jsonObject.getString("achieved_target") : "-";
            String total_call1 = jsonObject.has("total_call") ? jsonObject.getString("total_call") : "";
            String tat_4hour = jsonObject.has("tat_4hour") ? jsonObject.getString("tat_4hour") : "";
            String tat_same = jsonObject.has("tat_same") ? jsonObject.getString("tat_same") : "";
            String csat = jsonObject.has("csat") ? jsonObject.getString("csat") : "";
            String productivity = jsonObject.has("productivity") ? jsonObject.getString("productivity") : "";
            String amc1 = jsonObject.has("amc") ? jsonObject.getString("amc") : "";
            String oow_collection1 = jsonObject.has("oow_collection") ? jsonObject.getString("oow_collection") : "";
            String amount_pending = jsonObject.has("amount_pending") ? jsonObject.getString("amount_pending") : "";
            String attendance1 = jsonObject.has("attendance") ? jsonObject.getString("attendance") : "-";
            int total = i + Integer.parseInt(clos);
            model.setPending_count("" + i);
            model.setClosed_count(clos);
            model.setWar_collection(war_collection);
            model.setNo_collection(no_collected);
            model.setAll_count("" + total);
            model.setAmt_collection(amt);
            model.setPendingSeven(pending_seven);
            model.setAchievedTarget(achieved_target);
            warranty_collection.setText(model.getWar_collection());
            amt_collected.setText(model.getAmt_collection());
            no_collection.setText(model.getNo_collection());
            total_calls.setText(model.getPendingSeven());
            achievedTarget.setText(model.getAchievedTarget());

            total_call.setText(total_call1);
            respose_tat.setText(tat_4hour);
            respose_tat_same_day.setText(tat_same);
            c_sat.setText(csat);
            productivity_per_daye.setText(productivity);
            attendance.setText(attendance1);
            amc.setText(amc1);
            oow_collection.setText(oow_collection1);
            amt_pending.setText(amount_pending);

        } catch (JSONException js) {
            js.printStackTrace();
            Toast.makeText(getContext(), "Response Json Error" + js.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {
        if(apiNumber == 7){
            parseCompEngData(response);
        }
    }
    private void parseCompEngData(JSONArray jsonArray) {
        try {
            MainModel model = new MainModel();
            JSONObject jsonObject = jsonArray.getJSONObject(0);
            String pending = jsonObject.getString("pending");
            String assigned = jsonObject.getString("assigned");
            String clos = jsonObject.getString("closed");
            int i = Integer.parseInt(pending) + Integer.parseInt(assigned);
            String war_collection = jsonObject.getString("wo_collection");
            String amt = jsonObject.getString("amc_collect");
            String no_collected = jsonObject.getString("total_amc");
            String pending_seven = jsonObject.getString("pending_seven");
            String achieved_target = jsonObject.has("achieved_target") ? jsonObject.getString("achieved_target") : "";
            String total_call1 = jsonObject.has("total_call") ? jsonObject.getString("total_call") : "";
            String tat_4hour = jsonObject.has("tat_4hour") ? jsonObject.getString("tat_4hour") : "";
            String tat_same = jsonObject.has("tat_same") ? jsonObject.getString("tat_same") : "";
            String csat = jsonObject.has("csat") ? jsonObject.getString("csat") : "";
            String productivity = jsonObject.has("productivity") ? jsonObject.getString("productivity") : "";
            String amc1 = jsonObject.has("amc") ? jsonObject.getString("amc") : "";
            String oow_collection1 = jsonObject.has("oow_collection") ? jsonObject.getString("oow_collection") : "";
            String amount_pending = jsonObject.has("amount_pending") ? jsonObject.getString("amount_pending") : "";
            String attendance1 = jsonObject.has("attendance") ? jsonObject.getString("attendance") : "";

            int total = i + Integer.parseInt(clos);
            model.setPending_count("" + i);
            model.setClosed_count(clos);
            model.setWar_collection(war_collection);
            model.setNo_collection(no_collected);
            model.setAll_count("" + total);
            model.setAmt_collection(amt);
            model.setPendingSeven(pending_seven);
            model.setAchievedTarget(achieved_target);

            warranty_collection.setText(model.getWar_collection());
            amt_collected.setText(model.getAmt_collection());
            no_collection.setText(model.getNo_collection());
            total_calls.setText(model.getPendingSeven());
            achievedTarget.setText(model.getAchievedTarget());

            total_call.setText(total_call1);
            respose_tat.setText(tat_4hour);
            respose_tat_same_day.setText(tat_same);
            c_sat.setText(csat);
            productivity_per_daye.setText(productivity);
            attendance.setText(attendance1);
            amc.setText(amc1);
            oow_collection.setText(oow_collection1);
            amt_pending.setText(amount_pending);


        } catch (JSONException js) {
            js.printStackTrace();
            Toast.makeText(getContext(), "Response Json Error" + js.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    @Override
    public void onAPIError(int apiNumber, VolleyError error) {

    }

    @Override
    public void onResume() {
        super.onResume();
        Utils.checkSimValidation(getContext(),sharedPrefs);
    }
}
