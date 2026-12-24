package com.csplmrepair.microtek.ui.utils.editviews;

import static android.app.Activity.RESULT_OK;
import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.app.Dialog;
import android.app.DialogFragment;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.RegisterUserModel;
import com.csplmrepair.microtek.data.retrofit.client.ApiClient;
import com.csplmrepair.microtek.ui.MainActivity;
import com.csplmrepair.microtek.ui.service.complaints.pending.register.RegisterUserActivity;
import com.csplmrepair.microtek.ui.utils.dopvalidation.complaint.SerialValidationActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CusDetailsFromMobileAlert extends DialogFragment {

    private String jobNo = "", customerId = "",eid="", mob="",type="",from="";
    private CustomerRegUpdateListener mListener;
    private Dialog dialog;
    private ProgressBar progressBar;
    private TextView errorTV, registerTV, registerHighLightTV,customerDetailsTV;
    private TextView saveBtn,mobileInvalidMsg;
    private EditText mobileEd;
    private RegisterUserModel registerUserModel;

    public void setListener(CustomerRegUpdateListener listener) {
        this.mListener = listener;
    }

    public Dialog onCreateDialog(Bundle savedInstanceState) {
        fetchArguments();
        return  dialog = showAddressEditDialog();
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    private void fetchArguments() {
        try {
            Bundle args = getArguments();
            Double latitude,longitude;
            if (args != null) {
                jobNo = args.getString("job", "");
                customerId = args.getString("customer_id", "");
                eid = args.getString("eid", "");
                mob = args.getString("mob", "");
                type = args.getString("type", "");
                from = args.getString("from", "");

            }
        } catch (Exception e) {
            Log.e("AddressEditAlert", "Error fetching arguments: " + e.getMessage());
        }
    }

    private Dialog showAddressEditDialog() {

        Dialog  dialog = new Dialog(getActivity());
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.setContentView(R.layout.register_customer_view);
        dialog.show();


        progressBar = dialog.findViewById(R.id.loader);
        mobileEd = dialog.findViewById(R.id.new_number_ed);
        mobileInvalidMsg = dialog.findViewById(R.id.mobileInvalidMsg);
        saveBtn = dialog.findViewById(R.id.btnSave);
        customerDetailsTV= dialog.findViewById(R.id.fetchCustomerDetails);
        errorTV = dialog.findViewById(R.id.noCustomerFoundError);
        registerHighLightTV = dialog.findViewById(R.id.register_customer_hilight);
        registerTV = dialog.findViewById(R.id.registerUserBtn);

        customerDetailsTV.setText("Job No.: "+jobNo);
        mobileEd.setText(mob);

        saveBtn.setOnClickListener(v -> {

           if(validateInputs()){
               if(saveBtn.getText().toString().equalsIgnoreCase(getResources().getString(R.string.register))){
                    registerCustomerDetail();
               }
               else if(saveBtn.getText().toString().equalsIgnoreCase(getResources().getString(R.string.save))){
                   if(registerUserModel!=null){
                       progressBar.setVisibility(VISIBLE);
                       sendJsonToServer();
                   }
                   else{
                      Toast.makeText(getContext(), "Customer Details Not Found", Toast.LENGTH_SHORT).show();
                   }
               }
               else{ findCustomerDetail(); }

           }
        });

        registerTV.setOnClickListener(v -> {
           registerCustomerDetail();
        });

       return  dialog;
    }

    private JSONObject saveJson() {

        JSONObject jsonObject = new JSONObject();

        try {

            jsonObject.put("docno", jobNo);
            jsonObject.put("doc_type",type);
            jsonObject.put("mobile", mobileEd.getText().toString());
            jsonObject.put("customer_name", registerUserModel.getCustomerName());
            jsonObject.put("pincode", registerUserModel.getPincode());
            jsonObject.put("cityid", registerUserModel.getCityid());
            jsonObject.put("city", registerUserModel.getCity());
            jsonObject.put("stateid", registerUserModel.getStateid());
            jsonObject.put("state", registerUserModel.getState());
            jsonObject.put("address", registerUserModel.getAddress1());
            jsonObject.put("gst", registerUserModel.getGst_no());
            jsonObject.put("eid",eid);
           // return jsonObject.toString();
            return jsonObject;

        }
        catch (Exception e) {
            Log.e("TAG", "finalChargingJson: "+e.getMessage() );
            return jsonObject;
        }

    }

    private boolean validateInputs() {
        if (mobileEd.getText().toString().isEmpty()) {
            toast("Please enter Mobile Number");
            return false;
        } else if (jobNo.isEmpty()) {
            toast("Job No is empty");
            return false;
        } else if (customerId.isEmpty()) {
            toast("Customer ID is empty");
            return false;
        }

        return true;
    }


    private void findCustomerDetail() {

        progressBar.setVisibility(VISIBLE);

        ApiClient.getApiCall().getRegisterCustomerWithMobile(mobileEd.getText().toString()).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<RegisterUserModel>> call, Response<List<RegisterUserModel>> response) {

                progressBar.setVisibility(GONE);
                mobileInvalidMsg.setVisibility(GONE);

                if(response.isSuccessful() && response.body()!=null && !response.body().isEmpty() && "Customer".equalsIgnoreCase(response.body().get(0).getCustomerOrVendor())){

                    toast("Customer Details Found");

                    registerUserModel = response.body().get(0);

                    mobileEd.setEnabled(false);

                    saveBtn.setText( getResources().getString(R.string.save));

                }
                else if(response.isSuccessful() && response.body()!=null && !response.body().isEmpty() && "Retailer".equalsIgnoreCase(response.body().get(0).getCustomerOrVendor())){

                    toast("Please Enter Customer Mobile No.");

                    mobileEd.getText().clear();

                    mobileInvalidMsg.setVisibility(VISIBLE);

                    mobileInvalidMsg.setText("You can not enter partner mobile number, Please enter customer mobile number");

                }
                else{

                    toast("Customer Details Not Found");

                    mobileEd.setEnabled(false);

                    saveBtn.setText(getResources().getString(R.string.register));

                }
            }

            @Override
            public void onFailure(Call<List<RegisterUserModel>> call, Throwable t) {
                progressBar.setVisibility(GONE);
                toast("Network error: " + t.getMessage());
            }
        });
    }

    private void registerCustomerDetail() {

        Intent intent = new Intent(getActivity(), RegisterUserActivity.class);
        intent.putExtra("jobNo", jobNo);
        intent.putExtra("customerId", customerId);
        intent.putExtra("engId", eid);
        intent.putExtra("number", mobileEd.getText().toString());
        intent.putExtra("type",type);
        intent.putExtra("from",from);
        dialog.dismiss();

        if(from.equalsIgnoreCase("CustomerDetailsEdit")){
            ((SerialValidationActivity) getActivity()).launcher.launch(intent);
        }else{
            startActivity(intent);
        }

    }



    public void sendJsonToServer() {
        try {
            String url = SharedPere.Companion.getBaseUrl() + "POST_cust_Registration.php";

            JSONObject jsonBody = saveJson();
            JSONArray jsonArray = new JSONArray();
            jsonArray.put(jsonBody);


            // Step 2: Send as StringRequest (form-data style)
            StringRequest request = new StringRequest(Request.Method.POST, url,
                    response -> {
                progressBar.setVisibility(GONE);
                        try {
                            JSONArray jsonArrayResponse = new JSONArray(response);
                            if (jsonArrayResponse.length() > 0) {
                                JSONObject jsonObject = jsonArrayResponse.getJSONObject(0);

                                String error_code = jsonObject.getString("error_code");
                                String error_msg = jsonObject.getString("error_msg");

                                if ("200".equals(error_code)) {
                                    if(from.equals("CustomerDetailsEdit")){
                                       // ((SerialValidationActivity) getActivity() ).updateCustomerDetails(registerUserModel.getCustomerName(),registerUserModel.getMobile(),registerUserModel.getAddress1());
                                        CusDetailsUpdated cusDetailsUpdated = new CusDetailsUpdated(
                                                registerUserModel.getCustomerName(),
                                                registerUserModel.getMobile(),
                                                registerUserModel.getAddress1(),registerUserModel.getPincode(),registerUserModel.getCity(),registerUserModel.getState());
                                        ((SerialValidationActivity) getActivity() ).updateCustomerDetails2(cusDetailsUpdated);
                                         dismiss();

                                    }else{
                                        Intent intent = new Intent(getContext(), MainActivity.class);
                                        startActivity(intent);
                                        getActivity().finishAffinity();
                                    }
                                   // for API 16+
                                }else {
                                    Toast.makeText(getContext(), "Failed: " + error_msg, Toast.LENGTH_SHORT).show();
                                }
                            }else{
                                Toast.makeText(getContext(), "Failed: Response is Empty", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            Toast.makeText(getContext(), "Parsing error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> {
                        progressBar.setVisibility(GONE);
                        Toast.makeText(getContext(), "Volley error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e("VolleyError", "Error: " + error.getMessage());
                    }
            ) {
                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<>();
                    params.put("CustJSON", jsonArray.toString());
                    return params;
                }

                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/x-www-form-urlencoded");
                    return headers;
                }
            };

            Volley.newRequestQueue(getContext()).add(request);

        } catch (Exception e) {
            Toast.makeText(getContext(), "Exception: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }




    private void toast(String msg) {
        Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
    }

    public interface CustomerRegUpdateListener {
        void updates();
    }
}
