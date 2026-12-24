package com.csplmrepair.microtek.ui.service.amc;

import android.app.ProgressDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;

import com.android.volley.VolleyError;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;
import com.csplmrepair.microtek.databinding.AmcPendingListBinding;
import com.csplmrepair.microtek.ui.utils.Constant;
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

public class AMCPending extends BaseActivity<AmcPendingListBinding, ViewModel> implements NewSyncCallback {

    ListView lview;
    DataSync dataSyncService;
    SharedPrefs sharedPrefs;
    ArrayList<ComplaintMasterModel> complaintModelArrayList;
    ProgressDialog pDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setStatusAndNavigation(getBind().main);

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#173584"));
        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(view -> onBackPressed());
        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText("AMC Service Request");
        lview = findViewById(R.id.listView1);
        dataSyncService = new DataSync(this);
        DataSync.setSyncCallback(this);
        sharedPrefs = new SharedPrefs(this);
        pDialog = new ProgressDialog(this);
        pDialog.setMessage("Please wait..");
        pDialog.setIndeterminate(true);
        pDialog.setCancelable(false);
        pDialog.show();
        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_AMC_LIST + sharedPrefs.getEngId(), 3);

    }

    @Override
    public void onResume() {
        super.onResume();
        Utils.checkSimValidation(this, sharedPrefs);
        dataSyncService = new DataSync(this);
        DataSync.setSyncCallback(this);
        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_AMC_LIST + sharedPrefs.getEngId(), 3);
    }

    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {
        if (apiNumber == 3) {
            if (response.length() > 0) {
                pDialog.dismiss();
                updateAMCPending(response);
            } else {
                pDialog.dismiss();
            }
        }
    }

    @Override
    public void onAPIError(int apiNumber, VolleyError error) {
        pDialog.dismiss();
    }

    private void updateAMCPending(JSONArray jsonArray) {
        if (jsonArray.length() > 0) {

            complaintModelArrayList = new ArrayList<>();

            try {

                if (jsonArray.length() != 0) {
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject obj = (JSONObject) jsonArray.get(i);
                        ComplaintMasterModel installationModel = new ComplaintMasterModel();
                        installationModel.setCust_id(obj.has("customer_id") ? obj.get("customer_id").toString() : "");
                        installationModel.setJob_no(obj.has("amcid") ? obj.get("amcid").toString() : "");
                        installationModel.setOpen_date(obj.has("open_date") ? obj.get("open_date").toString() : "");
                        installationModel.setSerial_no(obj.has("serial_no") ? obj.get("serial_no").toString() : "");
                        installationModel.setModel(obj.has("model") ? obj.get("model").toString() : "");
                        installationModel.setProduct_id(obj.has("product_id") ? obj.get("product_id").toString() : "");
                        installationModel.setStatus(obj.has("status") ? obj.get("status").toString() : "");
                        installationModel.setModelid(obj.has("model_id") ? obj.get("model_id").toString() : "");
                        installationModel.setName(obj.has("name") ? obj.get("name").toString() : "");
                        installationModel.setContact_no(obj.has("contact_no") ? obj.get("contact_no").toString() : "");
                        if (obj.get("status").toString().equals("2") || obj.get("status").toString().equals("501")||obj.get("status").toString().equals("502")) {
                            complaintModelArrayList.add(installationModel);
                        }
                    }

                    AMCPendingAdapter amcPendingAdapter = new AMCPendingAdapter(AMCPending.this, complaintModelArrayList);
                    lview.setAdapter(amcPendingAdapter);

                }
            }
            catch (JSONException e) {
                Toast.makeText(AMCPending.this, "Response Json Error" + e.getMessage(), Toast.LENGTH_SHORT).show();
            }

        }

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if(requestCode== Constant.REFRESH_AMC){
            dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_AMC_LIST + sharedPrefs.getEngId(), 3);
        }
    }

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public AmcPendingListBinding getViewBinding() {
        return AmcPendingListBinding.inflate(getLayoutInflater());
    }
}