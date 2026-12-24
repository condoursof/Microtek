package com.csplmrepair.microtek.ui.navdrawer.deposite;

import android.app.ProgressDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.DepositPaymentList;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.NewSyncCallback;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class PreviousDepositActivity extends AppCompatActivity implements NewSyncCallback {

    ListView depositList;
    RequestQueue requestQueue;
    DataSync dataSyncService;
    SharedPrefs sharedPrefs;
    ProgressDialog pDialog;
    ArrayList<DepositPaymentList> complaintModelArrayList;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_previous_deposit);

        requestQueue = Volley.newRequestQueue(this);
        dataSyncService = new DataSync(this);
        DataSync.setSyncCallback(this);
        sharedPrefs = new SharedPrefs(this);
        pDialog = new ProgressDialog(this);
        pDialog.setMessage("Please wait..");
        pDialog.setIndeterminate(true);
        pDialog.setCancelable(false);

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#173584"));
        ImageView training_request = findViewById(R.id.training_request);
        training_request.setVisibility(View.GONE);
        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(view -> onBackPressed());
        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText("Previous Deposit");

        depositList = findViewById(R.id.depositList);

        pDialog.show();
        Log.d("TAG", "onCreateSupport: "+ SharedPere.Companion.getBaseUrl()+WebApi.COLLECTION_LIST + sharedPrefs.getEngId());
        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.COLLECTION_LIST + sharedPrefs.getEngId() , 1);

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
                    depositList.setVisibility(View.VISIBLE);

                    DepositPaymentList installationModel = new DepositPaymentList();

                    installationModel.setAmount(obj.has("amount") ? obj.get("amount").toString() : "");
                    installationModel.setCr_date(obj.has("cr_date") ? obj.get("cr_date").toString() : "");
                    installationModel.setJob_no(obj.has("job_no") ? obj.get("job_no").toString() : "");
                    installationModel.setPayment_mode(obj.has("payment_mode") ? obj.get("payment_mode").toString() : "");
                    installationModel.setEng_id(obj.has("engg_id") ? obj.get("engg_id").toString() : "");
                    installationModel.setInvno(obj.has("invno") ? obj.get("invno").toString() : "");
                    installationModel.setCr_no(obj.has("cr_no") ? obj.get("cr_no").toString() : "");

                    complaintModelArrayList.add(installationModel);
                }
                DepositAdapter installationClosedAdapter = new DepositAdapter(PreviousDepositActivity.this, complaintModelArrayList);
                depositList.setAdapter(installationClosedAdapter);
            }else {
                complaintModelArrayList.clear();
                depositList.setVisibility(View.GONE);
                Toast.makeText(PreviousDepositActivity.this, "No Data Available", Toast.LENGTH_SHORT).show();
            }
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), "Response Json Error" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        pDialog.dismiss();
    }

    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {
        if(apiNumber == 1){
            getDeposit(response);
        }
    }

    @Override
    public void onAPIError(int apiNumber, VolleyError error) {

    }
}