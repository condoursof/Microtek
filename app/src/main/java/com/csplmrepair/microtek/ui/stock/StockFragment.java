package com.csplmrepair.microtek.ui.stock;

import static com.csplmrepair.microtek.ui.server.ServerNameKt.isWMSBuild;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.Stock;
import com.csplmrepair.microtek.ui.stock.defective.PartFoundDefectiveActivity;
import com.csplmrepair.microtek.ui.stock.defective.PartFoundDefectiveWMSActivity;
import com.csplmrepair.microtek.ui.stock.dispatched.DispatchStockActivity;
import com.csplmrepair.microtek.ui.stock.metrial.MaterialRequestActivity;
import com.csplmrepair.microtek.ui.stock.receive.ReceiveStockActivity;
import com.csplmrepair.microtek.ui.stock.returns.FreshReturnSerialActivity;
import com.csplmrepair.microtek.ui.stock.returns.NonSNReturnStockActivity;
import com.csplmrepair.microtek.ui.stock.serialList.SerialList;
import com.csplmrepair.microtek.ui.stock.serialList.StockItemListener;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.InternetConnection;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.NewSyncCallback;
import com.csplmrepair.microtek.ui.utils.ProgressDialogHandler;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StockFragment extends Fragment implements NewSyncCallback, StockItemListener {

    private static final String TAG = "StockFragment";
    private static final int API_STOCK = 6;
    private View rootView;
    private RecyclerView mRecyclerView;
    private EditText searchForProductCode;
    private ImageView stockDownload;

    private ProgressDialogHandler pd;
    private ProgressDialog progressDialog;

    private File folder;

    private SharedPrefs sharedPrefs;
    private DataSync dataSyncService;
    private RequestQueue requestQueue;
    private String stockReportLink = "";
    private List<Stock> stocks = new ArrayList<>();
    private StockAdapter adapter;
    private LinearLayout receiveMaterialTxtView;
    private LinearLayout dispatchStockTxtView;
    private LinearLayout requestMaterialTxtView;
    private LinearLayout freshReturnSN;
    private LinearLayout freshReturnNonSN;
    private LinearLayout requestFoundDefective;
    private boolean firstResume = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        rootView = inflater.inflate(R.layout.fragment_stock, container, false);

        initializeViews();
        initializeServices();
        initializeRecyclerView();
        initializeSearch();
        initializeClickListeners();
        initializeDownloadFolder();

        if (getActivity() != null) {getActivity().setTitle("Stock");}
        loadStock();
        return rootView;
    }

    private void initializeViews() {

        mRecyclerView = rootView.findViewById(R.id.mRecyclerView);
        searchForProductCode = rootView.findViewById(R.id.searchProductCode);
        receiveMaterialTxtView = rootView.findViewById(R.id.receive_material_TxtView);
        dispatchStockTxtView = rootView.findViewById(R.id.dispatch_stock_TxtView);
        requestMaterialTxtView = rootView.findViewById(R.id.request_material_TxtView);
        freshReturnNonSN = rootView.findViewById(R.id.freshReturnNonSN);
        freshReturnSN = rootView.findViewById(R.id.freshReturnSN);
        requestFoundDefective = rootView.findViewById(R.id.request_found_defective);

        if (getActivity() != null) {
            stockDownload = getActivity().findViewById(R.id.stock_download);
        }
    }
    private void initializeServices() {

        if (getContext() == null) {
            return;
        }

        sharedPrefs = new SharedPrefs(getContext());
        dataSyncService = new DataSync(getContext());
        DataSync.setSyncCallback(this);
        requestQueue = Volley.newRequestQueue(getContext());
        pd = new ProgressDialogHandler(getContext());
        pd.setMassage("Please Wait...");
        progressDialog = new ProgressDialog(getContext());

        progressDialog.setMessage("Downloading...");
        progressDialog.setCancelable(false);
        progressDialog.setIndeterminate(false);
    }
    private void initializeRecyclerView() {

        if (getContext() == null) {
            return;
        }
        mRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        mRecyclerView.setHasFixedSize(true);
    }
    private void initializeSearch() {

        searchForProductCode.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }
            @Override
            public void afterTextChanged(Editable s) {
                try {
                    String text = s.toString().toLowerCase(Locale.getDefault());

                    if (adapter != null) {
                        adapter.filter(text);
                    }

                } catch (Exception e) {

                    Log.e(TAG, "Search filter error", e);
                }
            }
        });
    }
    private void initializeClickListeners() {

        requestFoundDefective.setOnClickListener(view -> {

            if (NetUtils.checkConnection(getContext()) /*&& sharedPrefs.getIsAttendanceMarked()*/) {
                if(isWMSBuild()){
                    intent(PartFoundDefectiveWMSActivity.class);
                }else{
                    intent(PartFoundDefectiveActivity.class);
                }

            } else {

                showToast("No Internet Connection. Please connect to internet");
               /* if(!sharedPrefs.getIsAttendanceMarked()){
                    showToast("Attendance Not Marked. Please check");
                }else{
                    showToast("No Internet Connection. Please connect to internet");
                }*/

            }
        });

        receiveMaterialTxtView.setOnClickListener(view -> {

            if (NetUtils.checkConnection(getContext())) {
                intent(ReceiveStockActivity.class);
            } else {
                showToast("No Internet Connection. Please connect to internet");
            }
        });

        dispatchStockTxtView.setOnClickListener(view -> {

            if (NetUtils.checkConnection(getContext())) {

                intent(DispatchStockActivity.class);
            } else {
                showToast("No Internet Connection. Please connect to internet");
            }
        });

        requestMaterialTxtView.setOnClickListener(view -> {

            if (NetUtils.checkConnection(getContext())) {
                intent(MaterialRequestActivity.class);
            } else {
                showToast("No Internet Connection. Please connect to internet");
            }
        });

        freshReturnNonSN.setOnClickListener(view -> {

            if (NetUtils.checkConnection(getContext())) {

                intent(NonSNReturnStockActivity.class);
            } else {
                showToast("No Internet Connection. Please connect to internet");
            }
        });

        freshReturnSN.setOnClickListener(view -> {
            if (NetUtils.checkConnection(getContext())) {
                intent(FreshReturnSerialActivity.class);
              //  intent(SerializeReturnStockActivity.class);
            } else {
                showToast("No Internet Connection. Please connect to internet");
            }
        });

        if (stockDownload != null) {
            stockDownload.setOnClickListener(view -> downloadStockReport());
        }
    }
    private void initializeDownloadFolder() {

        try {
            folder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                    .getAbsolutePath() + "/Microtek File");

            if (!folder.exists()) {
                folder.mkdirs();
            }

        } catch (Exception e) {

            Log.e(TAG, "Folder creation error", e);
        }
    }
    private void loadStock() {

        if (!isAdded() || getContext() == null) {
            return;
        }

        if (sharedPrefs == null) {
            sharedPrefs = new SharedPrefs(getContext());
        }

        if (dataSyncService == null) {
            dataSyncService = new DataSync(getContext());
            DataSync.setSyncCallback(this);
        }

        if (!NetUtils.checkConnection(getContext())) {
            hideLoader();
            showToast("No Internet Connection. Please connect to internet");
            return;
        }

        showLoader();

        String engId = sharedPrefs.getEngId();
        String url = SharedPere.Companion.getBaseUrl() + WebApi.GET_ENG_STOCK + engId;
        dataSyncService.getMethod(url, API_STOCK);
    }
    private void showLoader() {

        try {
            if (pd != null) {
                pd.show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Loader show error", e);
        }
    }
    private void hideLoader() {

        try {
            if (pd != null) {
                pd.hide();
            }
        } catch (Exception e) {
            Log.e(TAG, "Loader hide error", e);
        }
    }
    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {

        if (apiNumber != API_STOCK) {return;}
        hideLoader();

        if (!isAdded()) {return;}
        updateStockMaster(response);
    }
    @Override
    public void onAPIError(int apiNumber, VolleyError error) {

        if (apiNumber != API_STOCK) {
            return;
        }
        hideLoader();
        if (!isAdded()) {
            return;
        }
        showToast("Unable to load stock. Please try again.");
    }
    private void intent(Class<?> cls) {

        if (!isAdded() || getActivity() == null) {
            return;
        }
        Intent i = new Intent(getActivity(), cls);
        startActivity(i);
    }
    private void updateStockMaster(JSONArray jsonArray) {

        try {

            stocks = new ArrayList<>();
            stockReportLink = "";

            if (jsonArray == null) {
                updateRecyclerView();
                return;
            }

            for (int i = 0; i < jsonArray.length(); i++) {

                JSONObject jsonStock = jsonArray.getJSONObject(i);

                String partCode = jsonStock.optString("partcode", "");
                String partName = jsonStock.optString("partname", "");
                String price = jsonStock.optString("sale_price", "");
                String freshQty = jsonStock.optString("Fresh Qty", "0");
                String faultyQty = jsonStock.optString("Faulty Qty", "0");
                String reportLink = jsonStock.optString("stock_report_link", "");
                String setPartSerial = jsonStock.optString("part_searilized", "");
                Stock stock = new Stock();

                stock.setPartcode(partCode);
                stock.setPartname(partName);
                stock.setPrice(price);
                stock.setFreshQty(freshQty);
                stock.setFaultyQty(faultyQty);
                stock.setStock_report_link(reportLink);
                stock.setPart_searilized(setPartSerial);

                stocks.add(stock);

                if (!isEmpty(reportLink)) {stockReportLink = reportLink;}
            }

            updateRecyclerView();

        } catch (JSONException e) {

            hideLoader();

            if (isAdded()) {
                showToast("Response Json Error: " + e.getMessage());
            }
        }
    }
    private void updateRecyclerView() {

        if (!isAdded()) {return;}

        if (stocks != null && !stocks.isEmpty()) {
            searchForProductCode.setVisibility(View.VISIBLE);
        } else {
            searchForProductCode.setVisibility(View.GONE);
        }
        adapter = new StockAdapter(stocks, this,getContext(),sharedPrefs.getEngId());
        mRecyclerView.setAdapter(adapter);

    }
    private void downloadStockReport() {

        if (getContext() == null) {
            return;
        }

        if (!InternetConnection.isInternetConnected(getContext())) {
            showToast("No Internet Connection");
            return;
        }

        if (isEmpty(stockReportLink) || "null".equalsIgnoreCase(stockReportLink.trim())) {
            showToast("No data");
            return;
        }

        try {
            Uri uri = Uri.parse(stockReportLink);
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);

        } catch (Exception e) {

            Log.e(TAG, "Unable to open stock report", e);
            showToast("No data");
        }
    }
    @Override
    public void onResume() {

        super.onResume();
        Utils.checkSimValidation(getContext(),sharedPrefs);
        if (firstResume) {
            firstResume = false;
            return;
        }

        if (getContext() != null) {

            if (dataSyncService == null) {
                dataSyncService = new DataSync(getContext());
            }
            DataSync.setSyncCallback(this);
            loadStock();
        }
    }
    @Override
    public void onOkQtyClick(@NonNull String qty, int position, @NonNull String partCode) {

        if (!isAdded() || getActivity() == null) {
            return;
        }

        SerialList dialog = new SerialList();
        dialog.setData(sharedPrefs.getEngId(), partCode, getResources().getString(R.string.okQty), qty);
        dialog.show(getActivity().getSupportFragmentManager(), "InventorySerialList");
    }
    @Override
    public void onFaultyQtyClick(@NonNull String qty, int position, @NonNull String partCode) {

        if (!isAdded() || getActivity() == null) {
            return;
        }
        SerialList dialog = new SerialList();
        dialog.setData(sharedPrefs.getEngId(), partCode, getResources().getString(R.string.faulty), qty);
        dialog.show(getActivity().getSupportFragmentManager(), "InventorySerialList");
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
    private void showToast(String message) {

        if (isAdded() && getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }
    @Override
    public void onDestroyView() {
        hideLoader();
        adapter = null;
        mRecyclerView = null;
        searchForProductCode = null;
        super.onDestroyView();
    }

}