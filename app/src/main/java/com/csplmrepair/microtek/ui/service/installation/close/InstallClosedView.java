package com.csplmrepair.microtek.ui.service.installation.close;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.android.volley.VolleyError;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.databinding.InstallationviewBinding;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.NewSyncCallback;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;


public class InstallClosedView extends BaseActivity<InstallationviewBinding, ViewModel> implements NewSyncCallback {

    String engs;
    DataSync dataSyncService;
    private Intent intent;
    private TextView eng_name, customer_id, installation_no, serial_no, product_name, model, manufactured_exp_date,
            date_installation, proposed_date_of_installation, customer_address1, customer_address2, customer_city, customer_mobile,
            customer_state, status, pending_reason, remark, dateDetails;
    private View view;
    private TextView dopTextView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setStatusAndNavigation(getBind().main);

        intent = getIntent();
        engs = intent.getStringExtra("id");
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#173584"));
        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(view -> onBackPressed());
        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText("Installation No : " + engs);
        dataSyncService = new DataSync(InstallClosedView.this);
        DataSync.setSyncCallback(this);
        init();
        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_INSTALLATION_DETAIL + engs, 2);

    }

    private void init() {

        eng_name = (TextView) findViewById(R.id.eng_name);
        customer_id = (TextView) findViewById(R.id.customer_id);
        installation_no = (TextView) findViewById(R.id.installation_no);
        serial_no = (TextView) findViewById(R.id.serial_no);
        product_name = (TextView) findViewById(R.id.product_name);
        model = (TextView) findViewById(R.id.product_model_name);
        date_installation = (TextView) findViewById(R.id.date_installation);
        status = (TextView) findViewById(R.id.status);
        remark = (TextView) findViewById(R.id.remark);
        customer_address1 = (TextView) findViewById(R.id.customer_address1);
        customer_city = (TextView) findViewById(R.id.customer_city);
        customer_mobile = (TextView) findViewById(R.id.customer_mobile);
        customer_state = (TextView) findViewById(R.id.customer_state);
        dopTextView = findViewById(R.id.dopTextView);
    }

    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {
        if (apiNumber == 2) {
            parseInstallationDetails(response.toString());
        }
    }

    private void parseInstallationDetails(String jsonArray) {

        try {
            JSONArray arr = new JSONArray(jsonArray);

            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = (JSONObject) arr.get(i);
                eng_name.setText(obj.get("name").toString());
                customer_id.setText(obj.get("customer_id").toString());
                serial_no.setText(obj.get("serial_no").toString());
                product_name.setText(obj.get("product_name").toString());
                model.setText(obj.get("model").toString());
                date_installation.setText(Utils.getCurrentDate());
                customer_address1.setText(obj.get("address1").toString());
                customer_city.setText(obj.get("city").toString());
                customer_state.setText(obj.get("state").toString());
                customer_mobile.setText(obj.get("contact_no").toString());
                installation_no.setText(obj.get("job_no").toString());
                dopTextView.setText(obj.get("dop").toString());
                status.setText(obj.getString("status_name"));

               /* String payment_mode = obj.has("mode_of_pay") ?obj.getString("mode_of_pay"):"";
                getBind().paymentMode.setText(payment_mode);
                getBind().paymentAmount.setText((obj.has("tot_inv_amount")?obj.getString("tot_inv_amount"):""));
                getBind().trainingdate.setText((obj.has("transaction_date")?obj.getString("transaction_date"):""));
              //  getBind().paymentRemark.setText((obj.has("remark")?obj.getString("remark"):""));

               // getBind().crBookNo.setText((obj.has("bank_name")?obj.getString("bank_name"):""));
              //  getBind().crNo.setText((obj.has("branch_name")?obj.getString("branch_name"):""));
              //  getBind().crDate.setText((obj.has("ifsc_code")?obj.getString("ifsc_code"):""));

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

                }else{
                    getBind().transactionChequeCashHandlingTitle.setText(getString(R.string.transaction_id));
                    getBind().transactionChequeCashHandlingTv.setText((obj.has("transaction_no")?obj.getString("transaction_no"):""));

                }*/

                String payment_mode = obj.has("mode_of_payment") ?obj.getString("mode_of_payment"):"";
                getBind().paymentMode.setText(payment_mode);
                getBind().paymentAmount.setText((obj.has("total_cost")?obj.getString("total_cost"):""));
                getBind().trainingdate.setText((obj.has("transaction_date")?obj.getString("transaction_date"):""));
                getBind().paymentRemark.setText((obj.has("rec_pay_remark")?obj.getString("rec_pay_remark"):""));

             //   getBind().crBookNo.setText((obj.has("cr_book_no")?obj.getString("cr_book_no"):""));
             //   getBind().crNo.setText((obj.has("cr_no")?obj.getString("cr_no"):""));
             //   getBind().crDate.setText((obj.has("cr_date")?obj.getString("cr_date"):""));

                getBind().crBookNoLty.setVisibility(GONE);
                getBind().crNoLty.setVisibility(GONE);
                getBind().crDateLty.setVisibility(GONE);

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
            Toast.makeText(getApplicationContext(), "Response Json Error" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public void onAPIError(int apiNumber, VolleyError error) {

    }

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public InstallationviewBinding getViewBinding() {
        return InstallationviewBinding.inflate(getLayoutInflater());
    }
}