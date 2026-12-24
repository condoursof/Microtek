package com.csplmrepair.microtek.ui.navdrawer.Leave_Application;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModel;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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
import com.csplmrepair.microtek.databinding.ActivityViewAppliedLeaveBinding;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;


public class ViewAppliedLeave extends BaseActivity<ActivityViewAppliedLeaveBinding, ViewModel> {

    RecyclerView rv_applied_leave;
    ArrayList<AppliedLeaveModel> list;

    ProgressDialog prgDialog;


    String userid;
    RequestQueue requestQueue;
    AdpaterViewAppliedLeave adapter;

    TextView editFromDate,editToDate;
    LinearLayout buttonApply;
    ProgressDialog progressDialog;

    private Calendar calendar1;
    private int year1, month1, day1;

    private Calendar calendar2;
    private int year2, month2, day2;
    SharedPrefs sharedPrefs;
    private ActivityViewAppliedLeaveBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));

        setStatusAndNavigation(getBind().main);
        binding = getBind();

        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        getSupportActionBar().setHomeButtonEnabled(false);
        getSupportActionBar().hide();
        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText("Leave View");

        requestQueue= Volley.newRequestQueue(this);

        sharedPrefs = new SharedPrefs(this);

        userid = sharedPrefs.getEngId();
        prgDialog = new ProgressDialog(this);


        list=new ArrayList<>();


        editFromDate= (TextView) findViewById(R.id.editFromDate);
        editToDate= (TextView) findViewById(R.id.editToDate);
        buttonApply= (LinearLayout) findViewById(R.id.buttonApply);

        progressDialog=new ProgressDialog(ViewAppliedLeave.this);
        progressDialog.setTitle("Loading Data");
        progressDialog.setMessage("Please wait..");
        progressDialog.setIndeterminate(true);
        progressDialog.setCancelable(false);

        getSupportActionBar().setBackgroundDrawable(ContextCompat.getDrawable(getApplicationContext(), R.color.appColor));
        //arraylist();
        getSupportActionBar().hide();
        buttonApply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d("TAG", "onClick123: "+WebApi.GET_LEAVE_VIEW+sharedPrefs.getEngId() +"&from="+editFromDate.getText().toString()+"&to="+editToDate.getText().toString());

                String URL=SharedPere.Companion.getBaseUrl()+WebApi.GET_LEAVE_VIEW+sharedPrefs.getEngId() +"&from="+editFromDate.getText().toString()+"&to="+editToDate.getText().toString();

                JsonArrayRequest jsonArrayRequest=new JsonArrayRequest(URL, new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {

                        String resp = response.toString();
                        System.out.println("resopnse --- >"+resp);

                        parseData(response);

                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                    }
                });
                requestQueue.add(jsonArrayRequest);

                //getDataFromDb();

            }
        });

