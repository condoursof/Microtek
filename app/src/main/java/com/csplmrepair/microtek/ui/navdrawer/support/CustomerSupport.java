package com.csplmrepair.microtek.ui.navdrawer.support;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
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
import com.csplmrepair.microtek.databinding.ActivityCustomerSupportBinding;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.NewSyncCallback;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class CustomerSupport extends BaseActivity<ActivityCustomerSupportBinding, ViewModel> implements NewSyncCallback {
    RequestQueue requestQueue;
    DataSync dataSyncService;
    SharedPrefs sharedPrefs;
    ProgressDialog pDialog;
    ListView supportList;
    ArrayList<TrainingListModel> complaintModelArrayList;

    private ActivityCustomerSupportBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStatusAndNavigation(getBind().main);
        binding = getBind();

        ImageView training_request = findViewById(R.id.training_request);
        training_request.setVisibility(View.VISIBLE);
        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(view -> onBackPressed());
        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText("Engineer Support");

        supportList = findViewById(R.id.supportList);

        requestQueue = Volley.newRequestQueue(this);
        dataSyncService = new DataSync(this);
        DataSync.setSyncCallback(this);
        sharedPrefs = new SharedPrefs(this);
        pDialog = new ProgressDialog(this);
        pDialog.setMessage("Please wait..");
        pDialog.setIndeterminate(true);
        pDialog.setCancelable(false);

        pDialog.show();
        Log.d("TAG", "onCreateSupport: "+ SharedPere.Companion.getBaseUrl()+WebApi.GET_SUPPORT_LIST + sharedPrefs.getEngId() );
        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_SUPPORT_LIST + sharedPrefs.getEngId() , 3);


        training_request.setOnClickListener(v -> showDialog());
    }

    private void showDialog() {

        LayoutInflater inflater = (LayoutInflater) getSystemService(LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.dialog_support_care, null);
        final Dialog dialog = new Dialog(CustomerSupport.this);
        dialog.setContentView(view);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        Spinner subject = view.findViewById(R.id.subject);
        EditText details = view.findViewById(R.id.details);
        Button save = view.findViewById(R.id.save);
        ArrayList<String> queryList = new ArrayList<>();
        queryList.add("Please Select");
        queryList.add("Query");
        queryList.add("General");
        queryList.add("Complaints");
        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(CustomerSupport.this, R.layout.spinnertext1, queryList);
        subject.setAdapter(arrayAdapter);

        save.setOnClickListener(v -> {
            if(subject.getSelectedItem().toString().equals("Please Select")){
                Toast.makeText(CustomerSupport.this,"Please Select Subject", Toast.LENGTH_SHORT).show();
                return;
            }
            if(details.getText().toString().isEmpty()){
                Toast.makeText(CustomerSupport.this,"Please Enter Details", Toast.LENGTH_SHORT).show();
                return;
            }
            postCustomerRequest(subject.getSelectedItem().toString(), details.getText().toString());
            dialog.dismiss();
        });

        dialog.show();
    }

    private void postCustomerRequest(String sub, String details) {
        pDialog.show();
        postDataToSERVER(SharedPere.Companion.getBaseUrl()+WebApi.POST_CUS_SUPPORT , "usersJSON", createJson(sub, details));
    }

    public void postDataToSERVER(String API, final String key, final String body) {

        try {

            StringRequest strreq = new StringRequest(Request.Method.POST,
                    API, Response -> {
                        try {
                            Log.d("Response: ", "Customer Support Response : "+Response);
                            pDialog.dismiss();
                            JSONArray jsonArray = new JSONArray(Response);
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject = jsonArray.getJSONObject(0);
                            }
                            Toast.makeText(getApplicationContext(), "Feedback Posted Successfully.", Toast.LENGTH_SHORT).show();
                            pDialog.show();
                            Log.d("TAG", "onCreateSupport: "+ SharedPere.Companion.getBaseUrl()+WebApi.GET_SUPPORT_LIST + sharedPrefs.getEngId() );
                            dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_SUPPORT_LIST + sharedPrefs.getEngId() , 3);
                            //intent(ViewAppliedLeave.class);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        // get response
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
            obj.put("Subject", sub);
            obj.put("Detail", details);
            arr.put(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return arr.toString();
    }


    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {
        if(apiNumber == 3){
            updateInstallationPending(response);
        }
    }

    @Override
    public void onAPIError(int apiNumber, VolleyError error) {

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
                    supportList.setVisibility(View.VISIBLE);

                    TrainingListModel installationModel = new TrainingListModel();
                    installationModel.setSub(obj.has("subject") ? obj.get("subject").toString() : "");
                    installationModel.setDetails(obj.has("detail") ? obj.get("detail").toString() : "");
                    installationModel.setReq_no(obj.has("req_date") ? obj.get("req_date").toString() : "");

                    complaintModelArrayList.add(installationModel);
                }
                CustomerSupportAdapter installationClosedAdapter = new CustomerSupportAdapter(CustomerSupport.this, complaintModelArrayList);
                supportList.setAdapter(installationClosedAdapter);
            }else {
                complaintModelArrayList.clear();
                supportList.setVisibility(View.GONE);
                Toast.makeText(CustomerSupport.this, "No Data Available", Toast.LENGTH_SHORT).show();
            }
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), "Response Json Error" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        pDialog.dismiss();
    }

    @NonNull
    @Override
    public ViewModel getViewModel() {
        return null;
    }

    @NonNull
    @Override
    public ActivityCustomerSupportBinding getViewBinding() {
        return ActivityCustomerSupportBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.checkSimValidation(this,sharedPrefs);
    }
}