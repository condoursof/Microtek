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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModel;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.SerialListOKQtyResponse;
import com.csplmrepair.microtek.data.model.Stock;
import com.csplmrepair.microtek.data.retrofit.client.ApiClient;
import com.csplmrepair.microtek.databinding.ActivityFreshReturnSerialBinding;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.NewScanActivity;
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
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;

/**
 * Redesigned Fresh Return (SN) screen with expandable serial selection, barcode scanning,
 * search-based serial auto-selection, and Return Qty synchronized to checked serials.
 */
public class FreshReturnSerialActivity extends BaseActivity<ActivityFreshReturnSerialBinding, ViewModel> {

    private static final int REQUEST_CODE_SCAN = 2001;
    private static final String TAG = "FreshReturnSerial";

    private ProgressDialog progressDialog;
    private List<Stock> stocks = new ArrayList<>();
    private List<FreshReturnSerialItem> returnItems = new ArrayList<>();
    private String userid;
    private SharedPrefs sp;
    private FreshReturnSerialAdapter adapter;
    private ActivityFreshReturnSerialBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setStatusAndNavigation(getBind().main);
        binding = getBind();
        initToolbar();
        initComponent();
        initListener();
        getStockFromServer();
    }

    private void initToolbar() {
        if (isBeta()) {
            binding.toolbarTitle.setText(getResources().getString(R.string.sn_return_inventory) + "(Beta)");
        } else {
            binding.toolbarTitle.setText(getResources().getString(R.string.sn_return_inventory));
        }

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#173584"));

        binding.toolbarBack.setOnClickListener(view -> onBackPressed());
        binding.toolbarView.setVisibility(View.VISIBLE);
        binding.toolbarView.setOnClickListener(view -> intent(ReturnStockListActivity.class));
    }

    private void initComponent() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Please Wait...");
        progressDialog.setIndeterminate(false);
        progressDialog.setCancelable(false);

        sp = new SharedPrefs(this);
        userid = sp.getEngId();
    }

    private void initListener() {
        binding.returnStock.setOnClickListener(v -> {
            if (NetUtils.checkConnection(this)) {
                if (stocks != null && !stocks.isEmpty()) {
                    progressDialog.show();
                    binding.returnStock.setVisibility(View.GONE);
                    returnStock();
                } else {
                    Toast.makeText(this, "Sorry!! there is no part to return.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "No Internet Connection. Please connect to internet", Toast.LENGTH_SHORT).show();
            }
        });

        binding.searchProductCode.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (adapter != null) {
                    adapter.filter(s != null ? s.toString() : "");
                }
            }
        });

        binding.qrCode.setOnClickListener(v -> {
            Intent intent = new Intent(this, NewScanActivity.class);
            intent.putExtra("activity", "Return");
            startActivityForResult(intent, REQUEST_CODE_SCAN);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_SCAN && resultCode == REQUEST_CODE_SCAN && data != null) {

            String scannedSerial = data.getStringExtra("serial");

            if (scannedSerial == null || scannedSerial.trim().isEmpty()) {
                return;
            }
            if (adapter == null || returnItems.isEmpty()) {
                Toast.makeText(this, "Inventory list is empty", Toast.LENGTH_SHORT).show();
                return;
            }

            FreshReturnSerialAdapter.ScanResult scanResult = adapter.selectSerialByScan(scannedSerial);
            binding.searchProductCode.setText(scannedSerial);
            binding.searchProductCode.setSelection(scannedSerial.length());

            if (scanResult == FreshReturnSerialAdapter.ScanResult.MATCHED) {
                Toast.makeText(this, "Serial is matched", Toast.LENGTH_SHORT).show();
            } else if (scanResult == FreshReturnSerialAdapter.ScanResult.ALREADY_SELECTED) {
                Toast.makeText(this, "Already checked", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Serial is not matched: serial=" + scannedSerial, Toast.LENGTH_SHORT).show();
            }
        }
    }


    private void returnStock() {
        Map<String, List<String>> selectedSerialsByPart = adapter != null
                ? adapter.getSelectedSerialsByPartCode()
                : Collections.emptyMap();

        JSONArray jsonArray = new JSONArray();
        for (Stock stock : stocks) {
            int qtyVal = 0;
            try {
                qtyVal = Integer.parseInt(stock.getReturnQty());
            } catch (NumberFormatException ignored) {
            }
            if (qtyVal > 0) {
                try {
                    List<String> selectedSerials = selectedSerialsByPart.get(stock.getPartid());
                    JSONArray serialListArray = new JSONArray();
                    StringBuilder serials = new StringBuilder();
                    if (selectedSerials != null) {
                        for (String serial : selectedSerials) {
                            // serialListArray.put(serial);
                            serials.append(serial).append(",");
                        }
                    }

                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("partcode", stock.getPartid());
                    jsonObject.put("qty", serialListArray.length() > 0
                            ? String.valueOf(serialListArray.length())
                            : stock.getReturnQty());
                    jsonObject.put("returnType", "Fresh");
                    jsonObject.put("Serials", serials.substring(0, serials.length() - 1));
                    jsonArray.put(jsonObject);
                } catch (Exception e) {
                    Log.e(TAG, "Failed to build return JSON", e);
                }
            }
        }

        if (jsonArray.length() > 0) {
            if (NetUtils.checkConnection(this)) {
                JSONObject jsonObject = new JSONObject();
                try {
                    jsonObject.put("STNdetails", jsonArray);
                    jsonObject.put("eng_id", userid);
                } catch (Exception e) {
                    Log.e(TAG, "Failed to wrap STNdetails JSON", e);
                    progressDialog.dismiss();
                }
                if (progressDialog != null) {
                    progressDialog.dismiss();
                }


                progressDialog.show();
                binding.returnStock.setVisibility(View.GONE);
                returnStocks(jsonObject); //@kajal uncomment
            } else {
                progressDialog.dismiss();
                binding.returnStock.setVisibility(View.VISIBLE);
                Toast.makeText(this, "No Internet Connection. Please connect to internet", Toast.LENGTH_SHORT).show();
            }
        } else {
            progressDialog.dismiss();
            binding.returnStock.setVisibility(View.VISIBLE);
            Toast.makeText(this, "Please Select atleast one serial to return.", Toast.LENGTH_SHORT).show();
        }
    }

    public void returnStocks(JSONObject jsonObjectReq) {
        binding.returnStock.setVisibility(View.GONE);
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(
                Request.Method.POST,
                SharedPere.Companion.getBaseUrl() + WebApi.RETURN_STOCK2,
                response -> {
                    requestQueue.stop();
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        progressDialog.dismiss();
                        binding.returnStock.setVisibility(View.VISIBLE);
                        if (jsonObject.has("response")) {
                            if (jsonObject.getString("response").equalsIgnoreCase("1")) {
                                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                                builder.setMessage("Your inventory return document (" + jsonObject.getString("challan_no") + ") has been generated.")
                                        .setCancelable(false)
                                        .setPositiveButton("OK", (dialog, which) -> {
                                            getStockFromServer();
                                            dialog.cancel();
                                        });
                                AlertDialog alert = builder.create();
                                alert.setTitle(jsonObject.getString("msg"));
                                alert.show();
                            } else {
                                Toast.makeText(this, jsonObject.getString("msg"), Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(this, "Something went wrong!!!", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        progressDialog.dismiss();
                        binding.returnStock.setVisibility(View.VISIBLE);
                        Log.e(TAG, "Error parsing return response", e);
                    }
                },
                error -> {
                    binding.returnStock.setVisibility(View.VISIBLE);
                    progressDialog.dismiss();
                    Toast.makeText(this, "Timeout; Please try Again...", Toast.LENGTH_SHORT).show();
                    requestQueue.stop();
                }
        ) {
            @Override
            protected Response<String> parseNetworkResponse(NetworkResponse response) {
                if (response.headers == null) {
                    response = new NetworkResponse(
                            response.statusCode,
                            response.data,
                            Collections.emptyMap(),
                            response.notModified,
                            response.networkTimeMs
                    );
                }
                return super.parseNetworkResponse(response);
            }

            @Override
            protected Map<String, String> getParams() {
                HashMap<String, String> map = new HashMap<>();
                map.put("FRESHJSON", jsonObjectReq.toString());
                return map;
            }
        };
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                (1000 * 60) * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        requestQueue.add(stringRequest);
        requestQueue.getCache().clear();
    }
    private void getStockFromServer() {
        progressDialog.show();

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        String url = SharedPere.Companion.getBaseUrl() + WebApi.GET_ENG_STOCK + userid;

        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    progressDialog.dismiss();
                    try {
                        if (!response.isEmpty()) {
                            stocks = new ArrayList<>();
                            returnItems = new ArrayList<>();

                            JSONArray jsonArray = new JSONArray(response);

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonStock = jsonArray.getJSONObject(i);
                                Stock stock = new Stock();
                                stock.setPartid(jsonStock.getString("partcode"));
                                stock.setPartname(jsonStock.getString("partname"));
                                stock.setPrice(jsonStock.getString("sale_price"));
                                stock.setFreshQty(jsonStock.getString("Fresh Qty"));
                                stock.setPartSerial(jsonStock.getString("part_searilized"));
                                stock.setReturnQty("0");

                                List<Stock.SerialDetail> serialDetails = new ArrayList<>();
                                if (jsonStock.has("serialdetails") && !jsonStock.isNull("serialdetails")) {
                                    JSONArray serialArray = jsonStock.optJSONArray("serialdetails");
                                    if (serialArray != null) {
                                        for (int j = 0; j < serialArray.length(); j++) {
                                            JSONObject serialObj = serialArray.optJSONObject(j);
                                            if (serialObj != null) {
                                                Stock.SerialDetail serialDetail = new Stock.SerialDetail();
                                                serialDetail.setImei1(serialObj.optString("imei1", ""));
                                                serialDetail.setPart(serialObj.optString("part", ""));
                                                serialDetails.add(serialDetail);
                                            }
                                        }
                                    }
                                }
                                stock.setSerialdetails(serialDetails);

                                if (!"0".equalsIgnoreCase(jsonStock.getString("Fresh Qty"))
                                        && stock.getPartSerial().equalsIgnoreCase("Y")) {
                                    stocks.add(stock);
                                    returnItems.add(new FreshReturnSerialItem(stock));
                                }
                            }

                            adapter = new FreshReturnSerialAdapter(
                                    returnItems,
                                    this::fetchSerialsForItem,
                                    this::scrollRecyclerToTop
                            );
                            binding.mRecyclerView.setLayoutManager(new LinearLayoutManager(this));
                            binding.mRecyclerView.setAdapter(adapter);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing eng stock", e);
                    }
                    requestQueue.stop();
                },
                error -> {
                    progressDialog.dismiss();
                    requestQueue.stop();
                    Toast.makeText(this, "Timeout; Please try Again...", Toast.LENGTH_SHORT).show();
                }
        );
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                (1000 * 60) * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        requestQueue.getCache().clear();
        requestQueue.add(stringRequest);
    }

    private void fetchSerialsForItem(FreshReturnSerialItem item) {
        if (item.isSerialsLoading() || item.isSerialsLoaded()) {
            return;
        }
        item.setSerialsLoading(true);
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }

        String type = getString(R.string.okQty);
        ApiClient.getApiCall()
                .serialList(userid, item.getStock().getPartid(), type)
                .enqueue(new Callback<List<SerialListOKQtyResponse>>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<List<SerialListOKQtyResponse>> call,
                            @NonNull retrofit2.Response<List<SerialListOKQtyResponse>> response
                    ) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        if (response.isSuccessful() && adapter != null) {
                            adapter.updateSerialsForPart(item, response.body());
                        } else if (adapter != null) {
                            adapter.setSerialLoadFailed(item);
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<List<SerialListOKQtyResponse>> call,
                            @NonNull Throwable t
                    ) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        if (adapter != null) {
                            adapter.setSerialLoadFailed(item);
                        }
                    }
                });
    }

    private void scrollRecyclerToTop() {
        binding.mRecyclerView.post(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            RecyclerView.LayoutManager layoutManager = binding.mRecyclerView.getLayoutManager();
            if (layoutManager instanceof LinearLayoutManager) {
                ((LinearLayoutManager) layoutManager).scrollToPositionWithOffset(0, 0);
            } else {
                binding.mRecyclerView.scrollToPosition(0);
            }
        });
    }

    public void intent(Class<?> cls) {
        Intent i = new Intent(this, cls);
        startActivity(i);
    }

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public ActivityFreshReturnSerialBinding getViewBinding() {
        return ActivityFreshReturnSerialBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.checkSimValidation(this, sp);
    }
}
