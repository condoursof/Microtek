package com.csplmrepair.microtek.ui.service.amc.close;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.UnderlineSpan;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.lifecycle.ViewModel;

import com.android.volley.VolleyError;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;
import com.csplmrepair.microtek.databinding.ActivityAmcViewBinding;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.NewSyncCallback;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class AMCView extends BaseActivity<ActivityAmcViewBinding, ViewModel> implements NewSyncCallback {

    SharedPrefs sharedPrefs;
    ProgressDialog pDialog;
    String Job = "";
    TextView complainRemarks, txtname, txtJob, phone, address, city, state, srNo, model, product, amc_type, amc_amt, status;

    DataSync dataSyncService;
    ComplaintMasterModel complaintMasterModel;
    Button save_btn;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setStatusAndNavigation(getBind().main);

        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(view -> onBackPressed());
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#173584"));
        Intent i = getIntent();
        Job = i.getStringExtra("id");
        sharedPrefs = new SharedPrefs(this);
        pDialog = new ProgressDialog(this);
        pDialog.setIndeterminate(false);
        pDialog.setMessage("Getting Response....");
        txtname = findViewById(R.id.name);
        txtJob = findViewById(R.id.JOB);
        phone = findViewById(R.id.phone);
        address = findViewById(R.id.address);
        city = findViewById(R.id.city);
        state = findViewById(R.id.state);
        srNo = findViewById(R.id.srNo);
        model = findViewById(R.id.model);
        product = findViewById(R.id.product);
        amc_type = findViewById(R.id.amc_type);
        amc_amt = findViewById(R.id.amc_amt);
        status = findViewById(R.id.status);
        complainRemarks = findViewById(R.id.complainRemarks);

        save_btn = findViewById(R.id.save_btn);

        dataSyncService = new DataSync(AMCView.this);
        DataSync.setSyncCallback(this);
        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText("AMC No : " + Job);
        save_btn.setOnClickListener(view -> onBackPressed());
        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_AMC_DETAIL + Job, 0);
        Log.d("TAG", "onCreateEngStock: " + SharedPere.Companion.getBaseUrl()+WebApi.GET_AMC_DETAIL + Job);
    }

    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {
        Log.d("TAG", "onAPIResponsePE: " + apiNumber);
        if (apiNumber == 0) {
            parseJobDetail(response);
        }
    }

    @Override
    public void onAPIError(int apiNumber, VolleyError error) {

    }

    private void parseJobDetail(JSONArray jsonArray) {

        if (jsonArray.length() > 0) {

            for (int i = 0; i < jsonArray.length(); i++) {
                try {
                    JSONObject obj = (JSONObject) jsonArray.get(i);
                    complaintMasterModel = new ComplaintMasterModel();
                    complaintMasterModel.setCust_id(obj.getString("customer_id"));
                    complaintMasterModel.setJob_no(obj.getString("amcid"));
                    complaintMasterModel.setOpen_date(obj.getString("open_date"));
                    complaintMasterModel.setSerial_no(obj.getString("serial_no"));
                    complaintMasterModel.setAmcid(obj.getString("amcid"));
                    complaintMasterModel.setModel(obj.getString("model"));
                    complaintMasterModel.setProduct_id(obj.getString("product_id"));
                    complaintMasterModel.setProduct(obj.getString("product_name"));
                    complaintMasterModel.setStatus(obj.getString("status_name"));
                    complaintMasterModel.setModelid(obj.getString("model_id"));
                    complaintMasterModel.setName(obj.getString("name"));
                    complaintMasterModel.setContact_no(obj.getString("contact_no"));
                    complaintMasterModel.setAddress1(obj.getString("address"));
                    complaintMasterModel.setCity(obj.getString("city"));
                    complaintMasterModel.setState(obj.getString("state"));
                    complaintMasterModel.setLocation_code(obj.getString("location_code"));
                    txtname.setText(complaintMasterModel.getName());
                    txtJob.setText(complaintMasterModel.getJob_no());
                    address.setText(complaintMasterModel.getAddress1());
                    city.setText(complaintMasterModel.getCity());
                    state.setText(complaintMasterModel.getState());
                    SpannableString content = new SpannableString(complaintMasterModel.getContact_no());
                    content.setSpan(new UnderlineSpan(), 0, content.length(), 0);
                    phone.setText(content);
                    srNo.setText(complaintMasterModel.getSerial_no());
                    model.setText(complaintMasterModel.getModel());
                    product.setText(complaintMasterModel.getProduct());
                    amc_amt.setText(obj.getString("amc_amount"));
                    amc_type.setText(obj.getString("amc_type"));
                    status.setText(complaintMasterModel.getStatus());
                    complainRemarks.setText(obj.getString("app_remark"));

                    if(obj.getString("status").equals("52")){
                        getBind().paymentLayout.setVisibility(View.GONE);
                    }
                    else {
                        getBind().paymentLayout.setVisibility(View.VISIBLE);

                        String payment_mode = obj.has("mode_of_payment") ?obj.getString("mode_of_payment"):"";
                        getBind().paymentMode.setText(payment_mode);
                        getBind().paymentAmount.setText((obj.has("total_cost")?obj.getString("total_cost"):""));
                        getBind().trainingdate.setText((obj.has("transaction_date")?obj.getString("transaction_date"):""));
                        getBind().paymentRemark.setText((obj.has("rec_pay_remark")?obj.getString("rec_pay_remark"):""));

                         getBind().crBookNo.setText((obj.has("cr_book_no")?obj.getString("cr_book_no"):""));
                         getBind().crNo.setText((obj.has("cr_no")?obj.getString("cr_no"):""));
                         getBind().crDate.setText((obj.has("cr_date")?obj.getString("cr_date"):""));

                         if(getBind().crDate.getText().toString().isEmpty()){
                             getBind().crDateLty.setVisibility(GONE);
                         }else{
                             getBind().crDateLty.setVisibility(GONE);
                         }

                         if(getBind().crNo.getText().toString().isEmpty()){
                             getBind().crNoLty.setVisibility(GONE);
                         }else{
                             getBind().crNoLty.setVisibility(GONE);
                         }

                         if(getBind().crBookNo.getText().toString().isEmpty()){
                             getBind().crBookNoLty.setVisibility(GONE);
                         }else{
                             getBind().crBookNoLty.setVisibility(GONE);
                         }

                        if(payment_mode.equals(getString(R.string.ByCASH))){
                            getBind().transactionChequeCashHandlingTitle.setText(getString(R.string.cash_handing_charge));
                            getBind().transactionChequeCashHandlingTv.setText((obj.has("cash_handle_charg")?obj.getString("cash_handle_charg"):""));

                        }else if(payment_mode.equals(getString(R.string.ByCheque))){
                            getBind().transactionChequeCashHandlingTitle.setText(getString(R.string.chequeNo));

                            getBind().bankNameLty.setVisibility(VISIBLE);
                            getBind().bankIFSCCodeLty.setVisibility(VISIBLE);
                            getBind().bankBranchNameLty.setVisibility(VISIBLE);

                            getBind().bankName.setText((obj.has("bank_name")?obj.getString("bank_name"):""));
                            getBind().bankbranchName.setText((obj.has("branch_name")?obj.getString("branch_name"):""));
                            getBind().bankIFSCCode.setText((obj.has("ifsc_code")?obj.getString("ifsc_code"):""));

                            getBind().transactionChequeCashHandlingTv.setText((obj.has("transaction_no1")?obj.getString("transaction_no1"):""));

                        }else{
                            getBind().transactionChequeCashHandlingTitle.setText(getString(R.string.transaction_id));
                            getBind().transactionChequeCashHandlingTv.setText((obj.has("transaction_no1")?obj.getString("transaction_no1"):""));

                        }
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
    }

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public ActivityAmcViewBinding getViewBinding() {
        return ActivityAmcViewBinding.inflate(getLayoutInflater());
    }
}