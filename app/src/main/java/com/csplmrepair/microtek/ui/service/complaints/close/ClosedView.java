package com.csplmrepair.microtek.ui.service.complaints.close;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.annotation.TargetApi;
import android.app.FragmentManager;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.UnderlineSpan;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.lifecycle.ViewModel;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.VolleyError;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.RepairDetailModel;
import com.csplmrepair.microtek.databinding.ClosedDetailBinding;
import com.csplmrepair.microtek.ui.stock.receive.RepairDetailAdapter;
import com.csplmrepair.microtek.ui.utils.Constant;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.DialerHelper;
import com.csplmrepair.microtek.ui.utils.NewSyncCallback;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;


public class ClosedView extends BaseActivity<ClosedDetailBinding, ViewModel> implements NewSyncCallback {

    TextView name_txt, job_number_txt, address_txt, contact_no_txt, srno, prodetail, probser, solgiv, model, warr_st, warr_ed_dt, closeaddress2,
            residenceNumber, complainRemarks, status, dopTextView, payment_remark, payment_amount, payment_mode, cr_date, cr_no,
            cr_book_no, war_void, war_void_reason, faulty_part_retrun,tv_repl_appr_no,tv_close_type,tv_tag_no,
            tv_repl_appr_time,tv_repl_appr_date,tv_repl_appr,resolution_type_tv;
    ImageView btnClosePopup;
    String contact_no, warr_ed_st, residence_number, job1, btr_flag;
    LinearLayout warrantyEndDateLayout, partUsedLayout, payment_layout,lyt_tag_no,lyt_repl_appr_no,lyt_close_type,
            lyt_repl_appr_time, lyt_repl_appr_date,lyt_repl_appr,resolution_type_lty;
    DataSync dataSyncService;
    private PopupWindow pwindo;
    private String repl_appr_no,tag_no,doa_ar_by;

    private OnClickListener cancel_button_click_listener = new OnClickListener () {
        public void onClick(View v) {
            pwindo.dismiss ();
        }
    };

    private ClosedDetailBinding binding;
    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate (savedInstanceState);
        binding = getBind();
        setContentView(binding.getRoot());
        setStatusAndNavigation(getBind().main);

