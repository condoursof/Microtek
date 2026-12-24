package com.csplmrepair.microtek.ui.service.complaints.close;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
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
import com.csplmrepair.microtek.databinding.ClosedBinding;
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

public class ClosedList extends BaseActivity<ClosedBinding, ViewModel> implements NewSyncCallback {

    View rootView;
    ListView lview;
    ClosedAdapter lviewAdapter;
    ArrayList<String> customer_name;
    ArrayList<String> closed_date;
    ArrayList<String> job_no;
    DataSync dataSyncService;
    SharedPrefs sharedPrefs;
    ProgressDialog pDialog;
    ArrayList<ComplaintMasterModel> complaintModelArrayList;
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor ed;

    public ClosedList() {
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        /*setContentView(R.layout.closed);*/

        setStatusAndNavigation(getBind().main);

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(view -> onBackPressed());
        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText("Closed Service Request");
        window.setStatusBarColor(Color.parseColor("#173584"));

        sharedPreferences = getApplicationContext().getSharedPreferences("users", Context.MODE_PRIVATE);
        ed = sharedPreferences.edit();
        lview = findViewById(R.id.closedlist);
        dataSyncService = new DataSync(this);

        DataSync.setSyncCallback(this);

        sharedPrefs = new SharedPrefs(this);
        pDialog = new ProgressDialog(this);
        pDialog.setMessage("Please wait..");
        pDialog.setIndeterminate(true);
        pDialog.setCancelable(false);
        pDialog.show();

        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_COMPLAINT + sharedPrefs.getEngId(), 3);

    }

    @Override
    public void onResume() {
        // TODO Auto-generated method stub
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
                    installationModel.setStatus(obj.has("status") ? obj.get("status").toString() : "");
                    installationModel.setModelid(obj.has("model_id") ? obj.get("model_id").toString() : "");
                    installationModel.setName(obj.has("name") ? obj.get("name").toString() : "");
                    installationModel.setContact_no(obj.has("contact_no") ? obj.get("contact_no").toString() : "");
                    installationModel.setStatus_name(obj.has("status_name") ? obj.get("status_name").toString() : "");
                    installationModel.setBtr_flag(obj.has("btr_flag") ? obj.get("btr_flag").toString() : "");

                    if (obj.get("repair_status").toString().equals("10")){
                        complaintModelArrayList.add(installationModel);
                    }

                }

                ClosedAdapter installationClosedAdapter = new ClosedAdapter(ClosedList.this, complaintModelArrayList);
                lview.setAdapter(installationClosedAdapter);
            }
        } catch (JSONException e) {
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
    public ClosedBinding getViewBinding() {
        return ClosedBinding.inflate(getLayoutInflater());
    }
}
