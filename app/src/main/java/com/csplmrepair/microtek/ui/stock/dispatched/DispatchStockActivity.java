package com.csplmrepair.microtek.ui.stock.dispatched;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModel;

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
import com.csplmrepair.microtek.data.model.DispatchStockModel;
import com.csplmrepair.microtek.databinding.ActivityDispatchStockBinding;
import com.csplmrepair.microtek.ui.server.ServerNameKt;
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
import java.util.Locale;
import java.util.Map;

public class DispatchStockActivity extends BaseActivity<ActivityDispatchStockBinding, ViewModel> {

    ListView dispatchStockList;

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public ActivityDispatchStockBinding getViewBinding() {
        return ActivityDispatchStockBinding.inflate (getLayoutInflater ());
    }

    EditText searchForProductCode;
    DispatchStockAdapter listViewDataAdapter;
    LinearLayout dispatchButton;
    List<DispatchStockModel> stocks;
    SharedPrefs sp;
    String userid;
    RequestQueue requestQueue;
    ProgressDialog prgDialog;
    LinearLayout header_bar;
    private ActivityDispatchStockBinding binding;



    private boolean isScanFlagChecked(String scanFlag) {
        return scanFlag != null && !scanFlag.equalsIgnoreCase("N");
    }

    private boolean autoSelectedNonCheckableNotNeedToScan(String scanFlag) {
        return scanFlag.equalsIgnoreCase("Y");
    }

    private Map<String,Integer> magicSelectMap = new HashMap<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate (savedInstanceState);

