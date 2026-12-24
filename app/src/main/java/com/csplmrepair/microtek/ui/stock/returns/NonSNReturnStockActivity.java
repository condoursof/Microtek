package com.csplmrepair.microtek.ui.stock.returns;

import static com.csplmrepair.microtek.ui.utils.common.AppVersionControlKt.isBeta;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModel;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.Stock;
import com.csplmrepair.microtek.databinding.ActivityReturnStockBinding;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class NonSNReturnStockActivity extends BaseActivity<ActivityReturnStockBinding, ViewModel> {

    ProgressDialog progressDialog;
    List<Stock> stocks;
    List<Stock> faultyStock;
    String userid;
    SharedPrefs sp;
    ReturnStockAdapter adapter;

    private ActivityReturnStockBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate (savedInstanceState);

        setStatusAndNavigation(getBind().main);
        binding= getBind();


        initToolbar();
        initComponent();
        initListener();
        getStockFromServer ();


    }

    private void initToolbar() {

        if(isBeta()){
            binding.toolbarTitle.setText(getResources().getString (R.string.non_sn_return_inventory)+"(Beta)");
        }else{
            binding.toolbarTitle.setText(getResources().getString (R.string.non_sn_return_inventory));
        }

        Window window = getWindow ();
        window.addFlags (WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor (Color.parseColor ("#173584"));

        binding.toolbarBack.setOnClickListener(view -> onBackPressed ());
        binding.toolbarView.setVisibility (View.VISIBLE);
        binding.toolbarView.setOnClickListener (view -> intent (ReturnStockListActivity.class));

    }

    private void initComponent() {

        progressDialog = new ProgressDialog (this);
        progressDialog.setMessage ("Please Wait...");
        progressDialog.setIndeterminate (false);
        progressDialog.setCancelable (false);

        sp = new SharedPrefs (this);
        userid = sp.getEngId ();

    }

    private void initListener() {
        binding.returnStock.setOnClickListener (v -> {
            if (NetUtils.checkConnection (NonSNReturnStockActivity.this)) {
                if ((!stocks.isEmpty())) {
                    progressDialog.show ();
                    binding.returnStock.setVisibility (View.GONE);
                    returnStock ();
                } else {
                    Toast.makeText (NonSNReturnStockActivity.this, "Sorry!! there is no part to return.", Toast.LENGTH_SHORT).show ();
                }
            } else {
                Toast.makeText (NonSNReturnStockActivity.this, "No Internet Connection. Please connect to internet", Toast.LENGTH_SHORT).show ();
            }
        });
        binding.searchProduct.addTextChangedListener (new TextWatcher () {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                String text = binding.searchProduct.getText ().toString ().toLowerCase (Locale.getDefault ());
                try {
                    adapter.filterData (text);
                } catch (Exception e) {
                    e.printStackTrace ();
                }
            }
        });
    }

    private void returnStock() {

        int size = stocks.size ();
        JSONArray jsonArray = new JSONArray ();

        for (int i = 0; i < size; i++) {
            Stock stock = stocks.get (i);
            if (Integer.parseInt (stock.getReturnQty ()) > 0) {
                try {
                    JSONObject jsonObject = new JSONObject ();
                    jsonObject.put ("partcode", stock.getPartid ());
                    jsonObject.put ("qty", stock.getReturnQty ());
                    jsonObject.put ("returnType", "Fresh");
                    jsonArray.put (jsonObject);
                } catch (Exception e) {
                    e.printStackTrace ();
                }
            }
        }


        if (jsonArray.length () > 0) {
            if (NetUtils.checkConnection (this)) {
                JSONObject jsonObject = new JSONObject ();
                try {
                    jsonObject.put ("STNdetails", jsonArray);
                    jsonObject.put ("eng_id", userid);
                } catch (Exception e) {
                    e.printStackTrace ();
                    // pd.hide();
                    progressDialog.dismiss ();
                }
                if (progressDialog != null) {
                    progressDialog.dismiss ();
                }
                progressDialog.show ();
                binding.returnStock.setVisibility (View.GONE);
                returnStocks (jsonObject);
            } else {
                // pd.hide();
                progressDialog.dismiss ();
                binding.returnStock.setVisibility (View.VISIBLE);
                Toast.makeText (this, "No Internet Connection. Please connect to internet", Toast.LENGTH_SHORT).show ();
                return;
            }
        } else {
            //  pd.hide();
            progressDialog.dismiss ();
            binding.returnStock.setVisibility (View.VISIBLE);
            Toast.makeText (NonSNReturnStockActivity.this, "Please Select atleast one part to return.", Toast.LENGTH_SHORT).show ();
        }
    }

    public void returnStocks(JSONObject jsonObjectReq) {
        binding.returnStock.setVisibility (View.GONE);
        RequestQueue requestQueue = Volley.newRequestQueue (this);
        Log.d ("data", jsonObjectReq.toString ());
        StringRequest stringRequest = new StringRequest (Request.Method.POST, SharedPere.Companion.getBaseUrl()+WebApi.RETURN_STOCK, response -> {
            //  pd.hide();

            requestQueue.stop ();
            Log.d ("return-response", response);
            try {

                //JSONArray JsonArray = new JSONArray(response);
                //[{"status":"yes"}]
                //if (JsonArray.length() > 0) {
                //for (int i = 0; i < JsonArray.length(); i++) {
                JSONObject jsonObject = new JSONObject (response);
                Log.d ("TAG", "returnStocks: " + response);
                progressDialog.dismiss ();
                binding.returnStock.setVisibility (View.VISIBLE);
                if (jsonObject.has ("response")) {

                    if (jsonObject.getString ("response").equalsIgnoreCase ("1")) {
                        progressDialog.dismiss ();
                        AlertDialog alert;
                        final AlertDialog.Builder builder = new AlertDialog.Builder (NonSNReturnStockActivity.this);
                        builder.setMessage ("Your inventory return document (" + jsonObject.getString ("challan_no") + ") has been generated.").setCancelable (false).setPositiveButton ("OK", (dialog, which) -> {
                            getStockFromServer ();
                            dialog.cancel ();
                        });
                        alert = builder.create ();
                        alert.setTitle (jsonObject.getString ("msg"));
                        alert.show ();
                        return;
                    } else {
                        Toast.makeText (NonSNReturnStockActivity.this, jsonObject.getString ("msg"), Toast.LENGTH_SHORT).show ();
                    }
                } else {
                    Toast.makeText (NonSNReturnStockActivity.this, "Something went wrong!!!", Toast.LENGTH_SHORT).show ();
                }
                //}
                //}
            } catch (Exception e) {
                e.printStackTrace ();
            }
        }, error -> {
            //   pd.hide();
            binding.returnStock.setVisibility (View.VISIBLE);
            progressDialog.dismiss ();
            error.printStackTrace ();
            Toast.makeText (NonSNReturnStockActivity.this, "Timeout; Please try Again...", Toast.LENGTH_SHORT).show ();
            requestQueue.stop ();
        }) {
            @Override
            protected Response<String> parseNetworkResponse(NetworkResponse response) {
                if (response.headers == null) {
                    // cant just set a new empty map because the member is final.
                    response = new NetworkResponse (
                            response.statusCode,
                            response.data,
                            Collections.<String, String>emptyMap (), // this is the important line, set an empty but non-null map.
                            response.notModified,
                            response.networkTimeMs);
                }
                return super.parseNetworkResponse (response);
            }

            @Override
            protected Map<String, String> getParams() {
                HashMap<String, String> map = new HashMap<> ();
                map.put ("FRESHJSON", jsonObjectReq.toString ());
                return map;
            }
        };
        stringRequest.setRetryPolicy (new DefaultRetryPolicy (
                (1000 * 60) * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add (stringRequest);
        requestQueue.getCache ().clear ();
    }

    private void getStockFromServer() {

        progressDialog.show ();

        RequestQueue requestQueue = Volley.newRequestQueue (this);
        String url = SharedPere.Companion.getBaseUrl()+WebApi.GET_ENG_STOCK + userid;

        StringRequest stringRequest = new StringRequest (
                Request.Method.GET,
                url,
                response -> {

                    try {
                        if (!response.isEmpty ()) {
                            progressDialog.dismiss ();
                            stocks = new ArrayList<> ();
                            faultyStock = new ArrayList<> ();
                            JSONArray jsonArray = new JSONArray (response);
                            for (int i = 0; i < jsonArray.length (); i++) {
                                JSONObject jsonStock = jsonArray.getJSONObject (i);
                                Stock stock = new Stock ();
                                stock.setPartid (jsonStock.getString ("partcode"));
                                stock.setPartname (jsonStock.getString ("partname"));
                                stock.setPrice (jsonStock.getString ("sale_price"));
                                stock.setFreshQty (jsonStock.getString ("Fresh Qty"));
                                stock.setPartSerial(jsonStock.getString ("part_searilized"));
                                stock.setReturnQty ("0");
                                if (!"0".equalsIgnoreCase (jsonStock.getString ("Fresh Qty")) && !stock.getPartSerial().equalsIgnoreCase("Y")) {
                                    stocks.add (stock);
                                }

                            }
                            adapter = new ReturnStockAdapter (stocks, 1);
                            binding.mRecyclerView.setLayoutManager (new LinearLayoutManager (NonSNReturnStockActivity.this));
                            binding.mRecyclerView.setAdapter (adapter);

                        }
                    } catch (Exception e) {
                        e.printStackTrace ();
                    }
                    requestQueue.stop ();
                },
                error -> {

                    progressDialog.dismiss ();
                    requestQueue.stop ();
                    Toast.makeText (NonSNReturnStockActivity.this, "Timeout; Please try Again...", Toast.LENGTH_SHORT).show ();
                }
        );
        stringRequest.setRetryPolicy (new DefaultRetryPolicy (
                (1000 * 60) * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.getCache ().clear ();
        requestQueue.add (stringRequest);
    }


    public void intent(Class<?> cls) {
        Intent i = new Intent (this, cls);
        startActivity (i);
    }

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public ActivityReturnStockBinding getViewBinding() {
        return ActivityReturnStockBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.checkSimValidation(this, sp);
    }
}
