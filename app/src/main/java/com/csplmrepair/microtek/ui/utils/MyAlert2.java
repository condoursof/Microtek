package com.csplmrepair.microtek.ui.utils;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static android.view.View.getDefaultSize;

import android.app.Dialog;
import android.app.DialogFragment;
import android.content.ContentValues;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.ui.service.complaints.pending.inverter.PendingEdit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class MyAlert2 extends DialogFragment implements View.OnClickListener {

    private static ContentValues contentValues1;
    String srNo = "", cs = "",mobile="",job="",phone_flag="";
    MyAlertListener mListener;
    private Dialog dialog;
    static public EditText editText;
    private TextView modelNameText, wrranty_status_value, dopText, wrranty_status_lable, dop_txt;
    private TextView scanTextView,otpMsg;
    private Button save;
    private ImageView validateButton;
    private RequestQueue requestQueue;
    private RequestQueue requestQueue2;
    private LinearLayout searchLayout;
    private ProgressBar progressBar, loader2;
    private ImageView barcode;
    LinearLayout otpLty;
    EditText otpEdtext;
    Button otpBtn,verifyOTP;

    public static String type = "M";

    public MyAlert2() {
        super ();
    }

    public void setListener(MyAlertListener listener) {
        mListener = listener;
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        dialog = new Dialog (getActivity ());
        dialog.getWindow ().requestFeature (Window.FEATURE_NO_TITLE);
        dialog.getWindow ().setFlags (WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        dialog.getWindow ().setSoftInputMode (WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.setContentView (R.layout.alert);
        dialog.show ();
        type = "M";
        srNo = getArguments ().getString ("serial_no");
        cs = getArguments ().getString ("cs");
        mobile = getArguments ().getString ("mobile");
        job = getArguments ().getString ("job");
        phone_flag = getArguments ().getString ("phone_flag");

        editText = dialog.findViewById (R.id.editx);

        scanTextView = dialog.findViewById(R.id.scanTextView);

        scanTextView.setOnClickListener (v -> {
            if (mListener != null) {
                mListener.onClickScan ();
            }
        });

        // Toast.makeText(getContext(), "CS: "+cs, Toast.LENGTH_SHORT).show();

        barcode = dialog.findViewById (R.id.barcode);
        barcode.setOnClickListener (v -> {
            Intent intent = new Intent (getActivity (), NewScanActivity.class);
            intent.putExtra ("activity", "myalert2");
            startActivity (intent);
        });

        editText.setText ("" + srNo);
        modelNameText = dialog.findViewById (R.id.model_name);
        save = dialog.findViewById (R.id.saveButton);
        validateButton = dialog.findViewById(R.id.im_validate);
        dop_txt = dialog.findViewById (R.id.dop_txt);
        dop_txt.setVisibility(GONE);
        wrranty_status_lable = dialog.findViewById (R.id.wrranty_status_lable);
        wrranty_status_lable.setVisibility(GONE);

        wrranty_status_value = dialog.findViewById(R.id.wrranty_status_value);
        wrranty_status_value.setVisibility(GONE);
        dopText = dialog.findViewById(R.id.dop_val);
        dopText.setVisibility (GONE);
        searchLayout = dialog.findViewById(R.id.edtx_layout);
        progressBar = dialog.findViewById(R.id.loader);
        loader2 = dialog.findViewById(R.id.loader2);

        otpLty = dialog.findViewById(R.id.sms_layout);
        otpEdtext = dialog.findViewById(R.id.editSCMcodePartialClosed);
        otpBtn = dialog.findViewById(R.id.sendSmsPartialClosed);
        otpMsg = dialog.findViewById(R.id.otpMsg);
        verifyOTP = dialog.findViewById(R.id.verifyOTP);


        save.setOnClickListener (this);
        otpBtn.setOnClickListener (this);
        verifyOTP.setOnClickListener (this);
        validateButton.setOnClickListener (this);
        requestQueue = Volley.newRequestQueue (getActivity ());
        requestQueue2 = Volley.newRequestQueue (getActivity ());

        InputFilter filter =(source, start, end, dest, dstart, dend) -> {
            for (int i = start; i < end; i++) {
                if (Character.isWhitespace(source.charAt(i))) {
                    return "";
                }
            }
            return null;
        };

        editText.setFilters(new InputFilter[]{filter});

        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if(s.toString().isEmpty() || s.length()<10){
                    otpLty.setVisibility(GONE);
                    otpBtn.setVisibility(GONE);
                }
            }
        });

        otpEdtext.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                if(s.length()==4){
                    if(otp.equalsIgnoreCase(otpEdtext.getText().toString())){
                        save.setVisibility(VISIBLE);
                    }
                    else{

                        if(save.getVisibility()==VISIBLE){
                            save.setVisibility(GONE);
                        }

                        if(otpMsg.getVisibility()==VISIBLE){
                            otpMsg.setVisibility(GONE);
                        }
                    }
                }
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        return dialog;
    }

    public void setScannedSerialNumber(String sr) {
        Log.d ("TAG", "setScannedSerialNumber: " + sr);
    }

    private String otp;

    @Override
    public void onClick(View view) {

        try {

            String serialNo = editText.getText ().toString ().trim ();

            if (view.getId () == R.id.saveButton) {


                if (!"".equalsIgnoreCase(modelNameText.getText().toString()) && !"null".equalsIgnoreCase(modelNameText.getText().toString())){

                    /*OTP validation*/
                    String enteredOtp =otpEdtext.getText().toString();

                    if(!contentValues1.getAsString("prod_mobile_validate").equalsIgnoreCase("Y")){
                        contentValues1.put("prod_mobile_validate","N");
                        if (mListener != null) mListener.onReturnValue(contentValues1, serialNo);
                        dismiss ();
                    } else if(otpLty.getVisibility()==VISIBLE && contentValues1.getAsString("prod_mobile_validate").equalsIgnoreCase("Y") && !enteredOtp.equalsIgnoreCase(otp)){
                        Toast.makeText(getContext(), "Please enter a valid otp", Toast.LENGTH_SHORT).show();
                    }
                    else if(enteredOtp.equalsIgnoreCase(otp)){
                        contentValues1.put("prod_mobile_validate","N");
                        if (mListener != null) mListener.onReturnValue(contentValues1, serialNo);
                        dismiss ();
                    }
                    else{
                        Toast.makeText(getContext(), "Please validate the serial number", Toast.LENGTH_SHORT).show();
                    }

                   /* save.setVisibility(VISIBLE);
                    if (mListener != null) mListener.onReturnValue(contentValues1, serialNo);
                    dismiss ();*/

                }
                else { Toast.makeText(getActivity(), "Invalid model number",Toast.LENGTH_SHORT).show (); }

            }
            else if (view.getId () == R.id.sendSmsPartialClosed) {
                if(contentValues1==null){
                    Toast.makeText(getContext(), "Serial validated: details not found", Toast.LENGTH_SHORT).show();
                }else if(!contentValues1.containsKey("model_id") || (contentValues1.containsKey("model_id") && (contentValues1.get("model_id")==null || contentValues1.get("model_id").toString().isEmpty()))){
                    Toast.makeText(getContext(), "Model Id is not found", Toast.LENGTH_SHORT).show();
                }
                else{
                    SendOtpVisibleOrPb(false);
                    sendOtp2();
                }

            }
            else if (view.getId () == R.id.verifyOTP) {

                String enteredOtp =otpEdtext.getText().toString();
                otpMsg.setVisibility(VISIBLE);

                if(contentValues1==null){
                    Toast.makeText(getContext(), "Serial validated: details not found", Toast.LENGTH_SHORT).show();
                }else if(!contentValues1.containsKey("model_id") || (contentValues1.containsKey("model_id") && (contentValues1.get("model_id")==null || contentValues1.get("model_id").toString().isEmpty()))){
                    Toast.makeText(getContext(), "Model Id is not found", Toast.LENGTH_SHORT).show();
                }else if(otpLty.getVisibility()==VISIBLE && contentValues1.getAsString("prod_mobile_validate").equalsIgnoreCase("Y") && !enteredOtp.equalsIgnoreCase(otp)){
                    Toast.makeText(getContext(), "Please enter a valid otp", Toast.LENGTH_SHORT).show();
                    otpMsg.setText(R.string.verification_unsuccessful_please_tap_on_send_button_and_re_enter_correct_otp);
                    otpMsg.setTextColor(getActivity().getResources().getColor(R.color.failed_color));
                    save.setVisibility(GONE);

                }
                else{
                    otpMsg.setText(getString(R.string.otp_very_successfully)+primaryNum+"}. Please tap the Save button");
                    otpMsg.setTextColor(getActivity().getResources().getColor(R.color.successfull_color));
                    save.setVisibility(VISIBLE);
                }


            }
            else if (view.getId () == R.id.im_validate) {
                if (InternetConnection.isInternetConnected (getActivity ())) {

                    progressBar.setVisibility (VISIBLE);
                    searchLayout.setVisibility (View.INVISIBLE);
                    validateFromServer(editText.getText().toString ());

                } else {
                    Toast.makeText (getActivity (), "Internet connection is required for this feature", Toast.LENGTH_SHORT).show ();
                }
            }
        } catch (Exception e) {
            Toast.makeText (getActivity (), "Exception:"+e.getMessage(), Toast.LENGTH_SHORT).show ();
        }
    }



    private void SendOtpVisibleOrPb(boolean b) {
        if(b){
            otpBtn.setVisibility(VISIBLE);
            loader2.setVisibility(GONE);

        }else{
            otpBtn.setVisibility(GONE);
            loader2.setVisibility(VISIBLE);

        }
    }

    private void sendOtp2() {

        otp = "";

        StringRequest request = new StringRequest(
                Request.Method.POST,
                SharedPere.Companion.getBaseUrl() + WebApi.SEND_OTP,
                response -> {

                    SendOtpVisibleOrPb(true);

                    try {
                        JSONArray array = new JSONArray(response);
                        if (array.length() > 0) {
                            JSONObject js = array.getJSONObject(0);

                            otp = js.getString("otp");
                            String err_msg = js.has("err_msg") && !js.isNull("err_msg")?js.optString("err_msg"):"";

                            if(err_msg.equalsIgnoreCase("Message sent successfully")){
                                NotifyUserUtils.showResponse(getActivity().getResources().getString(R.string.otp_sent_successfully)+primaryNum+"}",getContext());
                            }else
                            if (!err_msg.isEmpty()) {
                                Toast.makeText(getActivity(), err_msg, Toast.LENGTH_SHORT).show();
                            }
 //                              Toast.makeText(getActivity(), ""+otp, Toast.LENGTH_SHORT).show();
                               Toast.makeText(getActivity(), ""+otp, Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    changeVisibility();
                    SendOtpVisibleOrPb(true);
                    Toast.makeText(getContext(), error.getMessage(), Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("job_no", job);
                params.put("mobile_no", primaryNum);
                return params;
            }

            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/x-www-form-urlencoded");
                return headers;
            }
        };

        requestQueue2.getCache().clear();
        requestQueue2.add(request);

    }

    private void validateFromServer(String serial) {

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, SharedPere.Companion.getBaseUrl()+WebApi.GET_SERIAL_VALIDATE+"serial_no="+ serial+"&job="+job+"&mobile="+mobile,
                response -> {
                    changeVisibility();
                    parseResponse(response);
                }, error -> {
            changeVisibility ();
        });

        requestQueue.getCache ().clear();
        requestQueue.add (jsonArrayRequest);

    }

    private String primaryNum = "";

    private void parseResponse(JSONArray res) {

        try {
            if (res.length () > 0) {

                JSONObject js = res.getJSONObject (0);
                String serialNo = js.getString ("serial_no");
                String cs = js.has ("calulation_source") ? js.getString ("calulation_source") : "";
                String prodMobileValidate = js.has ("prod_mobile_validate") ? js.getString ("prod_mobile_validate") : "";
                String modelName = js.has ("model_name") ? js.getString ("model_name") : "";


                primaryNum =  js.has ("prod_cust_mobile") && !js.isNull ("prod_cust_mobile")? js.getString ("prod_cust_mobile") : "";




                if(( cs.equalsIgnoreCase("A") || (cs.equalsIgnoreCase("B") && !modelName.isEmpty()) ) ) {

                    /*OTP validation*/
                    if(prodMobileValidate.equalsIgnoreCase("Y")){
                        otpLty.setVisibility(VISIBLE);
                        otpBtn.setVisibility(VISIBLE);
                        save.setVisibility(GONE); /*UNcomment*/
                        // save.setVisibility(VISIBLE);
                    }
                    else{
                        otpLty.setVisibility(GONE);
                        otpBtn.setVisibility(GONE);
                        save.setVisibility(VISIBLE);
                    }
                    if (!serialNo.isEmpty() && serialNo.length()>=10) {

                        if(cs.equalsIgnoreCase("A")){
                            if(serialNo.length() ==19 ||  serialNo.length()<=18){
                                validSerialNoReturnResponse(js);
                            }else{
                                Toast.makeText (getActivity (), "invalide Serial Number should be between 10 to 18 or exactly 19", Toast.LENGTH_SHORT).show ();
                            }

                        }else{
                            if(serialNo.length() <=18){
                                validSerialNoReturnResponse(js);
                            }
                            else{
                                Toast.makeText (getActivity (), "invalide Serial Number should be between 10 to 18", Toast.LENGTH_SHORT).show ();
                            }
                        }

                    }
                    else {
                        Toast.makeText (getActivity (), "invalide Serial Number should be between 10 to 18", Toast.LENGTH_SHORT).show ();
                    }
                }
                else{
                    Toast.makeText (getActivity (), "From Source "+cs+" are not allowed to validate", Toast.LENGTH_SHORT).show ();
                }




            }else{
                Toast.makeText (getActivity (), "This serial number does not exist ! please recheck and try again", Toast.LENGTH_SHORT).show ();
            }
        }catch (Exception ee){
            Toast.makeText (getActivity (), "Exception Catch Please recheck and try again", Toast.LENGTH_SHORT).show ();
        }

    }

    private void validSerialNoReturnResponse(JSONObject js){
        try {

            String serialNo = js.getString ("serial_no");
            String warranty_status = js.has ("warranty_status") ? js.getString ("warranty_status") : "";
            String product = js.has ("product") ? js.getString ("product") : "";
            String modelId = js.has ("model_id") ? js.getString ("model_id") : "";
            String modelName = js.has ("model_name") ? js.getString ("model_name") : "";
            String mfd = js.has ("mfd") ? js.getString ("mfd") : "";
            String mfd_ex = js.has ("mfd_ex") ? js.getString ("mfd_ex") : "";
            String amc_expiry_date = js.has ("amc_expiry_date") ? js.getString ("amc_expiry_date") : "";
            String amcid = js.has ("amcid") ? js.getString ("amcid") : "";
            String dop = js.has ("dop") ? js.getString ("dop") : "";
            String calulation_source = js.has ("calulation_source") ? js.getString ("calulation_source") : "";
            String status = js.has ("status") ? js.getString ("status") : "";
            // String curl_json = js.has ("curl_json") ? js.getString ("curl_json") : "";
            String warant_end_date = js.has ("warant_end_date") ? js.getString ("warant_end_date") : "";
            String is_valid_sr = js.has ("is_valid_sr") ? js.getString ("is_valid_sr") : "";
            String install_date = js.has ("install_date") ? js.getString ("install_date") : "";
            String final_date_with_grace = js.has ("final_date_with_grace") ? js.getString ("final_date_with_grace") : "";
            String final_date = js.has ("final_date") ? js.getString ("final_date") : "";
            String dop_wp = js.has ("dop_wp") ? js.getString ("dop_wp") : "";
            String dop_pro_reg = js.has ("dop_pro_reg") ? js.getString ("dop_pro_reg") : "";
            String gp = js.has ("gp") ? js.getString ("gp") : "";
            String product_name = js.has ("product_name") ? js.getString ("product_name") : "";
            String primary_sale_date = js.has ("primary_sale_date") ? js.getString ("primary_sale_date") : "";
            String sr_prd_reg_type = js.has ("sr_prd_reg_type") ? js.getString ("sr_prd_reg_type") : "";

            String prodMobileValidate = js.has ("prod_mobile_validate") ? js.getString ("prod_mobile_validate") : "";
            String prodCustMobile = js.has ("prod_cust_mobile") ? js.getString ("prod_cust_mobile") : "";
            String srPrdRegType = js.has ("sr_appr_by") ? js.getString ("sr_appr_by") : "";
            String sr_sold_unsold = js.has ("sr_sold_unsold") ? js.getString ("sr_sold_unsold") : "";
            String allow_customer_edit_pr = js.has ("allow_customer_edit_pr") && !js.isNull ("allow_customer_edit_pr")? js.getString ("allow_customer_edit_pr") : "";


            /*OTP validation*/
            if(prodMobileValidate.equalsIgnoreCase("Y")){
                otpLty.setVisibility(VISIBLE);
                otpBtn.setVisibility(VISIBLE);
            }else{
                otpLty.setVisibility(GONE);
                otpBtn.setVisibility(GONE);
            }

            if (serialNo.length () > 0 && modelId.length () > 0 && modelName.length () > 0) {
                modelNameText.setText(modelName);
                wrranty_status_value.setText ("" + warranty_status);
                dopText.setText (dop);
                contentValues1 = new ContentValues ();
                contentValues1.put ("serial_no", serialNo);
                contentValues1.put ("model_id", modelId);
                contentValues1.put ("model", modelName);
                contentValues1.put ("warranty_status", warranty_status);
                contentValues1.put ("mfd", mfd);
                contentValues1.put ("primary_sale_date", primary_sale_date);
                contentValues1.put ("mfd_ex", mfd_ex);
                contentValues1.put ("amc_expiry_date", amc_expiry_date);
                contentValues1.put ("dop", dop);
                contentValues1.put ("product", product);
                contentValues1.put ("amcid", amcid);
                contentValues1.put ("calulation_source", calulation_source);
                contentValues1.put ("status", status);
                //  contentValues1.put ("curl_json", curl_json);
                contentValues1.put ("warant_end_date", warant_end_date);
                contentValues1.put ("is_valid_sr", is_valid_sr);
                contentValues1.put ("install_date", install_date);
                contentValues1.put ("final_date_with_grace", final_date_with_grace);
                contentValues1.put ("final_date", final_date);
                contentValues1.put ("dop_wp", dop_wp);
                contentValues1.put ("dop_pro_reg", dop_pro_reg);
                contentValues1.put ("gp", gp);
                contentValues1.put ("type", type);
                contentValues1.put ("product_name", product_name);
                contentValues1.put ("sr_prd_reg_type", sr_prd_reg_type);
                contentValues1.put ("prod_mobile_validate", prodMobileValidate);
                contentValues1.put ("prod_cust_mobile", prodCustMobile);
                contentValues1.put ("sr_appr_by", srPrdRegType);
                contentValues1.put ("sr_sold_unsold", sr_sold_unsold);
                contentValues1.put ("allow_customer_edit_pr", allow_customer_edit_pr);

            }


        }
        catch(Exception e) {
            Toast.makeText (getActivity (), "Exception Catch: something is missing or null, Please recheck and try again", Toast.LENGTH_SHORT).show ();
        }
    }


    private void changeVisibility() {

        searchLayout.setVisibility (VISIBLE);
        progressBar.setVisibility (View.INVISIBLE);
    }

    public interface MyAlertListener {

        void onClickScan();

        void setSerialNumberImgMandatory(boolean isMandatory);

        void onReturnValue(ContentValues contentValues, String serial);
    }
}