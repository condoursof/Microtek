package com.csplmrepair.microtek.ui.service.amc.close;

import android.app.ProgressDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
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
import com.csplmrepair.microtek.databinding.AmcClosedListBinding;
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

public class AMCClosed extends BaseActivity<AmcClosedListBinding, ViewModel> implements NewSyncCallback {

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
        toolbar_title.setText(R.string.amc_closed);
        lview = findViewById(R.id.amc_closed_listView);

        dataSyncService = new DataSync(this);
        DataSync.setSyncCallback(this);

        sharedPrefs = new SharedPrefs(this);
        pDialog = new ProgressDialog(this);
        pDialog.setMessage("Please wait..");
        pDialog.setIndeterminate(true);
        pDialog.setCancelable(false);
        pDialog.show();

        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_AMC_CLOSED_LIST + sharedPrefs.getEngId(), 1);

    }

    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {
        if (apiNumber == 1) {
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
                Log.d("TAG", "updateAMCPendingResponse: " + jsonArray);
                System.out.println(jsonArray.length());
                if (jsonArray.length() != 0) {
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject obj = (JSONObject) jsonArray.get(i);
                        ComplaintMasterModel installationModel = new ComplaintMasterModel();
                        installationModel.setJob_no(obj.has("amcid") ? obj.get("amcid").toString() : "");
                        installationModel.setStatus(obj.has("status") ? obj.get("status").toString() : "");
                        installationModel.setName(obj.has("customer_name") ? obj.get("customer_name").toString() : "");
                        complaintModelArrayList.add(installationModel);
                    }
                    AMCClosedAdapter amcClosedAdapter = new AMCClosedAdapter(AMCClosed.this, complaintModelArrayList,"Close");
                    lview.setAdapter(amcClosedAdapter);
                }
            } catch (JSONException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                Toast.makeText(AMCClosed.this, "Response Json Error" + e.getMessage(), Toast.LENGTH_SHORT).show();
            }

        }

    }

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public AmcClosedListBinding getViewBinding() {
        return AmcClosedListBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.checkSimValidation(this, sharedPrefs);
    }
}
