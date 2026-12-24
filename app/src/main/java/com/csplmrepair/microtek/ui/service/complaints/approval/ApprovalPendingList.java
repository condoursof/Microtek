package com.csplmrepair.microtek.ui.service.complaints.approval;


import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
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

import androidx.lifecycle.ViewModel;

import com.android.volley.VolleyError;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;
import com.csplmrepair.microtek.databinding.AllListBinding;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.NewSyncCallback;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class ApprovalPendingList extends BaseActivity<AllListBinding, ViewModel> implements NewSyncCallback {

    ListView lview;

    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor ed;

    public ApprovalPendingList() {
    }

    DataSync dataSyncService;
    SharedPrefs sharedPrefs;

    ProgressDialog pDialog;

    ArrayList<ComplaintMasterModel> complaintModelArrayList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        /*setContentView(R.layout.all_list);*/

        setStatusAndNavigation(getBind().main);

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#173584"));
        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText("Approval Pending");
        sharedPreferences=getApplicationContext().getSharedPreferences("users", Context.MODE_PRIVATE);
        ed=sharedPreferences.edit();
        lview = (ListView) findViewById(R.id.alllist);
        dataSyncService = new DataSync(this);
        DataSync.setSyncCallback(this);
        sharedPrefs = new SharedPrefs(this);
        pDialog = new ProgressDialog(this);
        pDialog.setMessage("Please wait..");
        pDialog.setIndeterminate(true);
        pDialog.setCancelable(false);
        pDialog.show();
        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_COMPLAINT+sharedPrefs.getEngId(), 3);

    }

    @Override
    public void onResume() {
        super.onResume();
        Utils.checkSimValidation(this, sharedPrefs);
    }

    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {
        updateInstallationPending(response);
    }

    private void updateInstallationPending(JSONArray jsonArray) {

        complaintModelArrayList = new ArrayList<>();
        try {
            Log.d("TAG", "updateInstallationPendingResponse: "+jsonArray);
            System.out.println(jsonArray.length());
            if (jsonArray.length() != 0) {
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = (JSONObject) jsonArray.get(i);
                    ComplaintMasterModel installationModel = new ComplaintMasterModel();
                    installationModel.setCust_id(obj.has("customer_id") ? obj.get("customer_id").toString() : "");
                    installationModel.setJob_no(obj.has("job_no") ? obj.get("job_no").toString() : "");
                    installationModel.setOpen_date(obj.has("open_date") ? obj.get("open_date").toString() : "");
                    installationModel.setSerial_no(obj.has("serial_no") ? obj.get("serial_no").toString() : "");
                    installationModel.setWarranty_status(obj.has("warranty_status") ? obj.get("warranty_status").toString() : "");
                    installationModel.setModel(obj.has("model") ? obj.get("model").toString() : "");
                    installationModel.setProduct_id(obj.has("product_id") ? obj.get("product_id").toString() : "");
                    installationModel.setStatus(obj.has("repair_status") ? obj.get("repair_status").toString() : "");
                    installationModel.setModelid(obj.has("model_id") ? obj.get("model_id").toString() : "");
                    installationModel.setName(obj.has("name") ? obj.get("name").toString() : "");
                    installationModel.setContact_no(obj.has("contact_no") ? obj.get("contact_no").toString() : "");
                    if(obj.get("repair_status").toString().equals("50")||obj.get("repair_status").toString().equals("70")||obj.get("repair_status").toString().equals("81")){
                        complaintModelArrayList.add(installationModel);
                    }
                }
                ApprovalPendingAdapter installationClosedAdapter = new ApprovalPendingAdapter(ApprovalPendingList.this, complaintModelArrayList);
                lview.setAdapter(installationClosedAdapter);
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

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public AllListBinding getViewBinding() {
        return AllListBinding.inflate(getLayoutInflater());
    }
}
