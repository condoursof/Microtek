package com.csplmrepair.microtek.ui.service.installation.close;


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
import com.csplmrepair.microtek.data.model.InstallationModel;
import com.csplmrepair.microtek.databinding.InsClosedBinding;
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

public class InstallClosedList extends BaseActivity<InsClosedBinding, ViewModel> implements NewSyncCallback {

    View rootView;
    ListView lview;
    InstallClosedAdapter lviewAdapter;
    ArrayList<String> customer_name;
    ArrayList<String> closed_date;
    ArrayList<String> job_no;
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor ed;

    DataSync dataSyncService;
    SharedPrefs sharedPrefs;
    InstallClosedAdapter installationClosedAdapter;
    ArrayList<InstallationModel> installationModelArrayList;
    ProgressDialog pDialog;

    public InstallClosedList() {
    }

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
        toolbar_title.setText("Closed Installations");
        sharedPreferences=getApplicationContext().getSharedPreferences("users", Context.MODE_PRIVATE);
        ed=sharedPreferences.edit();
        lview = (ListView) findViewById(R.id.closedlist);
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
    }

    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {
        if(apiNumber == 4){
            pDialog.show();
            updateInstallationPending(response);
        }
    }

    private void updateInstallationPending(JSONArray jsonArray) {

        installationModelArrayList = new ArrayList<>();
        try {
            Log.d("TAG", "updateInstallationPendingResponse: "+jsonArray);
            pDialog.dismiss();
            System.out.println(jsonArray.length());
            if (jsonArray.length() != 0) {
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = (JSONObject) jsonArray.get(i);
                    InstallationModel installationModel = new InstallationModel();
                    installationModel.setInstallation_id(obj.get("job_no").toString());
                    installationModel.setSerial_no(obj.get("serial_no").toString());
                    installationModel.setProduct_name(obj.get("product_name").toString());
                    installationModel.setModelname(obj.get("model").toString());
                    installationModel.setCust_id(obj.get("customer_id").toString());
                    installationModel.setContact_no(obj.get("contact_no").toString());
                    installationModel.setName(obj.get("name").toString());
                    installationModel.setModel(obj.get("model_id").toString());
                    installationModel.setWarranty_status(obj.has("warranty_status") && !obj.isNull("warranty_status")? obj.getString("warranty_status") : "");
                    installationModel.setBtr_flag(obj.has("btr_flag") && !obj.isNull("btr_flag")?obj.get("btr_flag").toString():"");
                    installationModel.setAllow_serial_change(obj.has("allow_serial_change") && !obj.isNull("allow_serial_change")?obj.get("allow_serial_change").toString():"");
                    installationModel.setStatus(obj.get("repair_status").toString());
                    installationModel.setStatus_name(obj.has("status_name") ? obj.getString("status_name") : "");
                    installationModel.setWarranty_status(obj.has("warranty_status") && !obj.isNull("warranty_status")? obj.getString("warranty_status") : "");
                    installationModel.setBtr_flag(obj.has("btr_flag") && !obj.isNull("btr_flag")?obj.get("btr_flag").toString():"");
                    installationModel.setAllow_serial_change(obj.has("allow_serial_change") && !obj.isNull("allow_serial_change")?obj.get("allow_serial_change").toString():"");
                    if( obj.get("repair_status").toString().equals("11")||obj.get("repair_status").toString().equalsIgnoreCase("12") || obj.get("repair_status").toString().equalsIgnoreCase("48")){
                        installationModelArrayList.add(installationModel);
                    }
                }
                installationClosedAdapter = new InstallClosedAdapter(InstallClosedList.this, installationModelArrayList);
                lview.setAdapter(installationClosedAdapter);
            }
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            Toast.makeText(InstallClosedList.this, "Response Json Error" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public void onAPIError(int apiNumber, VolleyError error) {

    }

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public InsClosedBinding getViewBinding() {
        return InsClosedBinding.inflate(getLayoutInflater());
    }
}
