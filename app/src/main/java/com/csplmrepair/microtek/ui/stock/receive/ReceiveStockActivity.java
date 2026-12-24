package com.csplmrepair.microtek.ui.stock.receive;

import android.app.ProgressDialog;
import android.content.Intent;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ExpandableListView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.databinding.ActivityReceiveStockBinding;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.ProgressDialogHandler;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;
import com.csplmrepair.microtek.data.model.ChallanModel;
import com.csplmrepair.microtek.data.model.DispatchStockModel;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.reflect.TypeToken;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ReceiveStockActivity extends BaseActivity<ActivityReceiveStockBinding, ViewModel> {
    ExpandableListView receiveStockList;
    ProgressDialogHandler pd;
    ProgressDialog progressDialog;
    ReceiveStockAdapter listAdapter;
    List<ChallanModel> listDocumentDetail;
    HashMap<String, List<DispatchStockModel>> listDocumentStockDetail;
    LinearLayout button;
    String userid = "";
    SharedPrefs sp;
    public static int scanedQty = 0;
    public static JSONArray pickListdetails = new JSONArray ();
    public static JSONArray pickListImage = new JSONArray ();
    public static String Serial_partCode = "";
    public int RESULT_CODE = -1;

    private ActivityReceiveStockBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate (savedInstanceState);
     /*   setContentView (R.layout.activity_receive_stock);*/

        setStatusAndNavigation (getBind ().main);
        binding = getBind ();

        progressDialog = new ProgressDialog (this);
        progressDialog.setMessage ("Please Wait...");
        progressDialog.setCancelable (false);
        progressDialog.setIndeterminate (false);
        Window window = getWindow ();
        window.addFlags (WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor (Color.parseColor ("#173584"));
        ImageView toolbar_back = findViewById (R.id.toolbar_back);
        ImageView receiveStockView = findViewById (R.id.toolbar_view);
        receiveStockView.setVisibility (View.VISIBLE);
        sp = new SharedPrefs (this);
        userid = sp.getEngId ();
        receiveStockView.setOnClickListener (view -> intent (ReceivedStockActivity.class));
        toolbar_back.setOnClickListener (v -> onBackPressed ());
        TextView toolbar_title = findViewById (R.id.toolbar_title);
        toolbar_title.setText ("Receive Material");
        receiveStockList = findViewById (R.id.receive_stock_list);
        button = findViewById (R.id.button_layout);
        receiveStockList.setGroupIndicator (null);

        receiveStockList.setOnItemClickListener ((parent, view, position, id) -> {
            if (receiveStockList.isGroupExpanded (position)) {
                receiveStockList.collapseGroup (position);
            } else {
                receiveStockList.expandGroup (position);
            }
        });

        pd = new ProgressDialogHandler (this);
        if (NetUtils.checkConnection (this)) {
            pd.show ();
            getStockFromServer ();
        } else {
            Toast.makeText (this, "No Internet Connection. Please connect to internet", Toast.LENGTH_SHORT).show ();
            new Handler (Looper.getMainLooper ()).postDelayed (() -> onBackPressed (), 1500);
        }

    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed ();
        return super.onSupportNavigateUp ();
    }

    private void getStockFromServer() {

        final RequestQueue requestQueue = Volley.newRequestQueue (this);
        String url = SharedPere.Companion.getBaseUrl()+WebApi.GET_STOCK_RECEIVE_LIST + userid;
        listDocumentDetail = new ArrayList<> ();
        listDocumentStockDetail = new HashMap<> ();

        // Initialize a new StringRequest
        StringRequest stringRequest = new StringRequest (
                Request.Method.GET,
                url,
                response -> {
                    pd.hide ();
                    try {
                        Log.d ("TAG", "getStockFromServer: " + response);
                        if (!response.isEmpty ()) {
                            listDocumentDetail.clear ();
                            listDocumentStockDetail.clear ();
                            JSONArray jsonArray = new JSONArray (response);
                            for (int i = 0; i < jsonArray.length (); i++) {
                                JSONObject jsonStock = jsonArray.getJSONObject (i);
                                ChallanModel challanModel = new ChallanModel ();
                                challanModel.setChallanNo (jsonStock.getString ("challan_no"));
                                challanModel.setChallanDate (jsonStock.getString ("challan_date"));
                                challanModel.setChecked (false);

                                JSONArray jsonArray1 = jsonStock.getJSONArray ("challandetails");
                                List<DispatchStockModel> detailList = new ArrayList<> ();

                                JSONArray serialDetailArray = jsonStock.getJSONArray ("serialdetails");
                                List<DispatchStockModel.ReceivedSerial> serialdetails = new ArrayList<> ();

                                for (int j = 0; j < serialDetailArray.length (); j++) {
                                    JSONObject serialJson = serialDetailArray.getJSONObject (j);
                                    DispatchStockModel.ReceivedSerial serial = new DispatchStockModel.ReceivedSerial ();
                                    serial.setImei1 (serialJson.has ("imei1") ? serialJson.getString ("imei1") : "");
                                    serial.setPart (serialJson.has ("part") ? serialJson.getString ("part") : "");
                                    serialdetails.add (serial);
                                }



                                for (int j = 0; j < jsonArray1.length (); j++) {

                                    JSONObject detailJson = jsonArray1.getJSONObject (j);

                                    DispatchStockModel stock = new DispatchStockModel ();

                                    stock.setChallan_no(jsonStock.getString ("challan_no"));
                                    stock.setJobNo (detailJson.getString ("part_name"));
                                    stock.setPartCode (detailJson.getString ("partcode"));
                                    stock.setQty (detailJson.getString ("okqty"));
                                    stock.setStatus (detailJson.getString ("item_total"));
                                    stock.setReceiveQty (detailJson.getString ("okqty"));

                                    stock.setPartSerializ (detailJson.has ("partSerializ") ? detailJson.getString ("partSerializ") : "");



                                    if (stock.getPartSerializ ().equals ("Y")) {
                                        stock.setScanQty (0);

                                    } else {
                                        stock.setScanQty (Integer.parseInt (detailJson.getString ("okqty")));
                                    }


                                    stock.setDamageQty ("0");
                                    stock.setExcessQty ("0");
                                    stock.setFreshQty (detailJson.getString ("okqty"));
                                    stock.setShortQty ("0");
                                    detailList.add (stock);
                                }

                               /* Gson gson = new Gson();
                                Type listType = new TypeToken<ArrayList<DispatchStockModel.ReceivedSerial>>() {}.getType();
                                JSONArray serialDetailArray = jsonStock.has("serial_details") ? jsonStock.getJSONArray("serial_details") : new JSONArray();
                                ArrayList<DispatchStockModel.ReceivedSerial> receiverList = gson.fromJson(serialDetailArray.toString(), listType);*/

                                challanModel.setChallandetails(detailList);
                                challanModel.setSerial_details(serialdetails);

                                if (jsonStock.getString ("status").equalsIgnoreCase ("Processed")) {
                                    listDocumentStockDetail.put(jsonStock.getString ("challan_no"), detailList);
                                    listDocumentDetail.add(challanModel);
                                }

                            }
                            if (listDocumentDetail.isEmpty()) {
                                Toast.makeText (ReceiveStockActivity.this, "Sorry No Data to Receive", Toast.LENGTH_SHORT).show ();
                            }

                            listAdapter = new ReceiveStockAdapter (ReceiveStockActivity.this, listDocumentDetail, listDocumentStockDetail, receiveStockList);

                            // setting list adapter
                            receiveStockList.setAdapter (listAdapter);
                        }
                    } catch (Exception e) {
                        e.printStackTrace ();
                    }
                    requestQueue.stop ();
                },
                error -> {
                    // Do something when get error
                    pd.hide ();
                    requestQueue.stop ();
                    Toast.makeText (ReceiveStockActivity.this, "Timeout; Please try Again...", Toast.LENGTH_SHORT).show ();
                }
        );
        stringRequest.setRetryPolicy (new DefaultRetryPolicy (
                (1000 * 60) * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.getCache ().clear ();
        // Add StringRequest to the RequestQueue
        requestQueue.add (stringRequest);
    }

    public void intent(Class<?> cls) {
        Intent i = new Intent (this, cls);
        startActivity (i);
    }

    @Override
    protected void onResume() {
        super.onResume ();
        Utils.checkSimValidation(this, sp);
        if (NetUtils.checkConnection (this)) {
            pd.show ();
            getStockFromServer ();
        } else {
            Toast.makeText (this, "No Internet Connection. Please connect to internet", Toast.LENGTH_SHORT).show ();
            new Handler (Looper.getMainLooper ()).postDelayed (() -> onBackPressed (), 1500);
        }
    }

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public ActivityReceiveStockBinding getViewBinding() {
        return ActivityReceiveStockBinding.inflate (getLayoutInflater ());
    }
}
