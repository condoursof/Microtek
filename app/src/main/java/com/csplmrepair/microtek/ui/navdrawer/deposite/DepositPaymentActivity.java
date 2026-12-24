package com.csplmrepair.microtek.ui.navdrawer.deposite;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.DepositPaymentList;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.NewSyncCallback;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class DepositPaymentActivity extends AppCompatActivity implements NewSyncCallback {
    RequestQueue requestQueue;
    DataSync dataSyncService;
    SharedPrefs sharedPrefs;
    ProgressDialog pDialog;
    ListView depositPaymentList;
    ArrayList<DepositPaymentList> complaintModelArrayList;
    Button saveDeposit;
    TextView totalAmt;
    EditText depositTrnNo,remarkEdtTxt;
    Spinner depositModeSpinner;
    float amt = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deposit_payment);

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#173584"));
        ImageView list = findViewById(R.id.list);
        list.setVisibility(View.GONE);
        list.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DepositPaymentActivity.this, PreviousDepositActivity.class));
            }
        });
        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(view -> onBackPressed());
        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText("Deposit Payment");
        saveDeposit = findViewById(R.id.saveDeposit);

        depositPaymentList = findViewById(R.id.depositPaymentList);
        totalAmt = findViewById(R.id.totalAmt);
        depositTrnNo = findViewById(R.id.depositTrnNo);
        depositModeSpinner = findViewById(R.id.depositModeSpinner);
        remarkEdtTxt = findViewById(R.id.remarkEdtTxt);

        ArrayList<String> mode = new ArrayList<>();
        mode.add("Please Select");
        mode.add("Bank");
        mode.add("UPI");
        mode.add("Others");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(DepositPaymentActivity.this, R.layout.spinnertext, mode);
        adapter.setDropDownViewResource(R.layout.spinnertext);
        depositModeSpinner.setAdapter(adapter);

        requestQueue = Volley.newRequestQueue(this);
        dataSyncService = new DataSync(this);
        DataSync.setSyncCallback(this);
        sharedPrefs = new SharedPrefs(this);
        pDialog = new ProgressDialog(this);
        pDialog.setMessage("Please wait..");
        pDialog.setIndeterminate(true);
        pDialog.setCancelable(false);

        pDialog.show();
        Log.d("TAG", "onCreateSupport: "+ SharedPere.Companion.getBaseUrl()+WebApi.PAYMENT_COLLECTION + sharedPrefs.getEngId());
        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.PAYMENT_COLLECTION + sharedPrefs.getEngId() , 1);
       // postDataToServer(SharedPere.Companion.getBaseUrl()+WebApi.PAYMENT_COLLECTION + sharedPrefs.getEngId() , "usersJSON", createJson());


        depositPaymentList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int itemIndex, long id) {
                // Get user selected item.
                Object itemObject = adapterView.getAdapter().getItem(itemIndex);
                // Translate the selected item to DTO object.
                DepositPaymentList itemDto = (DepositPaymentList) itemObject;
                // Get the checkbox.
                CheckBox itemCheckbox = view.findViewById(R.id.depositCheckBox);
                // Reverse the checkbox and clicked item check state.
                if(itemDto.isChecked()){
                    itemCheckbox.setChecked(false);
                    itemDto.setChecked(false);
                    float val = Float.parseFloat(itemDto.getAmount());
                    Log.d("TAG", "onItemClickFeke: "+itemDto.isChecked());
                    amt -= val;
                }else{
                    itemCheckbox.setChecked(true);
                    itemDto.setChecked(true);
                    float val = Float.parseFloat(itemDto.getAmount());
                    Log.d("TAG", "onItemClickFeke: "+itemDto.isChecked());
                    amt += val;

                }

                totalAmt.setText(amt+"");
            }
        });

        saveDeposit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(!depositTrnNo.getText().toString().isEmpty()){
                    // createJson();
                    if(!depositModeSpinner.getSelectedItem().toString().equalsIgnoreCase("Please Select")){
                        if (complaintModelArrayList.size() > 0) {
                            pDialog.show();
                        } else {
                            Toast.makeText(DepositPaymentActivity.this, "Sorry!! No Data.", Toast.LENGTH_SHORT).show();
                        }
                        int size = complaintModelArrayList.size();

                        JSONArray jsonArray = new JSONArray();
                        JSONArray complaint_details = new JSONArray();
                        for (int i = 0; i < size; i++) {

                            DepositPaymentList dto = complaintModelArrayList.get(i);
                            if (dto.isChecked()) {


                                try {


                                    JSONObject jobObj = new JSONObject();
                                    jobObj.put("job_no",dto.getJob_no());
                                    jobObj.put("amt",dto.getAmount());
                                    jobObj.put("mode",dto.getPayment_mode());
                                    jobObj.put("invno",dto.getInvno());
                                    jobObj.put("cr_no",dto.getCr_no());
                                    jobObj.put("close_date", dto.getCr_date());
                                    jobObj.put("location_code", dto.getLocation_code());
                                    complaint_details.put(jobObj);
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                        if (complaint_details.length() > 0) {
                            pDialog.show();
                            makeJSON(complaint_details);
                        } else {
                            pDialog.dismiss();
                            Toast.makeText(DepositPaymentActivity.this, "Please Select atleast one part to dispatch.", Toast.LENGTH_SHORT).show();
                        }
                    }else {
                        Toast.makeText(DepositPaymentActivity.this, "Please Select Deposit Mode", Toast.LENGTH_SHORT).show();
                        return;
                    }

                }else{
                    Toast.makeText(DepositPaymentActivity.this, "Please enter Deposit Transaction Number", Toast.LENGTH_SHORT).show();
                    return;
                }

            }
        });


    }

    private void makeJSON(JSONArray complaint_details) {
        JSONArray arr = new JSONArray();
        JSONObject obj = new JSONObject();
        try {

            obj.put("deposit_trn_no", depositTrnNo.getText().toString());
            obj.put("deposit_mode", depositModeSpinner.getSelectedItem().toString());
            obj.put("total_amt", totalAmt.getText().toString());
            obj.put("eng_id", sharedPrefs.getEngId());
            obj.put("remark", remarkEdtTxt.getText().toString());

            obj.put("complaint_details",complaint_details);
            arr.put(obj);


            postDataToServer(SharedPere.Companion.getBaseUrl()+WebApi.POST_COLLECTION, "usersJSON", arr.toString(), obj);

        } catch (JSONException e) {
            e.printStackTrace();
        }

    }
    public void postDataToServer(String API, final String key, final String body, JSONObject obj){

        StringRequest stringRequest = new StringRequest(Request.Method.POST, API, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                pDialog.dismiss();
                requestQueue.stop();
                Log.d("TAG", "onResponseDepositCollection: "+response);
                try {
                    JSONArray jsonArray = new JSONArray(response);
                    JSONObject jsonObject = jsonArray.getJSONObject(0);
                    String status = jsonObject.getString("status");
                    if(status.equals("1")){
                        Toast.makeText(DepositPaymentActivity.this, "Deposit Successfully", Toast.LENGTH_SHORT).show();
                        onBackPressed();
                    }else {
                        Toast.makeText(DepositPaymentActivity.this, "Something went wrong. Please Try Again", Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                pDialog.dismiss();
                error.printStackTrace();
                Toast.makeText(DepositPaymentActivity.this, "Timeout; Please try Again...", Toast.LENGTH_SHORT).show();
                requestQueue.stop();
            }
        }){
            @Override
            protected Response<String> parseNetworkResponse(NetworkResponse response) {
                if (response.headers == null) {
                    // cant just set a new empty map because the member is final.
                    response = new NetworkResponse(
                            response.statusCode,
                            response.data,
                            Collections.<String, String>emptyMap(), // this is the important line, set an empty but non-null map.
                            response.notModified,
                            response.networkTimeMs);
                }
                return super.parseNetworkResponse(response);
            }

            @Override
            protected Map<String, String> getParams() {
                HashMap<String, String> map = new HashMap<>();
                map.put(key, body.toString());
                Log.d("TAG", "getParamsss: "+map);
                return map;
            }
        };
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                (1000 * 60) * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        RequestQueue requestQueue = Volley.newRequestQueue(DepositPaymentActivity.this);
        requestQueue.add(stringRequest);
        requestQueue.getCache().clear();

    }

    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {
        if(apiNumber == 1){
            getDeposit(response);
        }
    }

    private void getDeposit(JSONArray jsonArray) {
        complaintModelArrayList = new ArrayList<>();
        complaintModelArrayList.clear();
        try {
            Log.d("TAG", "updateInstallationPendingResponse: " + jsonArray);
            System.out.println(jsonArray.length());
            if (jsonArray.length() != 0) {
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = (JSONObject) jsonArray.get(i);
                    depositPaymentList.setVisibility(View.VISIBLE);

                    DepositPaymentList installationModel = new DepositPaymentList();
                    /*String amt = obj.has("amount") ? obj.get("amount").toString() : "";
                    Log.d("TAG", "getDeposit: "+amt);
                    if(!amt.isEmpty()){
                        String str[] = amt.split(".0");
                        Log.d("TAG", "getDepositFirst: "+str[0]);
                        Log.d("TAG", "getDepositSEC: "+str[1]);

                        installationModel.setAmount(str[0]);
                    }*/

                    installationModel.setAmount(obj.has("amount") ? obj.get("amount").toString() : "");
                    installationModel.setCr_date(obj.has("cr_date") ? obj.get("cr_date").toString() : "");
                    installationModel.setJob_no(obj.has("job_no") ? obj.get("job_no").toString() : "");
                    installationModel.setPayment_mode(obj.has("payment_mode") ? obj.get("payment_mode").toString() : "");
                    installationModel.setEng_id(obj.has("engg_id") ? obj.get("engg_id").toString() : "");
                    installationModel.setInvno(obj.has("invno") ? obj.get("invno").toString() : "");
                    installationModel.setCr_no(obj.has("cr_no") ? obj.get("cr_no").toString() : "");
                    installationModel.setLocation_code(obj.has("location_code") ? obj.get("location_code").toString() : "");

                    complaintModelArrayList.add(installationModel);
                }
                DepositPaymentAdapter installationClosedAdapter = new DepositPaymentAdapter(DepositPaymentActivity.this, complaintModelArrayList);
                depositPaymentList.setAdapter(installationClosedAdapter);
            }else {
                complaintModelArrayList.clear();
                depositPaymentList.setVisibility(View.GONE);
                Toast.makeText(DepositPaymentActivity.this, "No Data Available", Toast.LENGTH_SHORT).show();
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

    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.checkSimValidation(this,sharedPrefs);
    }
}