//        editFromDate.setOnTouchListener(new View.OnTouchListener() {
//            @Override
//            public boolean onTouch(View v, MotionEvent event) {
//                if (event.getAction() == MotionEvent.ACTION_UP && v.getId() == R.id.editFromDate) {
//                    showDialog(150);
//                    return true;
//                }
//                return false;
//            }
//        });
//
//        editToDate.setOnTouchListener(new View.OnTouchListener() {
//            @Override
//            public boolean onTouch(View v, MotionEvent event) {
//                if (event.getAction() == MotionEvent.ACTION_UP && v.getId() == R.id.editToDate) {
//                    showDialog(250);
//                    return true;
//                }
//                return false;
//            }
//        });

        editFromDate.setOnClickListener(v -> showDialog(150));

        editToDate.setOnClickListener(v -> showDialog(250));


        calendar1 = Calendar.getInstance();
        calendar1.set(Calendar.DAY_OF_MONTH,1);
        year1 = calendar1.get(Calendar.YEAR);

        month1 = calendar1.get(Calendar.MONTH);
        day1 = calendar1.get(Calendar.DAY_OF_MONTH);
        showDate1(year1, month1+1, day1);

        calendar2 = Calendar.getInstance();
        year2 = calendar2.get(Calendar.YEAR);

        month2 = calendar2.get(Calendar.MONTH);
        day2 = calendar2.get(Calendar.DAY_OF_MONTH);
        showDate2(year2, month2+1, day2);


        rv_applied_leave= (RecyclerView) findViewById(R.id.rv_applied_leave);
        RecyclerView.LayoutManager manager=new LinearLayoutManager(this);
        rv_applied_leave.setLayoutManager(manager);

        adapter=new AdpaterViewAppliedLeave(list,this);
        rv_applied_leave.setAdapter(adapter);

        if (NetUtils.checkConnection(ViewAppliedLeave.this)) {

            prgDialog.show();

            getLeavesFromServer(SharedPere.Companion.getBaseUrl()+WebApi.GET_LEAVE_VIEW+userid);

        } else {
           // getDataFromDb();
            Toast.makeText(ViewAppliedLeave.this, "Please connect to internet and try again", Toast.LENGTH_SHORT).show();
        }
    }

    private void parseData(JSONArray response) {
        list.clear();
        for (int i = 0; i < response.length(); i++) {
            JSONObject jsonObject = null;

            try {

                jsonObject = response.getJSONObject(i);

                String leaveid = jsonObject.getString("leaveid");
                String leave_type = jsonObject.getString("leave_type");
                String sub_leave_type = jsonObject.getString("sub_leave_type");
                String leave_date = jsonObject.getString("leave_date");
                String app_date = jsonObject.getString("app_date");
                String approve_by = jsonObject.getString("approve_by");
                String requested_by = jsonObject.getString("requested_by");
                String leave_reason = jsonObject.getString("leave_reason");
                String status = jsonObject.getString("status");
                String leave_todate = jsonObject.getString("leave_todate");

                AppliedLeaveModel m = new AppliedLeaveModel();

                m.setLeaveid(leaveid);
                m.setLeave_type(leave_type);
                m.setSub_leave_type(sub_leave_type);
                m.setApp_date(app_date);
                m.setApprove_by(approve_by);
                m.setRequested_by(requested_by);
                m.setLeave_reason(leave_reason);

                m.setLeave_date(leave_date);
                m.setLeave_type(leave_type);
                m.setStatus(status);
                m.setLeave_toDate(leave_todate);

                list.add(m);

            } catch (JSONException e) {
                e.printStackTrace();
            }

            adapter = new AdpaterViewAppliedLeave(list, ViewAppliedLeave.this);
            rv_applied_leave.setAdapter(adapter);

        }
    }
    @Override
    protected Dialog onCreateDialog(int id) {
        if (id == 150) {
            DatePickerDialog dialog=new DatePickerDialog(this,myDateListener1, year1, month1, day1);
            dialog.getDatePicker().setMaxDate(new Date().getTime());
            return dialog;
        }
        else if(id==250)
        {
            DatePickerDialog dialog=new DatePickerDialog(this,myDateListener2, year2, month2, day2);
            dialog.getDatePicker().setMinDate(new Date().getTime()-10000);
            return dialog;
        }
        return null;
    }


    private DatePickerDialog.OnDateSetListener myDateListener1 = (arg0, arg1, arg2, arg3) -> {
        // TODO Auto-generated method stub
        // arg1 = year
        // arg2 = month
        // arg3 = day
        showDate1(arg1, arg2+1, arg3);
    };

    private DatePickerDialog.OnDateSetListener myDateListener2 = new
            DatePickerDialog.OnDateSetListener() {
                @Override
                public void onDateSet(DatePicker arg0,
                                      int arg1, int arg2, int arg3) {
                    // TODO Auto-generated method stub
                    // arg1 = year
                    // arg2 = month
                    // arg3 = day
                    showDate2(arg1, arg2+1, arg3);
                }
            };


    private void showDate1(int year, int month, int day) {

        String s;
        String validMonth;
        String validDay;
        if(month <=9)
        {
            validMonth=("0"+month);
        }
        else
        {
            validMonth=String.valueOf(month);
        }
        if(day <=9 )
        {
            validDay =("0"+day);
        }
        else
        {
            validDay=String.valueOf(day);
        }
        s=(new StringBuilder().append(year).append("-").append(validMonth).append("-").append(validDay)).toString();

        editFromDate.setText(s);
    }

    private void showDate2(int year, int month, int day) {

        String s;
        String validMonth;
        String validDay;
        if(month <=9)
        {
            validMonth=("0"+month);
        }
        else
        {
            validMonth=String.valueOf(month);
        }
        if(day <=9 )
        {
            validDay =("0"+day);
        }
        else
        {
            validDay=String.valueOf(day);
        }
        s=(new StringBuilder().append(year).append("-").append(validMonth).append("-").append(validDay)).toString();

        editToDate.setText(s);

    }


    public void getLeavesFromServer(String API)
    {
        try{

            Log.d("Response: ","url:"+API);

            StringRequest strreq = new StringRequest(Request.Method.POST,
                    API, new Response.Listener<String>() {
                @Override
                public void onResponse(String Response) {

                    try{

                        new AsyncTask<Void,Void,Void>(){

                            @Override
                            protected void onPreExecute() {
                                super.onPreExecute();

                                list.clear();


                                Log.d("Response: ",Response);

                                dismissDialog();
                                dismissDialog();

                            }

                            @Override
                            protected Void doInBackground(Void... voids) {

                                try{

                                    JSONArray jsonArray=new JSONArray(Response);


                                    for(int i=0;i<jsonArray.length();i++){
                                        JSONObject jsonObject=jsonArray.getJSONObject(i);

                                        String leaveid=jsonObject.getString("leaveid");
                                        String leave_type=jsonObject.getString("leave_type");
                                        String sub_leave_type=jsonObject.getString("sub_leave_type");
                                        String leave_date=jsonObject.getString("leave_date");
                                        String app_date=jsonObject.getString("app_date");
                                        String approve_by=jsonObject.getString("approve_by");
                                        String requested_by=jsonObject.getString("requested_by");
                                        String leave_reason=jsonObject.getString("leave_reason");
                                        String status=jsonObject.getString("status");
                                        String leave_todate=jsonObject.getString("leave_todate");

                                        AppliedLeaveModel m=new AppliedLeaveModel();

                                        m.setLeaveid(leaveid);
                                        m.setLeave_type(leave_type);
                                        m.setSub_leave_type(sub_leave_type);
                                        m.setApp_date(app_date);
                                        m.setApprove_by(approve_by);
                                        m.setRequested_by(requested_by);
                                        m.setLeave_reason(leave_reason);

                                        m.setLeave_date(leave_date);
                                        m.setLeave_type(leave_type);
                                        m.setStatus(status);
                                        m.setLeave_toDate(leave_todate);

                                        list.add(m);

                                    }

                                 //   db.insertLeave(list);

                                }catch (Exception e){e.printStackTrace();}

                                return null;
                            }

                            @Override
                            protected void onPostExecute(Void aVoid) {
                                super.onPostExecute(aVoid);
                              //  getDataFromDb();
                                adapter=new AdpaterViewAppliedLeave(list,ViewAppliedLeave.this);
                                rv_applied_leave.setAdapter(adapter);
                            }
                        }.execute();

                    }catch (Exception e){e.printStackTrace();}
                    // get response

                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    error.printStackTrace();

                    dismissDialog();

                    if (error instanceof TimeoutError)
                    {
                        Log.d("VOLLEY","error  TimeoutError=>"+error.toString());
                    }
                    else if (error instanceof ServerError) {
                        Log.d("VOLLEY","error ServerError =>"+error.toString());
                    }
                    else if (error instanceof AuthFailureError) {
                        Log.d("VOLLEY","error AuthFailureError =>"+error.toString());
                    }
                    else if (error instanceof NetworkError) {
                        Log.d("VOLLEY","error  NetworkError=>"+error.toString());
                    } else if (error instanceof ParseError) {
                        Log.d("VOLLEY","error ParseError =>"+error.toString());
                    } else {
                        Log.d("VOLLEY","error nothingg =>"+error.toString());
                    }

                }

            });

            int socketTimeout = 100000;

            RetryPolicy policy = new DefaultRetryPolicy(socketTimeout, DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
            strreq.setRetryPolicy(policy);

            requestQueue.add(strreq);

        }catch (Exception e){{e.printStackTrace();}dismissDialog();}

    }

    private void dismissDialog() {
        if (prgDialog != null && prgDialog.isShowing()) {
            prgDialog.dismiss();
        }
    }

    /*@Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.menu_home, menu);

        super.onCreateOptionsMenu(menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == R.id.home)
        {
            intent (MainActivity.class);
            return true;

        }

        return false;
    }
    */
    public void intent(Class<?> cls) {
        Intent i = new Intent(this, cls);
        startActivity(i);
    }


    @NonNull
    @Override
    public ViewModel getViewModel() {
        return null;
    }

    @NonNull
    @Override
    public ActivityViewAppliedLeaveBinding getViewBinding() {
        return ActivityViewAppliedLeaveBinding.inflate(getLayoutInflater());
    }
}
