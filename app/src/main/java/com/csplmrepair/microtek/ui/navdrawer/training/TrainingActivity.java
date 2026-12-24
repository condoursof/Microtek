package com.csplmrepair.microtek.ui.navdrawer.training;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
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
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.TrainingListModel;
import com.csplmrepair.microtek.data.model.TrainingSubListModel;
import com.csplmrepair.microtek.databinding.ActivityTrainingBinding;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.NewSyncCallback;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class TrainingActivity extends BaseActivity<ActivityTrainingBinding, ViewModel> implements NewSyncCallback {
    ListView traininglist;
    DataSync dataSyncService;
    SharedPrefs sharedPrefs;
    ProgressDialog pDialog;
    private SharedPreferences sharedPreferences;
    ArrayList<TrainingListModel> complaintModelArrayList;
    RequestQueue requestQueue;
    TextView date_from, date_to;
    LinearLayout ok,layout_from,layout_to,linear_list;

    private Calendar calendar1;
    private int year1, month1, day1;

    private Calendar calendar2;
    private int year2, month2, day2;

    private ActivityTrainingBinding binding;
    private DatePickerDialog.OnDateSetListener myDateListener1 = (arg0, arg1, arg2, arg3) -> {
        // TODO Auto-generated method stub
        // arg1 = year
        // arg2 = month
        // arg3 = day
        showDate1(arg1, arg2 + 1, arg3);
    };
    private DatePickerDialog.OnDateSetListener myDateListener2 = (arg0, arg1, arg2, arg3) -> {
        // TODO Auto-generated method stub
        // arg1 = year
        // arg2 = month
        // arg3 = day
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
        date_from.setText(s);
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
        date_to.setText(s);
    }

    @Override
    protected Dialog onCreateDialog(int id) {
        // TODO Auto-generated method stub
        if (id == 999) {
            DatePickerDialog dialog = new DatePickerDialog(this, myDateListener1, year1, month1, day1);
            dialog.getDatePicker().setMaxDate(new Date().getTime());
            return dialog;
        } else if (id == 9999) {
            DatePickerDialog dialog = new DatePickerDialog(this, myDateListener2, year2, month2, day2);
            dialog.getDatePicker().setMaxDate(new Date().getTime());
            return dialog;
        }
        return null;
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStatusAndNavigation(getBind().main);
        binding = getBind();

        ImageView training_request = findViewById(R.id.training_request);
        training_request.setVisibility(VISIBLE);
        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(view -> onBackPressed());
        TextView toolbar_title = findViewById(R.id.toolbar_title);
        date_from = (TextView) findViewById(R.id.et1);
        date_to = (TextView) findViewById(R.id.et2);
        ok = (LinearLayout) findViewById(R.id.apply);
        layout_from = (LinearLayout) findViewById(R.id.layout_from);
        layout_to = (LinearLayout) findViewById(R.id.layout_to);
        linear_list = (LinearLayout) findViewById(R.id.linear_list);
        toolbar_title.setText("Scheduled Trainings");

        requestQueue = Volley.newRequestQueue(this);

//        layout_from.setOnTouchListener((v, event) -> {
//            if (event.getAction() == MotionEvent.ACTION_UP) {
//                showDialog(999);
//                return true;
//            }
//            return false;
//        });
//
//        layout_to.setOnTouchListener((v, event) -> {
//            if (event.getAction() == MotionEvent.ACTION_UP) {
//                showDialog(9999);
//                return true;
//            }
//            return false;
//        });

        layout_from.setOnClickListener(v -> showDialog(999));

        layout_to.setOnClickListener(v -> showDialog(9999));

        traininglist = findViewById(R.id.traininglist);

        sharedPreferences = getApplicationContext().getSharedPreferences("users", Context.MODE_PRIVATE);

        dataSyncService = new DataSync(this);
        DataSync.setSyncCallback(this);
        sharedPrefs = new SharedPrefs(this);
        pDialog = new ProgressDialog(this);
        pDialog.setMessage("Please wait..");
        pDialog.setIndeterminate(true);
        pDialog.setCancelable(false);

        pDialog.show();
        Log.d("TAG", "onCreateTraining: "+ SharedPere.Companion.getBaseUrl()+WebApi.TRAINING_LIST + sharedPrefs.getEngId() +  "&from_date=" + getCurrentDate() + "&to_date=" + getCurrentDate());
        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.TRAINING_LIST + sharedPrefs.getEngId() +  "&from_date=" + getCurrentDate() + "&to_date=" + getCurrentDate(), 3);

        ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!date_from.getText().toString().isEmpty() && !date_to.getText().toString().isEmpty()) {
                    String fromDate = date_from.getText().toString();
                    String toDate = date_to.getText().toString();
                    pDialog.show();
                    dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.TRAINING_LIST + sharedPrefs.getEngId() +  "&from_date=" + fromDate + "&to_date=" + toDate, 3);
                    Log.d("TAG", "onComplaintList: " + SharedPere.Companion.getBaseUrl()+WebApi.TRAINING_LIST + sharedPrefs.getEngId() +  "&from_date=" + fromDate + "&to_date=" + toDate );

                }else {
                    Toast.makeText(TrainingActivity.this,
                            "please select date.", Toast.LENGTH_LONG).show();
                }

            }
        });

        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.TRAINING_SUB_LIST, 1);
        training_request.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialog();
            }
        });

        calendar1 = Calendar.getInstance();
        year1 = calendar1.get(Calendar.YEAR);
        month1 = calendar1.get(Calendar.MONTH);
        day1 = calendar1.get(Calendar.DAY_OF_MONTH);
        showDate1(year1, month1 + 1, day1);
        calendar2 = Calendar.getInstance();
        year2 = calendar2.get(Calendar.YEAR);

        month2 = calendar2.get(Calendar.MONTH);
        day2 = calendar2.get(Calendar.DAY_OF_MONTH);
        showDate2(year2, month2 + 1, day2);

    }

    public String getCurrentDate() {

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat mdformat = new SimpleDateFormat("yyyy-MM-dd");
        return mdformat.format(calendar.getTime());
    }

    private void showDialog() {

        LayoutInflater inflater = (LayoutInflater) getSystemService(LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.dialog_request_training, null);
        final Dialog dialog = new Dialog(TrainingActivity.this);
        dialog.setContentView(view);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        Spinner subject = view.findViewById(R.id.subject);
        EditText details = view.findViewById(R.id.details);
        Button save = view.findViewById(R.id.save);
        ArrayAdapter<TrainingSubListModel> arrayAdapter = new ArrayAdapter<>(TrainingActivity.this, R.layout.spinnertext1, trainingListModels);
        subject.setAdapter(arrayAdapter);

        getTrainingList(subject);

        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(subject.getSelectedItem().toString().equals("Please Select")){
                    Toast.makeText(TrainingActivity.this,"Please Select Subject", Toast.LENGTH_SHORT).show();
                    return;
                }
                if(details.getText().toString().isEmpty()){
                    Toast.makeText(TrainingActivity.this,"Please Enter Details", Toast.LENGTH_SHORT).show();
                    return;
                }
                postTrainingRequest(subject.getSelectedItem().toString(), details.getText().toString());
                dialog.dismiss();
            }
        });

        
        //view.findViewById(R.id.subject).setOnClickListener(view12 -> dialog.dismiss());
        /*view.findViewById(R.id.logoutFinal).setOnClickListener(view1 -> {
            //Toast.makeText(this, "You have successfully log out", Toast.LENGTH_SHORT).show();
           *//* Intent i = new Intent(this, Splash.class);
            i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            this.finish();*//*
        });*/
        dialog.show();
    }

    private void postTrainingRequest(String sub, String details) {
        pDialog.show();
        postDataToSERVER(SharedPere.Companion.getBaseUrl()+WebApi.TRAINING_POST , "usersJSON", createJson(sub, details));
    }

    public void postDataToSERVER(String API, final String key, final String body) {

        try {
            Log.d("Response: ", "url:" + API + "&" + key + "=" + body);
            StringRequest strreq = new StringRequest(Request.Method.POST,
                    API, new Response.Listener<String>() {
                @Override
                public void onResponse(String Response) {
                    try {
                        Log.d("Response: ", "Training Response : "+Response);
                        pDialog.dismiss();
                        JSONArray jsonArray = new JSONArray(Response);
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(0);
                        }
                        Toast.makeText(getApplicationContext(), "Request Applied Successfully.", Toast.LENGTH_SHORT).show();
                        pDialog.show();
                        Log.d("TAG", "onCreateTraining: "+SharedPere.Companion.getBaseUrl()+WebApi.TRAINING_LIST + sharedPrefs.getEngId() +  "&from_date=" + getCurrentDate() + "&to_date=" + getCurrentDate());
                        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.TRAINING_LIST + sharedPrefs.getEngId() +  "&from_date=" + getCurrentDate() + "&to_date=" + getCurrentDate(), 3);

                        //intent(ViewAppliedLeave.class);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    // get response
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    error.printStackTrace();
                    pDialog.dismiss();
                    if (error instanceof TimeoutError) {
                        Log.d("VOLLEY", "error  TimeoutError=>" + error.toString());
                    } else if (error instanceof ServerError) {
                        Log.d("VOLLEY", "error ServerError =>" + error.toString());
                    } else if (error instanceof AuthFailureError) {
                        Log.d("VOLLEY", "error AuthFailureError =>" + error.toString());
                    } else if (error instanceof NetworkError) {
                        Log.d("VOLLEY", "error  NetworkError=>" + error.toString());
                    } else if (error instanceof ParseError) {
                        Log.d("VOLLEY", "error ParseError =>" + error.toString());
                    } else {
                        Log.d("VOLLEY", "error nothingg =>" + error.toString());
                    }
                }
            }) {
                @Override
                public Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<>();
                    params.put(key, body);

                    Log.d("TAG", "getParamsTraining: "+body);
                    Log.d("TAG", "getParamsTraining2: "+params);

                    return params;
                }
            };
            int socketTimeout = 100000;
            RetryPolicy policy = new DefaultRetryPolicy(socketTimeout, DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
            strreq.setRetryPolicy(policy);
            requestQueue.add(strreq);
        } catch (Exception e) {
            e.printStackTrace();
            pDialog.dismiss();
        }
    }

    private String createJson(String sub, String details) {
        JSONArray arr = new JSONArray();
        try {
            JSONObject obj = new JSONObject();
            obj.put("eng_id", sharedPrefs.getEngId());
            obj.put("training_subject", sub);
            obj.put("details", details);
            arr.put(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return arr.toString();
    }


    private void getTrainingList(Spinner subjectSpinner) {

        ArrayAdapter<TrainingSubListModel> arrayAdapter = new ArrayAdapter<>(TrainingActivity.this, R.layout.spinnertext1, trainingListModels);
        subjectSpinner.setAdapter(arrayAdapter);
    }


    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {
        if(apiNumber == 3){
            updateInstallationPending(response);
        }
        if(apiNumber == 2){
            updateInstallationPending(response);
        }
        if(apiNumber == 1){
            getTrainingListResponse(response);
        }

    }
    ArrayList<TrainingSubListModel> trainingListModels = new ArrayList<>();

    private void getTrainingListResponse(JSONArray jsonArray) {
        trainingListModels.clear();
        TrainingSubListModel model = new TrainingSubListModel();
        model.setName("Please Select");
        trainingListModels.add(model);
        try {
            Log.d("TAG", "updateTrainingListResponse: " + jsonArray);
            System.out.println(jsonArray.length());
            if (jsonArray.length() != 0) {
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = (JSONObject) jsonArray.get(i);
                    TrainingSubListModel installationModel = new TrainingSubListModel();
                    installationModel.setId(obj.has("id") ? obj.get("id").toString() : "");
                    installationModel.setName(obj.has("name") ? obj.get("name").toString() : "");

                        trainingListModels.add(installationModel);

                }

            }
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), "Response Json Error" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void updateInstallationPending(JSONArray jsonArray) {

        complaintModelArrayList = new ArrayList<>();
        complaintModelArrayList.clear();
        try {
            Log.d("TAG", "updateInstallationPendingResponse: " + jsonArray);
            System.out.println(jsonArray.length());
            if (jsonArray.length() != 0) {
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = (JSONObject) jsonArray.get(i);
                    traininglist.setVisibility(VISIBLE);
                    linear_list.setVisibility(VISIBLE);
                    TrainingListModel installationModel = new TrainingListModel();
                    installationModel.setSub(obj.has("sub") ? obj.get("sub").toString() : "");
                    installationModel.setDetails(obj.has("details") ? obj.get("details").toString() : "");
                    installationModel.setReq_no(obj.has("req_no") ? obj.get("req_no").toString() : "");
                    installationModel.setRequest_date(obj.has("request_date") ? obj.get("request_date").toString() : "");
                    installationModel.setStatus(obj.has("status") ? obj.get("status").toString() : "");
                    installationModel.setSchedule_date(obj.has("schedule_date") ? obj.get("schedule_date").toString() : "");
                        complaintModelArrayList.add(installationModel);
                }

                TrainingListAdapter installationClosedAdapter = new TrainingListAdapter(TrainingActivity.this, complaintModelArrayList);
                traininglist.setAdapter(installationClosedAdapter);
            }else {
                complaintModelArrayList.clear();
                linear_list.setVisibility(GONE);
                traininglist.setVisibility(GONE);
                Toast.makeText(TrainingActivity.this, "No Data Available", Toast.LENGTH_SHORT).show();
            }
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), "Response Json Error" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        pDialog.dismiss();
    }


    @Override
    public void onAPIError(int apiNumber, VolleyError error) {
        pDialog.dismiss();
    }

    @NonNull
    @Override
    public ViewModel getViewModel() {
        return null;
    }

    @NonNull
    @Override
    public ActivityTrainingBinding getViewBinding() {
        return ActivityTrainingBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.checkSimValidation(this,sharedPrefs);
    }
}