package com.csplmrepair.microtek.ui.utils.dopvalidation.complaint;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import static com.csplmrepair.microtek.ui.server.ServerNameKt.isVRLABuild;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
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
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.GstDTO;
import com.csplmrepair.microtek.data.model.GstInfoDTO;
import com.csplmrepair.microtek.data.model.PartnerLocationModel;
import com.csplmrepair.microtek.data.model.PartnerTypeModel;
import com.csplmrepair.microtek.data.model.RegisterUserModel;
import com.csplmrepair.microtek.data.model.SNoWithZValidationModel;
import com.csplmrepair.microtek.data.model.SaveReschedule;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.ui.base.GenericViewModelFactory;
import com.csplmrepair.microtek.data.imp.CommonRepositoryImp;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;
import com.csplmrepair.microtek.data.model.InstallationModel;
import com.csplmrepair.microtek.data.model.ValidateSerialImagesModel;
import com.csplmrepair.microtek.databinding.ActivityComplaintSnValidateBinding;
import com.csplmrepair.microtek.domain.usecase.SerialValidationUseCase;
import com.csplmrepair.microtek.ui.MainActivity;
import com.csplmrepair.microtek.ui.service.complaints.pending.batteryRepair.BatteryRepairEdit;
import com.csplmrepair.microtek.ui.service.complaints.pending.inverter.PendingEdit;
import com.csplmrepair.microtek.ui.utils.BarcodePortrait;
import com.csplmrepair.microtek.ui.utils.CallDurationReceiver;
import com.csplmrepair.microtek.ui.utils.Constant;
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
import com.csplmrepair.microtek.ui.utils.editviews.CusDetailsFromMobileAlert;
import com.csplmrepair.microtek.ui.utils.editviews.CusDetailsUpdated;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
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
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


public class SerialValidationActivity extends BaseActivity<ActivityComplaintSnValidateBinding, SerialValidationVM> implements NewSyncCallback, MyAlert2.MyAlertListener,   CusDetailsFromMobileAlert.CustomerRegUpdateListener {
    ProgressDialog pDialog;
    private ActivityComplaintSnValidateBinding binding;
    MyAlert2 myAlert;
    private String job1 = "";
    ContentValues mContentValues;
    private int mYear, mMonth, mDay;
    private ComplaintMasterModel complaintMasterModel;
    private InstallationModel installationModel =null;

    public int RESULT_CODE = -1;
    String ImagePath1;
    boolean imageclick = false, imageclick1 = false, imageclick2 = false;
    File fileImage1;
    String fileName1 = "", encodedString = "", fileName2 = "", encodedString2 = "", fileName3 = "", encodedString3 = "";
    File folder;
    String PATH;
    Uri picUri1;
    SharedPrefs sharedPrefs;
    String[] perms = {"android.permission.CAMERA", "android.permission.WRITE_EXTERNAL_STORAGE"};
    int permsRequestCodeGALLERY1 = 301, permsRequestCodeGALLERY2 = 302, permsRequestCodeGALLERY3 = 303;
    int permsRequestCodeCAMERA1 = 201, permsRequestCodeCAMERA2 = 202, permsRequestCodeCAMERA3 = 203;
    boolean CAMERA;
    boolean WRITE_EXTERNAL_STORAGE;
    DataSync dataSyncService;
    private String type = "", product_name = "", model = "", product = "", warranty_status = "",newWsFromPLW = "", model_id = "",wed="";
    String repair_status = "";
    String latitude="",longitude="";

    private FusedLocationProviderClient fusedLocationProviderClient;

    private String serial_no="";
    private SerialValidationVM viewModel;
    private String manufacturing_date="",primary_sale_date="",secondary_sale_date="",tertiary_sale_date="",calulation_source="",origin="";


