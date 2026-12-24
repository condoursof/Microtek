package com.csplmrepair.microtek.ui.stock.defective;

import android.app.ProgressDialog;
import android.database.sqlite.SQLiteDiskIOException;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ExpandableListView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.PartDefectiveModel;
import com.csplmrepair.microtek.databinding.ActivityDefectiveStockListBinding;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;

public class PartDefectiveListActivity extends BaseActivity<ActivityDefectiveStockListBinding, ViewModel> {

    SharedPrefs sp;
    String userid;
    ProgressDialog pDialog;
    private RequestQueue requestQueue;
    ArrayList<PartDefectiveModel> complaintModelArrayList;
    ExpandableListView closedlist;

    private ActivityDefectiveStockListBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate (savedInstanceState);
      /*  setContentView (R.layout.activity_defective_stock_list);*/

        setStatusAndNavigation(getBind().main);
        binding = getBind();

        Window window = getWindow ();
        window.addFlags (WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor (Color.parseColor ("#173584"));
        ImageView toolbar_back = findViewById (R.id.toolbar_back);
        toolbar_back.setOnClickListener (view -> onBackPressed ());
        TextView toolbar_title = findViewById (R.id.toolbar_title);
        closedlist = findViewById (R.id.closedlist);
        toolbar_title.setText ("Part Found Defective");
        sp = new SharedPrefs (this);
        userid = sp.getEngId ();
        pDialog = new ProgressDialog (this);
        pDialog.setMessage ("Please wait..");
        pDialog.setIndeterminate (true);
        pDialog.setCancelable (false);
        pDialog.show ();
        requestQueue = Volley.newRequestQueue (this);
        if (NetUtils.checkConnection (PartDefectiveListActivity.this)) {
            getMethod (SharedPere.Companion.getBaseUrl()+WebApi.Part_Defective_List + userid, 3);
        } else {
            Toast.makeText (PartDefectiveListActivity.this, "No Internet Connection. Please connect to internet", Toast.LENGTH_SHORT).show ();
        }

    }

    public void getMethod(final String reqURL, final int reqtype) {

        try {
            JsonArrayRequest jsonArrayRequest = new JsonArrayRequest (reqURL, response -> {
                pDialog.dismiss ();
                Log.d ("DEMO20:", "postMethod: requestType:" + reqtype + " ,URL =>" + reqURL + " REsponse:" + response);
                try {
                    updateInstallationPending (response);
                } catch (SQLiteDiskIOException x) {
                    x.printStackTrace ();
                } catch (Exception e) {
                    e.printStackTrace ();
                }
            }, error -> {
                Log.d ("onErrorResponse: ", error.toString () + " :Url:" + reqURL);
                Toast.makeText (this, "Timeout; Please try Again..." + error.networkResponse, Toast.LENGTH_SHORT).show ();
                pDialog.dismiss ();
            }) {
                @Override
                protected Response<JSONArray> parseNetworkResponse(NetworkResponse response) {
                    if (response.headers == null) {
                        response = new NetworkResponse (
                                response.statusCode,
                                response.data,
                                Collections.<String, String>emptyMap (),
                                response.notModified,
                                response.networkTimeMs);
                    }
                    return super.parseNetworkResponse (response);
                }
            };
            jsonArrayRequest.setRetryPolicy (new DefaultRetryPolicy (
                    (1000 * 15) * 5,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add (jsonArrayRequest);
            requestQueue.getCache ().clear ();
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }


    private void updateInstallationPending(JSONArray jsonArray) {

        complaintModelArrayList = new ArrayList<> ();
        try {
            Log.d ("TAG", "updateInstallationPendingResponse: " + jsonArray);
            System.out.println (jsonArray.length ());
            if (jsonArray.length () != 0) {
                for (int i = 0; i < jsonArray.length (); i++) {
                    JSONObject obj = (JSONObject) jsonArray.get (i);
                    PartDefectiveModel partDefectiveModel = new PartDefectiveModel ();
                    partDefectiveModel.setJob_no (obj.has ("job_no") ? obj.get ("job_no").toString () : "");
                    partDefectiveModel.setEntry_date (obj.has ("entry_date") ? obj.get ("entry_date").toString () : "");
                    partDefectiveModel.setEng_id (obj.has ("eng_id") ? obj.get ("eng_id").toString () : "");
                    partDefectiveModel.setPart_name (obj.has ("part_name") ? obj.get ("part_name").toString () : "");
                    partDefectiveModel.setPartcode (obj.has ("partcode") ? obj.get ("partcode").toString () : "");
                    partDefectiveModel.setSerial_no (obj.has ("serial_no") ? obj.get ("serial_no").toString () : "");
                    partDefectiveModel.setQty (obj.has ("qty") ? obj.get ("qty").toString () : "");
                    partDefectiveModel.setPart_searilized (obj.has ("part_searilized") ? obj.get ("part_searilized").toString () : "");

                    complaintModelArrayList.add (partDefectiveModel);

                }
                DefectiveAdapter installationClosedAdapter = new DefectiveAdapter (PartDefectiveListActivity.this, complaintModelArrayList);
                closedlist.setAdapter (installationClosedAdapter);
            }
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace ();
            Toast.makeText (getApplicationContext (), "Response Json Error" + e.getMessage (), Toast.LENGTH_SHORT).show ();
        }
        pDialog.dismiss ();
    }

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public ActivityDefectiveStockListBinding getViewBinding() {
        return ActivityDefectiveStockListBinding.inflate (getLayoutInflater());
    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.checkSimValidation(this, sp);
    }
}