        Window window = getWindow();
        window.addFlags (WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor (Color.parseColor ("#173584"));

        ImageView toolbar_back = findViewById (R.id.toolbar_back);
        toolbar_back.setOnClickListener (view -> onBackPressed ());
        name_txt = findViewById (R.id.closeNAME);
        war_void = findViewById (R.id.war_void);
        war_void_reason = findViewById (R.id.war_void_reason);
        faulty_part_retrun = findViewById (R.id.faulty_part_retrun);
        tv_repl_appr_no = findViewById (R.id.tv_repl_appr_no);
        tv_close_type = findViewById (R.id.tv_close_type);
        lyt_close_type = findViewById (R.id.lyt_close_type);

        tv_tag_no = findViewById (R.id.tv_tag_no);

        tv_repl_appr_time = findViewById (R.id.tv_repl_appr_time);
        tv_repl_appr_date = findViewById (R.id.tv_repl_appr_date);
        tv_repl_appr = findViewById (R.id.tv_repl_appr);

        lyt_repl_appr_time = findViewById (R.id.lyt_repl_appr_time);
        lyt_repl_appr_date = findViewById (R.id.lyt_repl_appr_date);
        lyt_repl_appr = findViewById (R.id.lyt_repl_appr);
        resolution_type_lty = findViewById (R.id.resolution_type_lty);
        resolution_type_tv = findViewById (R.id.resolution_type_tv);


        job_number_txt = findViewById(R.id.JOBno);
        address_txt = findViewById(R.id.closeaddress);
        contact_no_txt = findViewById(R.id.closePHONE);
        srno = findViewById(R.id.csrno);
        model = findViewById(R.id.model);
        warr_st = findViewById(R.id.war_st);
        warr_ed_dt = findViewById(R.id.war_ed_dt);
        prodetail = findViewById(R.id.cpdeatil);
        probser = findViewById(R.id.cpobserv);
        solgiv = findViewById(R.id.csgiven);
        status = findViewById(R.id.status);
        dopTextView = findViewById(R.id.dopTextView);
        closeaddress2 = findViewById(R.id.closeaddress2);
        residenceNumber = findViewById(R.id.residenceNumber);
        complainRemarks = findViewById(R.id.cr_remark_txt);
        warrantyEndDateLayout = findViewById(R.id.warrantyEndDateLayout);
        partUsedLayout = findViewById(R.id.partUsedLayout);
        payment_layout = findViewById(R.id.payment_layout);
        lyt_tag_no = findViewById(R.id.lyt_tag_no);
        lyt_repl_appr_no = findViewById(R.id.lyt_repl_appr_no);
        cr_book_no = findViewById(R.id.cr_book_no);
        cr_no = findViewById(R.id.cr_no);
        cr_date = findViewById(R.id.cr_date);
        payment_mode = findViewById(R.id.payment_mode);
        payment_amount = findViewById(R.id.payment_amount);
        payment_remark = findViewById(R.id.payment_remark);
        contact_no_txt.setOnClickListener (v -> DialerHelper.open(ClosedView.this, "" + contact_no));
        residenceNumber.setOnClickListener (v -> DialerHelper.open(ClosedView.this, "" + residence_number));
        dataSyncService = new DataSync (ClosedView.this);
        DataSync.setSyncCallback(this);

        Intent i = getIntent();
        job1 = i.getStringExtra ("id");
        btr_flag = i.getStringExtra ("btr_flag");
        String flag = i.getStringExtra ("flag");

        cancel_reason_tv = findViewById(R.id.cancel_reason_tv);
        cancelReasonLayout = findViewById(R.id.cancelReasonLayout);

        if(flag != null && (flag.equalsIgnoreCase(Constant.RPL) || flag.equalsIgnoreCase(Constant.Closed))){
            cancelReasonLayout.setVisibility(GONE);
        }

        dataSyncService.getMethod (SharedPere.Companion.getBaseUrl()+WebApi.getJobDetails + job1, 15);

        LinearLayout warrantyVoidLayout =findViewById(R.id.warrantyVoidLayout);
        LinearLayout warrantyVoidReasonLayout =findViewById(R.id.warrantyVoidReasonLayout);
        LinearLayout faultyPartReturnLayout =findViewById(R.id.faultyPartReturnLayout);

        if(btr_flag.equalsIgnoreCase("BTR")){
            warrantyVoidLayout.setVisibility(GONE);
            warrantyVoidReasonLayout.setVisibility(GONE);
            faultyPartReturnLayout.setVisibility(GONE);
        }
        else {
            warrantyVoidLayout.setVisibility(VISIBLE);
            warrantyVoidReasonLayout.setVisibility(VISIBLE);
            faultyPartReturnLayout.setVisibility(VISIBLE);
        }

        TextView toolbar_title = findViewById (R.id.toolbar_title);
        toolbar_title.setText ("Job No : " + job1);

        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_CANCEL_REASON+Constant.EMPTY, 5);


    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId ()) {
            case android.R.id.home:
                finish ();
                clearBackStack ();
                return true;
        }
        return super.onOptionsItemSelected (item);
    }

    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    @Override
    public void onBackPressed() {
        super.onBackPressed ();
        clearBackStack ();
    }

    // CLEAR BACK STACK.
    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    private void clearBackStack() {
        final FragmentManager fragmentManager = getFragmentManager ();
        while (fragmentManager.getBackStackEntryCount () != 0) {
            fragmentManager.popBackStackImmediate ();
        }
    }

    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {
        if (apiNumber == 15) {
            parseJobDetail (response);
        }
        else if (apiNumber == 5) {
            updateCancelMAster(response);
        }
    }

    TextView  cancel_reason_tv;
    LinearLayout  cancelReasonLayout;
    public void updateCancelMAster(JSONArray arr) {

        try {
            System.out.println(arr.length());
            if (arr.length() != 0) {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = (JSONObject) arr.get(i);
                    String reason = obj.has("name") ? obj.getString("name") : "";
                    String id = obj.has("id") ? obj.getString("id") : "";
                    if(id.equals(cancelId)){
                        cancel_reason_tv.setText(reason);
                    }
                }

            }
        } catch (JSONException e) {
            Toast.makeText(this, "Response Json Error" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }


    private  String repl_appr_date="",repl_appr_time="",repl_appr="",cancelId="0",resolution_type="";
    private void parseJobDetail(JSONArray jsonArray) {

        if (jsonArray.length () > 0) {
            for (int i = 0; i < jsonArray.length (); i++) {
                JSONObject obj;
                //  Double servicechrge = 0.00;
                try {
                    obj = (JSONObject) jsonArray.get (i);
                    name_txt.setText (obj.has ("name") ? obj.get ("name").toString () : "");
                    job_number_txt.setText (obj.has ("job_no") ? obj.get ("job_no").toString () : "");
                    address_txt.setText (obj.has ("address1") ? obj.get ("address1").toString () : "");
                    contact_no_txt.setText (obj.has ("contact_no") ? obj.get ("contact_no").toString () : "");
                    srno.setText (obj.has ("serial_no") ? obj.get ("serial_no").toString () : "");
                    prodetail.setText (obj.has ("problem_detail") ? obj.get ("problem_detail").toString () : "");
                    closeaddress2.setText (obj.has ("address2") ? obj.get ("address2").toString () : "");
                    complainRemarks.setText (obj.has ("complaint_remark") ? obj.get ("complaint_remark").toString () : "");
                    warr_ed_dt.setText (obj.has ("manufactured_expiry_date") ? obj.get ("manufactured_expiry_date").toString () : "");
                    status.setText (obj.has ("status_name") ? obj.get ("status_name").toString () : "");
                    dopTextView.setText (obj.has ("dop") ? obj.get ("dop").toString () : "");
                    warr_ed_st = obj.has ("warranty_status") ? obj.get ("warranty_status").toString () : "";
                    repl_appr_no = obj.has ("repl_appr_no") ? obj.get ("repl_appr_no").toString () : "";
                    tag_no = obj.has ("tag_no") ? obj.get ("tag_no").toString () : "";
                    doa_ar_by = obj.has ("doa_ar_by") ? obj.get ("doa_ar_by").toString () : "";
                    repl_appr_date = obj.has ("repl_appr_date") ? obj.get ("repl_appr_date").toString () : "";
                    repl_appr_time = obj.has ("repl_appr_time") ? obj.get ("repl_appr_time").toString () : "";
                    cancelId = obj.has ("cancel_reason") ? obj.get ("cancel_reason").toString () : "";
                    resolution_type = obj.has ("resolution_type") ? obj.get ("resolution_type").toString () : "";
                    String cashHandleCharge = obj.has("cash_handle_charg") ? obj.get ("cash_handle_charg").toString () : "";


                    if(resolution_type.isEmpty()){
                        resolution_type_lty.setVisibility(GONE);
                    }else{
                        resolution_type_lty.setVisibility(VISIBLE);
                        resolution_type_tv.setText(resolution_type);
                    }

                    if(repl_appr_no.isEmpty()) {
                        lyt_repl_appr_no.setVisibility(GONE);

                    }else{
                        tv_repl_appr_no.setText(repl_appr_no);
                        lyt_repl_appr_no.setVisibility(VISIBLE);
                    }

                    if(repl_appr_date.isEmpty()) {
                        lyt_repl_appr_date.setVisibility(GONE);

                    }else{
                        tv_repl_appr_date.setText(repl_appr_date);
                        lyt_repl_appr_date.setVisibility(VISIBLE);
                    }

                    if(repl_appr_time.isEmpty()) {
                        lyt_repl_appr_time.setVisibility(GONE);

                    }else{
                        tv_repl_appr_time.setText(repl_appr_time);
                        lyt_repl_appr_time.setVisibility(VISIBLE);
                    }
                    if(repl_appr.isEmpty()) {
                        lyt_repl_appr.setVisibility(GONE);

                    }else{
                        tv_repl_appr.setText(repl_appr_no);
                        lyt_repl_appr.setVisibility(VISIBLE);
                    }


                    if(!doa_ar_by.isEmpty()){
                        tv_close_type.setText(doa_ar_by);
                        lyt_close_type.setVisibility(VISIBLE);
                    }else{
                        lyt_close_type.setVisibility(GONE);
                    }
                    if(tag_no.isEmpty()) {
                        lyt_tag_no.setVisibility(GONE);

                    }else{
                        tv_tag_no.setText(tag_no);
                        lyt_tag_no.setVisibility(VISIBLE);
                    }

                    String ware_void = obj.has ("warr_void") ? obj.getString ("warr_void") : "";
                    if (ware_void.equalsIgnoreCase ("N")) {
                        war_void.setText ("No");
                    } else if (ware_void.equalsIgnoreCase ("Y")) {
                        war_void.setText ("Yes");
                    }

                    war_void_reason.setText (obj.has ("void_reason") ? obj.getString ("void_reason") : "");
                    faulty_part_retrun.setText (obj.has ("faulty_return") ? obj.getString ("faulty_return") : "");
                    if (warr_ed_st != null && !"".equalsIgnoreCase (warr_ed_st)) {
                        warrantyEndDateLayout.setVisibility (GONE);
                    } else {
                        warrantyEndDateLayout.setVisibility(GONE);
                    }
                    model.setText (obj.has ("model") ? obj.get ("model").toString () : "");
                    warr_st.setText (obj.has ("warranty_status") ? obj.get ("warranty_status").toString () : "");
                    //residenceNumber.setText(residence_number);
                    SpannableString content = new SpannableString (obj.has ("residence_number") ? obj.get ("residence_number").toString () : "");
                    content.setSpan (new UnderlineSpan (), 0, content.length (), 0);
                    residenceNumber.setText (content);
                    SpannableString content1 = new SpannableString (obj.has ("contact_no") ? obj.get ("contact_no").toString () : "");
                    content.setSpan (new UnderlineSpan (), 0, content.length (), 0);
                    contact_no_txt.setText (content1);
                    JSONArray jsonArray1 = obj.getJSONArray ("repairdetails");
                    ArrayList<RepairDetailModel> modelArrayList = new ArrayList<> ();
                    modelArrayList.clear ();
                    for (int a = 0; a < jsonArray1.length (); a++) {
                        JSONObject jsonObject = jsonArray1.getJSONObject (a);
                        RepairDetailModel partUsedModel = new RepairDetailModel ();
                        partUsedModel.setFault_code (jsonObject.getString ("fault_code"));
                        partUsedModel.setRepair_code (jsonObject.getString ("repair_code"));
                        partUsedModel.setPart_code (jsonObject.getString ("part_name"));
                        partUsedModel.setCode (jsonObject.has ("partcode") ? jsonObject.get ("partcode").toString () : "");
                        partUsedModel.setPartamount (jsonObject.has ("part_cost") ? jsonObject.get ("part_cost").toString () : "");
                        partUsedModel.setQty (jsonObject.has ("consumed_qty") ? jsonObject.get ("consumed_qty").toString () : "");
                        partUsedModel.setOldserail_no (jsonObject.has ("old_serial") ? jsonObject.get ("old_serial").toString () : "");
                        partUsedModel.setRemark (jsonObject.has ("consumed_remark") ? jsonObject.get ("consumed_remark").toString () : "");
                        partUsedModel.setPcb_repairable (jsonObject.has ("pcb_repairable") ? jsonObject.get ("pcb_repairable").toString () : "");
                        modelArrayList.add (partUsedModel);

                    }
                    List<RepairDetailModel> partUsedModelList = modelArrayList;
                    if (partUsedModelList.size () > 0) {
                        partUsedLayout.setVisibility (VISIBLE);
                        RecyclerView mRecyclerView = findViewById (R.id.mRecyclerView);
                        RepairDetailAdapter adapter = new RepairDetailAdapter (partUsedModelList);
                        mRecyclerView.setLayoutManager (new LinearLayoutManager (ClosedView.this));
                        mRecyclerView.setAdapter (adapter);
                    } else {
                        partUsedLayout.setVisibility (GONE);
                    }
                    JSONObject paymentObject = obj.getJSONObject ("paymentdetails");

         

                    if (warr_ed_st.equalsIgnoreCase ("OUT")) {

                        String payment_mode = obj.has("mode_of_payment") ?obj.getString("mode_of_payment"):"";
                        getBind().paymentMode.setText(payment_mode);
                        getBind().paymentAmount.setText((obj.has("total_cost")?obj.getString("total_cost"):""));
                        getBind().trainingdate.setText((obj.has("transaction_date")?obj.getString("transaction_date"):""));
                        getBind().paymentRemark.setText((obj.has("rec_pay_remark")?obj.getString("rec_pay_remark"):""));

                        getBind().crBookNo.setText((obj.has("cr_book_no")?obj.getString("cr_book_no"):""));
                        getBind().crNo.setText((obj.has("cr_no")?obj.getString("cr_no"):""));
                        getBind().crDate.setText((obj.has("cr_date")?obj.getString("cr_date"):""));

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
                    e.printStackTrace ();
                }
            }
        }
    }

    @Override
    public void onAPIError(int apiNumber, VolleyError error) {

    }

    public void back(View v) {
        finish ();
    }

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public ClosedDetailBinding getViewBinding() {
        return ClosedDetailBinding.inflate(getLayoutInflater());
    }
}