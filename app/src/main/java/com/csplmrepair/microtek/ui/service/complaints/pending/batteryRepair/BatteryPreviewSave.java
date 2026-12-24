package com.csplmrepair.microtek.ui.service.complaints.pending.batteryRepair;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.databinding.ActivityBatteryPreviewSaveBinding;
import com.csplmrepair.microtek.data.model.BatterImageUploadMode;
import com.csplmrepair.microtek.data.model.BatteryPreviewModel;
import com.csplmrepair.microtek.data.model.BatterySaveModel;
import com.csplmrepair.microtek.ui.utils.Constant;
import com.csplmrepair.microtek.ui.utils.DataSingleton;
import com.csplmrepair.microtek.ui.utils.NotifyUserUtils;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.google.gson.JsonElement;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class BatteryPreviewSave extends AppCompatActivity {

    private ActivityBatteryPreviewSaveBinding binding;
    private ProgressDialog pd;
    private SharedPrefs sharedPrefs;
    private BatteryPreviewSaveVM viewModel;
    private String saveJsonString="", imageArrayString="";
    private BatteryPreviewModel batteryPreviewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_battery_preview_save);

        initToolbar();

        initComponent();
        initObserver();
        initListener();
        initSetData();

    }

    private void initSetData() {


        batteryPreviewModel = DataSingleton.getInstance().getBatteryPreviewModel();


        if(!batteryPreviewModel.getIsChargerInstalled()){
            binding.ltyChargerRemove.setVisibility(View.GONE);
        }else{ binding.ltyChargerRemove.setVisibility(View.VISIBLE);}

        if(!batteryPreviewModel.getComplaintIsPending()){
            binding.ltyPendingReason.setVisibility(View.GONE);
        }else{ binding.ltyPendingReason.setVisibility(View.VISIBLE);}

        if(batteryPreviewModel.getPhysical_condition().equalsIgnoreCase("Please Select")){
            binding.lyPhysicalCond.setVisibility(GONE);
        }else{
            binding.lyPhysicalCond.setVisibility(VISIBLE);

        }

        if(batteryPreviewModel.getElectric_failer_in_hrs().equalsIgnoreCase("Please Select")){
            binding.lytElectricalFailerHrs.setVisibility(GONE);
        }else{
            binding.lytElectricalFailerHrs.setVisibility(VISIBLE);

        }


        if(batteryPreviewModel.getProductUseIn().equalsIgnoreCase("Please Select")){
            binding.ltyProductUsedIn.setVisibility(GONE);
        }else{
            binding.ltyProductUsedIn.setVisibility(VISIBLE);

        }


        if(batteryPreviewModel.getField_solution().equalsIgnoreCase("Please Select")){
            binding.ltyFieldSolution.setVisibility(GONE);
        }else{
            binding.ltyFieldSolution.setVisibility(VISIBLE);

        }


        if(batteryPreviewModel.getCharger_installed().equalsIgnoreCase("Please Select")){
            binding.ltyChargerInstalled.setVisibility(GONE);
        }else{
            binding.ltyChargerInstalled.setVisibility(VISIBLE);

        }

        if(batteryPreviewModel.getSoldUnsold().equalsIgnoreCase("Please Select")){
            binding.lySoldUnsold.setVisibility(GONE);
        }else{
            binding.lySoldUnsold.setVisibility(VISIBLE);

        }

        if(batteryPreviewModel.getInvoice().isEmpty()){
            binding.invoiceTv.setVisibility(GONE);
        }

        if(batteryPreviewModel.getProductUseIn().isEmpty()){
            binding.ltyProductUsedIn.setVisibility(GONE);
        }

        if(batteryPreviewModel.getNonRecommanded().isEmpty()){
            binding.ltyNonRecommended.setVisibility(GONE);
        }


        if(batteryPreviewModel.getProblem_observer().equalsIgnoreCase("Please Select")){
            binding.ltyProblemObserver.setVisibility(GONE);
        }else{
            binding.ltyProblemObserver.setVisibility(VISIBLE);

        }


        if(batteryPreviewModel.getComplaint_attent_point().equalsIgnoreCase("Please Select")){
            binding.complaintAttendLayout.setVisibility(GONE);
        }else{
            binding.complaintAttendLayout.setVisibility(VISIBLE);
        }

        if(batteryPreviewModel.getRepair_status().equalsIgnoreCase("Cancel")){
            binding.ltyheadingVisualInspection.setVisibility(GONE);
            binding.remarkPunchInpLyt.setVisibility(GONE);
            binding.complaintAttendLayout.setVisibility(GONE);
            binding.lytPartnerName.setVisibility(GONE);
            binding.lytPartnerMobile.setVisibility(GONE);
            binding.lytPartnerLoc.setVisibility(GONE);
            binding.ltyPartnerType.setVisibility(GONE);
            binding.ltyPartnerTypeDetails.setVisibility(GONE);
            binding.lySerialWtyValidation.setVisibility(GONE);
            binding.lySerialNoValidation.setVisibility(GONE);
        }


        if(batteryPreviewModel.getIs_scm_resend() && batteryPreviewModel.getComplaintMasterModel().getScm().isEmpty()){
            binding.SCMEd.setText(batteryPreviewModel.getScm_code_resend());
        }


        if(!batteryPreviewModel.getComplaintMasterModel().getInv_img_path().isEmpty() || !batteryPreviewModel.getComplaintMasterModel().getPrd_img_path().isEmpty()){
            binding.ltyProductInvoiceImages.setVisibility(VISIBLE);
            Picasso.get()
                    .load("https://microtek.cancrm.in/" + batteryPreviewModel.getComplaintMasterModel().getInv_img_path())
                    .into(binding.invoiceImageView);
            Picasso.get()
                    .load("https://microtek.cancrm.in/" + batteryPreviewModel.getComplaintMasterModel().getPrd_img_path())
                    .into(binding.productImageView);
        }else{
            binding.ltyProductInvoiceImages.setVisibility(GONE);
        }

        File getImageSerialNoPath = batteryPreviewModel.getImageSerialNoPath(); // Empty path represents the current directory
        if (getImageSerialNoPath.exists()) {
            Picasso.get()
                    .load(batteryPreviewModel.getImageSerialNoPath())
                    .into(binding.serialNumberImageView);
        }else{

            Picasso.get()
                    .load("https://microtek.cancrm.in/"+batteryPreviewModel.getComplaintMasterModel().getSr_img_path())
                    .into(binding.serialNumberImageView);

        }

        File getImage1Path = batteryPreviewModel.getImage1Path(); // Empty path represents the current directory
        if (getImage1Path.exists()) {
            Picasso.get()
                    .load(batteryPreviewModel.getImage1Path())
                    .into(binding.batteryImage1);
        }else{

            Picasso.get()
                    .load("https://microtek.cancrm.in/"+batteryPreviewModel.getComplaintMasterModel().getWrt_card_img_path())
                    .into(binding.batteryImage1);

        }

        File directory = batteryPreviewModel.getImage2Path(); // Empty path represents the current directory
        if (directory.exists() ) {
            Picasso.get()
                    .load(batteryPreviewModel.getImage2Path())
                    .into(binding.batteryImage2);
        }else{
            Picasso.get()
                    .load("https://microtek.cancrm.in/"+batteryPreviewModel.getComplaintMasterModel().getInv_job_img_path())
                    .into(binding.batteryImage2);

        }

        File getImage3Path = batteryPreviewModel.getImage3Path(); // Empty path represents the current directory
        if (getImage3Path.exists()) {
            Picasso.get()
                    .load(batteryPreviewModel.getImage3Path())
                    .into(binding.batteryImage3);
        }else{
            Picasso.get()
                    .load("https://microtek.cancrm.in/"+batteryPreviewModel.getComplaintMasterModel().getCharg_img_path())
                    .into(binding.batteryImage3);

        }

        File getImage4Path = batteryPreviewModel.getImage4Path(); // Empty path represents the current directory
        if (getImage4Path.exists()) {
            Picasso.get()
                    .load(batteryPreviewModel.getImage4Path())
                    .into(binding.batteryImage4);
        }else{
            Picasso.get()
                    .load("https://microtek.cancrm.in/"+batteryPreviewModel.getComplaintMasterModel().getOcv_img_path())
                    .into(binding.batteryImage4);

        }


        Picasso.get()
                .load(batteryPreviewModel.getImageSingnaturePath())
                .into(binding.signatureImageView);



        if(batteryPreviewModel.getBackup_in_hrs().isEmpty()){
            binding.lyBackinHrs.setVisibility(GONE);
        }else{
            binding.lyBackinHrs.setVisibility(VISIBLE);
        }

        String productId = batteryPreviewModel.getComplaintMasterModel().getLoad_in_wtt();

        if(productId.isEmpty()){
            if(batteryPreviewModel.getComplaintMasterModel().getProduct_id().equals("50") || batteryPreviewModel.getComplaintMasterModel().getProduct_id().equals("46")){
                binding.tvLoadInWtt.setText("400");
            }else{
                binding.tvLoadInWtt.setText("200");
            }
        }else{
            binding.tvLoadInWtt.setText(productId);
        }

        if(batteryPreviewModel.getBackupInMin().isEmpty()){
            binding.lyBackinMin.setVisibility(GONE);
        }else{
            binding.lyBackinMin.setVisibility(VISIBLE);
        }

        if(batteryPreviewModel.getComplaintMasterModel().getAllow_serial_change()){
            binding.ltyChargerInstallation.setVisibility(VISIBLE);
        }else{
            binding.ltyChargerInstallation.setVisibility(GONE);
        }

        saveJsonString = DataSingleton.getInstance().getComplaintSaveJson().toString();

        if(batteryPreviewModel.getComplaintMasterModel()!=null){
            viewModel.getModelValidation(batteryPreviewModel.getComplaintMasterModel().getSerial_no());
        }

        binding.setData(batteryPreviewModel);
        binding.getRoot();


    }

    private void initObserver() {

        viewModel.getLoaderLiveData().observe(this, aBoolean -> {if (aBoolean) {pd.show();} else {pd.dismiss();}});
        viewModel.getErrorLiveData().observe(this,this::ToastMsg);
        viewModel.getMessageLiveData().observe(this, this::ToastMsg);
        viewModel.getimageJsonLiveData().observe(this, batterImageUploadModeObserver);
        viewModel.getSaveComplaintLiveData().observe(this,batterySaveModelObserver);
        viewModel.serialNoModelValidateModel.observe(this, validateModel -> {

            imageArrayString = DataSingleton.getInstance().getJsonArray().toString();

            if(validateModel!=null)
            {

                try
                {
                    JSONArray jsonArray = new JSONArray();
                    JSONObject saveJsonObject = DataSingleton.getInstance().getComplaintSaveJson().getJSONObject(0);

                    saveJsonObject.put("calulation_source",validateModel.getCalulationSource());

                    if(validateModel.getCalulationSource().equalsIgnoreCase("A"))
                    {
                        saveJsonObject.put("origin",validateModel.getOrigin());
                        saveJsonObject.put("manufacturing_date",validateModel.getMfd());
                        saveJsonObject.put("primary_sale_date",validateModel.getPrimarySaleDate());
                        saveJsonObject.put("secondary_sale_date",validateModel.getSecondarySaleDate());
                        saveJsonObject.put("tertiary_sale_date",validateModel.getTertiarySaleDate());

                    }
                    else
                    {
                        saveJsonObject.put("origin","");
                        saveJsonObject.put("manufacturing_date","");
                        saveJsonObject.put("primary_sale_date","");
                        saveJsonObject.put("secondary_sale_date","");
                        saveJsonObject.put("tertiary_sale_date","");

                    }

                    jsonArray.put(saveJsonObject);
                    saveJsonString = jsonArray.toString();
                    DataSingleton.getInstance().setComplaintSaveJson(jsonArray);
                }
                catch (JSONException e) {
                 //   Log.e("MyCatch","saveComplaint: saveJson Error: "+e.getMessage());

                }

/*                Gson gson = new Gson();
                 JSONObject jsonObject;
                JSONArray jsonArray = new JSONArray();

                if(!validateModel.getCurlJson().isEmpty() && validateModel.getCalulationSource().equalsIgnoreCase("A")){

                    try {

                        jsonObject = new JSONObject(validateModel.getCurlJson());
                        SerialNoModelValidateModel.Data  data = gson.fromJson(jsonObject.getJSONObject("data").toString(), SerialNoModelValidateModel.Data.class);

                        saveJsonObject.put("origin",data.getOrigin());
                        saveJsonObject.put("manufacturing_date",data.getManufacturing_date());
                        saveJsonObject.put("primary_sale_date",data.getPrimary_sale_date());
                        saveJsonObject.put("secondary_sale_date",data.getSecondary_sale_date());
                        saveJsonObject.put("tertiary_sale_date",data.getTertiary_sale_date());
                        saveJsonObject.put("calulation_source",validateModel.getCalulationSource());

                    }
                    catch (JSONException e) { Log.e("MyCatch","saveComplaint: data Error: "+e.getMessage());}

                }
                else
                {

                    try {
                        saveJsonObject.put("origin","");
                        saveJsonObject.put("manufacturing_date","");
                        saveJsonObject.put("primary_sale_date","");
                        saveJsonObject.put("secondary_sale_date","");
                        saveJsonObject.put("tertiary_sale_date","");
                        saveJsonObject.put("calulation_source",validateModel.getCalulationSource());
                    }
                    catch (JSONException e) { Log.e("MyCatch","saveComplaint: data Null Error: "+e.getMessage());}

                }


                jsonArray.put(saveJsonObject);
                DataSingleton.getInstance().setComplaintSaveJson(jsonArray);*/



            }

        });

    }


    Observer<? super BatterImageUploadMode> batterImageUploadModeObserver = new Observer<>() {
        @Override
        public void onChanged(BatterImageUploadMode batterImageUploadMode) {
            if (batterImageUploadMode != null) {
                if (batterImageUploadMode.getFile1().equalsIgnoreCase("0") && batterImageUploadMode.getFile2().equalsIgnoreCase("0") &&
                        batterImageUploadMode.getFile3().equalsIgnoreCase("0") && batterImageUploadMode.getFile4().equalsIgnoreCase("0") &&
                        batterImageUploadMode.getFile5().equalsIgnoreCase("0") && batterImageUploadMode.getFile6().equalsIgnoreCase("0")) {
                    Toast.makeText(BatteryPreviewSave.this, "Image Upload Successfully", Toast.LENGTH_SHORT).show();

                    //Log.e("saveComplaint",""+saveJsonString);
                    viewModel.saveComplaint(saveJsonString, sharedPrefs.getEngId());
                }
                else {
                    Toast.makeText(BatteryPreviewSave.this, "Unable to upload image: Something went wrong", Toast.LENGTH_SHORT).show();
                }
            }
        }
    };


    Observer<BatterySaveModel> batterySaveModelObserver = batterySaveModel -> {
        if (batterySaveModel != null && batterySaveModel.getStatus() != null) {
            JsonElement statusElement = batterySaveModel.getStatus();

            if (statusElement.isJsonPrimitive()) {
                if (statusElement.getAsJsonPrimitive().isString()) {
                    String status = statusElement.getAsString();
                    if ("1".equals(status)) {
                        Toast.makeText(BatteryPreviewSave.this, "Complaint is Saved Successfully", Toast.LENGTH_SHORT).show();
                        Intent resultIntent = new Intent();
                        setResult(RESULT_OK, resultIntent);
                        finish();
                    }
                    else {
                        Toast.makeText(BatteryPreviewSave.this, status, Toast.LENGTH_SHORT).show();
                        finish();
                    }
                } else if (statusElement.getAsJsonPrimitive().isNumber()) {
                    int status = statusElement.getAsInt();
                    if (status == 1) {
                        Toast.makeText(BatteryPreviewSave.this, "Complaint is Saved Successfully", Toast.LENGTH_SHORT).show();
                        Intent resultIntent = new Intent();
                        setResult(RESULT_OK, resultIntent);
                        finish();
                    }
                } else {
                    Toast.makeText(BatteryPreviewSave.this, "Unexpected Status, Please Check Server Response", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(BatteryPreviewSave.this, "Invalid Status Type", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(BatteryPreviewSave.this, "Unable to save complaint: Something went wrong", Toast.LENGTH_SHORT).show();
        }
    };

    private boolean getLatLngFromAddress() {

        Geocoder geocoder = new Geocoder(this, Locale.getDefault());

        try {

            List<Address> addresses = geocoder.getFromLocationName(binding.custAddressTV.getText().toString(), 1);

            if (addresses != null && !addresses.isEmpty()) {

                Address address = addresses.get(0);

                customerLat = address.getLatitude();
                customerLng = address.getLongitude();

                return true;

            }
            else {
                Toast.makeText(this, "Address not found", Toast.LENGTH_SHORT).show();
                return false;
            }

        } catch(IOException e) {
            Toast.makeText(this, "Address not found:"+e.getMessage(), Toast.LENGTH_SHORT).show();
            return false;
        }

    }

    private double customerLat = 0.00;
    private double customerLng = 0.00;
    private void ToastMsg(String msg){
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
    private void initListener() {
        binding.saveBtn.setOnClickListener(v -> {

//            if (batteryPreviewModel.getRepair_status_code().equalsIgnoreCase("10")) {
//
//                if (!getLatLngFromAddress()) {
//                    Toast.makeText(this, "Lat and Log Not Found: Please edit Address", Toast.LENGTH_SHORT).show();
//                    return false;
//                }
//
//                if (!Utils.checkPunchInAllowed(batteryPreviewModel.getLatitude(), batteryPreviewModel.getLongitude(), customerLat, customerLng)) {
//
//                    new AlertDialog.Builder(this)
//                            .setTitle("Out of Range")
//                            .setMessage("You must be within 2 km of the customer's location to save complaint. You are currently " + Math.round(Utils.distanceInMeters / 1000.0f) + " km away from the customer's location.")
//                            /*.setPositiveButton("Submit", (dialog, which) -> {
//                                // submit
//                            })*/
//                            .setNegativeButton("Ok", null)
//                            .show();
//
//                    return false;
//                }
//            }

            if((batteryPreviewModel.getComplaintMasterModel().getWarranty_status().equalsIgnoreCase("IN") &&
                    (batteryPreviewModel.getComplaintMasterModel().getSr_appr_jobwise().equalsIgnoreCase("")||
                     batteryPreviewModel.getComplaintMasterModel().getSr_appr_jobwise().equalsIgnoreCase("NO"))) &&
                    (batteryPreviewModel.getRepair_status_code().equalsIgnoreCase("81")||
                    batteryPreviewModel.getRepair_status_code().equalsIgnoreCase("10"))) {
                NotifyUserUtils.showResponse(Constant.INVALIDE_DOP, this);
            }
            else{
                viewModel.uploadImage(imageArrayString);
            }
        });
    }
    private void initComponent() {

        pd = new ProgressDialog(this);
        pd.setMessage("Please wait...");
        pd.setCancelable(false);
        pd.setIndeterminate(false);

        sharedPrefs = new SharedPrefs(this);
        viewModel =new ViewModelProvider(this).get(BatteryPreviewSaveVM.class);

    }

    private void initToolbar() {

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#173584"));

        binding.include.toolbarBack.setOnClickListener(view -> onBackPressed());
        binding.include.toolbarTitle.setText("Battery Preview");

    }


}