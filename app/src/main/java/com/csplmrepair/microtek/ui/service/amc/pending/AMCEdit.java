package com.csplmrepair.microtek.ui.service.amc.pending;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static com.csplmrepair.microtek.ui.server.ServerNameKt.getToolbarHeading;
import static com.csplmrepair.microtek.ui.server.ServerNameKt.isLithiumBuild;
import static com.csplmrepair.microtek.ui.utils.Utils.getCurrentDate;
import static com.csplmrepair.microtek.ui.utils.common.AppVersionControlKt.isPaymentVersion;
import static java.sql.DriverManager.println;

import android.Manifest;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.style.UnderlineSpan;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;

import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.imageaccesslib.launcher.ImageAccessPicker;
import com.csplmrepair.imageaccesslib.model.ImageResult;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.aabrandutils.takeimage.TakePicture;
import com.csplmrepair.microtek.data.imp.CommonRepositoryImp;
import com.csplmrepair.microtek.data.model.BankNameModel;
import com.csplmrepair.microtek.data.model.GstDTO;
import com.csplmrepair.microtek.data.model.GstInfoDTO;
import com.csplmrepair.microtek.data.model.PartnerTypeModel;
import com.csplmrepair.microtek.data.model.PaymentStatusDetailModel;
import com.csplmrepair.microtek.data.model.AmcPaymentItem;
import com.csplmrepair.microtek.data.remote.paymentgatway.DoPaymentPreview;
import com.csplmrepair.microtek.data.remote.paymentgatway.PaymentMode;
import com.csplmrepair.microtek.data.remote.paymentgatway.PaymentStatus;
import com.csplmrepair.microtek.domain.usecase.AMCUseCase;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.AmcRejectionReasonModel;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;
import com.csplmrepair.microtek.data.model.RepairStatusModel;
import com.csplmrepair.microtek.databinding.ActivityAmcEditBinding;
import com.csplmrepair.microtek.ui.base.GenericViewModelFactory;
import com.csplmrepair.microtek.ui.service.amc.AMCPending;
import com.csplmrepair.microtek.ui.service.complaints.pending.inverter.PendingEdit;
import com.csplmrepair.microtek.ui.service.shared.CustomerSignatureActivity;
import com.csplmrepair.microtek.ui.utils.Constant;
import com.csplmrepair.microtek.ui.utils.CryptoUtils;
import com.csplmrepair.microtek.ui.utils.DataSingleton;
import com.csplmrepair.microtek.ui.utils.DataSingletonJson;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.ImageHelper;
import com.csplmrepair.microtek.ui.utils.MyAlert;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.NewSyncCallback;
import com.csplmrepair.microtek.ui.utils.NotifyUserUtils;
import com.csplmrepair.microtek.ui.utils.PathUtil;
import com.csplmrepair.microtek.ui.utils.ProgressDialogHandler;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.Validate;
import com.csplmrepair.microtek.ui.utils.WebApi;
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimageV1.cameralibrary1.filemanager.CGName;
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimageV1.cameralibrary1.filemanager.CGUtils;
import com.csplmrepair.microtek.ui.utils.editviews.EditAlert;
import com.csplmrepair.microtek.ui.utils.editviews.EditCustomer;
import com.csplmrepair.microtek.ui.utils.editviews.CusDetailsFromMobileAlert;
import com.csplmrepair.microtek.ui.utils.service.GPSTracker;
import com.csplmrepair.microtek.ui.utils.validation.ValidationManagerKt;
import com.csplmrepair.microtek.ui.utils.validation.ValidationResult;
import com.google.android.gms.common.ConnectionResult;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class AMCEdit extends BaseActivity<ActivityAmcEditBinding, AMCEditViewModel> implements
        NewSyncCallback,
        GPSTracker.GPSTrackerListener,
        EditAlert.EditListener,
        MyAlert.MyAlertListener,
        CusDetailsFromMobileAlert.CustomerRegUpdateListener
{

    private  String invoiceImagePath="", productImagePath="", transactionImagePath="", pcbImagePath="";
    private String result="No";
    SharedPrefs sharedPrefs;
    ProgressDialog pDialog;
    GPSTracker gpsTracker;
    boolean flagCanUpdateLocation = true, flagSerialNumberImageMandatory = true;
    double lat, lon;
    String jobLocationString = "", realTimeStr = "", Job = "", PATH, fileName1 = "", fileName2 = "", fileName3 = "", serialFileName = "",
            encodedStr1 = "", encodedStr2 = "", encodedStr3 = "", encodedStrSerial = "", checkPaymentRadioBtn = "";
    TextView location_job, real_time, txtname, txtJob, phone, address, city, state, srNo, model, product, amc_type, amc_amt;
    DataSync dataSyncService;
    ComplaintMasterModel complaintMasterModel;
    ImageView serialNumberClickIV, imageView_serial_GL, serialNumberSRCIV, imageView1, imageView, imageView5, imageView_GL1, imageView_GL2,
            imageView_GL3, imageView2, imageView4, imageView6;
    Spinner amcStatusSpinner;
    EditText complainRemarks, cr_no, cr_book_no, other_transaction_id;
    ImageView paymentCamera,tansaction_image_view, paymentGL,pcbImgGL,pcbCamera,captureSignatureImageView, imageView_signature_GL, signatureImageView;
    ImageView snInvoiceCamera,snInvoiceGL,snInvoiceView,snProductCamera,snProductGL,snProductView,pcbImgView;
    LinearLayout transaction_image_layout;

    Button bt_get_location, save_btn, alert;
    ProgressBar save_btn_pd;
    MyAlert myAlert;
    ContentValues mContentValues;
    String ImagePath1, ImagePath2, ImagePath3, ImagePath4;
    Uri picUri1, picUri2, picUri3, picUri4;
    int RESULT_CODE = -1;
    private File file, file1, file2, file3, folder;
    ImageView btnClosePopup;
    ProgressDialogHandler pdm;
    String[] permsLocation = {"android.permission.ACCESS_COARSE_LOCATION", "android.permission.ACCESS_FINE_LOCATION"};
    int permsRequestCodeLocation = 401;
    boolean ACCESS_COARSE_LOCATION;
    boolean ACCESS_FINE_LOCATION;
    List<RepairStatusModel> repairStatusList;
    int selectedId;
    RadioButton radioPayButton;
    LinearLayout paylay;
    private PopupWindow pwindo;
    private AMCEditViewModel viewModel;
    private Uri transcationUri, productImgUri,invoiceImgUri,pcbImgUri;
    private ActivityResultLauncher<Intent> paymentLauncher,pcbImgLauncher, productImgLauncher,invoiceImgLauncher,signatureLaunch;
    private ImageAccessPicker paymentPicker, pcbPicker, productPicker, invoicePicker, signaturePicker;
    private ImageAccessPicker serialPicker, image1Picker, image2Picker, image3Picker;
    private ActivityResultLauncher<String> invoiceCameraPermissionLauncher;
    private boolean isInvoicePickerLaunching = false;
    private long lastInvoiceClickTime = 0L;
    private final View.OnClickListener cancel_button_click_listener = new View.OnClickListener () {
        public void onClick(View v) {
            pwindo.dismiss ();
        }
    };
    private final ArrayList<GstDTO.AddressList> gstAddressList = new ArrayList<>();
    private final String TAG ="TestingK";
    private File fileSignature;
    private String encodedStrSign="",signFileName="";
    private  String VERSION_NAME="";
    private ActivityAmcEditBinding binding;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate (savedInstanceState);

        setStatusAndNavigation(getBind().main);

        binding = getBind();

        Window window = getWindow ();
        window.addFlags (WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor ("#173584"));

        Intent i = getIntent ();
        Job = i.getStringExtra ("id");

        DataSingleton.getInstance().fileMap.remove(CGName.INVOICE_IMG);
        DataSingleton.getInstance().encodedMap.remove(CGName.INVOICE_IMG);

        try {
            VERSION_NAME = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }

        initView();
        initComponent();
        initLauncher();
        initListener();
        initObserver();
        initSelectedListener();
        apiRequest();

    }

    private void initLauncher() {

        paymentPicker = new ImageAccessPicker(this, result -> {
            if (result != null) {
                transcationUri = result.getUri();
                tansaction_image_view.setImageURI(transcationUri);
                viewModel.createEncodedString(this, CGName.TRANSACTION, transcationUri, transactionImagePath);
            }
            return kotlin.Unit.INSTANCE;
        });
        productPicker = new ImageAccessPicker(this, result -> {
            if (result != null) {
                productImgUri = result.getUri();
                snProductView.setImageURI(productImgUri);
                viewModel.createEncodedString(this, CGName.PRO_IMG, productImgUri, productImagePath);
            }

            return kotlin.Unit.INSTANCE;
        });
        invoiceCameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        launchInvoiceCamera();
                    } else {
                        isInvoicePickerLaunching = false;
                        Toast.makeText(this, "Camera permission is required to capture invoice image", Toast.LENGTH_SHORT).show();
                    }
                }
        );
        invoicePicker = new ImageAccessPicker(this, result -> {
            isInvoicePickerLaunching = false;
            if (result != null && result.getUri() != null) {
                invoiceImgUri = result.getUri();
                invoiceImagePath = CGUtils.Companion.getPath(CGName.INVOICE_IMG, Job != null ? Job : "");
                snInvoiceView.setImageURI(null);
                snInvoiceView.setImageURI(invoiceImgUri);
                DataSingleton.getInstance().fileMap.remove(CGName.INVOICE_IMG);
                DataSingleton.getInstance().encodedMap.remove(CGName.INVOICE_IMG);
                viewModel.createEncodedString(this, CGName.INVOICE_IMG, invoiceImgUri, invoiceImagePath);
            }
            return kotlin.Unit.INSTANCE;
        });
        signaturePicker = new ImageAccessPicker(this, result -> {
            if (result != null) {
                Uri uri = result.getUri();
                signatureImageView.setImageURI(uri);

                viewModel.signatureFile(signFileName,this,uri);
                viewModel.signatureFile(signFileName, this, uri);
            }
            return kotlin.Unit.INSTANCE;
        });
        pcbPicker = new ImageAccessPicker(this, result -> {
            if (result != null) {
                pcbImgUri = result.getUri();
                pcbImgView.setImageURI(pcbImgUri);
                viewModel.createEncodedString(this, CGName.PCB_IMG, pcbImgUri, pcbImagePath);
            }

            return kotlin.Unit.INSTANCE;
        });
        serialPicker = new ImageAccessPicker(this, result -> { handleSerialResult(result); return kotlin.Unit.INSTANCE; });
        image1Picker = new ImageAccessPicker(this, result -> { handleImage1Result(result); return kotlin.Unit.INSTANCE; });
        image2Picker = new ImageAccessPicker(this, result -> { handleImage2Result(result); return kotlin.Unit.INSTANCE; });
        image3Picker = new ImageAccessPicker(this, result -> { handleImage3Result(result); return kotlin.Unit.INSTANCE; });

    }

    private void handleSerialResult(ImageResult result) {
        if (result != null) {
            file3 = result.asFileBlocking(this);
            if (file3 != null) {
                ImagePath4 = file3.getAbsolutePath();
                scanFile(ImagePath4);
                BitmapFactory.Options bitmapOptions3 = new BitmapFactory.Options();
                Bitmap bitmap3 = BitmapFactory.decodeFile(file3.getAbsolutePath(), bitmapOptions3);
                FileOutputStream out3 = null;
                try {
                    out3 = new FileOutputStream(ImagePath4);
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                }
                bitmap3 = ImageHelper.compressImage(bitmap3, bitmapOptions3, ImagePath4);
                bitmap3.compress(Bitmap.CompressFormat.JPEG, 95, out3);
                serialNumberSRCIV.setImageBitmap(bitmap3);
                Bitmap bitmap444 = Shrinkmethod(file3.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream4 = new ByteArrayOutputStream();
                bitmap444.compress(Bitmap.CompressFormat.PNG, 90, stream4);
                byte[] byte_arr4 = stream4.toByteArray();
                encodedStrSerial = Base64.encodeToString(byte_arr4, 0);
                serialFileName = file3.getAbsolutePath().substring(file3.getAbsolutePath().lastIndexOf("/") + 1);
            }
        }
    }

    private void handleImage1Result(ImageResult result) {
        if (result != null) {
            file = result.asFileBlocking(this);
            if (file != null) {
                ImagePath1 = file.getAbsolutePath();
                scanFile(ImagePath1);
                BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
                Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath(), bitmapOptions);
                FileOutputStream out = null;
                try {
                    out = new FileOutputStream(ImagePath1);
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                }
                bitmap = ImageHelper.compressImage(bitmap, bitmapOptions, ImagePath1);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out);
                imageView2.setImageBitmap(bitmap);
                Bitmap bitmap111 = Shrinkmethod(file.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap111.compress(Bitmap.CompressFormat.PNG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                encodedStr1 = Base64.encodeToString(byte_arr, 0);
                fileName1 = file.getAbsolutePath().substring(file.getAbsolutePath().lastIndexOf("/") + 1);
            }
        }
    }

    private void handleImage2Result(ImageResult result) {
        if (result != null) {
            file1 = result.asFileBlocking(this);
            if (file1 != null) {
                ImagePath2 = file1.getAbsolutePath();
                scanFile(ImagePath2);
                BitmapFactory.Options bitmapOptions1 = new BitmapFactory.Options();
                Bitmap bitmap1 = BitmapFactory.decodeFile(file1.getAbsolutePath(), bitmapOptions1);
                FileOutputStream out1 = null;
                try {
                    out1 = new FileOutputStream(ImagePath2);
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                }
                bitmap1 = ImageHelper.compressImage(bitmap1, bitmapOptions1, ImagePath2);
                bitmap1.compress(Bitmap.CompressFormat.JPEG, 95, out1);
                imageView4.setImageBitmap(bitmap1);
                Bitmap bitmap222 = Shrinkmethod(file1.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream2 = new ByteArrayOutputStream();
                bitmap222.compress(Bitmap.CompressFormat.PNG, 90, stream2);
                byte[] byte_arr2 = stream2.toByteArray();
                encodedStr2 = Base64.encodeToString(byte_arr2, 0);
                fileName2 = file1.getAbsolutePath().substring(file1.getAbsolutePath().lastIndexOf("/") + 1);
            }
        }
    }

    private void handleImage3Result(ImageResult result) {
        if (result != null) {
            file2 = result.asFileBlocking(this);
            if (file2 != null) {
                ImagePath3 = file2.getAbsolutePath();
                scanFile(ImagePath3);
                BitmapFactory.Options bitmapOptions2 = new BitmapFactory.Options();
                Bitmap bitmap2 = BitmapFactory.decodeFile(file2.getAbsolutePath(), bitmapOptions2);
                FileOutputStream out2 = null;
                try {
                    out2 = new FileOutputStream(ImagePath3);
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                }
                bitmap2 = ImageHelper.compressImage(bitmap2, bitmapOptions2, ImagePath3);
                bitmap2.compress(Bitmap.CompressFormat.JPEG, 95, out2);
                imageView6.setImageBitmap(bitmap2);
                Bitmap bitmap333 = Shrinkmethod(file2.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream3 = new ByteArrayOutputStream();
                bitmap333.compress(Bitmap.CompressFormat.PNG, 90, stream3);
                byte[] byte_arr3 = stream3.toByteArray();
                encodedStr3 = Base64.encodeToString(byte_arr3, 0);
                fileName3 = file2.getAbsolutePath().substring(file2.getAbsolutePath().lastIndexOf("/") + 1);
            }
        }
    }



    private boolean isOnilinePayDone = false;
    private boolean isPaymentStatusSuccessful = false;
    private boolean isCard = false;


    private void disableGSTEditOption(boolean isPaymentDone) {


        if(isPaymentDone){
            binding.gstTv.getText().clear();
            binding.gstTv.setEnabled(false);
        }


        binding.gstConfirm.setEnabled(false);
        binding.gstConfirm.setBackground(getResources().getDrawable(R.drawable.grey_circle,null));

        binding.editAddress.setEnabled(false);
        binding.editAddress.setBackground(getResources().getDrawable(R.drawable.grey_circle,null));

        binding.editName.setEnabled(false);
        binding.editName.setBackground(getResources().getDrawable(R.drawable.grey_circle,null));


    }

    private ArrayList<AmcRejectionReasonModel> amcRejectionReasonList = new ArrayList<>();


    private void initObserver() {

        viewModel.whatsAppSaveLiveData.observe(this, responseList -> {

            whatsAppSaveBtnVisible(true);

            if(!responseList.isEmpty()){

                if(responseList.get(0).getMsg()!=null){
                    Toast.makeText(this, responseList.get(0).getMsg(), Toast.LENGTH_SHORT).show();
                }

                if("1".equalsIgnoreCase(responseList.get(0).getStatus())){
                    complaintMasterModel.setWhatsapp_no_flag("Y");
                    complaintMasterModel.setWhatsapp_no(binding.whatsMobileDSp2.getSelectedItem().toString());
                    binding.whatsappSaveBtn2.setVisibility(GONE);
                    binding.whatsAppPb2.setVisibility(GONE);
                }

            }else{
                Toast.makeText(this, "WhatsApp Save Response is Empty", Toast.LENGTH_SHORT).show();
            }

        });


        viewModel.gstInfoLiveData.observe(this, gstInfoDTOS -> {
            if(gstInfoDTOS.isEmpty()){
                Toast.makeText(this, "No Response Found: Contact to Admin", Toast.LENGTH_SHORT).show();
            }
            else{

                GstInfoDTO gstDetailResponse = gstInfoDTOS.get(0);

                if(gstDetailResponse!=null){

                    Toast.makeText(this, "msg: "+gstDetailResponse.getMsgg(), Toast.LENGTH_SHORT).show();

                    if("1".equalsIgnoreCase(gstDetailResponse.getStatus())){



                        if(gstDetailResponse.getGst_no()!=null && !gstDetailResponse.getGst_no().isEmpty()){
                            binding.originalGstTv.setText(gstDetailResponse.getGst_no());
                            binding.originalGstTv.setTextColor(getResources().getColor(R.color.black,null));
                        }else{
                            binding.originalGstTv.setText("No GST No. Found");
                            binding.originalGstTv.setTextColor(getResources().getColor(R.color.appRedColor,null));
                        }


                        binding.name.setText(gstDetailsList.get(0));
//                        binding.address.setText(gstDetailsList.get(1));
                        binding.address.setText(gstAddressList.get(binding.gstAddressSpinner.getSelectedItemPosition()).getAddress());
                        binding.city.setText(gstDetailsList.get(2));
                        binding.state.setText(gstDetailsList.get(3));

                        if(Constant.CUSTOMER_TYPE.equalsIgnoreCase(complaintMasterModel.getCustomer_type())){
                            complaintMasterModel.setCustomer_type(Constant.Corporate_TYPE);
                            binding.customerCatgry.setText(Constant.Corporate_TYPE);
                            binding.amcStatusSpinner.setSelection(0);
                        }
                        binding.gstAddressLty.setVisibility(GONE);

                        disableGSTEditOption(false);

                    }

                    binding.gstTv.getText().clear();

                }
                else{
                    Toast.makeText(this, "Response Found Null : Contact to Admin", Toast.LENGTH_SHORT).show();
                }



            }
        });

        viewModel.gstLiveData.observe(this, gstModel -> {

            if(binding.gstAddressLty.getVisibility()==VISIBLE){
                binding.gstAddressLty.setVisibility(GONE);
            }

            if(gstModel!=null){

                Toast.makeText(this, gstModel.getMsgg(), Toast.LENGTH_SHORT).show();

                if("1".equalsIgnoreCase(gstModel.getStatus())){


                    if(gstModel.getTradeName()!=null){
                        gstDetailsList.add(0,gstModel.getTradeName());

                    }else{
                        gstDetailsList.add(0,"");
                    }

                    if(gstModel.getPrincipalAddress()!=null){
                        gstDetailsList.add(1,gstModel.getPrincipalAddress());
                    }else{
                        gstDetailsList.add(1,"");
                    }


                    if(gstModel.getCityName()!=null){
                        gstDetailsList.add(2,gstModel.getCityName());

                    }else{
                        gstDetailsList.add(2,"");
                    }

                    if(gstModel.getStateName()!=null){
                        gstDetailsList.add(3,gstModel.getStateName());

                    }else{
                        gstDetailsList.add(3,"");
                    }


                    if(gstModel.getPincode()!=null){
                        gstDetailsList.add(4,gstModel.getPincode());
                    }else{
                        gstDetailsList.add(4,"");
                    }

                    gstDetailsList.add(5,gstModel.getCityId());
                    gstDetailsList.add(6,gstModel.getStateId());

                    //  binding.NAME1.setText(gstDetailsList.get(0));
                    //  binding.address1.setText(gstDetailsList.get(1));
                    //  binding.customerCity.setText(gstDetailsList.get(2)+", "+gstDetailsList.get(3));

                    //   binding.editAddress.setEnabled(false);
                    //   binding.editAddress.setBackground(getResources().getDrawable(R.drawable.grey_circle,null));

                    //   binding.editName.setEnabled(false);
                    //   binding.editName.setBackground(getResources().getDrawable(R.drawable.grey_circle,null));

                    if(gstModel.getAddressList()!=null && !gstModel.getAddressList().isEmpty() ){

                        GstDTO.AddressList model = new GstDTO.AddressList();
                        model.setAddress("Please Select");
                        gstAddressList.add(0, model);
                        gstAddressList.addAll(gstModel.getAddressList());

                        ArrayAdapter<GstDTO.AddressList> faultCodeSpinnerAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1,gstAddressList);
                        faultCodeSpinnerAdapter.setDropDownViewResource(R.layout.spinnertext);
                        binding.gstAddressSpinner.setAdapter(faultCodeSpinnerAdapter);

                    }

                    binding.gstConfirm.setEnabled(true);
                    binding.gstAddressLty.setVisibility(VISIBLE);
                    gstDetailsFlag = true;

                }
                else{
                    gstDetailsFlag = false;
                }

            }
            else{
                Toast.makeText(gpsTracker, "GST: No Response Found", Toast.LENGTH_SHORT).show();
                gstDetailsFlag = false;
            }

//            binding.gstConfirm.setEnabled(true);

        });

        viewModel.paymentItemLiveData.observe(this, paymentItem -> {
            if(!paymentItem.isEmpty()){
                FreezFieldsAfterPayment(paymentItem);
            }
        });

        viewModel.bankNameLiveData.observe(this, bankNameModelList -> {
            if(!bankNameModelList.isEmpty()){
                setbankNameAdapter(bankNameModelList);
            }
        });

        viewModel.paymentStatusLiveData.observe(this, paymentStatusList -> {

            if (!paymentStatusList.isEmpty()) {

                PaymentStatusDetailModel payStatusModel = paymentStatusList.get(0);

                if (payStatusModel != null && payStatusModel.getPaymentStatus() != null) {

                    isCard = false;
                    if (payStatusModel.getPaymentStatus().equalsIgnoreCase("CHARGED")) {

                        viewModel.setOnlinePaymentDone(true);
                        isPaymentStatusSuccessful = true;

                        binding.amcStatusSpinner.setSelection(1);
                        binding.amcStatusSpinner.setEnabled(false);

                        binding.radioNetBanking.setVisibility(GONE);
                        binding.radiocash.setVisibility(GONE);
                        binding.radioCheque.setVisibility(GONE);

                        binding.radioNetBanking.setEnabled(false);
                        binding.radiocash.setEnabled(false);
                        binding.radioCheque.setEnabled(false);

                        binding.radioGroup.setEnabled(false);
                        binding.radioCard.setChecked(true);

                        binding.paymentStatusUpdated.setText(getString(R.string.success));
                        binding.paymentStatusUpdated.setVisibility(VISIBLE);
                        int color = getResources().getColor(R.color.successfull_color);
                        binding.paymentStatusUpdated.setTextColor(color);


                        disableGSTEditOption(true);



                        showTransactionIdField(true);
                        binding.transactionId.setText(payStatusModel.getTxnId());
                        transactionDate = payStatusModel.getTxnDate();



                        viewModel.savePartAtTimeOfPay(complaintMasterModel.getJob_no());

                        if(payStatusModel.getPaymentMethod().equalsIgnoreCase(getResources().getString(R.string.paymentMethodCard))){

                            binding.radioupi.setEnabled(false);
                            binding.radioupi.setChecked(false);
                            binding.radioupi.setVisibility(GONE);

                            binding.radioCard.setChecked(true);
                            binding.radioCard.setVisibility(VISIBLE);

                            isCard = true;

                            selectedUPIPaymentDoneSaveModeUPI(getResources().getString(R.string.ByCard));

                        }
                        else{

                            binding.radioupi.setVisibility(VISIBLE);
                            binding.radioupi.setChecked(true);

                            binding.radioCard.setEnabled(false);
                            binding.radioupi.setVisibility(GONE);

                            selectedUPIPaymentDoneSaveModeUPI(getResources().getString(R.string.ByUPI));

                        }


                    }
                }else{
                    viewModel.setOnlinePaymentDone(false);
                    isPaymentStatusSuccessful = false;
                }
            }


        });

        viewModel.partnerTypeLiveData.observe(this,this::PartnerType);

        viewModel.amcRejectionLiveData.observe(this, amcRejectionReasonModels -> {
            amcRejectionReasonList.clear();
            amcRejectionReasonList.add(0,new AmcRejectionReasonModel("","Please Select"));

            if(!amcRejectionReasonModels.isEmpty()){
                amcRejectionReasonList.addAll(amcRejectionReasonModels);
            }

            addAdaptor();
        });

        viewModel.uploadSerialImgLiveData.observe(this, amcSerialImgResponses -> {
            if(!amcSerialImgResponses.isEmpty()){

                Toast.makeText(AMCEdit.this, "Serial Images Saved Successfully", Toast.LENGTH_SHORT).show();

                if (fileName1.equalsIgnoreCase ("") &&
                        fileName2.equalsIgnoreCase ("") &&
                        fileName3.equalsIgnoreCase ("") &&
                        serialFileName.equalsIgnoreCase ("") &&
                        signFileName.equalsIgnoreCase("")) {

                    viewModel.saveComplaint();
                    viewModel.setLoader(false);
                    saveBtnGONE(false);

                }else{

                    viewModel.uploadImg(DataSingleton.getInstance().getImgJsonArray());
                    viewModel.setLoader(false);

                }
            }
            else{
                Toast.makeText(AMCEdit.this, "Serial Images Response Empty", Toast.LENGTH_SHORT).show();
                viewModel.setLoader(false);
                saveBtnGONE(false);
            }
        });

        viewModel.uploadImgLiveDataCall.observe(this, amcSerialImgResponses -> {

            if (!amcSerialImgResponses.isEmpty()) {

                Toast.makeText(AMCEdit.this, "All Images Saved Successfully", Toast.LENGTH_SHORT).show();

               viewModel.saveComplaint();
                viewModel.setLoader(false);
                saveBtnGONE(false);

            }
            else{
                Toast.makeText(AMCEdit.this, "Images Response Empty ", Toast.LENGTH_SHORT).show();
                viewModel.setLoader(false);
                saveBtnGONE(false);
            }

        });

        viewModel.uploadPaymentImgLiveData.observe(this, amcSerialImgResponses -> {

            if (!amcSerialImgResponses.isEmpty()) {

                Toast.makeText(AMCEdit.this, "Payment Images Saved Successfully", Toast.LENGTH_SHORT).show();

                if (fileName1.equalsIgnoreCase ("") &&
                        fileName2.equalsIgnoreCase ("") &&
                        fileName3.equalsIgnoreCase ("") &&
                        serialFileName.equalsIgnoreCase ("") &&
                        signFileName.equalsIgnoreCase("")) {

                    viewModel.saveComplaint();

                    viewModel.setLoader(false);
                    saveBtnGONE(false);

                }else{
                    viewModel.uploadImg(DataSingleton.getInstance().getImgJsonArray());
                    viewModel.setLoader(false);
                }

            }
            else{

                Toast.makeText(AMCEdit.this, "Payment Images Response Empty", Toast.LENGTH_SHORT).show();
                viewModel.setLoader(false);
                saveBtnGONE(false);
            }
        });

        viewModel.amcCompSaveCall.observe(this, amcSaveCompResps -> {

            if (amcSaveCompResps!=null && !amcSaveCompResps.isEmpty()) {
                viewModel.setLoader(false);

                if(amcSaveCompResps.get(0).getStatus()!=null){

                    if ("1".equalsIgnoreCase(amcSaveCompResps.get(0).getStatus())) {

                        Toast.makeText(AMCEdit.this, "Complaint  Saved Successfully", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(this, AMCPending.class);
                        setResult(Constant.REFRESH_AMC, intent);
                        finish();

                    }
                    else{
                        Toast.makeText(AMCEdit.this, "Status: "+amcSaveCompResps.get(0).getStatus(), Toast.LENGTH_SHORT).show();
                        saveBtnGONE(false);
                    }

                }else{
                    if(amcSaveCompResps.get(0).getMsg()!=null){
                        Toast.makeText(AMCEdit.this, "Msg: "+amcSaveCompResps.get(0).getMsg(), Toast.LENGTH_SHORT).show();
                        saveBtnGONE(false);
                    }else{
                        Toast.makeText(AMCEdit.this, "Complaint can't save Status null : Contact to Admin", Toast.LENGTH_SHORT).show();
                        saveBtnGONE(false);
                    }

                }

            }
            else{
                Toast.makeText(AMCEdit.this, "Complaint can't save Response null or Empty : Contact to Admin", Toast.LENGTH_SHORT).show();
                viewModel.setLoader(false);
                saveBtnGONE(false);

            }


        });

        viewModel.getLoaderLiveData().observe(this, aBoolean -> {
            if(aBoolean) pDialog.show();
            else pDialog.dismiss();
        });

        viewModel.getMessageLiveData().observe(this, string -> {
            Toast.makeText(AMCEdit.this, string, Toast.LENGTH_SHORT).show();
            saveBtnGONE(false);
        });

        viewModel.cityStateLiveData.observe(this, cityStateList -> {
            if (cityStateList != null && !cityStateList.isEmpty()) {
                if(cityStateList.get(0).getErrorCode()!=null && "1".equalsIgnoreCase(cityStateList.get(0).getErrorCode())){
                    Toast.makeText(this, cityStateList.get(0).getMsg(), Toast.LENGTH_SHORT).show();
                }else {

                    pincodeSaveBtnVisiblity(true);
                    com.csplmrepair.microtek.data.model.CityStateModel model = cityStateList.get(0);

                    if (model.getCityName() != null && !model.getCityName().isEmpty()) {
                        binding.city.setText(model.getCityName());
                    }
                    if (model.getStateName() != null && !model.getStateName().isEmpty()) {
                        binding.state.setText(model.getStateName());
                    }
                    if (complaintMasterModel != null) {
                        if (model.getCityName() != null) complaintMasterModel.setCity(model.getCityName());
                        if (model.getStateName() != null) complaintMasterModel.setState(model.getStateName());
                    }
                    Toast.makeText(AMCEdit.this, "Location fetched successfully", Toast.LENGTH_SHORT).show();

                }

            }
        });

        viewModel.pincodeUpdateLiveData.observe(this, response -> {
            if (response != null && !response.isEmpty()) {
                complaintMasterModel.setPincode(binding.pincodeEd.getText().toString());
                findPincodeBtnVisibility();
                com.csplmrepair.microtek.data.model.SaveCompResp res = response.get(0);
                Toast.makeText(AMCEdit.this, res.getMsg() != null ? res.getMsg() : "Pincode updated successfully", Toast.LENGTH_SHORT).show();
            }
        });

    }

    private void findPincodeBtnVisibility() {

        if(complaintMasterModel!=null && (complaintMasterModel.getPincode().length()!=6 || complaintMasterModel.getCity().isEmpty() || complaintMasterModel.getState().isEmpty())){
            binding.btnFindPincode.setVisibility(VISIBLE);
        }
        else if(binding.pincodeEd.length()!=6 || binding.city.getText().toString().isEmpty() || binding.state.getText().toString().isEmpty()){
            binding.btnFindPincode.setVisibility(VISIBLE);
        }else{
            binding.btnFindPincode.setVisibility(GONE);
            pincodeSaveBtnVisiblity(false);
            binding.pincodeEd.setEnabled(false);
        }
    }

    private void showTransactionIdField(boolean b) {

        binding.transactionImageLayout.setVisibility(GONE);

        if(isPaymentStatusSuccessful){
            binding.transactionId.setVisibility(VISIBLE);
        }
        else{

            if(binding.radioNetBanking.isChecked() /*|| binding.radioCheque.isChecked()*/){
                if(binding.radioCheque.isChecked()){
                    binding.transactionImageTitle.setText("Cheque Image: ");
                }
                binding.transactionImageLayout.setVisibility(VISIBLE);
            }else{
                binding.transactionImageLayout.setVisibility(GONE);
            }

            if(b){
                binding.transactionId.setVisibility(VISIBLE);
            }else{
                binding.transactionId.setVisibility(GONE);
            }
        }

    }

    private void clearTransactionId() {

        if(!isPaymentStatusSuccessful){
            binding.transactionId.getText().clear();
        }


    }

    private void showPaymentGatewayBtn(boolean b){

        if(isPaymentStatusSuccessful){
            binding.dopayment.setVisibility(GONE);
        }
        else{
            if(b){
                binding.dopayment.setVisibility(VISIBLE);
            }else{
                binding.dopayment.setVisibility(GONE);
            }
        }
    }

    private  void setbankNameAdapter(List<BankNameModel> bankNameModelList){
        ArrayAdapter<BankNameModel> bankNameAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, bankNameModelList);
        bankNameAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.bankNameSpinner.setAdapter(bankNameAdapter);
    }

    private List<AmcPaymentItem> paymentDonePartList = new ArrayList<>() ;

    private void FreezFieldsAfterPayment(List<AmcPaymentItem> paymentItem) {

        paymentDonePartList.clear();
        paymentDonePartList.addAll(paymentItem);

        if(paymentItem!=null && !paymentItem.isEmpty()){

            AmcPaymentItem item = paymentItem.get(0);

            binding.amcAmt.setText(item.getTotalAmt());

            if(!item.getIsActualSap().isEmpty()){

                if(item.getIsActualSap().equalsIgnoreCase("No")){
                    binding.isActualRetailerSp.setSelection(0);
                    binding.isActualRetailerSp.setEnabled(false);

                }else{
                    binding.isActualRetailerSp.setSelection(1);
                    binding.isActualRetailerSp.setEnabled(false);
                }
            }

            if(!item.getPartnerNameVal().isEmpty()){
                binding.actualRetailerSapSp.setVisibility(GONE);
                binding.actualRetailerSapTv.setVisibility(VISIBLE);
                binding.actualRetailerSapTv.setText(item.getPartnerNameVal());
                binding.actualRetailerTypeTv.setText(item.getPartnerTypeName());
            }


            showPaymentGatewayBtn(false);
            binding.radioGroup.setEnabled(false);

            if(item.getCardCharges()!=null && !item.getCardCharges().isEmpty()) {
                viewModel.percentValue = Double.parseDouble(item.getCardCharges());
            }

        }


        if(isCard){
            binding.radioCard.setChecked(true);
            binding.radioCard.setVisibility(VISIBLE);

            binding.radioupi.setChecked(false);
            binding.radioupi.setVisibility(GONE);

        }else{
            binding.radioupi.setChecked(true);
            binding.radioupi.setVisibility(VISIBLE);

            binding.radioCard.setChecked(false);
            binding.radioCard.setVisibility(GONE);
        }


    }



    private void addAdaptor() {
        binding.engRejectionReasonLty.setVisibility(VISIBLE);
        ArrayAdapter<AmcRejectionReasonModel> amcRejectionReasonAdapter = new ArrayAdapter<>(this, R.layout.spinnertext, amcRejectionReasonList);
        amcRejectionReasonAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.engRejectionReason.setAdapter(amcRejectionReasonAdapter);

    }
    private ArrayList<PartnerTypeModel> partnerTypeList =new ArrayList<>();

    private void PartnerType(List<PartnerTypeModel> engPartnerTypeDealerModels) {
        if(engPartnerTypeDealerModels!=null){

            partnerTypeList.clear();

            PartnerTypeModel model=new PartnerTypeModel();
            model.setUserid("");
            model.setSapId("");
            model.setType("");
            model.setName("Please Select");

            partnerTypeList.add(0,model);
            partnerTypeList.addAll(engPartnerTypeDealerModels);


            ArrayAdapter<PartnerTypeModel> engPartnerTypeDealerAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, partnerTypeList);
            engPartnerTypeDealerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            binding.actualRetailerSapSp.setAdapter(engPartnerTypeDealerAdapter);


            if(complaintMasterModel!=null){
                if(!complaintMasterModel.getPartner_id().isEmpty()){
                    for(int i=0;i<partnerTypeList.size();i++){
                        if(partnerTypeList.get(i).getSapId().equalsIgnoreCase(complaintMasterModel.getPartner_id())){
                            binding.actualRetailerSapSp.setSelection(i);
                            break;
                        }
                    }
                }

            }

        }
    }
    private String getCashInHand() {

        if(binding.chargesCashHandLty.getVisibility()==GONE) return "";

        String totalAmt = "0.00";

        if(checkPaymentRadioBtn.equalsIgnoreCase(getString(R.string.ByCASH))){
            totalAmt = complaintMasterModel.getAmcOrignalAmt();
        }else{
            totalAmt =complaintMasterModel.getAmcAmount();
        }

        if(totalAmt.isEmpty() || totalAmt.startsWith("0") || totalAmt.startsWith("-")) return "";

        if(Double.parseDouble(totalAmt)<=1500) return "100";
        if(Double.parseDouble(totalAmt)>1500) return "200";


        return "";
    }


    private void finalAmtOnRadioSection() {

        if(!isPaymentStatusSuccessful){
            if(binding.radiocash.isChecked()){

                viewModel.percentValue = 0.00;
                binding.discountIdLty.setVisibility(VISIBLE);
                binding.discountPerLty.setVisibility(VISIBLE);
                binding.chargesCashHandLty.setVisibility(VISIBLE);

                String cash = getCashInHand();
                binding.chargesCashHand.setText(cash);

                binding.discountId.setText("No Discount Apply");
                binding.discountPer.setText("0.00");

                String totalAmt = complaintMasterModel.getAmcOrignalAmt();

                if(!totalAmt.isEmpty() && !cash.isEmpty() && !totalAmt.startsWith("0")){
                    Double totalCash = Double.parseDouble(totalAmt) + Double.parseDouble(cash);
                    String addCashInHandCharges = String.valueOf(totalCash);
                    binding.amcAmt.setText(addCashInHandCharges);
                }
                else{
                    binding.amcAmt.setText(complaintMasterModel.getAmcOrignalAmt());
                }


            }
            else if(binding.radioCard.isChecked() ){

                binding.chargesCashHandLty.setVisibility(GONE);
                binding.chargesCashHand.setText("0.00");

                binding.discountIdLty.setVisibility(VISIBLE);
                binding.discountPerLty.setVisibility(VISIBLE);

                if(complaintMasterModel.getDiscount_offerid().isEmpty()){
                    binding.discountId.setText("NA");
                }else{
                    binding.discountId.setText(complaintMasterModel.getDiscount_offerid());
                }
                if(complaintMasterModel.getDiscount_per().isEmpty()){
                    binding.discountPer.setText("NA");
                }else{
                    binding.discountPer.setText(complaintMasterModel.getDiscount_per()+"%");
                }

                String totalAmt = complaintMasterModel.getAmcAmount();

                if(totalAmt!=null && !totalAmt.isEmpty() && !totalAmt.startsWith("0")){
                    double addCardCharges = Utils.roundTo2Decimal(viewModel.addCardCharges(totalAmt));
                    //  String addCardCharges = String.valueOf(Utils.roundTo2Decimal(viewModel.addCardCharges(totalAmt)));
                    binding.amcAmt.setText(""+ addCardCharges);
                }
                else{
                    Toast.makeText(this, "Amount is not valid for card charges", Toast.LENGTH_SHORT).show();
                    binding.amcAmt.setText(totalAmt);
                }

            }
           else{


                binding.chargesCashHandLty.setVisibility(GONE);
                binding.amcAmt.setText(complaintMasterModel.getAmcAmount());

                binding.discountIdLty.setVisibility(VISIBLE);
                binding.discountPerLty.setVisibility(VISIBLE);

                if(complaintMasterModel.getDiscount_offerid().isEmpty()){
                    binding.discountId.setText("NA");
                }else{
                    binding.discountId.setText(complaintMasterModel.getDiscount_offerid());
                }
                if(complaintMasterModel.getDiscount_per().isEmpty()){
                    binding.discountPer.setText("NA");
                }else{
                    binding.discountPer.setText(complaintMasterModel.getDiscount_per()+"%");
                }

                viewModel.percentValue = 0.00;
                binding.chargesCashHand.setText("0.00");

            }
        }


    }
    private void paymentRadioGroupValidation(PaymentMode checkedRadioBtn){


        binding.transactionRemark.setVisibility(VISIBLE);

        switch(checkedRadioBtn){

            case BY_CASH:

                binding.radioupi.setChecked(false);
                binding.radiocash.setChecked(true);
                binding.radioNetBanking.setChecked(false);
                binding.radioCheque.setChecked(false);

                finalAmtOnRadioSection();

                clearTransactionId();
                showTransactionIdField(false);

                binding.tansactionImageView.setImageDrawable(null);
                binding.transactionImageLayout.setVisibility(GONE);

                binding.chequeNoEd.getText().clear();
                binding.chequeNoEd.setVisibility(GONE);

                binding.bankBranchNameLty.setVisibility(GONE);
                binding.bankNameLty.setVisibility(GONE);
                binding.bankNameEd.setVisibility(GONE);
                binding.bankIFSCCodeLty.setVisibility(GONE);

                showPaymentGatewayBtn(false);

                binding.transactionRemark.setVisibility(VISIBLE);


             break;

            case BY_UPI:

                selectedUPIMode();

                break;

            case BY_CARD:

                cardMode();

                break;

            case BY_CHEQUE:

                binding.radioupi.setChecked(false);
                binding.radiocash.setChecked(false);
                binding.radioNetBanking.setChecked(false);
                binding.radioCheque.setChecked(true);


                clearTransactionId();
                showTransactionIdField(false);

                binding.tansactionImageView.setImageDrawable(null);
                binding.transactionImageTitle.setText("Cheque Image: ");
                binding.transactionImageLayout.setVisibility(VISIBLE);

                binding.chequeNoEd.getText().clear();
                binding.chequeNoEd.setVisibility(VISIBLE);

                binding.bankNameLty.setVisibility(VISIBLE);
                binding.bankNameEd.setVisibility(GONE);
                binding.bankBranchNameLty.setVisibility(VISIBLE);
                binding.bankIFSCCodeLty.setVisibility(VISIBLE);


                binding.transactionRemark.setVisibility(VISIBLE);

                showPaymentGatewayBtn(false);

                finalAmtOnRadioSection();

                break;

            case BY_INTERNET_BANKING:

                binding.radioupi.setChecked(false);
                binding.radiocash.setChecked(false);
                binding.radioNetBanking.setChecked(true);
                binding.radioCheque.setChecked(false);

                showTransactionIdField(true);
                clearTransactionId();

                binding.tansactionImageView.setImageDrawable(null);
                binding.transactionImageTitle.setText("Transaction Image: ");
                binding.transactionImageLayout.setVisibility(VISIBLE);

                binding.chequeNoEd.getText().clear();
                binding.chequeNoEd.setVisibility(GONE);

                binding.bankBranchNameLty.setVisibility(GONE);
                binding.bankNameLty.setVisibility(GONE);
                binding.bankNameEd.setVisibility(GONE);
                binding.bankIFSCCodeLty.setVisibility(GONE);

                binding.transactionRemark.setVisibility(VISIBLE);

                showPaymentGatewayBtn(false);

                finalAmtOnRadioSection();

                break;

            default: {

                binding.radioupi.setChecked(false);
                binding.radiocash.setChecked(false);
                binding.radioNetBanking.setChecked(false);
                binding.radioCheque.setChecked(false);

                showTransactionIdField(false);
                clearTransactionId();

                binding.tansactionImageView.setImageDrawable(null);
                binding.transactionImageTitle.setText("Transaction Image: ");
                binding.transactionImageLayout.setVisibility(GONE);

                binding.chequeNoEd.getText().clear();
                binding.chequeNoEd.setVisibility(GONE);

                binding.bankBranchNameLty.setVisibility(GONE);
                binding.bankNameLty.setVisibility(GONE);
                binding.bankNameEd.setVisibility(GONE);
                binding.bankIFSCCodeLty.setVisibility(GONE);

                binding.transactionRemark.setVisibility(GONE);

                showPaymentGatewayBtn(false);

                finalAmtOnRadioSection();

                selectedUPIPaymentDoneSaveModeUPI("");

            }

        }

    }



    private void selectedUPIMode() {

        selectedUPIPaymentDoneSaveModeUPI(getString(R.string.ByUPI));

        binding.radioupi.setChecked(true);
        binding.radiocash.setChecked(false);
        binding.radioNetBanking.setChecked(false);
        binding.radioCheque.setChecked(false);

        finalAmtOnRadioSection();

        binding.chequeNoEd.getText().clear();
        binding.chequeNoEd.setVisibility(GONE);

        binding.bankNameLty.setVisibility(GONE);
        binding.bankNameEd.setVisibility(GONE);
        binding.bankBranchNameLty.setVisibility(GONE);
        binding.bankIFSCCodeLty.setVisibility(GONE);

        binding.transactionRemark.setVisibility(VISIBLE);


        showPaymentGatewayBtn(false);

        if(viewModel.isPaymentBuild()){

            if(isPaymentDoneCheck()){

                showPaymentGatewayBtn(false);

                showTransactionIdField(true);
            }else{

                showPaymentGatewayBtn(true);
                clearTransactionId();

                showTransactionIdField(false);
            }

            binding.tansactionImageView.setImageDrawable(null);
            binding.transactionImageLayout.setVisibility(GONE);

        }
        else{


            showPaymentGatewayBtn(false);

            clearTransactionId();

            showTransactionIdField(true);

            binding.transactionImageTitle.setText("Transaction Image: ");
            binding.tansactionImageView.setImageDrawable(null);
            binding.transactionImageLayout.setVisibility(VISIBLE);
        }
    }

    private void cardMode() {

        selectedUPIPaymentDoneSaveModeUPI(getString(R.string.ByCard));

        binding.radioupi.setChecked(false);
        binding.radioCard.setChecked(true);
        binding.radiocash.setChecked(false);
        binding.radioNetBanking.setChecked(false);
        binding.radioCheque.setChecked(false);

        finalAmtOnRadioSection();


        binding.chequeNoEd.getText().clear();
        binding.chequeNoEd.setVisibility(GONE);

        binding.bankNameLty.setVisibility(GONE);
        binding.bankNameEd.setVisibility(GONE);
        binding.bankBranchNameLty.setVisibility(GONE);
        binding.bankIFSCCodeLty.setVisibility(GONE);

        binding.transactionRemark.setVisibility(VISIBLE);


        showPaymentGatewayBtn(false);

        if(viewModel.isPaymentBuild()){

            if(isPaymentDoneCheck()){

                showPaymentGatewayBtn(false);

                showTransactionIdField(true);
            }else{

                showPaymentGatewayBtn(true);
                clearTransactionId();

                showTransactionIdField(false);
            }

            binding.tansactionImageView.setImageDrawable(null);
            binding.transactionImageLayout.setVisibility(GONE);

        }
        else{


            showPaymentGatewayBtn(false);

            clearTransactionId();

            showTransactionIdField(true);

            binding.transactionImageTitle.setText("Transaction Image: ");
            binding.tansactionImageView.setImageDrawable(null);
            binding.transactionImageLayout.setVisibility(VISIBLE);
        }
    }


    private boolean isPaymentDoneCheck() {
        return viewModel.isPaymentBuild() && paymentRadioBtn() && binding.dopayment.getVisibility()==GONE && binding.transactionId.getVisibility()==VISIBLE && !binding.transactionId.getText().toString().isEmpty();
    }

    private boolean paymentRadioBtn() {
        return binding.radioupi.isChecked() || binding.radioCard.isChecked();
    }

    private void updateRadioViews(boolean chequeVisibility,  boolean bankingVisibility,boolean cashVisibility,boolean chequeEnable,  boolean bankingEnable,boolean cashEnable){


        if(binding.radioupi.getVisibility()==GONE){
            binding.radioupi.setVisibility(VISIBLE);
        }

        if(!chequeVisibility){
            binding.radioCheque.setVisibility(GONE);
        }else if(binding.radioCheque.getVisibility()==GONE){
            binding.radioCheque.setVisibility(VISIBLE);
        }

        if(!bankingVisibility){
            binding.radioNetBanking.setVisibility(GONE);
        }else if(binding.radioNetBanking.getVisibility()==GONE){
            binding.radioNetBanking.setVisibility(VISIBLE);
        }

        if(!cashVisibility){
            binding.radiocash.setVisibility(GONE);
        }else if(binding.radiocash.getVisibility()==GONE){
            binding.radiocash.setVisibility(VISIBLE);
        }

        binding.radioNetBanking.setEnabled(bankingEnable);
        binding.radiocash.setEnabled(cashEnable);
        binding.radioCheque.setEnabled(chequeEnable);

    }

    private PaymentStatus anyPaymentActivity() {

        if(binding.paymentStatusUpdated.getVisibility()==GONE) return PaymentStatus.NOT_APPLICABLE;
        if(binding.paymentStatusUpdated.getText().toString().equalsIgnoreCase(getString(R.string.failed)))return PaymentStatus.PAYMENT_FAILED;
        if(binding.paymentStatusUpdated.getText().toString().equalsIgnoreCase(getString(R.string.success))) return PaymentStatus.PAYMENT_SUCCESSFUL;
        if(binding.paymentStatusUpdated.getText().toString().equalsIgnoreCase(getString(R.string.session_expire))) return PaymentStatus.PAYMENT_EXPIRE;

        return PaymentStatus.EMPTY;
    }

    private void initSelectedListener() {

        binding.bankNameSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                BankNameModel model = (BankNameModel)parent.getItemAtPosition(position);
                if(model.getName().equalsIgnoreCase("Other")){
                    binding.bankNameEd.setVisibility(VISIBLE);
                }else{
                    binding.bankNameEd.setVisibility(GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        binding.radioGroup.setOnCheckedChangeListener ((radioGroup, j) -> {

            RadioButton cashRB =  radioGroup.findViewById(radioGroup.getCheckedRadioButtonId ());
            checkPaymentRadioBtn = (String) cashRB.getText ();

            clearTransactionId();

            if(checkPaymentRadioBtn.equalsIgnoreCase(getString(R.string.ByCASH))){
                paymentRadioGroupValidation(PaymentMode.BY_CASH);
            }else if(checkPaymentRadioBtn.equalsIgnoreCase(getString(R.string.ByUPI))){
                paymentRadioGroupValidation(PaymentMode.BY_UPI);
            }else if(checkPaymentRadioBtn.equalsIgnoreCase(getString(R.string.ByCard))){
                paymentRadioGroupValidation(PaymentMode.BY_CARD);
            }else if(checkPaymentRadioBtn.equalsIgnoreCase(getString(R.string.ByCheque))){
                paymentRadioGroupValidation(PaymentMode.BY_CHEQUE);
            }else if(checkPaymentRadioBtn.equalsIgnoreCase(getString(R.string.ByNetBanking))){
                paymentRadioGroupValidation(PaymentMode.BY_INTERNET_BANKING);
            }

        });

        amcStatusSpinner.setOnItemSelectedListener (new AdapterView.OnItemSelectedListener () {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                selectedUPIPaymentDoneSaveModeUPI("");

                /*Approved By Microtek*/
                if(repairStatusList.get (amcStatusSpinner.getSelectedItemPosition ()).getStatus_id ().equals ("51")) {

                    if(viewModel.isPaymentBuild()){
                        allowDefaultPayMode();
                    }else{

                        showPaymentGatewayBtn(false);
                        selectedUPIMode();
                    }

                    paylay.setVisibility (VISIBLE);
                    binding.myCheckBox.setVisibility(VISIBLE);
                    binding.engRejectionReasonLty.setVisibility(GONE);
                }
                /*Reject*/
                else if(repairStatusList.get (amcStatusSpinner.getSelectedItemPosition ()).getStatus_id ().equals ("52")) {
                    viewModel.amcRejectionReason();
                    paylay.setVisibility (GONE);
                    binding.myCheckBox.setVisibility(GONE);

                }else {
                    paylay.setVisibility (GONE);
                    binding.myCheckBox.setVisibility(GONE);
                    binding.engRejectionReasonLty.setVisibility(GONE);
                   // paymentRadioGroupValidation(PaymentMode.NONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        binding.actualRetailerSapSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if(position==0){
                   // binding.tvPartnerTypeDetails.setText("");
                    binding.actualRetailerTypeTv.setText("");
                }
                else{
                    if(!partnerTypeList.isEmpty()){
                        String type =partnerTypeList.get(position).getType();
                        if(type.equalsIgnoreCase("1")){
                            binding.actualRetailerTypeTv.setText(Constant.DISTRIBUTOR);
                        }
                        else if(type.equalsIgnoreCase("2")){
                            binding.actualRetailerTypeTv.setText(Constant.DIRECT_DEALER);
                        }
                        else if(type.equalsIgnoreCase("3")){
                            binding.actualRetailerTypeTv.setText(Constant.RETAILER);
                        }
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        binding.isActualRetailerSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String item = (String) (parent.getItemAtPosition(position));

                if(item.equalsIgnoreCase("YES")){
                    binding.actualRetailerSapLty.setVisibility(GONE);
                    binding.actualRetailerTypeLty.setVisibility(GONE);
                }
                else{
                    binding.actualRetailerSapLty.setVisibility(VISIBLE);
                    binding.actualRetailerTypeLty.setVisibility(VISIBLE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void allowDefaultPayMode() {
        // Default UPI
        showPaymentGatewayBtn(true);
        selectedUPIPaymentDoneSaveModeUPI(getString(R.string.ByUPI));
        paymentRadioGroupValidation(PaymentMode.BY_UPI);
    }
    private void selectedUPIPaymentDoneSaveModeUPI(String paymentMode) {
        checkPaymentRadioBtn = paymentMode;
        //Toast.makeText(this, checkPaymentRadioBtn, Toast.LENGTH_SHORT).show();
        Log.d("TAGFGG","Ins mode:"+checkPaymentRadioBtn);
    }

    private void apiRequest() {
        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_AMC_DETAIL + Job, 0);
        attendence_status();
    }

    private void initComponent() {

        binding.includeTool.toolbarTitle.setText(getToolbarHeading("AMC",Job));

        sharedPrefs = new SharedPrefs (this);
        pDialog = new ProgressDialog (this);
        pDialog.setIndeterminate (false);
        pDialog.setMessage ("Getting Response....");
        pDialog.setCancelable(false);

        gpsTracker = new GPSTracker ();
        gpsTracker.setListener (this);
        gpsTracker.init (this);

        selectedId = binding.radioGroup.getCheckedRadioButtonId();

        dataSyncService = new DataSync (AMCEdit.this);
        DataSync.setSyncCallback (this);

        repairStatusList = new ArrayList<> ();
        RepairStatusModel repairStatusModel = new RepairStatusModel ();
        repairStatusModel.setStatus("Please Select");
        repairStatusModel.setStatus_id("");
        repairStatusList.add (0, repairStatusModel);

        ArrayAdapter<RepairStatusModel> reparStatusAdapter = new ArrayAdapter<> (this, R.layout.spinnertext, repairStatusList);
        reparStatusAdapter.setDropDownViewResource (android.R.layout.simple_spinner_dropdown_item);
        amcStatusSpinner.setAdapter(reparStatusAdapter);

        folder = new File (Environment.getExternalStoragePublicDirectory (Environment.DIRECTORY_PICTURES).getAbsolutePath()+"/"+ getResources().getString(R.string.dirName));
        if(!folder.exists ()) {
           folder.mkdir();
        }

        SimpleDateFormat sdf = new SimpleDateFormat ("ddMMyyyyHHmmss");
        String imageDate = sdf.format (new Date ());
        PATH = folder.getAbsolutePath () + File.separator + imageDate + Job;

        viewModel = getVm();

    }
    private boolean paymentItemJsonIsValid() {

        if(binding.amcStatusSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please Select AMC Status", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (complaintMasterModel.getAmcAmount().isEmpty() || complaintMasterModel.getAmcAmount().startsWith("0")) {
            Toast.makeText(this, "Invalid AMC Amount", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(binding.actualRetailerSapLty.getVisibility() ==VISIBLE && binding.actualRetailerSapSp.getSelectedItemPosition() == 0 ) {
            Toast.makeText(this, "Please Select Actual Retailer SAP", Toast.LENGTH_SHORT).show();
            return false;
        }




        return true;

    }



    private void getCloseJsonTest() {

        try
        {

            JSONObject jsonBeforeEncoded = new JSONObject();

            JSONObject paymentSaveJsonObj = getCompaintBaseJson();

          //  String random = UUID.randomUUID().toString();
            String random = Utils.generateUnixTimestamp();

            paymentSaveJsonObj.put("unique_flag",random);

            Log.d("TAGGGGGGGG","random= "+random);

            jsonBeforeEncoded.put("job_no",complaintMasterModel.getJob_no());
            jsonBeforeEncoded.put("order_amt",binding.amcAmt.getText().toString());
            jsonBeforeEncoded.put("cust_id",complaintMasterModel.getCust_id());
            jsonBeforeEncoded.put("cust_mobile",complaintMasterModel.getContact_no());
            jsonBeforeEncoded.put("job_detail_json",new JSONArray().put(paymentSaveJsonObj));

            String data =  jsonBeforeEncoded.toString();

            byte[] bytes = hexToBytes(sharedPrefs.getAppToken());

            String encodedJson = CryptoUtils.encryptAES(data,bytes);

            DataSingletonJson.getInstance().setSaveArray(encodedJson);

            upiPayment();

        }
        catch (Exception e) { Log.d("TESTTAG","Catch"+e.getMessage()); }

    }

    public static byte[] hexToBytes(String hex) {
        byte[] result = new byte[hex.length() / 2];
        for (int i = 0; i < hex.length(); i += 2) {
            result[i / 2] = (byte) Integer.parseInt(hex.substring(i, i + 2), 16);
        }
        return result;
    }

    private boolean doPaymentButtonVisibilityValid() {
        return viewModel.isPaymentBuild() && paymentRadioBtn() && binding.dopayment.getVisibility()==GONE ;
    }


    private final ArrayList<String> gstDetailsList = new ArrayList<>();

    private boolean gstDetailsFlag = false;

    public void showResponseCancelable(String title,String msg) {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(msg).setPositiveButton("OK", (dialog, id) -> {

            String address = gstDetailsList.get(1);

            if(binding.gstAddressSpinner.getSelectedItem()!=null){
                address =  binding.gstAddressSpinner.getSelectedItem().toString();
            }

            viewModel.saveGSTDetails(
                    complaintMasterModel.getJob_no(),
                    Constant.Corporate_TYPE,
                    binding.gstTv.getText().toString(),
                    gstDetailsList.get(0),
//                    gstDetailsList.get(1),
                    address,
                    gstDetailsList.get(2),
                    gstDetailsList.get(5),
                    gstDetailsList.get(3),
                    gstDetailsList.get(6),
                    gstDetailsList.get(4)
            );

            dialog.cancel();
        });
        AlertDialog alert = builder.create();
        alert.setTitle(title);
        alert.show();
    }

    private void initListener() {

        binding.whatsappSaveBtn2.setOnClickListener(view -> {

            if(whatsAppMobileSaveValid()){
                whatsAppSaveBtnVisible(false);
                viewModel.saveWhatsAppNumber(
                        complaintMasterModel.getJob_no(),
                        sharedPrefs.getEngId(),
                        "",
                        "",
                        "",
                        binding.whatsMobileDSp2.getSelectedItem().toString(),
                        "Y"
                );
            }
        });



        binding.btnFindPincode.setOnClickListener(v -> {

            pincodeSaveBtnVisiblity(false);
            String pincode = binding.pincodeEd.getText().toString().trim();
            if(pincode.isEmpty()){
                Toast.makeText(this, "Pincode can't be empty", Toast.LENGTH_SHORT).show();
            }else if(pincode.length()!=6){
                Toast.makeText(this, "Invalid Pincode length shoulb be 6", Toast.LENGTH_SHORT).show();
            }else{
                viewModel.fetchLocationByPincode(pincode);
            }
        });

        binding.btnSavePincode.setOnClickListener(v -> {
            String pincode = binding.pincodeEd.getText().toString().trim();

            if(pincode.isEmpty()){
                Toast.makeText(this, "Pincode can't be empty", Toast.LENGTH_SHORT).show();
            }else if(pincode.length()!=6){
                Toast.makeText(this, "Invalid Pincode length shoulb be 6", Toast.LENGTH_SHORT).show();
            }else {
                String type = "AMC";
                String docNo = complaintMasterModel != null ? complaintMasterModel.getJob_no() : "";
                String custId = complaintMasterModel != null ? complaintMasterModel.getCust_id() : "";
                String state = complaintMasterModel != null && complaintMasterModel.getState() != null ? complaintMasterModel.getState() : "";
                String city = complaintMasterModel != null && complaintMasterModel.getCity() != null ? complaintMasterModel.getCity() : "";
                String eid = sharedPrefs != null ? sharedPrefs.getEngId() : "";
                viewModel.updateCustomerPincode(type, docNo, custId, pincode, state, city, eid, "", "", "");
            }
        });

        binding.gstConfirm.setOnClickListener(v -> {
            if(!gstDetailsFlag || binding.gstTv.getText().length()!=15){
                Toast.makeText(this, "Invalid GST No...", Toast.LENGTH_SHORT).show();
            }else if(binding.name.getText().toString().isEmpty() || binding.address.getText().toString().isEmpty() || binding.city.getText().toString().isEmpty()){
                Toast.makeText(this, "Invalid GST Details: verify name,address,city", Toast.LENGTH_SHORT).show();
            }else if(binding.gstAddressLty.getVisibility()==VISIBLE && binding.gstAddressSpinner.getSelectedItemPosition()==0){
                Toast.makeText(AMCEdit.this, "Please Select GST Address First..", Toast.LENGTH_SHORT).show();
            }
            else{


                if(Constant.CUSTOMER_TYPE.equalsIgnoreCase(complaintMasterModel.getCustomer_type())){
                    showResponseCancelable("Are you sure?","The entered GST number and displayed GST details are valid. I would like to change the customer category from Customer to Corporate.");
                }
                else{
                    String address = gstDetailsList.get(1);

                    if(binding.gstAddressSpinner.getSelectedItem()!=null){
                        address =  binding.gstAddressSpinner.getSelectedItem().toString();
                    }

                    viewModel.saveGSTDetails(
                            complaintMasterModel.getJob_no(),
                            complaintMasterModel.getCustomer_type(),
                            binding.gstTv.getText().toString(),
                            gstDetailsList.get(0),
//                            gstDetailsList.get(1),
                            address,
                            gstDetailsList.get(2),
                            gstDetailsList.get(5),
                            gstDetailsList.get(3),
                            gstDetailsList.get(6),
                            gstDetailsList.get(4)
                    );

                }
            }
        });

        binding.gstTv.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
               /* if(count==0){

                    if(s.length()==14 && gstDetailsFlag){
                        gstDialogBox();
                    }

                }*/
            }

            @Override
            public void afterTextChanged(Editable s) {

                if(s.length()==15){
                    viewModel.validateGST(s.toString());
                }else{
                    binding.gstConfirm.setEnabled(false);
                    binding.gstAddressLty.setVisibility(GONE);
                }

            }
        });

        binding.transactionId.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if(s.toString().isEmpty() && doPaymentButtonVisibilityValid()){
                    showPaymentGatewayBtn(true);
                }
            }
        });

        binding.dopayment.setOnClickListener(view -> {
            if(paymentItemJsonIsValid()){
                getCloseJsonTest();
            }

        });

        initCameraGalleryListener();

        binding.myCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
             result = isChecked ? Constant.YES : Constant.No;
        });

        findViewById(R.id.toolbar_back).setOnClickListener (view -> onBackPressed ());

        binding.editAddress.setOnClickListener(v -> {
            editDetails(EditCustomer.ADDRESS);
        });

        binding.editName.setOnClickListener(v -> {
            if(registerCustomerValid()){
                editDetails(EditCustomer.REGISTER);
            }else{
                editDetails(EditCustomer.NAME);
            }

        });

        alert.setOnClickListener(view -> {
            flagSerialNumberImageMandatory = true;
            myAlert = new MyAlert();
            myAlert.setListener (this);
            myAlert.show (getFragmentManager (), "");
            Bundle bundle = new Bundle ();
            bundle.putString ("serial_no", srNo.getText ().toString ().trim ());
            myAlert.setArguments (bundle);
        });

        bt_get_location.setOnClickListener ((View v) -> getLocation ());

        save_btn.setOnClickListener (view -> {
            saveBtnGONE(true);

            if (!validateCustomerDetails()) {
                saveBtnGONE(false);
                return;
            }

            if(amcStatusSpinner.getSelectedItemPosition () == 0) {
                saveBtnGONE(false);
                Toast.makeText (getApplicationContext (), "Please Select AMC Status.", Toast.LENGTH_SHORT).show ();
                return;
            }

            if(binding.actualRetailerSapLty.getVisibility()==VISIBLE && binding.actualRetailerSapSp.getVisibility()==VISIBLE && binding.actualRetailerSapSp.getSelectedItemPosition()==0 ) {
                saveBtnGONE(false);
                Toast.makeText (getApplicationContext (), "Please select actual partner SAP", Toast.LENGTH_SHORT).show ();
                return;
            }

            if (complainRemarks.getText().toString().isEmpty()) {
                saveBtnGONE(false);
                Toast.makeText(getApplicationContext (), "Please Enter Remark.", Toast.LENGTH_SHORT).show ();
                return;
            }

            if (!Validate.remarkValidation(complainRemarks.getText().toString())) {
                NotifyUserUtils.showResponse(this,Validate.msg,"Invalid Remark");
                saveBtnGONE(false);
                return ;
            }

            if ((location_job.getText().toString().trim().isEmpty())) {
                saveBtnGONE(false);
                Toast.makeText (getApplicationContext (), "Please Mark location", Toast.LENGTH_SHORT).show ();
                return;
            }


            int pos = amcStatusSpinner.getSelectedItemPosition();
            String statusId = repairStatusList.get(pos).getStatus_id();

            if (statusId.equals("500")) {

                if (amcApprovalValidation()) {
                    prepareJson(Constant.ACM_APPROVAL);
                } else {
                    saveBtnGONE(false);

                }
            }
            else if (statusId.equals("51")) {


                if (engApprovalValidate()) {
                    prepareJson(Constant.ENG_ACM_APPROVAL);
                } else {
                    saveBtnGONE(false);

                }
            }
            else if (statusId.equals("52")) {

                if (binding.engRejectionReasonLty.getVisibility() == View.VISIBLE
                        && binding.engRejectionReason.getSelectedItemPosition() == 0) {

                    Toast.makeText(this,
                            "Please Select Rejection Reason",
                            Toast.LENGTH_SHORT).show();

                    saveBtnGONE(false);
                    return;
                }

                saveBtnGONE(true);
                prepareJson(Constant.ENG_ACM_REJECTED);
            }

        });

    }


    private boolean whatsAppMobileSaveValid() {

        if(binding.whatsMobileDSp2.getSelectedItemPosition()==0){
            Toast.makeText(this, "Please select WhatsApp Mobile", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }


    private void whatsAppSaveBtnVisible(boolean b) {
        if(b){
            binding.whatsappSaveBtn2.setVisibility(VISIBLE);
            binding.whatsAppPb2.setVisibility(GONE);
        }else{

            binding.whatsappSaveBtn2.setVisibility(GONE);
            binding.whatsAppPb2.setVisibility(VISIBLE);
        }
    }

    private boolean validateCustomerDetails() {

        String name = ValidationManagerKt.validateName(binding.name.getText().toString());

        String phone = ValidationManagerKt.isPhoneValid(binding.phone.getText().toString());

        String address = ValidationManagerKt.validateAddress(binding.address.getText().toString());

        if (!name.isEmpty()) {
            Toast.makeText(this, "Invalid Name:\n" + name, Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!phone.isEmpty()) {
            Toast.makeText(this, "Invalid Phone:\n" + phone, Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!address.isEmpty()) {
            Toast.makeText(this, "Invalid Address:\n" + address, Toast.LENGTH_SHORT).show();
            return false;
        }

        ValidationResult pincodeResult = ValidationManagerKt.validatePinCode(binding.pincodeEd.getText().toString());

        if (pincodeResult instanceof ValidationResult.Invalid) {

            ValidationResult.Invalid invalid =
                    (ValidationResult.Invalid) pincodeResult;

            Toast.makeText(this, invalid.getMessage(), Toast.LENGTH_SHORT).show();
            return false;
        }

        if (binding.city.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Invalid City", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (binding.state.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Invalid State", Toast.LENGTH_SHORT).show();
            return false;
        }
        if(binding.address.getText().toString().isEmpty() || binding.address.getText().toString().startsWith("FSE Please update customer address during FRT")){
            Toast.makeText(this, "Customer Address cannot be blank.", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(binding.name.getText().toString().isEmpty() || binding.name.getText().toString().startsWith(Constant.FRT_EDITABLE)){
            Toast.makeText(this, "Customer name cannot be blank.", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (binding.whatsAppSpinnerLty2.getVisibility() == VISIBLE  && complaintMasterModel.getWhatsapp_no().isEmpty()){
            Toast.makeText(this, "Please save WhatsApp Number", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void pincodeSaveBtnVisiblity(boolean b) {
        if(b){
            binding.btnSavePincode.setVisibility(VISIBLE);
        }else{
            binding.btnSavePincode.setVisibility(GONE);
        }

    }
    private boolean getLatLngFromAddress() {

        Geocoder geocoder = new Geocoder(this, Locale.getDefault());

        try {

            List<Address> addresses = geocoder.getFromLocationName(binding.address.getText().toString(), 1);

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

    private void getCloseJson() {

        JSONObject closeJsonObject = null;
        try
        {
            closeJsonObject = getCompaintBaseJson();
            String saveJson = new JSONArray().put(closeJsonObject).toString();
            DataSingletonJson.getInstance().setSaveArray(saveJson);
            upiPayment();
        }
        catch (Exception e) {

        }

    }

    private JSONObject getCompaintBaseJson() {

        JSONObject pendingObj = new JSONObject();

        try{

            addKey(pendingObj, "amcid", complaintMasterModel.getJob_no ());
            addKey(pendingObj, "app_version",VERSION_NAME);
            addKey(pendingObj, "name",complaintMasterModel.getName ());
            addKey(pendingObj, "location_code",complaintMasterModel.getLocation_code ());
            addKey(pendingObj,"eid",sharedPrefs.getEngId());
            addKey(pendingObj,"remark",complainRemarks.getText ().toString ());
            addKey(pendingObj,"latitude",String.valueOf (lat));
            addKey(pendingObj,"longitude",String.valueOf (lon));
            addKey(pendingObj,"location_address",location_job.getText ().toString ());
            addKey(pendingObj,"amcStatus",repairStatusList.get (amcStatusSpinner.getSelectedItemPosition ()).getStatus_id ());
            addKey(pendingObj,"paymentDetail",paymentJson(false));

            pendingObj.put("totalAmt",binding.amcAmt.getText());
            pendingObj.put("cash_handle_charg","");

            addKey(pendingObj,"path_img","");
            addKey(pendingObj,"path_img1","");
            addKey(pendingObj,"path_img2","");

            if(binding.engRejectionReasonLty.getVisibility() == VISIBLE){
                addKey(pendingObj,"eng_rej_reason",amcRejectionReasonList.get(binding.engRejectionReason.getSelectedItemPosition()).getName());
            }else{
                addKey(pendingObj,"eng_rej_reason",fileName3);
            }

            addKey(pendingObj,"path_img_serial","");
            addKey(pendingObj,"product_img","");
            addKey(pendingObj,"invoice_img","");
            addKey(pendingObj,"pcb_path","");
            addKey(pendingObj,"payment_path","");


            addKey(pendingObj,"sign_path","");
            addKey(pendingObj,"sign_permission","");


            if(!partnerTypeList.isEmpty()){
                String partnerid = partnerTypeList.get(binding.actualRetailerSapSp.getSelectedItemPosition()).getSapId();
                pendingObj.put("isActualSap",binding.isActualRetailerSp.getSelectedItem().toString());
                pendingObj.put("actualRetailerSapId",partnerid);
            }else{
                pendingObj.put("isActualSap","");
                pendingObj.put("actualRetailerSapId","");
            }


        }catch (Exception ee){}

        return pendingObj;
    }

    void upiPayment() {
        Intent intent = new Intent(this, DoPaymentPreview.class);
        intent.putExtra("name",binding.name.getText().toString());
        intent.putExtra("mobile",complaintMasterModel.getContact_no());
        intent.putExtra("jobNo",complaintMasterModel.getJob_no());
        intent.putExtra("paymentMode",checkPaymentRadioBtn);
        intent.putExtra("customerId",complaintMasterModel.getCust_id());
        intent.putExtra("total_amt",binding.amcAmt.getText().toString());
        intent.putExtra("additional_amt","");

        startActivityForResult(intent,Constant.PENDING_RETURN); //@kajalTesting18
    }

    private boolean registerCustomerValid() {
        return complaintMasterModel.getName().equalsIgnoreCase(Constant.REGISTER_CUSTOMER) ||
                complaintMasterModel.getName().equalsIgnoreCase(Constant.REGISTER_CUSTOMER2);
    }

    private void saveBtnGONE(boolean b) {

        if(b){
            save_btn.setVisibility(GONE);
            save_btn_pd.setVisibility(VISIBLE);
            save_btn.setEnabled(false);
            pDialog.show();
        }else{
            save_btn.setVisibility(VISIBLE);
            save_btn_pd.setVisibility(GONE);
            save_btn.setEnabled(true);
            pDialog.dismiss();
        }
    }

    private void prepareJson(String acmApproval) {

        JSONObject saveJsonObject = new JSONObject();
        JSONObject imgJsonObject = new JSONObject();
        JSONObject serialImgJsonObject = new JSONObject();
        JSONObject paymentImgJsonObject = new JSONObject();

        try{

            if(viewModel.isPaymentBuild() && acmApproval.equalsIgnoreCase(Constant.ENG_ACM_APPROVAL) && paymentRadioBtn()){
                viewModel.getPaymentStatus(complaintMasterModel.getJob_no());
            }

            JSONObject paymentJson = new JSONObject();

            if(acmApproval.equalsIgnoreCase(Constant.ACM_APPROVAL)){

                if(complaintMasterModel.getSr_img_flag().equalsIgnoreCase("False") &&
                        complaintMasterModel.getInv_img_flag().equalsIgnoreCase("False") &&
                        complaintMasterModel.getPrd_img_flag().equalsIgnoreCase("False")){

                    serialImgJsonObject.put("job_no",Job);

                    if(complaintMasterModel.getSr_img_flag().equalsIgnoreCase("True")){

                        serialImgJsonObject.put("fileName",complaintMasterModel.getSr_img_path());
                        serialImgJsonObject.put("encodedString","");

                    }
                    else if(encodedStrSerial!=null && !encodedStrSerial.isEmpty()){
                        addKey(serialImgJsonObject,"fileName", "encodedString",serialFileName, encodedStrSerial);

                    }
                    else{
                        addKey(serialImgJsonObject,"fileName", "encodedString","", "");

                    }

                    if(complaintMasterModel.getPrd_img_flag().equalsIgnoreCase("True")){

                        serialImgJsonObject.put("fileName1",complaintMasterModel.getPrd_img_path());
                        serialImgJsonObject.put("encodedString1","");

                    }
                    else if(DataSingleton.getInstance().encodedMap.get(CGName.PRO_IMG)!=null){

                        Log.d("TestingAMC","Product Img from Camera:"+DataSingleton.getInstance().encodedMap.get(CGName.PRO_IMG));
                        Log.d("TestingAMC","Product Img from Camera:"+DataSingleton.getInstance().encodedMap);

                        addKey(serialImgJsonObject,"fileName1", "encodedString1",productImagePath,DataSingleton.getInstance().encodedMap.get(CGName.PRO_IMG));

                    }
                    else{
                        addKey(serialImgJsonObject,"fileName1", "encodedString1","", "");

                    }


                    if(complaintMasterModel.getInv_img_flag().equalsIgnoreCase("True")){

                        serialImgJsonObject.put("fileName2",complaintMasterModel.getInv_img_path());
                        serialImgJsonObject.put("encodedString2","");

                    }
                    else if(DataSingleton.getInstance().encodedMap.get(CGName.INVOICE_IMG)!=null){
                        addKey(serialImgJsonObject,"fileName2", "encodedString2",invoiceImagePath,
                                Objects.requireNonNull(DataSingleton.getInstance().encodedMap.getOrDefault(CGName.INVOICE_IMG, "")));

                    }
                    else{
                        addKey(serialImgJsonObject,"fileName2", "encodedString2","", "");

                    }

                    DataSingleton.getInstance().setSerialJson(new JSONArray().put(serialImgJsonObject).toString());
                }

            }

            if(acmApproval.equalsIgnoreCase(Constant.ENG_ACM_APPROVAL)){

                if(!viewModel.isPaymentBuild() && paymentRadioBtn()){

                    paymentImgJsonObject.put("job_no",Job);

                    if(DataSingleton.getInstance().encodedMap.get(CGName.TRANSACTION)==null){
                        addKey(paymentImgJsonObject,"fileName_payment","encodedString_payment","","");

                    }else{
                        addKey(paymentImgJsonObject,"fileName_payment","encodedString_payment",transactionImagePath, Objects.requireNonNull(DataSingleton.getInstance().encodedMap.get(CGName.TRANSACTION)));
                    }


                }
                else if(binding.radioCheque.isChecked() || binding.radioNetBanking.isChecked()){

                    paymentImgJsonObject.put("job_no",Job);

                    if(DataSingleton.getInstance().encodedMap.get(CGName.TRANSACTION)==null){
                        addKey(paymentImgJsonObject,"fileName_payment","encodedString_payment","","");

                    }else{
                        addKey(paymentImgJsonObject,"fileName_payment","encodedString_payment",transactionImagePath, Objects.requireNonNull(DataSingleton.getInstance().encodedMap.get(CGName.TRANSACTION)));
                    }


                }

                DataSingleton.getInstance().setPaymentJson(new JSONArray().put(paymentImgJsonObject).toString());

                paymentJson = paymentJson(true);

            }


            /* Img  Json */

            imgJsonObject.put("job_no",Job);


            if(complaintMasterModel.getSr_img_flag().equalsIgnoreCase("True")){
                imgJsonObject.put("fileName",complaintMasterModel.getSr_img_path());
                imgJsonObject.put("encodedString","");
            }
            else if(encodedStrSerial!=null && !encodedStrSerial.isEmpty()){
                addKey(imgJsonObject,"fileName", "encodedString",serialFileName, encodedStrSerial);
            }
            else{
               addKey(imgJsonObject,"fileName", "encodedString","", "");
            }


           addKey(imgJsonObject,"fileName1", "encodedString1", fileName1, encodedStr1);
           addKey(imgJsonObject,"fileName2", "encodedString2", fileName2, encodedStr2);
           addKey(imgJsonObject,"fileName3", "encodedString3", fileName3, encodedStr3);


            if(DataSingleton.getInstance().encodedMap.get(CGName.PCB_IMG)!=null){
               addKey(imgJsonObject,"fileName4", "encodedString4",pcbImagePath, Objects.requireNonNull(DataSingleton.getInstance().encodedMap.get(CGName.PCB_IMG)));
            }
            else{
               addKey(imgJsonObject,"fileName4", "encodedString4","","");

            }

            if(DataSingleton.getInstance().encodedMap.get(CGName.SIGN_GL)!=null && !DataSingleton.getInstance().encodedMap.get(CGName.SIGN_GL).isEmpty()){
               addKey(imgJsonObject,"fileName5", "encodedString5",signFileName, Objects.requireNonNull(DataSingleton.getInstance().encodedMap.get(CGName.SIGN_GL)));
            }else if(encodedStrSign!=null && !encodedStrSign.isEmpty()){
                addKey(imgJsonObject,"fileName5", "encodedString5",signFileName,encodedStrSign);
            }else{
               addKey(imgJsonObject,"fileName5", "encodedString5","","");
            }

            DataSingleton.getInstance().setImgJsonArray(new JSONArray().put(imgJsonObject).toString());

            /* Save Json */

            addKey(saveJsonObject, "amcid", complaintMasterModel.getJob_no ());
            addKey(saveJsonObject, "app_version",VERSION_NAME);
            addKey(saveJsonObject, "name",complaintMasterModel.getName ());
            addKey(saveJsonObject, "location_code",complaintMasterModel.getLocation_code ());
            addKey(saveJsonObject,"eid",sharedPrefs.getEngId());
            addKey(saveJsonObject,"remark",complainRemarks.getText ().toString ());
            addKey(saveJsonObject,"latitude",String.valueOf (lat));
            addKey(saveJsonObject,"longitude",String.valueOf (lon));
            addKey(saveJsonObject,"location_address",location_job.getText ().toString ());

            addKey(saveJsonObject,"amcStatus",repairStatusList.get (amcStatusSpinner.getSelectedItemPosition ()).getStatus_id ());

            addKey(saveJsonObject,"paymentDetail",paymentJson);

            addKey(saveJsonObject,"path_img",fileName1);
            addKey(saveJsonObject,"path_img1",fileName2);
            addKey(saveJsonObject,"path_img2",fileName3);

            if(binding.engRejectionReasonLty.getVisibility() == VISIBLE){
                addKey(saveJsonObject,"eng_rej_reason",amcRejectionReasonList.get(binding.engRejectionReason.getSelectedItemPosition()).getName());
            }else{
                addKey(saveJsonObject,"eng_rej_reason",fileName3);
            }


            if(complaintMasterModel.getSr_img_flag().equalsIgnoreCase("True")){
                addKey(saveJsonObject, "path_img_serial",complaintMasterModel.getSr_img_path());
            }else if(serialFileName!=null && !serialFileName.isEmpty()){
                addKey(saveJsonObject,"path_img_serial",serialFileName);
            }else{
               addKey(saveJsonObject,"path_img_serial","");
            }

            if(complaintMasterModel.getPrd_img_flag().equalsIgnoreCase("True")){
                addKey(saveJsonObject, "product_img",complaintMasterModel.getPrd_img_path());
            }else if(productImagePath!=null && !productImagePath.isEmpty()){
                addKey(saveJsonObject,"product_img",productImagePath);
            }else{
                addKey(saveJsonObject,"product_img","");
            }

            if(complaintMasterModel.getInv_img_flag().equalsIgnoreCase("True")){
              addKey(saveJsonObject, "invoice_img",complaintMasterModel.getInv_img_path());
            }else if(invoiceImagePath!=null && !invoiceImagePath.isEmpty()){
                addKey(saveJsonObject,"invoice_img",invoiceImagePath);
            }else{
               addKey(saveJsonObject,"invoice_img","");
            }

            if(pcbImagePath!=null){
               addKey(saveJsonObject,"pcb_path",pcbImagePath);
            }

            if(transactionImagePath!=null && !transactionImagePath.isEmpty()){
              addKey(saveJsonObject,"payment_path",transactionImagePath);
            }

            if(signFileName!=null && !signFileName.isEmpty()){
              addKey(saveJsonObject,"sign_path",signFileName);
            }

            addKey(saveJsonObject,"sign_permission",result);

            if(paymentRadioBtn()){

                saveJsonObject.put("bank_name","");
                saveJsonObject.put("ifsc_code","");
                saveJsonObject.put("branch_name","");

                saveJsonObject.put("trn_no",binding.transactionId.getText().toString());

                if(viewModel.isPaymentBuild()){
                    saveJsonObject.put("txn_date",transactionDate);
                }else{
                    saveJsonObject.put("txn_date",binding.realTime.getText());
                }


            }
            else if(binding.radiocash.isChecked()){

                saveJsonObject.put("bank_name","");
                saveJsonObject.put("ifsc_code","");
                saveJsonObject.put("branch_name","");

                saveJsonObject.put("trn_no","");
                saveJsonObject.put("txn_date",binding.realTime.getText());

            }
            else if(binding.radioNetBanking.isChecked()){

                saveJsonObject.put("bank_name","");
                saveJsonObject.put("ifsc_code","");
                saveJsonObject.put("branch_name","");

                saveJsonObject.put("trn_no",binding.transactionId.getText().toString());
                saveJsonObject.put("txn_date",binding.realTime.getText());

            }
            else if(binding.radioCheque.isChecked()){

                if(binding.bankNameSpinner.getVisibility()==VISIBLE && !isOther(binding.bankNameSpinner.getSelectedItem().toString())){
                    saveJsonObject.put("bank_name",binding.bankNameSpinner.getSelectedItem());
                }else if(binding.bankNameEd.getVisibility()==VISIBLE && isOther(binding.bankNameSpinner.getSelectedItem().toString())){
                    saveJsonObject.put("bank_name",binding.bankNameEd.getText());
                }
                saveJsonObject.put("ifsc_code",binding.bankIFSCCode.getText());
                saveJsonObject.put("branch_name",binding.bankbranchName.getText());

                saveJsonObject.put("trn_no",binding.chequeNoEd.getText().toString());
                saveJsonObject.put("txn_date",binding.realTime.getText());

            }
            else{

                saveJsonObject.put("bank_name","");
                saveJsonObject.put("ifsc_code","");
                saveJsonObject.put("branch_name","");

                saveJsonObject.put("trn_no","");
                saveJsonObject.put("txn_date","");
            }

            saveJsonObject.put("totalAmt",binding.amcAmt.getText());
            saveJsonObject.put("cash_handle_charg",binding.chargesCashHand.getText());


            if(binding.actualRetailerSapSp.getVisibility()==VISIBLE){
                if(!partnerTypeList.isEmpty()){
                    String partnerid = partnerTypeList.get(binding.actualRetailerSapSp.getSelectedItemPosition()).getSapId();

                    saveJsonObject.put("isActualSap",binding.isActualRetailerSp.getSelectedItem().toString());
                    saveJsonObject.put("actualRetailerSapId",partnerid);

                }else{
                    saveJsonObject.put("isActualSap","");
                    saveJsonObject.put("actualRetailerSapId","");
                }
            }
            else{
                saveJsonObject.put("isActualSap",binding.isActualRetailerSp.getSelectedItem().toString());
                saveJsonObject.put("actualRetailerSapId",binding.actualRetailerSapTv.getText().toString());
            }


            if(viewModel.isPaymentBuild() && acmApproval.equalsIgnoreCase(Constant.ENG_ACM_APPROVAL)){
                if(paymentRadioBtn() && !viewModel.getOnlinePaymentDone()){

                    showPaymentGatewayBtn(true);
                    showResponse("Make Payment",getResources().getString(R.string.transaction_missing_on_closer_msg));
                    return;
                }
            }



            DataSingleton.getInstance().setSavejsonArray(new JSONArray().put(saveJsonObject).toString());

            /* Call API*/
        //   saveBtnGONE(false); // @kajalcomment


            // uncomment
            if(acmApproval.equalsIgnoreCase(Constant.ACM_APPROVAL)){

                if(complaintMasterModel.getSr_img_flag().equalsIgnoreCase("False") &&
                        complaintMasterModel.getInv_img_flag().equalsIgnoreCase("False") &&
                        complaintMasterModel.getPrd_img_flag().equalsIgnoreCase("False")){
                    viewModel.uploadSerialImg();
                }else{
                    viewModel.uploadImg(DataSingleton.getInstance().getImgJsonArray());
                }

            }
            else if(acmApproval.equalsIgnoreCase(Constant.ENG_ACM_APPROVAL)){
                if(binding.radioCheque.isChecked() || binding.radioNetBanking.isChecked()){
                    viewModel.uploadPaymentImg();
                }else{
                    viewModel.uploadImg(DataSingleton.getInstance().getImgJsonArray());
                }
            }
            else{
                if(acmApproval.equalsIgnoreCase(Constant.ENG_ACM_REJECTED)){
                    viewModel.uploadImg(DataSingleton.getInstance().getImgJsonArray());
                }
                else{
                    Toast.makeText(this, "No API call : Somthing went wrong: contact to admin", Toast.LENGTH_SHORT).show();
                    pDialog.dismiss();
                    saveBtnGONE(false);
                }

            }
        }
        catch(Exception ee){
            saveBtnGONE(false);
            Log.e(TAG, "prepareJson: "+ee.getMessage());
        }

    }

    private boolean isTransactionIdVisibleAndNotEmpty() {
        return binding.transactionId.getVisibility() == VISIBLE && !binding.transactionId.getText().toString().isEmpty();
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

    private boolean isOther(String string) {
        if(string==null) return  false;
        if(string.isEmpty()) return  false;
        return binding.bankNameSpinner.getSelectedItem().toString().equalsIgnoreCase("Other");
    }

    private void addKey(JSONObject jsonObject, String fileNameKey, String encodedKey, String fileName, String encodedStr) throws JSONException {

        if (encodedStr.equalsIgnoreCase("")) {
            jsonObject.put(fileNameKey, "");
            jsonObject.put(encodedKey, "");
        }
        else {
            jsonObject.put(fileNameKey, fileName);
            jsonObject.put(encodedKey, encodedStr);
        }
    }

    private void addKey(JSONObject jsonObject, String fileNameKey, String fileName) throws JSONException {

        if (fileNameKey.equalsIgnoreCase("")) {
            jsonObject.put(fileNameKey, "");
        }
        else {
            jsonObject.put(fileNameKey, fileName);
        }
    }

    private void addKey(JSONObject jsonObject, String fileNameKey, JSONObject fileName) throws JSONException {

        if (fileNameKey.equalsIgnoreCase("")) {
            jsonObject.put(fileNameKey, "");
        }
        else {
            jsonObject.put(fileNameKey, fileName);
        }
    }

    private String transactionDate ="";

    private JSONObject paymentJson(boolean b) {
        JSONObject amcPaymentJsonObject =new JSONObject();
        try {

            amcPaymentJsonObject.put ("cr_book_no", cr_book_no.getText ().toString ());
            amcPaymentJsonObject.put ("cr_no", cr_no.getText ().toString ());
            amcPaymentJsonObject.put("payment_mode", checkPaymentRadioBtn);
            if(!paymentDonePartList.isEmpty()){
                amcPaymentJsonObject.put("card_charges", paymentDonePartList.get(0).getCardCharges());
            }else{
                amcPaymentJsonObject.put("card_charges",viewModel.percentValue);
            }

            amcPaymentJsonObject.put ("payment_receive",amc_amt.getText ().toString ());

            if(paymentRadioBtn()){

                amcPaymentJsonObject.put ("amc_price","");

                amcPaymentJsonObject.put("trn_no",binding.transactionId.getText().toString());
                amcPaymentJsonObject.put("txn_date",transactionDate);

                amcPaymentJsonObject.put("encodedString_payment","");

                if(viewModel.isPaymentBuild()){
                    amcPaymentJsonObject.put("txn_date",transactionDate);
                    amcPaymentJsonObject.put("payment_path","");
                    amcPaymentJsonObject.put("fileName_payment","");

                }else{
                    amcPaymentJsonObject.put("txn_date",binding.realTime.getText());
                    if(transactionImagePath!=null && !transactionImagePath.isEmpty()){
                        addKey(amcPaymentJsonObject,"payment_path",transactionImagePath);
                        addKey(amcPaymentJsonObject,"fileName_payment",transactionImagePath);
                    }
                }



                amcPaymentJsonObject.put("bank_name","");
                amcPaymentJsonObject.put("ifsc_code","");
                amcPaymentJsonObject.put("branch_name","");

            }
            else if(binding.radiocash.isChecked()){

                amcPaymentJsonObject.put ("amc_price",complaintMasterModel.getAmcOrignalAmt());

                amcPaymentJsonObject.put("trn_no","");
                amcPaymentJsonObject.put("txn_date",binding.realTime.getText());

                amcPaymentJsonObject.put("payment_path","");
                amcPaymentJsonObject.put("fileName_payment","");
                amcPaymentJsonObject.put("encodedString_payment","");

                amcPaymentJsonObject.put("bank_name","");
                amcPaymentJsonObject.put("ifsc_code","");
                amcPaymentJsonObject.put("branch_name","");

            }
            else if(binding.radioNetBanking.isChecked()){

                amcPaymentJsonObject.put ("amc_price","");

                amcPaymentJsonObject.put("trn_no",binding.transactionId.getText().toString());
                amcPaymentJsonObject.put("txn_date",binding.realTime.getText());

                amcPaymentJsonObject.put("encodedString_payment","");
                if(transactionImagePath!=null && !transactionImagePath.isEmpty()){
                    addKey(amcPaymentJsonObject,"payment_path",transactionImagePath);
                    addKey(amcPaymentJsonObject,"fileName_payment",transactionImagePath);
                }else{
                    addKey(amcPaymentJsonObject,"payment_path","");
                    addKey(amcPaymentJsonObject,"fileName_payment","");
                }

                amcPaymentJsonObject.put("bank_name","");
                amcPaymentJsonObject.put("ifsc_code","");
                amcPaymentJsonObject.put("branch_name","");

            }
            else if(binding.radioCheque.isChecked()){

                amcPaymentJsonObject.put ("amc_price","");

                amcPaymentJsonObject.put("trn_no",binding.chequeNoEd.getText().toString());
                amcPaymentJsonObject.put("txn_date",binding.realTime.getText());

                amcPaymentJsonObject.put("encodedString_payment","");
                if(transactionImagePath!=null && !transactionImagePath.isEmpty()){
                    addKey(amcPaymentJsonObject,"payment_path",transactionImagePath);
                    addKey(amcPaymentJsonObject,"fileName_payment",transactionImagePath);
                }else{
                    addKey(amcPaymentJsonObject,"payment_path","");
                    addKey(amcPaymentJsonObject,"fileName_payment","");
                }


                if(binding.bankNameSpinner.getVisibility()==VISIBLE && !isOther(binding.bankNameSpinner.getSelectedItem().toString())){
                    amcPaymentJsonObject.put("bank_name",binding.bankNameSpinner.getSelectedItem());
                }else if(binding.bankNameEd.getVisibility()==VISIBLE && isOther(binding.bankNameSpinner.getSelectedItem().toString())){
                    amcPaymentJsonObject.put("bank_name",binding.bankNameEd.getText());
                }

                amcPaymentJsonObject.put("ifsc_code",binding.bankIFSCCode.getText());
                amcPaymentJsonObject.put("branch_name",binding.bankbranchName.getText());

            }
            else{

                amcPaymentJsonObject.put ("amc_price","");

                amcPaymentJsonObject.put("trn_no","");
                amcPaymentJsonObject.put("txn_date","");

                amcPaymentJsonObject.put("payment_path","");
                amcPaymentJsonObject.put("fileName_payment","");
                amcPaymentJsonObject.put("encodedString_payment","");

                amcPaymentJsonObject.put("bank_name","");
                amcPaymentJsonObject.put("ifsc_code","");
                amcPaymentJsonObject.put("branch_name","");

            }

            amcPaymentJsonObject.put("other_trn_remark",  binding.transactionRemark.getText());

        }
        catch(Exception ee){ Log.e(TAG,"Payment Json Failed:"); }
        return amcPaymentJsonObject;
    }
    private boolean engApprovalValidate() {

        if (checkPaymentRadioBtn.equalsIgnoreCase ("")) {
            Toast.makeText (AMCEdit.this, "Select Payment mode", Toast.LENGTH_SHORT).show ();
            return false;
        }

        if(viewModel.isPaymentBuild() && paymentRadioBtn() && binding.dopayment.getVisibility()==VISIBLE) {
            Toast.makeText(this, "Do Payment First...", Toast.LENGTH_SHORT).show();
            saveBtnGONE(false);
            return false;
        }
        else if(paymentRadioBtn()){

            if(binding.transactionId.getVisibility()==VISIBLE && binding.transactionId.getText().toString().isEmpty()){
                Toast.makeText(this, "Please Enter Transaction Id", Toast.LENGTH_SHORT).show();
                saveBtnGONE(false);
                return false;
            }

            if(binding.transactionId.getVisibility() ==VISIBLE && binding.transactionId.getText().length()<12) {
                Toast.makeText(this, "Enter 12 or greater Transaction Id", Toast.LENGTH_SHORT).show();
                saveBtnGONE(false);
                return false;
            }


            if(binding.transactionImageLayout.getVisibility()==VISIBLE && binding.tansactionImageView.getDrawable()==null){
                Toast.makeText(this, "Please select transaction Image", Toast.LENGTH_SHORT).show();
                saveBtnGONE(false);
                return false;
            }


        }
        else if((binding.radioCheque.getVisibility()==VISIBLE && binding.radioCheque.isChecked()) || (binding.radioNetBanking.getVisibility()==VISIBLE && binding.radioNetBanking.isChecked())) {
            if(binding.radioNetBanking.isChecked()){

                if(binding.transactionId.getVisibility()==VISIBLE && binding.transactionId.getText().toString().isEmpty()){
                    Toast.makeText(this, "Please Enter Transaction Id", Toast.LENGTH_SHORT).show();
                    saveBtnGONE(false);
                    return false;
                }

                if(binding.transactionId.getVisibility() ==VISIBLE && binding.transactionId.getText().length()<12) {
                    Toast.makeText(this, "Enter 12 or greater Transaction Id", Toast.LENGTH_SHORT).show();
                    saveBtnGONE(false);
                    return false;
                }


                if(binding.transactionImageLayout.getVisibility()==VISIBLE && binding.tansactionImageView.getDrawable()==null){
                    Toast.makeText(this, "Please select transaction Image", Toast.LENGTH_SHORT).show();
                    saveBtnGONE(false);
                    return false;
                }


            }
            else{

                if(binding.chequeNoEd.getVisibility()==VISIBLE && binding.chequeNoEd.getText().toString().isEmpty()){
                    Toast.makeText(this, "Please Enter Cheque Number", Toast.LENGTH_SHORT).show();
                    saveBtnGONE(false);
                    return false;
                }

               if(binding.bankNameEd.getVisibility()==VISIBLE && isOther(binding.bankNameSpinner.getSelectedItem().toString()) && binding.bankNameEd.getText().toString().isEmpty()){
                    Toast.makeText(this, "Please Enter Bank Name", Toast.LENGTH_SHORT).show();
                    saveBtnGONE(false);
                    return false;
                }


                if(binding.bankIFSCCode.getText().length()!=11){
                    Toast.makeText(this, "IFSC Code length should be 11 ", Toast.LENGTH_SHORT).show();
                    saveBtnGONE(false);
                    return false;
                }

                if(binding.bankbranchName.length()==0){
                    Toast.makeText(this, "Please Enter Branch Name", Toast.LENGTH_SHORT).show();
                    saveBtnGONE(false);
                    return false;
                }

                if(binding.transactionImageLayout.getVisibility()==VISIBLE && binding.tansactionImageView.getDrawable()==null){
                    Toast.makeText(this, "Please select Cheque Image", Toast.LENGTH_SHORT).show();
                    saveBtnGONE(false);
                    return false;
                }

            }


        }
        if(binding.transactionRemark.getVisibility()==VISIBLE && binding.transactionRemark.getText().toString().isEmpty()){
            Toast.makeText(this, "Please select transaction Remark", Toast.LENGTH_SHORT).show();
            saveBtnGONE(false);
            return false;
        }

        if(signatureImageView.getDrawable()==null){
            Toast.makeText (AMCEdit.this, "Please Select Signature Image", Toast.LENGTH_SHORT).show ();
            return false;
        }

        if(binding.myCheckBox.getVisibility() == VISIBLE && result.equalsIgnoreCase(Constant.No)){
            Toast.makeText (AMCEdit.this, "Please Select Check Box", Toast.LENGTH_SHORT).show ();
            return false;
        }
        if(invalideNameAddress()){
            Toast.makeText (AMCEdit.this, "Please  Update Name and Address...", Toast.LENGTH_SHORT).show ();
            return false;
        }


        return true;
    }

    private boolean amcApprovalValidation() {

        if(serialNumberSRCIV.getDrawable()==null){
            Toast.makeText (AMCEdit.this, "Please Select Serial Number Image", Toast.LENGTH_SHORT).show ();
            return false;
        }
        if(snProductView.getDrawable()==null){
            Toast.makeText (AMCEdit.this, "Please Select Product Image", Toast.LENGTH_SHORT).show ();
            return false;
        }

        if(snInvoiceView.getDrawable()==null){
            Toast.makeText (AMCEdit.this, "Please Select Invoice Image", Toast.LENGTH_SHORT).show ();
            return false;
        }

       /* if(signatureImageView.getDrawable()==null){
            Toast.makeText (AMCEdit.this, "Please Select Signature Image", Toast.LENGTH_SHORT).show ();
            return false;
        }*/

        return true;
    }

    private void initCameraGalleryListener() {

        serialNumberClickIV.setOnClickListener ((View v) -> serialPicker.captureFromCamera());
        imageView_serial_GL.setOnClickListener (v -> serialPicker.pickFromGallery());

        imageView1.setOnClickListener (view -> image1Picker.captureFromCamera());
        imageView.setOnClickListener (view -> image2Picker.captureFromCamera());
        imageView5.setOnClickListener (view -> image3Picker.captureFromCamera());

        imageView_GL1.setOnClickListener (v -> image1Picker.pickFromGallery());
        imageView_GL2.setOnClickListener (v -> image2Picker.pickFromGallery());
        imageView_GL3.setOnClickListener (v -> image3Picker.pickFromGallery());

        pcbCamera.setOnClickListener(v -> {
            pcbImagePath = CGUtils.Companion.getPath(CGName.PCB_IMG,Job);
            DataSingleton.getInstance().fileMap.put(CGName.PCB_IMG,file);
            pcbPicker.captureFromCamera();
        });
        pcbImgGL.setOnClickListener(v -> {
            pcbImagePath = CGUtils.Companion.getPath(CGName.PCB_IMG,Job);
            DataSingleton.getInstance().fileMap.put(CGName.PCB_IMG,file);
            pcbPicker.pickFromGallery();
        });

        snProductCamera.setOnClickListener(v -> {
            productImagePath = CGUtils.Companion.getPath(CGName.PRO_IMG,Job);
            File file = viewModel.file(productImagePath);
            DataSingleton.getInstance().fileMap.put(CGName.PRO_IMG,file);
            productPicker.captureFromCamera();
        });
        snProductGL.setOnClickListener(v -> {
            productImagePath = CGUtils.Companion.getPath(CGName.PRO_IMG,Job);
            File file = viewModel.file(productImagePath);
            DataSingleton.getInstance().fileMap.put(CGName.PRO_IMG,file);
            productPicker.pickFromGallery();
        });

        snInvoiceCamera.setOnClickListener(v -> {
            if (!canLaunchInvoicePicker()) return;
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                launchInvoiceCamera();
            } else if (invoiceCameraPermissionLauncher != null) {
                invoiceCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            } else {
                isInvoicePickerLaunching = false;
            }
        });

        snInvoiceGL.setOnClickListener(v -> {
            if (!canLaunchInvoicePicker()) return;
            launchInvoiceGallery();
        });


        paymentCamera.setOnClickListener(v -> {
            transactionImagePath = CGUtils.Companion.getPath(CGName.TRANSACTION,Job);
            File file = viewModel.file(transactionImagePath);
            DataSingleton.getInstance().fileMap.put(CGName.TRANSACTION,file);
            DataSingleton.getInstance().filePathMap.put(CGName.TRANSACTION,transactionImagePath);
            paymentPicker.captureFromCamera();
        });
        paymentGL.setOnClickListener(v -> {
            transactionImagePath = CGUtils.Companion.getPath(CGName.TRANSACTION,Job);
            File file = viewModel.file(transactionImagePath);
            DataSingleton.getInstance().filePathMap.put(CGName.TRANSACTION,transactionImagePath);
            paymentPicker.pickFromGallery();
        });


        captureSignatureImageView.setOnClickListener(v -> {

            DataSingleton.getInstance().encodedMap.put(CGName.SIGN_GL,"");

            fileSignature = getOutputMediaFile("_signature");

            if (fileSignature != null) {
                Intent intent = new Intent(this, CustomerSignatureActivity.class);
                intent.putExtra("signatureImagePath", fileSignature.getAbsolutePath());
                startActivityForResult(intent, 200);
            }

        });
        imageView_signature_GL.setOnClickListener(v -> {
            signFileName = CGUtils.Companion.getPath(CGName.SIGN_GL,Job);
            DataSingleton.getInstance().encodedMap.put(CGName.SIGN_GL,signFileName);
            signaturePicker.pickFromGallery();
        });

    }

    private boolean invalideName() {


        if(binding.name.getText().toString().isEmpty() ||
                binding.name.getText().toString().startsWith(Constant.FRT_EDITABLE) ||
                binding.name.getText().toString().startsWith(Constant.REGISTER_CUSTOMER)||
                binding.name.getText().toString().startsWith(Constant.REGISTER_CUSTOMER2) || binding.name.getText().toString().startsWith(Constant.FSE)
        ){
            return true;
        }

        return false;

    }

    private boolean invalideNameAddress() {

        if(binding.address.getText().toString().isEmpty() || binding.address.getText().toString().startsWith("FSE Please update customer address during FRT")){
            return true;
        }

        if(binding.name.getText().toString().isEmpty() || binding.name.getText().toString().startsWith(Constant.FRT_EDITABLE)){
            return true;
        }
        /*return (complaintMasterModel.getName().isEmpty() || complaintMasterModel.getName().startsWith(Constant.FRT_EDITABLE)) ||
                (complaintMasterModel.getAddress1().isEmpty() ||
                complaintMasterModel.getAddress1().startsWith("FSE Please update customer address during FRT")) ;*/

        return invalideName();
    }

    private void initView() {

        snInvoiceCamera = findViewById (R.id.snInvoiceCamera);
        snInvoiceGL = findViewById (R.id.snInvoiceGL);
        snInvoiceView = findViewById (R.id.snInvoiceView);

        snProductCamera = findViewById (R.id.snProductCamera);
        snProductGL = findViewById (R.id.snProductGL);
        snProductView = findViewById (R.id.snProductView);

        imageView1 = findViewById (R.id.imageView1);
        imageView = findViewById (R.id.imageView);
        imageView5 = findViewById (R.id.imageView5);
        imageView_GL1 = findViewById (R.id.imageView_GL1);
        imageView_GL2 = findViewById (R.id.imageView_GL2);
        imageView_GL3 = findViewById (R.id.imageView_GL3);
        imageView2 = findViewById (R.id.imageView2);
        imageView4 = findViewById (R.id.imageView4);
        imageView6 = findViewById (R.id.imageView6);
        bt_get_location = findViewById (R.id.bt_get_location);
        real_time = findViewById (R.id.real_time);
        location_job = findViewById (R.id.location_job);
        save_btn = findViewById (R.id.save_btn);
        save_btn_pd = findViewById (R.id.save_btn_pd);

        radioPayButton = findViewById (selectedId);
        other_transaction_id = findViewById (R.id.other_transaction_id);
        transaction_image_layout = findViewById (R.id.transaction_image_layout);
        paymentCamera = findViewById (R.id.tansaction_image_camera);
        tansaction_image_view = findViewById(R.id.tansaction_image_view);

        pcbImgGL = findViewById (R.id.pcbGL);
        pcbCamera = findViewById (R.id.pcbCamera);
        pcbImgView = findViewById (R.id.pcbImgView);

        paymentGL = findViewById (R.id.tansaction_image_GL);

        captureSignatureImageView = findViewById (R.id.captureSignatureImageView);
        imageView_signature_GL = findViewById (R.id.imageView_signature_GL);
        signatureImageView = findViewById (R.id.signatureImageView);

        txtname = findViewById (R.id.name);
        txtJob = findViewById (R.id.JOB);
        phone = findViewById (R.id.phone);
        address = findViewById (R.id.address);
        city = findViewById (R.id.city);
        state = findViewById (R.id.state);
        srNo = findViewById (R.id.srNo);
        alert = findViewById (R.id.alert);

        serialNumberClickIV = findViewById (R.id.serialNumberClickIV);
        imageView_serial_GL = findViewById (R.id.imageView_serial_GL);
        serialNumberSRCIV = findViewById (R.id.serialNumberSRCIV);
        model = findViewById (R.id.model);
        product = findViewById (R.id.product);
        amc_type = findViewById (R.id.amc_type);
        amc_amt = findViewById (R.id.amc_amt);
        amcStatusSpinner = findViewById (R.id.amcStatusSpinner);
        complainRemarks = findViewById (R.id.complainRemarks);
        paylay = findViewById (R.id.paylay);
        cr_book_no = findViewById (R.id.cr_book_no);
        cr_no = findViewById (R.id.cr_no);


    }


    public void attendence_status() {
        RequestQueue requestQueue = Volley.newRequestQueue (this);
        String id = sharedPrefs.getEngId ();
        String URL = SharedPere.Companion.getBaseUrl()+WebApi.GET_ATTENDANCE_REPORT + getCurrentDate () + "&to=" + getCurrentDate () + "&eng_id=" + id;
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest (URL, response -> {
            String resp = response.toString ();
            parseData (response);
        }, error -> {
            Toast.makeText (getBaseContext (), "Timeout1; Please try Again...", Toast.LENGTH_SHORT).show ();
            new Handler (Looper.getMainLooper ()).postDelayed (() -> finish (), 1000);
        });
        requestQueue.getCache ().clear ();
        requestQueue.add (jsonArrayRequest);
    }

    private void parseData(JSONArray jsonArray) {

        Log.d ("response", "attendance response:" + jsonArray);

        try {
            if (jsonArray.length () > 0) {
                String status_in = "", status_out = "";
                for (int i = 0; i < jsonArray.length (); i++) {
                    JSONObject jsonObject = (JSONObject) jsonArray.get (i);
                    status_in = jsonObject.getString ("status_in");
                    status_out = jsonObject.getString ("status_out");
                }
                if (status_in.isEmpty ()) {
                    Toast.makeText(getBaseContext (), "Attendance not marked..", Toast.LENGTH_SHORT).show ();
                    finish ();
                }
                if (!status_out.isEmpty ()) {
                    Toast.makeText (getBaseContext (), "Attendance marked Out. Can't Edit", Toast.LENGTH_SHORT).show ();
                    finish ();
                }
            } else {
                Toast.makeText (getBaseContext (), "Attendance not marked..", Toast.LENGTH_SHORT).show ();
                finish ();
            }
        } catch (JSONException e) {
            e.printStackTrace ();
            Toast.makeText (this, "Invalid response obtained from server!", Toast.LENGTH_SHORT).show ();
        }
    }

    private void getLocation() {
        pdm = new ProgressDialogHandler (this);
        RequestQueue requestQueue = Volley.newRequestQueue (this);
        String URL =SharedPere.Companion.getBaseUrl()+WebApi.GET_ATTENDANCE_REPORT + getCurrentDate () + "&to=" + getCurrentDate () + "&eng_id=" + sharedPrefs.getEngId ();
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest (URL, response -> {
            String resp = response.toString ();
            pdm.hide ();
            parseAttendanceDataForLoc (response);
        }, error -> {
            pdm.hide ();
            Toast.makeText(getBaseContext (), "Timeout2; Please try Again...", Toast.LENGTH_SHORT).show ();
            new Handler (Looper.getMainLooper ()).postDelayed (() -> finish (), 1000);
        });
        requestQueue.getCache ().clear ();
        requestQueue.add (jsonArrayRequest);
    }

    private void parseAttendanceDataForLoc(JSONArray jsonArray) {

        try {
            if (jsonArray.length () > 0) {
                String status_in = "";
                for (int i = 0; i < jsonArray.length (); i++) {
                    JSONObject jsonObject = (JSONObject) jsonArray.get (i);
                    status_in = jsonObject.getString ("status_in");
                }
                if (status_in.isEmpty ()) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        try {
                            requestPermissions (permsLocation, permsRequestCodeLocation);
                        } catch (Exception e) {
                            e.printStackTrace ();
                        }
                    } else {
                        if (NetUtils.checkConnection (getApplicationContext ())) {
                            pDialog.show ();
                            gpsTracker.checkLocationSettings ();
                            flagCanUpdateLocation = true;
                            new Handler ().postDelayed (() -> {
                                if (pDialog.isShowing ()) {
                                    pDialog.dismiss ();
                                }
                            }, 30000);
                        } else {
                            Toast.makeText (getApplicationContext (), "Please turn on internet", Toast.LENGTH_LONG).show ();
                        }
                    }
                }
                if (!status_in.isEmpty ()) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        try {
                           requestPermissions(permsLocation, permsRequestCodeLocation);
                        }
                        catch (Exception e) {
                            e.printStackTrace ();
                        }
                    }
                    else {
                        if (NetUtils.checkConnection (getApplicationContext ())) {
                            pDialog.show ();
                            gpsTracker.checkLocationSettings ();
                            flagCanUpdateLocation = true;
                            new Handler ().postDelayed (() -> {
                                if (pDialog.isShowing ()) {
                                    pDialog.dismiss ();
                                }
                            }, 30000);
                        } else {
                            Toast.makeText (getApplicationContext (), "Please turn on internet", Toast.LENGTH_LONG).show ();
                        }
                    }
                } else {
                    //Toast.makeText(AMCEdit.this, "Mark Attendance first...!!!", Toast.LENGTH_SHORT).show();
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        try {
                            requestPermissions (permsLocation, permsRequestCodeLocation);
                        } catch (Exception e) {
                            e.printStackTrace ();
                        }
                    } else {
                        if (NetUtils.checkConnection (getApplicationContext ())) {
                            pDialog.show ();
                            gpsTracker.checkLocationSettings ();
                            flagCanUpdateLocation = true;
                            new Handler ().postDelayed (() -> {
                                if (pDialog.isShowing ()) {
                                    pDialog.dismiss ();
                                }
                            }, 30000);
                        } else {
                            Toast.makeText (getApplicationContext (), "Please turn on internet", Toast.LENGTH_LONG).show ();
                        }
                    }
                }
            } else {

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    try {
                        requestPermissions (permsLocation, permsRequestCodeLocation);
                    } catch (Exception e) {
                        e.printStackTrace ();
                    }
                } else {
                    if (NetUtils.checkConnection (getApplicationContext ())) {
                        pDialog.show ();
                        gpsTracker.checkLocationSettings ();
                        flagCanUpdateLocation = true;
                        new Handler ().postDelayed (() -> {
                            if (pDialog.isShowing ()) {
                                pDialog.dismiss ();
                            }
                        }, 30000);
                    } else {
                        Toast.makeText (getApplicationContext (), "Please turn on internet", Toast.LENGTH_LONG).show ();
                    }
                }
            }
        } catch (JSONException e) {
            e.printStackTrace ();
            Toast.makeText (this, "Invalid response obtained from server!", Toast.LENGTH_SHORT).show ();
        }
    }

    private void cam() {

        Intent i = new Intent (MediaStore.ACTION_IMAGE_CAPTURE);
        File file = getOutputMediaFile ("_1");
        if (file != null) {
            ImagePath1 = file.getAbsolutePath ();
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                picUri1 = Uri.fromFile (file); // create
            } else {
                picUri1 = FileProvider.getUriForFile (getApplicationContext ()
                        , getApplicationContext ().getPackageName () + ".provider", file);
            }
            i.addFlags (Intent.FLAG_GRANT_READ_URI_PERMISSION);
            i.putExtra (MediaStore.EXTRA_OUTPUT, picUri1); // set the image file
            startActivityForResult (i, 0);
            RESULT_CODE = 0;
            Log.d ("requestCode:", ":" + 0);
        } else {
            Toast.makeText (this, "Could not create file", Toast.LENGTH_SHORT).show ();
        }
    }

    public void cam1() {

        Intent i = new Intent (MediaStore.ACTION_IMAGE_CAPTURE);
        File file = getOutputMediaFile ("_2");
        if (file != null) {
            ImagePath2 = file.getAbsolutePath ();
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                picUri2 = Uri.fromFile (file); // create
            } else {
                picUri2 = FileProvider.getUriForFile (getApplicationContext ()
                        , getApplicationContext ().getPackageName () + ".provider", file);
            }
            i.addFlags (Intent.FLAG_GRANT_READ_URI_PERMISSION);
            i.putExtra (MediaStore.EXTRA_OUTPUT, picUri2); // set the image file
            startActivityForResult (i, 1);
            Log.d ("requestCode:", ":" + 1);
            RESULT_CODE = 1;
        } else {
            Toast.makeText (this, "Could not create file", Toast.LENGTH_SHORT).show ();
        }
    }

    public void cam2() {

        Intent i = new Intent (MediaStore.ACTION_IMAGE_CAPTURE);
        File file = getOutputMediaFile ("_3");
        if (file != null) {
            ImagePath3 = file.getAbsolutePath ();
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                picUri3 = Uri.fromFile (file); // create
            } else {
                picUri3 = FileProvider.getUriForFile (getApplicationContext ()
                        , getApplicationContext ().getPackageName () + ".provider", file);
            }
            i.addFlags (Intent.FLAG_GRANT_READ_URI_PERMISSION);
            i.putExtra (MediaStore.EXTRA_OUTPUT, picUri3); // set the image file
            startActivityForResult (i, 2);
            Log.d ("requestCode:", ":" + 2);
            RESULT_CODE = 2;
        } else {
            Toast.makeText (this, "Could not create file", Toast.LENGTH_SHORT).show ();
        }
    }

    public void gallary1() {
        Intent photoPickerIntent = new Intent (Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        file = new File (PATH + "_GL_1.jpg");
        ImagePath1 = file.getAbsolutePath ();
        RESULT_CODE = 11;
        startActivityForResult (photoPickerIntent, 11);
    }

    public void gallary2() {
        Intent photoPickerIntent =
                new Intent (Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        file1 = new File (PATH + "_GL_2.jpg");
        ImagePath2 = file1.getAbsolutePath ();
        RESULT_CODE = 12;
        startActivityForResult (photoPickerIntent, 12);
    }

    public void gallary3() {
        Intent photoPickerIntent = new Intent (Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        file2 = new File (PATH + "_GL_3.jpg");
        ImagePath3 = file2.getAbsolutePath ();
        RESULT_CODE = 13;
        startActivityForResult (photoPickerIntent, 13);
    }

    public void imageview(View v) {
        Log.d ("full image", "check");
        loadPhoto (imageView2);
    }

    public void imageview1(View v) {
        Log.d ("full image", "check");
        loadPhoto (imageView4);
    }

    public void imageview2(View v) {
        Log.d ("full image", "check");
        loadPhoto (imageView6);
    }

    public void imageview3() {
        Log.d ("full image", "check");
        loadPhoto (serialNumberSRCIV);
    }

    private void loadPhoto(ImageView imageView) {

        try {
            ImageView tempImageView = imageView;
            LayoutInflater inflater = (LayoutInflater) this
                    .getSystemService (LAYOUT_INFLATER_SERVICE);
            View layout = inflater.inflate (R.layout.image_show,
                    findViewById (R.id.layout_root));
            ImageView image = layout.findViewById (R.id.fullimage);
            image.setImageDrawable (tempImageView.getDrawable ());
            image.setRotation (90);
            pwindo = new PopupWindow (layout, 900, 1200, true);
            pwindo.showAtLocation (layout, Gravity.CENTER, 0, 0);
            btnClosePopup = layout.findViewById (R.id.cancel);
            image.setOnClickListener (cancel_button_click_listener);
        }
        catch (Exception e) {}
    }




    @Override
    public void onLocationChanged(Location location) {
        if (location != null) {
            if (flagCanUpdateLocation) {
                flagCanUpdateLocation = false;
                lat = location.getLatitude ();
                lon = location.getLongitude ();
                revGeocode (location);
                Toast.makeText (getApplicationContext (), "Longitude:" + location.getLatitude () + "\nLatitude:" + location.getLongitude (), Toast.LENGTH_SHORT).show ();
            }
        } else {
            if (pDialog.isShowing ()) {
                pDialog.dismiss ();
            }
            Toast.makeText (getApplicationContext (), "Could not get Location .Please try Again", Toast.LENGTH_SHORT).show ();
        }

    }






    private void editDetails(EditCustomer editType) {

        Bundle bundle = new Bundle ();

        bundle.putString("doc_no",complaintMasterModel.getAmcid());
        bundle.putString("customer_id",complaintMasterModel.getCust_id());
        bundle.putString("type","AMC");
        bundle.putString("eid",sharedPrefs.getEngId());

        if(editType.equals(EditCustomer.NAME)){
            bundle.putString("EDIT_TO",EditCustomer.NAME.name());
            bundle.putString("old",complaintMasterModel.getName());
            EditAlert addressEditAlert1 = new EditAlert();
            addressEditAlert1.setEditListener(this);
            addressEditAlert1.show(getFragmentManager(),"");
            addressEditAlert1.setArguments(bundle);
        }
        else if(editType.equals(EditCustomer.ADDRESS)){
            bundle.putString("EDIT_TO",EditCustomer.ADDRESS.name());
            bundle.putString("old",complaintMasterModel.getAddress1());
            bundle.putString("from","AMC");
            EditAlert addressEditAlert1 = new EditAlert();
            addressEditAlert1.setEditListener(this);
            addressEditAlert1.show(getFragmentManager(),"");
            addressEditAlert1.setArguments(bundle);
        }
        else if(editType.equals(EditCustomer.REGISTER)){
            bundle.putString("job",complaintMasterModel.getJob_no());
            bundle.putString("mob",complaintMasterModel.getContact_no());
            CusDetailsFromMobileAlert addressEditAlert1 = new CusDetailsFromMobileAlert();
            addressEditAlert1.setListener(this);
            addressEditAlert1.show(getFragmentManager(),"");
            addressEditAlert1.setArguments(bundle);
        }



    }

    @Override
    public void onConnectionSuspended(int cause) {
        Toast.makeText (this, "onConnectionSuspended..", Toast.LENGTH_SHORT).show ();
    }

    @Override
    public void onConnectionFailed(ConnectionResult result) {
        Toast.makeText (this, "onConnectionFailed..", Toast.LENGTH_SHORT).show ();
    }

    @Override
    public void onConnected(Bundle connectionHint) {
        Toast.makeText (this, "onConnected..", Toast.LENGTH_SHORT).show ();
    }

    @SuppressLint("StaticFieldLeak")
    private void revGeocode(Location location) {

        new AsyncTask<Void, Void, Void> () {

            String finalAdd = "";

            @Override
            protected void onPreExecute() {
                super.onPreExecute ();
            }

            @Override
            protected Void doInBackground(Void... voids) {

                Geocoder geocoder = new Geocoder (AMCEdit.this, Locale.getDefault ());
                if (Geocoder.isPresent ()) {
                    dismissDialog ();
                    String add = "";
                    Log.d ("location:", "present");
                    try {
                        List<Address> address = geocoder.getFromLocation (location.getLatitude (), location.getLongitude (), 1);
                        Log.d ("location", "in location listener " + address.size () + address.toString ());
                        int i = 0;
                        if (!address.isEmpty()) {
                            add = address.get (0).getAddressLine (0);
                            finalAdd = add;
                        }
                    } catch (IOException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace ();
                    }
                } else {
                    reverseGeocode (location.getLatitude (), location.getLongitude ());
                }
                return null;
            }

            @Override
            protected void onPostExecute(Void aVoid) {
                super.onPostExecute (aVoid);
                if (pDialog.isShowing ()) {
                    pDialog.dismiss ();
                }
                if (finalAdd != null && !"".equalsIgnoreCase (finalAdd.trim ()))
                    location_job.setText (finalAdd);
                jobLocationString = finalAdd;
                getTime ();
            }
        }.execute ();
    }

    private void dismissDialog() {
        if (pDialog.isShowing ()) {
            pDialog.dismiss ();
        }
    }

    private void reverseGeocode(final double lat, final double longi) {

        RequestQueue queue = Volley.newRequestQueue (this);
        String url = "https://maps.googleapis.com/maps/api/geocode/json?latlng=" +
                lat + "," + longi + "&key=AIzaSyDLkvmH6Ux8dBGErwDUFFzPDVWz35qo9AI";

        new Handler ().post (() -> {
            if (pDialog.isShowing ()) {
                pDialog.dismiss ();
            }
            pDialog.show ();
        });

        JsonObjectRequest js = new JsonObjectRequest (url, response -> {
            if (pDialog != null && pDialog.isShowing ()) {
                pDialog.dismiss ();
            }
            try {
                parseJSON (response);
            } catch (JSONException e) {
                e.printStackTrace ();
                Toast.makeText (AMCEdit.this,
                        "unable to get location please try later", Toast.LENGTH_SHORT).show ();
            }
        }, error -> {
            try {
                if (pDialog != null && pDialog.isShowing ()) {
                    pDialog.dismiss ();
                }
                Toast.makeText (AMCEdit.this,
                        "unable to get location please try later", Toast.LENGTH_SHORT).show ();
            } catch (Exception e) {
                e.printStackTrace ();
            }
        });
        queue.getCache ().clear ();
        queue.add (js);
    }

    private void parseJSON(JSONObject response) throws JSONException {

        String status = response.getString ("status");
        if (status.equalsIgnoreCase ("OK")) {
            JSONArray js = response.getJSONArray ("results");
            JSONObject jss = js.getJSONObject (0);
            jobLocationString = jss.getString ("formatted_address");
            getTime ();
        } else {
            Toast.makeText (AMCEdit.this,
                    "unable to get location please try later", Toast.LENGTH_SHORT).show ();
        }
    }

    private void getTime() {

        RequestQueue queue = Volley.newRequestQueue (this);
        String url =SharedPere.Companion.getBaseUrl()+WebApi.GET_SERVER_DATETIME;
        pDialog.show ();
        JsonArrayRequest js = new JsonArrayRequest (url, response -> {
            if (pDialog != null && pDialog.isShowing ()) {
                pDialog.dismiss ();
            }
            try {
                JSONObject js1 = response.getJSONObject (0);
                realTimeStr = js1.getString ("server_date") + " " + js1.getString ("server_time");
                real_time.setText (realTimeStr);
            } catch (JSONException e) {
                e.printStackTrace ();
                Toast.makeText (AMCEdit.this,
                        "Somthing Went Wrong!!! \nPlease Try Later", Toast.LENGTH_SHORT).show ();
            }
        }, error -> {
            if (pDialog != null && pDialog.isShowing ()) {
                pDialog.dismiss ();
            }
            Toast.makeText (AMCEdit.this,
                    "Timeout3; Please try Again...", Toast.LENGTH_SHORT).show ();
        });
        queue.add (js);
        queue.getCache ().clear ();
    }

    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {
        if (apiNumber == 0) {
            parseJobDetail (response);
        } else if (apiNumber == 1) {
            parseRepairStatus (response);
        }
    }

    @Override
    public void onAPIError(int apiNumber, VolleyError error) {

    }

    private void initWhatsappSpinner() {

        ArrayList<String> whatsappList = new ArrayList<>();
        whatsappList.add("Please Select");

        String contactNo = complaintMasterModel.getContact_no();
        String alternateContact = complaintMasterModel.getAlternate_contact();
        String whatsappNo = complaintMasterModel.getWhatsapp_no();

        if (contactNo != null && !contactNo.isEmpty()) {
            whatsappList.add(contactNo);
        }

        if (alternateContact != null && !alternateContact.isEmpty()) {
            whatsappList.add(alternateContact);
        }

        ArrayAdapter<String> whatsappAdapter = new ArrayAdapter<>(
                this,
                R.layout.spinnertext,
                whatsappList
        );

        whatsappAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        binding.whatsMobileDSp2.setAdapter(whatsappAdapter);

        // Set WhatsApp number if already available
        if (whatsappNo != null && !whatsappNo.isEmpty()) {

            binding.whatsappSaveBtn2.setVisibility(GONE);
            binding.whatsAppPb2.setVisibility(GONE);

            int position = whatsappAdapter.getPosition(whatsappNo);

            if (position > 0) {
                binding.whatsMobileDSp2.setSelection(position);
                binding.whatsMobileDSp2.setEnabled(false);
            }

        } else if (alternateContact == null || alternateContact.isEmpty()) {

            // Only primary contact is available
            if (whatsappList.size() == 2) {
                binding.whatsMobileDSp2.setSelection(1);
                binding.whatsMobileDSp2.setEnabled(false);
            }
        }
    }


    private void parseJobDetail(JSONArray jsonArray) {

        if (jsonArray.length () > 0) {

            for (int i = 0; i < jsonArray.length (); i++) {

                try {

                    JSONObject obj = (JSONObject) jsonArray.get (i);

                    complaintMasterModel = new ComplaintMasterModel ();

                    complaintMasterModel.setCust_id (obj.getString ("customer_id"));
                    complaintMasterModel.setJob_no (obj.getString ("amcid"));
                    complaintMasterModel.setOpen_date (obj.getString ("open_date"));
                    complaintMasterModel.setSerial_no (obj.getString ("serial_no"));
                    complaintMasterModel.setAmcid (obj.getString ("amcid"));

                    complaintMasterModel.setModel (obj.getString ("model"));
                    complaintMasterModel.setProduct_id (obj.getString ("product_id"));
                    complaintMasterModel.setProduct (obj.getString ("product_name"));
                    complaintMasterModel.setStatus(obj.getString ("status"));

                    complaintMasterModel.setAmc_start_date(obj.getString ("amc_start_date"));
                    complaintMasterModel.setAmc_end_date(obj.getString ("amc_end_date"));

                    complaintMasterModel.setSr_img_path(obj.has("sr_img_path")?obj.getString ("sr_img_path"):"");
                    complaintMasterModel.setSr_img_flag(obj.has("sr_img_flag")?obj.getString ("sr_img_flag"):"FALSE");

                    complaintMasterModel.setPrd_img_path(obj.has("prd_img_path")?obj.getString ("prd_img_path"):"");
                    complaintMasterModel.setPrd_img_flag(obj.has("prd_img_flag")?obj.getString ("prd_img_flag"):"FALSE");

                    complaintMasterModel.setInv_img_path(obj.has("inv_img_path")?obj.getString ("inv_img_path"):"");
                    complaintMasterModel.setInv_img_flag(obj.has("inv_img_flag")?obj.getString ("inv_img_flag"):"FALSE");
                    complaintMasterModel.setModelid (obj.getString ("model_id"));
                    complaintMasterModel.setName (obj.getString ("name"));
                    complaintMasterModel.setContact_no (obj.getString ("contact_no"));
                    complaintMasterModel.setAddress1 (obj.getString ("address"));
                    complaintMasterModel.setCity (obj.getString ("city"));
                    complaintMasterModel.setState (obj.getString ("state"));
                    complaintMasterModel.setLocation_code (obj.getString ("location_code"));
                    complaintMasterModel.setHo_appr_status(obj.getString ("ho_appr_status"));
                    complaintMasterModel.setRejection_reason(obj.getString ("rejection_reason"));

                    complaintMasterModel.setEstimate_id(obj.getString ("estimate_id"));
                    complaintMasterModel.setDiscount_offerid(obj.getString ("discount_offerid"));
                    complaintMasterModel.setDiscount_per(obj.getString ("discount_per"));

                    complaintMasterModel.setRetailer_sap_id(obj.getString ("retailer_sap_id"));
                    complaintMasterModel.setRetailer_sap_name(obj.getString ("retailer_sap_name"));
                    complaintMasterModel.setActual_retailer_sap_id(obj.getString ("actual_retailer_sap_id"));
                    complaintMasterModel.setPincode(obj.getString("pincode"));
                    complaintMasterModel.setCustomer_type(obj.getString("customer_type"));
                    complaintMasterModel.setAmcOrignalAmt(obj.getString("amc_orignal_amt"));
                    complaintMasterModel.setAmcAmount(obj.getString("amc_amount"));
                    complaintMasterModel.setCust_gst(obj.has("cust_gst") && !obj.isNull("cust_gst")? obj.getString("cust_gst") : "");

                    complaintMasterModel.setWhatsapp_no_flag(obj.has("whatsapp_no_flag") && !obj.isNull("whatsapp_no_flag") ? obj.getString("whatsapp_no_flag") : "");
                    complaintMasterModel.setWhatsapp_no(obj.has("whatsapp_no") && !obj.isNull("whatsapp_no") ? obj.getString("whatsapp_no") : "");

                    if(isLithiumBuild()){
                        binding.whatsAppSpinnerLty2.setVisibility(GONE);
                        initWhatsappSpinner();
                    }else{
                        binding.whatsAppSpinnerLty2.setVisibility(GONE);
                    }

                    binding.gstConfirm.setEnabled(false);
                    if(!complaintMasterModel.getCust_gst().isEmpty()){

                        binding.originalGstTv.setText(complaintMasterModel.getCust_gst());
                        binding.originalGstTv.setTextColor(getResources().getColor(R.color.black,null));

                        if(complaintMasterModel.getCust_gst().length()==15){
                            binding.editAddress.setEnabled(false);
                            binding.editAddress.setBackground(getResources().getDrawable(R.drawable.grey_circle,null));

                            binding.editName.setEnabled(false);
                            binding.editName.setBackground(getResources().getDrawable(R.drawable.grey_circle,null));
                        }

                    }



                    binding.oldRetailerTv.setText(complaintMasterModel.getRetailer_sap_name());
                    binding.customerCatgry.setText(complaintMasterModel.getCustomer_type());

                    if(complaintMasterModel.getRejection_reason().isEmpty() ){
                        binding.rejectionReasonLty.setVisibility(GONE);
                    }else{
                        binding.rejectionReasonLty.setVisibility(VISIBLE);
                        binding.rejectionReason.setText(complaintMasterModel.getRejection_reason());
                    }

                    if(complaintMasterModel.getEstimate_id().isEmpty() ){
                        binding.estimationIDLty.setVisibility(GONE);
                    }
                    else{
                        binding.estimationIDLty.setVisibility(VISIBLE);
                        binding.estimationID.setText(complaintMasterModel.getEstimate_id());
                    }

                    if(!complaintMasterModel.getDiscount_offerid().isEmpty() ){
                        binding.discountIdLty.setVisibility(VISIBLE);
                        binding.discountId.setText(complaintMasterModel.getDiscount_offerid());
                    }


                    if(!complaintMasterModel.getDiscount_per().isEmpty() ){
                        binding.discountPerLty.setVisibility(VISIBLE);
                        binding.discountPer.setText(complaintMasterModel.getDiscount_per()+"%");
                    }

                    viewModel.complaintMasterModel(complaintMasterModel);

                    txtname.setText (complaintMasterModel.getName ());
                    txtJob.setText (complaintMasterModel.getJob_no ());
                    address.setText (complaintMasterModel.getAddress1 ());
                    city.setText (complaintMasterModel.getCity ());
                    state.setText (complaintMasterModel.getState ());

                    binding.tvAmCStartDate.setText(complaintMasterModel.getAmc_start_date());
                    binding.aMCEndDateTv.setText(complaintMasterModel.getAmc_end_date());

                    SpannableString content = new SpannableString (complaintMasterModel.getContact_no ());
                    content.setSpan (new UnderlineSpan (), 0, content.length (), 0);
                    phone.setText (content);

                    srNo.setText (complaintMasterModel.getSerial_no ());

                    model.setText (complaintMasterModel.getModel ());

                    product.setText (complaintMasterModel.getProduct ());
                    amc_amt.setText (obj.getString ("amc_amount"));
                    amc_type.setText (obj.getString ("amc_type"));

                    binding.pincodeEd.setText(complaintMasterModel.getPincode());
                    findPincodeBtnVisibility();

                   if(complaintMasterModel.getSr_img_flag().equalsIgnoreCase("True")){

                       Picasso.get()
                               .load("https://microtek.cancrm.in/"+complaintMasterModel.getSr_img_path())
                               .into(serialNumberSRCIV);

                       serialNumberSRCIV.setEnabled(false);
                       serialNumberClickIV.setEnabled(false);
                       imageView_serial_GL.setEnabled(false);

                   }

                    if(complaintMasterModel.getName().equalsIgnoreCase(Constant.FRT_EDITABLE) ||
                            registerCustomerValid()){
                       binding.editName.setVisibility(VISIBLE);
                    }else{
                       binding.editName.setVisibility(GONE);
                    }

                   if(complaintMasterModel.getPrd_img_flag().equalsIgnoreCase("True")){

                       Picasso.get()
                               .load("https://microtek.cancrm.in/"+complaintMasterModel.getPrd_img_path())
                               .into(snProductView);

                       snProductCamera.setEnabled(false);
                       snProductView.setClickable(false);
                       snProductGL.setClickable(false);

                   }

                   if(complaintMasterModel.getInv_img_flag().equalsIgnoreCase("True")){

                       Picasso.get()
                               .load("https://microtek.cancrm.in/"+complaintMasterModel.getInv_img_path())
                               .into(snInvoiceView);

                       snInvoiceCamera.setEnabled(false);
                       snInvoiceGL.setClickable(false);
                       snInvoiceView.setClickable(false);

                   }

                 // viewModel.baseJson(complaintMasterModel);

                    dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.GET_AMC_STATUS, 1);

                    viewModel.getPartnerType(complaintMasterModel.getPincode());


                    paymentRadioGroupValidation(PaymentMode.BY_UPI);

                    if(viewModel.isPaymentBuild()){ viewModel.getPaymentStatus(complaintMasterModel.getJob_no()); }

                    customerCatyMappedPaymentMode();

                    viewModel.getBankNameList();

                } catch (JSONException e) {
                    Log.d ("TAG", "onAPIResponsePE: " + e.getMessage ());
                }
            }
        }
    }

    private void customerCatyMappedPaymentMode() {
        if(viewModel.isPaymentBuild()){

            if(isTypeEnterpriseOrCorporate()){
                updateRadioViews(true,true,false,true,true,false);
            }else{
                updateRadioViews(false,false,false,false,false,false);
            }

        }
        else{
            if(isTypeEnterpriseOrCorporate()){
                updateRadioViews(true,true,true,true,true,true);
            }
            else{
                updateRadioViews(false,false,true,false,false,true);
            }
        }
    }

    private boolean isTypeEnterpriseOrCorporate() {
        return complaintMasterModel.getCustomer_type().equalsIgnoreCase(Constant.ENTERPRISE_TYPE) || complaintMasterModel.getCustomer_type().equalsIgnoreCase(Constant.Corporate_TYPE);
    }

    private void parseRepairStatus(JSONArray response) {

        repairStatusList = new ArrayList<> ();
        RepairStatusModel repairStatusModel = new RepairStatusModel ();
        repairStatusModel.setStatus ("Please Select");
        repairStatusModel.setStatus_id ("");
        repairStatusList.add (0, repairStatusModel);
        if (response.length () > 0) {
            for (int i = 0; i < response.length (); i++) {
                try {
                    JSONObject obj = (JSONObject) response.get (i);
                    String statusId = obj.get ("status_id").toString ();
                    RepairStatusModel repairStatusModel1 = new RepairStatusModel ();
                    repairStatusModel1.setStatus_id (statusId);
                    repairStatusModel1.setStatus (obj.get ("status").toString ());

                    if(complaintMasterModel.getHo_appr_status().equalsIgnoreCase("Y")){
                        if(statusId.equalsIgnoreCase("52") || statusId.equalsIgnoreCase("51")){
                            repairStatusList.add (repairStatusModel1);
                        }
                    }else{
                        if(statusId.equalsIgnoreCase("500") || statusId.equalsIgnoreCase("52")) repairStatusList.add(repairStatusModel1);
                    }


                } catch (JSONException e) {
                    e.printStackTrace ();
                }
            }
            ArrayAdapter<RepairStatusModel> reparStatusAdapter = new ArrayAdapter<> (this, R.layout.spinnertext, repairStatusList);
            reparStatusAdapter.setDropDownViewResource (android.R.layout.simple_spinner_dropdown_item);
            amcStatusSpinner.setAdapter (reparStatusAdapter);
        }
    }



    @Override
    public void onClickScan() {

    }

    @Override
    public void setSerialNumberImgMandatory(boolean isMandatory) {

    }

    @Override
    public void onReturnValue(ContentValues contentValues, String serial) {
        mContentValues = contentValues;
        if (contentValues != null) {
            srNo.setText (contentValues.getAsString ("serial_no"));
            model.setText (contentValues.getAsString ("model"));
            complaintMasterModel.setSerial_no (contentValues.getAsString ("serial_no"));
            complaintMasterModel.setModelid (contentValues.getAsString ("model_id"));
            complaintMasterModel.setModel (contentValues.getAsString ("model"));
            Log.d ("TAG", "onReturnValue: " + model.getText ().toString ());
            Log.d ("TAG", "onReturnValue: " + contentValues.getAsString ("model"));
            Toast.makeText (this, "SerialUpdate", Toast.LENGTH_SHORT).show ();
        }
    }

    private void serialNumberCameraClick() {

        Intent i = new Intent (MediaStore.ACTION_IMAGE_CAPTURE);
        File file = getOutputMediaFile ("_SRNO");
        if (file != null) {
            ImagePath4 = file.getAbsolutePath ();
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                picUri4 = Uri.fromFile (file); // create
            } else {
                picUri4 = FileProvider.getUriForFile (getApplicationContext ()
                        , getApplicationContext ().getPackageName () + ".provider", file);
            }
            i.addFlags (Intent.FLAG_GRANT_READ_URI_PERMISSION);
            i.putExtra (MediaStore.EXTRA_OUTPUT, picUri4); // set the image file
            startActivityForResult (i, 3);
            RESULT_CODE = 3;
            Log.d ("requestCode:", ":" + 3);
        } else {
            Toast.makeText (this, "Could not create file", Toast.LENGTH_SHORT).show ();
        }
    }

    public void serialNumberGallaryClick() {
        Intent photoPickerIntent = new Intent (Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        file3 = new File (PATH + "_GL_serial.jpg");
        ImagePath4 = file3.getAbsolutePath ();
        RESULT_CODE = 14;
        startActivityForResult (photoPickerIntent, 14);
    }

    private File getOutputMediaFile(String fileName) {

        File mediaStorageDir = new File (Environment.getExternalStoragePublicDirectory (
                Environment.DIRECTORY_PICTURES).getAbsolutePath (), "/MicrotekImages");
        /** Create the storage directory if it does not exist */
        if (!mediaStorageDir.exists ()) {
            if (!mediaStorageDir.mkdirs ()) {
                return null;
            }
        }
        /** Create a media file name */
        String timeStamp = new SimpleDateFormat ("yyyyMMdd_HHmmss").format (new Date ());
        File mediaFile;
        mediaFile = new File (mediaStorageDir.getPath () + File.separator +
                "IMG_" + timeStamp + Job + fileName + ".jpg");
        return mediaFile;
    }

    private void setPaymentStatusResult(int status) {

        binding.paymentStatusUpdated.setVisibility(VISIBLE);

        if(status == Constant.PENDING_RETURN){

            updateRadioViews(false,false,false,false,false,false);

            viewModel.getPaymentStatus(complaintMasterModel.getJob_no());

        }
        else if(status ==Constant.PAY_FAILED){

            int color = getResources().getColor(R.color.failed_color);
            binding.paymentStatusUpdated.setText(getString(R.string.failed));
            binding.paymentStatusUpdated.setTextColor(color);

            if(isTypeEnterpriseOrCorporate()){

                updateRadioViews(true,true,true,true,true,true);

            }
            else{
                updateRadioViews(false,true,true,false,true,true);
            }


        }
        else{

            int color = getResources().getColor(R.color.session_expire_color);
            binding.paymentStatusUpdated.setText(getString(R.string.session_expire));
            binding.paymentStatusUpdated.setTextColor(color);

            if(complaintMasterModel.getCustomer_type().equalsIgnoreCase(Constant.CUSTOMER_TYPE)){

                updateRadioViews(false,false,false,false,false,false);


            }
            else if(isTypeEnterpriseOrCorporate()){
                updateRadioViews(true,true,false,true,true,false);

            }

        }

    }



    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {

        super.onActivityResult (requestCode, resultCode, data);
        IntentResult intentResult = IntentIntegrator.parseActivityResult (requestCode, resultCode, data);
        if (intentResult != null) {
            if (intentResult.getContents () != null) {
                if (myAlert != null) {
                    myAlert.setScannedSerialNumber (intentResult.getContents ());
                }
                String path = data.getStringExtra ("SCAN_RESULT_IMAGE_PATH");
                println (path + "--Activity result content is ok" + data.getStringExtra ("SCAN_RESULT_FORMAT"));
            } else {
                //  get_setScaned_barcode("Sorry Scan is failed , Please Try Again");
                println ("Activity getContents is null");
            }
        } else {
            // get_setScaned_barcode("Sorry Scan is failed , Please Try Again");
            println ("Activity Intent is null");
        }

        if (requestCode== Constant.PENDING_RETURN) {
            if(resultCode==Constant.PENDING_RETURN){
                Toast.makeText(this, "Payment Successful...", Toast.LENGTH_SHORT).show();
                setPaymentStatusResult(Constant.PENDING_RETURN);

            }
            else if(resultCode==Constant.PAY_FAILED){

                setPaymentStatusResult(Constant.PAY_FAILED);
                isPaymentStatusSuccessful = false;
            }
            else if(resultCode==Constant.PAY_SESSION_EXPIRE){

                setPaymentStatusResult(Constant.PAY_SESSION_EXPIRE);
                isPaymentStatusSuccessful = false;
            }
            else{

                setPaymentStatusResult(-1);
                isPaymentStatusSuccessful = false;

            }
        }

        switch (requestCode) {
            // Check for the integer request code originally supplied to startResolutionForResult().
            case GPSTracker.REQUEST_CHECK_SETTINGS:
                switch (resultCode) {
                    case Activity.RESULT_OK:
                        Log.d ("TAG", "User agreed to make required location settings changes.");
                        gpsTracker.startLocationUpdates ();
                        break;
                    case Activity.RESULT_CANCELED:
                        Log.d ("TAG", "User chose not to make required location settings changes.");
                        if (pDialog.isShowing ()) {
                            pDialog.dismiss ();
                        }
                        break;
                }
                break;
        }
        Log.d ("PendingEdit", "onActivityResult: " + requestCode + "resultCode:" + resultCode);

        if (resultCode != Activity.RESULT_CANCELED && requestCode == 200) {
            String signatureImagePath = data.getStringExtra("signatureImagePath");
            Log.d("signatureImagePath", "onActivityResult:" + signatureImagePath);
            fileSignature = new File(signatureImagePath);
            Log.d("signatureImagePath", "onActivityResult:" + fileSignature.getAbsolutePath());
            scanFile(signatureImagePath);
            Bitmap bitmap;
            BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
            bitmap = BitmapFactory.decodeFile(fileSignature.getAbsolutePath(),
                    bitmapOptions);

            FileOutputStream out = null;
            try {
                out = new FileOutputStream(signatureImagePath);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
                Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
            }
            bitmap = ImageHelper.compressImage(bitmap, bitmapOptions, signatureImagePath);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out);
            signatureImageView.setImageBitmap(bitmap);
            BitmapFactory.Options bitmapOptions555 = new BitmapFactory.Options();
            Bitmap bitmap555;
            bitmap555 = BitmapFactory.decodeFile(fileSignature.getAbsolutePath(),
                    bitmapOptions555);

            bitmap555 = Shrinkmethod(fileSignature.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
            ByteArrayOutputStream stream5 = new ByteArrayOutputStream();
            bitmap555.compress(Bitmap.CompressFormat.PNG, 90, stream5);
            byte[] byte_arr5 = stream5.toByteArray();

            encodedStrSign = Base64.encodeToString(byte_arr5, 0);

            String[] fileNameSegments5 = fileSignature.getAbsolutePath().split("/");

            signFileName = fileSignature.getAbsolutePath().substring(fileSignature.getAbsolutePath().lastIndexOf("/") + 1);

        }
        else if (requestCode == 200 && resultCode == Activity.RESULT_CANCELED) {
            fileSignature = null;
            signatureImageView.setImageBitmap(null);
        }
        if (requestCode != GPSTracker.REQUEST_CHECK_SETTINGS && resultCode != Activity.RESULT_CANCELED) {
            Log.d ("requestCode:", "onActivityResult:" + requestCode);
            switch (requestCode) {
                case 0:
                    String path1 = ImagePath1;
                    file = new File (path1);
                    Log.d ("TAG", "onActivityResultIP1: " + ImagePath1);
                    Log.d ("TAG", "onActivityResultP1: " + path1);
                    scanFile (path1);
                    Bitmap bitmap;
                    BitmapFactory.Options bitmapOptions = new BitmapFactory.Options ();
                    bitmap = BitmapFactory.decodeFile (file.getAbsolutePath (),
                            bitmapOptions);
                    //Reducing file size by reducing image quality by Sudhakar 23August 2018
                    Log.d ("TAG", "onActivityResultBi: " + bitmap);
                    FileOutputStream out = null;
                    try {
                        out = new FileOutputStream (path1);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace ();
                        Toast.makeText (this, "File Not Found Exception", Toast.LENGTH_SHORT).show ();
                    }
                    bitmap = ImageHelper.compressImage (bitmap, bitmapOptions, path1);
                    bitmap.compress (Bitmap.CompressFormat.JPEG, 95, out);
                    imageView2.setImageBitmap (bitmap);
                    BitmapFactory.Options bitmapOptions111 = new BitmapFactory.Options ();
                    Bitmap bitmap111;
                    bitmap111 = BitmapFactory.decodeFile (file.getAbsolutePath (),
                            bitmapOptions111);
                    Log.d ("TAG", "ResultSignImgPath: +" + file.getAbsolutePath ());
                    bitmap111 = Shrinkmethod (file.getAbsolutePath (), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream = new ByteArrayOutputStream ();
                    bitmap111.compress (Bitmap.CompressFormat.PNG, 90, stream);
                    byte[] byte_arr = stream.toByteArray ();
                    // Encode Image to String
                    encodedStr1 = Base64.encodeToString (byte_arr, 0);
                    Log.d ("TAG", "onActEncodedStr1 " + encodedStr1);
                    String[] fileNameSegments = file.getAbsolutePath ().split ("/");
                    Log.d ("ImageUplaodInstall", "path:" + file.getAbsolutePath ());
                    fileName1 = file.getAbsolutePath ().substring (file.getAbsolutePath ().lastIndexOf ("/") + 1);
                    Log.d ("TAG", "onActFileName1: " + fileName1);
                    break;
                case 1:
                    String path2 = ImagePath2;
                    file1 = new File (path2);
                    scanFile (path2);
                    Bitmap bitmap1;
                    BitmapFactory.Options bitmapOptions1 = new BitmapFactory.Options ();
                    bitmap1 = BitmapFactory.decodeFile (file1.getAbsolutePath (),
                            bitmapOptions1);
                    //Reducing file size by reducing image quality by Sudhakar 23August 2018
                    FileOutputStream out1 = null;
                    try {
                        out1 = new FileOutputStream (path2);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace ();
                        Toast.makeText (this, "File Not Found Exception", Toast.LENGTH_SHORT).show ();
                    }
                    bitmap1 = ImageHelper.compressImage (bitmap1, bitmapOptions1, path2);
                    bitmap1.compress (Bitmap.CompressFormat.JPEG, 95, out1);
                    imageView4.setImageBitmap (bitmap1);
                    BitmapFactory.Options bitmapOptions222 = new BitmapFactory.Options ();
                    Bitmap bitmap222;
                    bitmap222 = BitmapFactory.decodeFile (file1.getAbsolutePath (),
                            bitmapOptions222);
                    Log.d ("TAG", "ResultSignImgPath: +" + file1.getAbsolutePath ());
                    bitmap222 = Shrinkmethod (file1.getAbsolutePath (), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream2 = new ByteArrayOutputStream ();
                    bitmap222.compress (Bitmap.CompressFormat.PNG, 90, stream2);
                    byte[] byte_arr2 = stream2.toByteArray ();
                    // Encode Image to String
                    encodedStr2 = Base64.encodeToString (byte_arr2, 0);
                    Log.d ("TAG", "onActEncodedStr1 " + encodedStr1);
                    String[] fileNameSegments2 = file1.getAbsolutePath ().split ("/");
                    Log.d ("ImageUplaodInstall", "path:" + file1.getAbsolutePath ());
                    fileName2 = file1.getAbsolutePath ().substring (file1.getAbsolutePath ().lastIndexOf ("/") + 1);
                    Log.d ("TAG", "onActFileName1: " + fileName2);
                    break;
                case 2:
                    String path3 = ImagePath3;
                    file2 = new File (path3);
                    scanFile (path3);
                    Bitmap bitmap2;
                    BitmapFactory.Options bitmapOptions2 = new BitmapFactory.Options ();
                    bitmap2 = BitmapFactory.decodeFile (file2.getAbsolutePath (),
                            bitmapOptions2);
                    //Reducing file size by reducing image quality by Sudhakar 23August 2018
                    FileOutputStream out2 = null;
                    try {
                        out2 = new FileOutputStream (path3);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace ();
                        Toast.makeText (this, "File Not Found Exception", Toast.LENGTH_SHORT).show ();
                    }
                    bitmap2 = ImageHelper.compressImage (bitmap2, bitmapOptions2, path3);
                    bitmap2.compress (Bitmap.CompressFormat.JPEG, 95, out2);
                    imageView6.setImageBitmap (bitmap2);
                    BitmapFactory.Options bitmapOptions333 = new BitmapFactory.Options ();
                    Bitmap bitmap333;
                    bitmap333 = BitmapFactory.decodeFile (file2.getAbsolutePath (),
                            bitmapOptions333);
                    Log.d ("TAG", "ResultSignImgPath: +" + file2.getAbsolutePath ());
                    bitmap333 = Shrinkmethod (file2.getAbsolutePath (), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream3 = new ByteArrayOutputStream ();
                    bitmap333.compress (Bitmap.CompressFormat.PNG, 90, stream3);
                    byte[] byte_arr3 = stream3.toByteArray ();
                    // Encode Image to String
                    encodedStr3 = Base64.encodeToString (byte_arr3, 0);
                    Log.d ("TAG", "onActEncodedStr1 " + encodedStr1);
                    String[] fileNameSegments3 = file2.getAbsolutePath ().split ("/");
                    Log.d ("ImageUplaodInstall", "path:" + file2.getAbsolutePath ());
                    fileName3 = file2.getAbsolutePath ().substring (file2.getAbsolutePath ().lastIndexOf ("/") + 1);
                    Log.d ("TAG", "onActFileName1: " + fileName2);
                    break;
                case 3:
                    String path4 = ImagePath4;
                    file3 = new File (path4);
                    scanFile (path4);
                    Bitmap bitmap3;
                    BitmapFactory.Options bitmapOptions3 = new BitmapFactory.Options ();
                    bitmap3 = BitmapFactory.decodeFile (file3.getAbsolutePath (),
                            bitmapOptions3);
                    //Reducing file size by reducing image quality by Sudhakar 23August 2018
                    FileOutputStream out3 = null;
                    try {
                        out3 = new FileOutputStream (path4);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace ();
                        Toast.makeText (this, "File Not Found Exception", Toast.LENGTH_SHORT).show ();
                    }
                    bitmap3 = ImageHelper.compressImage (bitmap3, bitmapOptions3, path4);
                    bitmap3.compress (Bitmap.CompressFormat.JPEG, 95, out3);
                    serialNumberSRCIV.setImageBitmap (bitmap3);
                    BitmapFactory.Options bitmapOptions444 = new BitmapFactory.Options ();
                    Bitmap bitmap444;
                    bitmap444 = BitmapFactory.decodeFile (file3.getAbsolutePath (),
                            bitmapOptions444);
                    Log.d ("TAG", "ResultSignImgPath: +" + file3.getAbsolutePath ());
                    bitmap444 = Shrinkmethod (file3.getAbsolutePath (), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream4 = new ByteArrayOutputStream ();
                    bitmap444.compress (Bitmap.CompressFormat.PNG, 90, stream4);
                    byte[] byte_arr4 = stream4.toByteArray ();
                    // Encode Image to String
                    encodedStrSerial = Base64.encodeToString (byte_arr4, 0);
                    Log.d ("TAG", "onActEncodedStr1 " + encodedStrSerial);
                    String[] fileNameSegments4 = file3.getAbsolutePath ().split ("/");
                    Log.d ("ImageUplaodInstall", "path:" + file3.getAbsolutePath ());
                    serialFileName = file3.getAbsolutePath ().substring (file3.getAbsolutePath ().lastIndexOf ("/") + 1);
                    Log.d ("TAG", "onActFileName1: " + serialFileName);
                    break;
                case 11:
                    if (resultCode == Activity.RESULT_OK) {
                        Uri selectImage = data.getData ();
                        try {
                            File mFile = new File (ImagePath1);
                            file = mFile;
                            ImagePath1 = file.getAbsolutePath ();
                            InputStream inputStream = getContentResolver ().openInputStream (selectImage);
                            Bitmap bitmap11 = BitmapFactory.decodeStream (inputStream);
                            FileOutputStream out11 = new FileOutputStream (ImagePath1);
                            try {
                                String filePath = PathUtil.getPath (this, selectImage);
                                //  encodedMethodImg1(filePath);
                                bitmap11 = ImageHelper.compressImageFromURI (filePath, this);
                            } catch (Exception e) {
                                e.printStackTrace ();
                                Log.d ("error:", "URISyntaxException");
                                bitmap11 = Utils.scaleBitmap (bitmap11, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }
                            bitmap11.compress (Bitmap.CompressFormat.JPEG, 90, out11);
                            Picasso.get ().load (file).resize (150, 150).memoryPolicy (MemoryPolicy.NO_CACHE).
                                    centerCrop ().into (imageView2);
                            System.out.println ("Image is browsed from gallary");
                            //bp = bitmap11;
                            encodedMethodImg1 (ImagePath1);
                        } catch (FileNotFoundException e1) {
                            // TODO Auto-generated catch block
                            Toast.makeText (getApplicationContext (),
                                            "Please take Pic in landscape mode", Toast.LENGTH_SHORT)
                                    .show ();
                        }
                    } else {
                        Toast.makeText (this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show ();
                    }
                    break;
                case 12:
                    if (resultCode == Activity.RESULT_OK) {
                        Uri selectImage1 = data.getData ();
                        try {
                            File mFile = new File (ImagePath2);
                            file1 = mFile;
                            ImagePath2 = file1.getAbsolutePath ();
                            InputStream inputStream = getContentResolver ().openInputStream (selectImage1);
                            Bitmap bitmap12 = BitmapFactory.decodeStream (inputStream);
                            FileOutputStream out12 = new FileOutputStream (ImagePath2);
                            try {
                                String filePath = PathUtil.getPath (this, selectImage1);
                                //   encodedMethodImg2 (filePath);
                                bitmap12 = ImageHelper.compressImageFromURI (filePath, this);
                            } catch (Exception e) {
                                e.printStackTrace ();
                                Log.d ("error:", "URISyntaxException");
                                bitmap12 = Utils.scaleBitmap (bitmap12, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }
                            bitmap12.compress (Bitmap.CompressFormat.JPEG, 90, out12);
                            Picasso.get ().load (file1).resize (150, 150).memoryPolicy (MemoryPolicy.NO_CACHE).
                                    centerCrop ().into (imageView4);
                            System.out.println ("Image is browsed from gallary");
                            //bp1 = bitmap12;
                            encodedMethodImg2 (ImagePath2);
                        } catch (FileNotFoundException e1) {
                            // TODO Auto-generated catch block
                            Toast.makeText (getApplicationContext (),
                                            "Please take Pic in landscape mode", Toast.LENGTH_SHORT)
                                    .show ();
                        }
                    } else {
                        Toast.makeText (this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show ();
                    }
                    break;
                case 13:
                    if (resultCode == Activity.RESULT_OK) {
                        Uri selectImage3 = data.getData ();
                        try {
                            File mFile = new File (ImagePath3);
                            file2 = mFile;
                            ImagePath3 = file2.getAbsolutePath ();
                            InputStream inputStream = getContentResolver ().openInputStream (selectImage3);
                            Bitmap bitmap13 = BitmapFactory.decodeStream (inputStream);
                            FileOutputStream out13 = new FileOutputStream (ImagePath3);
                            try {
                                String filePath = PathUtil.getPath (this, selectImage3);
                                //  encodedMethodImg3 (filePath);
                                bitmap13 = ImageHelper.compressImageFromURI (filePath, this);
                            } catch (Exception e) {
                                e.printStackTrace ();
                                Log.d ("error:", "URISyntaxException");
                                bitmap13 = Utils.scaleBitmap (bitmap13, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }
                            bitmap13.compress (Bitmap.CompressFormat.JPEG, 90, out13);
                            Picasso.get ().load (file2).resize (150, 150).memoryPolicy (MemoryPolicy.NO_CACHE).
                                    centerCrop ().into (imageView6);
                            System.out.println ("Image is browsed from gallary");
                            //bp2 = bitmap13;
                            encodedMethodImg3 (ImagePath3);
                        } catch (FileNotFoundException e1) {
                            // TODO Auto-generated catch block
                            Toast.makeText (getApplicationContext (),
                                            "Please take Pic in landscape mode", Toast.LENGTH_SHORT)
                                    .show ();
                        }
                    } else {
                        Toast.makeText (this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show ();
                    }
                    break;
                case 14:
                    if (resultCode == Activity.RESULT_OK) {
                        Uri selectImage4 = data.getData ();
                        try {
                            File mFile = new File (ImagePath4);
                            file3 = mFile;
                            ImagePath4 = file3.getAbsolutePath ();
                            InputStream inputStream = getContentResolver ().openInputStream (selectImage4);
                            Bitmap bitmap14 = BitmapFactory.decodeStream (inputStream);
                            FileOutputStream out14 = new FileOutputStream (ImagePath4);
                            try {
                                String filePath = PathUtil.getPath (this, selectImage4);
                                //  encodedMethodSerial (filePath);
                                bitmap14 = ImageHelper.compressImageFromURI (filePath, this);
                            } catch (Exception e) {
                                e.printStackTrace ();
                                Log.d ("error:", "URISyntaxException");
                                bitmap14 = Utils.scaleBitmap (bitmap14, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }
                            bitmap14.compress (Bitmap.CompressFormat.JPEG, 90, out14);
                            Picasso.get ().load (file3).resize (150, 150).memoryPolicy (MemoryPolicy.NO_CACHE).
                                    centerCrop ().into (serialNumberSRCIV);
                            System.out.println ("Image is browsed from gallary");
                            encodedMethodSerial (ImagePath4);
                        } catch (FileNotFoundException e1) {
                            // TODO Auto-generated catch block
                            Toast.makeText (getApplicationContext (),
                                            "Please take Pic in landscape mode", Toast.LENGTH_SHORT)
                                    .show ();
                        }
                    } else {
                        Toast.makeText (this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show ();
                    }
                    break;
            }
        } else {
            //Toast.makeText(this, "Result is cancelled", Toast.LENGTH_SHORT).show();
        }
    }

    private void scanFile(String file) {

        MediaScannerConnection.scanFile (this,
                new String[]{file}, null,
                (path, uri) -> {
                    Log.i ("ExternalStorage", "Scanned " + path + ":");
                    Log.i ("ExternalStorage", "-> uri=" + uri);
                });
    }

    private Bitmap Shrinkmethod(String file, int width, int height) {
        BitmapFactory.Options bitopt = new BitmapFactory.Options ();
        bitopt.inJustDecodeBounds = true;
        Bitmap bit = BitmapFactory.decodeFile (file, bitopt);
        int h = (int) Math.ceil (bitopt.outHeight / (float) height);
        int w = (int) Math.ceil (bitopt.outWidth / (float) width);
        if (h > 1 || w > 1) {
            if (h > w) {
                bitopt.inSampleSize = h;
            } else {
                bitopt.inSampleSize = w;
            }
        }
        bitopt.inJustDecodeBounds = false;
        bit = BitmapFactory.decodeFile (file, bitopt);
        return bit;
    }

    private void encodedMethodImg1(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split ("/");
            fileName1 = fileNameSegments[fileNameSegments.length - 1];
            if (new File (path).exists ()) {
                Bitmap bitmap = Shrinkmethod (path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream ();
                bitmap.compress (Bitmap.CompressFormat.PNG, 90, stream);
                byte[] byte_arr = stream.toByteArray ();
                // Encode Image to String
                encodedStr1 = Base64.encodeToString (byte_arr, 0);
                Log.d ("image_check", "EncodeGal1 :" + encodedStr1);
                Log.d ("TAG", "galFileName1 : " + fileName1);
            } else {
                encodedStr1 = "";
                Log.d ("image_check", " null SendImageToencodedProdImg: " + encodedStr1);
            }
        } else {
            fileName1 = "";
            encodedStr1 = "";
        }
    }

    private void encodedMethodImg2(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split ("/");
            fileName2 = fileNameSegments[fileNameSegments.length - 1];
            if (new File (path).exists ()) {
                Bitmap bitmap = Shrinkmethod (path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream ();
                bitmap.compress (Bitmap.CompressFormat.PNG, 90, stream);
                byte[] byte_arr = stream.toByteArray ();
                // Encode Image to String
                encodedStr2 = Base64.encodeToString (byte_arr, 0);
                Log.d ("image_check", "EncodeGal2 :" + encodedStr2);
                Log.d ("TAG", "galFileName2 : " + fileName2);
            } else {
                encodedStr2 = "";
                Log.d ("image_check", " null SendImageToencodedProdImg: " + encodedStr2);
            }
        } else {
            fileName2 = "";
            encodedStr2 = "";
        }
    }

    private void encodedMethodImg3(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split ("/");
            fileName3 = fileNameSegments[fileNameSegments.length - 1];
            if (new File (path).exists ()) {
                Bitmap bitmap = Shrinkmethod (path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream ();
                bitmap.compress (Bitmap.CompressFormat.PNG, 90, stream);
                byte[] byte_arr = stream.toByteArray ();
                // Encode Image to String
                encodedStr3 = Base64.encodeToString (byte_arr, 0);
                Log.d ("image_check", "EncodeGal3 :" + encodedStr3);
                Log.d ("TAG", "galFileName3 : " + fileName3);
            } else {
                encodedStr3 = "";
                Log.d ("image_check", " null SendImageToencodedProdImg: " + encodedStr3);
            }
        } else {
            fileName3 = "";
            encodedStr3 = "";
        }
    }

    private void encodedMethodSerial(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split ("/");
            serialFileName = fileNameSegments[fileNameSegments.length - 1];
            if (new File (path).exists()) {
                Bitmap bitmap = Shrinkmethod (path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream ();
                bitmap.compress (Bitmap.CompressFormat.PNG, 90, stream);
                byte[] byte_arr = stream.toByteArray ();
                encodedStrSerial = Base64.encodeToString (byte_arr, 0);

            } else {
                encodedStrSerial = "";

            }
        } else {
            serialFileName = "";
            encodedStrSerial = "";
        }
    }

    @Override
    protected void onStart() {
        super.onStart ();
        gpsTracker.onStart ();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {

        super.onRequestPermissionsResult (requestCode, permissions, grantResults);
        try {
            if (requestCode == 401) {
                ACCESS_COARSE_LOCATION = grantResults[0] == PackageManager.PERMISSION_GRANTED;
                ACCESS_FINE_LOCATION = grantResults[1] == PackageManager.PERMISSION_GRANTED;
                if (ACCESS_FINE_LOCATION && ACCESS_COARSE_LOCATION) {
                    if (NetUtils.checkConnection (getApplicationContext ())) {
                       // pDialog.show ();
                        gpsTracker.checkLocationSettings ();
                        flagCanUpdateLocation = true;
                     /*   new Handler ().postDelayed (() -> {
                            if (pDialog.isShowing ()) {
                                pDialog.dismiss ();
                            }
                        }, 30000);
                        */
                    } else {
                        Toast.makeText (getApplicationContext(), "Please turn on internet", Toast.LENGTH_LONG).show ();
                    }
                } else {
                    Log.d ("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission not Granted");
                }
            }
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @Override
    public void updated(String new_address, EditCustomer type) {
        if(new_address!=null && !new_address.isEmpty()){
            if(type==EditCustomer.ADDRESS){
              binding.address.setText(new_address);
            }
            else if(type==EditCustomer.NAME){
              binding.name.setText(new_address);
            }
        }

    }

    @Override
    public void updates() {
        finish();
    }

    @Override
    @NotNull
    public AMCEditViewModel getViewModel() {
        GenericViewModelFactory<AMCEditViewModel> factory = new GenericViewModelFactory<>(AMCEditViewModel.class, () -> {
             return  new AMCEditViewModel(new AMCUseCase(new CommonRepositoryImp()));
        });
        return new ViewModelProvider (this,factory).get (AMCEditViewModel.class);
    }

    @Override
    @NotNull
    public ActivityAmcEditBinding getViewBinding() {
        return ActivityAmcEditBinding.inflate (getLayoutInflater ());
    }

    @Override
    public void onBackPressed() {
        showExitDialog();
    }

    private void showExitDialog() {

        LayoutInflater inflater = (LayoutInflater) getSystemService(LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.exit_logout, null);

        final Dialog dialog = new Dialog(AMCEdit.this);
        dialog.setContentView(view);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        if(isPaymentVersion() && isPaymentDoneCheck()){
            ((TextView)  view.findViewById(R.id.msg)).setText("Are you sure? Payment has already been completed. Please close the call.");
            ((Button)  view.findViewById(R.id.cancel)).setText("STAY");
            ((Button)  view.findViewById(R.id.logoutFinal)).setText("EXIT");
        }

        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        view.findViewById(R.id.cancel).setOnClickListener(view12 -> dialog.dismiss());
        view.findViewById(R.id.logoutFinal).setOnClickListener(view1 -> {
            dialog.dismiss();
            super.onBackPressed();
        });
        dialog.show();
    }

    private boolean canLaunchInvoicePicker() {
        long now = SystemClock.elapsedRealtime();
        if (isInvoicePickerLaunching || (now - lastInvoiceClickTime) < 800L) {
            return false;
        }
        lastInvoiceClickTime = now;
        isInvoicePickerLaunching = true;
        return true;
    }

    private void launchInvoiceCamera() {
        if (invoicePicker == null) {
            isInvoicePickerLaunching = false;
            return;
        }
        isInvoicePickerLaunching = true;
        try {
            invoicePicker.captureFromCamera();
        } catch (ActivityNotFoundException e) {
            isInvoicePickerLaunching = false;
            Toast.makeText(this, "No camera app found", Toast.LENGTH_SHORT).show();
        } catch (SecurityException e) {
            isInvoicePickerLaunching = false;
            Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            isInvoicePickerLaunching = false;
            Toast.makeText(this, "Unable to open camera: " + e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void launchInvoiceGallery() {
        if (invoicePicker == null) {
            isInvoicePickerLaunching = false;
            return;
        }
        isInvoicePickerLaunching = true;
        try {
            invoicePicker.pickFromGallery();
        } catch (ActivityNotFoundException e) {
            isInvoicePickerLaunching = false;
            Toast.makeText(this, "No gallery app found", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            isInvoicePickerLaunching = false;
            Toast.makeText(this, "Unable to open gallery: " + e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        isInvoicePickerLaunching = false;
        Utils.checkSimValidation(this, sharedPrefs);
    }
}