        setStatusAndNavigation(getBind().main);
        binding = getBind();


        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sysBars.left, sysBars.top, sysBars.right, sysBars.bottom);
            return insets;
        });

        View statusBarScrim = new View(this);
        statusBarScrim.setBackgroundColor(Color.parseColor("#173584")); // your blue color


        ViewGroup.LayoutParams lp = new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                getStatusBarHeight()
        );

        addContentView(statusBarScrim, lp);


        ImageView toolbar_back = findViewById (R.id.toolbar_back);
        toolbar_back.setOnClickListener (view -> onBackPressed ());
        ImageView receiveStockView = findViewById (R.id.toolbar_view);
        receiveStockView.setVisibility (View.VISIBLE);
        receiveStockView.setOnClickListener (view -> intent (DispatchedStockActivity.class));
        TextView toolbar_title = findViewById (R.id.toolbar_title);
        toolbar_title.setText ("Engineer Faulty Inventory");
        sp = new SharedPrefs (this);
        userid = sp.getEngId ();
        header_bar = findViewById (R.id.header_bar);
        header_bar.setVisibility (View.GONE);
        dispatchStockList = findViewById (R.id.dispatch_stock_ListView);
        searchForProductCode = findViewById (R.id.searchProductCode);
        dispatchButton = findViewById (R.id.dispatch_stock);
        requestQueue = Volley.newRequestQueue (DispatchStockActivity.this);
        stocks = new ArrayList<> ();
        prgDialog = new ProgressDialog (DispatchStockActivity.this, R.style.Custom);
        prgDialog.setMessage ("Please Wait...");
        prgDialog.setCancelable (false);
        prgDialog.setIndeterminate (false);

        dispatchStockList.setOnItemClickListener ((adapterView, view, itemIndex, l) -> {
            // Get user selected item.
            Object itemObject = adapterView.getAdapter ().getItem (itemIndex);
            // Translate the selected item to DTO object.
            DispatchStockModel itemDto = (DispatchStockModel) itemObject;
            // Get the checkbox.
            CheckBox itemCheckbox = view.findViewById (R.id.list_view_item_checkbox);


            if (ServerNameKt.isWMSBuild()) {

                if(itemDto.getPartSerializ().equalsIgnoreCase("Y")) {

                    if(autoSelectedNonCheckableNotNeedToScan(itemDto.getScan_flag())){

                        allEngToCheckManually(itemDto,itemCheckbox);

                    }
                    else{
                        if(itemCheckbox.isChecked()){
                            if(autoSelectedNonCheckableNotNeedToScan(itemDto.getScan_flag())){
                                Toast.makeText(getApplicationContext(), "Serial No.: Already Selected ", Toast.LENGTH_SHORT).show();

                            }else{
                                allEngToCheckManually(itemDto,itemCheckbox);
                            }

                        }
                        else{

                            try{

                                Integer currentCount = magicSelectMap.get(itemDto.getPartId());

                                int clickCount = (currentCount != null ? currentCount : 0) + 1;

                                if (clickCount >= 3) {

                                    allEngToCheckManually(itemDto, itemCheckbox);

                                    magicSelectMap.clear();

                                } else {

                                    magicSelectMap.clear();
                                    magicSelectMap.put(itemDto.getPartId(), clickCount);
                                    Toast.makeText(getApplicationContext(), "Please scan serial number to select", Toast.LENGTH_SHORT).show();
                                }

                            } catch (Exception e) {
                                Toast.makeText(getApplicationContext(), "Catch : Please scan serial number to select", Toast.LENGTH_SHORT).show();
                            }


                        }
                    }

                }
                else {
                    allEngToCheckManually(itemDto,itemCheckbox);
                }
            }
            else {
                allEngToCheckManually(itemDto,itemCheckbox);
            }

            //Toast.makeText(getApplicationContext(), "select item text : " + itemDto.getPartId(), Toast.LENGTH_SHORT).show();
        });



        if (NetUtils.checkConnection (this)) {
            getStockFromServer ();
        } else {
            Toast.makeText (this, "No Internet Connection. Please connect to internet", Toast.LENGTH_SHORT).show ();
        }

        searchForProductCode.addTextChangedListener (new TextWatcher () {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (listViewDataAdapter != null) {
                    String text = searchForProductCode.getText ().toString ().toLowerCase (Locale.getDefault ());
                    listViewDataAdapter.filter(text);
                }
            }
        });

        dispatchButton.setOnClickListener (v -> {
            if (stocks.size () > 0) {
                prgDialog.show ();
            } else {
                Toast.makeText (DispatchStockActivity.this, "Sorry!! there is no part to dispatch.", Toast.LENGTH_SHORT).show ();
            }
            int size = stocks.size ();
            JSONArray jsonArray = new JSONArray ();
            for (int i = 0; i < size; i++) {
                DispatchStockModel dto = stocks.get (i);
                if (dto.isChecked ()) {
                    try {
                        JSONObject jsonObject = new JSONObject ();
                        jsonObject.put ("id", dto.getPartId ());
                        jsonObject.put ("job_no", dto.getJobNo ());
                        jsonObject.put ("part_code", dto.getPartCode ());
                        jsonObject.put ("qty", dto.getQty ());
                        jsonArray.put (jsonObject);
                    } catch (Exception e) {
                        e.printStackTrace ();
                    }

                    Log.d ("checked", dto.getPartId ());
                }
            }
            if (jsonArray.length () > 0) {
                dispatchButton.setVisibility (View.GONE);
                dispatchStock (jsonArray);
            } else {
                prgDialog.dismiss ();
                Toast.makeText (DispatchStockActivity.this, "Please Select atleast one part to dispatch.", Toast.LENGTH_SHORT).show ();
            }
        });

        binding.qrCode.setOnClickListener(v -> {
            Intent intent = new Intent(this, NewScanActivity.class);
            intent.putExtra("activity", "dispatched");
            startActivityForResult(intent,2001);
        });

    }

    private void allEngToCheckManually(DispatchStockModel itemDto, CheckBox itemCheckbox) {

        boolean isChecked = !itemDto.isChecked();

        itemCheckbox.setChecked(isChecked);
        itemDto.setChecked(isChecked);

        if (listViewDataAdapter != null) {
            if (isChecked) {
                listViewDataAdapter.moveCheckedItemToTop(itemDto);
                syncStocksFromAdapter();
                scrollDispatchListToTop();
            } else {
                listViewDataAdapter.refreshCheckedOrder();
                syncStocksFromAdapter();
            }
        }
    }

    private Map<String,Boolean> scannedList = new HashMap<>();

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 2001 && resultCode == 2001){
         //   Toast.makeText(this, "serialNo: "+data.getStringExtra("serial"), Toast.LENGTH_SHORT).show();

            if(!stocks.isEmpty()){
                Boolean isAlreadySelected = scannedList.getOrDefault(data.getStringExtra("serial"),false);
                boolean isSerialMatched = false;

                if(!isAlreadySelected){

                    String result = data.getStringExtra("serial");
                    binding.searchProductCode.setText(result);

                    for (int i = 0; i < stocks.size(); i++) {

                        DispatchStockModel dto = stocks.get(i);
                        String currentSerial = stocks.get(i).getSerial_no();

                       // Log.d("TTTTTTTT","result="+result+" =="+stocks.get(i).getSerial_no()+"; matched="+result.equalsIgnoreCase(currentSerial));


                        if(result.equalsIgnoreCase(currentSerial)){

                            isSerialMatched = true;

                          //  dto.setShouldChecked(true);
                            dto.setChecked(true);
                            stocks.set(i,dto);

                            scannedList.put(currentSerial,true);

                            Toast.makeText(this, "Serial is matched", Toast.LENGTH_SHORT).show();

                            if (listViewDataAdapter != null) {
                                listViewDataAdapter.setItemChanged(stocks);
                                listViewDataAdapter.moveCheckedItemToTop(dto);
                                syncStocksFromAdapter();
                                scrollDispatchListToTop();
                            }

                            break;

                        }

                    }

                    if(!isSerialMatched){
                        Toast.makeText(this, "Serial is not matched: serial="+data.getStringExtra("serial"), Toast.LENGTH_SHORT).show();
                    }
                }
                else{
                    Toast.makeText(this, "Already checked", Toast.LENGTH_SHORT).show();
                }
            }else{
                Toast.makeText(this, "Dispirited List is Empty", Toast.LENGTH_SHORT).show();
            }

        }
    }

    private int getStatusBarHeight() {
        int result = 0;
        int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            result = getResources().getDimensionPixelSize(resourceId);
        }
        return result;
    }

    public void dispatchStock(JSONArray jsonArray) {

        if(!NetUtils.checkConnection (this)) {
            dispatchButton.setVisibility (View.VISIBLE);
            Toast.makeText (this, "No Internet Connection. Please connect to internet", Toast.LENGTH_SHORT).show ();
            return;
        }


        JSONObject jsonObject = new JSONObject ();

        try {
            jsonObject.put ("eng_id", userid);
            jsonObject.put ("jobdetails", jsonArray);
        }
        catch (Exception e) {
            Toast.makeText (this, "Please check details are missing..", Toast.LENGTH_SHORT).show ();
        }

        StringRequest stringRequest = new StringRequest (Request.Method.POST, SharedPere.Companion.getBaseUrl()+WebApi.DISPATCH_FAULTY_STOCK, response ->
        {

            requestQueue.stop();

            try {

                dispatchButton.setVisibility (View.VISIBLE);

                JSONObject jsonObject1 = new JSONObject (response);

                if (jsonObject1.has ("response") && jsonObject1.has("challan_no")) {

                    if (jsonObject1.getInt ("response") == 1 && !jsonObject1.getString("challan_no").isEmpty()) {

                        scannedList.clear();

                        AlertDialog alert;
                        final AlertDialog.Builder builder = new AlertDialog.Builder (DispatchStockActivity.this);

                        prgDialog.dismiss ();

                        builder.setMessage ("Your faulty return document(" + jsonObject1.getString ("challan_no") + ") has been generated").setCancelable (false).setPositiveButton ("OK", (dialog, which) -> {
                            getStockFromServer ();
                            dialog.cancel ();
                        });

                        alert = builder.create ();
                        alert.setTitle ("Success alert!!!");
                        alert.show ();

                    }
                    else {
                        prgDialog.dismiss ();

                        AlertDialog alert;
                        final AlertDialog.Builder builder = new AlertDialog.Builder (DispatchStockActivity.this);

                        prgDialog.dismiss ();

                        builder.setMessage ("Your faulty return document(" + jsonObject1.getString ("challan_no") + ") has been Failed\n\n" + jsonObject1.optString ("msg"))
                                .setCancelable (false).setPositiveButton ("OK", (dialog, which) -> {
                                    dialog.cancel ();
                                });

                        alert = builder.create ();
                        alert.setTitle ("Failed alert!!!");
                        alert.show ();
                    }

                }
            }
            catch (Exception e) {
                prgDialog.dismiss ();
            }


        }, error -> {

            dispatchButton.setVisibility (View.VISIBLE);

            prgDialog.dismiss ();

            Toast.makeText (DispatchStockActivity.this, "Timeout; Please try Again...", Toast.LENGTH_SHORT).show ();

            requestQueue.stop ();

        }) {
            @Override
            protected Response<String> parseNetworkResponse(NetworkResponse response) {
                if (response.headers == null) {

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
                map.put ("FAULTYJSON", jsonObject.toString ());
                return map;
            }
        };
        stringRequest.setRetryPolicy (new DefaultRetryPolicy (
                (1000 * 60) * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        RequestQueue requestQueue = Volley.newRequestQueue (DispatchStockActivity.this);
        requestQueue.add (stringRequest);
        requestQueue.getCache ().clear ();
    }

    private void getStockFromServer() {
        prgDialog.show ();

        String url = SharedPere.Companion.getBaseUrl()+WebApi.GET_FAUTY_STOCK + userid;

        StringRequest stringRequest = new StringRequest (
                Request.Method.GET,
                url,
                response -> {

                    prgDialog.dismiss ();
                    stocks.clear ();
                    try {
                        if (!response.isEmpty ()) {

                            JSONArray jsonArray = new JSONArray (response);
                            for (int i = 0; i < jsonArray.length (); i++) {
                                JSONObject jsonStock = jsonArray.getJSONObject (i);
                                DispatchStockModel stock = new DispatchStockModel ();
                                stock.setPartId (jsonStock.getString ("id"));
                                stock.setJobNo (jsonStock.getString ("job_no"));
                                stock.setPartCode (jsonStock.getString ("partcode"));
                                stock.setPartName (jsonStock.getString ("partname"));
                                stock.setQty (jsonStock.getString ("qty"));
                                stock.setConsumeDate (jsonStock.getString ("consumption_date"));
                                stock.setStatus (jsonStock.getString ("status"));
                                stock.setSerial_no (jsonStock.getString ("serial_no"));
                                stock.setOk2faulty (jsonStock.getString ("ok2faulty"));
                                stock.setScan_flag(jsonStock.getString ("scan_flag"));
                                stock.setPartSerializ(jsonStock.getString ("partSerializ"));


                                /*stock.setEng(jsonStock.getString("eng_id"));*/
                                stocks.add (stock);
                            }

                            listViewDataAdapter = new DispatchStockAdapter(getApplicationContext (), stocks);
                            syncStocksFromAdapter();
                            listViewDataAdapter.notifyDataSetChanged ();

                            dispatchStockList.setAdapter (listViewDataAdapter);
                        }
                    }
                    catch (Exception e) {}
                    requestQueue.stop ();
                },
                error -> {
                    // Do something when get error
                    prgDialog.dismiss ();
                    requestQueue.stop ();
                    Toast.makeText (DispatchStockActivity.this, "Timeout; Please try Again...", Toast.LENGTH_SHORT).show ();
                }
        );
        stringRequest.setRetryPolicy (new DefaultRetryPolicy (
                (1000 * 60) * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        RequestQueue requestQueue = Volley.newRequestQueue (DispatchStockActivity.this);
        // Add StringRequest to the RequestQueue
        requestQueue.add (stringRequest);
        requestQueue.getCache ().clear ();
    }

    private void syncStocksFromAdapter() {
        if (listViewDataAdapter != null && stocks != null) {
            stocks.clear();
            stocks.addAll(listViewDataAdapter.getMasterList());
        }
    }

    private void scrollDispatchListToTop() {
        if (dispatchStockList == null) {
            return;
        }
        dispatchStockList.post(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            dispatchStockList.setSelection(0);
        });
    }

    public void intent(Class<?> cls) {
        Intent i = new Intent (this, cls);
        startActivity (i);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.checkSimValidation(this, sp);
    }
}
