package com.csplmrepair.microtek.ui.utils.dopvalidation.installation;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import static com.csplmrepair.microtek.ui.server.ServerNameKt.getToolbarHeading;
import static com.csplmrepair.microtek.ui.utils.datetime.CalFromDateKt.calculateUnderAging;

import android.Manifest;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.location.Location;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.CallLog;
import android.provider.MediaStore;
import com.csplmrepair.imageaccesslib.launcher.ImageAccessPicker;
import com.csplmrepair.imageaccesslib.model.ImageResult;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.SNoWithZValidationModel;
import com.csplmrepair.microtek.data.model.ValidateSerialImagesModel;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;
import com.csplmrepair.microtek.databinding.ActivityInstallationSnValidateBinding;
import com.csplmrepair.microtek.ui.MainActivity;
import com.csplmrepair.microtek.ui.service.complaints.pending.batteryRepair.BatteryRepairEdit;
import com.csplmrepair.microtek.ui.service.complaints.pending.inverter.PendingEdit;
import com.csplmrepair.microtek.ui.service.installation.pending.InstallPendingList;
import com.csplmrepair.microtek.ui.utils.BarcodePortrait;
import com.csplmrepair.microtek.ui.utils.CallDurationReceiver;
import com.csplmrepair.microtek.ui.utils.Constant;
import com.csplmrepair.microtek.ui.utils.DataSingleton;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.DialerHelper;
import com.csplmrepair.microtek.ui.utils.ImageHelper;
import com.csplmrepair.microtek.ui.utils.MyAlert2;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.NewSyncCallback;
import com.csplmrepair.microtek.ui.utils.PathUtil;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.zxing.integration.android.IntentIntegrator;
import com.squareup.picasso.MemoryPolicy;
import com.squareup.picasso.Picasso;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;


public class ValidateInstallationRequest extends BaseActivity<ActivityInstallationSnValidateBinding,ValidateInstallationRequestVM> implements NewSyncCallback, MyAlert2.MyAlertListener {
    private ProgressDialog pDialog;
    private ActivityInstallationSnValidateBinding binding;
    private MyAlert2 myAlert;
    private String job1 = "", job_type="";
    ContentValues mContentValues;
    private int mYear, mMonth, mDay;
    private ComplaintMasterModel complaintMasterModel;
    public int RESULT_CODE = -1;
    private String ImagePath1;
    private boolean imageclick = false, imageclick1 = false, imageclick2 = false;
    private File fileImage1;
    private String fileName1 = "", encodedString = "", fileName2 = "", encodedString2 = "", fileName3 = "", encodedString3 = "";
    private File folder;
    private String PATH;
    private Uri picUri1;
    private SharedPrefs sharedPrefs;
    private String[] perms = {"android.permission.CAMERA", "android.permission.WRITE_EXTERNAL_STORAGE"};
    private int permsRequestCodeGALLERY1 = 301, permsRequestCodeGALLERY2 = 302, permsRequestCodeGALLERY3 = 303;
    private int permsRequestCodeCAMERA1 = 201, permsRequestCodeCAMERA2 = 202, permsRequestCodeCAMERA3 = 203;
    boolean CAMERA;
    boolean WRITE_EXTERNAL_STORAGE;
    DataSync dataSyncService;
    private String type = "", product_name = "", model = "", product = "", warranty_status = "", model_id = "";
    String repair_status = "";
    String latitude="",longitude="";

    private FusedLocationProviderClient fusedLocationProviderClient;

    private String serial_no="";
    private ValidateInstallationRequestVM viewModel;
    private String manufacturing_date="",primary_sale_date="",secondary_sale_date="",tertiary_sale_date="",calulation_source="",origin="";

    private ImageAccessPicker serialImagePicker;
    private ImageAccessPicker productImagePicker;
    private ImageAccessPicker invoiceImagePicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setStatusAndNavigation(getBind().main);
        binding = getBind();
        setActionStatusBar();

