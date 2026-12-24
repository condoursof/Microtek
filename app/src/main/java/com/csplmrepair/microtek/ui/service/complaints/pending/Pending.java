package com.csplmrepair.microtek.ui.service.complaints.pending;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.NoConnectionError;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.imp.CommonRepositoryImp;
import com.csplmrepair.microtek.data.model.PaymentStatusDetailModel;
import com.csplmrepair.microtek.domain.usecase.PendingInvtUseCase;
import com.csplmrepair.microtek.ui.MyApplication;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;
import com.csplmrepair.microtek.databinding.PendingListBinding;
import com.csplmrepair.microtek.ui.base.GenericViewModelFactory;
import com.csplmrepair.microtek.ui.service.complaints.pending.inverter.PendingEditViewModel;
import com.csplmrepair.microtek.ui.utils.Constant;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.NewSyncCallback;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;

public class Pending extends BaseActivity<PendingListBinding,ViewModel> implements NewSyncCallback {

    ListView lview;
    DataSync dataSyncService;
    SharedPrefs sharedPrefs;
    ArrayList<ComplaintMasterModel> complaintModelArrayList;
    ProgressDialog pDialog;
    PendingAdapter installationClosedAdapter;
    PendingListBinding binding;
    private PendingEditViewModel viewModel;
    private int paymentStatusIndex = 0;
    private String currentJobNo = "";
    private String type;
    private TextView toolbar_title;

    public Pending() {

    }
    private boolean isDataLoaded = false;
    RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = getBind();
        setStatusAndNavigation(binding.main);
        viewModel = (PendingEditViewModel) getViewModel();
        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(view -> onBackPressed());

        toolbar_title = findViewById(R.id.toolbar_title);

        type = getIntent().getStringExtra("TYPE");

        if ("PRIORITY".equalsIgnoreCase(type)) {
            toolbar_title.setText(R.string.priority_complaints);
        } else {
            toolbar_title.setText(R.string.pending_complaints);
        }
        lview = findViewById(R.id.listView1);

        dataSyncService = new DataSync(this);

        DataSync.setSyncCallback(this);

        sharedPrefs = new SharedPrefs(this);
        SharedPere.Companion.getInstance(this);

