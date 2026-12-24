package com.csplmrepair.microtek.ui.stock.receive;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ExpandableListView;
import android.widget.ImageView;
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

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ReceivedStockActivity extends BaseActivity<ActivityReceiveStockBinding, ViewModel> {

    ExpandableListView receiveStockList;
    List<ChallanModel> ReceivedStockListDocumentDetail;
    HashMap<String, List<DispatchStockModel>> receivedListDocumentStockDetail;
    ReceivedStockAdapter listAdapter;
    ProgressDialogHandler pd;
    SharedPrefs sp;
    private  ActivityReceiveStockBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
       /* setContentView(R.layout.activity_receive_stock);*/
        sp = new SharedPrefs (this);
        setStatusAndNavigation(getBind().main);
        binding = getBind();

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#173584"));
        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(view -> onBackPressed());
        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText("Received Material");
        receiveStockList = findViewById(R.id.receive_stock_list);
        pd = new ProgressDialogHandler(this);
        if (NetUtils.checkConnection(this)) {
            pd.show();
            getStockFromServer();
        } else {
            Toast.makeText(this, "No Internet Connection. Please connect to internet", Toast.LENGTH_SHORT).show();
            new Handler(Looper.getMainLooper()).postDelayed(() -> onBackPressed(), 1500);
        }
    }

    private void getStockFromServer() {

        final RequestQueue requestQueue = Volley.newRequestQueue(this);
        SharedPrefs sp = new SharedPrefs(this);
        String userid = sp.getEngId();
        String url = SharedPere.Companion.getBaseUrl()+WebApi.GET_STOCK_RECEIVE_LIST + userid;
        ReceivedStockListDocumentDetail = new ArrayList<>();
        receivedListDocumentStockDetail = new HashMap<>();
        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    pd.hide();
                    try {
                        if (!response.isEmpty()) {
                            JSONArray jsonArray = new JSONArray(response);
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonStock = jsonArray.getJSONObject(i);
                                ChallanModel challanModel = new ChallanModel();
                                challanModel.setChallanNo(jsonStock.getString("challan_no"));
                                challanModel.setChallanDate(jsonStock.getString("challan_date"));
                                JSONArray jsonArray1 = jsonStock.getJSONArray("challandetails");
                                List<DispatchStockModel> detailList = new ArrayList<DispatchStockModel>();
                                for (int j = 0; j < jsonArray1.length(); j++) {
                                    JSONObject detailJson = jsonArray1.getJSONObject(j);
                                    DispatchStockModel stock = new DispatchStockModel();
                                    stock.setJobNo(detailJson.getString("part_name"));
                                    stock.setPartCode(detailJson.getString("partcode"));
                                    stock.setQty(detailJson.getString("assignqty"));
                                    stock.setStatus(detailJson.getString("item_total"));
                                    stock.setReceiveQty(detailJson.getString("receiveqty"));
                                    stock.setFreshQty(detailJson.getString("okqty"));
                                    stock.setDamageQty(detailJson.getString("damageqty"));
                                    stock.setShortQty(detailJson.getString("shortqty"));
                                    //stock.setExcessQty(detailJson.getString("excessqty"));
                                    detailList.add(stock);
                                }
                                if (jsonStock.getString("status").equalsIgnoreCase("Received")) {
                                    receivedListDocumentStockDetail.put(jsonStock.getString("challan_no"), detailList);
                                    ReceivedStockListDocumentDetail.add(challanModel);
                                }
                            }
                            if (ReceivedStockListDocumentDetail.size() == 0) {
                                Toast.makeText(ReceivedStockActivity.this, "Sorry No Received Data Found", Toast.LENGTH_SHORT).show();
                            }
                            listAdapter = new ReceivedStockAdapter(ReceivedStockActivity.this, ReceivedStockListDocumentDetail, receivedListDocumentStockDetail, false);
                            receiveStockList.setAdapter(listAdapter);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    requestQueue.stop();
                },
                error -> {
                    pd.hide();
                    requestQueue.stop();
                    Toast.makeText(ReceivedStockActivity.this, "Timeout; Please try Again...", Toast.LENGTH_SHORT).show();
                }
        );
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                (1000 * 60) * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.getCache().clear();
        requestQueue.add(stringRequest);
    }

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public ActivityReceiveStockBinding getViewBinding() {
        return ActivityReceiveStockBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.checkSimValidation(this, sp);
    }
}
