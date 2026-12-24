package com.csplmrepair.microtek.ui.service.complaints.pna;

import android.app.ProgressDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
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
import com.csplmrepair.microtek.databinding.ActivityPNABinding;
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
import java.util.Locale;

public class PNAActivity extends BaseActivity<ActivityPNABinding, ViewModel> implements NewSyncCallback {
    ListView lview;
    DataSync dataSyncService;
    SharedPrefs sharedPrefs;
    ArrayList<ComplaintMasterModel> complaintModelArrayList;
    ProgressDialog pDialog;
    EditText searchForProductCode;
    PNAAdapter installationClosedAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate (savedInstanceState);

        setStatusAndNavigation(getBind().main);

        Window window = getWindow ();
        window.addFlags (WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor (Color.parseColor ("#173584"));
        ImageView toolbar_back = findViewById (R.id.toolbar_back);
        toolbar_back.setOnClickListener (view -> onBackPressed ());
        TextView toolbar_title = findViewById (R.id.toolbar_title);
        searchForProductCode = findViewById (R.id.searchProductCode);
        toolbar_title.setText ("PNA Pending ");
        lview = findViewById (R.id.listView1);
        dataSyncService = new DataSync (this);
        DataSync.setSyncCallback (this);
        sharedPrefs = new SharedPrefs (this);
        pDialog = new ProgressDialog (this);
        pDialog.setMessage ("Please wait..");
        pDialog.setIndeterminate (true);
        pDialog.setCancelable (false);
        pDialog.show ();

        dataSyncService.getMethod (SharedPere.Companion.getBaseUrl()+WebApi.GET_COMPLAINT + sharedPrefs.getEngId (), 3);

        searchForProductCode.addTextChangedListener (new TextWatcher () {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                try {
                    String text = searchForProductCode.getText ().toString ().toLowerCase (Locale.getDefault ());
                    installationClosedAdapter.filter (text);
                } catch (Exception e) {
                    e.printStackTrace ();
                }
            }
        });

    }

    @Override
    public void onResume() {
        super.onResume ();
        Utils.checkSimValidation(this, sharedPrefs);
        dataSyncService = new DataSync (this);
        DataSync.setSyncCallback (this);
        dataSyncService.getMethod (SharedPere.Companion.getBaseUrl()+WebApi.GET_COMPLAINT + sharedPrefs.getEngId (), 3);

    }

    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {
        if (apiNumber == 3) {
            if (response.length () > 0) {
                pDialog.dismiss ();
                updateInstallationPending (response);
            } else {
                pDialog.dismiss ();
            }
        }
    }

    ArrayList<String> mArrayList = new ArrayList<> ();

    @Override
    public void onAPIError(int apiNumber, VolleyError error) {
        pDialog.dismiss ();
    }

    private void updateInstallationPending(JSONArray jsonArray) {
        if (jsonArray.length () > 0) {
            mArrayList.clear ();
            complaintModelArrayList = new ArrayList<> ();
            try {
                Log.d ("TAG", "updateInstallationPendingResponse: " + jsonArray);
                System.out.println (jsonArray.length ());
                if (jsonArray.length () != 0) {
                    for (int i = 0; i < jsonArray.length (); i++) {
                        JSONObject obj = (JSONObject) jsonArray.get (i);
                        ComplaintMasterModel installationModel = new ComplaintMasterModel ();
                        installationModel.setCust_id (obj.has ("customer_id") ? obj.get ("customer_id").toString () : "");
                        installationModel.setJob_no (obj.has ("job_no") ? obj.get ("job_no").toString () : "");
                        installationModel.setOpen_date (obj.has ("open_date") ? obj.get ("open_date").toString () : "");
                        installationModel.setSerial_no (obj.has ("serial_no") ? obj.get ("serial_no").toString () : "");
                        installationModel.setWarranty_status (obj.has ("warranty_status") ? obj.get ("warranty_status").toString () : "");
                        installationModel.setModel (obj.has ("model") ? obj.get ("model").toString () : "");
                        installationModel.setProduct_id (obj.has ("product_id") ? obj.get ("product_id").toString () : "");
                        installationModel.setStatus (obj.has ("status") ? obj.get ("status").toString () : "");
                        installationModel.setModelid (obj.has ("model_id") ? obj.get ("model_id").toString () : "");
                        installationModel.setName (obj.has ("name") ? obj.get ("name").toString () : "");
                        installationModel.setContact_no (obj.has ("contact_no") ? obj.get ("contact_no").toString () : "");
                        installationModel.setAddress1 (obj.has ("address1") ? obj.get ("address1").toString () : "");
                        installationModel.setBtr_flag(obj.has ("btr_flag") ? obj.get ("btr_flag").toString () : "");
                        installationModel.setCancel_rejection_reason_flag(obj.has("cancel_rejection_reason_flag") ? obj.get("cancel_rejection_reason_flag").toString() : "");
                        // installationModel.setCurrentDate(getCurrentDate());
                        installationModel.setEng_id(sharedPrefs.getEngId());

                        if (obj.get ("repair_status").toString ().equals ("3")) {
                            complaintModelArrayList.add (installationModel);

                            Log.d ("TAG", "updateInstallationPendingAfterSortList: " + mArrayList);
                        }
                    }
                    installationClosedAdapter = new PNAAdapter(PNAActivity.this, complaintModelArrayList, "pna");
                    lview.setAdapter (installationClosedAdapter);
                }
            } catch (JSONException e) {
                // TODO Auto-generated catch block
                e.printStackTrace ();
                Toast.makeText (PNAActivity.this, "Response Json Error" + e.getMessage (), Toast.LENGTH_SHORT).show ();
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
    public ActivityPNABinding getViewBinding() {
        return ActivityPNABinding.inflate(getLayoutInflater());
    }
}