        pDialog = new ProgressDialog(this);
        pDialog.setMessage("Please wait..");
        pDialog.setIndeterminate(true);
        pDialog.setCancelable(false);
        pDialog.show();
        initObserver();
        initListener();

    }

    private void initListener() {

        binding.searchJobNo.addTextChangedListener (new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                try {
                    String text = binding.searchJobNo.getText ().toString ().toLowerCase (Locale.getDefault ());
                    if (installationClosedAdapter != null) {
                        installationClosedAdapter.filter(text);
                    }
                } catch (Exception e) {
                    e.printStackTrace ();
                }
            }
        });

        requestQueue  = Volley.newRequestQueue (this);

        installationClosedAdapter = new PendingAdapter(
                Pending.this,
                new ArrayList<>(),
                "pending",
                sharedPrefs.getEngId(),
                () -> {

//                    binding.searchJobNo.setText("");
//                    binding.searchJobNo.clearFocus();
                }
        );
        lview.setAdapter(installationClosedAdapter);

    }
    private void initObserver() {

        viewModel.paymentStatusLiveData.observe(this, paymentStatusList -> {

            if (paymentStatusList != null && !paymentStatusList.isEmpty()) {

                PaymentStatusDetailModel payStatusModel = paymentStatusList.get(0);

                for (ComplaintMasterModel model : complaintModelArrayList) {

                    if (model.getJob_no().equalsIgnoreCase(payStatusModel.getJobNo())) {

                        if ("CHARGED".equalsIgnoreCase(payStatusModel.getPaymentStatus())) {

                            model.setPaymentCharged(true);

                        } else {

                            model.setPaymentCharged(false);
                        }

                        break;
                    }
                }

                installationClosedAdapter.notifyDataSetChanged();
            }

            paymentStatusIndex++;

            if (paymentStatusIndex < complaintModelArrayList.size()) {

                currentJobNo = complaintModelArrayList
                        .get(paymentStatusIndex)
                        .getJob_no();

                viewModel.getPaymentStatus(currentJobNo);
            }
        });
    }

    private void checkInternetStatus() {

        MyApplication app = (MyApplication) getApplication();

        if (app != null && app.isInternetAvailable()) {


            if (!isDataLoaded) {
                isDataLoaded = true;

                pendingComplaintList(SharedPere.Companion.getBaseUrl()+WebApi.GET_COMPLAINT_NEW + sharedPrefs.getEngId());

            }

        } else {
            Log.d("NET", "Internet OFF");
            binding.searchJobNo.setVisibility(View.GONE);
            binding.listView1.setVisibility(View.GONE);
            binding.msgImg.setVisibility(VISIBLE);
            binding.msgTv.setVisibility(VISIBLE);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        pendingComplaintList(SharedPere.Companion.getBaseUrl()+WebApi.GET_COMPLAINT_NEW + sharedPrefs.getEngId());

    }


    @Override
    public void onResume() {
        super.onResume();
        Utils.checkSimValidation(this, sharedPrefs);
        isDataLoaded = false;
        binding.searchJobNo.setText("");
        binding.searchJobNo.clearFocus();
        checkInternetStatus();
        dataSyncService = new DataSync(this);
        DataSync.setSyncCallback(this);

        MyApplication app = (MyApplication) getApplication();

        app.setNetworkListener(new MyApplication.NetworkListener() {
            @Override
            public void onNetworkAvailable() {
                runOnUiThread(() -> {
                    Log.d("NET", "Internet BACK → auto reload");

                    isDataLoaded = false;
                    checkInternetStatus();
                    binding.searchJobNo.setVisibility(VISIBLE);
                    binding.listView1.setVisibility(VISIBLE);
                    binding.msgImg.setVisibility(GONE);
                    binding.msgTv.setVisibility(GONE);
                });
            }

            @Override
            public void onNetworkLost() {
                runOnUiThread(() -> {
                    Log.d("NET", "Internet LOST");
                    binding.searchJobNo.setVisibility(View.GONE);
                    binding.listView1.setVisibility(GONE);
                    binding.msgImg.setVisibility(VISIBLE);
                    binding.msgTv.setVisibility(VISIBLE);
                });
            }
        });
    }

    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {
        if (apiNumber == 3) {
            if (response.length() > 0) {
                updateInstallationPending(response);
            }
            else {
                pDialog.dismiss();
            }
        }
    }

    ArrayList<String> mArrayList = new ArrayList<>();

    @Override
    public void onAPIError(int apiNumber, VolleyError error) {
        pDialog.dismiss();
    }

    private boolean hasTypeP = false;
    private boolean alreadyShow = false;
    private final ArrayList<ComplaintMasterModel> priorityCallList = new ArrayList<>();
    private void updateInstallationPending(JSONArray jsonArray) {

        if (jsonArray.length() > 0) {

//            if(binding.msgTv.getVisibility()==VISIBLE){
//                showError(false, "Something Went Wrong");
//            }

            mArrayList.clear();

            complaintModelArrayList = new ArrayList<>();

            priorityCallList.clear();
            hasTypeP = false;

            try {


                if (jsonArray.length() != 0) {



                    for (int i = 0; i < jsonArray.length(); i++) {

                        JSONObject obj = (JSONObject) jsonArray.get(i);

                        ComplaintMasterModel installationModel = new ComplaintMasterModel();
                        installationModel.setCust_id(obj.has("customer_id") ? obj.get("customer_id").toString() : "");
                        installationModel.setJob_no(obj.has("job_no") ? obj.get("job_no").toString() : "");
                        installationModel.setOpen_date(obj.has("open_date") ? obj.get("open_date").toString() : "");
                        installationModel.setSerial_no(obj.has("serial_no") ? obj.get("serial_no").toString() : "");
                        installationModel.setWarranty_status(obj.has("warranty_status") ? obj.get("warranty_status").toString() : "");
                        installationModel.setCancel_rejection_reason_flag(obj.has("cancel_rejection_reason_flag") ? obj.get("cancel_rejection_reason_flag").toString() : "");
                        installationModel.setModel(obj.has("model") ? obj.get("model").toString() : "");
                        installationModel.setProduct_id(obj.has("product_id") ? obj.get("product_id").toString() : "");
                        installationModel.setStatus(obj.has("status") ? obj.get("status").toString() : "");
                        installationModel.setModelid(obj.has("model_id") ? obj.get("model_id").toString() : "");
                        installationModel.setName(obj.has("name") ? obj.get("name").toString() : "");
                        installationModel.setContact_no(obj.has("contact_no") ? obj.get("contact_no").toString() : "");
                        installationModel.setAddress1(obj.has("address1") ? obj.get("address1").toString() : "");
                        installationModel.setSerial_validate(obj.has("serial_validate") ? obj.get("serial_validate").toString() : "");
                        installationModel.setBtr_flag(obj.has("btr_flag") ? obj.get("btr_flag").toString() : "");
                        installationModel.setC_type(obj.has("c_type") ? obj.get("c_type").toString() :"");
                        installationModel.setRepair_status(obj.has("repair_status") ? obj.get("repair_status").toString() :"");
                        installationModel.setEsti_data_flag(obj.has("esti_data_flag") ? obj.get("esti_data_flag").toString() :"");
                        installationModel.setFrt_flag(obj.has("frt_flag") ? obj.get("frt_flag").toString() :"");
                        installationModel.setAllow_serial_change(obj.has("allow_serial_change") ? obj.getString("allow_serial_change").equalsIgnoreCase("TRUE")?true:false:false);

                        installationModel.setCall_type(obj.has("call_type") ? obj.get("call_type").toString() :"");
                        installationModel.setPhase_type(obj.has("phase_type") ? obj.get("phase_type").toString() :"");

                        if (obj.get("repair_status").toString().equals("2")
                                || obj.get("repair_status").toString().equals("5")
                                || obj.get("repair_status").toString().equals("7")
                                || (obj.get("repair_status").toString().equals("72")
                                && obj.get("status").toString().equals("2"))
                                || (obj.get("repair_status").toString().equals("71")
                                && obj.get("status").toString().equals("2"))) {

                            if (!installationModel.getC_type().equalsIgnoreCase("Installation")) {

                                if ("PRIORITY".equalsIgnoreCase(type)) {

                                    if ("PRIORITY".equalsIgnoreCase(installationModel.getPhase_type())) {
                                        complaintModelArrayList.add(installationModel);
                                    }
                                }
                                else {

                                    if ("PRIORITY".equalsIgnoreCase(installationModel.getPhase_type())) {
                                        priorityCallList.add(installationModel);
                                        hasTypeP = true;
                                    }

                                    if (installationModel.getPhase_type() == null || !"PRIORITY".equalsIgnoreCase(installationModel.getPhase_type())) {
                                        complaintModelArrayList.add(installationModel);
                                    }
                                }
                            }
                        }

                    }

                    priorityCallList.sort((p1, p2) -> p1.getOpen_date().compareToIgnoreCase(p2.getOpen_date()));
                    complaintModelArrayList.sort((p1, p2) -> p1.getOpen_date().compareToIgnoreCase(p2.getOpen_date()));

                    installationClosedAdapter.notifiyAdaptor(complaintModelArrayList);

                    paymentStatusIndex = 0;

                    if (!complaintModelArrayList.isEmpty()) {
                        currentJobNo = complaintModelArrayList.get(0).getJob_no();
                        viewModel.getPaymentStatus(currentJobNo);
                    }

                    if (hasTypeP && !"PRIORITY".equalsIgnoreCase(type) && !alreadyShow) {
                        showAlert(priorityCallList);
                        alreadyShow =true;
                    }

                    pDialog.dismiss();

                }
            } catch (JSONException e) {
                Toast.makeText(Pending.this, "Response Json Error" + e.getMessage(), Toast.LENGTH_SHORT).show();
            }

        }
        else{
//            showError(true,"No Complaint Found");
        }

    }



    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == Constant.PENDING_RETURN && resultCode == RESULT_OK) {
            if(data != null && data.getStringExtra("msg") != null){
                Toast.makeText(this, data.getStringExtra("msg"), Toast.LENGTH_SHORT).show();
            }

        }

    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

    }

    @Override
    protected void onPause() {
        super.onPause();
        ((MyApplication) getApplication()).setNetworkListener(null);
    }

    @Override
    @NonNull
    public PendingEditViewModel getViewModel() {

        GenericViewModelFactory<PendingEditViewModel> factory =
                new GenericViewModelFactory<>(
                        PendingEditViewModel.class,
                        () -> new PendingEditViewModel(
                                new PendingInvtUseCase(new CommonRepositoryImp())
                        )
                );

        return new ViewModelProvider(this, factory)
                .get(PendingEditViewModel.class);
    }

    @NonNull
    @Override
    public PendingListBinding getViewBinding() {
        return PendingListBinding.inflate(getLayoutInflater());
    }

    private void pendingComplaintList(final String reqURL) {

        if (NetUtils.checkConnection(getApplicationContext())) {

            try {

                JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                        reqURL,

                        response -> {

                            try {

                                if (response.length() > 0) {

                                    updateInstallationPending(response);

                                } else {

                                    pDialog.dismiss();
                                    showError(true, "No Data Found");
                                }

                            } catch (Exception e) {

                                pDialog.dismiss();
                                showError(true, "Parsing Error");
                            }

                        },

                        error -> {

                            pDialog.dismiss();

                            if (error instanceof TimeoutError) {

                                showError(true, "Request Timeout");

                            } else if (error instanceof NoConnectionError) {

                                showError(true, "No Internet Connection");

                            } else if (error instanceof ServerError) {

                                showError(true, "Server Error");

                            } else if (error instanceof NetworkError) {

                                showError(true, "Network Error");

                            } else {

                                showError(true, "Something Went Wrong");
                            }
                        })

                {

                    @Override
                    protected Response<JSONArray> parseNetworkResponse(NetworkResponse response) {

                        if (response.headers == null) {

                            response = new NetworkResponse(
                                    response.statusCode,
                                    response.data,
                                    Collections.emptyMap(),
                                    response.notModified,
                                    response.networkTimeMs);
                        }

                        return super.parseNetworkResponse(response);
                    }
                };

                jsonArrayRequest.setRetryPolicy(
                        new DefaultRetryPolicy(
                                (1000 * 15) * 5,
                                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

                requestQueue.add(jsonArrayRequest);
                requestQueue.getCache().clear();

            }

            catch (Exception e) {

                pDialog.dismiss();
                showError(true, "Something Went Wrong");
            }

        } else {

            pDialog.dismiss();
            showError(true, "No Internet Connection");
        }

    }

    private void showError(boolean b, String noComplaintFound) {

        binding.msgTv.setText(noComplaintFound);

        if(b){
            binding.listView1.setVisibility(GONE);
            binding.msgTv.setVisibility(VISIBLE);
        }
        else{
            binding.listView1.setVisibility(VISIBLE);
            binding.msgTv.setVisibility(GONE);


        }
    }

    public void showAlert(ArrayList<ComplaintMasterModel> priorityList) {

        if (priorityList == null || priorityList.isEmpty()) {
            return;
        }

        ComplaintMasterModel oldestPriorityCall = priorityList.get(0);

        String jobNo = oldestPriorityCall.getJob_no();
        String pendingAging = getPendingAging(oldestPriorityCall.getOpen_date());

        int priorityCount = priorityList.size();

        String message =
                "You have " + priorityCount + " pending Priority Calls in your Priority Bucket."
                        + "\n\n"
                        + "Priority Service Request: " + jobNo + " is currently pending."
                        + "\n\n"
                        + "Pending Aging: " + pendingAging
                        + "\n"
                        + "Promised TAT: 24 Hours";

       AlertDialog alertDialog =new AlertDialog.Builder(this)
                .setTitle("Priority Call Alert")
                .setMessage(message)
                .setIcon(R.drawable.caution)
                .setNegativeButton("Stay", (dialog, which) -> {
                    dialog.dismiss();
                })
                .setPositiveButton("Go Priority", (dialog, which) -> {
                    moveToPriorityBucket();
                    dialog.dismiss();
                })
                .setCancelable(false)
                .create();


        alertDialog.setOnShowListener(dialog -> {
            int titleId = getResources().getIdentifier(
                    "alertTitle", "id", "android"
            );

            TextView titleView = alertDialog.findViewById(titleId);

            if (titleView != null) {
                titleView.setTextColor(Color.RED);
            }
        });

        alertDialog.show();

    }

    private String getPendingAging(String openDate) {

        if (openDate == null || openDate.trim().isEmpty()) {
            return "N/A";
        }

        try {

            SimpleDateFormat sdf =
                    new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            sdf.setLenient(false);

            Date startDate = sdf.parse(openDate);

            if (startDate == null) {
                return "N/A";
            }

            long difference = System.currentTimeMillis() - startDate.getTime();

            if (difference < 0) {
                difference = 0;
            }

            long totalSeconds = difference / 1000;

            if (totalSeconds < 60) {

                return totalSeconds + " Second"
                        + (totalSeconds != 1 ? "s" : "");

            } else {

                long totalMinutes = totalSeconds / 60;

                if (totalMinutes < 60) {

                    return totalMinutes + " Minute"
                            + (totalMinutes != 1 ? "s" : "");

                } else {

                    long totalHours = totalMinutes / 60;

                    return totalHours + " Hour"
                            + (totalHours != 1 ? "s" : "");
                }
            }

        } catch (ParseException e) {

            return "N/A";
        }
    }

    private void moveToPriorityBucket() {

        type = "PRIORITY";
        toolbar_title.setText(R.string.priority_complaints);

        pendingComplaintList(
                SharedPere.Companion.getBaseUrl()
                        + WebApi.GET_COMPLAINT_NEW
                        + sharedPrefs.getEngId()
        );
    }

}