    private boolean customerDetailsUpdated= false;
    public ActivityResultLauncher<Intent> launcher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {

                        if (result.getResultCode() == RESULT_OK) {

                            Intent data = result.getData();

                            if (data != null) {

                                String name = data.getStringExtra("name");
                                String mobile = data.getStringExtra("mobile");
                                String address = data.getStringExtra("address");

                                cusDetailsUpdated = (CusDetailsUpdated) data.getSerializableExtra("cusDetailsUpdated");

                                complaintMasterModel.setName(name);
                                complaintMasterModel.setAddress1(address);
                                complaintMasterModel.setContact_no(mobile);

                                binding.customerName.setText(name);
                                binding.PHONE1.setText(mobile);
                                binding.address1.setText(address);

                                customerDetailsUpdated = true;

                                Constant.customerDetailsUpdated2 = true;

                            }
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = getBind();
        setStatusAndNavigation(getBind().main);

        setActionStatusBar();

        initComponent();
        initLauncher();
        initListener();
        initSpinner();
        initObserver();
        initDatasync();

    }


    private void initSpinner() {

        binding.plWtySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                String str = parent.getItemAtPosition(position)==null?"":parent.getItemAtPosition(position).toString();
                CustomerWantsPaperlessValidation(str);

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}

        });

        binding.docAvailSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String str = parent.getItemAtPosition(position)==null?"":parent.getItemAtPosition(position).toString();
                docAvailableValidation(str);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}

        });


        binding.compAttendSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                String compAttType = adapterView.getItemAtPosition(i)==null?"":adapterView.getItemAtPosition(i).toString();

                if(i!=0){

                    soldUnsoldSpOnlySold(repeateComplaint() || NotFromAISource() || compAttType.equalsIgnoreCase(getString(R.string.customer)));
                    customerDetailsVisiablity();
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
                            Toast.makeText(SerialValidationActivity.this, "CS Not Found: Validate Serial First", Toast.LENGTH_SHORT).show();
                        }else{
                            soldUnsoldProcess();
                        }
                    }
                    docVisibility();
                    customerDetailsVisiablity();

                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}

        });
    }

    public void updateCustomerDetails(String name, String mobile, String address){
        complaintMasterModel.setName(name);
        complaintMasterModel.setAddress1(address);
        complaintMasterModel.setModel(mobile);

        binding.PHONE1.setText(mobile);
        binding.customerName.setText(name);
        binding.address1.setText(address);

        Constant.customerDetailsUpdated2 = true;
    }

    CusDetailsUpdated cusDetailsUpdated = null;


    public void updateCustomerDetails2(CusDetailsUpdated cd){

        complaintMasterModel.setName(cd.getName());
        complaintMasterModel.setAddress1(cd.getAddress());
        complaintMasterModel.setContact_no(cd.getMobile());

        binding.PHONE1.setText(cd.getMobile());
        binding.customerName.setText(cd.getName());
        binding.address1.setText(cd.getAddress());

        cusDetailsUpdated = cd;
        customerDetailsUpdated = true;
        Constant.customerDetailsUpdated2 = true;
    }

    private void CustomerWantsPaperlessValidation(String str) {

        if(str!=null){

            if( str.equalsIgnoreCase("NO")){
                editDetails(false);
                binding.newWarrantyStatus.setText("OUT");

            }
            else{
                calculateWty(binding.dopTextView.getText().toString());
            }

            if(str.equalsIgnoreCase("YES")){

                updateDOPFeild(getDateAddDaysInDate());
                /*if(primary_sale_date!=null && !primary_sale_date.isEmpty() && !primary_sale_date.equalsIgnoreCase("0000-00-00")){
                    updateDOPFeild(getDateAddDaysInDate());
                }
                else{
                    binding.plWtySpinner.setSelection(0);
                    Toast.makeText(this, "Please verify primary date is incorrect", Toast.LENGTH_SHORT).show();
                }*/

                binding.invoiceLtyWithTitle.setVisibility(GONE);

            }else{
                binding.invoiceLtyWithTitle.setVisibility(GONE);
            }
        }

    }

    private String getDateAddDaysInDate() {

       /* LocalDate baseDate = null, newDate;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
           // baseDate = LocalDate.parse(binding.dopTextView.getText().toString());
            baseDate = LocalDate.parse(primary_sale_date);

            newDate = baseDate.plusDays(90);

            return  newDate.format(formatter);
        }*/


        return String.valueOf(getDOPCal());
    }

    private void docAvailableValidation(String str) {
        binding.plWtySpinner.setEnabled(true);

        if (str!=null){
            if(str.equalsIgnoreCase("NO")){
                enableDOP(false);
                srEditBtn(false);
                calculateWty(binding.dopTextView.getText().toString());
                binding.invoiceLtyWithTitle.setVisibility(GONE);
            }else{
                paperlessSpinnerVisibility(false);
                srEditBtn(true);
                enableDOP(true);
                binding.invoiceLtyWithTitle.setVisibility(VISIBLE);
            }
        }



    }


    private void paperlessSpinnerVisibility(boolean b) {
        if(b){
            if(binding.plWtyLty.getVisibility()!=VISIBLE){
                binding.plWtyLty.setVisibility(VISIBLE);
            }
        }
        else{

            binding.plWtySpinner.setSelection(0);
            binding.paperlessWtyStatusInvalidMsg.setVisibility(GONE);;
            binding.plWtyLty.setVisibility(GONE);

        }
    }



    private void docVisibility(){

        binding.msgInvaildSerial.setVisibility(GONE);

        binding.docAvailSp.setSelection(0);
        paperlessSpinnerVisibility(false);

        if(isDOCInvalidate() ){
            binding.docAvailLty.setVisibility(GONE);
        }
        else{

            if(!serialShouldBeValid){
                // Toast.makeText(this, "Invalid Serial:it should be from Source A or B", Toast.LENGTH_SHORT).show();
                binding.docAvailLty.setVisibility(GONE);
                binding.msgInvaildSerial.setVisibility(VISIBLE);
            }else{
                Toast.makeText(this, "Valid Serial...", Toast.LENGTH_SHORT).show();
                binding.docAvailLty.setVisibility(VISIBLE);
            }

        }
    }

    private void agingCalculation() {
        /*90 days logic */

        updateDOPFeild(String.valueOf(getDOPCal()));

       /* if(!primary_sale_date.isEmpty() && !primary_sale_date.equalsIgnoreCase("0000-00-00") ){

            String newDop = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                newDop = plusDaysToDate(primary_sale_date,90);
            }
            if(newDop!=null && !newDop.isEmpty()){
                updateDOPFeild(newDop);
            }

        }*/

    }



    private void customerDetailsVisiablity() {
        if(repeateComplaint() /*&& "Customer".equalsIgnoreCase(binding.compAttendSpinner.getSelectedItem().toString())*/){
            binding.resigterCustomerDetails.setVisibility(GONE);
        }
        else if(complaintMasterModel!=null){
            if(binding.compAttendSpinner.getSelectedItem()!=null && binding.compAttendSpinner.getSelectedItem().toString().equalsIgnoreCase("Customer") &&
                    complaintMasterModel.isAllow_customer_edit_pr().equalsIgnoreCase("Y")){
                binding.resigterCustomerDetails.setVisibility(VISIBLE);
                soldUnsoldSpOnlySold(true);
            }
            else if(!repeateComplaint() && binding.productSoldUnsold.getSelectedItem().toString().equalsIgnoreCase("Sold")){
                binding.resigterCustomerDetails.setVisibility(VISIBLE);
            }
            else{
                binding.resigterCustomerDetails.setVisibility(GONE);
                soldUnsoldSpOnlySold(false);
            }

        }
    }

    private boolean checkCustomerDetailFromMobFound() {
        return false;
    }

    private boolean customerMobile() {
        return true;
    }

    private void editDetails(boolean b) {

        if(b){
            enableDOP(true);
            srEditBtn(true);
        }
        else{

            enableDOP(false);
            srEditBtn(false);

        }

    }


    private void enableDOP(boolean b) {
        if(b){
            binding.dopTextView.setBackground(getResources().getDrawable(R.drawable.cardview_bg,null));
            binding.dopTextView.setEnabled(true);
        }
        else{

            binding.dopTextView.setEnabled(false);
            binding.dopTextView.setBackground(getResources().getDrawable(R.drawable.cardview_bg_grey,null));
        }
    }

    private final ArrayList<PartnerLocationModel> partnerLocationList =new ArrayList<PartnerLocationModel>();
    private void partnerLocationResponse(List<PartnerLocationModel> partnerLocationModelList) {


        partnerLocationList.clear();

        PartnerLocationModel model1=new PartnerLocationModel();
        model1.setCity_code("");
        model1.setCity("Please Select");
        partnerLocationList.add(0,model1);
        partnerLocationList.addAll(partnerLocationModelList);


        ArrayAdapter<PartnerLocationModel> stockEngArrayAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, partnerLocationList);
        stockEngArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.partnerLocationSpinner.setAdapter(stockEngArrayAdapter);


    }
    private void initObserver() {


        viewModel.checkPartnersMobileLiveData.observe(this, partnerDetailsModelList -> {

            saveBtnEnablePBGone(true);

            if(!partnerDetailsModelList.isEmpty()){

                RegisterUserModel model = partnerDetailsModelList.get(0);

                if(model!=null && "Customer".equalsIgnoreCase(model.getCustomerOrVendor())){
                    saveBtnEnablePBGone(false);
                    viewModel.saveImg(validSaveJson());
                }
                else if( model!=null && "Retailer".equalsIgnoreCase(model.getCustomerOrVendor())){

                    showResponse("Found Partner's Details ","You are entering partner's mobile number. Please enter customer mobile number to proceed.");

                }
                else{
                    showResponse("Update Customer Details ","Please Edit Customer Details ");
                }
            }else{
                showResponse("Update Customer Details ","Please Edit Customer Details ");
            }

        });

        viewModel.partnerLocationLiveData.observe(this, partnerLocationModelList -> {
            partnerLocationResponse(partnerLocationModelList);
        });


        viewModel.jobModelWiseWtyModel.observe(this, jobModelWiseWtyModel -> {

            newWsFromPLW ="";

            if(jobModelWiseWtyModel!=null){

                Toast.makeText(SerialValidationActivity.this, jobModelWiseWtyModel.getMsg(), Toast.LENGTH_SHORT).show();

                String status = jobModelWiseWtyModel.getStatus();

                if(status!=null && status.equalsIgnoreCase("1")){

                    if(binding.docAvailLty.getVisibility()==VISIBLE && binding.docAvailSp.getSelectedItem().toString().equalsIgnoreCase("NO")){
                        paperlessSpinnerVisibility(true);
                        binding.plWtySpinner.setEnabled(true);
                        binding.invoiceLtyWithTitle.setVisibility(GONE);

                        if(jobModelWiseWtyModel.getWarrantyStatus() != null && jobModelWiseWtyModel.getWarrantyStatus().equalsIgnoreCase("OUT")){
                            binding.paperlessWtyStatusInvalidMsg.setVisibility(VISIBLE);
                            binding.plWtySpinner.setSelection(2);
                            binding.plWtySpinner.setEnabled(false);
                        }

                        enableDOP(false);
                    }

                    updateDOPFeild(jobModelWiseWtyModel.getDop());
                    binding.newWarrantyStatus.setText(jobModelWiseWtyModel.getWarrantyStatus());
                    newWsFromPLW = jobModelWiseWtyModel.getWarrantyStatus();
                    wed = jobModelWiseWtyModel.getWed();



                }
                else{
                    Toast.makeText(this, "Please ignore this if not required", Toast.LENGTH_SHORT).show();
                    binding.newWarrantyStatus.setText("NA");
                }

            }


        });

        viewModel.serialDetailSave.observe(this, saveModel -> {
            if(saveModel!=null && !saveModel.isEmpty()){

                String status = saveModel.get(0).getStatus().toString();

                if (status!=null && status.equalsIgnoreCase("Details Updated")) {

                    if (repair_status.equals("3")) {
                        Intent intent = new Intent();//PNAActivity
                        intent.putExtra("id", getIntent().getStringExtra("id"));
                        setResult(Constant.DOPUpdatesCusDetais, intent);
                        finish();
                    }else if(repair_status.equals("BTR")){
                        Intent intent = new Intent(SerialValidationActivity.this, BatteryRepairEdit.class);
                        intent.putExtra("id", getIntent().getStringExtra("job"));
                        setResult(1001, intent);
                        finish();
                    }
                    else {
                        Intent intent = new Intent();;
                        intent.putExtra("id", getIntent().getStringExtra("id"));
                        setResult(Constant.DOPUpdatesCusDetais , intent);
                        finish();
                    }
                    Toast.makeText(SerialValidationActivity.this,status, Toast.LENGTH_SHORT).show();
                }
                else {
                    saveBtnEnablePBGone(true);
                }
            }

        });

        viewModel.serialImgUploadLiveData.observe(this, imgResponse -> {
            try{
                if(imgResponse!=null){
                    if(imgResponse.getFile1()!=null&& imgResponse.getFile2()!=null && imgResponse.getFile3()!=null && imgResponse.getFile4()!=null && imgResponse.getFile5()!=null){
                        if(imgResponse.getFile1().equalsIgnoreCase("0") &&
                                imgResponse.getFile2().equalsIgnoreCase("0") &&
                                imgResponse.getFile3().equalsIgnoreCase("0") &&
                                imgResponse.getFile4().equalsIgnoreCase("0") &&
                                imgResponse.getFile5().equalsIgnoreCase("0")

                        ){


                            String saveJson = validSave();

                            if(saveJson!=null){
                                Toast.makeText(SerialValidationActivity.this, "Image Uploaded Successfully", Toast.LENGTH_SHORT).show();
                                postData(saveJson); //@kajla_17Mar2026_uncomment
                            }else{
                                Toast.makeText(SerialValidationActivity.this, "Request is invalid, Please try again", Toast.LENGTH_SHORT).show();
                            }


                        }else{
                            Toast.makeText(SerialValidationActivity.this, "Image Uploading Failed Response is null", Toast.LENGTH_SHORT).show();
                            saveBtnEnablePBGone(true);
                        }
                    }else{
                        Toast.makeText(SerialValidationActivity.this, "Image Uploading Failed Response is empty", Toast.LENGTH_SHORT).show();
                        saveBtnEnablePBGone(true);
                    }

                }
            }
            catch (Exception e) {
                Toast.makeText(SerialValidationActivity.this, "Uploading Failed, Result is not confired", Toast.LENGTH_SHORT).show();
            }

        });

        viewModel.serialOtherImgUploadLiveData.observe(this, imgResponse -> {
            if(imgResponse!=null){
                if(imgResponse.getFile2()!=null && imgResponse.getFile3()!=null){
                    if(imgResponse.getFile2().equalsIgnoreCase("0") && imgResponse.getFile3().equalsIgnoreCase("0")){
                        Toast.makeText(SerialValidationActivity.this, "Paperless Image Uploaded Successfully", Toast.LENGTH_SHORT).show();
                        setResult(Constant.RETURN_PENDING_LIST, new Intent());
                        finish();
                    }else{
                        Toast.makeText(SerialValidationActivity.this, "Image Uploading Failed Response is null", Toast.LENGTH_SHORT).show();
                        saveBtnEnablePBGone(true);
                    }
                }else{
                    Toast.makeText(SerialValidationActivity.this, "Image Uploading Failed Response is empty", Toast.LENGTH_SHORT).show();
                    saveBtnEnablePBGone(true);
                }
            }
        });

        viewModel.validateSerialImagesLiveData.observe(this, this::parseValidateSerialImagesModel);

        viewModel.serialNoWithZModelViewModel.observe(this, this::ValidateSNoWithZ);

        viewModel.duplicationSerialNoLiveData().observe(this, duplicationSerialNoModel -> {
            if (duplicationSerialNoModel.getResult_code() == 1) {
                srEditBtn(true);
                binding.saveBtn.setVisibility(VISIBLE);
            } else {
                srEditBtn(false);
                binding.saveBtn.setVisibility(GONE);
                Toast.makeText(SerialValidationActivity.this,  duplicationSerialNoModel.getResult_msg(), Toast.LENGTH_SHORT).show();
            }
        });
        viewModel.getLoaderLiveData().observe(this,this::pdLoader);
        viewModel.getErrorLiveData().observe(this,this::toastMsg);
        viewModel.getMessageLiveData().observe(this, s -> {
            toastMsg(s);
            if(s.startsWith("JobModelWiseWtyStatus")){
                paperlessSpinnerVisibility(false);
            }
        });

        viewModel.serialValidationLiveData.observe(this, serialNoValidateModel -> {

            if (serialNoValidateModel != null) {

                calulation_source = serialNoValidateModel.getCalulationSource();

                origin = serialNoValidateModel.getOrigin();
                manufacturing_date = serialNoValidateModel.getMfd();
                primary_sale_date = serialNoValidateModel.getPrimarySaleDate();
                secondary_sale_date = serialNoValidateModel.getSecondarySaleDate();
                tertiary_sale_date = serialNoValidateModel.getTertiarySaleDate();

                if (!manufacturing_date.isEmpty() || !primary_sale_date.isEmpty()) { Dop(); }

                /*API Change Sold_unsold_process*/
                if(NotFromAISource()){
                    soldUnsoldSpOnlySold(true);
                }

                if(NotFromABSource()){
                    serialShouldBeValid = true;
                    docVisibility();
                }

            }
        });

        viewModel.checkVRLAProductLiveData.observe(this, saveRescheduleList -> {
            if (saveRescheduleList != null && !saveRescheduleList.isEmpty()) {
                SaveReschedule item = saveRescheduleList.get(0);
                if (item != null && item.getStatus() == 1) {
                    String msg = item.getMsg();
                    if (msg != null && !msg.isEmpty()) {
                        Toast.makeText(SerialValidationActivity.this, msg, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(SerialValidationActivity.this, "Converted to BRL successfully", Toast.LENGTH_SHORT).show();
                    }
                    setResult(Constant.RETURN_PENDING_LIST, new Intent());
                    finish();
                } else {
                    String msg = (item != null && item.getMsg() != null) ? item.getMsg() : "Product conversion failed";
                    Toast.makeText(SerialValidationActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(SerialValidationActivity.this, "Conversion failed: Response is empty", Toast.LENGTH_SHORT).show();
            }
        });

    }

    private boolean serialShouldBeValid = false;
    private void ValidateSNoWithZ(SNoWithZValidationModel sNoWithZValidationModel) {
        if(sNoWithZValidationModel!=null && sNoWithZValidationModel.getAllowed_serial_flag().equalsIgnoreCase("Y")){
            serialNumberAlreadyHaveImage();

        }else{
            enableImage(true);
        }
    }

    private void serialNumberAlreadyHaveImage() {
        if (NetUtils.checkConnection(this)) {
            viewModel.getSerialMappedImages(binding.serialNo.getText().toString());
        }else{
            setImage(null,binding.invoiceSRCIV);
            setImage(null,binding.productSRCIV);
            setImage(null,binding.serialNumberSRCIV);
        }
    }

    String autofillProductImgPath="", autofillSerialImgPath="", autofillInvoiceImgPath="";

    private void setImage(String image, ImageView container) {
        if(image==null){
            Glide.with(container.getContext())
                    .load(R.drawable.no_internets)
                    .placeholder(R.drawable.img_loding)
                    .error(R.drawable.img_loding_failed)
                    .into(container);
        }
        else{
            Picasso.get()
                    .load("https://microtek.cancrm.in/" + image)
                    /*.load("https://picsum.photos/4000/4000")*/
                    .placeholder(R.drawable.img_loding)
                    .error(R.drawable.img_loding_failed)
                    .into(container);
        }

    }

    private boolean allImgNotEmpty(ValidateSerialImagesModel validateSerialImagesModel) {
        return !validateSerialImagesModel.getInvoice_img().isEmpty() ||
                !validateSerialImagesModel.getProduct_img().isEmpty() ||
                !validateSerialImagesModel.getSerial_img().isEmpty();
    }


    private void parseValidateSerialImagesModel(ValidateSerialImagesModel validateSerialImagesModel) {

        if(validateSerialImagesModel!=null){

            if(allImgNotEmpty(validateSerialImagesModel)){

                enableImage(false);

                setImage(validateSerialImagesModel.getInvoice_img(),binding.invoiceSRCIV);
                setImage(validateSerialImagesModel.getProduct_img(),binding.productSRCIV);
                setImage(validateSerialImagesModel.getSerial_img(),binding.serialNumberSRCIV);

                autofillProductImgPath= validateSerialImagesModel.getProduct_img();
                autofillSerialImgPath= validateSerialImagesModel.getSerial_img();
                autofillInvoiceImgPath= validateSerialImagesModel.getInvoice_img();

            }
            else{

                enableImage(true);
            }

        }
        else{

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

            binding.serialNumberSRCIV.setImageBitmap(null);
            binding.invoiceSRCIV.setImageBitmap(null);
            binding.productSRCIV.setImageBitmap(null);

            autofillProductImgPath= "";
            autofillSerialImgPath= "";
            autofillInvoiceImgPath= "";

            editDetails(true);

        }
        else{

            binding.serialNumberClickIV.setEnabled(false);
            binding.imageViewSerialGL.setEnabled(false);

            binding.productClickIV.setEnabled(false);
            binding.productGL.setEnabled(false);

            binding.invoiceClickIV.setEnabled(false);
            binding.invoiceGL.setEnabled(false);

            editDetails(false);

        }
    }



    private void toastMsg(String s) {
        saveBtnEnablePBGone(true);
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    private void pdLoader(Boolean aBoolean) {
        if(aBoolean){
            pDialog.show();
        }else{
            pDialog.dismiss();
        }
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

        fusedLocationProviderClient.getLastLocation().addOnCompleteListener(task -> {
            Location location = task.getResult();
            if (location != null) {
                latitude = String.valueOf(location.getLatitude());
                longitude = String.valueOf(location.getLongitude());
            }
        });


        binding.serialNumberClickIV.setOnClickListener(view ->  {    currentImageType = ImageType.SERIAL;     openCamera(); } );
        binding.productClickIV.setOnClickListener(     view ->   {   currentImageType = ImageType.PRODUCT;    openCamera(); } );
        binding.invoiceClickIV.setOnClickListener(     view ->    {  currentImageType = ImageType.INVOICE;    openCamera(); } );


        binding.imageViewSerialGL.setOnClickListener(view ->  openGallery(ImageType.SERIAL)  );
        binding.productGL.setOnClickListener(view ->          openGallery(ImageType.PRODUCT) );
        binding.invoiceGL.setOnClickListener(view ->          openGallery(ImageType.INVOICE));


        binding.resigterCustomerDetails.setOnClickListener(view -> {

            Bundle bundle = new Bundle ();

            bundle.putString("doc_no",complaintMasterModel.getJob_no());
            bundle.putString("customer_id",complaintMasterModel.getCust_id());
            bundle.putString("type","JOB");
            bundle.putString("from","CustomerDetailsEdit");
            bundle.putString("eid",sharedPrefs.getEngId());

            bundle.putString("job",complaintMasterModel.getJob_no());
            bundle.putString("mob",complaintMasterModel.getContact_no());
            CusDetailsFromMobileAlert addressEditAlert1 = new CusDetailsFromMobileAlert();
            addressEditAlert1.setListener(this);
            addressEditAlert1.show(getFragmentManager(),"");
            addressEditAlert1.setArguments(bundle);

        });

        binding.alert.setOnClickListener(view -> {
            myAlert = new MyAlert2();
            myAlert.setListener(SerialValidationActivity.this);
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

            /*OTP validation*/
            if(complaintMasterModel.getProd_mobile_validate().equalsIgnoreCase("Y") && !validated){
                Toast.makeText(this, "Please validate mobile", Toast.LENGTH_SHORT).show();
            }else if(binding.docAvailLty.getVisibility()==VISIBLE && binding.docAvailSp.getSelectedItemPosition()==0){
                Toast.makeText(this, "Please select DOC Availability", Toast.LENGTH_SHORT).show();
            }else if(binding.plWtyLty.getVisibility()==VISIBLE && binding.plWtySpinner.getSelectedItemPosition()==0){
                Toast.makeText(this, "Please select Customer want paperless", Toast.LENGTH_SHORT).show();
            }/*else if(complaintMasterModel.isAllow_customer_edit_pr().equalsIgnoreCase("Y") && binding.compAttendSpinner.getSelectedItem().toString().equalsIgnoreCase("Customer") && !customerDetailsUpdated){
                Toast.makeText(this, "Please Edit Customer Details First ...", Toast.LENGTH_SHORT).show();
            }*/
            else{

                saveBtnEnablePBGone(false);


                if(isPaperlessWtyYES()){
                    if(validateSaveDataForJson()){
                        viewModel.saveOtherImgInPaperlessWty(paperlessWtySaveJson());
                    }
                    else{
                        saveBtnEnablePBGone(true);
                    }
                }
                else {
                    if (validateSaveDataForJson()) {
                        //  viewModel.saveImg(validSaveJson());

                        if(binding.resigterCustomerDetails.getVisibility()==VISIBLE){
                            viewModel.findCustomerDetail(complaintMasterModel.getContact_no());
                        }else{
                            viewModel.saveImg(validSaveJson());
                        }

                    } else {
                        saveBtnEnablePBGone(true);
                    }

                }
            }
        });


    }

    private boolean isLess32AndGeater12() {
        return Build.VERSION.SDK_INT == 32;
    }

    public void showResponse(String title,String msg) {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(msg)
                .setCancelable(false).setPositiveButton("OK", (dialog, id) -> dialog.cancel());
        AlertDialog alert = builder.create();
        // Setting the title manually
        alert.setTitle(title);
        alert.show();
    }

    private void initDatasync() {
        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.getJobDetails + job1, 0);
        viewModel.getDuplicationSerialNoModel(serial_no, job1);
        // viewModel.getModelValidation(serial_no);

    }

    private String VERSION_NAME ="";
    private void initComponent() {

        repair_status = getIntent().getStringExtra("status")==null?"":getIntent().getStringExtra("status");
        serial_no = getIntent().getStringExtra("serial_no")==null?"":getIntent().getStringExtra("serial_no");
        job1 = getIntent().getStringExtra("id")==null?"":getIntent().getStringExtra("id");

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
        binding.layoutToolbr.toolbarBack.setOnClickListener(view -> backPressA());
        sharedPrefs = new SharedPrefs(SerialValidationActivity.this);

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

        dataSyncService = new DataSync(SerialValidationActivity.this);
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

        try {
            VERSION_NAME = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            Log.d("TAGGGGGG","Catch Exception: "+e.getMessage());
        }


    }



    private void setActionStatusBar() {

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#173584"));

        binding.layoutToolbr.toolbarBack.setOnClickListener(view -> {
            backPressA();
        });

        binding.layoutToolbr.toolbarTitle.setText("Serial Number Validate");
    }

    @Override
    protected void onResume() {
        super.onResume();

    }

    @Override
    public boolean onSupportNavigateUp() {
        backPressA();
        return true;
    }

    private void backPressA() {

        if (Constant.customerDetailsUpdated2) {

            Intent intent = new Intent();
            intent.putExtra("n", complaintMasterModel.getName());
            intent.putExtra("a", complaintMasterModel.getAddress1());
            intent.putExtra("m", complaintMasterModel.getContact_no());
            intent.putExtra("cusDetailsUpdated", cusDetailsUpdated);

            setResult(Constant.DOPUpdatesCusDetais, intent);
        }

        finish();
    }

    @Override
    public void onBackPressed() {
        backPressA();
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
            Toast.makeText(getApplicationContext(), "File not created", Toast.LENGTH_SHORT).show();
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
                    scanFile(path1);

                    Bitmap bitmap;
                    BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
                    bitmap = BitmapFactory.decodeFile(fileImage1.getAbsolutePath(), bitmapOptions);

                    FileOutputStream out = null;
                    try {
                        out = new FileOutputStream(path1);
                    } catch (FileNotFoundException e) {
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }

                    bitmap = ImageHelper.compressImage(bitmap, bitmapOptions, path1);
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out);

                    BitmapFactory.Options bitmapOptions111 = new BitmapFactory.Options();
                    Bitmap bitmap111;
                    bitmap111 = BitmapFactory.decodeFile(fileImage1.getAbsolutePath(), bitmapOptions111);


                    bitmap111 = Shrinkmethod(fileImage1.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    bitmap111.compress(Bitmap.CompressFormat.PNG, 90, stream);
                    byte[] byte_arr = stream.toByteArray();

                    // Encode Image to String
                    encodedString = Base64.encodeToString(byte_arr, 0);


                    String[] fileNameSegments = fileImage1.getAbsolutePath().split("/");

                    fileName1 = fileImage1.getAbsolutePath().substring(fileImage1.getAbsolutePath().lastIndexOf("/") + 1);

                    Picasso.get().load(fileImage1).resize(110,110).memoryPolicy(MemoryPolicy.NO_CACHE).
                            centerCrop().into(binding.serialNumberSRCIV);

                    imageclick = true;

                } catch (OutOfMemoryError e) {
                    Toast.makeText(getApplicationContext(), "OutOfMemoryError", Toast.LENGTH_SHORT).show();

                } catch (Exception e) {
                    Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode", Toast.LENGTH_SHORT).show();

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
                    bitmap = BitmapFactory.decodeFile(fileImage1.getAbsolutePath(), bitmapOptions);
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
                    Log.d("TAG", "onActEncodedStr1 " + encodedString2);
                    String[] fileNameSegments = fileImage1.getAbsolutePath().split("/");
                    Log.d("ImageUplaodInstall", "path:" + fileImage1.getAbsolutePath());
                    fileName2 = fileImage1.getAbsolutePath().substring(fileImage1.getAbsolutePath().lastIndexOf("/") + 1);
                    Log.d("TAG", "onActFileName1: " + fileName1);
                    Picasso.get().load(fileImage1).resize(110,110).memoryPolicy(MemoryPolicy.NO_CACHE).
                            centerCrop().into(binding.productSRCIV);
                    imageclick1 = true;

                } catch (OutOfMemoryError e) {
                    Toast.makeText(getApplicationContext(), "OutOfMemoryError",
                            Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                } catch (Exception e) {
                    Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode",
                            Toast.LENGTH_SHORT).show();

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

                    if(response!=null)
                    {

                        JSONArray jsonArray1 = new JSONArray(response);

                        if(jsonArray1.length()>0){
                            for (int i = 0; i < jsonArray1.length(); i++)
                            {
                                JSONObject jsonObject = jsonArray1.getJSONObject(i);

                                String status = jsonObject.has("status") && !jsonObject.isNull("status")?jsonObject.getString("status"):"";

                                if (status.equalsIgnoreCase("Details Updated")) {

                                    if (repair_status.equals("3")) {
                                        Intent intent = new Intent();;//PNAActivity
                                        intent.putExtra("id", getIntent().getStringExtra("id"));
                                        setResult(Constant.DOPUpdatesCusDetais, intent);
                                        finish();
                                    }
                                    else if(repair_status.equals("BTR")){
                                        Intent intent = new Intent(SerialValidationActivity.this, BatteryRepairEdit.class);
                                        intent.putExtra("id", getIntent().getStringExtra("job"));
                                        setResult(1001, intent);
                                        finish();
                                    }
                                    else {
                                        Intent intent = new Intent();;
                                        intent.putExtra("id", getIntent().getStringExtra("id"));
                                        setResult(Constant.DOPUpdatesCusDetais , intent);
                                        finish();
                                    }

                                    Toast.makeText(SerialValidationActivity.this, status, Toast.LENGTH_SHORT).show();

                                }
                                else {

                                    binding.saveBtn.setClickable(true);
                                    binding.saveBtn.setVisibility(VISIBLE);
                                    Toast.makeText(SerialValidationActivity.this, status, Toast.LENGTH_SHORT).show();

                                }

                            }
                        }
                        else{
                            Toast.makeText(SerialValidationActivity.this, "Save Result is not confirmed, Please Contact to Admin ",Toast.LENGTH_SHORT).show();
                        }


                    }
                    else{
                        Toast.makeText(SerialValidationActivity.this, "Save Request is not confirmed, Please Contact to Admin ",Toast.LENGTH_SHORT).show();
                    }

                }
                catch (JSONException e) {
                    pDialog.dismiss();
                    binding.saveBtn.setClickable(true);
                    binding.saveBtn.setVisibility(VISIBLE);
                    Toast.makeText(SerialValidationActivity.this, "Contact to Admin: Response hint: "+e.getMessage(),Toast.LENGTH_SHORT).show();

                }

            },error -> {
                pDialog.dismiss();
                binding.saveBtn.setClickable(true);
                binding.saveBtn.setVisibility(VISIBLE);
                if(error==null){
                    Toast.makeText(SerialValidationActivity.this, "Something went wrong; Contact to Admin",Toast.LENGTH_SHORT).show();
                }else if(error.toString().equalsIgnoreCase("com.android.volley.ServerError")){
                    Toast.makeText(SerialValidationActivity.this, "Timeout,Try Sometime Later...",Toast.LENGTH_SHORT).show();
                }else{
                    Toast.makeText(SerialValidationActivity.this, "Contact to Admin: Request hint: "+error.getMessage(),Toast.LENGTH_SHORT).show();
                }
            }) {
                @Override
                protected Map<String, String> getParams() {
                    HashMap<String, String> map1 = new HashMap<>();
                    //  map1.put("usersJSON", jsonArray.toString());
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
        }
        else {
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
    private boolean validated= false;
    private String srSoldUnsold= "";

    @Override
    public void onReturnValue(ContentValues contentValues, String serial) {
        if (contentValues != null) {

            String productId = contentValues.getAsString("product");

            if (productId == null || productId.isEmpty()) {
                productId = contentValues.getAsString("product_id");
            }

            if(isVRLABuild()){
                if ("11".equals(productId)) {
                    if (myAlert != null) {
                        myAlert.dismiss();
                    }
                    showBRLConfirmationDialog(contentValues, serial);
                }
                else{
                    applyValidatedSerial(contentValues, serial);
                }
            }else{
                applyValidatedSerial(contentValues, serial);
            }

        }

    }

    private void showBRLConfirmationDialog(ContentValues contentValues, String serial) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
      //  builder.setTitle("VRLA/SMF Battery Serial Number Found!").setMessage("Please tap “Move to DMS” to continue.\n" + "This Service Request will be moved to the PARTNER App")
        builder.setTitle("SMF/VRLA battery service is through partner.").setMessage("Tap on \"MOVE TO DMS\" button to move the SR to partner app.")
                .setCancelable(false)
                .setPositiveButton("MOVE TO DMS", (dialog, id) -> {
                    dialog.dismiss();
                   // applyValidatedSerial(contentValues, serial);
                    performBRLConversion(serial);
                })
                .setNegativeButton("Cancel", (dialog, id) -> {
                    dialog.dismiss();
                });
        AlertDialog alert = builder.create();
        alert.show();
    }

    private void performBRLConversion(String serial) {
        String jobNo = (complaintMasterModel != null && complaintMasterModel.getJob_no() != null && !complaintMasterModel.getJob_no().isEmpty()) ? complaintMasterModel.getJob_no() : job1;
        String eid = sharedPrefs != null ? sharedPrefs.getEngId() : "";
        String locAddress = binding.address1 != null ? binding.address1.getText().toString() : "";
        viewModel.checkVRLAProduct(jobNo, serial, eid, latitude, longitude, locAddress);
    }

    private void applyValidatedSerial(ContentValues contentValues, String serial) {

        mContentValues = contentValues;

        if (contentValues != null) {

            serialShouldBeValid = true;

            warranty_status = contentValues.getAsString("warranty_status");
            model_id = contentValues.getAsString("model_id");
            sr_prd_reg_type = contentValues.getAsString("sr_prd_reg_type");
            product = contentValues.getAsString("product");
            model = contentValues.getAsString("model");
            product_name = contentValues.getAsString("product_name");
            srSoldUnsold  = contentValues.getAsString("sr_sold_unsold");
            type = contentValues.getAsString("type");

            String is_valid_sr = contentValues.getAsString("is_valid_sr");
            String final_date_with_grace = contentValues.getAsString("final_date_with_grace");
            String warant_end_date = contentValues.getAsString("warant_end_date");
            String final_date = contentValues.getAsString("final_date");
            String gp = contentValues.getAsString("gp");

            complaintMasterModel.setProd_mobile_validate(contentValues.getAsString("prod_mobile_validate"));
            complaintMasterModel.setProd_cust_mobile(contentValues.getAsString("prod_cust_mobile"));
            complaintMasterModel.setSr_appr_by(contentValues.getAsString("sr_appr_by"));
            complaintMasterModel.setSr_prd_reg_type(contentValues.getAsString("sr_prd_reg_type"));
            complaintMasterModel.setSerial_no(serial);

            complaintMasterModel.setAllow_customer_edit_pr(contentValues.getAsString("allow_customer_edit_pr"));
            customerDetailsVisiablity();

            validated = !complaintMasterModel.getProd_mobile_validate().equalsIgnoreCase("Y");
            binding.typeOfDop.setText(complaintMasterModel.getSr_appr_by());
            binding.serialNo.setText(serial);
            binding.productName.setText(product_name);
            binding.modelName.setText(model);

            String newDopAfterValidation = contentValues.getAsString("dop");

            if (!newDopAfterValidation.equalsIgnoreCase("0000-00-00") || !newDopAfterValidation.equalsIgnoreCase("") || (contentValues.getAsString("is_valid_ser").equalsIgnoreCase("P") && !contentValues.getAsString("dop").equalsIgnoreCase("0000-00-00") || !contentValues.getAsString("dop").equalsIgnoreCase(""))) {
                if (!contentValues.getAsString("dop").equalsIgnoreCase("null")) {
                    updateDOPFeild(newDopAfterValidation);
                    complaintMasterModel.setDop(newDopAfterValidation);
                }
            }
            if (contentValues.getAsString("is_valid_sr").equalsIgnoreCase("P") || binding.dopTextView.getText().equals("0000-00-00")) {
                Dop();
            }


            if (serial!= null && !serial.isEmpty()) {

                if (is_valid_sr.equalsIgnoreCase("")) {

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

            if(!this.serial_no.equalsIgnoreCase(serial)){
                primary_sale_date = contentValues.getAsString("primary_sale_date");
                manufacturing_date = contentValues.getAsString("mfd");
                Dop();
            }


            /*OTP validation*/
            if(complaintMasterModel.getProd_mobile_validate().equalsIgnoreCase("Y")){
                Toast.makeText(this, "Please validate mobile number is not matched", Toast.LENGTH_SHORT).show();
            }


            /* API Change Sold_unsold_process */

            calulation_source = contentValues.getAsString("calulation_source");

            soldUnsoldProcess();

            validateDopFromPaperlessWty();

            docVisibility();

            if(NotFromAISource()){
                soldUnsoldSpOnlySold(true);
            }

            complaintMasterModel.setSold_unsold(srSoldUnsold);

            /* End API Change Sold_unsold_process*/

            if (myAlert != null) {
                myAlert.dismiss();
            }
        }
    }



    private String warrantyVoidValidation() {

        if(binding.plWtyLty.getVisibility()==VISIBLE && binding.plWtySpinner.getSelectedItem().toString().equalsIgnoreCase("NO")){
            return "OUT";
        }

        /*if(binding.plWtyLty.getVisibility()==VISIBLE && binding.plWtySpinner.getSelectedItem().toString().equalsIgnoreCase("YES")){
            return newWsFromPLW;
        }*/

        return newWsFromPLW;
    }

    private void soldUnsoldProcess() {
        if(repeateComplaint() ){

            // checkMobileNumber();

            editDetails(false);
            soldUnsoldSpOnlySold(true);

        }
        else{

            agingCalculation();
            editDetails(true);

        }
    }

    private void soldUnsoldSpOnlySold(boolean b) {
        if(calulation_source.equalsIgnoreCase("B")){
            binding.productSoldUnsold.setSelection(1);
            binding.productSoldUnsold.setEnabled(false);
        }else if(!binding.compAttendSpinner.getSelectedItem().toString().equalsIgnoreCase("Customer") && !repeateComplaint()){

            binding.productSoldUnsold.setEnabled(true);
        }
        else if(b){
            binding.productSoldUnsold.setSelection(1);
            binding.productSoldUnsold.setEnabled(false);
        }else{
            if(!binding.compAttendSpinner.getSelectedItem().toString().equalsIgnoreCase("Customer") &&
                    (!binding.compAttendSpinner.getSelectedItem().toString().equalsIgnoreCase("Customer") &&
                            !complaintMasterModel.isAllow_customer_edit_pr().equalsIgnoreCase("Y")) && !repeateComplaint()){

                binding.productSoldUnsold.setEnabled(true);
            }
        }

        if(repeateComplaint()){
            binding.resigterCustomerDetails.setVisibility(GONE);
        }

    }

    private boolean repeateComplaint() {
        if(complaintMasterModel!=null){
            return srSoldUnsold.equalsIgnoreCase("Sold");
        }
        return false;
    }

    private boolean NotFromAISource() {
        return !calulation_source.equalsIgnoreCase("A") &&  !calulation_source.equalsIgnoreCase("I");
    }

    private boolean NotFromABSource() {
        return !calulation_source.equalsIgnoreCase("A") && !calulation_source.equalsIgnoreCase("B");
    }

    private boolean fromBSource() {
        return calulation_source.equalsIgnoreCase("B");
    }



    private void validateDopFromPaperlessWty() {

        sr_prd_reg_type = complaintMasterModel.getSr_prd_reg_type();

        paperlessWtyValidation();

    }

    private void paperlessWtyValidation() {



        if(isPaperlessWtyYES()){

            binding.compAttendSpinner.setSelection(1);
            binding.compAttendSpinner.setEnabled(false);

            soldUnsoldSpOnlySold(true);

            editDetails(false);

            binding.imgLayout.setVisibility(GONE);
            binding.saveBtn.setText(getResources().getString(R.string.update_img));

        }
        else{

            binding.compAttendSpinner.setEnabled(true);

            srEditBtn(true);

            if(binding.imgLayout.getVisibility()==GONE){
                binding.imgLayout.setVisibility(VISIBLE);
            }

            binding.saveBtn.setText(getResources().getString(R.string.save));

            String currSerial = binding.serialNo.getText().toString();
            if(currSerial.startsWith("Z")){
                viewModel.serialNoStartWithZValidation(currSerial);
            }
            else{
                serialNumberAlreadyHaveImage();
            }

            soldUnsoldSpOnlySold(false);

        }

        docVisibility();

    }

    private boolean isPaperlessWtyYES(){

        return /*(*//*binding.plWtyLty.getVisibility()==VISIBLE && binding.plWtySpinner.getSelectedItem().toString().equalsIgnoreCase("YES")) *//*||*/
                (complaintMasterModel!=null &&  (
                        complaintMasterModel.getSr_prd_reg_type().equalsIgnoreCase(getResources().getString(R.string.PapperlessWarrantyApproval))
                        /* || complaintMasterModel.getSr_appr_by().equalsIgnoreCase("Approved by HO")*/));
    }

    private boolean isDOCInvalidate(){

        if(fromBSource()){
            return true;
        }

        if(!repeateComplaint() && binding.productSoldUnsold.getSelectedItem().toString().equalsIgnoreCase("Sold")){
            return false;
        }



        return (complaintMasterModel!=null &&
                (
                        complaintMasterModel.getSr_prd_reg_type().equalsIgnoreCase(getResources().getString(R.string.PapperlessWarrantyApproval)) ||
                                complaintMasterModel.getSr_appr_by().equalsIgnoreCase("Approved by HO") ||
                                complaintMasterModel.getSr_appr_by().equalsIgnoreCase("Approved Paperless Warranty")
                )
        );

    }

    private void srEditBtn(boolean shouldVisible){

        if(shouldVisible){
            binding.alert.setVisibility(VISIBLE);
        }else{
            binding.alert.setVisibility(GONE);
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

    private void parseJobDetail(JSONArray jsonArray) {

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
                    complaintMasterModel.setSerial_no(obj.getString("serial_no"));
                    complaintMasterModel.setContact_no(obj.getString("contact_no"));
                    complaintMasterModel.setOpen_date(obj.has("open_date") ? obj.getString("open_date") : "");
                    complaintMasterModel.setAmc_expiry_date(obj.getString("amc_expiry_date"));
                    complaintMasterModel.setAmcid(obj.getString("amcid"));
                    complaintMasterModel.setProblem_detail(obj.getString("problem_detail"));
                    complaintMasterModel.setWarranty_status(obj.getString("warranty_status"));
                    complaintMasterModel.setModel(obj.getString("model"));
                    complaintMasterModel.setProduct_id(obj.getString("product_id"));
                    complaintMasterModel.setStatus(obj.getString("repair_status"));
                    complaintMasterModel.setScm(obj.getString("scm"));
                    complaintMasterModel.setFrt_flag(obj.has("frt_flag") ? obj.getString("frt_flag") : "");
                    complaintMasterModel.setUnhapppy_code(obj.getString("unhapppy_code"));
                    complaintMasterModel.setComplaint_remark(obj.getString("complaint_remark"));
                    complaintMasterModel.setModelid(obj.getString("modelid"));
                    complaintMasterModel.setName(obj.getString("name"));
                    complaintMasterModel.setAlternate_contact(obj.getString("alternate_contact"));
                    complaintMasterModel.setResidence_number(obj.getString("residence_number"));
                    complaintMasterModel.setAddress1(obj.getString("address1"));
                    complaintMasterModel.setCity(obj.getString("city"));
                    complaintMasterModel.setState(obj.getString("state"));
                    complaintMasterModel.setPincode(obj.has("pincode") ? obj.getString("pincode") : "");
                    complaintMasterModel.setFinal_date_source(obj.getString("final_date_source"));
                    complaintMasterModel.setUse_alt_no(obj.has("use_alt_no") ? obj.getString("use_alt_no") : "");
                    complaintMasterModel.setSr_prd_reg_type(obj.has("sr_prd_reg_type") ? obj.getString("sr_prd_reg_type") : "");
                    complaintMasterModel.setProd_mobile_validate(obj.has("prod_mobile_validate") ? obj.getString("prod_mobile_validate") : "");
                    complaintMasterModel.setProd_cust_mobile(obj.has("prod_cust_mobile") ? obj.getString("prod_cust_mobile") : "");
                    complaintMasterModel.setSr_appr_by(obj.has("sr_appr_by") ? obj.getString("sr_appr_by") : "");
                    complaintMasterModel.setSold_unsold(obj.has("sold_unsold") ? obj.getString("sold_unsold") : "");
                    complaintMasterModel.setWarranty_end_date(obj.has("warranty_end_date") ? obj.getString("warranty_end_date") : "");
                    complaintMasterModel.setPrimarySaleDate(obj.has("primary_sale_date") ? obj.getString("primary_sale_date") : "");
                    complaintMasterModel.setAllow_customer_edit_pr(obj.has("allow_customer_edit_pr") && !obj.isNull("allow_customer_edit_pr")? obj.getString("allow_customer_edit_pr") : "");


                    viewModel.serialValidation(serial_no,complaintMasterModel.getJob_no(),complaintMasterModel.getContact_no());

                    customerDetailsVisiablity();

                    binding.finalDateSource.setText(complaintMasterModel.getFinal_date_source());

                    binding.warrantyStatus.setText(complaintMasterModel.getWarranty_status());
                    binding.serialNo.setText(complaintMasterModel.getSerial_no());
                    binding.complaintNo.setText(complaintMasterModel.getJob_no());
                    binding.existSerialNo.setText(complaintMasterModel.getSerial_no());
                    binding.productName.setText(obj.has("product_name") ? obj.getString("product_name") : "");
                    binding.modelName.setText(complaintMasterModel.getModel());
                    binding.customerName.setText(complaintMasterModel.getName());
                    binding.PHONE1.setText(complaintMasterModel.getContact_no());
                    binding.address1.setText(complaintMasterModel.getAddress1());
                    binding.typeOfDop.setText(complaintMasterModel.getSr_appr_by());

                    updateDOPFeild(complaintMasterModel.getDop());
                    binding.existDop.setText(complaintMasterModel.getDop());

                    primary_sale_date = complaintMasterModel.getPrimarySaleDate();

                    model_id = complaintMasterModel.getModelid();
                    warranty_status = complaintMasterModel.getWarranty_status();
                    product_name = complaintMasterModel.getProduct_name();
                    product = complaintMasterModel.getProduct_id();
                    wtyEndDate = complaintMasterModel.getWarranty_end_date();


                    srSoldUnsold =  complaintMasterModel.getSold_unsold();
                    if(complaintMasterModel.getSr_prd_reg_type().equalsIgnoreCase(getResources().getString(R.string.PapperlessWarrantyApproval))){
                        binding.paperlessWty.setText("YES");
                    }
                    else{
                        binding.paperlessWty.setText("NO");
                    }


                    soldUnsoldProcess();

                    frtValidation();

                    validateDopFromPaperlessWty();
                    docVisibility();
                    paperlessSpinnerVisibility(false);

                    binding.PHONE1.setOnClickListener(v -> {
                        String Number;
                        if(complaintMasterModel.getUse_alt_no().equalsIgnoreCase("Yes") && !complaintMasterModel.getAlternate_contact().isEmpty()){
                            Number = complaintMasterModel.getAlternate_contact();
                        }else{
                            Number = binding.PHONE1.getText().toString();
                        }
                        DialerHelper.open(SerialValidationActivity.this, Number);
                    });


                    viewModel.getPartnerLocation(complaintMasterModel.getCust_id());


                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void updateDOPFeild(String dop) {

        binding.dopTextView.setText(dop);
    }


    private void frtValidation() {

        /*Call Done Visiable */
        if(complaintMasterModel.getFrt_flag().equalsIgnoreCase("Y")){
            binding.PHONESave.setVisibility(GONE);
        }else{
            binding.PHONESave.setVisibility(VISIBLE);
        }

        if(!complaintMasterModel.getAlternate_contact().isEmpty()){
            binding.alternativeNoLty.setVisibility(VISIBLE);
            binding.alternativeNoTv.setText(complaintMasterModel.getAlternate_contact());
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

                        String selectedDate = year + "-" + month + "-" + day;
                        updateDOPFeild(selectedDate);
                        calculateWty(selectedDate);

                    }, mYear, mMonth, mDay);


            // Set Min Date based on primary_sale_date or manufacturing_date
            if (!primary_sale_date.isEmpty() && !primary_sale_date.equalsIgnoreCase("0000-00-00")) {
                setMinDate(datePickerDialog, primary_sale_date);
            } else if (!manufacturing_date.isEmpty() && !manufacturing_date.equalsIgnoreCase("0000-00-00")) {
                setMinDate(datePickerDialog, manufacturing_date);
            }

            //
            if(binding.docAvailLty.getVisibility()==VISIBLE && binding.docAvailSp.getSelectedItem().toString().equalsIgnoreCase("NO")){
                datePickerDialog.getDatePicker().setMaxDate(getDOPcalDialog());
            }
            else if (complaintMasterModel.getOpen_date() != null && !complaintMasterModel.getOpen_date().isEmpty() && !complaintMasterModel.getOpen_date().equalsIgnoreCase("0000-00-00")) {
                setMaxDates(datePickerDialog, complaintMasterModel.getOpen_date());

            }else {
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
            }


            datePickerDialog.show();
        });
    }

    private void calculateWty(String selectedDate) {
        viewModel.getWtyStatus(
                complaintMasterModel.getJob_no(),
                model_id,
                selectedDate,binding.serialNo.getText().toString());
    }

    private void setMaxDates(DatePickerDialog dialog, String registrationDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date regDate = sdf.parse(registrationDate);

            long today = System.currentTimeMillis();

            if (regDate != null) {
                long regMillis = regDate.getTime();
                // Use the earlier of registration date and today
                long maxDate = Math.min(regMillis, today);
                dialog.getDatePicker().setMaxDate(maxDate);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private long getDOPcalDialog() {

        long maxDate = 0;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            LocalDate date = null, newDate = null;

            // Convert String to LocalDate
            if (primary_sale_date != null
                    && !primary_sale_date.isEmpty()
                    && !primary_sale_date.equalsIgnoreCase("0000-00-00")) {

                date = LocalDate.parse(primary_sale_date, formatter);
                newDate = date.plusDays(90);

            }
            else if (manufacturing_date != null
                    && !manufacturing_date.isEmpty()
                    && !manufacturing_date.equalsIgnoreCase("0000-00-00")) {

                date = LocalDate.parse(manufacturing_date, formatter);
                newDate = date.plusDays(150);
            }

            LocalDate today = LocalDate.now();

            LocalDate resultDate;

            if (newDate != null && date != null) {
                resultDate = newDate.isAfter(today) ? today : newDate;
            } else {
                resultDate = today;
            }

            // Convert LocalDate to long (milliseconds)
            maxDate = resultDate
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();

        }
        else {
            Toast.makeText(this, "Older version of Android", Toast.LENGTH_LONG).show();
        }

        return maxDate;
    }

    private String getDOPCal() {

        long maxDate = 0;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            LocalDate date = null, newDate = null;

            // Convert String to LocalDate
            if (primary_sale_date != null
                    && !primary_sale_date.isEmpty()
                    && !primary_sale_date.equalsIgnoreCase("0000-00-00")) {

                date = LocalDate.parse(primary_sale_date, formatter);
                newDate = date.plusDays(90);

            } else if (manufacturing_date != null
                    && !manufacturing_date.isEmpty()
                    && !manufacturing_date.equalsIgnoreCase("0000-00-00")) {

                date = LocalDate.parse(manufacturing_date, formatter);
                newDate = date.plusDays(150);
            }

            LocalDate today = LocalDate.now();

            LocalDate resultDate;

            if (newDate != null && date != null) {
                resultDate = newDate.isAfter(today) ? today : newDate;
            } else {
                resultDate = today;
            }

            // Convert LocalDate to long (milliseconds)

            return  resultDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        } else {
            Toast.makeText(this, "Older version of Android", Toast.LENGTH_LONG).show();
        }

        return "";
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

            Cursor cur = SerialValidationActivity.this.getContentResolver().query(CallLog.Calls.CONTENT_URI, null, null, null, android.provider.CallLog.Calls.DATE + " DESC");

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

                    String num ="";

                    if(complaintMasterModel.getUse_alt_no().equalsIgnoreCase("Yes") && !complaintMasterModel.getAlternate_contact().isEmpty()){
                        num = complaintMasterModel.getAlternate_contact();
                    }else{
                        num = binding.PHONE1.getText().toString();
                    }


                    if (num.length() == 13) {
                        num = num.substring(3);
                    }

                    if (Type.equals("2") && phNumber.equals(num) && date.equals(curentDate)) {
                        String callDuration = secondsToTimeString(Long.parseLong(cur.getString(duration)));
                        sb.append(phNumber + "," + Type + "," + dateString + "," + callDuration);
                        JSONObject jsonObject = new JSONObject();

                        if (!callDuration.equals("0000-00-00")) {
                            jsonObject.put("call_duration", callDuration);
                            jsonObject.put("start_time", CallDurationReceiver.start_time);
                            jsonObject.put("end_time", CallDurationReceiver.end_time);
                            jsonObject.put("job_no", job1);
                            jsonObject.put("eng_id", sharedPrefs.getEngId());
                            jsonObject.put("call_time", time);
                            jsonObject.put("call_date", date);
                            postCallData(SerialValidationActivity.this, jsonObject);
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

    private String isValidSr = "";
    private String finalDate = "";
    private String wtyEndDate = "";
    private String finalDateWithGrace = "";
    private String GP = "";

    private String validSaveJson() {

        JSONObject imgObj = new JSONObject();
        JSONArray imgArray = new JSONArray();

        try {

            imgObj.put("job_no", job1);

            if(autofillSerialImgPath.isEmpty()){
                imgObj.put("fileName", viewModel.serialImgPath);
                imgObj.put("encodedString", viewModel.serialImgEncode);
            }else{
                imgObj.put("fileName", autofillSerialImgPath);
                imgObj.put("encodedString","");
            }

            if(autofillProductImgPath.isEmpty()){
                imgObj.put("fileName1", viewModel.productImgPath);
                imgObj.put("encodedString1", viewModel.productImgEncode);
            }else{
                imgObj.put("fileName1", autofillProductImgPath);
                imgObj.put("encodedString1", "");
            }

            if(autofillInvoiceImgPath.isEmpty()){
                imgObj.put("fileName2", viewModel.invoiceImgPath);
                imgObj.put("encodedString2",viewModel.invoiceImgEncode);
            }else{
                imgObj.put("fileName2", autofillInvoiceImgPath);
                imgObj.put("encodedString2", "");
            }


            imgArray.put(imgObj);

            return imgArray.toString();

        } catch (Exception e) {
            Toast.makeText(this, "Invalide detail, Json is not valid", Toast.LENGTH_SHORT).show();
            return imgArray.toString();
        }
    }

    private String validSave() {

        JSONObject  jsonObject = new JSONObject();

        try {

            jsonObject.put("eng_id",sharedPrefs.getEngId());
            jsonObject.put("longitude",longitude);
            jsonObject.put("latitude", latitude);
            jsonObject.put("job_no", job1);
            jsonObject.put("version",Constant.SUB_VERSION+VERSION_NAME);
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
            jsonObject.put("type", type);
            jsonObject.put("manufacturing_date", manufacturing_date);
            jsonObject.put("primary_sale_date", primary_sale_date);
            jsonObject.put("secondary_sale_date", secondary_sale_date);
            jsonObject.put("tertiary_sale_date", tertiary_sale_date);
            jsonObject.put("origin", origin);
            jsonObject.put("product_sold_unsold", binding.productSoldUnsold.getSelectedItem());


            if(binding.docAvailLty.getVisibility()==VISIBLE){

                jsonObject.put("doc_available", binding.docAvailSp.getSelectedItem().toString());
                jsonObject.put("new_warranty_status",warrantyVoidValidation());

                if(binding.plWtyLty.getVisibility()==VISIBLE){
                    jsonObject.put("pws", binding.plWtySpinner.getSelectedItem().toString());
                    jsonObject.put("wed",wed);
                }else{
                    jsonObject.put("pws","");
                    jsonObject.put("wed","");
                }

                if(binding.plWtyLty.getVisibility()==VISIBLE && binding.docAvailSp.getSelectedItem().toString().equalsIgnoreCase("NO") &&
                        binding.plWtySpinner.getSelectedItem().toString().equalsIgnoreCase("NO") ){
                    jsonObject.put("warant_end_date",binding.dopTextView.getText().toString());
                }

            }
            else{
                jsonObject.put("doc_available","");
                jsonObject.put("new_warranty_status","");
            }



            String attendPoint="";
            if(binding.compAttendSpinner.getSelectedItem()!=null){
                attendPoint = binding.compAttendSpinner.getSelectedItem().toString();
            }

            jsonObject.put("service_location", attendPoint);


            if(autofillSerialImgPath.isEmpty()){

                jsonObject.put("fileName", viewModel.serialImgPath);

            }
            else{

                jsonObject.put("fileName", autofillSerialImgPath);

            }

            if(autofillProductImgPath.isEmpty()){

                jsonObject.put("fileName1", viewModel.productImgPath);

            }
            else{

                jsonObject.put("fileName1", autofillProductImgPath);

            }

            if(autofillInvoiceImgPath.isEmpty()){

                jsonObject.put("fileName2", viewModel.invoiceImgPath);

            }
            else{

                jsonObject.put("fileName2", autofillInvoiceImgPath);

            }


            //  DataSingleton.getInstance().setSavejsonArray(jsonObject.toString());


            return jsonObject.toString();

        } catch (Exception e) {
            Toast.makeText(this, "Invalide detail, Json is not valid", Toast.LENGTH_SHORT).show();
            return null;

        }
    }

    private String paperlessWtySaveJson() {


        JSONObject imgObj = new JSONObject();
        JSONArray imgArray = new JSONArray();

        try {

            imgObj.put("job_no", job1);
            imgObj.put("eng_id", sharedPrefs.getEngId());
            imgObj.put("serial_no",binding.serialNo.getText().toString().trim());


            if(autofillProductImgPath.isEmpty()){
                imgObj.put("fileName1", viewModel.productImgPath);
                imgObj.put("encodedString1", viewModel.productImgEncode);
            }else{
                imgObj.put("fileName1", autofillProductImgPath);
                imgObj.put("encodedString1", "");
            }

            if(autofillInvoiceImgPath.isEmpty()){
                imgObj.put("fileName2", viewModel.invoiceImgPath);
                imgObj.put("encodedString2",viewModel.invoiceImgEncode);
            }else{
                imgObj.put("fileName2", autofillInvoiceImgPath);
                imgObj.put("encodedString2", "");
            }


            imgArray.put(imgObj);

            //    DataSingleton.getInstance().setImgJsonArray(imgArray.toString());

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
            Toast.makeText(SerialValidationActivity.this, "Please Select Point Of Service", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (binding.serialNo.getText().toString().isEmpty() || binding.serialNo.getText().toString().equalsIgnoreCase("null")) {
            Toast.makeText(SerialValidationActivity.this, "Please enter serial no!", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!imageclick && autofillSerialImgPath.isEmpty() && !sr_prd_reg_type.equalsIgnoreCase(getResources().getString(R.string.PapperlessWarrantyApproval))) {
            Toast.makeText(SerialValidationActivity.this, "Please click Serial/Warranty card image", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!imageclick1 && autofillProductImgPath.isEmpty()) {
            Toast.makeText(SerialValidationActivity.this, "Please click product image", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!imageclick2
                && autofillInvoiceImgPath.isEmpty()
                && binding.docAvailLty.getVisibility() == View.VISIBLE
                && binding.docAvailSp.getSelectedItem().toString().equalsIgnoreCase("YES")) {

            Toast.makeText(SerialValidationActivity.this, "Please Click Invoice Image", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(binding.dopTextView.getText().toString().isEmpty()) {
            Toast.makeText(SerialValidationActivity.this, "Dop can't be empty!", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(binding.dopTextView.getText().toString().equalsIgnoreCase("null")) {
            Toast.makeText(SerialValidationActivity.this, "Please  Dop Can not be null", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(binding.dopTextView.getText().toString().equalsIgnoreCase("0000-00-00")) {
            Toast.makeText(SerialValidationActivity.this, "Please  Dop Can not be 0000-00-00", Toast.LENGTH_SHORT).show();
            return false;
        }

        if("2000-01-01".equals(binding.dopTextView.getText().toString()) && repair_status.equalsIgnoreCase("BTR")) {
            Toast.makeText(SerialValidationActivity.this, "Please Change Dop Date", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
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
            Toast.makeText(this, "Please Connect to internet", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    @NotNull
    public SerialValidationVM getViewModel() {
        GenericViewModelFactory<SerialValidationVM> factory = new GenericViewModelFactory<>(SerialValidationVM.class, () -> {
            return new SerialValidationVM(new SerialValidationUseCase(new CommonRepositoryImp()));
        });
        return new ViewModelProvider(this,factory).get(SerialValidationVM.class);
    }

    @Override
    @NotNull
    public ActivityComplaintSnValidateBinding getViewBinding() {
        return ActivityComplaintSnValidateBinding.inflate(getLayoutInflater());
    }

    private ImageAccessPicker serialImagePicker;
    private ImageAccessPicker productImagePicker;
    private ImageAccessPicker invoiceImagePicker;


    private ImageType currentImageType;
    private Uri currentImageUri;

    private void initLauncher() {
        serialImagePicker = new ImageAccessPicker(this, result -> {
            if (result != null) {
                handleImageResult(ImageType.SERIAL, result.getUri(), false, result);
            }
            return kotlin.Unit.INSTANCE;
        });

        productImagePicker = new ImageAccessPicker(this, result -> {
            if (result != null) {
                handleImageResult(ImageType.PRODUCT, result.getUri(), false, result);
            }
            return kotlin.Unit.INSTANCE;
        });


        invoiceImagePicker = new ImageAccessPicker(this, result -> {
            if (result != null) {
                handleImageResult(ImageType.INVOICE, result.getUri(), false, result);
            }
            return kotlin.Unit.INSTANCE;
        });


    }

    private void openCamera() {
        if (currentImageType != null) {
            openCameraForType(currentImageType);
        }
    }


    private void openCameraForType(ImageType type) {
        currentImageType = type;
        switch (type) {
            case SERIAL:
                if (serialImagePicker != null) serialImagePicker.captureFromCamera();
                break;
            case PRODUCT:
                if (productImagePicker != null) productImagePicker.captureFromCamera();
                break;
            case INVOICE:
                if (invoiceImagePicker != null) invoiceImagePicker.captureFromCamera();
                break;
        }

    }

    private boolean hasPermissions() {
        for (String perm : getRequiredPermissions()) {
            if (ContextCompat.checkSelfPermission(this, perm)
                    != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    private String[] getRequiredPermissions() {
        if (Build.VERSION.SDK_INT >= 33) {
            return new String[]{
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_MEDIA_IMAGES
            };
        } else {
            return new String[]{
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_EXTERNAL_STORAGE
            };
        }
    }



    private void openGallery(ImageType type) {
        currentImageType = type;
        switch (type) {
            case SERIAL:
                if (serialImagePicker != null) serialImagePicker.pickFromGallery();
                break;
            case PRODUCT:
                if (productImagePicker != null) productImagePicker.pickFromGallery();
                break;
            case INVOICE:
                if (invoiceImagePicker != null) invoiceImagePicker.pickFromGallery();
                break;
        }

    }


    private boolean handleImageResult(ImageType type, Uri uri, boolean b) {
        return handleImageResult(type, uri, b, null);
    }

    private boolean handleImageResult(ImageType type, Uri uri, boolean b, ImageResult result) {

        try{

            if(uri==null){ return false;}

            File mFile = uriToFile(uri);

            String job = complaintMasterModel.getJob_no();

            switch (type) {

                case SERIAL:
                    imageclick =true ;
                    Picasso.get().load(uri).into(binding.serialNumberSRCIV);
                    try{

                        viewModel.setSerialImgDetails(getContentResolver(), uri,job,b,mFile);
                    }
                    catch (Exception e) {
                        Toast.makeText(this, "Cam-HIR-VM: "+e.getMessage(), Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    break;

                case PRODUCT:
                    imageclick1 = true;
                    Picasso.get().load(uri).into(binding.productSRCIV);
                    try{
                        viewModel.setProductImgDetails(getContentResolver(), uri,job,b,mFile);
                    }
                    catch (Exception e) {
                        Toast.makeText(this, "Cam-HIR-VM: "+e.getMessage(), Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    break;

                case INVOICE:
                    imageclick2= true;
                    Picasso.get().load(uri).into(binding.invoiceSRCIV);
                    try{
                        viewModel.setInvoiceImgDetails(getContentResolver(), uri,job,b,mFile);
                    }
                    catch (Exception e) {
                        Toast.makeText(this, "Cam-HIR-VM: "+e.getMessage(), Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    break;
            }




            return true;

        } catch (Exception e) {
            Toast.makeText(this, "Cam-HIR: "+e.getMessage(), Toast.LENGTH_SHORT).show();
            return false;
        }



    }

    public File uriToFile( Uri uri) throws IOException {
        InputStream inputStream = getContentResolver().openInputStream(uri);

        File file = new File(getCacheDir(), "temp_file");

        OutputStream outputStream = new FileOutputStream(file);

        byte[] buffer = new byte[1024];
        int length;

        if(inputStream!=null){
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }


            inputStream.close();
        }

        outputStream.close();


        return file;
    }

    @Override
    public void updates() {
        complaintMasterModel.setDetailsUpdated(true);
    }


    enum ImageType {
        SERIAL,
        PRODUCT,
        INVOICE
    }



}