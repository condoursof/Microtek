package com.csplmrepair.microtek.ui.stock.returns;

import android.app.ProgressDialog;
import android.graphics.Color;
import android.os.Bundle;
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
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.ChallanModel;
import com.csplmrepair.microtek.data.model.DispatchStockModel;
import com.csplmrepair.microtek.databinding.ActivityReturnStockListBinding;
import com.csplmrepair.microtek.ui.stock.dispatched.DispatchedStockAdapter;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ReturnStockListActivity extends BaseActivity<ActivityReturnStockListBinding, ViewModel> {

    SharedPrefs sp;

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public ActivityReturnStockListBinding getViewBinding() {
        return ActivityReturnStockListBinding.inflate(getLayoutInflater());
    }

    String userid;
    ExpandableListView expListView;
    DispatchedStockAdapter listAdapter;
    List<ChallanModel> listDocumentDetail;
    HashMap<String, List<DispatchStockModel>> listDocumentStockDetail;
    RequestQueue requestQueue;
    ProgressDialog prgDialog;
    /*Spinner returnType;
    ArrayList<String> returnTypeList;*/

    private ActivityReturnStockListBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setStatusAndNavigation(getBind().main);
        binding= getBind();

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#173584"));
        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(view -> onBackPressed());
        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText("Return Inventory");
        sp = new SharedPrefs(this);
        userid = sp.getEngId();
        expListView = findViewById(R.id.dispatched_stock_list);
        //returnType = findViewById(R.id.return_type);
        expListView.setDividerHeight(5);
        expListView.setOnGroupClickListener((parent, view, groupPosition, id) -> true);
        prgDialog = new ProgressDialog(ReturnStockListActivity.this, R.style.Custom);
        if (NetUtils.checkConnection(ReturnStockListActivity.this)) {
            getServerData();
        } else {
            Toast.makeText(ReturnStockListActivity.this, "No Internet Connection. Please connect to internet", Toast.LENGTH_SHORT).show();
        }
        /*returnTypeList = new ArrayList<>();
        returnTypeList.add("Faulty");
        returnTypeList.add("Fresh");
        ArrayAdapter<String> returnTypeAdapter = new ArrayAdapter<>
                (this, R.layout.custom_spinner_item_layout,
                        returnTypeList);
        returnTypeAdapter.setDropDownViewResource(R.layout.custom_spinner_item_layout);
        returnType.setAdapter(returnTypeAdapter);
        returnType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (NetUtils.checkConnection(ReturnStockListActivity.this)) {
                    getServerData();
                } else {
                    Toast.makeText(ReturnStockListActivity.this, "No Internet Connection. Please connect to internet", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        returnType.setSelection(0);*/

    }

    public void getServerData() {
        listDocumentDetail = new ArrayList<>();
        listDocumentStockDetail = new HashMap<>();
        prgDialog.show();
        requestQueue = Volley.newRequestQueue(ReturnStockListActivity.this);
        //String url = "";
        /*if (returnType.getSelectedItemPosition() == 1)
            url = SharedPere.Companion.getBaseUrl()+WebApi.RETURN_STOCK_LIST + userid;
        else if (returnType.getSelectedItemPosition() == 0)
            url = SharedPere.Companion.getBaseUrl()+WebApi.RETURN_FAULTY_STOCK_LIST + userid;*/
        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                SharedPere.Companion.getBaseUrl()+WebApi.RETURN_STOCK_LIST + userid,
                response -> {

                    prgDialog.dismiss();

                    try {
                        if (!response.isEmpty()) {
                            JSONArray jsonArray = new JSONArray(response);
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonStock = jsonArray.getJSONObject(i);
                                ChallanModel challanModel = new ChallanModel();
                                challanModel.setChallanNo(jsonStock.getString("challan_no"));
                                challanModel.setChallanDate(jsonStock.getString("dispatch_date"));
                                challanModel.setChallanStatus(jsonStock.getString("status"));
                                JSONArray jsonArray1 = jsonStock.getJSONArray("dispatchdetails");
                                List<DispatchStockModel> detailList = new ArrayList<DispatchStockModel>();
                                for (int j = 0; j < jsonArray1.length(); j++) {
                                    JSONObject detailJson = jsonArray1.getJSONObject(j);
                                    DispatchStockModel stock = new DispatchStockModel();
                                    stock.setJobNo("No");
                                    stock.setPartCode(detailJson.getString("partcode"));
                                    stock.setQty(detailJson.getString("qty"));
                                    stock.setPartName(detailJson.getString("part_name"));
                                    detailList.add(stock);
                                }
                                listDocumentStockDetail.put(jsonStock.getString("challan_no"), detailList);
                                listDocumentDetail.add(challanModel);
                            }
                            listAdapter = new DispatchedStockAdapter(ReturnStockListActivity.this, listDocumentDetail, listDocumentStockDetail, true,SharedPere.Companion.getBaseUrl()+"engg_return_print.php?id=");
                            // setting list adapter
                            expListView.setAdapter(listAdapter);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    requestQueue.stop();
                },
                error -> {
                    // Do something when get error
                    prgDialog.dismiss();
                    requestQueue.stop();
                    Toast.makeText(ReturnStockListActivity.this, "Timeout; Please try Again...", Toast.LENGTH_SHORT).show();
                }
        );
        // Add StringRequest to the RequestQueue
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                (1000 * 60) * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(stringRequest);
        requestQueue.getCache().clear();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.checkSimValidation(this, sp);
    }
}
