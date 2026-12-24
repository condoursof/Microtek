package com.csplmrepair.microtek.ui.service.shared.batteryinspection;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.databinding.ActivityBatteryChargingBinding;
import com.csplmrepair.microtek.ui.service.complaints.pending.batteryRepair.BatteryRepairEdit;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.NewSyncCallback;
import com.csplmrepair.microtek.ui.utils.PermissionUtils;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class VisualInspectionEditSave extends BaseActivity<ActivityBatteryChargingBinding, ViewModel> implements NewSyncCallback {
    private ActivityBatteryChargingBinding binding;
    private DataSync dataSyncService;
    private ProgressDialog pd;
    private SharedPrefs sharedPrefs;
    private String metStatus="No";
    private String jobType="";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setStatusAndNavigation(getBind().rel);
        binding =getBind();

        jobType = getIntent().getStringExtra("job_type");

        if("starting".equalsIgnoreCase(getIntent().getStringExtra("btn"))) {
            initToolbar("Before Charging");
            binding.batteryInspLayout.setVisibility(VISIBLE);
            binding.batteryAfterReLayout.setVisibility(GONE);

            if(getString(R.string.jobTypeLithium).equalsIgnoreCase(jobType)){
                binding.editSg1Lty.setVisibility(View.GONE);
                binding.editSg2Lty.setVisibility(View.GONE);
                binding.editSg3Lty.setVisibility(View.GONE);
                binding.editSg4Lty.setVisibility(View.GONE);
                binding.editSg5Lty.setVisibility(View.GONE);
                binding.editSg6Lty.setVisibility(View.GONE);
            }

        } else {
            initToolbar("After Charging");
            binding.batteryAfterReLayout.setVisibility(VISIBLE);
            binding.batteryInspLayout.setVisibility(GONE);

            if(getString(R.string.jobTypeLithium).equalsIgnoreCase(jobType)){
                binding.editSg1ALty.setVisibility(View.GONE);
                binding.editSg2ALty.setVisibility(View.GONE);
                binding.editSg3ALty.setVisibility(View.GONE);
                binding.editSg4ALty.setVisibility(View.GONE);
                binding.editSg5ALty.setVisibility(View.GONE);
                binding.editSg6ALty.setVisibility(View.GONE);
            }

        }

        metStatus =Objects.requireNonNull(getIntent().getStringExtra("MetStatus"));
        if(metStatus.equalsIgnoreCase(getResources().getString(R.string.MET))) {
            binding.afterTOCLty.setVisibility(GONE);
            binding.afterOCVLty.setVisibility(GONE);
            binding.beforeOCVLty.setVisibility(GONE);
        }


        sharedPrefs = new SharedPrefs(this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PermissionUtils.checkAndRequestPermissions(this);
        }

        dataSyncService = new DataSync(VisualInspectionEditSave.this);
        DataSync.setSyncCallback(this);

        pd = new ProgressDialog(this);
        pd.setMessage("Please wait...");
        pd.setCancelable(false);
        pd.setIndeterminate(false);

        edWatcher();

        binding.svaeBtn.setOnClickListener(v -> {
            if (getIntent().getStringExtra("btn").equalsIgnoreCase("starting")) {
                if (InitialChargingFieldsValidate()) {
                    postClosedBeforData(initialChargingJson());
                }
            } else {
                if (FinalChargingFielsValidate()) {
                    postClosedAfterData(finalChargingJson());
                }

            }
        });

    }
    private void initToolbar(String batteryBeforeCharging) {

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#173584"));
        binding.toolbar.toolbarTitle.setText(batteryBeforeCharging);
        binding.toolbar.toolbarBack.setOnClickListener(view -> onBackPressed());

    }
    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {

    }
    @Override
    public void onAPIError(int apiNumber, VolleyError error) {

    }
    private void edWatcher() {

        binding.tvLTemp.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                if(!s.toString().isEmpty()){
                    validTemp(s);
                }

            }
        });

        binding.tvLTempAfter.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                if(!s.toString().isEmpty()){
                    validTemp(s);
                }

            }
        });

        binding.editOcv.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                ocvOnTextChange(binding.editOcv,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                ocvOnAfterTextChange(binding.editOcv,s,"OCV");
            }
        });


        binding.editToc.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                ocvOnTextChange(binding.editToc,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                ocvOnAfterTextChange(binding.editToc, s, "TOC");
            }
        });

        binding.editOcv1.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                ocvOnTextChange(binding.editOcv1,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                ocvOnAfterTextChange(binding.editOcv1, s, "OCV");

            }
        });

        binding.editBeforeC1.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                cVoltageOnTextChange(binding.editBeforeC1,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                cVoltageOnAfterTextChange(binding.editBeforeC1,s,"C1");
            }
        });
        binding.editBeforeC2.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                cVoltageOnTextChange(binding.editBeforeC2,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                cVoltageOnAfterTextChange(binding.editBeforeC2, s, "C2");
            }
        });

        binding.editBeforeC3.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                cVoltageOnTextChange(binding.editBeforeC3,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                cVoltageOnAfterTextChange(binding.editBeforeC3, s, "C3");
            }
        });
        binding.editBeforeC4.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                cVoltageOnTextChange(binding.editBeforeC4,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                cVoltageOnAfterTextChange(binding.editBeforeC4, s, "C4");
            }
        });
        binding.editBeforeC5.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                cVoltageOnTextChange(binding.editBeforeC5,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                cVoltageOnAfterTextChange(binding.editBeforeC5, s, "C5");
            }
        });
        binding.editBeforeC6.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                cVoltageOnTextChange(binding.editBeforeC6,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                cVoltageOnAfterTextChange(binding.editBeforeC6, s, "C6");
            }
        });

        binding.editBeforeC7.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                cVoltageOnTextChange(binding.editBeforeC7,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                cVoltageOnAfterTextChange(binding.editBeforeC7, s, "C7");
            }
        });

        binding.editAfterC1.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                cVoltageOnTextChange(binding.editAfterC1,count);
            }

            @Override
            public void afterTextChanged(Editable s) {

                cVoltageOnAfterTextChange(binding.editAfterC1, s, "C1");
            }
        });
        binding.editAfterC2.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                cVoltageOnTextChange(binding.editAfterC2,count);
            }

            @Override
            public void afterTextChanged(Editable s) {

                cVoltageOnAfterTextChange(binding.editAfterC2, s, "C2");
            }
        });
        binding.editAfterC3.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                cVoltageOnTextChange(binding.editAfterC3,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                cVoltageOnAfterTextChange(binding.editAfterC3, s, "C3");
            }
        });
        binding.editAfterC4.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                cVoltageOnTextChange(binding.editAfterC4,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                cVoltageOnAfterTextChange(binding.editAfterC4, s, "C4");

            }
        });
        binding.editAfterC5.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                cVoltageOnTextChange(binding.editAfterC5,count);

            }

            @Override
            public void afterTextChanged(Editable s) {
                cVoltageOnAfterTextChange(binding.editAfterC5, s, "C5");
            }
        });
        binding.editAfterC6.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                cVoltageOnTextChange(binding.editAfterC6,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                cVoltageOnAfterTextChange(binding.editAfterC6, s, "C6");
            }
        });

        binding.editAfterC7.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                cVoltageOnTextChange(binding.editAfterC7,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                cVoltageOnAfterTextChange(binding.editAfterC7, s, "C7");
            }
        });

        binding.editSg1B.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sgOnTextChange(binding.editSg1B,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                sgOnAfterTextChange(binding.editSg1B, s, "SG1");
            }

        });
        binding.editSg2B.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sgOnTextChange(binding.editSg2B,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                sgOnAfterTextChange(binding.editSg2B, s, "SG2");
            }
        });
        binding.editSg3B.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sgOnTextChange(binding.editSg3B,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                sgOnAfterTextChange(binding.editSg3B, s, "SG3");
            }
        });
        binding.editSg4B.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sgOnTextChange(binding.editSg4B,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                sgOnAfterTextChange(binding.editSg4B, s, "SG4");
            }
        });
        binding.editSg5B.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sgOnTextChange(binding.editSg5B,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                sgOnAfterTextChange(binding.editSg5B, s, "SG5");
            }
        });
        binding.editSg6B.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sgOnTextChange(binding.editSg6B,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                sgOnAfterTextChange(binding.editSg6B, s, "SG6");
            }

        });


        binding.editSg1A.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sgOnTextChange(binding.editSg1A,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                sgOnAfterTextChange(binding.editSg1A, s, "SG1");
            }

        });
        binding.editSg2A.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sgOnTextChange(binding.editSg2A,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                sgOnAfterTextChange(binding.editSg2A, s, "SG2");
            }

        });
        binding.editSg3A.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sgOnTextChange(binding.editSg3A,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                sgOnAfterTextChange(binding.editSg3A,s,"SG3");
            }

        });
        binding.editSg4A.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sgOnTextChange(binding.editSg4A,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                sgOnAfterTextChange(binding.editSg4A, s, "SG4");
            }

        });
        binding.editSg5A.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sgOnTextChange(binding.editSg5A,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                sgOnAfterTextChange(binding.editSg5A, s, "SG5");
            }

        });
        binding.editSg6A.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                sgOnTextChange(binding.editSg6A,count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                sgOnAfterTextChange(binding.editSg6A, s, "SG6");
            }

        });

    }

    /*  private boolean afterTOCValide() {
        return binding.afterTOCLty.getVisibility() != GONE;
    }

    private boolean beforeOCVValid() {
        return binding.beforeOCVLty.getVisibility() != GONE;
    }
*/

    private void ocvOnTextChange(EditText edText, int count) {
        int strLength = edText.getText().toString().length();
        String input = edText.getText().toString();

        if (strLength == 2 && count != 0) {
            edText.setText(input + ".");
            edText.setSelection(binding.editOcv.getText().length());
        } else if (count == 0 && strLength == 2) {
            edText.getText().clear();
        }
    }

    private void cVoltageOnTextChange(EditText edText, int count) {
        int length = edText.getText().toString().length();
        String str= edText.getText().toString();
        if (length == 1 && count != 0) {
            edText.setText(str + ".");
            edText.setSelection(2);
        } else if(count == 0 && length == 1) {
            edText.getText().clear();
        }
    }

    private void sgOnTextChange(EditText edText, int count) {

        int length = edText.getText().toString().length();
        String str= edText.getText().toString();

        if(length==1 && count !=0 && !str.equals("1")){
            edText.setText("");
            edText.setSelection(edText.getText().length());
            edText.setError("Enter SG value between 1.100 to  1.300!");
        }else if (length == 1 && count != 0) {
            edText.setText(str + ".");
            edText.setSelection(edText.getText().length());
            edText.setError(null);
        } else if(count == 0 && length == 1) {
            edText.getText().clear();
        }

    }

    private void ocvOnAfterTextChange(EditText edText, Editable s, String type) {

        int length = s.length();
        String input = s.toString();


        if (!input.isEmpty() && (length==4 || length==5)) {

            int decimalRightDigit = Integer.parseInt(decimalRightDigit(input));
            int decimalLeftDigit = Integer.parseInt(decimalLeftDigit(input));

            if(decimalLeftDigit>17 || (decimalLeftDigit==17 && decimalRightDigit>5) ||decimalLeftDigit<0){
                edText.setText("");
                edText.setError("Enter "+type+" value between 0 to  17.50!");
            }

            else {
                edText.setError(null);
            }
        }

        if(length==3){
            double value = Double.parseDouble(input);
            if(value >17.5 || value < 0){
                edText.setText("");
                edText.setError("Enter "+type+" value between 0 to  17.50!");
            }
            else {
                edText.setError(null);
            }
        }

        if(length==2){
            edText.setSelection(edText.getText().length());
        }

    }

    private void cVoltageOnAfterTextChange(EditText edText, Editable s, String type) {

        String str= s.toString();
        int length = s.length();

        if(!str.isEmpty() && length !=2){

            double value = Double.parseDouble(str);

            if (value > 2.80 || value < 0.00) {
                edText.setText("");
                edText.setError("Enter "+type+",Voltage between 0.00 to 2.80!");
            }else{
                edText.setError(null);
            }

        }

        if(length==3 || length==4 || length==1 ){
            edText.setSelection(edText.getText().length());
        }

    }
    private void sgOnAfterTextChange(EditText edText, Editable s, String type) {

        int length = s.toString().length();
        String input = s.toString();

        boolean hasTrailingZeros = input.endsWith(".00") || input.endsWith(".10") || input.endsWith(".20") ||
                input.endsWith(".30") || input.endsWith(".40") || input.endsWith(".50") ||
                input.endsWith(".60") || input.endsWith(".70") || input.endsWith(".80") ||
                input.endsWith(".90");


        if (length == 5) {
            double  value = Double.parseDouble(input);

            if (value > 1.300 || value < 1.100 ) {
                edText.setText("");
                edText.setSelection(edText.getText().length());
                edText.setError("Invalide value("+input+")! Enter "+type+" value between 1.100 to  1.300!");
            }else{
                edText.setError(null);
            }

            value = (value*1000)%10;
            if(value!=0 && !hasTrailingZeros){
                edText.setText("");
                edText.setSelection(edText.getText().length());
                edText.setError("Invalide value("+input+")! Enter "+type+" value between 1.100 to  1.300!");
            }else{
                edText.setError(null);
            }

        }

    }
    void validTemp(Editable s){
        try {
            int value = Integer.parseInt(s.toString());
            if(!invalideTemp(s)) {
                binding.tvLTemp.setError(null); // valid
            } else {
                binding.tvLTemp.setError(getResources().getString(R.string.enter_number_between_30_and_60));
                binding.tvLTemp.setText("");
            }
        } catch (NumberFormatException e) {
            if (!s.toString().isEmpty()) {
                binding.tvLTemp.setError("Invalid number");
            }
        }
    }
    boolean invalideTemp(Editable s){

        try{
            int length =  Integer.parseInt(s.toString());
          //  return length < -30 || length > 60;
            return length < 0 || length > 60; // invalid=true and valid = false
        }catch (Exception e){
            return true;
        }

    }
    private boolean InitialChargingFieldsValidate() {

        if(!validationOCVAndTOC(binding.editOcv, "OCV")){
            return false;
        }else if(binding.ltyTemp.getVisibility() == VISIBLE && binding.tvLTemp.getText().toString().isEmpty()){
            Toast.makeText(this, "Please Enter Temperature", Toast.LENGTH_SHORT).show();
            return false;
        }else if(binding.ltyTemp.getVisibility() ==VISIBLE && invalideTemp(binding.tvLTemp.getText())){
            Toast.makeText(this, "invalide Temperature", Toast.LENGTH_SHORT).show();
            return false;
        }else if(!validationCVoltage(binding.editBeforeC1, "C1 +Ve")){
            return false;
        }else if(!validationCVoltage(binding.editBeforeC2, "C2 +Ve")){
            return false;
        }else if(!validationCVoltage(binding.editBeforeC3, "C3 +Ve")){
            return false;
        }else if(!validationCVoltage(binding.editBeforeC4, "C4 +Ve")){
            return false;
        }else if(!validationCVoltage(binding.editBeforeC5, "C5 +Ve")){
            return false;
        }else if(!validationCVoltage(binding.editBeforeC6, "C6 +Ve")){
            return false;
        }else if(!validationCVoltage(binding.editBeforeC7, "C7 +Ve")){
            return false;
        }

        if(!getString(R.string.jobTypeLithium).equalsIgnoreCase(jobType)){
            if(!sgValidation(binding.editSg1B,"SG C1")){
                return false;
            }else if(!sgValidation(binding.editSg2B,"SG C2")){
                return false;
            }else if(!sgValidation(binding.editSg3B,"SG C3")){
                return false;
            }else if(!sgValidation(binding.editSg4B,"SG C4")){
                return false;
            }else if(!sgValidation(binding.editSg5B,"SG C5")){
                return false;
            }else return sgValidation(binding.editSg6B, "SG C6");
        }


        return true;
    }
    private boolean FinalChargingFielsValidate() {

        if(binding.editToc.getVisibility()==VISIBLE && !validationOCVAndTOC(binding.editToc, "TOC")){
            return false;
        }
        else if(binding.ltyTempAfter.getVisibility() == VISIBLE && binding.tvLTempAfter.getText().toString().isEmpty()){
            Toast.makeText(this, "Please Enter Temperature", Toast.LENGTH_SHORT).show();
            return false;
        }
        else if(binding.ltyTemp.getVisibility() ==VISIBLE && invalideTemp(binding.tvLTempAfter.getText())){
            Toast.makeText(this, "invalide Temperature", Toast.LENGTH_SHORT).show();
            return false;
        }
        else if(binding.editOcv1.getVisibility()==VISIBLE && !validationOCVAndTOC(binding.editOcv1, "After OCV")){
            return false;
        }
        else if(!validationCVoltage(binding.editAfterC1, "C1 +Ve")){
            return false;
        }
        else if(!validationCVoltage(binding.editAfterC2, "C2 +Ve")){
            return false;
        }
        else if(!validationCVoltage(binding.editAfterC3, "C3 +Ve")){
            return false;
        }
        else if(!validationCVoltage(binding.editAfterC4, "C4 +Ve")){
            return false;
        }
        else if(!validationCVoltage(binding.editAfterC5, "C5 +Ve")){
            return false;
        }
        else if(!validationCVoltage(binding.editAfterC6, "C6 +Ve")){
            return false;
        }
        else if(!validationCVoltage(binding.editAfterC7, "C7 +Ve")){
            return false;
        }

        if(!getString(R.string.jobTypeLithium).equalsIgnoreCase(jobType)){

            if(!sgValidation(binding.editSg1A,"SG C1")){
                return false;
            }
            else if(!sgValidation(binding.editSg2A,"SG C2")){
                return false;
            }
            else if(!sgValidation(binding.editSg3A,"SG C3")){
                return false;
            }
            else if(!sgValidation(binding.editSg4A,"SG C4")){
                return false;
            }
            else if(!sgValidation(binding.editSg5A,"SG C5")){
                return false;
            }
            else return sgValidation(binding.editSg6A, "SG C6");
        }

        return true;

    }
    private  boolean validationCVoltage(EditText editText,String type) {
        if (editText.getText().toString().isEmpty() || editText.getText().toString().length() < 4) {
            Toast.makeText(this, type+", Enter Voltage value minimum 5 length!", Toast.LENGTH_SHORT).show();
            return false;
        }

        binding.imgC6.setVisibility(GONE);

        return true;
    }
    private  boolean validationOCVAndTOC(EditText editText, String type) {

        if(binding.beforeOCVLty.getVisibility()==GONE && type.equalsIgnoreCase("OCV")) return true;
        if(binding.afterOCVLty.getVisibility()==GONE && type.equalsIgnoreCase("After OCV")) return true;
        if(binding.afterTOCLty.getVisibility()==GONE && type.equalsIgnoreCase("TOC")) return true;

        if (editText.getText().toString().isEmpty()) {
            Toast.makeText(this, type+", can not be  Empty", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(editText.getText().toString().length() < 3 || Double.parseDouble(editText.getText().toString()) > 17.5){
            Toast.makeText(this, type+", Enter value between 0V to 17.5V ", Toast.LENGTH_SHORT).show();
            return false;
        }

        binding.imgC6.setVisibility(GONE);

        return true;
    }
    private boolean sgValidation(EditText edText,String type){

        String input = edText.getText().toString();

        if (input.isEmpty()) {
            Toast.makeText(this, type+" is Empty", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (input.length()==2) {
            Toast.makeText(this, type+" value 1. is invalid ", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(input.length() == 3 || input.length() == 4 ){
            int decimalRightDigit = Integer.parseInt(decimalRightDigit(input));
            int decimalLeftDigit = Integer.parseInt(decimalLeftDigit(input));

            if(decimalLeftDigit !=1 || decimalRightDigit%10 !=0){
                Toast.makeText(this, type+" value is invalid", Toast.LENGTH_SHORT).show();
                edText.setText("");
                edText.setError("Enter "+type+" value between 1.100 to  1.300!");
                return false;
            }
            else {
                edText.setError(null);
            }
        }

        return true;
    }
    private String decimalRightDigit(String input){
        if(input.contains(".")){
            String[] split = input.split("\\.");
            return (split[1]==null || split[1].isEmpty())?"0":split[1];
        }else{
            return "0";
        }
    }
    private String decimalLeftDigit(String input){
        if(input.contains(".")){
            String[] split = input.split("\\.");
            return (split[0]==null || split[0].isEmpty())?"0":split[0];
        }else{
            return "0";
        }
    }
    private boolean rightValueMultipleOfTen(String input) {

        String[] split = input.split("\\.");
        String rightSide = split[1];

        int value = Integer.parseInt(rightSide);

        return value % 10 != 0;

    }

    private String finalChargingJson() {

        JSONObject jsonObject = new JSONObject();

        try {
            jsonObject.put("c1", binding.editAfterC1.getText().toString());
            jsonObject.put("c2", binding.editAfterC2.getText().toString());
            jsonObject.put("c3", binding.editAfterC3.getText().toString());
            jsonObject.put("c4", binding.editAfterC4.getText().toString());
            jsonObject.put("c5", binding.editAfterC5.getText().toString());
            jsonObject.put("c6", binding.editAfterC6.getText().toString());
            jsonObject.put("c7", binding.editAfterC7.getText().toString());

            jsonObject.put("sg_c1", binding.editSg1A.getText().toString());
            jsonObject.put("sg_c2", binding.editSg2A.getText().toString());
            jsonObject.put("sg_c3", binding.editSg3A.getText().toString());
            jsonObject.put("sg_c4", binding.editSg4A.getText().toString());
            jsonObject.put("sg_c5", binding.editSg5A.getText().toString());
            jsonObject.put("sg_c6", binding.editSg6A.getText().toString());


            jsonObject.put("toc", binding.editToc.getText().toString());
            jsonObject.put("voc", binding.editOcv1.getText().toString());
            jsonObject.put("charging_hour", binding.editTotalhours.getText().toString());
            jsonObject.put("backup_load", binding.editBackupWatt.getText().toString());
            jsonObject.put("backup_time", binding.editBackupTime.getText().toString());
            jsonObject.put("use_load", binding.editLoad.getText().toString());
            jsonObject.put("job_no", getIntent().getStringExtra("job_no"));
            jsonObject.put("eng_id", sharedPrefs.getEngId());

            int temp = Integer.parseInt(binding.tvLTempAfter.getText().toString())+2;
            jsonObject.put("temp",String.valueOf(temp));

        } catch (Exception e) {
          Log.e("TAG", "finalChargingJson: "+e.getMessage() );
        }
        Log.e("json", jsonObject.toString());
        return jsonObject.toString();
    }
    private String initialChargingJson() {
        JSONObject jsonObject = new JSONObject();

        try {

            jsonObject.put("c1", binding.editBeforeC1.getText().toString());
            jsonObject.put("c2", binding.editBeforeC2.getText().toString());
            jsonObject.put("c3", binding.editBeforeC3.getText().toString());
            jsonObject.put("c4", binding.editBeforeC4.getText().toString());
            jsonObject.put("c5", binding.editBeforeC5.getText().toString());
            jsonObject.put("c6", binding.editBeforeC6.getText().toString());
            jsonObject.put("c7", binding.editBeforeC7.getText().toString());

            jsonObject.put("sg_c1", binding.editSg1B.getText().toString());
            jsonObject.put("sg_c2", binding.editSg2B.getText().toString());
            jsonObject.put("sg_c3", binding.editSg3B.getText().toString());
            jsonObject.put("sg_c4", binding.editSg4B.getText().toString());
            jsonObject.put("sg_c5", binding.editSg5B.getText().toString());
            jsonObject.put("sg_c6", binding.editSg6B.getText().toString());

            jsonObject.put("ocv", binding.editOcv.getText().toString());
            jsonObject.put("met_status", metStatus);
            int temp = Integer.parseInt(binding.tvLTemp.getText().toString())+2;
            jsonObject.put("temp",String.valueOf(temp));
            jsonObject.put("job_no", getIntent().getStringExtra("job_no"));
            jsonObject.put("eng_id", sharedPrefs.getEngId());

        } catch (Exception e) {
            e.printStackTrace();
        }
        Log.e("json", jsonObject.toString());
        return jsonObject.toString();
    }
    private void postClosedBeforData(String jsonArray) {
        pd.show();
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        if (NetUtils.checkConnection(VisualInspectionEditSave.this)) {
            StringRequest request = new StringRequest(Request.Method.POST, SharedPere.Companion.getBaseUrl()+WebApi.btr_before_initial, response -> {
                if (response != null) {
                    try {
                        if (pd.isShowing()) {
                            pd.dismiss();
                        }
                        JSONArray jsonArray1 = new JSONArray(response);
                        for (int i = 0; i < jsonArray1.length(); i++) {
                            JSONObject jsonObject = jsonArray1.getJSONObject(i);
                            if (jsonObject.has("error_code")) {
                                int status = Integer.parseInt(jsonObject.getString("error_code"));
                                String initial_btr = jsonObject.has("initial_btr") ? jsonObject.getString("initial_btr") : "";
                                String final_btr = jsonObject.has("final_btr") ? jsonObject.getString("final_btr") : "";
                                String msg = jsonObject.getString("error_msg");
                                String met_status = jsonObject.getString("met_status");

                                Intent intent = new Intent(this, BatteryRepairEdit.class);
                                if (status == 200) {
                                    intent.putExtra("id", getIntent().getStringExtra("job"));
                                    intent.putExtra("initial_btr", initial_btr);
                                    intent.putExtra("met_status", met_status);
                                    setResult(10001, intent);
                                    finish();


                                } else {
                                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                                    intent.putExtra("id", getIntent().getStringExtra("job"));
                                    intent.putExtra("initial_btr", initial_btr);
                                    intent.putExtra("final_btr", final_btr);
                                    setResult(10001, intent);
                                    finish();

                                }
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        pd.dismiss();
                    }
                }
            }, error -> {
                pd.dismiss();
                if (pd.isShowing()) pd.dismiss();
                Toast.makeText(this, "No response recieved from server", Toast.LENGTH_LONG).show();
            }) {
                @Override
                protected Map<String, String> getParams() {
                    HashMap<String, String> map = new HashMap<>();
                    map.put("BTR_JSON", jsonArray);
                    return map;
                }
            };
            request.setRetryPolicy(new DefaultRetryPolicy((1000 * 60) * 5, -1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(request);
            requestQueue.getCache().clear();

        } else {
            Toast.makeText(this, "Please Connect to internet", Toast.LENGTH_SHORT).show();
        }
    }
    private void postClosedAfterData(String jsonArray) {

        pd.show();
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        if (NetUtils.checkConnection(VisualInspectionEditSave.this)) {
            Log.d("TAG", "postData: " + jsonArray);
            StringRequest request = new StringRequest(Request.Method.POST,SharedPere.Companion.getBaseUrl()+WebApi.btr_after_initial, response -> {
                Log.d("TAG", "onResponseUpdateR: " + response);
                if (response != null) {
                    try {

                        if (pd.isShowing()) {
                            pd.dismiss();
                        }
                        JSONArray jsonArray1 = new JSONArray(response);
                        for (int i = 0; i < jsonArray1.length(); i++) {
                            JSONObject jsonObject = jsonArray1.getJSONObject(i);
                            if (jsonObject.has("error_code")) {
                                int status = Integer.parseInt(jsonObject.getString("error_code"));
                                String initial_btr = jsonObject.has("initial_btr") ? jsonObject.getString("initial_btr") : "";
                                String final_btr = jsonObject.has("final_btr") ? jsonObject.getString("final_btr") : "";
                                String msg = jsonObject.getString("error_msg");
                                Intent intent = new Intent(this, BatteryRepairEdit.class);
                                if (status == 200) {
                                    intent.putExtra("id", getIntent().getStringExtra("job"));
                                    intent.putExtra("final_btr", final_btr);
                                    setResult(10002, intent);
                                    finish();

                                } else {
                                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                                    intent.putExtra("id", getIntent().getStringExtra("job"));
                                    intent.putExtra("initial_btr", initial_btr);
                                    intent.putExtra("final_btr", final_btr);
                                    setResult(10002, intent);
                                    finish();
                                }
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        pd.dismiss();
                    }
                }
            }, error -> {
                pd.dismiss();
                if (pd.isShowing()) pd.dismiss();
                Toast.makeText(this, "No response recieved from server:"+error, Toast.LENGTH_LONG).show();
            }) {
                @Override
                protected Map<String, String> getParams() {
                    HashMap<String, String> map = new HashMap<>();
                    map.put("BTR_JSON", jsonArray);
                    return map;
                }
            };
            request.setRetryPolicy(new DefaultRetryPolicy((1000 * 60) * 5, -1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(request);
            requestQueue.getCache().clear();

        } else {
            Toast.makeText(this, "Please Connect to internet", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public ActivityBatteryChargingBinding getViewBinding() {
        return ActivityBatteryChargingBinding.inflate(getLayoutInflater());
    }
}
