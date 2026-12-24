package com.csplmrepair.microtek.ui.navdrawer.Leave_Application;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModel;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.databinding.ActivityLeaveApplyBinding;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.ProgressDialogHandler;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class LeaveApply extends BaseActivity<ActivityLeaveApplyBinding, ViewModel> {

    private static String TAG = "Leave Application";
    Spinner spn_leave_typ, spn_leave_sub_type;
    EditText et_reason;
    TextView tv_date, tv_Todate;
    Button btn_save;
    LinearLayout lay_leave_sub_type;
    String str_leave_type = "", str_subLeave_type = "";
    RequestQueue requestQueue;
    ProgressDialog prgDialog;
    String userid;
    ProgressDialogHandler pdm;
    private SharedPreferences user;
    SharedPrefs sharedPrefs;
    private ActivityLeaveApplyBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate (savedInstanceState);
        //Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));
        setStatusAndNavigation(getBind().main);
        binding = getBind();

        ImageView toolbar_back = findViewById (R.id.toolbar_back);
        toolbar_back.setOnClickListener (new View.OnClickListener () {
            @Override
            public void onClick(View view) {
                onBackPressed ();
            }
        });
        getSupportActionBar ().setHomeButtonEnabled (false);
        getSupportActionBar ().hide ();
        TextView toolbar_title = findViewById (R.id.toolbar_title);
        toolbar_title.setText ("Leave Application");
        ImageView toolbar_search = findViewById (R.id.toolbar_search);
        toolbar_search.setVisibility (View.VISIBLE);
        toolbar_search.setOnClickListener (new View.OnClickListener () {
            @Override
            public void onClick(View view) {
                startActivity (new Intent (LeaveApply.this, ViewAppliedLeave.class));
            }
        });

        sharedPrefs = new SharedPrefs (this);

      /*  ActionBar actionBar = getSupportActionBar();
//		actionBar.setDisplayHomeAsUpEnabled(true);
        if (actionBar != null) {
            actionBar.setTitle("Leave Application");
            //getSupportActionBar().setIcon(R.drawable.logo);
            getSupportActionBar().setDisplayUseLogoEnabled(true);
            getSupportActionBar().setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.color.appColor));
        }*/
        requestQueue = Volley.newRequestQueue (this);
        userid = sharedPrefs.getEngId ();
        prgDialog = new ProgressDialog (this);
        initViews ();
        listners ();
        //getAttendanceStatus();
    }

    private void dismissDialog() {
        if (prgDialog != null && prgDialog.isShowing ()) {
            prgDialog.dismiss ();
        }
    }

    private void initViews() {
        spn_leave_typ = findViewById (R.id.spn_leave_type);
        spn_leave_sub_type = findViewById (R.id.spn_sub_leave_type);
        et_reason = findViewById (R.id.et_reason);
        tv_date = findViewById (R.id.tv_date);
        tv_Todate = findViewById (R.id.tv_Todate);
        btn_save = findViewById (R.id.btn_save);
        lay_leave_sub_type = findViewById (R.id.lay_txt);
    }

    private void listners() {

        spn_leave_typ.setOnItemSelectedListener (new AdapterView.OnItemSelectedListener () {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    Log.d (TAG, "onItemSelected: " + position);
                    if (position == 2) {
                        // lay_leave_sub_type.setVisibility(View.VISIBLE);
                    } else {
                        // lay_leave_sub_type.setVisibility(View.GONE);
                    }
                    str_leave_type = spn_leave_typ.getSelectedItem ().toString ();
                } else {
                    str_leave_type = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spn_leave_sub_type.setOnItemSelectedListener (new AdapterView.OnItemSelectedListener () {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    if (spn_leave_sub_type.getVisibility () == View.VISIBLE) {
                        str_subLeave_type = spn_leave_sub_type.getSelectedItem ().toString ();
                    } else {
                        str_subLeave_type = "";
                    }
                } else {
                    str_subLeave_type = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        btn_save.setOnClickListener (v -> save_btn ());
        tv_date.setOnClickListener (v -> date_selection ());
        tv_Todate.setOnClickListener (v -> toDate_selection ());
    }

    private void save_btn() {

        if (spn_leave_typ.getSelectedItemPosition () > 0) {
            Log.d (TAG, "save_btn: 1");
            if (spn_leave_typ.getSelectedItemPosition () == 2) {
                Log.d (TAG, "save_btn: 2");
                if (spn_leave_sub_type.getSelectedItemPosition () > 0) {
                    Log.d (TAG, "save_btn: 3");
                    if (et_reason.getText ().length () > 0) {
                        Log.d (TAG, "save_btn: 4");
                        if (tv_date.getText ().length () > 0) {
                            Log.d (TAG, "save_btn: 5");
                            if (NetUtils.checkConnection (LeaveApply.this)) {
                                prgDialog.show ();
                                postDataToSERVER(SharedPere.Companion.getBaseUrl()+WebApi.LEAVE_APP + userid, "usersJSON", createJson ());
                            } else {
                                Toast.makeText (LeaveApply.this, "Please connect to internet and try again", Toast.LENGTH_SHORT).show ();
                            }
                            Log.d (TAG, "save_btn: " + createJson ());
                        } else {
                            Log.d (TAG, "save_btn: 6");
                            Toast.makeText (this, "Please select date...!!!", Toast.LENGTH_SHORT).show ();
                        }
                    } else {
                        Log.d (TAG, "save_btn: 7");
                        Toast.makeText (this, "Please Type reason for leave...!!!", Toast.LENGTH_SHORT).show ();
                    }
                } else {
                    Log.d (TAG, "save_btn: 8");
                    Toast.makeText (this, "Please Select leave sub type...!!!", Toast.LENGTH_SHORT).show ();
                }
            } else {
                str_subLeave_type = "";
                Log.d (TAG, "save_btn: 9");
                if (et_reason.getText ().length () > 0) {
                    Log.d (TAG, "save_btn: 10");
                    if (tv_date.getText ().length () > 0) {
                        Log.d (TAG, "save_btn: 11");
                        if (NetUtils.checkConnection (LeaveApply.this)) {
                            prgDialog.show ();
                            postDataToSERVER (SharedPere.Companion.getBaseUrl()+WebApi.LEAVE_APP + userid, "usersJSON", createJson ());
                        } else {
                            Toast.makeText (LeaveApply.this, "Please connect to internet and try again", Toast.LENGTH_SHORT).show ();
                        }
                        Log.d (TAG, "save_btn: " + createJson ());
                    } else {
                        Toast.makeText (this, "Please select date...!!!", Toast.LENGTH_SHORT).show ();
                    }
                } else {
                    Toast.makeText (this, "Please Type reason for leave...!!!", Toast.LENGTH_SHORT).show ();
                }
            }
        } else {
            Toast.makeText (this, "Please select leave type...!!!", Toast.LENGTH_SHORT).show ();
        }
    }

    public void postDataToSERVER(String API, final String key, final String body) {

        try {

            StringRequest strreq = new StringRequest (Request.Method.POST,
                    API, new Response.Listener<String> () {
                @Override
                public void onResponse(String Response) {
                    try {
                        btn_save.setVisibility (View.GONE);
                        dismissDialog ();
                        JSONArray jsonArray = new JSONArray (Response);
                        for (int i = 0; i < jsonArray.length (); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject (0);
                        }
                        Toast.makeText (getApplicationContext (), "Applied Leave Successfully.", Toast.LENGTH_SHORT).show ();
                        intent (ViewAppliedLeave.class);
                    } catch (Exception e) {
                        e.printStackTrace ();
                    }
                    // get response
                }
            }, new Response.ErrorListener () {
                @Override
                public void onErrorResponse(VolleyError error) {
                    error.printStackTrace ();
                    dismissDialog ();
                    Toast.makeText (getApplicationContext (), "Please Try Something later or check your internet connection", Toast.LENGTH_SHORT).show ();
                    if (error instanceof TimeoutError) {
                        Log.d ("VOLLEY", "error  TimeoutError=>" + error.toString ());
                    } else if (error instanceof ServerError) {
                        Log.d ("VOLLEY", "error ServerError =>" + error.toString ());
                    } else if (error instanceof AuthFailureError) {
                        Log.d ("VOLLEY", "error AuthFailureError =>" + error.toString ());
                    } else if (error instanceof NetworkError) {
                        Log.d ("VOLLEY", "error  NetworkError=>" + error.toString ());
                    } else if (error instanceof ParseError) {
                        Log.d ("VOLLEY", "error ParseError =>" + error.toString ());
                    } else {
                        Log.d ("VOLLEY", "error nothingg =>" + error.toString ());
                    }
                }
            }) {
                @Override
                public Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<> ();
                    params.put (key, body);
                    return params;
                }
            };
            int socketTimeout = 100000;
            RetryPolicy policy = new DefaultRetryPolicy (socketTimeout, DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
            strreq.setRetryPolicy (policy);
            requestQueue.add (strreq);
        } catch (Exception e) {
            e.printStackTrace ();
            dismissDialog ();
        }
    }

    private String createJson() {
        JSONArray arr = new JSONArray ();
        try {
            JSONObject obj = new JSONObject ();
            obj.put ("eid", sharedPrefs.getEngId ());
            obj.put ("leave_type", str_leave_type);
            obj.put ("sub_leave_type", str_subLeave_type);
            obj.put ("leave_reason", et_reason.getText ().toString ());
            obj.put ("leave_date", tv_date.getText ().toString ());
            obj.put ("leave_toDate", tv_Todate.getText ().toString ());
            arr.put (obj);
        } catch (Exception e) {
            e.printStackTrace ();
        }
        return arr.toString ();
    }

    private void date_selection() {
        Calendar mcurrentDate = Calendar.getInstance ();
        final int[] mYear = {mcurrentDate.get (Calendar.YEAR)};
        final int[] mMonth = {mcurrentDate.get (Calendar.MONTH)};
        final int[] mDay = {mcurrentDate.get (Calendar.DAY_OF_MONTH)};
        DatePickerDialog mDatePicker = new DatePickerDialog (this, (datepicker, selectedyear, selectedmonth, selectedday) -> {
            Calendar myCalendar = Calendar.getInstance ();
            myCalendar.set (Calendar.YEAR, selectedyear);
            myCalendar.set (Calendar.MONTH, selectedmonth);
            myCalendar.set (Calendar.DAY_OF_MONTH, selectedday);
            String myFormat = "yyyy-mm-dd"; //Change as you need
            SimpleDateFormat sdf = new SimpleDateFormat (myFormat, Locale.FRANCE);
            //tv_date.setText(sdf.format(myCalendar.getTime()));
            mDay[0] = selectedday;
            selectedmonth = selectedmonth + 1;
            mMonth[0] = selectedmonth;
            mYear[0] = selectedyear;
            String s;
            String validMonth;
            String validDay;
            if (selectedmonth <= 9) {
                validMonth = ("0" + selectedmonth);
            } else {
                validMonth = String.valueOf (selectedmonth);
            }
            if (selectedday <= 9) {
                validDay = ("0" + selectedday);
            } else {
                validDay = String.valueOf (selectedday);
            }
            s = (new StringBuilder ().append (selectedyear).append ("-").append (validMonth).append ("-").append (validDay)).toString ();
            tv_date.setText (s);
            tv_Todate.setText ("");
        }, mYear[0], mMonth[0], mDay[0]);
        //mDatePicker.setTitle("Select date");
        mDatePicker.getDatePicker ().setMinDate (System.currentTimeMillis () - (1000 + (1000 * 60 * 60 * 24 * 7)));
        mDatePicker.show ();
    }

    private void toDate_selection() {
        Calendar mcurrentDate = Calendar.getInstance ();
        final int[] mYear = {mcurrentDate.get (Calendar.YEAR)};
        final int[] mMonth = {mcurrentDate.get (Calendar.MONTH)};
        final int[] mDay = {mcurrentDate.get (Calendar.DAY_OF_MONTH)};
        DatePickerDialog mDatePicker = new DatePickerDialog (this, (datepicker, selectedyear, selectedmonth, selectedday) -> {
            Calendar myCalendar = Calendar.getInstance ();
            myCalendar.set (Calendar.YEAR, selectedyear);
            myCalendar.set (Calendar.MONTH, selectedmonth);
            myCalendar.set (Calendar.DAY_OF_MONTH, selectedday);
            String myFormat = "yyyy-mm-dd"; //Change as you need
            SimpleDateFormat sdf = new SimpleDateFormat (myFormat, Locale.FRANCE);
            //tv_date.setText(sdf.format(myCalendar.getTime()));
            mDay[0] = selectedday;
            selectedmonth = selectedmonth + 1;
            mMonth[0] = selectedmonth;
            mYear[0] = selectedyear;
            String s;
            String validMonth;
            String validDay;
            if (selectedmonth <= 9) {
                validMonth = ("0" + selectedmonth);
            } else {
                validMonth = String.valueOf (selectedmonth);
            }
            if (selectedday <= 9) {
                validDay = ("0" + selectedday);
            } else {
                validDay = String.valueOf (selectedday);
            }
            s = (new StringBuilder ().append (selectedyear).append ("-").append (validMonth).append ("-").append (validDay)).toString ();
            tv_Todate.setText (s);
        }, mYear[0], mMonth[0], mDay[0]);
        //mDatePicker.setTitle("Select date");
        if (!tv_date.getText ().toString ().isEmpty ()) {
            mDatePicker.getDatePicker ().setMinDate (Utils.getDateFromString (tv_date.getText ().toString ()).getTime ());
            mDatePicker.show ();
        } else {
            Toast.makeText (LeaveApply.this, "Please select from date first", Toast.LENGTH_SHORT).show ();
        }

    }

    /*@Override
    public boolean onCreateOptionsMenu(Menu menu) {

        //getMenuInflater().inflate(R.menu.menu_home, menu);
        getMenuInflater().inflate(R.menu.menu_view_all, menu);
        super.onCreateOptionsMenu(menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == R.id.view_all) {
            intent(ViewAppliedLeave.class);
            //Toast.makeText(this, "View option is under development", Toast.LENGTH_SHORT).show();
            return true;
        }
        return false;
    }*/

    public void intent(Class<?> cls) {
        Intent i = new Intent (this, cls);
        startActivity (i);
    }

    private void getAttendanceStatus() {

        try {
            user = getSharedPreferences ("Login_detail", MODE_PRIVATE);
            if (NetUtils.checkConnection (this)) {
                pdm = new ProgressDialogHandler (this);
                pdm.show ();
                attendence_status ();
            } else {
                Toast.makeText (this, "Connect to internet ...!!!", Toast.LENGTH_SHORT).show ();
                new Handler ().postDelayed (new Runnable () {
                    @Override
                    public void run() {
                        finish ();
                    }
                }, 1000);
            }
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    public void attendence_status() {
        String URL = SharedPere.Companion.getBaseUrl()+WebApi.GET_ATTENDANCE_REPORT + getCurrentDate () + "&to=" + getCurrentDate () + "&eng_id=" + sharedPrefs.getEngId ();
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest (URL, new Response.Listener<JSONArray> () {
            @Override
            public void onResponse(JSONArray response) {
                String resp = response.toString ();
                System.out.println ("resopnse --- >" + resp);
                pdm.hide ();
                parseData (response);
            }
        }, new Response.ErrorListener () {
            @Override
            public void onErrorResponse(VolleyError error) {

            }
        });
        requestQueue.add (jsonArrayRequest);
        requestQueue.getCache ().clear ();
    }

    private void parseData(JSONArray jsonArray) {

        Log.d ("response", "attendance response:" + jsonArray);
        try {
            String status_in = "", status_out = "";
            if (jsonArray.length () > 0) {

                for (int i = 0; i < jsonArray.length (); i++) {
                    JSONObject jsonObject = (JSONObject) jsonArray.get (i);
                    String inTimeStamp = jsonObject.getString ("in_datetime");
                    String outTimeStamp = jsonObject.getString ("out_datetime");
                    status_in = jsonObject.getString ("status_in");
                    status_out = jsonObject.getString ("status_out");
                }
            } else {
                if (!status_in.isEmpty () && !status_out.isEmpty ()) {
                    Toast.makeText (getBaseContext (), "Attendance Out ..", Toast.LENGTH_SHORT).show ();
                    finish ();
                }
                Toast.makeText (getBaseContext (), "Attendance not marked..", Toast.LENGTH_SHORT).show ();
                new Handler (Looper.getMainLooper ()).postDelayed (new Runnable () {
                    @Override
                    public void run() {
                        finish ();
                    }
                }, 1000);
            }
        } catch (JSONException e) {
            e.printStackTrace ();
            Toast.makeText (this, "Invalid response obtained from server!", Toast.LENGTH_SHORT).show ();
        }
    }

    public String getCurrentDate() {

        Calendar calendar = Calendar.getInstance ();
        SimpleDateFormat mdformat = new SimpleDateFormat ("yyyy-MM-dd");
        return mdformat.format (calendar.getTime ());
    }

    @NonNull
    @Override
    public ViewModel getViewModel() {
        return null;
    }

    @NonNull
    @Override
    public ActivityLeaveApplyBinding getViewBinding() {
        return ActivityLeaveApplyBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.checkSimValidation(this,sharedPrefs);
    }
}