        initComponent();
        initLauncher();
        initListener();
        initSpinner();
        initObserver();
        initDatasync();


    }

    private void initLauncher() {
        serialImagePicker = new ImageAccessPicker(this, result -> {
            if (result != null) {
                handleSerialImageResult(result);
            }
            return kotlin.Unit.INSTANCE;
        });

        productImagePicker = new ImageAccessPicker(this, result -> {
            if (result != null) {
                handleProductImageResult(result);
            }
            return kotlin.Unit.INSTANCE;
        });

        invoiceImagePicker = new ImageAccessPicker(this, result -> {
            if (result != null) {
                handleInvoiceImageResult(result);
            }
            return kotlin.Unit.INSTANCE;
        });
    }

    private void handleSerialImageResult(ImageResult result) {
        try {
            File mFile = result.asFileBlocking(this);
            if (mFile != null) {
                fileImage1 = mFile;
                ImagePath1 = mFile.getAbsolutePath();
                fileName1 = mFile.getName();
                encodedString = result.asBase64Blocking(this);
                Picasso.get().load(result.getUri()).resize(110, 110).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(binding.serialNumberSRCIV);
                imageclick = true;
            }
        } catch (Exception e) {
            Toast.makeText(this, "Serial image error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void handleProductImageResult(ImageResult result) {
        try {
            File mFile = result.asFileBlocking(this);
            if (mFile != null) {
                fileImage1 = mFile;
                ImagePath1 = mFile.getAbsolutePath();
                fileName2 = mFile.getName();
                encodedString2 = result.asBase64Blocking(this);
                Picasso.get().load(result.getUri()).resize(110, 110).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(binding.productSRCIV);
                imageclick1 = true;
            }
        } catch (Exception e) {
            Toast.makeText(this, "Product image error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void handleInvoiceImageResult(ImageResult result) {
        try {
            File mFile = result.asFileBlocking(this);
            if (mFile != null) {
                fileImage1 = mFile;
                ImagePath1 = mFile.getAbsolutePath();
                fileName3 = mFile.getName();
                encodedString3 = result.asBase64Blocking(this);
                Picasso.get().load(result.getUri()).resize(110, 110).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(binding.invoiceSRCIV);
                imageclick2 = true;
            }
        } catch (Exception e) {
            Toast.makeText(this, "Invoice image error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void initSpinner() {
        binding.compAttendSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                String compAttType = adapterView.getItemAtPosition(i)==null?"":adapterView.getItemAtPosition(i).toString();

                if(i!=0){
                    if(complaintMasterModel.getSold_unsold().equalsIgnoreCase(getResources().getString(R.string.sold)) || NotFromAISource() ||  compAttType.equalsIgnoreCase(getString(R.string.customer)) ){
                        soldUnsoldSpOnlySold(true);
                    }else{
                        soldUnsoldSpOnlySold(false);
                    }
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        /*API Change Sold_unsold_process*/
        binding.productSoldUnsold.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if(position!=0){

                    String value = parent.getItemAtPosition(position)==null?"":parent.getItemAtPosition(position).toString();

                    if(getResources().getString(R.string.sold).equalsIgnoreCase(value)){
                        soldUnsoldProcess();
                    }else {
                        if(calulation_source.isEmpty()){
                            binding.productSoldUnsold.setSelection(0);
                            Toast.makeText(ValidateInstallationRequest.this, "CS Not Found: Validate Serial First", Toast.LENGTH_SHORT).show();
                        }else{
                            soldUnsoldProcess();
                        }
                    }


                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}

        });
    }

    private void initObserver() {

        viewModel.validateSerialImagesLiveData.observe(this, this::parseValidateSerialImagesModel);
        viewModel.serialNoWithZModelViewModel.observe(this, this::ValidateSNoWithZ);

        viewModel.serialDetailSave.observe(this, saveModel -> {
            if(saveModel!=null && !saveModel.isEmpty()){

                String status = saveModel.get(0).getStatus().toString();

                if (status!=null && status.equalsIgnoreCase("Details Updated")) {

                    if (repair_status.equals("3")) {
                        Intent intent = new Intent(this, MainActivity.class);//PNAActivity
                        startActivity(intent);
                        finish();
                    }else if(repair_status.equals("BTR")){
                        Intent intent = new Intent(this, BatteryRepairEdit.class);
                        intent.putExtra("id", getIntent().getStringExtra("job"));
                        setResult(1001, intent);
                        finish();
                    }
                    else {
                        Intent intent = new Intent(this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    }
                    Toast.makeText(this,status, Toast.LENGTH_SHORT).show();
                }
                else {
                    saveBtnEnablePBGone(true);
                }
            }

        });

        viewModel.serialImgUploadLiveData.observe(this, imgResponse -> {
            if(imgResponse!=null){
                if(imgResponse.getFile1()!=null&& imgResponse.getFile2()!=null && imgResponse.getFile3()!=null && imgResponse.getFile4()!=null && imgResponse.getFile5()!=null){
                    if(imgResponse.getFile1().equalsIgnoreCase("0") &&
                            imgResponse.getFile2().equalsIgnoreCase("0") &&
                            imgResponse.getFile3().equalsIgnoreCase("0") &&
                            imgResponse.getFile4().equalsIgnoreCase("0") &&
                            imgResponse.getFile5().equalsIgnoreCase("0")

                    ){
                        Toast.makeText(this, "Image Uploaded Successfully", Toast.LENGTH_SHORT).show();
                        //viewModel.saveDop();
                        postData(saveJsonArrayString());
                    }else{
                        Toast.makeText(this, "Image Uploading Failed Response is null", Toast.LENGTH_SHORT).show();
                        saveBtnEnablePBGone(true);
                    }
                }else{
                    Toast.makeText(this, "Image Uploading Failed Response is empty", Toast.LENGTH_SHORT).show();
                    saveBtnEnablePBGone(true);
                }


            }
        });

        viewModel.serialOtherImgUploadLiveData.observe(this, imgResponse -> {
            if(imgResponse!=null){
                if(imgResponse.getFile2()!=null && imgResponse.getFile3()!=null){
                    if(imgResponse.getFile2().equalsIgnoreCase("0") && imgResponse.getFile3().equalsIgnoreCase("0")){
                        Toast.makeText(this, "Image Uploaded Successfully", Toast.LENGTH_SHORT).show();
                        setResult(Constant.RETURN_PENDING_LIST, new Intent());
                        finish();
                    }else{
                        Toast.makeText(this, "Image Uploading Failed Response is null", Toast.LENGTH_SHORT).show();
                        saveBtnEnablePBGone(true);
                    }
                }else{
                    Toast.makeText(this, "Image Uploading Failed Response is empty", Toast.LENGTH_SHORT).show();
                    saveBtnEnablePBGone(true);
                }


            }
        });

        viewModel.duplicationSerialNoLiveData().observe(this, duplicationSerialNoModel -> {
            if (duplicationSerialNoModel.getResult_code() == 1) {
                binding.alert.setVisibility(VISIBLE);
                binding.saveBtn.setVisibility(VISIBLE);
            } else {
                binding.alert.setVisibility(GONE);
                binding.saveBtn.setVisibility(GONE);
                Toast.makeText(ValidateInstallationRequest.this, "" + duplicationSerialNoModel.getResult_msg(), Toast.LENGTH_SHORT).show();
            }
        });
        viewModel.getLoaderLiveData().observe(this,this::pdLoader);
        viewModel.getErrorLiveData().observe(this,this::toastMsg);
        viewModel.getMessageLiveData().observe(this,this::toastMsg);

        viewModel.getSerialNoModelValidateLiveData().observe(this, serialNoValidateModel -> {
            if (serialNoValidateModel != null) {

                calulation_source = serialNoValidateModel.getCalulationSource();


                /*API Change Sold_unsold_process*/
                if(NotFromAISource()){
                    binding.productSoldUnsold.setSelection(1);
                    binding.productSoldUnsold.setEnabled(false);
                }

                origin = serialNoValidateModel.getOrigin();
                manufacturing_date = serialNoValidateModel.getMfd();
                primary_sale_date = serialNoValidateModel.getPrimarySaleDate();
                secondary_sale_date = serialNoValidateModel.getSecondarySaleDate();
                tertiary_sale_date = serialNoValidateModel.getTertiarySaleDate();

                if (!manufacturing_date.isEmpty() || !primary_sale_date.isEmpty()) {
                   // binding.tvManufacturedDate.setText(manufacturing_date);
                    Dop();
                }

                if (calulation_source.equalsIgnoreCase("A")) {

                 //   manufacturing_date = serialNoValidateModel.getMfd();
                 //   primary_sale_date = serialNoValidateModel.getPrimarySaleDate();
                  //  secondary_sale_date = serialNoValidateModel.getSecondarySaleDate();
                  //  tertiary_sale_date = serialNoValidateModel.getTertiarySaleDate();

                   /* if (!manufacturing_date.isEmpty()) {
                        binding.tvManufacturedDate.setText(manufacturing_date);
                        Dop();
                    }*/
                }

            }
        });

    }

    private void toastMsg(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    private void pdLoader(Boolean aBoolean) {
        if(aBoolean){
            pDialog.show();
        }else{
            pDialog.dismiss();
        }
    }

    private boolean isLess32AndGeater12() {
        return Build.VERSION.SDK_INT == 32;
    }

    private void initListener() {

        Dop();

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        fusedLocationProviderClient.getLastLocation().addOnCompleteListener(new OnCompleteListener<Location>() {
            @Override
            public void onComplete(@NonNull Task<Location> task) {
                Location location = task.getResult();
                if (location != null) {
                    latitude = String.valueOf(location.getLatitude());
                    longitude = String.valueOf(location.getLongitude());
                }
            }
        });

        binding.serialNumberClickIV.setOnClickListener(view -> { if (serialImagePicker != null) serialImagePicker.captureFromCamera(); });
        binding.productClickIV.setOnClickListener(view -> { if (productImagePicker != null) productImagePicker.captureFromCamera(); });
        binding.invoiceClickIV.setOnClickListener(view -> { if (invoiceImagePicker != null) invoiceImagePicker.captureFromCamera(); });
        binding.imageViewSerialGL.setOnClickListener(view -> { if (serialImagePicker != null) serialImagePicker.pickFromGallery(); });
        binding.productGL.setOnClickListener(view -> { if (productImagePicker != null) productImagePicker.pickFromGallery(); });
        binding.invoiceGL.setOnClickListener(view -> { if (invoiceImagePicker != null) invoiceImagePicker.pickFromGallery(); });



        binding.alert.setOnClickListener(view -> {
            myAlert = new MyAlert2();
            myAlert.setListener(ValidateInstallationRequest.this);
            myAlert.show(getFragmentManager(), "");
            Bundle bundle = new Bundle();
            bundle.putString("serial_no", binding.serialNo.getText().toString().trim());
            bundle.putString("cs",calulation_source);
            bundle.putString("mobile",complaintMasterModel.getContact_no());
            bundle.putString("job",complaintMasterModel.getJob_no());
            bundle.putString("phone_flag",complaintMasterModel.getProd_mobile_validate());
            myAlert.setArguments(bundle);
        });


        binding.saveBtn.setOnClickListener(view -> {


          //  clickedTest(true);

            /*OTP validation*/
            if(complaintMasterModel.getProd_mobile_validate().equalsIgnoreCase("Y") && !validated){
                Toast.makeText(this, "Please validate mobile", Toast.LENGTH_SHORT).show();
            }
            else{
                saveBtnEnablePBGone(false);
                if(sr_prd_reg_type.equalsIgnoreCase(getResources().getString(R.string.PapperlessWarrantyApproval))){
                    if(validateSaveDataForJson()){

                        viewModel.saveOtherImgInPaperlessWty(paperlessWtySaveJson());
                    }else{
                        saveBtnEnablePBGone(true);
                    }

                }else {
                    if (validateSaveDataForJson()) {

                        viewModel.saveImg(imagesJsonArrayString());
                    } else {
                        saveBtnEnablePBGone(true);
                    }

                }
            }


        });
    }

    private void clickedTest(boolean b){
        /*if(b){
           // setResultBackIntent();
        }
        else{*/

       // }
    }
    private String imagesJsonArrayString() {


        JSONObject imgObj = new JSONObject();
        JSONArray imgArray = new JSONArray();

        try {

            imgObj.put("job_no", job1);


            imgObj.put("fileName", fileName1);
            imgObj.put("encodedString", encodedString);
            imgObj.put("fileName1", fileName2);
            imgObj.put("encodedString1", encodedString2);
            imgObj.put("fileName2", fileName3);
            imgObj.put("encodedString2", encodedString3);

            imgArray.put(imgObj);

            return imgArray.toString();

        } catch (Exception e) {
            Toast.makeText(this, "Invalide detail, Json is not valid", Toast.LENGTH_SHORT).show();
            return imgArray.toString();
        }
    }

    private String saveJsonArrayString() {

        JSONObject jsonObject = new JSONObject();


        try {

            jsonObject.put("eng_id",sharedPrefs.getEngId());
            jsonObject.put("longitude",longitude);
            jsonObject.put("latitude", latitude);
            jsonObject.put("job_no", job1);
            jsonObject.put("new_serial_no", binding.serialNo.getText().toString().trim());
            jsonObject.put("old_serial_no", complaintMasterModel.getSerial_no());
            jsonObject.put("new_dop", binding.dopTextView.getText().toString());
            jsonObject.put("old_dop", complaintMasterModel.getDop());
            jsonObject.put("is_valid_sr", finalDate);
            jsonObject.put("warranty_status", warranty_status);
            jsonObject.put("model_id", model_id);
            jsonObject.put("model_name", model);
            jsonObject.put("product_id", product);
            jsonObject.put("product_name",product_name);
            jsonObject.put("calulation_source",this.calulation_source);
            jsonObject.put("final_date_with_grace",finalDateWithGrace);
            jsonObject.put("warant_end_date",wtyEndDate);
            jsonObject.put("final_date", finalDate);
            jsonObject.put("gp", GP);
            jsonObject.put("fileName", fileName1);
            jsonObject.put("fileName1", fileName2);
            jsonObject.put("fileName2", fileName3);
            jsonObject.put("type", type);
            jsonObject.put("manufacturing_date", manufacturing_date);
            jsonObject.put("primary_sale_date", primary_sale_date);
            jsonObject.put("secondary_sale_date", secondary_sale_date);
            jsonObject.put("tertiary_sale_date", tertiary_sale_date);
            jsonObject.put("origin", origin);
            jsonObject.put("product_sold_unsold", binding.productSoldUnsold.getSelectedItem());
            jsonObject.put("pws","");
            jsonObject.put("wed","");
            jsonObject.put("doc_available","");
            jsonObject.put("new_warranty_status","");

            String attendPoint="";

            if(binding.compAttendSpinner.getSelectedItem()!=null){
                attendPoint = binding.compAttendSpinner.getSelectedItem().toString();
            }

            jsonObject.put("service_location", attendPoint);


            return jsonObject.toString();

        } catch (Exception e) {
            Toast.makeText(this, "Invalide detail, Json is not valid", Toast.LENGTH_SHORT).show();
            return jsonObject.toString();
        }
    }

    private String paperlessWtySaveJson() {


        JSONObject imgObj = new JSONObject();
        JSONArray imgArray = new JSONArray();

        try {

            imgObj.put("job_no", job1);
            imgObj.put("eng_id", sharedPrefs.getEngId());
            imgObj.put("serial_no",binding.serialNo.getText().toString().trim());



         /*   if(autofillProductImgPath.isEmpty()){
                imgObj.put("fileName1", fileName2);
                imgObj.put("encodedString1", encodedString2);
            }else{
                imgObj.put("fileName1", autofillProductImgPath);
                imgObj.put("encodedString1", "");
            }


            if(autofillInvoiceImgPath.isEmpty()){
                imgObj.put("fileName2", fileName3);
                imgObj.put("encodedString2", encodedString3);
            }else{
                imgObj.put("fileName2", autofillInvoiceImgPath);
                imgObj.put("encodedString2", "");
            }*/


            imgObj.put("fileName1", fileName2);
            imgObj.put("encodedString1", encodedString2);
            imgObj.put("fileName2", fileName3);
            imgObj.put("encodedString2", encodedString3);


            imgArray.put(imgObj);

            DataSingleton.getInstance().setImgJsonArray(imgArray.toString());

            return imgArray.toString();

        } catch (Exception e) {
            Toast.makeText(this, "Invalide detail, Json is not valid", Toast.LENGTH_SHORT).show();
            return imgArray.toString();
        }
    }

    private void saveBtnEnablePBGone(boolean b) {
        if(b){
            pDialog.dismiss();
            binding.saveBtn.setClickable(true);
            binding.saveBtn.setVisibility(VISIBLE);
        }
        else{

            pDialog.show();
            binding.saveBtn.setClickable(false);
            binding.saveBtn.setVisibility(GONE);

        }
    }

    private boolean validateSaveDataForJson() {

        if(binding.compAttendSpinner.getSelectedItemPosition()==0){
            Toast.makeText(this, "Please Select Point Of Service", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (binding.serialNo.getText().toString().isEmpty() || binding.serialNo.getText().toString().equalsIgnoreCase("null")) {
            Toast.makeText(this, "Please enter serial no!", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!imageclick && autofillSerialImgPath.isEmpty()) {
            Toast.makeText(this, "Please click Serial/Warranty card image", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!imageclick1 && autofillProductImgPath.isEmpty()) {
            Toast.makeText(this, "Please click product image", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!imageclick2 && autofillInvoiceImgPath.isEmpty()) {
            Toast.makeText(this, "Please Click Invoice Image", Toast.LENGTH_SHORT).show();
            return false;
        }
        /*  if ((!imageclick &&  !sr_prd_reg_type.equalsIgnoreCase(getResources().getString(R.string.PapperlessWarrantyApproval))) && (!sr_prd_reg_type.equalsIgnoreCase(getResources().getString(R.string.PapperlessWarrantyApproval)))) {
            Toast.makeText(this, "Please click Serial/Warranty card image", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!imageclick1 && (!sr_prd_reg_type.equalsIgnoreCase(getResources().getString(R.string.PapperlessWarrantyApproval)))) {
            Toast.makeText(this, "Please click product image", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!imageclick2 && (!sr_prd_reg_type.equalsIgnoreCase(getResources().getString(R.string.PapperlessWarrantyApproval)))) {
            Toast.makeText(this, "Please Click Invoice Image",
                    Toast.LENGTH_SHORT).show();
            return false;
        }*/

        if(binding.dopTextView.getText().toString().isEmpty()) {
            Toast.makeText(this, "Dop can't be empty!", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(binding.dopTextView.getText().toString().equalsIgnoreCase("null")) {
            Toast.makeText(this, "Please  Dop Can not be null", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(binding.dopTextView.getText().toString().equalsIgnoreCase("0000-00-00")) {
            Toast.makeText(this, "Please  Dop Can not be 0000-00-00", Toast.LENGTH_SHORT).show();
            return false;
        }

        if("2000-01-01".equals(binding.dopTextView.getText().toString()) && repair_status.equalsIgnoreCase("BTR")) {
            Toast.makeText(this, "Please Change Dop Date", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void initDatasync() {
        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.getJobDetails + job1, 0);
        viewModel.getDuplicationSerialNoModel(serial_no, job1);
        viewModel.getModelValidation(serial_no);
    }

    private void initComponent() {

        repair_status = getIntent().getStringExtra("status")==null?"":getIntent().getStringExtra("status");
        serial_no = getIntent().getStringExtra("serial_no")==null?"":getIntent().getStringExtra("serial_no");
        job1 = getIntent().getStringExtra("id")==null?"":getIntent().getStringExtra("id");
        job_type = getIntent().getStringExtra("job_type")==null?"":getIntent().getStringExtra("job_type");

        if(serial_no.isEmpty() && job1.isEmpty()){
            Toast.makeText(this, "Serial and Job is Not Found", Toast.LENGTH_SHORT).show();
        }else if(serial_no.isEmpty()){
            Toast.makeText(this, "Serial is Not Found", Toast.LENGTH_SHORT).show();
        }else if(job1.isEmpty()){
            Toast.makeText(this, "Job is Not Found", Toast.LENGTH_SHORT).show();
        }

        pDialog = new ProgressDialog(this);
        pDialog.setIndeterminate(false);
        pDialog.setCancelable(false);
        pDialog.setMessage("Getting Response....");
        binding.layoutToolbr.toolbarBack.setOnClickListener(view -> onBackPressed());
        sharedPrefs = new SharedPrefs(ValidateInstallationRequest.this);

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

        dataSyncService = new DataSync(ValidateInstallationRequest.this);
        DataSync.setSyncCallback(this);

        try {
            //for creating custom folder for application
            folder = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_PICTURES).getAbsolutePath() + "/MicroTakeStoreApp");
            if (!folder.exists()) {
                folder.mkdir();
            }
            SimpleDateFormat sdf = new SimpleDateFormat("ddMMyyyyHHmmss");
            String imageDate = sdf.format(new Date());
            PATH = folder.getAbsolutePath() + File.separator + imageDate + sharedPrefs.getEngId();
        } catch (Exception e) {
            e.printStackTrace();
        }

        viewModel = getVm();
    }

    private void setActionStatusBar() {

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#173584"));

        binding.layoutToolbr.toolbarBack.setOnClickListener(view -> {
            onBackPressed();
        });

       // binding.layoutToolbr.toolbarTitle.setText("Serial Number Validate");
       // setVersionOnToolbar(binding.layoutToolbr.toolbarTitle,"Serial Number Validate");
        binding.layoutToolbr.toolbarTitle.setText(getToolbarHeading("Insall Serial Validate", job1));
    }

    @Override
    protected void onResume() {
        super.onResume();

    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return super.onSupportNavigateUp();

    }


    private void camera1() {
        try {
            Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            File file = getOutputMediaFile("_1");
            if (file != null) {
                ImagePath1 = file.getAbsolutePath();
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                    picUri1 = Uri.fromFile(file); // create
                } else {
                    picUri1 = FileProvider.getUriForFile(getApplicationContext()
                            , getApplicationContext().getPackageName() + ".provider", file);
                }
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                i.putExtra(MediaStore.EXTRA_OUTPUT, picUri1); // set the image file
                startActivityForResult(i, 2);
                RESULT_CODE = 2;
                Log.d("requestCode:", ":" + 2);
            } else {
                Toast.makeText(this, "Could not create file", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), "File not created",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void camera2() {
        try {
            Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            File file = getOutputMediaFile("_4");
            if (file != null) {
                ImagePath1 = file.getAbsolutePath();
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                    picUri1 = Uri.fromFile(file); // create
                } else {
                    picUri1 = FileProvider.getUriForFile(getApplicationContext()
                            , getApplicationContext().getPackageName() + ".provider", file);
                }
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                i.putExtra(MediaStore.EXTRA_OUTPUT, picUri1); // set the image file
                startActivityForResult(i, 4);
                RESULT_CODE = 4;
                Log.d("requestCode:", ":" + 4);
            } else {
                Toast.makeText(this, "Could not create file", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), "File not created",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void camera3() {
        try {
            Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            File file = getOutputMediaFile("_6");
            if (file != null) {
                ImagePath1 = file.getAbsolutePath();
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                    picUri1 = Uri.fromFile(file); // create
                } else {
                    picUri1 = FileProvider.getUriForFile(getApplicationContext()
                            , getApplicationContext().getPackageName() + ".provider", file);
                }
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                i.putExtra(MediaStore.EXTRA_OUTPUT, picUri1); // set the image file
                startActivityForResult(i, 6);
                RESULT_CODE = 6;
                Log.d("requestCode:", ":" + 6);
            } else {
                Toast.makeText(this, "Could not create file", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), "File not created",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private File getOutputMediaFile(String fileName) {

        File mediaStorageDir = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES).getAbsolutePath(), "/MicrotekImages");
        /** Create the storage directory if it does not exist */
        if (!mediaStorageDir.exists()) {
            if (!mediaStorageDir.mkdirs()) {
                return null;
            }
        }
        /** Create a media file name */
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        File mediaFile;
        mediaFile = new File(mediaStorageDir.getPath() + File.separator +
                "IMG_" + timeStamp + sharedPrefs.getEngId() + fileName + ".jpg");
        return mediaFile;
    }

    private void scanFile(String file) {

        MediaScannerConnection.scanFile(this,
                new String[]{file}, null,
                (path, uri) -> {
                    Log.i("ExternalStorage", "Scanned " + path + ":");
                    Log.i("ExternalStorage", "-> uri=" + uri);
                });
    }


    private Bitmap Shrinkmethod(String file, int width, int height) {
        BitmapFactory.Options bitopt = new BitmapFactory.Options();
        bitopt.inJustDecodeBounds = true;
        Bitmap bit = BitmapFactory.decodeFile(file, bitopt);
        int h = (int) Math.ceil(bitopt.outHeight / (float) height);
        int w = (int) Math.ceil(bitopt.outWidth / (float) width);
        if (h > 1 || w > 1) {
            if (h > w) {
                bitopt.inSampleSize = h;
            } else {
                bitopt.inSampleSize = w;
            }
        }
        bitopt.inJustDecodeBounds = false;
        bit = BitmapFactory.decodeFile(file, bitopt);
        return bit;
    }



    public void gallary1() {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        fileImage1 = new File(PATH + "_Image1.jpg");
        ImagePath1 = fileImage1.getAbsolutePath();
        RESULT_CODE = 1;
        startActivityForResult(photoPickerIntent, 1);

    }

    public void gallary2() {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        fileImage1 = new File(PATH + "_Image3.jpg");
        ImagePath1 = fileImage1.getAbsolutePath();
        RESULT_CODE = 3;
        startActivityForResult(photoPickerIntent, 3);

    }

    public void gallary3() {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        fileImage1 = new File(PATH + "_Image5.jpg");
        ImagePath1 = fileImage1.getAbsolutePath();
        RESULT_CODE = 5;
        startActivityForResult(photoPickerIntent, 5);

    }

    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if(requestCode == 201){
            Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Job Start");
            CAMERA = grantResults[0] == PackageManager.PERMISSION_GRANTED;
            WRITE_EXTERNAL_STORAGE = grantResults[1] == PackageManager.PERMISSION_GRANTED;
            if (CAMERA && WRITE_EXTERNAL_STORAGE) {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission Granted");
                Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                camera1();
            } else {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission not Granted");
            }
        }
        if (requestCode == 202) {
            Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Job Start");
            CAMERA = grantResults[0] == PackageManager.PERMISSION_GRANTED;
            WRITE_EXTERNAL_STORAGE = grantResults[1] == PackageManager.PERMISSION_GRANTED;
            if (CAMERA && WRITE_EXTERNAL_STORAGE) {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission Granted");
                Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                camera2();
            } else {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission not Granted");
            }
        }
        if(requestCode == 203){
            Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Job Start");
            CAMERA = grantResults[0] == PackageManager.PERMISSION_GRANTED;
            WRITE_EXTERNAL_STORAGE = grantResults[1] == PackageManager.PERMISSION_GRANTED;
            if (CAMERA && WRITE_EXTERNAL_STORAGE) {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission Granted");
                Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                camera3();
            } else {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission not Granted");
            }
        }
        if (requestCode == 301) {
            Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Job Start");
            CAMERA = grantResults[0] == PackageManager.PERMISSION_GRANTED;
            WRITE_EXTERNAL_STORAGE = grantResults[1] == PackageManager.PERMISSION_GRANTED;
            if (CAMERA && WRITE_EXTERNAL_STORAGE) {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission Granted");
                gallary1();
            } else {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission not Granted");
            }
        }
        if (requestCode == 302) {
            Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Job Start");
            CAMERA = grantResults[0] == PackageManager.PERMISSION_GRANTED;
            WRITE_EXTERNAL_STORAGE = grantResults[1] == PackageManager.PERMISSION_GRANTED;
            if (CAMERA && WRITE_EXTERNAL_STORAGE) {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission Granted");
                gallary2();
            } else {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission not Granted");
            }
        }
        if (requestCode == 303) {
            Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Job Start");
            CAMERA = grantResults[0] == PackageManager.PERMISSION_GRANTED;
            WRITE_EXTERNAL_STORAGE = grantResults[1] == PackageManager.PERMISSION_GRANTED;
            if (CAMERA && WRITE_EXTERNAL_STORAGE) {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission Granted");
                gallary3();
            } else {
                Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission not Granted");
            }
        }

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case 1:
                if (resultCode == Activity.RESULT_OK) {
                    Uri selectImage4 = data.getData();
                    try {
                        File mFile = new File(ImagePath1);
                        fileImage1 = mFile;
                        ImagePath1 = fileImage1.getAbsolutePath();
                        InputStream inputStream = getContentResolver().openInputStream(selectImage4);
                        Bitmap bitmap14 = BitmapFactory.decodeStream(inputStream);
                        FileOutputStream out14 = new FileOutputStream(ImagePath1);
                        try {
                            String filePath = PathUtil.getPath(this, selectImage4);
                            bitmap14 = ImageHelper.compressImageFromURI(filePath, this);
                        } catch (Exception e) {
                            e.printStackTrace();
                            Log.d("error:", "URISyntaxException");
                            bitmap14 = Utils.scaleBitmap(bitmap14, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        }
                        bitmap14.compress(Bitmap.CompressFormat.JPEG, 90, out14);
                        Picasso.get().load(fileImage1).resize(110,110).memoryPolicy(MemoryPolicy.NO_CACHE).
                                centerCrop().into(binding.serialNumberSRCIV);
                        System.out.println("Image is browsed from gallary");
                        JSONObject jsonObject = (JSONObject) DataSync.encodedMethod3(ImagePath1);
                        try {
                            fileName1 = jsonObject.getString("filename");
                            encodedString = jsonObject.getString("encodedString");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        imageclick = true;
                    } catch (FileNotFoundException e1) {
                        // TODO Auto-generated catch block
                        Toast.makeText(getApplicationContext(),
                                        "Please take Pic in landscape mode", Toast.LENGTH_SHORT)
                                .show();
                    }
                } else {
                    Toast.makeText(this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                }
                break;

            case 2:
                try {
                    String path1 = ImagePath1;
                    fileImage1 = new File(path1);
                    Log.d("TAG", "onActivityResultIP1: " + ImagePath1);
                    Log.d("TAG", "onActivityResultP1: " + path1);
                    scanFile(path1);
                    Bitmap bitmap;
                    BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
                    bitmap = BitmapFactory.decodeFile(fileImage1.getAbsolutePath(),
                            bitmapOptions);
                    Log.d("TAG", "onActivityResultBi: " + bitmap);
                    FileOutputStream out = null;
                    try {
                        out = new FileOutputStream(path1);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }
                    bitmap = ImageHelper.compressImage(bitmap, bitmapOptions, path1);
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out);
                    BitmapFactory.Options bitmapOptions111 = new BitmapFactory.Options();
                    Bitmap bitmap111;
                    bitmap111 = BitmapFactory.decodeFile(fileImage1.getAbsolutePath(),
                            bitmapOptions111);
                    Log.d("TAG", "ResultSignImgPath: +" + fileImage1.getAbsolutePath());
                    bitmap111 = Shrinkmethod(fileImage1.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    bitmap111.compress(Bitmap.CompressFormat.PNG, 90, stream);
                    byte[] byte_arr = stream.toByteArray();
                    // Encode Image to String
                    encodedString = Base64.encodeToString(byte_arr, 0);
                    Log.d("TAG", "onActEncodedStr1 " + encodedString);
                    String[] fileNameSegments = fileImage1.getAbsolutePath().split("/");
                    Log.d("ImageUplaodInstall", "path:" + fileImage1.getAbsolutePath());
                    fileName1 = fileImage1.getAbsolutePath().substring(fileImage1.getAbsolutePath().lastIndexOf("/") + 1);
                    Log.d("TAG", "onActFileName1: " + fileName1);
                    Picasso.get().load(fileImage1).resize(110,110).memoryPolicy(MemoryPolicy.NO_CACHE).
                            centerCrop().into(binding.serialNumberSRCIV);
                    imageclick = true;

                } catch (OutOfMemoryError e) {
                    Toast.makeText(getApplicationContext(), "OutOfMemoryError",
                            Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                } catch (Exception e) {
                    Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode",
                            Toast.LENGTH_SHORT).show();

                }
                break;

            case 3:
                if (resultCode == Activity.RESULT_OK) {
                    Uri selectImage4 = data.getData();
                    try {
                        File mFile = new File(ImagePath1);
                        fileImage1 = mFile;
                        ImagePath1 = fileImage1.getAbsolutePath();
                        InputStream inputStream = getContentResolver().openInputStream(selectImage4);
                        Bitmap bitmap14 = BitmapFactory.decodeStream(inputStream);
                        FileOutputStream out14 = new FileOutputStream(ImagePath1);
                        try {
                            String filePath = PathUtil.getPath(this, selectImage4);
                            bitmap14 = ImageHelper.compressImageFromURI(filePath, this);
                        } catch (Exception e) {
                            e.printStackTrace();
                            Log.d("error:", "URISyntaxException");
                            bitmap14 = Utils.scaleBitmap(bitmap14, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        }
                        bitmap14.compress(Bitmap.CompressFormat.JPEG, 90, out14);
                        Picasso.get().load(fileImage1).resize(110,110).memoryPolicy(MemoryPolicy.NO_CACHE).
                                centerCrop().into(binding.productSRCIV);
                        System.out.println("Image is browsed from gallary");
                        JSONObject jsonObject = (JSONObject) DataSync.encodedMethod3(ImagePath1);
                        try {
                            fileName2 = jsonObject.getString("filename");
                            encodedString2 = jsonObject.getString("encodedString");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        imageclick1 = true;
                    } catch (FileNotFoundException e1) {
                        // TODO Auto-generated catch block
                        Toast.makeText(getApplicationContext(),
                                        "Please take Pic in landscape mode", Toast.LENGTH_SHORT)
                                .show();
                    }
                } else {
                    Toast.makeText(this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                }
                break;

            case 4:
                try {
                    String path1 = ImagePath1;
                    fileImage1 = new File(path1);
                    Log.d("TAG", "onActivityResultIP1: " + ImagePath1);
                    Log.d("TAG", "onActivityResultP1: " + path1);
                    scanFile(path1);
                    Bitmap bitmap;
                    BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
                    bitmap = BitmapFactory.decodeFile(fileImage1.getAbsolutePath(),
                            bitmapOptions);
                    Log.d("TAG", "onActivityResultBi: " + bitmap);
                    FileOutputStream out = null;
                    try {
                        out = new FileOutputStream(path1);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }
                    bitmap = ImageHelper.compressImage(bitmap, bitmapOptions, path1);
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out);
                    BitmapFactory.Options bitmapOptions111 = new BitmapFactory.Options();
                    Bitmap bitmap111;
                    bitmap111 = BitmapFactory.decodeFile(fileImage1.getAbsolutePath(),
                            bitmapOptions111);
                    Log.d("TAG", "ResultSignImgPath: +" + fileImage1.getAbsolutePath());
                    bitmap111 = Shrinkmethod(fileImage1.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    bitmap111.compress(Bitmap.CompressFormat.PNG, 90, stream);
                    byte[] byte_arr = stream.toByteArray();
                    // Encode Image to String
                    encodedString2 = Base64.encodeToString(byte_arr, 0);
                    String[] fileNameSegments = fileImage1.getAbsolutePath().split("/");
                    fileName2 = fileImage1.getAbsolutePath().substring(fileImage1.getAbsolutePath().lastIndexOf("/") + 1);
                    Picasso.get().load(fileImage1).resize(110,110).memoryPolicy(MemoryPolicy.NO_CACHE).
                            centerCrop().into(binding.productSRCIV);
                    imageclick1 = true;

                } catch (OutOfMemoryError e) {
                    Toast.makeText(getApplicationContext(), "OutOfMemoryError", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode", Toast.LENGTH_SHORT).show();
                }
                break;

            case 5:
                if (resultCode == Activity.RESULT_OK) {
                    Uri selectImage4 = data.getData();
                    try {
                        File mFile = new File(ImagePath1);
                        fileImage1 = mFile;
                        ImagePath1 = fileImage1.getAbsolutePath();
                        InputStream inputStream = getContentResolver().openInputStream(selectImage4);
                        Bitmap bitmap14 = BitmapFactory.decodeStream(inputStream);
                        FileOutputStream out14 = new FileOutputStream(ImagePath1);
                        try {
                            String filePath = PathUtil.getPath(this, selectImage4);
                            bitmap14 = ImageHelper.compressImageFromURI(filePath, this);
                        } catch (Exception e) {
                            e.printStackTrace();
                            Log.d("error:", "URISyntaxException");
                            bitmap14 = Utils.scaleBitmap(bitmap14, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        }
                        bitmap14.compress(Bitmap.CompressFormat.JPEG, 90, out14);
                        Picasso.get().load(fileImage1).resize(110,110).memoryPolicy(MemoryPolicy.NO_CACHE).
                                centerCrop().into(binding.invoiceSRCIV);
                        System.out.println("Image is browsed from gallary");
                        JSONObject jsonObject = (JSONObject) DataSync.encodedMethod3(ImagePath1);
                        try {
                            fileName3 = jsonObject.getString("filename");
                            encodedString3 = jsonObject.getString("encodedString");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        imageclick2 = true;
                    } catch (FileNotFoundException e1) {
                        // TODO Auto-generated catch block
                        Toast.makeText(getApplicationContext(),
                                        "Please take Pic in landscape mode", Toast.LENGTH_SHORT)
                                .show();
                    }
                } else {
                    Toast.makeText(this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                }
                break;

            case 6:
                try {
                    String path1 = ImagePath1;
                    fileImage1 = new File(path1);
                    Log.d("TAG", "onActivityResultIP1: " + ImagePath1);
                    Log.d("TAG", "onActivityResultP1: " + path1);
                    scanFile(path1);
                    Bitmap bitmap;
                    BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
                    bitmap = BitmapFactory.decodeFile(fileImage1.getAbsolutePath(),
                            bitmapOptions);
                    Log.d("TAG", "onActivityResultBi: " + bitmap);
                    FileOutputStream out = null;
                    try {
                        out = new FileOutputStream(path1);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }
                    bitmap = ImageHelper.compressImage(bitmap, bitmapOptions, path1);
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out);
                    BitmapFactory.Options bitmapOptions111 = new BitmapFactory.Options();
                    Bitmap bitmap111;
                    bitmap111 = BitmapFactory.decodeFile(fileImage1.getAbsolutePath(), bitmapOptions111);
                    Log.d("TAG", "ResultSignImgPath: +" + fileImage1.getAbsolutePath());
                    bitmap111 = Shrinkmethod(fileImage1.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    bitmap111.compress(Bitmap.CompressFormat.PNG, 90, stream);
                    byte[] byte_arr = stream.toByteArray();
                    // Encode Image to String
                    encodedString3 = Base64.encodeToString(byte_arr, 0);
                    Log.d("TAG", "onActEncodedStr1 " + encodedString3);
                    String[] fileNameSegments = fileImage1.getAbsolutePath().split("/");
                    Log.d("ImageUplaodInstall", "path:" + fileImage1.getAbsolutePath());
                    fileName3 = fileImage1.getAbsolutePath().substring(fileImage1.getAbsolutePath().lastIndexOf("/") + 1);
                    Log.d("TAG", "onActFileName1: " + fileName3);
                    Picasso.get().load(fileImage1).resize(110,110).memoryPolicy(MemoryPolicy.NO_CACHE).
                            centerCrop().into(binding.invoiceSRCIV);
                    imageclick2 = true;

                } catch (OutOfMemoryError e) {
                    Toast.makeText(getApplicationContext(), "OutOfMemoryError",
                            Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                } catch (Exception e) {
                    Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode",
                            Toast.LENGTH_SHORT).show();

                }
                break;
        }
    }




    public void postData(String map) {

        RequestQueue requestQueue = Volley.newRequestQueue(this);

        if (NetUtils.checkConnection(this)) {
            pDialog.show();

            StringRequest request = new StringRequest(Request.Method.POST,SharedPere.Companion.getBaseUrl()+WebApi.Save_Serial_Validate_data, response -> {

                pDialog.dismiss();

                try {
                    JSONArray jsonArray1 = new JSONArray(response);
                    for (int i = 0; i < jsonArray1.length(); i++) {
                        JSONObject jsonObject = jsonArray1.getJSONObject(i);
                        String status = jsonObject.getString("status")==null?"":jsonObject.getString("status");
                        if (status.equalsIgnoreCase("Details Updated")) {

                            if (repair_status.equals("3")) {
                                Intent intent = new Intent(ValidateInstallationRequest.this, MainActivity.class);//PNAActivity
                                startActivity(intent);
//                                onBackPressed();
                                finish();
                            }else if(repair_status.equals("BTR")){
                                Intent intent = new Intent(ValidateInstallationRequest.this, BatteryRepairEdit.class);//PNAActivity
                                intent.putExtra("id", getIntent().getStringExtra("job"));
                                setResult(1001, intent);
                                finish();
                            } else {
                                setResultBackIntent();
                            }
                            Toast.makeText(ValidateInstallationRequest.this, status, Toast.LENGTH_SHORT).show();
                        }
                        else {

                            binding.saveBtn.setClickable(true);
                            binding.saveBtn.setVisibility(VISIBLE);
                            Toast.makeText(ValidateInstallationRequest.this, status, Toast.LENGTH_SHORT).show();
                        }
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    pDialog.dismiss();
                    binding.saveBtn.setClickable(true);
                    binding.saveBtn.setVisibility(VISIBLE);
                    Toast.makeText(ValidateInstallationRequest.this, "Contact to Admin: Response hint: "+e.getMessage(),Toast.LENGTH_SHORT).show();
                   // Toast.makeText(ComplaintSNValidateActivity.this, "Something went wrong: "+e.getMessage(), Toast.LENGTH_SHORT).show();
                  //  Intent intent = new Intent(ComplaintSNValidateActivity.this, Pending.class);
                   // startActivity(intent);
                  //  finish();

                }

            },error -> {
                pDialog.dismiss();
                binding.saveBtn.setClickable(true);
                binding.saveBtn.setVisibility(VISIBLE);
                if(error==null){
                    Toast.makeText(ValidateInstallationRequest.this, "Something went wrong; Contact to Admin",Toast.LENGTH_SHORT).show();
                }else if(error.toString().equalsIgnoreCase("com.android.volley.ServerError")){
                    Toast.makeText(ValidateInstallationRequest.this, "Timeout; Please try Again...",Toast.LENGTH_SHORT).show();
                }else{
                    Toast.makeText(ValidateInstallationRequest.this, "Contact to Admin: Request hint: "+error.getMessage(),Toast.LENGTH_SHORT).show();
                }
            }) {
                @Override
                protected Map<String, String> getParams() {
                    HashMap<String, String> map1 = new HashMap<>();
                    map1.put("usersJSON", map);
                    return map1;
                }
            };
            request.setRetryPolicy(new DefaultRetryPolicy(
                    (1000 * 60) * 5,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(request);
            requestQueue.getCache().clear();
        } else {
            Toast.makeText(this, "Please Connect to internet", Toast.LENGTH_SHORT).show();
        }
    }



    @Override
    public void onClickScan() {
        scanBarcode();
    }

    @Override
    public void setSerialNumberImgMandatory(boolean isMandatory) {
        this.imageclick = isMandatory;
    }

    private String sr_prd_reg_type="";

    private String isValidSr = "";
    private String finalDate = "";
    private String wtyEndDate = "";
    private String finalDateWithGrace = "";
    private String GP = "";

    private boolean validated= false;


    private boolean NotFromAISource() {
        return !calulation_source.equalsIgnoreCase("A") &&  !calulation_source.equalsIgnoreCase("I");
    }


    private void enableEngToEditDetails(boolean b) {
        if(b){
            binding.alert.setEnabled(true);
            binding.dopTextView.setEnabled(true);

            /*Name, Address, city and pincode*/
        }else{
            binding.alert.setEnabled(false);
            binding.dopTextView.setEnabled(false);
        }
    }

    private void agingCalculation() {
        /*90 days logic */
        if(!primary_sale_date.isEmpty() &&
                !complaintMasterModel.getOpen_date().isEmpty() &&
                !complaintMasterModel.getOpen_date().equalsIgnoreCase("0000-00-00")
                && !primary_sale_date.equalsIgnoreCase("0000-00-00") ){

            String newDop = calculateUnderAging(primary_sale_date,complaintMasterModel.getOpen_date());
            if(newDop!=null){
                binding.dopTextView.setText(newDop);
            }

        }

    }

    @Override
    public void onReturnValue(ContentValues contentValues, String serial) {

        mContentValues = contentValues;
        if (contentValues != null) {



            serial_no = contentValues.getAsString("serial_no");
            sr_prd_reg_type = contentValues.getAsString("sr_prd_reg_type");
            warranty_status = contentValues.getAsString("warranty_status");
            model_id = contentValues.getAsString("model_id");
            product = contentValues.getAsString("product");
            model = contentValues.getAsString("model");
            type = contentValues.getAsString("type");
            product_name = contentValues.getAsString("product_name");
            calulation_source = contentValues.getAsString("calulation_source");
            srSoldUnsold  = contentValues.getAsString("sr_sold_unsold");


            String is_valid_sr = contentValues.getAsString("is_valid_sr");

            String final_date_with_grace = contentValues.getAsString("final_date_with_grace");
            String warant_end_date = contentValues.getAsString("warant_end_date");
            String final_date = contentValues.getAsString("final_date");
            String gp = contentValues.getAsString("gp");

            complaintMasterModel.setSold_unsold(srSoldUnsold);
            complaintMasterModel.setProd_mobile_validate(contentValues.getAsString("prod_mobile_validate"));
            complaintMasterModel.setProd_cust_mobile(contentValues.getAsString("prod_cust_mobile"));
            complaintMasterModel.setSr_appr_by(contentValues.getAsString("sr_appr_by"));

            validated = !complaintMasterModel.getProd_mobile_validate().equalsIgnoreCase("Y");
            binding.typeOfDop.setText(complaintMasterModel.getSr_appr_by());
            binding.serialNo.setText(serial_no);
            binding.productName.setText(product_name);
            binding.modelName.setText(model);

            if (!contentValues.getAsString("dop").equalsIgnoreCase("0000-00-00") || !contentValues.getAsString("dop").equalsIgnoreCase("") || (contentValues.getAsString("is_valid_ser").equalsIgnoreCase("P") && !contentValues.getAsString("dop").equalsIgnoreCase("0000-00-00") || !contentValues.getAsString("dop").equalsIgnoreCase(""))) {
                if (!contentValues.getAsString("dop").equalsIgnoreCase("null")) {
                    binding.dopTextView.setText(contentValues.getAsString("dop"));
                }
            }
            if (contentValues.getAsString("is_valid_sr").equalsIgnoreCase("P") || binding.dopTextView.getText().equals("0000-00-00")) {
                Dop();
            }


            if(!this.serial_no.equalsIgnoreCase(serial_no)){

                this.serial_no=serial_no;
                primary_sale_date = contentValues.getAsString("primary_sale_date");
                manufacturing_date = contentValues.getAsString("mfd");
                Dop();
            }


            if (serial!= null && !serial.isEmpty()) {

                if (is_valid_sr.equalsIgnoreCase("")) {

                    //  setValideDopDetails(dopMasterModel.getComplaintMasterModel());

                    warranty_status = complaintMasterModel.getWarranty_status();
                    model_id = complaintMasterModel.getModelid();
                    product = complaintMasterModel.getProduct_id();
                    model = complaintMasterModel.getModel();
                    product_name = complaintMasterModel.getStatus_name();

                }

                isValidSr = is_valid_sr;
                finalDate = final_date;
                finalDateWithGrace =final_date_with_grace;
                wtyEndDate =warant_end_date;
                GP = gp;

            }

            validateDopFromPaperlessWty();


            /*OTP validation*/
            if(complaintMasterModel.getProd_mobile_validate().equalsIgnoreCase("Y")){
                Toast.makeText(this, "Please validate mobile number is not matched", Toast.LENGTH_SHORT).show();
            }


            /* API Change Sold_unsold_process*/


            if(NotFromAISource()){
                binding.productSoldUnsold.setSelection(1);
                binding.productSoldUnsold.setEnabled(false);
            }



            soldUnsoldProcess();


            /* End API Change Sold_unsold_process*/


            myAlert.dismiss();
        }
    }


    private void soldUnsoldProcess() {
        if(repeateComplaint()){

            // checkMobileNumber();

            enableEngToEditDetails(false);
            soldUnsoldSpOnlySold(true);

        }
        else{

            //agingCalculation();
            enableEngToEditDetails(true);

        }
    }

    private void soldUnsoldSpOnlySold(boolean b) {
        if(b){
            binding.productSoldUnsold.setSelection(1);
            binding.productSoldUnsold.setEnabled(false);
        }else{
            binding.productSoldUnsold.setEnabled(true);
        }

    }

    private boolean repeateComplaint() {
        return complaintMasterModel.getSold_unsold().equalsIgnoreCase("Sold");
    }


    private void ValidateSNoWithZ(SNoWithZValidationModel sNoWithZValidationModel) {
        if(sNoWithZValidationModel!=null && sNoWithZValidationModel.getAllowed_serial_flag().equalsIgnoreCase("Y")){
            viewModel.getSerialMappedImages(serial_no);
        }else{
            enableImage(true);
        }
    }
    private void parseValidateSerialImagesModel(ValidateSerialImagesModel validateSerialImagesModel) {

        if(validateSerialImagesModel!=null){

            if(allImgNotEmpty(validateSerialImagesModel)){

                // Toast.makeText(SerialValidationActivity.this, "valid", Toast.LENGTH_SHORT).show();

                enableImage(false);

                setImage(validateSerialImagesModel.getInvoice_img(),binding.invoiceSRCIV);
                setImage(validateSerialImagesModel.getProduct_img(),binding.productSRCIV);
                setImage(validateSerialImagesModel.getSerial_img(),binding.serialNumberSRCIV);


                autofillProductImgPath= validateSerialImagesModel.getProduct_img();
                autofillSerialImgPath= validateSerialImagesModel.getSerial_img();
                autofillInvoiceImgPath= validateSerialImagesModel.getInvoice_img();


            }
            else{
                //  Toast.makeText(SerialValidationActivity.this, "invalid", Toast.LENGTH_SHORT).show();
              /*  if(!validateSerialImagesModel.getInvoice_img().isEmpty()){
                    setImage(validateSerialImagesModel.getInvoice_img(),binding.invoiceSRCIV);
                    binding.invoiceClickIV.setEnabled(false);
                    binding.invoiceGL.setEnabled(false);
                    autofillInvoiceImgPath=validateSerialImagesModel.getInvoice_img();
                }

                if(!validateSerialImagesModel.getProduct_img().isEmpty()){
                    setImage(validateSerialImagesModel.getProduct_img(),binding.productSRCIV);
                    binding.productClickIV.setEnabled(false);
                    binding.productGL.setEnabled(false);
                    autofillProductImgPath=validateSerialImagesModel.getProduct_img();
                }

                if(!validateSerialImagesModel.getSerial_img().isEmpty()){
                    setImage(validateSerialImagesModel.getSerial_img(),binding.serialNumberSRCIV);
                    binding.serialNumberClickIV.setEnabled(false);
                    binding.imageViewSerialGL.setEnabled(false);
                    autofillSerialImgPath=validateSerialImagesModel.getSerial_img();
                }

                binding.dopTextView.setEnabled(true);
                binding.dopTextView.setBackground(getResources().getDrawable(R.drawable.cardview_bg,null));
*/

                enableImage(true);
            }

        }
        else{
            //Toast.makeText(SerialValidationActivity.this, "invalid", Toast.LENGTH_SHORT).show();
            if(!binding.dopTextView.isEnabled()){
                enableImage(true);
            }

        }

    }
    private void enableImage(boolean b) {
        if(b){

            binding.serialNumberClickIV.setEnabled(true);
            binding.imageViewSerialGL.setEnabled(true);

            binding.productClickIV.setEnabled(true);
            binding.productGL.setEnabled(true);

            binding.invoiceClickIV.setEnabled(true);
            binding.invoiceGL.setEnabled(true);

            binding.dopTextView.setEnabled(true);
            binding.dopTextView.setBackground(getResources().getDrawable(R.drawable.cardview_bg,null));

            binding.serialNumberSRCIV.setImageBitmap(null);
            binding.invoiceSRCIV.setImageBitmap(null);
            binding.productSRCIV.setImageBitmap(null);

            autofillProductImgPath= "";
            autofillSerialImgPath= "";
            autofillInvoiceImgPath= "";

        }
        else{

            binding.serialNumberClickIV.setEnabled(false);
            binding.imageViewSerialGL.setEnabled(false);

            binding.productClickIV.setEnabled(false);
            binding.productGL.setEnabled(false);

            binding.invoiceClickIV.setEnabled(false);
            binding.invoiceGL.setEnabled(false);

            binding.dopTextView.setEnabled(false);
            binding.dopTextView.setBackground(getResources().getDrawable(R.drawable.cardview_bg_grey,null));

        }
    }

    String autofillProductImgPath="", autofillSerialImgPath="", autofillInvoiceImgPath="";

    private void setImage(String image, ImageView container) {
        Picasso.get()
                .load("https://microtek.cancrm.in/" + image)
                .into(container);
    }

    private boolean allImgNotEmpty(ValidateSerialImagesModel validateSerialImagesModel) {
        return !validateSerialImagesModel.getInvoice_img().isEmpty() ||
                !validateSerialImagesModel.getProduct_img().isEmpty() ||
                !validateSerialImagesModel.getSerial_img().isEmpty();
    }

    private void validateDopFromPaperlessWty() {

        sr_prd_reg_type = complaintMasterModel.getSr_prd_reg_type();

        if(sr_prd_reg_type.equalsIgnoreCase(getResources().getString(R.string.PapperlessWarrantyApproval))){
            binding.saveBtn.setText("Update Img");
            binding.imgLayout.setVisibility(GONE);
            binding.alert.setVisibility(GONE);
            binding.dopTextView.setEnabled(false);
            binding.dopTextView.setBackground(getResources().getDrawable(R.drawable.cardview_bg_grey,null));
        }
        else{
            binding.saveBtn.setText("Save");
            if(binding.imgLayout.getVisibility()==GONE){
                binding.imgLayout.setVisibility(VISIBLE);
            }
            binding.alert.setVisibility(VISIBLE);

            if(serial_no.startsWith("Z")){
                viewModel.serialNoStartWithZValidation(serial_no);
            }else{
                viewModel.getSerialMappedImages(serial_no);
            }
        }


    }

    private void scanBarcode() {

        IntentIntegrator intentIntegrator = new IntentIntegrator(this);
        intentIntegrator.setPrompt("");
        intentIntegrator.setCameraId(0);
        intentIntegrator.setBeepEnabled(true);
        intentIntegrator.setCaptureActivity(BarcodePortrait.class);
        intentIntegrator.initiateScan(IntentIntegrator.ALL_CODE_TYPES);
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

    private String srSoldUnsold= "";

    private void parseJobDetail(JSONArray jsonArray) {

        Log.d("TAG", "parseJobDetailL: " + jsonArray);

        if (jsonArray.length() > 0) {
            for (int i = 0; i < jsonArray.length(); i++) {
                try {
                    JSONObject obj = (JSONObject) jsonArray.get(i);
                    complaintMasterModel = new ComplaintMasterModel();
                    try {
                        complaintMasterModel.setSr_img_flag(obj.has("sr_img_flag") ? obj.getString("sr_img_flag") : "FALSE");
                        complaintMasterModel.setPrd_img_flag(obj.has("prd_img_flag") ? obj.getString("prd_img_flag") : "FALSE");
                        complaintMasterModel.setInv_img_flag(obj.has("inv_img_flag") ? obj.getString("inv_img_flag") : "FALSE");
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    complaintMasterModel.setGst_no(obj.has("gst_no") ? obj.getString("gst_no") : "");
                    complaintMasterModel.setDop(obj.getString("dop"));
                    complaintMasterModel.setCust_id(obj.getString("cust_id"));
                    complaintMasterModel.setJob_no(obj.getString("job_no"));
                    complaintMasterModel.setOpen_date(obj.getString("open_date"));
                    complaintMasterModel.setSerial_no(obj.getString("serial_no"));
                    complaintMasterModel.setAmc_expiry_date(obj.getString("amc_expiry_date"));
                    complaintMasterModel.setAmcid(obj.getString("amcid"));
                    complaintMasterModel.setProblem_detail(obj.getString("problem_detail"));
                    complaintMasterModel.setWarranty_status(obj.getString("warranty_status"));
                    complaintMasterModel.setModel(obj.getString("model"));
                    complaintMasterModel.setProduct_id(obj.getString("product_id"));
                    complaintMasterModel.setStatus(obj.getString("repair_status"));
                    complaintMasterModel.setScm(obj.getString("scm"));
                    complaintMasterModel.setUnhapppy_code(obj.getString("unhapppy_code"));
                    complaintMasterModel.setComplaint_remark(obj.getString("complaint_remark"));
                    complaintMasterModel.setModelid(obj.getString("modelid"));
                    complaintMasterModel.setName(obj.getString("name"));
                    complaintMasterModel.setContact_no(obj.getString("contact_no"));
                    complaintMasterModel.setAlternate_contact(obj.getString("alternate_contact"));
                    complaintMasterModel.setResidence_number(obj.getString("residence_number"));
                    complaintMasterModel.setAddress1(obj.getString("address1"));
                    complaintMasterModel.setCity(obj.getString("city"));
                    complaintMasterModel.setState(obj.getString("state"));
                    complaintMasterModel.setPincode(obj.getString("pincode"));
                    complaintMasterModel.setFrt_flag(obj.has("frt_flag") ? obj.getString("frt_flag") : "");
                    complaintMasterModel.setOpen_date(obj.has("open_date") ? obj.getString("open_date") : "");
                    complaintMasterModel.setSr_prd_reg_type(obj.has("sr_prd_reg_type") ? obj.getString("sr_prd_reg_type") : "");

                    complaintMasterModel.setProd_mobile_validate(obj.has("prod_mobile_validate") ? obj.getString("prod_mobile_validate") : "");
                    complaintMasterModel.setProd_cust_mobile(obj.has("prod_cust_mobile") ? obj.getString("prod_cust_mobile") : "");
                    complaintMasterModel.setSr_appr_by(obj.has("sr_appr_by") ? obj.getString("sr_appr_by") : "");
                    complaintMasterModel.setSold_unsold(obj.has("sold_unsold") ? obj.getString("sold_unsold") : "");
                    srSoldUnsold =  complaintMasterModel.getSold_unsold();

                    soldUnsoldProcess();

                    binding.typeOfDop.setText(complaintMasterModel.getSr_appr_by());

                    if(complaintMasterModel.getSr_appr_by().equalsIgnoreCase(getResources().getString(R.string.PapperlessWarrantyApproval))){
                        binding.paperlessWty.setText("YES");
                    }
                    else{
                        binding.paperlessWty.setText("NO");
                    }

                    /*Call Done Visiable */
                    if(complaintMasterModel.getFrt_flag().equalsIgnoreCase("Y")){
                        binding.PHONESave.setVisibility(GONE);
                    }else{
                        binding.PHONESave.setVisibility(VISIBLE);
                    }



                    binding.dopTextView.setText(complaintMasterModel.getDop());
                    binding.existDop.setText(complaintMasterModel.getDop());
                    binding.warrantyStatus.setText(complaintMasterModel.getWarranty_status());
                    binding.serialNo.setText(complaintMasterModel.getSerial_no());
                    binding.complaintNo.setText(complaintMasterModel.getJob_no());
                    binding.existSerialNo.setText(complaintMasterModel.getSerial_no());
                    binding.productName.setText(obj.has("product_name") ? obj.getString("product_name") : "");
                    binding.modelName.setText(complaintMasterModel.getModel());
                    binding.customerName.setText(complaintMasterModel.getName());
                    binding.PHONE1.setText(complaintMasterModel.getContact_no());
                    binding.address1.setText(complaintMasterModel.getAddress1());
                    binding.PHONE1.setOnClickListener(v -> {
                        DialerHelper.open(ValidateInstallationRequest.this, "" + binding.PHONE1.getText().toString());
                    });

                    validateDopFromPaperlessWty();

                }
                catch (JSONException e) {
                    Log.d("TMic","Exception: "+e.getMessage());
                }
            }
        }
    }

    private void Dop() {
        binding.dopTextView.setOnClickListener(view -> {

            final Calendar c = Calendar.getInstance();
            mYear = c.get(Calendar.YEAR);
            mMonth = c.get(Calendar.MONTH);
            mDay = c.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    (view1, year, monthOfYear, dayOfMonth) -> {
                        String month = "" + (monthOfYear + 1);
                        String day = "" + dayOfMonth;
                        if ((monthOfYear + 1) < 10) {
                            month = "0" + month;
                        }
                        if (dayOfMonth < 10) {
                            day = "0" + day;
                        }
                        binding.dopTextView.setText(year + "-" + month + "-" + day);

                    }, mYear, mMonth, mDay);


            // Set Min Date based on primary_sale_date or manufacturing_date
            if (!primary_sale_date.isEmpty() && !primary_sale_date.equalsIgnoreCase("0000-00-00")) {
                setMinDate(datePickerDialog, primary_sale_date);
            } else if (!manufacturing_date.isEmpty() && !manufacturing_date.equalsIgnoreCase("0000-00-00")) {
                setMinDate(datePickerDialog, manufacturing_date);
            }

            if (complaintMasterModel.getOpen_date() != null && !complaintMasterModel.getOpen_date().isEmpty() && !complaintMasterModel.getOpen_date().equalsIgnoreCase("0000-00-00")) {
                setMaxDates(datePickerDialog, complaintMasterModel.getOpen_date());
            }else {
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
            }

            datePickerDialog.show();
        });
    }

    private void setMaxDates(DatePickerDialog dialog, String registrationDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date regDate = sdf.parse(registrationDate);

            long today = System.currentTimeMillis();

            if (regDate != null) {
                long regMillis = regDate.getTime();
                long maxDate = Math.min(regMillis, today);
                dialog.getDatePicker().setMaxDate(maxDate);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private void setMinDate(DatePickerDialog datePickerDialog, String min_date) {
        SimpleDateFormat dateFormat;
        Date date;
        long md;
        Calendar calendar = Calendar.getInstance();
        try {

            dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            date = dateFormat.parse(min_date);
            calendar.setTime(date);
           // calendar.add(Calendar.DAY_OF_MONTH, 1); // Add 1 day
            md = calendar.getTimeInMillis();
            datePickerDialog.getDatePicker().setMinDate(md);
            datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());

        } catch (ParseException e) {
            e.printStackTrace();
        }

    }
    public void LastCall(View view) {
        binding.PHONESave.setBackground(getResources().getDrawable(R.drawable.button_color_bg));
        pDialog = new ProgressDialog(this);
        pDialog.setMessage("Please wait...");
        pDialog.setCancelable(false);
        pDialog.setIndeterminate(false);
        pDialog.show();
        try {
            StringBuffer sb = new StringBuffer();
            Cursor cur = ValidateInstallationRequest.this.getContentResolver().query(CallLog.Calls.CONTENT_URI, null, null, null, CallLog.Calls.DATE + " DESC");


            int number = cur.getColumnIndex(CallLog.Calls.NUMBER);
            int duration = cur.getColumnIndex(CallLog.Calls.DURATION);
            int calltype = cur.getColumnIndex(CallLog.Calls.TYPE);
            int a = cur.getColumnIndex(CallLog.Calls.DATE);
            //sb.append ("Call Details : \n");
            while (cur.moveToNext()) {
                String phNumber = cur.getString(number);
                String Type = cur.getString(calltype);
                String callDate = cur.getString(a);
                SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String dateString = formatter.format(new Date(Long
                        .parseLong(callDate)));
                SimpleDateFormat formatter1 = new SimpleDateFormat("HH:mm:ss");
                String time = formatter1.format(new Date(Long
                        .parseLong(callDate)));
                SimpleDateFormat formatter2 = new SimpleDateFormat("yyyy-MM-dd");
                String date = formatter2.format(new Date(Long
                        .parseLong(callDate)));
                String curentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

                try {
                    if (phNumber.length() == 13) {
                        phNumber = phNumber.substring(3);
                    }
                    String num = binding.PHONE1.getText().toString();
                    if (num.length() == 13) {
                        num = num.substring(3);
                    }
                    if (Type.equals("2") && phNumber.equals(num) && date.equals(curentDate)) {
                        String callDuration = secondsToTimeString(Long.parseLong(cur.getString(duration)));
                        sb.append(phNumber + "," + Type + "," + dateString + "," + callDuration);
                        JSONObject jsonObject = new JSONObject();
                        String callDuration1 = PendingEdit.call_jobno == null ? BatteryRepairEdit.call_jobno : PendingEdit.call_jobno;
                        if (!callDuration.equals("0000-00-00")) {
                            jsonObject.put("call_duration", callDuration1);
                            jsonObject.put("start_time", CallDurationReceiver.start_time);
                            jsonObject.put("end_time", CallDurationReceiver.end_time);
                            jsonObject.put("job_no", job1);
                            jsonObject.put("eng_id", sharedPrefs.getEngId());
                            jsonObject.put("call_time", time);
                            jsonObject.put("call_date", date);
                            postCallData(ValidateInstallationRequest.this, jsonObject);
                        }
                        break;
                    } else {
                        String callDuration = secondsToTimeString(Long.parseLong(cur.getString(duration)));
                        sb.append(phNumber + "," + Type + "," + dateString + "," + callDuration);

                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
            if (pDialog.isShowing()) {
                pDialog.dismiss();
            }
            cur.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        //  return str;
    }


    public static String secondsToTimeString(long time) {
        int seconds = (int) (time % 60);
        int minutes = (int) ((time / 60) % 60);
        int hours = (int) ((time / 3600) % 24);
        String secondsTxt = (seconds < 10 ? "0" : "") + seconds;
        String minutesTxt = (minutes < 10 ? "0" : "") + minutes;
        String hoursTxt = (hours < 10 ? "0" : "") + hours;
        return new String(hoursTxt + ":" + minutesTxt + ":" + secondsTxt);
    }

    private void postCallData(Context context, JSONObject map) {
        pDialog.show();
        binding.PHONESave.setBackground(getResources().getDrawable(R.drawable.button_color_bg));
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        if (NetUtils.checkConnection(context)) {
            JSONArray jsonArray = new JSONArray();
            jsonArray.put(map);
            StringRequest request = new StringRequest(Request.Method.POST,SharedPere.Companion.getBaseUrl()+WebApi.calllog, response -> {
                Log.d("TAG", "onResponseUpdateR: " + response);

                if (response != null) {
                    try {
                        if (pDialog.isShowing()) {
                            pDialog.dismiss();
                        }
                        JSONArray jsonArray1 = new JSONArray(response);
                        for (int i = 0; i < jsonArray1.length(); i++) {
                            JSONObject jsonObject = jsonArray1.getJSONObject(i);
                            if (jsonObject.has("status")) {
                                String status = jsonObject.getString("status");
                                String msg = jsonObject.getString("msg");
                                if (status.equals("1")) {
                                    Toast.makeText(context, ""+msg, Toast.LENGTH_SHORT).show();
                                    binding.PHONESave.setBackground(getResources().getDrawable(R.drawable.cardview_bg));
                                } else {
                                    Toast.makeText(context, ""+msg, Toast.LENGTH_SHORT).show();
                                    binding.PHONESave.setBackground(getResources().getDrawable(R.drawable.cardview_bg));
                                }
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            }, error -> {
                if (pDialog.isShowing()) {
                    pDialog.dismiss();
                }
                Toast.makeText(context, " ", Toast.LENGTH_LONG).show();
            }) {
                @Override
                protected Map<String, String> getParams() {
                    HashMap<String, String> map = new HashMap<>();
                    map.put("callJSON", jsonArray.toString());
                    return map;
                }
            };
            request.setRetryPolicy(new DefaultRetryPolicy(
                    (1000 * 60) * 5,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(request);
            requestQueue.getCache().clear();

        } else {
            // Toast.makeText(PendingEdit.this, "Please Connect to internet", Toast.LENGTH_SHORT).show();
        }
    }

    private void setResultBackIntent() {
        if (job_type.equalsIgnoreCase("InallComm") || job_type.equalsIgnoreCase("Inall")) {

            Intent resultIntent = new Intent();
           // resultIntent.putExtra("result_data", "");
            setResult(RESULT_OK, resultIntent);
            finish();
        }
        else{
            Intent intent = new Intent(ValidateInstallationRequest.this, MainActivity.class);
            startActivity(intent);
            finish();
        }


    }

    @Override
    @NotNull
    public ValidateInstallationRequestVM getViewModel() {
        return new ViewModelProvider(this).get(ValidateInstallationRequestVM.class);
    }

    @Override
    @NotNull
    public ActivityInstallationSnValidateBinding getViewBinding() {
        return ActivityInstallationSnValidateBinding.inflate(getLayoutInflater());
    }
}