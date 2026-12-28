package com.csplmrepair.microtek.ui.service.installation.pending;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.android.volley.VolleyError;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.InstallationModel;
import com.csplmrepair.microtek.databinding.InsPendingListBinding;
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

public class InstallPendingList extends BaseActivity<InsPendingListBinding, ViewModel> implements NewSyncCallback {

    ListView lview;
    DataSync dataSyncService;
    SharedPrefs sharedPrefs;
    ProgressDialog pDialog;
    ArrayList<InstallationModel> installationModelArrayList;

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
        toolbar_title.setText("Pending Installations");

        lview = (ListView) findViewById(R.id.listView1);
        dataSyncService = new DataSync(this);
        DataSync.setSyncCallback(this);
        sharedPrefs = new SharedPrefs(this);
        pDialog = new ProgressDialog(this);
        pDialog.setMessage("Please wait..");
        pDialog.setIndeterminate(true);
        pDialog.setCancelable(false);
        pDialog.show();
        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_INSTALLATION_DATA+sharedPrefs.getEngId(), 4);

    }

    @Override
    public void onResume() {
        // TODO Auto-generated method stub
        super.onResume();
        Utils.checkSimValidation(this, sharedPrefs);
        Log.d("TAG", "onResume: ");
        dataSyncService = new DataSync(this);
        DataSync.setSyncCallback(this);
        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_INSTALLATION_DATA+sharedPrefs.getEngId(), 4);
        Log.d("TAG", "onComplaintList: "+SharedPere.Companion.getBaseUrl()+WebApi.GET_INSTALLATION_DATA+sharedPrefs.getEngId());

    }

    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {
        if(apiNumber == 4){
            updateInstallationPending(response);
        }
    }

    @Override
    public void onAPIError(int apiNumber, VolleyError error) {
        pDialog.dismiss();
    }

    private void updateInstallationPending(JSONArray jsonArray) {

        installationModelArrayList = new ArrayList<>();

        try {
           
            System.out.println(jsonArray.length());

            if (jsonArray.length() != 0) {

                for (int i = 0; i < jsonArray.length(); i++) {

                    JSONObject obj = (JSONObject) jsonArray.get(i);

                    InstallationModel installationModel = new InstallationModel();

                    installationModel.setInstallation_id(obj.has("job_no")&& !obj.isNull("job_no")?obj.get("job_no").toString():"");

                    installationModel.setSerial_no(obj.has("serial_no") && !obj.isNull("serial_no")?obj.get("serial_no").toString():"");

                    installationModel.setProduct_name(obj.has("product_name") && !obj.isNull("product_name")?obj.get("product_name").toString():"");

                    installationModel.setModelname(obj.has("model") && !obj.isNull("model")?obj.get("model").toString():"");

                    installationModel.setCust_id(obj.has("customer_id") && !obj.isNull("customer_id")?obj.get("customer_id").toString():"");

                    installationModel.setContact_no(obj.has("contact_no") && !obj.isNull("contact_no")?obj.get("contact_no").toString():"");

                    installationModel.setName(obj.has("name") && !obj.isNull("name")?obj.get("name").toString():"");

                    installationModel.setModel(obj.has("model_id") && !obj.isNull("model_id")?obj.get("model_id").toString():"");

                    installationModel.setStatus(obj.has("status") && !obj.isNull("status")?obj.get("status").toString():"");

                    installationModel.setBtr_flag(obj.has("btr_flag") && !obj.isNull("btr_flag")?obj.get("btr_flag").toString():"");

                    installationModel.setBtr_flag(obj.has("btr_flag") && !obj.isNull("btr_flag")?obj.get("btr_flag").toString():"");

                    installationModel.setCommissioning_flag(obj.has("commissioning_flag") && !obj.isNull("commissioning_flag")? obj.getString("commissioning_flag") : "");

                    installationModel.setAllow_serial_change(obj.has("allow_serial_change") && !obj.isNull("allow_serial_change")?obj.get("allow_serial_change").toString():"");

                    installationModel.setCall_type(obj.has("call_type") && !obj.isNull("call_type")?obj.get("call_type").toString():"");
                    installationModel.setPhase_type(obj.has("phase_type") && !obj.isNull("phase_type")?obj.get("phase_type").toString():"");

                    if(obj.get("repair_status").toString().equals("71") ||
                            obj.get("repair_status").toString().equals("72") ||
                            obj.get("repair_status").toString().equals("50") ||
                            obj.get("repair_status").toString().equals("7") ||
                            obj.get("repair_status").toString().equals("2")){
                        installationModelArrayList.add(installationModel);
                    }

                }

            }

            InstallPendingListAdapter installationClosedAdapter = new InstallPendingListAdapter(InstallPendingList.this, installationModelArrayList);
            lview.setAdapter(installationClosedAdapter);


        } catch (JSONException e) {
            Toast.makeText(InstallPendingList.this, "Response Json Error" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        pDialog.dismiss();
    }

    private static final int REQUEST_CODE = 100;

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode== Constant.REFRESH_INSTALLATION && resultCode == RESULT_OK){
            Toast.makeText(this, "data refresh", Toast.LENGTH_SHORT).show();
            dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_INSTALLATION_DATA+sharedPrefs.getEngId(), 4);
        }


    }

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public InsPendingListBinding getViewBinding() {
        return InsPendingListBinding.inflate(getLayoutInflater());
    }
}
