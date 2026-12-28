package com.csplmrepair.microtek.ui.service.installation.pending;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static com.csplmrepair.microtek.ui.server.ServerNameKt.getToolbarHeading;
import static com.csplmrepair.microtek.ui.server.ServerNameKt.isLithiumBuild;
import static com.csplmrepair.microtek.ui.utils.common.AppVersionControlKt.isPaymentVersion;
import static java.sql.DriverManager.println;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.media.MediaScannerConnection;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.CallLog;
import android.provider.MediaStore;
import com.csplmrepair.imageaccesslib.launcher.ImageAccessPicker;
import com.csplmrepair.imageaccesslib.model.ImageResult;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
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
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.aabrandutils.takeimage.TakeImage;
import com.csplmrepair.microtek.aabrandutils.takeimage.TakePicture;
import com.csplmrepair.microtek.data.imp.CommonRepositoryImp;
import com.csplmrepair.microtek.data.model.AmcPaymentItem;
import com.csplmrepair.microtek.data.model.BankNameModel;
import com.csplmrepair.microtek.data.model.GstDTO;
import com.csplmrepair.microtek.data.model.GstInfoDTO;
import com.csplmrepair.microtek.data.model.InstallationPaymentItem;
import com.csplmrepair.microtek.data.model.PaymentStatusDetailModel;
import com.csplmrepair.microtek.data.remote.paymentgatway.DoPaymentPreview;
import com.csplmrepair.microtek.data.remote.paymentgatway.PaymentMode;
import com.csplmrepair.microtek.data.remote.paymentgatway.PaymentStatus;
import com.csplmrepair.microtek.domain.usecase.AMCUseCase;
import com.csplmrepair.microtek.domain.usecase.InstallationUseCase;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.CancelReasonModel;
import com.csplmrepair.microtek.data.model.InstaPendingReasonModel;
import com.csplmrepair.microtek.data.model.InstallationModel;
import com.csplmrepair.microtek.data.model.PartnerTypeModel;
import com.csplmrepair.microtek.data.model.RepairStatusModel;
import com.csplmrepair.microtek.data.model.RequestReasonModel;
import com.csplmrepair.microtek.data.model.Stock;
import com.csplmrepair.microtek.databinding.InstallationPendingBinding;
import com.csplmrepair.microtek.databinding.InstallationSiteDetailViewBinding;
import com.csplmrepair.microtek.ui.base.GenericViewModelFactory;
import com.csplmrepair.microtek.ui.service.amc.pending.AMCEdit;
import com.csplmrepair.microtek.ui.service.amc.pending.AMCEditViewModel;
import com.csplmrepair.microtek.ui.service.complaints.pending.inverter.PendingEdit;
import com.csplmrepair.microtek.ui.service.shared.CustomerSignatureActivity;
import com.csplmrepair.microtek.ui.utils.BarcodePortrait;
import com.csplmrepair.microtek.ui.utils.CallDurationReceiver;
import com.csplmrepair.microtek.ui.utils.Constant;
import com.csplmrepair.microtek.ui.utils.CryptoUtils;
import com.csplmrepair.microtek.ui.utils.DataSingleton;
import com.csplmrepair.microtek.ui.utils.DataSingletonJson;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.DialerHelper;
import com.csplmrepair.microtek.ui.utils.ImageHelper;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.NewSyncCallback;
import com.csplmrepair.microtek.ui.utils.PathUtil;
import com.csplmrepair.microtek.ui.utils.ProgressDialogHandler;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.Validate;
import com.csplmrepair.microtek.ui.utils.WebApi;
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimageV1.cameralibrary1.filemanager.CGName;
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimageV1.cameralibrary1.filemanager.CGUtils;
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimagev2.data.FileDetail;
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimagev2.model.Detail;
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimagev2.name.ImageFileName;
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimagev2.name.Register;
import com.csplmrepair.microtek.ui.utils.cameragallery.takeimagev2.util.TakeImageUtils;
import com.csplmrepair.microtek.ui.utils.dopvalidation.installation.ValidateInstallationRequest;
import com.csplmrepair.microtek.ui.utils.editviews.EditAlert;
import com.csplmrepair.microtek.ui.utils.editviews.EditCustomer;
import com.csplmrepair.microtek.ui.utils.location_module.StalkerCallback;
import com.csplmrepair.microtek.ui.utils.service.GPSTracker;
import com.csplmrepair.microtek.ui.utils.validation.ValidationManagerKt;
import com.csplmrepair.microtek.ui.utils.validation.ValidationResult;
import com.google.android.gms.common.ConnectionResult;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.loopj.android.http.RequestParams;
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
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class InstallationEdit extends BaseActivity<InstallationPendingBinding, InstallEditVM> implements View.OnClickListener, /*MyAlert.MyAlertListener,*/ EditAlert.EditListener, NewSyncCallback, GPSTracker.GPSTrackerListener, StalkerCallback {

    private static final String TAG = "InStalEdit";
    public int RESULT_CODE = -1;
    TextView dopTextView;
    File file, file1, file2, fileSignature, folder;
    ImageView imageView_GL1, imageView_GL2, imageView_GL3, add_row, remove_row, captureImage, captureImage1, captureImage2;
    LinearLayout signatureLayout, pendingReasonLayout, closeReasonLayout, title_part_pending, part_pending_layout, scm_layout;
    ImageView captureSignatureImageView, signatureImageView;
    boolean flagSerialNumberImageMandatory = true;
    ContentValues mContentValues;
    Uri picUri1, picUri2, picUri3;
    String ImagePath1 = "", ImagePath2 = "", ImagePath3 = "", mSerialno, PATH;
    boolean flagCanUpdate = false;
    boolean ic, ic1, ic2, ic3, ig, ig1, ig2, ig3;
    String model_id;
    ProgressDialogHandler pdm;
    SharedPrefs sharedPrefs;
    DataSync dataSyncService;
    String encodedProdImg = "", fileName = "";
    ArrayList<Stock> partConsumeList;
    String fileName1 = "", fileName2 = "", fileName3 = "";
    String encodedStr1 = "", encodedStr2 = "", encodedStr3 = "";
    Bitmap bp = null;
    Bitmap bp1 = null;
    Bitmap bp2 = null;
    InstallationModel installationModel;
    //location
    boolean flagCanUpdateLocation = true;
    TextView jobLocation;
    String jobLocationString = "";
    double lat, lon;
    String realTimeStr = "";
    String[] permsLocation = {"android.permission.ACCESS_COARSE_LOCATION", "android.permission.ACCESS_FINE_LOCATION"};
    int permsRequestCodeLocation = 401;
    GPSTracker gpsTracker;
    boolean ACCESS_COARSE_LOCATION;
    boolean ACCESS_FINE_LOCATION;
    private TextView eng_name, customer_id, installation_no, installation_date, serial_no, product_name, model,
            manufactured_exp_date, date_installation, proposed_date_of_installation, customer_address1, customer_city, customer_mobile,
            customer_state;
    private Spinner pending_reason, status, closeReason;
    private EditText remark, scm;
    private ArrayList<RepairStatusModel> repairStatusList;
    private ArrayList<RequestReasonModel> reqReasonList1;
    private ArrayList<InstaPendingReasonModel> reqReasonList;
    private ArrayList<String> closeReasonList;
    private ArrayAdapter<RepairStatusModel> statusAdapter;
    private ArrayAdapter<RequestReasonModel> reqReasonAdapter1;
    private ArrayAdapter<InstaPendingReasonModel> reqReasonAdapter;
    private ArrayAdapter<String> closeReasonAdapter;
    private View view;
    private Button save;
    ProgressBar save_btn_pd;
    private Intent i;
    private String manufacturing_date = "", primary_sale_date = "", calulationSource = "", origin = "", secondarySaleDate = "", tertiarySaleDate = "";
    private String job_no;
    private RequestQueue requestQueue;
    private Gson gson;
    private int mYear, mMonth, mDay;
    //  private String dop = "";
    private String dop = "";
    private String PathImageSignature;
    private Button edit, SCMBtn;
/*    private MyAlert myAlert;*/
    private EditAlert addressEditAlert1;
    private ProgressDialog pd;
    private boolean canGetLocation = true;
    private TextView realTime;
    private int TIME_INTERVAL = 30000;
    private List<GstDTO.AddressList> gstAddressList = new ArrayList<>();
    private String VERSION_NAME = "";
    private InstallationPendingBinding binding;
    private InstallEditVM viewModel;
    private String signatureFileName = "", encodedStrSignature = "";
    private File file4;
    private String ImagePath6 = "", fileName6 = "", other_encodedStr = "";
    private ImageAccessPicker image1Picker;
    private ImageAccessPicker image2Picker;
    private ImageAccessPicker image3Picker;
    private ImageAccessPicker imageSignaturePicker;
    private ImageAccessPicker imageOtherPicker;
    private ImageAccessPicker transactionPicker;
    private ImageAccessPicker earthingPicker;
    private ImageAccessPicker productSolarPicker;
    private ImageAccessPicker writingPicker;
    private ImageAccessPicker dcdbPicker;
    private ImageAccessPicker acdbPicker;
    private ImageAccessPicker panelAnglePicker;
    private ImageAccessPicker connectionPicker;
    private ImageAccessPicker panelGroutingPicker;
    private ImageAccessPicker dcBreakerPicker;
    private ImageAccessPicker inputACBreakerPicker;
    private ImageAccessPicker acOutputBreakerPicker;
    private ImageAccessPicker productRoomConditionPicker;

    private Uri erthingUri, productUri, writingUri, dcdbUri, acdbUri, panelAngleUri, connectionUri, panelGroutinhUri,
            inputACBreakerUri, productRoomConditionUri, dcBreakerUri, acOutputBreakerUri;
    private ActivityResultLauncher<Intent> earthingLauncher, productLauncher, writingLaucher, dcdbLauncher, acdbLauncher,
            panelAngleLauncher, panelGroutinhLauncher, connectionLauncher, inputACBreakerLauncher,
            productRoomConditionLauncher, dcBreakerLauncher, acOutputBreakerLauncher;

    private LinearLayout whatsAppSpinnerLty2;



    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setStatusAndNavigation(getBind().main);

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#173584"));

        try {
            VERSION_NAME = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }


        binding = getBind();
        viewModel = getViewModel();

        init();
        initLauncher();
        initComponent();
        initListener();
        initObserver();
        initRequest();

    }
    private void handleSolarImageResult(ImageFileName fileName, ImageView imageView, ImageResult result) {
        if (result != null) {
            try {
                Uri uri = result.getUri();
                imageView.setImageURI(uri);
                File mFile = result.asFileBlocking(this);
                String path = Register.Path.Companion.filePath(fileName, job_no);
                FileDetail.Companion.obj().set(fileName, new Detail(mFile, null, path, uri));
                TakeImageUtils.Companion.getObj().encodeFromUri(this, fileName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    private void handleTransactionImageResult(ImageResult result) {
        if (result != null) {
            try {
                Uri uri = result.getUri();
                transactionImagePath = CGUtils.Companion.getPath(CGName.TRANSACTION, installationModel.getJob_no());
                File file = viewModel.file(transactionImagePath);
                DataSingleton.getInstance().fileMap.put(CGName.TRANSACTION, file);
                DataSingleton.getInstance().filePathMap.put(CGName.TRANSACTION, transactionImagePath);
                binding.transactionImgView.setImageURI(uri);
                viewModel.createEncodedString(this, CGName.TRANSACTION, uri, transactionImagePath);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    private void initLauncher() {

        image1Picker = new ImageAccessPicker(this, result -> {
            if (result != null) {
                handleImage1Result(result);
            }
            return kotlin.Unit.INSTANCE;
        });

        image2Picker = new ImageAccessPicker(this, result -> {
            if (result != null) {
                handleImage2Result(result);
            }
            return kotlin.Unit.INSTANCE;
        });

        image3Picker = new ImageAccessPicker(this, result -> {
            if (result != null) {
                handleImage3Result(result);
            }
            return kotlin.Unit.INSTANCE;
        });

        imageSignaturePicker = new ImageAccessPicker(this, result -> {
            if (result != null) {
                handleImageSignatureResult(result);
            }
            return kotlin.Unit.INSTANCE;
        });

        imageOtherPicker = new ImageAccessPicker(this, result -> {
            if (result != null) {
                handleImageOtherResult(result);
            }
            return kotlin.Unit.INSTANCE;
        });

        transactionPicker = new ImageAccessPicker(this, result -> {
            handleTransactionImageResult(result);
            return kotlin.Unit.INSTANCE;
        });

        earthingPicker = new ImageAccessPicker(this, result -> {
            handleSolarImageResult(ImageFileName.EARTHING_IMG, binding.earthingIV, result);
            return kotlin.Unit.INSTANCE;
        });

        productSolarPicker = new ImageAccessPicker(this, result -> {
            handleSolarImageResult(ImageFileName.PRODUCT_IMG, binding.productIV, result);
            return kotlin.Unit.INSTANCE;
        });

        writingPicker = new ImageAccessPicker(this, result -> {
            handleSolarImageResult(ImageFileName.WRITING_IMG, binding.writingIV, result);
            return kotlin.Unit.INSTANCE;
        });

        dcdbPicker = new ImageAccessPicker(this, result -> {
            handleSolarImageResult(ImageFileName.DCDB_IMG, binding.dcdbIV, result);
            return kotlin.Unit.INSTANCE;
        });

        acdbPicker = new ImageAccessPicker(this, result -> {
            handleSolarImageResult(ImageFileName.ACDB_IMG, binding.acdbIV, result);
            return kotlin.Unit.INSTANCE;
        });

        panelAnglePicker = new ImageAccessPicker(this, result -> {
            handleSolarImageResult(ImageFileName.PANEL_ANGAL_IMG, binding.panelAngleIV, result);
            return kotlin.Unit.INSTANCE;
        });

        connectionPicker = new ImageAccessPicker(this, result -> {
            handleSolarImageResult(ImageFileName.CONECTION_IMG, binding.conenctionsIV, result);
            return kotlin.Unit.INSTANCE;
        });

        panelGroutingPicker = new ImageAccessPicker(this, result -> {
            handleSolarImageResult(ImageFileName.PANEL_GROUTING, binding.panelGroutingIV, result);
            return kotlin.Unit.INSTANCE;
        });

        dcBreakerPicker = new ImageAccessPicker(this, result -> {
            handleSolarImageResult(ImageFileName.DC_BREAKER, binding.dcBreakerIV, result);
            return kotlin.Unit.INSTANCE;
        });

        inputACBreakerPicker = new ImageAccessPicker(this, result -> {
            handleSolarImageResult(ImageFileName.INPUT_AC_BREAKER, binding.inputACBreakerIV, result);
            return kotlin.Unit.INSTANCE;
        });

        acOutputBreakerPicker = new ImageAccessPicker(this, result -> {
            handleSolarImageResult(ImageFileName.AC_OUTPUT_BREAKER, binding.acOutputBreakerIV, result);
            return kotlin.Unit.INSTANCE;
        });

        productRoomConditionPicker = new ImageAccessPicker(this, result -> {
            handleSolarImageResult(ImageFileName.PRODUCT_ROOM_CONDITION, binding.productRoomConditionIV, result);
            return kotlin.Unit.INSTANCE;
        });
    }

    private void handleImage1Result(ImageResult result) {
        try {
            File mFile = result.asFileBlocking(this);
            if (mFile != null) {
                file = mFile;
                ImagePath1 = file.getAbsolutePath();
                fileName1 = file.getName();
                encodedStr1 = result.asBase64Blocking(this);
                if (captureImage != null) {
                    Picasso.get().load(result.getUri()).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(captureImage);
                }
                ic = true;
            }
        } catch (Exception e) {
            Toast.makeText(this, "Image 1 error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void handleImage2Result(ImageResult result) {
        try {
            File mFile = result.asFileBlocking(this);
            if (mFile != null) {
                file1 = mFile;
                ImagePath2 = file1.getAbsolutePath();
                fileName2 = file1.getName();
                encodedStr2 = result.asBase64Blocking(this);
                if (captureImage1 != null) {
                    Picasso.get().load(result.getUri()).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(captureImage1);
                }
                ic1 = true;
            }
        } catch (Exception e) {
            Toast.makeText(this, "Image 2 error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void handleImage3Result(ImageResult result) {
        try {
            File mFile = result.asFileBlocking(this);
            if (mFile != null) {
                file2 = mFile;
                ImagePath3 = file2.getAbsolutePath();
                fileName3 = file2.getName();
                encodedStr3 = result.asBase64Blocking(this);
                if (captureImage2 != null) {
                    Picasso.get().load(result.getUri()).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(captureImage2);
                }
                ic2 = true;
            }
        } catch (Exception e) {
            Toast.makeText(this, "Image 3 error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void handleImageSignatureResult(ImageResult result) {
        try {
            File mFile = result.asFileBlocking(this);
            if (mFile != null) {
                fileSignature = mFile;
                PathImageSignature = fileSignature.getAbsolutePath();
                signatureFileName = fileSignature.getName();
                encodedStrSignature = result.asBase64Blocking(this);
                if (signatureImageView != null) {
                    Picasso.get().load(result.getUri()).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(signatureImageView);
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Signature error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void handleImageOtherResult(ImageResult result) {
        try {
            File mFile = result.asFileBlocking(this);
            if (mFile != null) {
                file4 = mFile;
                ImagePath6 = file4.getAbsolutePath();
                fileName6 = file4.getName();
                other_encodedStr = result.asBase64Blocking(this);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Other image error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private boolean underAging;


    private List<InstallationPaymentItem> paymentDonePartList = new ArrayList<>() ;
    private void FreezFieldsAfterPayment(List<InstallationPaymentItem> paymentItem) {

        paymentDonePartList.clear();
        paymentDonePartList.addAll(paymentItem);

        if(!paymentItem.isEmpty()){

            InstallationPaymentItem item = paymentItem.get(0);

            setFinalTotalAmt(item.getTotalAmt());

            partnerTypeId = item.getPartnerId();

            if(!item.getPartnerNameVal().isEmpty()){
                binding.spinnerPartnerType.setVisibility(GONE);
                binding.tvPartnerType.setVisibility(VISIBLE);
                binding.tvPartnerType.setText(item.getPartnerTypeName());
                binding.tvPartnerTypeDetails.setText(item.getPartnerTypeName());
            }

            if(!repairStatusList.isEmpty()){
                for(int i=0;i<repairStatusList.size();i++){
                    if(repairStatusList.get(i).getStatus_id().equalsIgnoreCase("48")){
                        status.setSelection(i);
                        status.setEnabled(false);
                    }

                }
            }

            if(item.getCardCharges()!=null && !item.getCardCharges().isEmpty()) {
                viewModel.percentValue = Double.parseDouble(item.getCardCharges());
            }


        }

        if(isCards){
            binding.radioCard.setChecked(true);
        }

        showPaymentGatewayBtn(false);
        binding.radioGroup.setEnabled(false);
        hideNetBankingAndCheque(true);

    }

    private void hideNetBankingAndCheque(boolean b) {
        if (b) {
            binding.radioNetBanking.setVisibility(GONE);
            binding.radioCheque.setVisibility(GONE);
        } else {
            binding.radioNetBanking.setVisibility(VISIBLE);
            binding.radioCheque.setVisibility(VISIBLE);
        }
    }

    private  String partnerTypeId="";


    private boolean whatsAppMobileSaveValid() {

        if(whatsMobileDSp2.getSelectedItemPosition()==0){
            Toast.makeText(this, "Please select WhatsApp Mobile", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }


    private void whatsAppSaveBtnVisible(boolean b) {
        if(b){
            whatsappSaveBtn2.setVisibility(VISIBLE);
            whatsAppPb2.setVisibility(GONE);
        }else{

            whatsappSaveBtn2.setVisibility(GONE);
            whatsAppPb2.setVisibility(VISIBLE);
        }
    }

    private  void setbankNameAdapter(List<BankNameModel> bankNameModelList){
        ArrayAdapter<BankNameModel> bankNameAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, bankNameModelList);
        bankNameAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.bankNameSpinner.setAdapter(bankNameAdapter);
    }

    private boolean isPaymentStatusSuccessful = false;
    private boolean isCards = false;

    private void initObserver() {


        viewModel.whatsAppSaveLiveData.observe(this, responseList -> {

            whatsAppSaveBtnVisible(true);

            if(!responseList.isEmpty()){

                if(responseList.get(0).getMsg()!=null){
                    Toast.makeText(this, responseList.get(0).getMsg(), Toast.LENGTH_SHORT).show();
                }

                if("1".equalsIgnoreCase(responseList.get(0).getStatus())){
                    installationModel.setWhatsapp_no_flag("Y");
                    installationModel.setWhatsapp_no(whatsMobileDSp2.getSelectedItem().toString());
                    whatsappSaveBtn2.setVisibility(GONE);
                    whatsAppPb2.setVisibility(GONE);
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


                        binding.engName.setText(gstDetailsList.get(0));
//                        binding.customerAddress1.setText(gstDetailsList.get(1));
                        binding.customerAddress1.setText(gstAddressList.get(binding.gstAddressSpinner.getSelectedItemPosition()).getAddress());

                        binding.customerCity.setText(gstDetailsList.get(2));
                        binding.customerState.setText(gstDetailsList.get(3));

                        if(Constant.CUSTOMER_TYPE.equalsIgnoreCase(installationModel.getCustomer_type())){
                            installationModel.setCustomer_type(Constant.Corporate_TYPE);
                            binding.customerCatgry.setText(Constant.Corporate_TYPE);
                            binding.status.setSelection(0);
                        }

                        binding.gstAddressLty.setVisibility(GONE);
                        binding.editAddress.setEnabled(false);
                        binding.editAddress.setBackground(getResources().getDrawable(R.drawable.grey_circle,null));

                        binding.editName.setEnabled(false);
                        binding.editName.setBackground(getResources().getDrawable(R.drawable.grey_circle,null));

                        binding.gstConfirm.setEnabled(false);
                        binding.gstConfirm.setBackground(getResources().getDrawable(R.drawable.grey_circle,null));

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

        viewModel.bankNameLiveData.observe(this, bankNameModelList -> {
            if(!bankNameModelList.isEmpty()){
                setbankNameAdapter(bankNameModelList);
            }
        });

        viewModel.uploadPaymentImgLiveData.observe(this, amcSerialImgResponses -> {

            if (!amcSerialImgResponses.isEmpty()) {

                Toast.makeText(this, "Payment Images Saved Successfully", Toast.LENGTH_SHORT).show();

                if(ImagePath1.isEmpty() && ImagePath2.isEmpty() && ImagePath3.isEmpty() && encodedProdImg.isEmpty()) {

                    viewModel.saveComplaint(sharedPrefs.getEngId());
                }
                else {
                    viewModel.updateImage();
                }

            }
            else{

                Toast.makeText(this, "Payment Images Response Empty", Toast.LENGTH_SHORT).show();
                viewModel.setLoader(false);
                saveBtnGONE(false);
            }
        });

        viewModel.paymentItemLiveData.observe(this, paymentItem -> {
            if(!paymentItem.isEmpty()){
                FreezFieldsAfterPayment(paymentItem);
            }
        });

        viewModel.paymentStatusLiveData.observe(this, paymentStatusList -> {

            isCards = false;
            if (!paymentStatusList.isEmpty()) {

                PaymentStatusDetailModel payStatusModel = paymentStatusList.get(0);

                if (payStatusModel != null && payStatusModel.getPaymentStatus() != null) {

                    if (payStatusModel.getPaymentStatus().equalsIgnoreCase("CHARGED")) {

                        viewModel.setOnlinePaymentDone(true);

                        binding.status.setSelection(2);
                        binding.status.setEnabled(false);

                        isPaymentStatusSuccessful = true;
                        paymentTotalAmt = payStatusModel.getAmount();


                        if(payStatusModel.getPaymentMethod().equalsIgnoreCase(getResources().getString(R.string.paymentMethodCard))){
                            isCards =true;

                            binding.radioCard.setChecked(true);
                            binding.radioCard.setVisibility(VISIBLE);

                            binding.radioupi.setEnabled(false);
                            binding.radioupi.setChecked(false);
                            binding.radioupi.setVisibility(GONE);

                            selectedUPIPaymentDoneSaveModeUPI(getString(R.string.ByCard));

                        }
                        else{

                            binding.radioupi.setVisibility(VISIBLE);
                            binding.radioupi.setChecked(true);

                            binding.radioCard.setEnabled(false);
                            binding.radioCard.setChecked(false);
                            binding.radioCard.setVisibility(GONE);

                            selectedUPIPaymentDoneSaveModeUPI(getString(R.string.ByUPI));

                        }

                        showPaymentGatewayBtn(false);

                        binding.radioNetBanking.setChecked(false);
                        binding.radioCheque.setChecked(false);
                        binding.radiocash.setChecked(false);

                        binding.radiocash.setVisibility(GONE);
                        hideNetBankingAndCheque(true);
                        binding.bankBranchNameLty.setVisibility(GONE);
                        binding.bankNameLty.setVisibility(GONE);
                        binding.bankIFSCCodeLty.setVisibility(GONE);
                        binding.transactionImageLayout.setVisibility(GONE);
                        binding.transactionRemark.setVisibility(VISIBLE);


                        disableGSTEditOption(true);

                        showTransactionIdField(true);

                        updatePaymentStatusField(true,PaymentStatus.PAYMENT_SUCCESSFUL);

                        binding.transactionId.setText(payStatusModel.getTxnId());
                        transactionDate = payStatusModel.getTxnDate();

                        viewModel.savePartAtTimeOfPay(installationModel.getJob_no());



                    }else{
                        viewModel.setOnlinePaymentDone(false);
                        isPaymentStatusSuccessful = false;
                        paymentTotalAmt = "0.00";
                    }


                }
            }


        });

        viewModel.CheckUnderAgingComplaintCallLiveData.observe(this, list -> {
            if (list != null && !list.isEmpty()) {
                if (list.get(0) != null) {
                    if (list.get(0).getNot_allow_pna().equalsIgnoreCase("Y")) {
                        // binding.alert.setVisibility(GONE);
                        underAging = true;
                        // dataSyncService.getMethodSharedPere.Companion.getBaseUrl()+WebApi.REPAIR_STATUS_INSTALLATION, 3);
                    } else {
                        //  binding.alert.setVisibility(VISIBLE);
                        underAging = false;
                        //  dataSyncService.getMethodSharedPere.Companion.getBaseUrl()+WebApi.REPAIR_STATUS_INSTALLATION, 3);
                    }
                } else {
                    // dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.REPAIR_STATUS_INSTALLATION, 3);
                }
            } else {
                // dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.REPAIR_STATUS_INSTALLATION, 3);
            }

        });

        viewModel.getPartnerTypeLiveData().observe(this, this::PartnerType);

        viewModel.getLoaderLiveData().observe(this, aBoolean -> {
            if (aBoolean) pd.show();
            else pd.dismiss();
        });

        viewModel.getMessageLiveData().observe(this, string -> Toast.makeText(InstallationEdit.this, string, Toast.LENGTH_SHORT).show());

        viewModel.getErrorLiveData().observe(this, string -> Toast.makeText(InstallationEdit.this, string, Toast.LENGTH_SHORT).show());

        viewModel.cityStateLiveData.observe(this, cityStateList -> {

            if (cityStateList != null && !cityStateList.isEmpty()) {

                if(cityStateList.get(0).getErrorCode()!=null && "1".equalsIgnoreCase(cityStateList.get(0).getErrorCode())){
                    Toast.makeText(this, cityStateList.get(0).getMsg(), Toast.LENGTH_SHORT).show();
                }
                else{

                    pincodeSaveBtnVisiblity(true);

                    com.csplmrepair.microtek.data.model.CityStateModel model = cityStateList.get(0);

                    if (model.getCityName() != null && !model.getCityName().isEmpty()) {
                        binding.customerCity.setText(model.getCityName());
                    }
                    if (model.getStateName() != null && !model.getStateName().isEmpty()) {
                        binding.customerState.setText(model.getStateName());
                    }
                    if (installationModel != null) {
                        if (model.getCityName() != null) installationModel.setCity(model.getCityName());
                        if (model.getStateName() != null) installationModel.setState(model.getStateName());
                    }

                    Toast.makeText(this, "Location fetched successfully", Toast.LENGTH_SHORT).show();
                }


            }
        });

        viewModel.pincodeUpdateLiveData.observe(this, response -> {
            if (response != null && !response.isEmpty()) {

                findPincodeBtnVisibility();
                com.csplmrepair.microtek.data.model.SaveCompResp res = response.get(0);
                Toast.makeText(this, res.getMsg() != null ? res.getMsg() : "Pincode updated successfully", Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.saveCompliantLiveData.observe(this, amcSaveCompResps -> {

            if (amcSaveCompResps != null && !amcSaveCompResps.isEmpty()) {

                if (amcSaveCompResps.get(0).getStatus() != null) {

                    if ("1".equalsIgnoreCase(amcSaveCompResps.get(0).getStatus())) {

                        Toast.makeText(this, "Complaint  Saved Successfully", Toast.LENGTH_SHORT).show();
                        finish();

                    } else {
                        Toast.makeText(this, "Somthing went wrong try again..: status is " + amcSaveCompResps.get(0).getStatus(), Toast.LENGTH_SHORT).show();
                        saveBtnGONE(false);
                    }

                } else {
                    Toast.makeText(this, "Complaint can't save Status null : Contact to Admin", Toast.LENGTH_SHORT).show();
                    saveBtnGONE(false);
                }

            } else {
                Toast.makeText(this, "Complaint can't save Response null or Empty : Contact to Admin", Toast.LENGTH_SHORT).show();
                viewModel.setLoader(false);
                saveBtnGONE(false);

            }


        });

        viewModel.updateImgLiveData.observe(this, amcSerialImgResponses -> {

            if (!amcSerialImgResponses.isEmpty()) {

                Toast.makeText(this, "All Images Saved Successfully", Toast.LENGTH_SHORT).show();

                viewModel.saveComplaint(sharedPrefs.getEngId());
                viewModel.setLoader(false);
                saveBtnGONE(false);

            } else {

                Toast.makeText(this, "Images Response Empty ", Toast.LENGTH_SHORT).show();

                viewModel.setLoader(false);
                saveBtnGONE(false);

            }
        });

        viewModel.updateSiteImgLiveData.observe(this, amcSerialImgResponses -> {

            if (!amcSerialImgResponses.isEmpty()) {

                Toast.makeText(this, "Site Images Saved Successfully", Toast.LENGTH_SHORT).show();

                if (ImagePath1.isEmpty() && ImagePath2.isEmpty() && ImagePath3.isEmpty() && encodedProdImg.isEmpty()) {

                    viewModel.saveComplaint(sharedPrefs.getEngId());
                    viewModel.setLoader(false);
                    saveBtnGONE(false);

                } else {
                    viewModel.updateImage();
                    viewModel.setLoader(false);
                }

            } else {

                Toast.makeText(this, "Site Images Response Empty", Toast.LENGTH_SHORT).show();
                viewModel.setLoader(false);
                saveBtnGONE(false);
            }
        });

    }

    private void pincodeSaveBtnVisiblity(boolean b) {
        if(b){
            binding.btnSavePincode.setVisibility(VISIBLE);
        }else{
            binding.btnSavePincode.setVisibility(GONE);
        }

    }

    private void findPincodeBtnVisibility() {
        if(installationModel!=null && (installationModel.getPincode().length()!=6 || installationModel.getCity().isEmpty() || installationModel.getState().isEmpty())){
            binding.btnFindPincode.setVisibility(VISIBLE);
        }
        else if(binding.pincodeEd.length()!=6 || binding.customerCity.getText().toString().isEmpty() || binding.customerCity.getText().toString().isEmpty()){
            binding.btnFindPincode.setVisibility(VISIBLE);
        }else{
            binding.btnFindPincode.setVisibility(GONE);
            pincodeSaveBtnVisiblity(false);
            binding.pincodeEd.setEnabled(false);
        }
    }
    private void saveBtnGONE(boolean b) {

        if (b) {
            save.setVisibility(GONE);
            save_btn_pd.setVisibility(View.VISIBLE);
            save.setEnabled(false);

        } else {
            save.setVisibility(View.VISIBLE);
            save_btn_pd.setVisibility(GONE);
            save.setEnabled(true);
        }
    }

    private void initRequest() {

        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl() + WebApi.GET_INSTALLATION_DETAIL + job_no, 2);
        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl() + WebApi.GET_CANCEL_REASON + Constant.Instal, 7);
        getAttendanceStatus();

    }


    private void initListener() {

        initItemSelectedListener();
        initClickedListener();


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

    public void LastCall(View view) {

        binding.PHONESave.setBackground(getResources().getDrawable(R.drawable.button_color_bg));

        pd = new ProgressDialog(this);
        pd.setMessage("Please wait...");
        pd.setCancelable(false);
        pd.setIndeterminate(false);
        pd.show();
        try {

            StringBuffer sb = new StringBuffer();
            Cursor cur = this.getContentResolver().query(CallLog.Calls.CONTENT_URI, null, null, null, android.provider.CallLog.Calls.DATE + " DESC");

            int number = cur.getColumnIndex(CallLog.Calls.NUMBER);
            int duration = cur.getColumnIndex(CallLog.Calls.DURATION);
            int calltype = cur.getColumnIndex(CallLog.Calls.TYPE);
            int a = cur.getColumnIndex(CallLog.Calls.DATE);

            while (cur.moveToNext()) {
                String phNumber = cur.getString(number);
                String Type = cur.getString(calltype);
                String callDate = cur.getString(a);
                SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String dateString = formatter.format(new Date(Long.parseLong(callDate)));
                SimpleDateFormat formatter1 = new SimpleDateFormat("HH:mm:ss");
                String time = formatter1.format(new Date(Long.parseLong(callDate)));
                SimpleDateFormat formatter2 = new SimpleDateFormat("yyyy-MM-dd");
                String date = formatter2.format(new Date(Long.parseLong(callDate)));
                String curentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

                try {

                    if (phNumber.length() == 13) {
                        phNumber = phNumber.substring(3);
                    }

                    String num = binding.customerMobile.getText().toString();

                    if (num.length() == 13) {
                        num = num.substring(3);
                    }
                    if (Type.equals("2") && phNumber.equals(num) && date.equals(curentDate)) {
                        String callDuration = secondsToTimeString(Long.parseLong(cur.getString(duration)));
                        sb.append(phNumber + "," + Type + "," + dateString + "," + callDuration);
                        JSONObject jsonObject = new JSONObject();
                        if (!callDuration.equals("00:00:00")) {
                            jsonObject.put("call_duration", callDuration);
                            jsonObject.put("start_time", CallDurationReceiver.start_time);
                            jsonObject.put("end_time", CallDurationReceiver.end_time);
                            jsonObject.put("job_no", job_no);
                            jsonObject.put("eng_id", sharedPrefs.getEngId());
                            jsonObject.put("call_time", time);
                            jsonObject.put("call_date", date);
                            postCallData(this, jsonObject);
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
            if (pd.isShowing()) {
                pd.dismiss();
            }
            cur.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void postCallData(Context context, JSONObject map) {
        pd.show();
        binding.PHONESave.setBackground(getResources().getDrawable(R.drawable.button_color_bg));
        requestQueue = Volley.newRequestQueue(context);
        if (NetUtils.checkConnection(context)) {

            JSONArray jsonArray = new JSONArray();
            jsonArray.put(map);
            StringRequest request = new StringRequest(Request.Method.POST, SharedPere.Companion.getBaseUrl() + WebApi.calllog, response -> {

                if (response != null) {
                    try {
                        if (pd.isShowing()) {
                            pd.dismiss();
                        }
                        JSONArray jsonArray1 = new JSONArray(response);
                        for (int i = 0; i < jsonArray1.length(); i++) {
                            JSONObject jsonObject = jsonArray1.getJSONObject(i);
                            if (jsonObject.has("status")) {
                                String status = jsonObject.getString("status");
                                String msg = jsonObject.getString("msg");
                                if (status.equals("1")) {
                                    Toast.makeText(context, "" + msg, Toast.LENGTH_SHORT).show();
                                    binding.PHONESave.setBackground(getResources().getDrawable(R.drawable.cardview_bg));
                                } else {
                                    Toast.makeText(context, "" + msg, Toast.LENGTH_SHORT).show();
                                    binding.PHONESave.setBackground(getResources().getDrawable(R.drawable.cardview_bg));
                                }
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            }, error -> {
                if (pd.isShowing()) {
                    pd.dismiss();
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
            request.setRetryPolicy(new DefaultRetryPolicy((1000 * 60) * 5, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(request);
            requestQueue.getCache().clear();

        } else {
            // Toast.makeText(PendingEdit.this, "Please Connect to internet", Toast.LENGTH_SHORT).show();
        }
    }

    private CallDurationReceiver callDurationReceiver = new CallDurationReceiver();

    private void editDetails(EditCustomer editType) {

        Bundle bundle = new Bundle();

        bundle.putString("doc_no", installationModel.getInstallation_no());
        bundle.putString("customer_id", installationModel.getCust_id());
        bundle.putString("type", "JOB"/*AMC*/);
        bundle.putString("old", installationModel.getAddress1());
        bundle.putString("eid", sharedPrefs.getEngId());

        if (editType.equals(EditCustomer.NAME)) {
            bundle.putString("EDIT_TO", EditCustomer.NAME.name());
            bundle.putString("old", installationModel.getName());
        } else if (editType.equals(EditCustomer.ADDRESS)) {
            bundle.putString("EDIT_TO", EditCustomer.ADDRESS.name());
            bundle.putString("old", installationModel.getAddress1());
        }


        EditAlert addressEditAlert1 = new EditAlert();
        addressEditAlert1.setEditListener(this);
        addressEditAlert1.show(getFragmentManager(), "");
        addressEditAlert1.setArguments(bundle);
    }


    private void paymentRadioGroupValidation(PaymentMode checkedRadioBtn){

        switch(checkedRadioBtn){

            case BY_CASH:

                binding.radioupi.setChecked(false);
                binding.radiocash.setChecked(true);
                binding.radioNetBanking.setChecked(false);
                binding.radioCheque.setChecked(false);

                finalAmtOnRadioSection();


                showPaymentGatewayBtn(false);

                clearTransactionId();
                showTransactionIdField(false);

                binding.transactionImgView.setImageDrawable(null);
                binding.transactionImageLayout.setVisibility(GONE);
                binding.transactionImageTitle.setText("Transaction Image");

                binding.chequeNoEd.getText().clear();
                binding.chequeNoEd.setVisibility(GONE);

                binding.bankNameLty.setVisibility(GONE);
                binding.bankNameEd.setVisibility(GONE);
                binding.bankBranchNameLty.setVisibility(GONE);
                binding.bankIFSCCodeLty.setVisibility(GONE);

                binding.transactionRemark.getText().clear();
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

                finalAmtOnRadioSection();

                showPaymentGatewayBtn(false);


                clearTransactionId();
                showTransactionIdField(false);

                binding.chequeNoEd.getText().clear();
                binding.chequeNoEd.setVisibility(VISIBLE);

                binding.transactionImgView.setImageDrawable(null);
                binding.transactionImageTitle.setText("Cheque Image: ");
                binding.transactionImageLayout.setVisibility(VISIBLE);

                binding.bankNameLty.setVisibility(VISIBLE);
                binding.bankNameEd.setVisibility(VISIBLE);
                binding.bankBranchNameLty.setVisibility(VISIBLE);
                binding.bankIFSCCodeLty.setVisibility(VISIBLE);

                binding.transactionRemark.getText().clear();
                binding.transactionRemark.setVisibility(VISIBLE);

                break;

            case BY_INTERNET_BANKING:

                binding.radioupi.setChecked(false);
                binding.radiocash.setChecked(false);
                binding.radioNetBanking.setChecked(true);
                binding.radioCheque.setChecked(false);

                finalAmtOnRadioSection();

                showPaymentGatewayBtn(false);

                clearTransactionId();
                showTransactionIdField(true);

                binding.transactionImgView.setImageDrawable(null);
                binding.transactionImageTitle.setText("Transaction Image: ");
                binding.transactionImageLayout.setVisibility(VISIBLE);

                binding.chequeNoEd.getText().clear();
                binding.chequeNoEd.setVisibility(GONE);

                binding.bankNameLty.setVisibility(GONE);
                binding.bankNameEd.setVisibility(GONE);
                binding.bankBranchNameLty.setVisibility(GONE);
                binding.bankIFSCCodeLty.setVisibility(GONE);

                binding.transactionRemark.getText().clear();
                binding.transactionRemark.setVisibility(VISIBLE);

                break;

        }



    }


    private void selectedUPIMode() {

        selectedUPIPaymentDoneSaveModeUPI(getString(R.string.ByUPI));

        binding.radioupi.setChecked(true);
        binding.radiocash.setChecked(false);
        binding.radioNetBanking.setChecked(false);
        binding.radioCheque.setChecked(false);

        finalAmtOnRadioSection();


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

            binding.transactionImgView.setImageDrawable(null);
            binding.transactionImageLayout.setVisibility(GONE);
            binding.transactionImageTitle.setText("Transaction Image:");



        }
        else{

            showPaymentGatewayBtn(false);


            binding.transactionImgView.setImageDrawable(null);
            binding.transactionImageLayout.setVisibility(VISIBLE);
            binding.transactionImageTitle.setText("Transaction Image:");

            clearTransactionId();
            showTransactionIdField(true);

        }

        binding.chequeNoEd.getText().clear();
        binding.chequeNoEd.setVisibility(GONE);


        binding.bankNameLty.setVisibility(GONE);
        binding.bankNameEd.setVisibility(GONE);
        binding.bankBranchNameLty.setVisibility(GONE);
        binding.bankIFSCCodeLty.setVisibility(GONE);

        binding.transactionRemark.getText().clear();
        binding.transactionRemark.setVisibility(VISIBLE);

    }

    private void cardMode() {

        selectedUPIPaymentDoneSaveModeUPI(getString(R.string.ByCard));

        binding.radioupi.setChecked(false);
        binding.radioCard.setChecked(true);
        binding.radiocash.setChecked(false);
        binding.radioNetBanking.setChecked(false);
        binding.radioCheque.setChecked(false);

        finalAmtOnRadioSection();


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

            binding.transactionImgView.setImageDrawable(null);
            binding.transactionImageLayout.setVisibility(GONE);
            binding.transactionImageTitle.setText("Transaction Image:");


        }
        else{

            showPaymentGatewayBtn(false);

            binding.transactionImgView.setImageDrawable(null);
            binding.transactionImageLayout.setVisibility(VISIBLE);
            binding.transactionImageTitle.setText("Transaction Image:");

            clearTransactionId();
            showTransactionIdField(true);

        }

        binding.chequeNoEd.getText().clear();
        binding.chequeNoEd.setVisibility(GONE);

        binding.bankNameLty.setVisibility(GONE);
        binding.bankNameEd.setVisibility(GONE);
        binding.bankBranchNameLty.setVisibility(GONE);
        binding.bankIFSCCodeLty.setVisibility(GONE);

        binding.transactionRemark.getText().clear();
        binding.transactionRemark.setVisibility(VISIBLE);

    }


    private void setFinalTotalAmt(double amt) {
        setFinalTotalAmt(String.valueOf(amt));

    }

    private String paymentTotalAmt = "";
    private void setFinalTotalAmt(String amt) {
        if(isPaymentStatusSuccessful){
            binding.serviceChargeEdt.setText(paymentTotalAmt);
        }
        else{
            binding.serviceChargeEdt.setText(amt);
        }

    }

    private void selectedUPIPaymentDoneSaveModeUPI(String paymentMode) {
        checkPaymentRadioBtn = paymentMode;
      //  Toast.makeText(this, checkPaymentRadioBtn, Toast.LENGTH_SHORT).show();
        Log.d("TAGFGG","Ins mode:"+checkPaymentRadioBtn);
    }

    private void finalAmtOnRadioSection() {

        if(!isPaymentStatusSuccessful){
            if(binding.radiocash.isChecked()){

                viewModel.percentValue = 0.00;

                binding.chargesCashHandLty.setVisibility(VISIBLE);

                String cash = calculateCashInHand();
                binding.chargesCashHand.setText(cash);
                String totalAmt = installationModel.getService_charge();

                if(!totalAmt.isEmpty() && !cash.isEmpty()){
                    double amtAfterAddingCashCharges = viewModel.addCashInHand(totalAmt,cash);
                    setFinalTotalAmt(amtAfterAddingCashCharges);
                }
                else{
                    setFinalTotalAmt(totalAmt);

                }

            }
            else if(binding.radioCard.isChecked() /*|| binding.radioNetBanking.isChecked()*/){

                binding.chargesCashHandLty.setVisibility(GONE);
                binding.chargesCashHand.setText(viewModel.DEFAULT_DOUBLE_STR);

                double finalTotalAmt =Utils.roundTo2Decimal(viewModel.addCardCharges(installationModel.getService_charge()));
                setFinalTotalAmt(finalTotalAmt);

            }
            else{

                viewModel.percentValue = 0.00;

                binding.chargesCashHandLty.setVisibility(GONE);
                binding.chargesCashHand.setText(viewModel.DEFAULT_DOUBLE_STR);

                setFinalTotalAmt(installationModel.getService_charge());


            }
        }


    }

    private String calculateCashInHand() {

        if(binding.chargesCashHandLty.getVisibility()==GONE) return "";

        String totalAmt = installationModel.getService_charge();

        if(totalAmt.isEmpty() || totalAmt.startsWith("0") || totalAmt.startsWith("-")) return "";

        if(Double.parseDouble(totalAmt)<=1500) return "100";
        if(Double.parseDouble(totalAmt)>1500) return "200";


        return "";
    }

    private boolean paymentItemJsonIsValid() {

        if(binding.status.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please Select AMC Status", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (installationModel.getService_charge().isEmpty() || installationModel.getService_charge().startsWith("0")) {
            Toast.makeText(this, "Invalid  Amount", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(binding.spinnerPartnerType.getVisibility() ==VISIBLE && binding.spinnerPartnerType.getSelectedItemPosition() == 0 ) {
            Toast.makeText(this, "Please Select Partner Name", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;

    }

    private String checkPaymentRadioBtn ="";

    private  String transactionImagePath="";
    private Uri transcationUri;
    private ActivityResultLauncher<Intent> paymentLauncher;


    private void getCloseJsonTest() {

        try
        {

            paymentJson(false);

           //String random = UUID.randomUUID().toString();
            String random = Utils.generateUnixTimestamp();

            jsonObject.put("unique_flag",random);

            JSONObject jsonBeforeEncoded = new JSONObject();


            jsonBeforeEncoded.put("job_no",installationModel.getJob_no());
            jsonBeforeEncoded.put("order_amt",binding.serviceChargeEdt.getText().toString());
            jsonBeforeEncoded.put("cust_id",installationModel.getCust_id());
            jsonBeforeEncoded.put("cust_mobile",installationModel.getContact_no());
            jsonBeforeEncoded.put("job_detail_json",new JSONArray().put(jsonObject));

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


    private boolean isPaymentDoneCheck() {
        return viewModel.isPaymentBuild() && paymentRadioBtn() && binding.dopayment.getVisibility()==GONE && binding.transactionId.getVisibility()==VISIBLE && !binding.transactionId.getText().toString().isEmpty();
    }

    private boolean paymentRadioBtn() {
        return binding.radioupi.isChecked() || binding.radioCard.isChecked();
    }

    private boolean doPaymentButtonVisibilityValid() {
        return viewModel.isPaymentBuild() && paymentRadioBtn() && binding.dopayment.getVisibility()==GONE ;
    }


    private final ArrayList<String> gstDetailsList = new ArrayList<>();

    private boolean gstDetailsFlag = false;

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

    public void showResponseCancelable(String title,String msg) {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(msg).setPositiveButton("OK", (dialog, id) -> {

            String address = gstDetailsList.get(1);

            if(binding.gstAddressSpinner.getSelectedItem()!=null){
                address =  binding.gstAddressSpinner.getSelectedItem().toString();
            }

            viewModel.saveGSTDetails(
                    installationModel.getJob_no(),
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

    private void initClickedListener() {

        whatsappSaveBtn2.setOnClickListener(view -> {

            if(whatsAppMobileSaveValid()){
                whatsAppSaveBtnVisible(false);
                viewModel.saveWhatsAppNumber(
                        installationModel.getJob_no(),
                        sharedPrefs.getEngId(),
                        "",
                        "",
                        "",
                        whatsMobileDSp2.getSelectedItem().toString(),
                        "Y"
                );
            }
        });

        binding.gstConfirm.setOnClickListener(v -> {
            if(!gstDetailsFlag || binding.gstTv.getText().length()!=15){
                Toast.makeText(this, "Invalid GST No...", Toast.LENGTH_SHORT).show();
            }else if(binding.engName.getText().toString().isEmpty() || binding.customerAddress1.getText().toString().isEmpty() || binding.customerCity.getText().toString().isEmpty()){
                Toast.makeText(this, "Invalid GST Details: verify name,address,city", Toast.LENGTH_SHORT).show();
            }else if(binding.gstAddressLty.getVisibility()==VISIBLE && binding.gstAddressSpinner.getSelectedItemPosition()==0){
                Toast.makeText(InstallationEdit.this, "Please Select GST Address First..", Toast.LENGTH_SHORT).show();
            }
            else{


                if(Constant.CUSTOMER_TYPE.equalsIgnoreCase(installationModel.getCustomer_type())){
                    showResponseCancelable("Are you sure?","The entered GST number and displayed GST details are valid. I would like to change the customer category from Customer to Corporate.");
                }
                else{
                    String address = gstDetailsList.get(1);

                    if(binding.gstAddressSpinner.getSelectedItem()!=null){
                        address =  binding.gstAddressSpinner.getSelectedItem().toString();
                    }

                    viewModel.saveGSTDetails(
                            installationModel.getJob_no(),
                            installationModel.getCustomer_type(),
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

        binding.dopayment.setOnClickListener(view -> {
            if(paymentItemJsonIsValid()){
                getCloseJsonTest();
            }
            /*if(paymentItemJsonIsValid()){
                getCloseJson();
            }*/
        });


        binding.transactionImgCam.setOnClickListener(v -> { if (transactionPicker != null) transactionPicker.captureFromCamera(); });
        binding.transactionImgGL.setOnClickListener(v -> { if (transactionPicker != null) transactionPicker.pickFromGallery(); });

        binding.editName.setOnClickListener(v -> {
            editDetails(EditCustomer.NAME);
        });

        binding.editAddress.setOnClickListener(v -> {
            editDetails(EditCustomer.ADDRESS);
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
            }else{
                String type = "INSTALLATION";
                String docNo = installationModel != null ? installationModel.getInstallation_no() : "";
                String custId = installationModel != null ? installationModel.getCust_id() : "";
                String state = installationModel != null && installationModel.getState() != null ? installationModel.getState() : "";
                String city = installationModel != null && installationModel.getCity() != null ? installationModel.getCity() : "";
                String eid = sharedPrefs != null ? sharedPrefs.getEngId() : "";
                viewModel.updateCustomerPincode(type, docNo, custId, pincode, state, city, eid, "", "", "");
            }

        });

        binding.customerMobile.setOnClickListener((View v) -> {
            try {
                registerReceiver(callDurationReceiver, filter);
            } catch (Exception e) {
                e.printStackTrace();
            }

            PendingEdit.callDuration = binding.customerMobile.getText().toString();
            PendingEdit.callsave = 1;
            DialerHelper.open(this, "" + binding.customerMobile.getText().toString());

        });

        binding.includeTool.toolbarBack.setOnClickListener(view -> onBackPressed());

        save.setOnClickListener(this);

        SCMBtn.setOnClickListener(v -> scmCodeReSend());


        binding.earthingCamera.setOnClickListener(v -> { if (earthingPicker != null) earthingPicker.captureFromCamera(); });
        binding.earthingGL.setOnClickListener(v -> { if (earthingPicker != null) earthingPicker.pickFromGallery(); });
        binding.productCam.setOnClickListener(v -> { if (productSolarPicker != null) productSolarPicker.captureFromCamera(); });
        binding.productGL.setOnClickListener(v -> { if (productSolarPicker != null) productSolarPicker.pickFromGallery(); });
        binding.writingCamera.setOnClickListener(v -> { if (writingPicker != null) writingPicker.captureFromCamera(); });
        binding.writingGL.setOnClickListener(v -> { if (writingPicker != null) writingPicker.pickFromGallery(); });
        binding.dcdbCamera.setOnClickListener(v -> { if (dcdbPicker != null) dcdbPicker.captureFromCamera(); });
        binding.dcdbGL.setOnClickListener(v -> { if (dcdbPicker != null) dcdbPicker.pickFromGallery(); });
        binding.acdbCam.setOnClickListener(v -> { if (acdbPicker != null) acdbPicker.captureFromCamera(); });
        binding.acdbGL.setOnClickListener(v -> { if (acdbPicker != null) acdbPicker.pickFromGallery(); });
        binding.panelAngleCam.setOnClickListener(v -> { if (panelAnglePicker != null) panelAnglePicker.captureFromCamera(); });
        binding.panelAngleGL.setOnClickListener(v -> { if (panelAnglePicker != null) panelAnglePicker.pickFromGallery(); });
        binding.conenctionsCam.setOnClickListener(v -> { if (connectionPicker != null) connectionPicker.captureFromCamera(); });
        binding.conenctionsGL.setOnClickListener(v -> { if (connectionPicker != null) connectionPicker.pickFromGallery(); });
        binding.panelGroutingCam.setOnClickListener(v -> { if (panelGroutingPicker != null) panelGroutingPicker.captureFromCamera(); });
        binding.panelGroutingGL.setOnClickListener(v -> { if (panelGroutingPicker != null) panelGroutingPicker.pickFromGallery(); });
        binding.dcBreakerCam.setOnClickListener(v -> { if (dcBreakerPicker != null) dcBreakerPicker.captureFromCamera(); });
        binding.dcBreakerGL.setOnClickListener(v -> { if (dcBreakerPicker != null) dcBreakerPicker.pickFromGallery(); });


        binding.inputACBreakerCam.setOnClickListener(v -> { if (inputACBreakerPicker != null) inputACBreakerPicker.captureFromCamera(); });
        binding.inputACBreakerGL.setOnClickListener(v -> { if (inputACBreakerPicker != null) inputACBreakerPicker.pickFromGallery(); });

        binding.acOutputBreakerCam.setOnClickListener(v -> { if (acOutputBreakerPicker != null) acOutputBreakerPicker.captureFromCamera(); });
        binding.acOutputBreakerGL.setOnClickListener(v -> { if (acOutputBreakerPicker != null) acOutputBreakerPicker.pickFromGallery(); });

        binding.productRoomConditionCam.setOnClickListener(v -> { if (productRoomConditionPicker != null) productRoomConditionPicker.captureFromCamera(); });
        binding.productRoomConditionGL.setOnClickListener(v -> { if (productRoomConditionPicker != null) productRoomConditionPicker.pickFromGallery(); });
    }



    void upiPayment() {
        Intent intent = new Intent(this, DoPaymentPreview.class);
        intent.putExtra("name",binding.engName.getText().toString());
        intent.putExtra("mobile",installationModel.getContact_no());
        intent.putExtra("jobNo",installationModel.getJob_no());
        intent.putExtra("paymentMode",checkPaymentRadioBtn);
        intent.putExtra("customerId",installationModel.getCust_id());
        intent.putExtra("total_amt",binding.serviceChargeEdt.getText().toString());
        intent.putExtra("additional_amt","");

        startActivityForResult(intent,Constant.PENDING_RETURN);
    }

    private String transactionDate ="";
    private JSONObject paymentJson(boolean isSaveJson) {
        try{

            JSONObject payJsonObject = new JSONObject();

            payJsonObject.put("payment_mode", checkPaymentRadioBtn);
            if(!paymentDonePartList.isEmpty()){
                payJsonObject.put("card_charges", paymentDonePartList.get(0).getCardCharges());
            }else{
                payJsonObject.put("card_charges",viewModel.percentValue);
            }

            payJsonObject.put("cr_book_no","");
            payJsonObject.put("cr_no","");

            if(paymentRadioBtn()){

                payJsonObject.put("trn_no",binding.transactionId.getText().toString());

                if(viewModel.isPaymentBuild()){
                    payJsonObject.put("txn_date",transactionDate);
                    payJsonObject.put("payment_path","");
                    payJsonObject.put("fileName_payment","");
                    payJsonObject.put("encodedString_payment","");
                }
                else{
                    payJsonObject.put("encodedString_payment","");
                    payJsonObject.put("txn_date",binding.realTime.getText());
                    if(transactionImagePath!=null && !transactionImagePath.isEmpty()){
                        payJsonObject.put("payment_path",transactionImagePath);
                        payJsonObject.put("fileName_payment",transactionImagePath);

                    }
                }

                payJsonObject.put("bank_name","");
                payJsonObject.put("ifsc_code","");
                payJsonObject.put("branch_name","");

            }
            else if(binding.radiocash.isChecked()){

                payJsonObject.put("trn_no","");
                payJsonObject.put("txn_date",binding.realTime.getText());

                payJsonObject.put("payment_path","");
                payJsonObject.put("fileName_payment","");
                payJsonObject.put("encodedString_payment","");

                payJsonObject.put("bank_name","");
                payJsonObject.put("ifsc_code","");
                payJsonObject.put("branch_name","");

            }
            else if(binding.radioNetBanking.isChecked()){


                payJsonObject.put("trn_no",binding.transactionId.getText().toString());
                payJsonObject.put("txn_date",binding.realTime.getText());

                payJsonObject.put("encodedString_payment","");
                if(transactionImagePath!=null && !transactionImagePath.isEmpty()){
                    payJsonObject.put("payment_path",transactionImagePath);
                    payJsonObject.put("fileName_payment",transactionImagePath);
                }else{
                    payJsonObject.put("payment_path","");
                    payJsonObject.put("fileName_payment","");
                }

                payJsonObject.put("bank_name","");
                payJsonObject.put("ifsc_code","");
                payJsonObject.put("branch_name","");

            }
            else if(binding.radioCheque.isChecked()){


                payJsonObject.put("trn_no",binding.chequeNoEd.getText().toString());
                payJsonObject.put("txn_date",binding.realTime.getText());

                payJsonObject.put("encodedString_payment","");
                if(transactionImagePath!=null && !transactionImagePath.isEmpty()){
                    payJsonObject.put("payment_path",transactionImagePath);
                    payJsonObject.put("fileName_payment",transactionImagePath);
                }else{
                    payJsonObject.put("payment_path","");
                    payJsonObject.put("fileName_payment","");
                }


                if(binding.bankNameSpinner.getVisibility()==VISIBLE && !isOther(binding.bankNameSpinner.getSelectedItem().toString())){
                    payJsonObject.put("bank_name",binding.bankNameSpinner.getSelectedItem());
                }else if(binding.bankNameEd.getVisibility()==VISIBLE && isOther(binding.bankNameSpinner.getSelectedItem().toString())){
                    payJsonObject.put("bank_name",binding.bankNameEd.getText());
                }

                payJsonObject.put("ifsc_code",binding.bankIFSCCode.getText());
                payJsonObject.put("branch_name",binding.bankbranchName.getText());

            }
            else{

                payJsonObject.put("trn_no","");
                payJsonObject.put("txn_date","");

                payJsonObject.put("payment_path","");
                payJsonObject.put("fileName_payment","");
                payJsonObject.put("encodedString_payment","");

                payJsonObject.put("bank_name","");
                payJsonObject.put("ifsc_code","");
                payJsonObject.put("branch_name","");

            }


            payJsonObject.put("other_trn_remark",  binding.transactionRemark.getText());

            if(isSaveJson){ return payJsonObject; }
            else{

                saveBaseJson();

                jsonObject.put("close_reason", closeReason.getSelectedItem().toString());
                jsonObject.put("part_consume",  new JSONArray());
                jsonObject.put("remark", remark.getText().toString());
                jsonObject.put("scm", scm.getText().toString());
                jsonObject.put("online_solar_id", binding.spOnlineSolar.getSelectedItem() == null ? "" : binding.spOnlineSolar.getSelectedItem());
                jsonObject.put("online_solar_remark ", binding.onlineSolarRemark.getText().toString());
                jsonObject.put("partnerId", partnerTypeList.get(binding.spinnerPartnerType.getSelectedItemPosition()).getSapId());
                jsonObject.put("partnerType", partnerTypeList.get(binding.spinnerPartnerType.getSelectedItemPosition()).getType());

                jsonObject.put("paymentList",new JSONArray().put(payJsonObject));

                jsonObject.put("service_charge",installationModel.getService_charge());
                jsonObject.put("totalAmt",installationModel.getService_charge());
                jsonObject.put("cash_handle_charg","");
                jsonObject.put("trn_no","");
                if(binding.radioCheque.isChecked()){
                    jsonObject.put("trn_no",binding.chequeNoEd.getText().toString());
                }else if(binding.radioNetBanking.isChecked()){
                    jsonObject.put("trn_no",binding.transactionId.getText().toString());
                }
                jsonObject.put("payment_path",transactionImagePath);
                jsonObject.put("fileName_payment","");
                jsonObject.put("other_trn_remark",  binding.transactionRemark.getText());

                return jsonObject;

            }



        }
        catch (Exception ee){
            return new JSONObject();
        }


    }

    private Spinner whatsMobileDSp2;
    private ProgressBar whatsAppPb2;
    private Button whatsappSaveBtn2;

    private void initWhatsappSpinner() {

        ArrayList<String> whatsappList = new ArrayList<>();
        whatsappList.add("Please Select");

        String contactNo = installationModel.getContact_no();
        String alternateContact = installationModel.getAlternate_contact();
        String whatsappNo = installationModel.getWhatsapp_no();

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

        whatsMobileDSp2.setAdapter(whatsappAdapter);

        // Set WhatsApp number if already available
        if (whatsappNo != null && !whatsappNo.isEmpty()) {

                whatsappSaveBtn2.setVisibility(GONE);
            whatsAppPb2.setVisibility(GONE);

            int position = whatsappAdapter.getPosition(whatsappNo);

            if (position > 0) {
                whatsMobileDSp2.setSelection(position);
                whatsMobileDSp2.setEnabled(false);
            }

        } else if (alternateContact == null || alternateContact.isEmpty()) {

            // Only primary contact is available
            if (whatsappList.size() == 2) {
                whatsMobileDSp2.setSelection(1);
                whatsMobileDSp2.setEnabled(false);
            }
        }
    }


    private void earthingImage(ActivityResult result) {

        if (result.getResultCode() == Activity.RESULT_OK) {

            ImageFileName fileName = ImageFileName.EARTHING_IMG;

            if (result.getData() == null) {

                binding.earthingIV.setImageURI(erthingUri);

                TakeImageUtils.Companion.getObj().encodeFromPath(fileName);

            } else {

                String path = Register.Path.Companion.filePath(fileName, job_no);

                Uri uri = result.getData().getData();

                if (uri != null) {

                    binding.earthingIV.setImageURI(uri);

                    FileDetail.Companion.obj().set(fileName, new Detail(null, null, path, uri));

                    TakeImageUtils.Companion.getObj().encodeFromUri(InstallationEdit.this, fileName);

                }

            }

        }
    }

    private void productImgLauncher(ActivityResult result) {

        if (result.getResultCode() == Activity.RESULT_OK) {

            ImageFileName fileName = ImageFileName.PRODUCT_IMG;

            if (result.getData() == null) {

                binding.productIV.setImageURI(productUri);

                TakeImageUtils.Companion.getObj().encodeFromPath(fileName);

            } else {

                String path = Register.Path.Companion.filePath(fileName, job_no);

                Uri uri = result.getData().getData();

                if (uri != null) {

                    binding.productIV.setImageURI(uri);

                    FileDetail.Companion.obj().set(fileName, new Detail(null, null, path, uri));

                    TakeImageUtils.Companion.getObj().encodeFromUri(InstallationEdit.this, fileName);


                }

            }

        }
    }


    private void PanelGroutinhImgLauncher(ActivityResult result) {

        if (result.getResultCode() == Activity.RESULT_OK) {

            ImageFileName fileName = ImageFileName.PANEL_GROUTING;

            if (result.getData() == null) {

                binding.panelGroutingIV.setImageURI(panelGroutinhUri);

                TakeImageUtils.Companion.getObj().encodeFromPath(fileName);

            } else {

                String path = Register.Path.Companion.filePath(fileName, job_no);

                Uri uri = result.getData().getData();

                if (uri != null) {

                    binding.panelGroutingIV.setImageURI(uri);

                    FileDetail.Companion.obj().set(fileName, new Detail(null, null, path, uri));

                    TakeImageUtils.Companion.getObj().encodeFromUri(InstallationEdit.this, fileName);


                }

            }

        }
    }

    private void ConnectionImgLauncher(ActivityResult result) {

        if (result.getResultCode() == Activity.RESULT_OK) {

            ImageFileName fileName = ImageFileName.CONECTION_IMG;

            if (result.getData() == null) {

                binding.conenctionsIV.setImageURI(connectionUri);

                TakeImageUtils.Companion.getObj().encodeFromPath(fileName);

            } else {

                String path = Register.Path.Companion.filePath(fileName, job_no);

                Uri uri = result.getData().getData();

                if (uri != null) {

                    binding.conenctionsIV.setImageURI(uri);

                    FileDetail.Companion.obj().set(fileName, new Detail(null, null, path, uri));

                    TakeImageUtils.Companion.getObj().encodeFromUri(InstallationEdit.this, fileName);


                }

            }

        }
    }

    private void PanelImgLauncher(ActivityResult result) {

        if (result.getResultCode() == Activity.RESULT_OK) {

            ImageFileName fileName = ImageFileName.PANEL_ANGAL_IMG;

            if (result.getData() == null) {

                binding.panelAngleIV.setImageURI(panelAngleUri);

                TakeImageUtils.Companion.getObj().encodeFromPath(fileName);

            } else {

                String path = Register.Path.Companion.filePath(fileName, job_no);

                Uri uri = result.getData().getData();

                if (uri != null) {

                    binding.panelAngleIV.setImageURI(uri);

                    FileDetail.Companion.obj().set(fileName, new Detail(null, null, path, uri));

                    TakeImageUtils.Companion.getObj().encodeFromUri(InstallationEdit.this, fileName);


                }

            }

        }
    }

    private void DCDBImgLauncher(ActivityResult result) {
        if (result.getResultCode() == Activity.RESULT_OK) {

            ImageFileName fileName = ImageFileName.DCDB_IMG;

            if (result.getData() == null) {

                binding.dcdbIV.setImageURI(dcdbUri);

                TakeImageUtils.Companion.getObj().encodeFromPath(fileName);

            } else {

                String path = Register.Path.Companion.filePath(fileName, job_no);

                Uri uri = result.getData().getData();

                if (uri != null) {

                    binding.dcdbIV.setImageURI(uri);

                    FileDetail.Companion.obj().set(fileName, new Detail(null, null, path, uri));

                    TakeImageUtils.Companion.getObj().encodeFromUri(InstallationEdit.this, fileName);


                }

            }

        }
    }

    private void ACDBImgLauncher(ActivityResult result) {

        if (result.getResultCode() == Activity.RESULT_OK) {

            ImageFileName fileName = ImageFileName.ACDB_IMG;

            if (result.getData() == null) {

                binding.acdbIV.setImageURI(acdbUri);

                TakeImageUtils.Companion.getObj().encodeFromPath(fileName);

            } else {

                String path = Register.Path.Companion.filePath(fileName, job_no);

                Uri uri = result.getData().getData();

                if (uri != null) {

                    binding.acdbIV.setImageURI(uri);

                    FileDetail.Companion.obj().set(fileName, new Detail(null, null, path, uri));

                    TakeImageUtils.Companion.getObj().encodeFromUri(InstallationEdit.this, fileName);


                }

            }

        }

    }

    private void WritingImgLauncher(ActivityResult result) {

        if (result.getResultCode() == Activity.RESULT_OK) {

            ImageFileName fileName = ImageFileName.WRITING_IMG;

            if (result.getData() == null) {

                binding.writingIV.setImageURI(writingUri);

                TakeImageUtils.Companion.getObj().encodeFromPath(fileName);

            } else {

                String path = Register.Path.Companion.filePath(fileName, job_no);

                Uri uri = result.getData().getData();

                if (uri != null) {

                    binding.writingIV.setImageURI(uri);

                    FileDetail.Companion.obj().set(fileName, new Detail(null, null, path, uri));

                    TakeImageUtils.Companion.getObj().encodeFromUri(InstallationEdit.this, fileName);


                }

            }

        }

    }

    private void inputACBreakerImgLauncher(ActivityResult result) {

        if (result.getResultCode() == Activity.RESULT_OK) {

            ImageFileName fileName = ImageFileName.INPUT_AC_BREAKER;

            if (result.getData() == null) {

                binding.inputACBreakerIV.setImageURI(inputACBreakerUri);

                TakeImageUtils.Companion.getObj().encodeFromPath(fileName);

            } else {

                String path = Register.Path.Companion.filePath(fileName, job_no);

                Uri uri = result.getData().getData();

                if (uri != null) {

                    binding.inputACBreakerIV.setImageURI(uri);

                    FileDetail.Companion.obj().set(fileName, new Detail(null, null, path, uri));

                    TakeImageUtils.Companion.getObj().encodeFromUri(InstallationEdit.this, fileName);

                }

            }

        }
    }

    private void dcBreakerImgLauncher(ActivityResult result) {

        if (result.getResultCode() == Activity.RESULT_OK) {

            ImageFileName fileName = ImageFileName.DC_BREAKER;

            if (result.getData() == null) {

                binding.dcBreakerIV.setImageURI(dcBreakerUri);

                TakeImageUtils.Companion.getObj().encodeFromPath(fileName);

            } else {

                String path = Register.Path.Companion.filePath(fileName, job_no);

                Uri uri = result.getData().getData();

                if (uri != null) {

                    binding.dcBreakerIV.setImageURI(uri);

                    FileDetail.Companion.obj().set(fileName, new Detail(null, null, path, uri));

                    TakeImageUtils.Companion.getObj().encodeFromUri(InstallationEdit.this, fileName);


                }

            }

        }
    }

    private void acOutputBreakerImgLauncher(ActivityResult result) {

        if (result.getResultCode() == Activity.RESULT_OK) {

            ImageFileName fileName = ImageFileName.AC_OUTPUT_BREAKER;

            if (result.getData() == null) {

                binding.acOutputBreakerIV.setImageURI(acOutputBreakerUri);

                TakeImageUtils.Companion.getObj().encodeFromPath(fileName);

            } else {

                String path = Register.Path.Companion.filePath(fileName, job_no);

                Uri uri = result.getData().getData();

                if (uri != null) {

                    binding.acOutputBreakerIV.setImageURI(uri);

                    FileDetail.Companion.obj().set(fileName, new Detail(null, null, path, uri));

                    TakeImageUtils.Companion.getObj().encodeFromUri(InstallationEdit.this, fileName);


                }

            }

        }
    }

    private void productRoomConditionImgLauncher(ActivityResult result) {

        if (result.getResultCode() == Activity.RESULT_OK) {

            ImageFileName fileName = ImageFileName.PRODUCT_ROOM_CONDITION;

            if (result.getData() == null) {

                binding.productRoomConditionIV.setImageURI(productRoomConditionUri);

                TakeImageUtils.Companion.getObj().encodeFromPath(fileName);

            } else {

                String path = Register.Path.Companion.filePath(fileName, job_no);

                Uri uri = result.getData().getData();

                if (uri != null) {

                    binding.productRoomConditionIV.setImageURI(uri);

                    FileDetail.Companion.obj().set(fileName, new Detail(null, null, path, uri));

                    TakeImageUtils.Companion.getObj().encodeFromUri(InstallationEdit.this, fileName);


                }

            }

        }
    }

    InstallationSiteDetailViewBinding siteBinding;

    private void initItemSelectedListener() {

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

        binding.otherImgEdit.setOnClickListener(view -> {
            Intent i = new Intent(this, ValidateInstallationRequest.class);
            i.putExtra("status", installationModel.getStatus());
            i.putExtra("id", job_no);
            i.putExtra("serial_no", installationModel.getSerial_no());
            startActivityForResult(i,Constant.RETURN_PENDING_LIST);
        });


        status.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                emptyPaymentFields();

                if (repairStatusList.get(status.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("12")) {
                    pendingReasonLayout.setVisibility(GONE);
                    closeReasonLayout.setVisibility(GONE);
                    part_pending_layout.setVisibility(GONE);
                    title_part_pending.setVisibility(GONE);
                    part_pending_layout.removeAllViews();
                    scm_layout.setVisibility(View.VISIBLE);
                    cancelReasonLay.setVisibility(View.VISIBLE);

                    binding.onlineSolarLayout.setVisibility(GONE);
                    binding.siteLayout.setVisibility(GONE);
                    binding.paylay.setVisibility(GONE);

                }
                else if(repairStatusList.get(status.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("48")) {

                    if(isPaymentGatewayValid()){
                        if(installationModel.getService_charge().isEmpty()){
                            binding.paylay.setVisibility(GONE);
                        }
                        else{

                            selectedUPIPaymentDoneSaveModeUPI(getString(R.string.ByUPI));
                            binding.radioupi.setChecked(true);
                            selectedUPIMode();

                            binding.paylay.setVisibility(VISIBLE);
                            CustomerTypeValidation(false);


                        }
                    }

                    pendingReasonLayout.setVisibility(GONE);
                    closeReasonLayout.setVisibility(GONE);

                    if (installationModel.getInstallation_cat().equalsIgnoreCase(Constant.CHARGEABLE)) {
                        binding.onlineSolarLayout.setVisibility(GONE);
                        //  binding.partnerTypeLayout.setVisibility(VISIBLE);
                        binding.siteLayout.setVisibility(GONE);
                    } else {

                        binding.siteLayout.setVisibility(VISIBLE);

                        if (installationModel.getInstallation_type().equalsIgnoreCase(Constant.ONLINE)) {

                            //  binding.partnerTypeLayout.setVisibility(View.VISIBLE);

                            binding.onlineLty.setVisibility(View.VISIBLE);
                            binding.commonLty.setVisibility(View.VISIBLE);

                            binding.naLty.setVisibility(GONE);
                            binding.onlineSolarLayout.setVisibility(GONE);

                        }
                        else if (installationModel.getInstallation_type().equalsIgnoreCase(Constant.SOLAR)) {

                            //  binding.partnerTypeLayout.setVisibility(View.VISIBLE);

                            binding.commonLty.setVisibility(VISIBLE);
                            binding.naLty.setVisibility(VISIBLE);

                            binding.onlineLty.setVisibility(View.GONE);
                            binding.onlineSolarLayout.setVisibility(GONE);
                        }

                    }

                    cancelReasonLay.setVisibility(GONE);
                    dataSyncService.getMethod(SharedPere.Companion.getBaseUrl() + WebApi.GET_CLOSE_REASON, 4);

                    scm_layout.setVisibility(View.VISIBLE);
                    partConsumeLtyShow(false);

                }
                else if (repairStatusList.get(status.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("50")) {
                    pendingReasonLayout.setVisibility(View.VISIBLE);
                    closeReasonLayout.setVisibility(GONE);
                    dataSyncService.getMethod(SharedPere.Companion.getBaseUrl() + WebApi.GET_REQUEST_REASON, 5);
                    part_pending_layout.setVisibility(GONE);
                    title_part_pending.setVisibility(GONE);
                    part_pending_layout.removeAllViews();
                    scm_layout.setVisibility(GONE);
                    cancelReasonLay.setVisibility(GONE);
                    binding.siteLayout.setVisibility(GONE);
                    binding.onlineSolarLayout.setVisibility(GONE);
                    binding.paylay.setVisibility(GONE);
                }
                else if (repairStatusList.get(status.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("7")) {

                    binding.paylay.setVisibility(GONE);
                    pendingReasonLayout.setVisibility(View.VISIBLE);
                    if (installationModel.getInstallation_cat().equalsIgnoreCase(Constant.CHARGEABLE)) {
                        binding.onlineSolarLayout.setVisibility(GONE);
                        binding.siteLayout.setVisibility(GONE);
                        //  binding.partnerTypeLayout.setVisibility(View.VISIBLE);
                    } else {

                        binding.siteLayout.setVisibility(VISIBLE);

                        if (installationModel.getInstallation_type().equalsIgnoreCase(Constant.ONLINE)) {

                            //    binding.partnerTypeLayout.setVisibility(View.VISIBLE);

                            binding.onlineLty.setVisibility(View.VISIBLE);
                            binding.commonLty.setVisibility(View.VISIBLE);
                            binding.naLty.setVisibility(GONE);

                            binding.onlineSolarLayout.setVisibility(GONE);

                        } else if (installationModel.getInstallation_type().equalsIgnoreCase(Constant.SOLAR)) {
                            //    binding.partnerTypeLayout.setVisibility(View.VISIBLE);
                            binding.commonLty.setVisibility(VISIBLE);
                            binding.naLty.setVisibility(VISIBLE);

                            binding.onlineLty.setVisibility(View.GONE);
                            binding.onlineSolarLayout.setVisibility(GONE);
                        }
                    }

                    closeReasonLayout.setVisibility(GONE);
                    part_pending_layout.setVisibility(GONE);
                    title_part_pending.setVisibility(GONE);
                    part_pending_layout.removeAllViews();
                    cancelReasonLay.setVisibility(GONE);
                    scm_layout.setVisibility(GONE);
                    dataSyncService.getMethod(SharedPere.Companion.getBaseUrl() + WebApi.PENDING_REASON_INSTALLATION, 5);


                }
                else {
                    pendingReasonLayout.setVisibility(GONE);
                    closeReasonLayout.setVisibility(GONE);
                    part_pending_layout.setVisibility(GONE);
                    title_part_pending.setVisibility(GONE);
                    part_pending_layout.removeAllViews();
                    scm_layout.setVisibility(GONE);
                    cancelReasonLay.setVisibility(GONE);
                    binding.siteLayout.setVisibility(GONE);
                    binding.onlineSolarLayout.setVisibility(GONE);
                    binding.paylay.setVisibility(GONE);
                }

                scmValidation();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        binding.spinnerPartnerType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if (position == 0) {
                    binding.tvPartnerTypeDetails.setText("");
                } else {
                    if (!partnerTypeList.isEmpty()) {
                        String type = partnerTypeList.get(position).getType();
                        if (type.equalsIgnoreCase("1")) {
                            binding.tvPartnerTypeDetails.setText(Constant.DISTRIBUTOR);
                        } else if (type.equalsIgnoreCase("2")) {
                            binding.tvPartnerTypeDetails.setText(Constant.DIRECT_DEALER);
                        } else if (type.equalsIgnoreCase("3")) {
                            binding.tvPartnerTypeDetails.setText(Constant.RETAILER);
                        }
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        binding.spProductRoomCondition.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if (binding.spProductRoomCondition.getSelectedItem().toString().equalsIgnoreCase("Okay")) {
                    binding.spOKReason.setSelection(0);
                    binding.okLayout.setVisibility(VISIBLE);
                    binding.notOkLayout.setVisibility(GONE);
                } else if (binding.spProductRoomCondition.getSelectedItem().toString().equalsIgnoreCase("Not Okay")) {
                    binding.okLayout.setVisibility(GONE);
                    binding.spNotOKReason.setSelection(0);
                    binding.notOkLayout.setVisibility(View.VISIBLE);
                } else {
                    binding.okLayout.setVisibility(GONE);
                    binding.notOkLayout.setVisibility(GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

    }

    private void emptyPaymentFields() {

        selectedUPIPaymentDoneSaveModeUPI("");

        binding.radioupi.setChecked(false);
        binding.radiocash.setChecked(false);
        binding.radioNetBanking.setChecked(false);
        binding.radioCheque.setChecked(false);

        finalAmtOnRadioSection();

        showPaymentGatewayBtn(false);

        clearTransactionId();
        showTransactionIdField(false);


        binding.transactionImgView.setImageDrawable(null);
        binding.transactionImageLayout.setVisibility(GONE);
        binding.transactionImageTitle.setText("Transaction Image: ");

        binding.chequeNoEd.getText().clear();
        binding.chequeNoEd.setVisibility(GONE);

        binding.bankNameLty.setVisibility(GONE);
        binding.bankNameEd.setVisibility(GONE);
        binding.bankBranchNameLty.setVisibility(GONE);
        binding.bankIFSCCodeLty.setVisibility(GONE);

        binding.transactionRemark.setVisibility(VISIBLE);
    }


    private void clearTransactionId(){
        if(!isPaymentStatusSuccessful){
            binding.transactionId.getText().clear();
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

    private boolean isChargable() {
        return installationModel.getInstallation_cat().equalsIgnoreCase(Constant.CHARGEABLE);
    }

    private boolean isPaymentGatewayValid() {
        return /*viewModel.isPaymentBuild() &&*/ installationModel.getInstallation_cat().equalsIgnoreCase("Chargeable") && !installationModel.getService_charge().startsWith("0") && !installationModel.getService_charge().isEmpty() ;
    }

    private void PaymentLayoutAndOptionValidation(PaymentStatus paymentStatus,boolean isCard) {


         binding.radioNetBanking.setChecked(false);
         binding.radioCheque.setChecked(false);
         binding.radiocash.setChecked(false);


        if(paymentStatus==PaymentStatus.PAYMENT_SUCCESSFUL){

            if(isCard){

                binding.radioupi.setEnabled(false);
                binding.radioupi.setVisibility(GONE);
                isCards =true;
                binding.radioCard.setChecked(true);
                binding.radioCard.setVisibility(VISIBLE);

            }
            else{

                binding.radioupi.setVisibility(VISIBLE);
                binding.radioupi.setChecked(true);

                binding.radioCard.setEnabled(false);
                binding.radioCard.setVisibility(GONE);

            }

            showPaymentGatewayBtn(false);


            binding.radiocash.setVisibility(GONE);
            hideNetBankingAndCheque(true);
            binding.bankBranchNameLty.setVisibility(GONE);
            binding.bankNameLty.setVisibility(GONE);
            binding.bankIFSCCodeLty.setVisibility(GONE);
            binding.transactionImageLayout.setVisibility(GONE);
            binding.transactionRemark.setVisibility(VISIBLE);

            showTransactionIdField(true);

            updatePaymentStatusField(true,PaymentStatus.PAYMENT_SUCCESSFUL);

        }
        else if(paymentStatus==PaymentStatus.PAYMENT_FAILED){
            binding.radioupi.setChecked(true);

            showPaymentGatewayBtn(true);

            CustomerTypeValidation(true);

            showTransactionIdField(false);
            binding.chequeNoEd.setVisibility(GONE);

            updatePaymentStatusField(true,PaymentStatus.PAYMENT_FAILED);

        }
        else{
            binding.radioupi.setChecked(true);
            selectedUPIPaymentDoneSaveModeUPI(getString(R.string.ByUPI));
            upiValidation();

            CustomerTypeValidation(false);

            showTransactionIdField(false);
            binding.chequeNoEd.setVisibility(GONE);

            if(paymentStatus!=null){
                updatePaymentStatusField(true,PaymentStatus.PAYMENT_EXPIRE);
            }else{
                updatePaymentStatusField(false,null);
            }

        }

    }

    private void upiValidation() {

        if(viewModel.isPaymentBuild()){
            showPaymentGatewayBtn(true);
        }else{
            showPaymentGatewayBtn(false);
        }
    }

    private  void CustomerTypeValidation(boolean isPaymnetFailed){

        if(isPaymnetFailed){
            binding.radiocash.setVisibility(VISIBLE);
            binding.radioNetBanking.setVisibility(VISIBLE);
            if(isTypeEnterpriseOrCorporate()){
                binding.radioCheque.setVisibility(VISIBLE);
            }
            else{
                binding.radioCheque.setVisibility(GONE);

            }
        }
        else{

            if(viewModel.isPaymentBuild() && isPaymentDone()){
                binding.radiocash.setVisibility(GONE);
                hideNetBankingAndCheque(true);
            } else{

                if(viewModel.isPaymentBuild()) { binding.radiocash.setVisibility(GONE); } else { binding.radiocash.setVisibility(VISIBLE);}

                if(isTypeEnterpriseOrCorporate()){ hideNetBankingAndCheque(false); } else{ hideNetBankingAndCheque(true); }
            }
        }

    }

    private boolean isPaymentDone() {
        return paymentRadioBtn() && binding.dopayment.getVisibility() == GONE;
    }

    private void updatePaymentStatusField(boolean b,PaymentStatus status) {

        if(b){

            binding.paymentStatusUpdated.setVisibility(VISIBLE);
        }
        else{
            binding.paymentStatusUpdated.setVisibility(GONE);
        }

        if(b && status!=null){

            int color;

            switch(status){

                case PAYMENT_SUCCESSFUL -> {
                    color = getResources().getColor(R.color.successfull_color);
                    binding.paymentStatusUpdated.setText(getString(R.string.success));
                    break;
                }
                case PAYMENT_FAILED -> {
                    color = getResources().getColor(R.color.failed_color);
                    binding.paymentStatusUpdated.setText(getString(R.string.failed));
                    break;
                }
                case PAYMENT_EXPIRE -> {
                    color = getResources().getColor(R.color.session_expire_color);
                    binding.paymentStatusUpdated.setText(getString(R.string.session_expire));
                    break;
                }
                default -> {
                    color = getResources().getColor(R.color.black);
                    binding.paymentStatusUpdated.setText(getString(R.string.payment_pending));
                    break;
                }
            }

            binding.paymentStatusUpdated.setTextColor(color);

        }

    }

    private void partConsumeLtyShow(boolean b) {
        if(b){
            part_pending_layout.setVisibility(VISIBLE);
            title_part_pending.setVisibility(VISIBLE);
            addPartConsumeLayout();
        }else {
            part_pending_layout.setVisibility(GONE);
            title_part_pending.setVisibility(View.GONE);
        }
    }

    private void initComponent() {

        try {

            i = getIntent();
            job_no = i.getStringExtra("id");
            binding.includeTool.toolbarTitle.setText(getToolbarHeading("Installation", job_no));

        } catch (Exception ee) {
            Log.e("initComponent", Objects.requireNonNull(ee.getMessage()));
        }

        pd = new ProgressDialog(this);
        pd.setMessage("Please wait...");
        pd.setCancelable(false);

        gpsTracker = new GPSTracker();
        gpsTracker.setListener(this);
        gpsTracker.init(this);

        filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);

        gson = new GsonBuilder().create();

        dataSyncService = new DataSync(InstallationEdit.this);
        DataSync.setSyncCallback(this);

        sharedPrefs = new SharedPrefs(InstallationEdit.this);

        viewModel = getVm();

        folder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).getAbsolutePath() + "/MicrotekImage");

        if (!folder.exists()) {
            folder.mkdir();
        }

        SimpleDateFormat sdf = new SimpleDateFormat("ddMMyyyyHHmmss");
        String imageDate = sdf.format(new Date());
        PATH = folder.getAbsolutePath() + File.separator + imageDate + job_no;

        earthingLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this::earthingImage);
        productLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this::productImgLauncher);
        writingLaucher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this::WritingImgLauncher);
        acdbLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this::ACDBImgLauncher);
        dcdbLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this::DCDBImgLauncher);
        panelAngleLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this::PanelImgLauncher);
        connectionLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this::ConnectionImgLauncher);
        panelGroutinhLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this::PanelGroutinhImgLauncher);
        inputACBreakerLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this::inputACBreakerImgLauncher);
        dcBreakerLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this::dcBreakerImgLauncher);
        acOutputBreakerLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this::acOutputBreakerImgLauncher);
        productRoomConditionLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this::productRoomConditionImgLauncher);

        initLauncher();
    }


    private void validateFromServer(String serial) {

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, SharedPere.Companion.getBaseUrl() + WebApi.GET_SERIAL_VALIDATE + "serial_no=" + serial,
                response -> {
                    parseResponse(response);
                }, error -> {
            Toast.makeText(this, "please check your internet connection and try again", Toast.LENGTH_SHORT).show();
        });
        requestQueue.getCache().clear();
        requestQueue.add(jsonArrayRequest);
    }

    private void parseResponse(JSONArray res) {

        try {
            if (res.length() > 0) {
                JSONObject js = res.getJSONObject(0);
                calulationSource = js.has("calulation_source") ? js.getString("calulation_source") : "";
                manufacturing_date = js.has("mfd") ? js.getString("mfd") : "";
                primary_sale_date = js.has("primary_sale_date") ? js.getString("primary_sale_date") : "";
                secondarySaleDate = js.has("secondary_sale_date") ? js.getString("secondary_sale_date") : "";
                tertiarySaleDate = js.has("tertiary_sale_date") ? js.getString("tertiary_sale_date") : "";
                origin = js.has("origin") ? js.getString("origin") : "";
                updateDop(false);
                viewModel.checkUnderAgingComplaintCall(installationModel.getProduct_id(), calulationSource, installationModel.getDop(), Constant.CUSTOMER, primary_sale_date);

            }
        } catch (Exception ee) {
        }
    }


    private void scmValidation() {

        if (scmVisibilityValid()) {
            binding.scmLayout.setVisibility(VISIBLE);
        } else {
            binding.scmLayout.setVisibility(GONE);
        }

    }

    private boolean scmVisibilityValid() {

        if (repairStatusList.get(status.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("12")) {
            return false;
        }

        return true;
    }



    private void init() {

        // binding.spinnerPartnerType =findViewById(R.id.binding.spinnerPartnerType);
        // binding.tvPartnerTypeDetails =findViewById(R.id.binding.tvPartnerTypeDetails);


        whatsAppPb2 = findViewById(R.id.whatsAppPb2);
        whatsappSaveBtn2 = findViewById(R.id.whatsappSaveBtn2);
        whatsMobileDSp2 = findViewById(R.id.whatsMobileDSp2);
        whatsAppSpinnerLty2 = findViewById(R.id.whatsAppSpinnerLty2);

        jobLocation = findViewById(R.id.location_job);
        realTime = findViewById(R.id.real_time);

        final Button jobLocation = findViewById(R.id.bt_get_location);
        jobLocation.setOnClickListener((View v) -> attendence_statusLoc());
        eng_name = (TextView) findViewById(R.id.eng_name);
        customer_id = (TextView) findViewById(R.id.customer_id);
        installation_no = (TextView) findViewById(R.id.installation_no);
        installation_date = (TextView) findViewById(R.id.installation_date);
        serial_no = (TextView) findViewById(R.id.serial_no);
        product_name = (TextView) findViewById(R.id.product_name);
        manufactured_exp_date = (TextView) findViewById(R.id.manufactured_exp_date);
        date_installation = (TextView) findViewById(R.id.date_installation);
        proposed_date_of_installation = (TextView) findViewById(R.id.proposed_date_of_installation);
        status = (Spinner) findViewById(R.id.status);
        cancel_reason = (Spinner) findViewById(R.id.cancel_reason);
        cancelReasonLay = findViewById(R.id.cancelReasonLay);
        pending_reason = (Spinner) findViewById(R.id.pending_reason);
        closeReason = findViewById(R.id.close_reason);
        remark = (EditText) findViewById(R.id.remark);
        scm = findViewById(R.id.scm);
        save = (Button) findViewById(R.id.save);
        save_btn_pd = findViewById(R.id.save_btn_pd);
        customer_address1 = (TextView) findViewById(R.id.customer_address1);
        customer_city = (TextView) findViewById(R.id.customer_city);
        customer_mobile = (TextView) findViewById(R.id.customer_mobile);
        customer_state = (TextView) findViewById(R.id.customer_state);
        model = (TextView) findViewById(R.id.product_model_name);
        pendingReasonLayout = (LinearLayout) findViewById(R.id.pendingLayout);
        remove_row = findViewById(R.id.remove_pending_row);
        add_row = findViewById(R.id.add_pending_row);
        closeReasonLayout = findViewById(R.id.closeLayout);
        title_part_pending = findViewById(R.id.title_part_pending);
        part_pending_layout = findViewById(R.id.part_pending_layout);
        scm_layout = findViewById(R.id.scm_layout);
        edit = findViewById(R.id.alert);
        SCMBtn = findViewById(R.id.SCMBtn);
        signatureImageView = findViewById(R.id.signatureImageView);
        signatureLayout = findViewById(R.id.signatureLayout);
        captureSignatureImageView = findViewById(R.id.captureSignatureImageView);
        dopTextView = findViewById(R.id.dopTextView);
        imageView_GL1 = findViewById(R.id.imageView_GL1);
        imageView_GL2 = findViewById(R.id.imageView_GL2);
        imageView_GL3 = findViewById(R.id.imageView_GL3);
        captureImage = findViewById(R.id.imageView2);
        captureImage1 = findViewById(R.id.imageView4);
        captureImage2 = findViewById(R.id.imageView6);
        remove_row.setOnClickListener(v -> {
            if (part_pending_layout.getChildCount() > 1) {
                part_pending_layout.removeViewAt(part_pending_layout.getChildCount() - 1);
            } else {
                Toast.makeText(this, "Please select atleast 1 part", Toast.LENGTH_SHORT).show();
            }
        });
        add_row.setOnClickListener(v -> {
            if (part_pending_layout.getChildCount() < 5) {
                addPartConsumeLayout();
            } else {
                Toast.makeText(this, "You can not add more then 5 part", Toast.LENGTH_SHORT).show();
            }
        });
        imageView_GL1.setOnClickListener(v -> gallary1());
        imageView_GL2.setOnClickListener(v -> gallary2());
        imageView_GL3.setOnClickListener(v -> gallary3());
        edit.setOnClickListener(this);
        dopTextView.setOnClickListener(view -> {
            //  if (("".equalsIgnoreCase(dop) && dop != null) || "0000-00-00".equalsIgnoreCase(dop))
            if ("".equalsIgnoreCase(dop) || dop == null || "0000-00-00".equalsIgnoreCase(dop)) {
                //Get Current Date

                updateDop(true);

            }
        });

        captureSignatureImageView.setOnClickListener(view -> {
            fileSignature = getOutputMediaFile("_sign_install_demo");
            if (fileSignature != null) {
                Intent intent = new Intent(InstallationEdit.this, CustomerSignatureActivity.class);
                intent.putExtra("signatureImagePath", fileSignature.getAbsolutePath());
                startActivityForResult(intent, 200);
            }
        });


        requestQueue = Volley.newRequestQueue(this);
    }


    private ArrayList<PartnerTypeModel> partnerTypeList = new ArrayList<>();

    // private Spinner binding.spinnerPartnerType;
    // private TextView binding.tvPartnerTypeDetails;
    private void PartnerType(List<PartnerTypeModel> engPartnerTypeDealerModels) {
        if (engPartnerTypeDealerModels != null) {

            partnerTypeList.clear();

            PartnerTypeModel model = new PartnerTypeModel();
            model.setUserid("");
            model.setSapId("");
            model.setType("");
            model.setName("Please Select");

            partnerTypeList.add(0, model);
            partnerTypeList.addAll(engPartnerTypeDealerModels);

            ArrayAdapter<PartnerTypeModel> engPartnerTypeDealerAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, partnerTypeList);
            engPartnerTypeDealerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            binding.spinnerPartnerType.setAdapter(engPartnerTypeDealerAdapter);


        }
    }

    private void updateDop(boolean show) {

        final Calendar c = Calendar.getInstance();
        mYear = c.get(Calendar.YEAR);
        mMonth = c.get(Calendar.MONTH);
        mDay = c.get(Calendar.DAY_OF_MONTH);
        DatePickerDialog datePickerDialog = new DatePickerDialog(InstallationEdit.this,
                (view1, year, monthOfYear, dayOfMonth) -> {
                    String month = "" + (monthOfYear + 1);
                    String day = "" + dayOfMonth;
                    if ((monthOfYear + 1) < 10) {
                        month = "0" + month;
                    }
                    if (dayOfMonth < 10) {
                        day = "0" + day;
                    }
                    dopTextView.setText(year + "-" + month + "-" + day);
                    dop = year + "-" + month + "-" + day;
                }, mYear, mMonth, mDay);

        // datePickerDialog.getDatePicker ().setMaxDate (System.currentTimeMillis ());

        if (primary_sale_date.isEmpty() || primary_sale_date.equalsIgnoreCase("0000-00-00")) {

            if (manufacturing_date.isEmpty() || manufacturing_date.equalsIgnoreCase("0000-00-00")) {
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
            } else {
                setMinDate(datePickerDialog, manufacturing_date);
            }

        } else {
            setMinDate(datePickerDialog, primary_sale_date);
        }

        if (show) datePickerDialog.show();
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
            //  calendar.add(Calendar.DAY_OF_MONTH, 1); // Add 1 day
            md = calendar.getTimeInMillis();
            datePickerDialog.getDatePicker().setMinDate(md);
            datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());

        } catch (ParseException e) {
            e.printStackTrace();
        }

    }

    public void attendence_statusLoc() {

        String id = sharedPrefs.getEngId();
        String URL = SharedPere.Companion.getBaseUrl() + WebApi.GET_ATTENDANCE_REPORT + getCurrentDate() + "&to=" + getCurrentDate() + "&eng_id=" + id;
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(URL, response -> {
            String resp = response.toString();
            System.out.println("resopnse --- >" + resp);
            pdm.hide();
            parseAttendanceDataForLoc(response);
        }, error -> {
            pdm.hide();
            Toast.makeText(getBaseContext(), "Timeout; Please try Again...", Toast.LENGTH_SHORT).show();
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    finish();
                }
            }, 1000);
        });
        requestQueue.getCache().clear();
        requestQueue.add(jsonArrayRequest);
    }

    private void parseAttendanceDataForLoc(JSONArray jsonArray) {

        Log.d("response", "attendance response:" + jsonArray);

        try {
            if (jsonArray.length() > 0) {
                String status_in = "", status_out = "";
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = (JSONObject) jsonArray.get(i);
                    status_in = jsonObject.getString("status_in");
                    status_out = jsonObject.getString("status_out");
                }

                if (status_in.isEmpty()) {
                    Toast.makeText(getBaseContext(), "Attendance not marked..", Toast.LENGTH_SHORT).show();
                    finish();
                }

                if (!status_in.isEmpty()) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        try {
                            Log.d("response", "1");
                            requestPermissions(permsLocation, permsRequestCodeLocation);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        if (NetUtils.checkConnection(getApplicationContext())) {
                            Log.d("response", "2");
                            pd.show();
                            gpsTracker.checkLocationSettings();
                            flagCanUpdateLocation = true;

                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    Log.d("response", "3");
                                    if (pd.isShowing()) {
                                        pd.dismiss();
                                        Log.d("response", "4");
                                    }
                                }
                            }, TIME_INTERVAL);
                        } else {
                            Toast.makeText(getApplicationContext(), "Please turn on internet", Toast.LENGTH_LONG).show();
                        }
                    }
                } else {
                    Toast.makeText(InstallationEdit.this,
                            "Mark Attendance first...!!!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getBaseContext(), "Attendance not marked..", Toast.LENGTH_SHORT).show();
                finish();
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Invalid response obtained from server!", Toast.LENGTH_SHORT).show();
        }
    }

    public void gallary1() {

        if (image1Picker != null) {
            image1Picker.pickFromGallery();
        }
    }

    public void gallary2() {

        if (image2Picker != null) {
            image2Picker.pickFromGallery();
        }
    }

    public void gallary3() {

        if (image3Picker != null) {
            image3Picker.pickFromGallery();
        }
    }

    private void addPartConsumeLayout() {

        for (int i = 0; i < part_pending_layout.getChildCount(); i++) {
            View viewX = part_pending_layout.getChildAt(i);
            Spinner part = viewX.findViewById(R.id.part_pending);
            if (part.getSelectedItem().toString().equalsIgnoreCase("Please Select")) {
                Toast.makeText(InstallationEdit.this, "Please select Part " + i + 1, Toast.LENGTH_SHORT).show();
                return;
            }
        }

        LinearLayout linearLayout = (LinearLayout) getLayoutInflater().inflate(R.layout.part_pending_dynamic_layout, null);

        Spinner partPendingSpinner = linearLayout.findViewById(R.id.part_pending);

        TextView partcode = linearLayout.findViewById(R.id.part_code);

        partPendingSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                Stock partMaster = (Stock) adapterView.getItemAtPosition(i);
                partcode.setText(partMaster.getPartcode());
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        TextView partCountTextView = linearLayout.findViewById(R.id.part_count);
        partCountTextView.setText(new StringBuilder().append("Part Consume ").append(part_pending_layout.getChildCount() + 1).toString());
        ArrayAdapter<Stock> partPendingAdapter = new ArrayAdapter<>(this, R.layout.custom_spinner_item_layout, iteratePartPendingSpinner());
        partPendingAdapter.setDropDownViewResource(R.layout.custom_spinner_item_layout);
        partPendingSpinner.setAdapter(partPendingAdapter);
        part_pending_layout.addView(linearLayout);
    }

    private ArrayList iteratePartPendingSpinner() {

        ArrayList<Stock> al = new ArrayList<>(partConsumeList);
        if (part_pending_layout.getChildCount() > 0) {
            for (int i = 0; i < part_pending_layout.getChildCount(); i++) {
                View viewX = part_pending_layout.getChildAt(i);
                Spinner part = viewX.findViewById(R.id.part_pending);
                for (int j = 0; j < al.size(); j++) {
                    Stock pm = al.get(j);
                    if (part.getSelectedItem().toString().equalsIgnoreCase(pm.getPartname())) {
                        al.remove(j);
                    }
                }
            }
        }
        return al;
    }

    // Camera click
    @SuppressLint("SimpleDateFormat")
    public void cam(View v) {

        if (image1Picker != null) {
            image1Picker.captureFromCamera();
          }
    }

    @SuppressLint("SimpleDateFormat")
    public void cam1(View v) {

        if (image2Picker != null) {
            image2Picker.captureFromCamera();
         }
    }

    @SuppressLint("SimpleDateFormat")
    public void cam2(View v) {

        if (image3Picker != null) {
            image3Picker.captureFromCamera();
          }
    }

    private File getOutputMediaFile(String fileName) {

        File mediaStorageDir = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES).getAbsolutePath(), "/MicrotekImages");

        if (!mediaStorageDir.exists()) {
            if (!mediaStorageDir.mkdirs()) {
                return null;
            }
        }
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        File mediaFile;
        mediaFile = new File(mediaStorageDir.getPath() + File.separator +
                "IMG_" + timeStamp + job_no + fileName + ".jpg");
        return mediaFile;
    }

    private JSONArray createPaymentListJson(){

        JSONArray paymentArray = new JSONArray();
        try {

            JSONObject jsonObjectPayment = new JSONObject();

            jsonObjectPayment.put("job_no", installationModel.getJob_no());

            if(!viewModel.isPaymentBuild() && checkPaymentRadioBtn.equalsIgnoreCase(getString(R.string.ByUPI))){

                jsonObjectPayment.put("fileName_payment",transactionImagePath);
                jsonObjectPayment.put("encodedString_payment",Objects.requireNonNull(DataSingleton.getInstance().encodedMap.get(CGName.TRANSACTION)));

            }else if(checkPaymentRadioBtn.equalsIgnoreCase(getString(R.string.ByCheque)) || checkPaymentRadioBtn.equalsIgnoreCase(getString(R.string.ByNetBanking))){

                jsonObjectPayment.put("fileName_payment",transactionImagePath);
                jsonObjectPayment.put("encodedString_payment",Objects.requireNonNull(DataSingleton.getInstance().encodedMap.get(CGName.TRANSACTION)));

            }else {

                jsonObjectPayment.put("fileName_payment","");
                jsonObjectPayment.put("encodedString_payment","");

            }

            jsonObjectPayment.put("encodedString1", "");
            jsonObjectPayment.put("fileName1", "");
            jsonObjectPayment.put("encodedString2", "");
            jsonObjectPayment.put("fileName2", "");
            jsonObjectPayment.put("encodedString3", "");
            jsonObjectPayment.put("fileName3","");
            jsonObjectPayment.put("encodedString4", "");
            jsonObjectPayment.put("fileName4", "");
            jsonObjectPayment.put("fileName5", "");
            jsonObjectPayment.put("encodedString5", "");

            paymentArray.put(jsonObjectPayment);

            return paymentArray ;

        }catch (Exception ee){
            return new JSONArray();
        }



    }
    private boolean getLatLngFromAddress() {

        Geocoder geocoder = new Geocoder(this, Locale.getDefault());

        try {

            List<Address> addresses = geocoder.getFromLocationName(binding.customerAddress1.getText().toString(), 1);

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

    @Override
    public void onClick(View view) {

        if (view.getId() == R.id.alert) {

            Intent i = new Intent(this, ValidateInstallationRequest.class);
            i.putExtra("status", installationModel.getStatus());
            i.putExtra("id", job_no);
            i.putExtra("serial_no", installationModel.getSerial_no());
            i.putExtra("job_type","Inall");
            startActivityForResult(i, 207);
        }

        else if (view.getId() == R.id.save) {

            if (!validateCustomerDetails()) {
                return;
            }



            int pos = status.getSelectedItemPosition();

            if (pos == 0) {
                Toast.makeText(this, "Please select repair status", Toast.LENGTH_SHORT).show();
                return;
            }

            String statusId = repairStatusList.get(pos).getStatus_id();

            if (statusId.equalsIgnoreCase("48")) {

                if (!installationModel.getSr_appr_jobwise().equalsIgnoreCase("Y")) {
                    showResponse("Complaint Cannot be closed as serial number is not validated.");
                    return;
                }

                saveBtnGONE(true);
                if (siteValidate()) {
                    saveInstallation();
                }
            }

            else if (statusId.equalsIgnoreCase("50")) {

                saveBtnGONE(true);
                if (siteValidate()) {
                    saveWIP();
                }
            }

            else if (statusId.equalsIgnoreCase("7")) {

                saveBtnGONE(true);
                if (siteValidate()) {
                    saveWIP();
                }
            }
            else if (statusId.equalsIgnoreCase("12")) {

                if (cancelReasonLay.getVisibility() == VISIBLE
                        && cancel_reason.getSelectedItemPosition() == 0) {

                    Toast.makeText(this,
                            "Please select cancel reason",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                saveCancel();
            }
        }
    }

    private boolean validateCustomerDetails() {

        String name = ValidationManagerKt.validateName(binding.engName.getText().toString());

        String phone = ValidationManagerKt.isPhoneValid(binding.customerMobile.getText().toString());

        String address = ValidationManagerKt.validateAddress(binding.customerAddress1.getText().toString());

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

        ValidationResult pincodeResult =
                ValidationManagerKt.validatePinCode(
                        binding.pincodeEd.getText().toString()
                );

        if (pincodeResult instanceof ValidationResult.Invalid) {

            ValidationResult.Invalid invalid =
                    (ValidationResult.Invalid) pincodeResult;

            Toast.makeText(this, invalid.getMessage(), Toast.LENGTH_SHORT).show();
            return false;
        }

        if (binding.customerCity.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Invalid City", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (binding.customerState.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Invalid State", Toast.LENGTH_SHORT).show();
            return false;
        }
        if(binding.customerAddress1.getText().toString().isEmpty() || binding.customerAddress1.getText().toString().startsWith("FSE Please update customer address during FRT")){
            Toast.makeText(this, "Customer Address cannot be blank.", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(binding.engName.getText().toString().isEmpty() || binding.engName.getText().toString().startsWith(Constant.FRT_EDITABLE)){
            Toast.makeText(this, "Customer name cannot be blank.", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (whatsAppSpinnerLty2.getVisibility() == VISIBLE  && installationModel.getWhatsapp_no().isEmpty()){
            Toast.makeText(this, "Please save WhatsApp Number", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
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

    public void showResponse(String res) {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(res)
                .setCancelable(false).setPositiveButton("OK", (dialog, id) -> dialog.cancel());
        AlertDialog alert = builder.create();
        // Setting the title manually
        alert.setTitle(getString(R.string.app_name));
        alert.show();
    }

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private JSONObject jsonObject = new JSONObject();

    private void saveWIP() {

            try {

                saveBaseJson();
                siteImgJson();
                imageJson();


                if (pendingReasonLayout.getVisibility() == VISIBLE) {
                    // jsonObject.put("request_reason",repairStatusList.get(pending_reason.getSelectedItemPosition()).getId());
                    jsonObject.put("request_reason", pending_reason.getSelectedItem() == null ? "" : pending_reason.getSelectedItem());
                }


                jsonObject.put("part_consume", new JSONArray());

                jsonObject.put("scm", "");


                if (installationModel.getInstallation_cat().equalsIgnoreCase(Constant.CHARGEABLE)) {
                    jsonObject.put("online_solar_id", binding.spOnlineSolar.getSelectedItem() == null ? "" : binding.spOnlineSolar.getSelectedItem());
                    jsonObject.put("online_solar_remark ", binding.onlineSolarRemark.getText().toString());
                    jsonObject.put("partnerId", partnerTypeList.get(binding.spinnerPartnerType.getSelectedItemPosition()).getSapId());
                    jsonObject.put("partnerType", partnerTypeList.get(binding.spinnerPartnerType.getSelectedItemPosition()).getType());

                } else {
                    jsonObject.put("online_solar_id", "");
                    jsonObject.put("online_solar_remark ", "");
                    jsonObject.put("partnerId", "");
                    jsonObject.put("partnerType", "");

                    jsonObject.put("partnerId", partnerTypeList.get(binding.spinnerPartnerType.getSelectedItemPosition()).getSapId());
                    jsonObject.put("partnerType", partnerTypeList.get(binding.spinnerPartnerType.getSelectedItemPosition()).getType());
                    jsonObject.put("earthing_id", binding.spEarthing.getSelectedItem() == null ? "" : binding.spEarthing.getSelectedItem());
                    jsonObject.put("earthing_remark", binding.earthingRemark.getText().toString());
                    jsonObject.put("site_product", binding.spProduct.getSelectedItem() == null ? "" : binding.spProduct.getSelectedItem());
                    jsonObject.put("writing_id", binding.spWiring.getSelectedItem() == null ? "" : binding.spWiring.getSelectedItem());
                    jsonObject.put("dcdb_id", binding.spDCDB.getSelectedItem() == null ? "" : binding.spDCDB.getSelectedItem());
                    jsonObject.put("acdb_id", binding.spACDB.getSelectedItem() == null ? "" : binding.spACDB.getSelectedItem());
                    jsonObject.put("panelSize_id", binding.spPanelSize.getSelectedItem() == null ? "" : binding.spPanelSize.getSelectedItem());
                    jsonObject.put("panel_shadow_id", binding.spPanelShadow.getSelectedItem() == null ? "" : binding.spPanelShadow.getSelectedItem());
                    jsonObject.put("panel_angle_id", binding.spPanelAngle.getSelectedItem() == null ? "" : binding.spPanelAngle.getSelectedItem());
                    jsonObject.put("panel_grouting_id", binding.spPanelGrouting.getSelectedItem() == null ? "" : binding.spPanelGrouting.getSelectedItem());
                    jsonObject.put("gap_between_string_id", binding.spGapsBetweenString.getSelectedItem() == null ? "" : binding.spGapsBetweenString.getSelectedItem());
                    jsonObject.put("conenctions_id", binding.spConenctions.getSelectedItem() == null ? "" : binding.spConenctions.getSelectedItem());

                    jsonObject.put("ac_input_break", binding.spInputACBreaker.getSelectedItem() == null ? "" : binding.spInputACBreaker.getSelectedItem());
                    jsonObject.put("ac_output_break", binding.spACOutputBreaker.getSelectedItem() == null ? "" : binding.spACOutputBreaker.getSelectedItem());
                    jsonObject.put("dc_break", binding.spDCBreaker.getSelectedItem() == null ? "" : binding.spDCBreaker.getSelectedItem());
                    jsonObject.put("prod_room_cond", binding.spProductRoomCondition.getSelectedItem() == null ? "" : binding.spProductRoomCondition.getSelectedItem());

                    if (binding.okLayout.getVisibility() == VISIBLE) {
                        jsonObject.put("prod_room_cond_sub", binding.spOKReason.getSelectedItem() == null ? "" : binding.spOKReason.getSelectedItem());
                    }
                    if (binding.notOkLayout.getVisibility() == VISIBLE) {
                        jsonObject.put("prod_room_cond_sub", binding.spNotOKReason.getSelectedItem() == null ? "" : binding.spNotOKReason.getSelectedItem());
                    }


                }

            } catch (Exception ee) {
                Log.e("TAG", "saveWIP error: " + ee.getMessage());
                saveBtnGONE(false);
                return;
            }

        executorService.execute(() -> {

            try {

                siteImgJson();
                imageJson();

                DataSingletonJson.getInstance().setSaveArray(new JSONArray().put(jsonObject).toString());


                runOnUiThread(() -> {
                    if (installationModel.getInstallation_cat().equalsIgnoreCase(Constant.CHARGEABLE)) {
                        if (ImagePath1.isEmpty() && ImagePath2.isEmpty() && ImagePath3.isEmpty() && encodedProdImg.isEmpty()) {
                            viewModel.saveComplaint(sharedPrefs.getEngId());
                        } else {
                            viewModel.updateImage();
                        }

                    } else {
                        viewModel.postImage();
                    }

                    //   saveBtnGONE(false);
                });


            } catch (Exception ee) {
                Log.e("TAG", "saveSite: " + ee.getMessage());
                runOnUiThread(() -> saveBtnGONE(false));
            }


        });

    }

    private void imageJson() {
        try {
            if (!ImagePath1.isEmpty() || !ImagePath2.isEmpty() || !ImagePath3.isEmpty() || !encodedProdImg.isEmpty()) {

                JSONObject jsonObjectImg = new JSONObject();

                jsonObjectImg.put("job_no", installationModel.getInstallation_no());

                if (!Objects.equals(ImagePath1, "")) {
                    String[] fileNameSegments = ImagePath1.split("/");
                    String fileName = fileNameSegments[fileNameSegments.length - 1];

                    jsonObject.put("path_img", fileName);

                    jsonObjectImg.put("fileName", fileName);

                    if (new File(ImagePath1).exists()) {
                        Bitmap bitmap = Shrinkmethod(ImagePath1, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        ByteArrayOutputStream stream = new ByteArrayOutputStream();
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream);
                        byte[] byte_arr = stream.toByteArray();

                        jsonObjectImg.put("encodedString", Base64.encodeToString(byte_arr, 0));

                    } else {

                        jsonObjectImg.put("encodedString", "");
                    }
                } else {
                    jsonObjectImg.put("fileName", "");
                    jsonObject.put("path_img", "");
                }

                if (!Objects.equals(ImagePath2, "")) {
                    String[] fileNameSegments = ImagePath2.split("/");
                    String fileName = fileNameSegments[fileNameSegments.length - 1];

                    jsonObject.put("path_img1", fileName);

                    jsonObjectImg.put("fileName1", fileName);


                    if (new File(ImagePath2).exists()) {
                        Bitmap bitmap = Shrinkmethod(ImagePath2, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        ByteArrayOutputStream stream = new ByteArrayOutputStream();
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream);
                        byte[] byte_arr = stream.toByteArray();

                        jsonObjectImg.put("encodedString1", Base64.encodeToString(byte_arr, 0));
                    } else {
                        jsonObjectImg.put("encodedString1", "");
                    }
                } else {
                    jsonObjectImg.put("fileName1", "");
                    jsonObject.put("path_img1", "");
                }

                if (!Objects.equals(ImagePath3, "")) {
                    String[] fileNameSegments = ImagePath3.split("/");
                    String fileName = fileNameSegments[fileNameSegments.length - 1];
                    jsonObjectImg.put("fileName2", fileName);
                    jsonObject.put("path_img2", fileName);
                    if (new File(ImagePath3).exists()) {
                        Bitmap bitmap = Shrinkmethod(ImagePath3, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        ByteArrayOutputStream stream = new ByteArrayOutputStream();
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream);
                        byte[] byte_arr = stream.toByteArray();
                        jsonObjectImg.put("encodedString2", Base64.encodeToString(byte_arr, 0));
                    } else {
                        jsonObjectImg.put("encodedString2", "");
                    }
                } else {
                    jsonObjectImg.put("fileName2", "");
                    jsonObject.put("path_img2", "");
                }

                jsonObjectImg.put("encodedString3", "");

                jsonObjectImg.put("fileName3", "");

                jsonObjectImg.put("encodedString4", encodedProdImg);

                jsonObjectImg.put("fileName4", fileName);

                jsonObject.put("path_img_sign", fileName);

                DataSingletonJson.getInstance().setImageArray(new JSONArray().put(jsonObjectImg).toString());

            } else {
                jsonObject.put("path_img", "");
                jsonObject.put("path_img1", "");
                jsonObject.put("path_img2", "");
                jsonObject.put("path_img_sign", "");
            }
        } catch (Exception ee) {
        }
    }

    private void siteImgJson() {

        try {
            if (!installationModel.getInstallation_cat().equalsIgnoreCase(Constant.CHARGEABLE)) {

                JSONObject siteJson = new JSONObject();

                siteJson.put("job_no", installationModel.getInstallation_no());

                if (FileDetail.Companion.obj().map().containsKey(ImageFileName.EARTHING_IMG)) {
                    Detail detail = FileDetail.Companion.obj().get(ImageFileName.EARTHING_IMG);
                    if (detail != null) {
                        siteJson.put("fileName", detail.getPath());
                        siteJson.put("encodedString", detail.getEncodedString());

                        jsonObject.put("earthing_img", detail.getPath());
                    } else {
                        siteJson.put("fileName", "");
                        siteJson.put("encodedString", "");

                        jsonObject.put("earthing_img", "");
                    }
                } else {
                    siteJson.put("fileName", "");
                    siteJson.put("encodedString", "");

                    jsonObject.put("earthing_img", "");

                }

                if (FileDetail.Companion.obj().map().containsKey(ImageFileName.PRODUCT_IMG)) {
                    Detail detail = FileDetail.Companion.obj().get(ImageFileName.PRODUCT_IMG);
                    if (detail != null) {
                        siteJson.put("fileName1", detail.getPath());
                        siteJson.put("encodedString1", detail.getEncodedString());

                        jsonObject.put("product_img", detail.getPath());
                    } else {
                        siteJson.put("fileName1", "");
                        siteJson.put("encodedString1", "");

                        jsonObject.put("product_img", "");
                    }
                } else {
                    siteJson.put("fileName1", "");
                    siteJson.put("encodedString1", "");

                    jsonObject.put("product_img", "");
                }


                if (FileDetail.Companion.obj().map().containsKey(ImageFileName.WRITING_IMG)) {
                    Detail detail = FileDetail.Companion.obj().get(ImageFileName.WRITING_IMG);
                    if (detail != null) {
                        siteJson.put("fileName2", detail.getPath());
                        siteJson.put("encodedString2", detail.getEncodedString());

                        jsonObject.put("writing_img", detail.getPath());

                    } else {
                        siteJson.put("fileName2", "");
                        siteJson.put("encodedString2", "");

                        jsonObject.put("writing_img", "");
                    }
                } else {
                    siteJson.put("fileName2", "");
                    siteJson.put("encodedString2", "");

                    jsonObject.put("writing_img", "");

                }

                if (FileDetail.Companion.obj().map().containsKey(ImageFileName.DCDB_IMG)) {
                    Detail detail = FileDetail.Companion.obj().get(ImageFileName.DCDB_IMG);
                    if (detail != null) {
                        siteJson.put("fileName3", detail.getPath());
                        siteJson.put("encodedString3", detail.getEncodedString());

                        jsonObject.put("dcdb_img", detail.getPath());

                    } else {

                        siteJson.put("fileName3", "");
                        siteJson.put("encodedString3", "");

                        jsonObject.put("dcdb_img", "");
                    }
                } else {
                    siteJson.put("fileName3", "");
                    siteJson.put("encodedString3", "");

                    jsonObject.put("dcdb_img", "");

                }


                if (FileDetail.Companion.obj().map().containsKey(ImageFileName.ACDB_IMG)) {
                    Detail detail = FileDetail.Companion.obj().get(ImageFileName.ACDB_IMG);
                    if (detail != null) {
                        siteJson.put("fileName4", detail.getPath());
                        siteJson.put("encodedString4", detail.getEncodedString());

                        jsonObject.put("acdb_img", detail.getPath());
                    } else {
                        siteJson.put("fileName4", "");
                        siteJson.put("encodedString4", "");

                        jsonObject.put("acdb_img", "");
                    }
                } else {
                    siteJson.put("fileName4", "");
                    siteJson.put("encodedString4", "");

                    jsonObject.put("acdb_img", "");
                }

                if (FileDetail.Companion.obj().map().containsKey(ImageFileName.PANEL_ANGAL_IMG)) {
                    Detail detail = FileDetail.Companion.obj().get(ImageFileName.PANEL_ANGAL_IMG);
                    if (detail != null) {
                        siteJson.put("fileName5", detail.getPath());
                        siteJson.put("encodedString5", detail.getEncodedString());

                        jsonObject.put("panel_angle_img", detail.getPath());
                    } else {
                        siteJson.put("fileName5", "");
                        siteJson.put("encodedString5", "");

                        jsonObject.put("panel_angle_img", "");
                    }
                } else {
                    siteJson.put("fileName5", "");
                    siteJson.put("encodedString5", "");

                    jsonObject.put("panel_angle_img", "");
                }

                if (FileDetail.Companion.obj().map().containsKey(ImageFileName.CONECTION_IMG)) {
                    Detail detail = FileDetail.Companion.obj().get(ImageFileName.CONECTION_IMG);
                    if (detail != null) {
                        siteJson.put("fileName6", detail.getPath());
                        siteJson.put("encodedString6", detail.getEncodedString());

                        jsonObject.put("conenctions_img", detail.getPath());

                    } else {
                        siteJson.put("fileName6", "");
                        siteJson.put("encodedString6", "");

                        jsonObject.put("conenctions_img", "");

                    }
                } else {

                    siteJson.put("fileName6", "");
                    siteJson.put("encodedString6", "");

                    jsonObject.put("conenctions_img", "");

                }

                if (FileDetail.Companion.obj().map().containsKey(ImageFileName.INPUT_AC_BREAKER)) {
                    Detail detail = FileDetail.Companion.obj().get(ImageFileName.INPUT_AC_BREAKER);
                    if (detail != null) {
                        siteJson.put("fileName7", detail.getPath());
                        siteJson.put("encodedString7", detail.getEncodedString());

                        jsonObject.put("ac_input_break_img", detail.getPath());

                    } else {
                        siteJson.put("fileName7", "");
                        siteJson.put("encodedString7", "");

                        jsonObject.put("ac_input_break_img", "");

                    }
                } else {

                    siteJson.put("fileName7", "");
                    siteJson.put("encodedString7", "");

                    jsonObject.put("ac_input_break_img", "");

                }


                if (FileDetail.Companion.obj().map().containsKey(ImageFileName.DC_BREAKER)) {
                    Detail detail = FileDetail.Companion.obj().get(ImageFileName.DC_BREAKER);
                    if (detail != null) {
                        siteJson.put("fileName8", detail.getPath());
                        siteJson.put("encodedString8", detail.getEncodedString());

                        jsonObject.put("dc_break_img", detail.getPath());

                    } else {
                        siteJson.put("fileName8", "");
                        siteJson.put("encodedString8", "");

                        jsonObject.put("dc_break_img", "");

                    }
                } else {

                    siteJson.put("fileName8", "");
                    siteJson.put("encodedString8", "");

                    jsonObject.put("dc_break_img", "");

                }


                if (FileDetail.Companion.obj().map().containsKey(ImageFileName.AC_OUTPUT_BREAKER)) {
                    Detail detail = FileDetail.Companion.obj().get(ImageFileName.AC_OUTPUT_BREAKER);
                    if (detail != null) {
                        siteJson.put("fileName9", detail.getPath());
                        siteJson.put("encodedString9", detail.getEncodedString());

                        jsonObject.put("ac_output_break_img", detail.getPath());

                    } else {
                        siteJson.put("fileName9", "");
                        siteJson.put("encodedString9", "");

                        jsonObject.put("ac_output_break_img", "");

                    }
                } else {

                    siteJson.put("fileName9", "");
                    siteJson.put("encodedString9", "");

                    jsonObject.put("ac_output_break_img", "");

                }


                if (FileDetail.Companion.obj().map().containsKey(ImageFileName.PRODUCT_ROOM_CONDITION)) {
                    Detail detail = FileDetail.Companion.obj().get(ImageFileName.PRODUCT_ROOM_CONDITION);
                    if (detail != null) {
                        siteJson.put("fileName10", detail.getPath());
                        siteJson.put("encodedString10", detail.getEncodedString());

                        jsonObject.put("prod_room_cond_img", detail.getPath());

                    } else {
                        siteJson.put("fileName10", "");
                        siteJson.put("encodedString10", "");

                        jsonObject.put("prod_room_cond_img", "");

                    }
                } else {

                    siteJson.put("fileName10", "");
                    siteJson.put("encodedString10", "");

                    jsonObject.put("prod_room_cond_img", "");

                }

                DataSingletonJson.getInstance().setOther_image(new JSONArray().put(siteJson).toString());

            } else {

                jsonObject.put("earthing_img", "");
                jsonObject.put("dcdb_img", "");
                jsonObject.put("writing_img", "");
                jsonObject.put("product_img", "");
                jsonObject.put("panel_angle_img", "");
                jsonObject.put("acdb_img", "");
                jsonObject.put("prod_room_cond_img", "");
                jsonObject.put("ac_output_break_img", "");
                jsonObject.put("dc_break_img", "");
                jsonObject.put("ac_input_break_img", "");
                jsonObject.put("conenctions_img", "");

            }
        } catch (Exception ee) {
        }


    }

    private void saveBaseJson() {
        jsonObject = new JSONObject();
        try {

            jsonObject.put("job_no", installationModel.getInstallation_no());
            jsonObject.put("eid", sharedPrefs.getEngId());
            jsonObject.put("name", installationModel.getName());
            jsonObject.put("contact_no", installationModel.getContact_no());
            jsonObject.put("serial_no", serial_no.getText().toString());
            jsonObject.put("warranty_status", installationModel.getWarrantyStatus());
            jsonObject.put("model", installationModel.getModelname());
            jsonObject.put("model_id", installationModel.getModel_id());
            jsonObject.put("product_id", installationModel.getProduct_id());
            jsonObject.put("product_name", installationModel.getProduct_name());
            jsonObject.put("repair_status", repairStatusList.get(status.getSelectedItemPosition()).getStatus_id());
            jsonObject.put("customer_id", installationModel.getCust_id());
            jsonObject.put("c_type", installationModel.getC_type());
            jsonObject.put("dop", dopTextView.getText().toString());
            jsonObject.put("remark", remark.getText().toString());
            jsonObject.put("latitude", String.valueOf(lat));
            jsonObject.put("longitude", String.valueOf(lon));
            jsonObject.put("location_address", jobLocation.getText().toString());
            jsonObject.put("app_version", VERSION_NAME);


        } catch (JSONException e) {
            e.printStackTrace();
        }


    }

    private boolean siteValidate() {

        if (serial_no.getText().toString().trim().equalsIgnoreCase("")) {
            Toast.makeText(this, "Invalide serial number cann't be empty", Toast.LENGTH_SHORT).show();
            saveBtnGONE(false);
            return false;
        }

        if(repairStatusList.get(status.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("48") && installationModel.getInstallation_cat().equalsIgnoreCase(Constant.CHARGEABLE)){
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


                if(binding.transactionImageLayout.getVisibility()==VISIBLE && binding.transactionImgView.getDrawable()==null){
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


                    if(binding.transactionImageLayout.getVisibility()==VISIBLE && binding.transactionImgView.getDrawable()==null){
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

                    if(binding.transactionImageLayout.getVisibility()==VISIBLE && binding.transactionImgView.getDrawable()==null){
                        Toast.makeText(this, "Please select Cheque Image", Toast.LENGTH_SHORT).show();
                        saveBtnGONE(false);
                        return false;
                    }

                }


            }


            if(binding.transactionRemark.getVisibility()==VISIBLE && binding.transactionRemark.getText().toString().isEmpty() && !binding.serviceChargeEdt.getText().toString().startsWith("0")){
                Toast.makeText(this, "Please select transaction Remark", Toast.LENGTH_SHORT).show();
                saveBtnGONE(false);
                return false;
            }
        }


        if (pendingReasonLayout.getVisibility() == VISIBLE && pending_reason.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please Select Pending Reason", Toast.LENGTH_SHORT).show();
            saveBtnGONE(false);
            return false;
        }

        if (closeReason.getSelectedItemPosition() == 0 && closeReasonLayout.getVisibility() == VISIBLE) {
            Toast.makeText(this, "Please Select Close Reason.", Toast.LENGTH_SHORT).show();
            saveBtnGONE(false);
            return false;
        }


        if (remark.getText().length() == 0) {
            Toast.makeText(this, "Please Enter Remark.", Toast.LENGTH_SHORT).show();
            saveBtnGONE(false);
            return false;
        }

        if (!Validate.remarkValidation(remark.getText().toString())) {
            showResponse(Validate.msg);
            return false;
        }

        else if (repairStatusList.get(status.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("48") && (fileSignature == null || "".equalsIgnoreCase(fileSignature.getAbsolutePath()))) {
            Toast.makeText(this, "Signature is mandatory. Please take signature", Toast.LENGTH_SHORT).show();
            saveBtnGONE(false);
            return false;
        } else if (jobLocation.getText().toString().trim().equals("")) {
            Toast.makeText(this, "Please Mark location.", Toast.LENGTH_SHORT).show();
            saveBtnGONE(false);
            return false;
        }

        return true;
    }

    public void scmCodeReSend() {

        try {

            String API = SharedPere.Companion.getBaseUrl() + WebApi.SND_SMS + job_no;

            ProgressDialog progressDialog = new ProgressDialog(this);
            progressDialog.setMessage("Please wait..");
            progressDialog.setCancelable(false);
            progressDialog.show();

            StringRequest strreq = new StringRequest(Request.Method.POST, API, response -> {
                try {
                    progressDialog.dismiss();
                    if (response != null) {
                        try {
                            JSONArray jsonArray = new JSONArray(response);
                            JSONObject obj = (JSONObject) jsonArray.get(0);
                            Toast.makeText(this, "" + obj.getString("err_msg"), Toast.LENGTH_SHORT).show();
                            String scm_code = obj.getString("scm");
                            String scm_code2 = obj.getString("scm2");
                            String scm_code3 = obj.getString("scm3");
                            installationModel.setScm(scm_code);
                            installationModel.setScm2(scm_code2);
                            installationModel.setScm3(scm_code3);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    Toast.makeText(getApplicationContext(), "SMS has been sent..", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    e.printStackTrace();

                }
            }, error -> {
                error.printStackTrace();
                progressDialog.dismiss();
                Toast.makeText(getApplicationContext(), "Some error occurred..", Toast.LENGTH_SHORT).show();
                if (error instanceof TimeoutError) {
                    Log.d("VOLLEY", "error  TimeoutError=>" + error);
                } else if (error instanceof ServerError) {
                    Log.d("VOLLEY", "error ServerError =>" + error);
                } else if (error instanceof AuthFailureError) {
                    Log.d("VOLLEY", "error AuthFailureError =>" + error);
                } else if (error instanceof NetworkError) {
                    Log.d("VOLLEY", "error  NetworkError=>" + error);
                } else if (error instanceof ParseError) {
                    Log.d("VOLLEY", "error ParseError =>" + error);
                } else {
                    Log.d("VOLLEY", "error nothingg =>" + error);
                }

            });

            int socketTimeout = 100000;
            RetryPolicy policy = new DefaultRetryPolicy(socketTimeout, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
            strreq.setRetryPolicy(policy);
            requestQueue.getCache().clear();
            requestQueue.add(strreq);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean isOther(String string) {
        if(string==null) return  false;
        if(string.isEmpty()) return  false;
        return binding.bankNameSpinner.getSelectedItem().toString().equalsIgnoreCase("Other");
    }

    private boolean isTransactionIdVisibleAndNotEmpty() {
        return binding.transactionId.getVisibility() == VISIBLE && !binding.transactionId.getText().toString().isEmpty();
    }

    private void saveInstallation() {



            try {

                if(viewModel.isPaymentBuild() && installationModel.getInstallation_cat().equalsIgnoreCase(Constant.CHARGEABLE) && paymentRadioBtn()){
                    viewModel.getPaymentStatus(installationModel.getJob_no());
                }

                saveBaseJson();
                siteImgJson();
                imageJson();


                 jsonObject.put("close_reason", closeReason.getSelectedItem() == null ? "" : closeReason.getSelectedItem().toString());

                JSONArray partConsumeArray = new JSONArray();
                for (int i = 0; i < part_pending_layout.getChildCount(); i++) {

                    JSONObject jsonObjectPartPending = new JSONObject();

                View viewX = part_pending_layout.getChildAt(i);
                Spinner part = viewX.findViewById(R.id.part_pending);
                TextView partCode = viewX.findViewById(R.id.part_code);
                if (i == 0 && part.getSelectedItemPosition() > 0) {
                    if (part.getSelectedItemPosition() == 0 && i > 0) {
                        int j = i + 1;
                        Toast.makeText(InstallationEdit.this, "Please select Part " + j, Toast.LENGTH_SHORT).show();
                        saveBtnGONE(false);
                        return;
                    } else {
                        //jsonObjectPartPending.put("part_name", part.getSelectedItem().toString());
                        jsonObjectPartPending.put("partcode", partCode.getText().toString());
                    }
                    partConsumeArray.put(jsonObjectPartPending);
                }
            }
            jsonObject.put("part_consume", partConsumeArray);

                jsonObject.put("remark", remark.getText().toString());
                jsonObject.put("scm", scm.getText().toString());


                if (installationModel.getInstallation_cat().equalsIgnoreCase(Constant.CHARGEABLE)) {
                    jsonObject.put("online_solar_id", binding.spOnlineSolar.getSelectedItem() == null ? "" : binding.spOnlineSolar.getSelectedItem());
                    jsonObject.put("online_solar_remark ", binding.onlineSolarRemark.getText().toString());
                    jsonObject.put("partnerId", partnerTypeList.get(binding.spinnerPartnerType.getSelectedItemPosition()).getSapId());
                    jsonObject.put("partnerType", partnerTypeList.get(binding.spinnerPartnerType.getSelectedItemPosition()).getType());

                    JSONArray transactionImagJson = createPaymentListJson();
                    DataSingleton.getInstance().setPaymentJson(transactionImagJson.toString());

                    jsonObject.put("paymentList",new JSONArray().put(paymentJson(true)));
                    jsonObject.put("service_charge",installationModel.getService_charge());

                    if(paymentRadioBtn()){

                        jsonObject.put("trn_no",binding.transactionId.getText().toString());


                         if(viewModel.isPaymentBuild()){
                             jsonObject.put("txn_date",transactionDate);
                             jsonObject.put("payment_path","");
                             jsonObject.put("fileName_payment","");
                             jsonObject.put("encodedString_payment","");
                         }else{
                             jsonObject.put("encodedString_payment","");
                             jsonObject.put("txn_date",binding.realTime.getText());
                             if(transactionImagePath!=null && !transactionImagePath.isEmpty()){
                                 jsonObject.put("payment_path",transactionImagePath);
                                 jsonObject.put("fileName_payment",transactionImagePath);

                             }
                         }

                        jsonObject.put("bank_name","");
                        jsonObject.put("ifsc_code","");
                        jsonObject.put("branch_name","");

                    }
                    else if(binding.radiocash.isChecked()){

                        jsonObject.put("trn_no","");
                        jsonObject.put("txn_date",binding.realTime.getText());

                        jsonObject.put("payment_path","");
                        jsonObject.put("fileName_payment","");
                        jsonObject.put("encodedString_payment","");

                        jsonObject.put("bank_name","");
                        jsonObject.put("ifsc_code","");
                        jsonObject.put("branch_name","");

                    }
                  else if (binding.radioNetBanking.isChecked()) {

                        jsonObject.put("trn_no",binding.transactionId.getText().toString());
                        jsonObject.put("txn_date",binding.realTime.getText());

                        jsonObject.put("encodedString_payment","");
                        if(transactionImagePath!=null && !transactionImagePath.isEmpty()){
                            jsonObject.put("payment_path",transactionImagePath);
                            jsonObject.put("fileName_payment",transactionImagePath);
                        }else{
                            jsonObject.put("payment_path","");
                            jsonObject.put("fileName_payment","");
                        }

                        jsonObject.put("bank_name","");
                        jsonObject.put("ifsc_code","");
                        jsonObject.put("branch_name","");

                    }
                   else if (binding.radioCheque.isChecked()) {

                        jsonObject.put("trn_no",binding.chequeNoEd.getText().toString());
                        jsonObject.put("txn_date",binding.realTime.getText());

                        jsonObject.put("encodedString_payment","");
                        if(transactionImagePath!=null && !transactionImagePath.isEmpty()){
                            jsonObject.put("payment_path",transactionImagePath);
                            jsonObject.put("fileName_payment",transactionImagePath);
                        }else{
                            jsonObject.put("payment_path","");
                            jsonObject.put("fileName_payment","");
                        }


                        if(binding.bankNameSpinner.getVisibility()==VISIBLE && !isOther(binding.bankNameSpinner.getSelectedItem().toString())){
                            jsonObject.put("bank_name",binding.bankNameSpinner.getSelectedItem());
                        }else if(binding.bankNameEd.getVisibility()==VISIBLE && isOther(binding.bankNameSpinner.getSelectedItem().toString())){
                            jsonObject.put("bank_name",binding.bankNameEd.getText());
                        }

                        jsonObject.put("ifsc_code",binding.bankIFSCCode.getText());
                        jsonObject.put("branch_name",binding.bankbranchName.getText());

                    }
                    else{


                        jsonObject.put("trn_no","");
                        jsonObject.put("txn_date","");

                        jsonObject.put("payment_path","");
                        jsonObject.put("fileName_payment","");
                        jsonObject.put("encodedString_payment","");

                        jsonObject.put("bank_name","");
                        jsonObject.put("ifsc_code","");
                        jsonObject.put("branch_name","");

                    }

                if (binding.radioCheque.isChecked() || binding.radioNetBanking.isChecked()) {
                    jsonObject.put("payment_file_name", CGUtils.Companion.getFileName(CGName.TRANSACTION));
                } else {
                    jsonObject.put("payment_file_name", "");
                }
                jsonObject.put("totalAmt", binding.serviceChargeEdt.getText().toString());
                jsonObject.put("cash_handle_charg", binding.chargesCashHand.getText().toString());
                jsonObject.put("other_trn_remark", binding.transactionRemark.getText());

            } else {

                    jsonObject.put("partnerId", partnerTypeList.get(binding.spinnerPartnerType.getSelectedItemPosition()).getSapId());
                    jsonObject.put("partnerType", partnerTypeList.get(binding.spinnerPartnerType.getSelectedItemPosition()).getType());
                    jsonObject.put("earthing_id", binding.spEarthing.getSelectedItem() == null ? "" : binding.spEarthing.getSelectedItem());
                    jsonObject.put("earthing_remark", binding.earthingRemark.getText().toString());
                    jsonObject.put("site_product", binding.spProduct.getSelectedItem() == null ? "" : binding.spProduct.getSelectedItem());
                    jsonObject.put("writing_id", binding.spWiring.getSelectedItem() == null ? "" : binding.spWiring.getSelectedItem());
                    jsonObject.put("dcdb_id", binding.spDCDB.getSelectedItem() == null ? "" : binding.spDCDB.getSelectedItem());
                    jsonObject.put("acdb_id", binding.spACDB.getSelectedItem() == null ? "" : binding.spACDB.getSelectedItem());
                    jsonObject.put("panelSize_id", binding.spPanelSize.getSelectedItem() == null ? "" : binding.spPanelSize.getSelectedItem());
                    jsonObject.put("panel_shadow_id", binding.spPanelShadow.getSelectedItem() == null ? "" : binding.spPanelShadow.getSelectedItem());
                    jsonObject.put("panel_angle_id", binding.spPanelAngle.getSelectedItem() == null ? "" : binding.spPanelAngle.getSelectedItem());
                    jsonObject.put("panel_grouting_id", binding.spPanelGrouting.getSelectedItem() == null ? "" : binding.spPanelGrouting.getSelectedItem());
                    jsonObject.put("gap_between_string_id", binding.spGapsBetweenString.getSelectedItem() == null ? "" : binding.spGapsBetweenString.getSelectedItem());
                    jsonObject.put("conenctions_id", binding.spConenctions.getSelectedItem() == null ? "" : binding.spConenctions.getSelectedItem());

                    jsonObject.put("ac_input_break", binding.spInputACBreaker.getSelectedItem() == null ? "" : binding.spInputACBreaker.getSelectedItem());
                    jsonObject.put("ac_output_break", binding.spACOutputBreaker.getSelectedItem() == null ? "" : binding.spACOutputBreaker.getSelectedItem());
                    jsonObject.put("dc_break", binding.spDCBreaker.getSelectedItem() == null ? "" : binding.spDCBreaker.getSelectedItem());
                    jsonObject.put("prod_room_cond", binding.spProductRoomCondition.getSelectedItem() == null ? "" : binding.spProductRoomCondition.getSelectedItem());

                    if (binding.okLayout.getVisibility() == VISIBLE) {
                        jsonObject.put("prod_room_cond_sub", binding.spOKReason.getSelectedItem() == null ? "" : binding.spOKReason.getSelectedItem());
                    }
                    if (binding.notOkLayout.getVisibility() == VISIBLE) {
                        jsonObject.put("prod_room_cond_sub", binding.spNotOKReason.getSelectedItem() == null ? "" : binding.spNotOKReason.getSelectedItem());
                    }

                }

                String partnerid="",partnerType="";


            if (binding.ltyPartnerType.getVisibility() == VISIBLE) {
                if (binding.spinnerPartnerType.getVisibility() == VISIBLE && !partnerTypeList.isEmpty() && binding.spinnerPartnerType.getSelectedItemPosition() != 0) {
                    partnerid = partnerTypeList.get(binding.spinnerPartnerType.getSelectedItemPosition()).getSapId();
                    partnerType = partnerTypeList.get(binding.spinnerPartnerType.getSelectedItemPosition()).getType();
                    jsonObject.put("partnerId", partnerid);
                    jsonObject.put("partnerType", partnerType);
                } else if (binding.tvPartnerType.getVisibility() == VISIBLE) {
                    jsonObject.put("partnerId", partnerTypeId);
                    jsonObject.put("partnerType", binding.tvPartnerType.getText().toString());
                } else {
                    jsonObject.put("partnerId", partnerid);
                    jsonObject.put("partnerType", partnerType);
                }
            } else {
                jsonObject.put("partnerId", partnerid);
                jsonObject.put("partnerType", partnerType);
            }

            if (viewModel.isPaymentBuild() && installationModel.getInstallation_cat().equalsIgnoreCase(Constant.CHARGEABLE)) {
                if (paymentRadioBtn() && !viewModel.getOnlinePaymentDone()) {
                    showPaymentGatewayBtn(true);
                    showResponse("Make Payment", getResources().getString(R.string.transaction_missing_on_closer_msg));
                    saveBtnGONE(false);
                    return;
                }
            }
        } catch (Exception ee) {
            Log.e("TAG", "saveInstallation UI prep error: " + ee.getMessage());
            saveBtnGONE(false);
            return;
        }

        executorService.execute(() -> {

            try {

                siteImgJson();
                imageJson();

                DataSingletonJson.getInstance().setSaveArray(new JSONArray().put(jsonObject).toString());

              /*  runOnUiThread(() -> {
                    saveBtnGONE(false); // hide
                });*/

               runOnUiThread(() -> {
                    if (installationModel.getInstallation_cat().equalsIgnoreCase(Constant.CHARGEABLE)) {
                        if(viewModel.isPaymentBuild() && (binding.radioCheque.isChecked() || binding.radioNetBanking.isChecked())) {

                            viewModel.uploadPaymentImg();

                        } else if (ImagePath1.isEmpty() && ImagePath2.isEmpty() && ImagePath3.isEmpty() && encodedProdImg.isEmpty()) {

                            if(viewModel.isPaymentBuild() && (binding.radioCheque.isChecked() || binding.radioNetBanking.isChecked())){
                                viewModel.uploadPaymentImg();
                            }else{
                                viewModel.saveComplaint(sharedPrefs.getEngId());
                            }

                        }
                        else {
                            viewModel.updateImage();
                        }

                    }else {

                        viewModel.postImage();
                    }

                });

            } catch (Exception ee) {
                Log.e("TAG", "saveSite: " + ee.getMessage());
                runOnUiThread(() -> saveBtnGONE(false));
                saveBtnGONE(false);
            }


        });

    }

    public void saveInstallationq() {

        JSONObject jsonObject = new JSONObject();
        JSONArray partConsumeArray = new JSONArray();
        JSONObject jsonObjectImg = new JSONObject();
        try {


            jsonObject.put("path_img_sign", fileName);

            JSONArray jsonArrayImg = new JSONArray();
            JSONArray jsonArray = new JSONArray();
            jsonArray.put(jsonObject);
            jsonArrayImg.put(jsonObjectImg);

            save.setVisibility(GONE);
            ImageUploadInstall(jsonArrayImg, jsonArray);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }


    public void saveCancel() {

       /* if (dopTextView.getText().toString().isEmpty() || dopTextView.getText().toString().equalsIgnoreCase("0000-00-00")) {
            dopTextView.setError("Can not be blank");
        } else*/
      /*  if (serial_no.getText().toString().trim().equalsIgnoreCase("") || serial_no.getText().toString().startsWith("Z") ||
                serial_no.getText().toString().startsWith("z")) {
            Toast.makeText(this, "Invalide Serial Number, Please Edit Serial No.", Toast.LENGTH_SHORT).show();

        }*/
        if (serial_no.getText().toString().trim().equalsIgnoreCase("")) {
            Toast.makeText(this, "Invalide Serial Number, Please Edit Serial No.", Toast.LENGTH_SHORT).show();

        } else if (repairStatusList.get(status.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("48") && !((ic || ig) && (ic1 || ig1) && (ic2 || ig2))) {
            Toast.makeText(this, "All Images are mandatory. Please take all images", Toast.LENGTH_SHORT).show();
            return;
        } /*else if (fileSignature == null || "".equalsIgnoreCase(fileSignature.getAbsolutePath())) {
            Toast.makeText(this, "Signature is mandatory. Please take signature", Toast.LENGTH_SHORT).show();
            return;
        }*/ /*else if (remark.getText ().length () == 0) {
            Toast.makeText (this, "Please Enter Remark.", Toast.LENGTH_SHORT).show ();
            return;
        }*/
        //TODo chnage 29-08-2025
        else if (binding.scmLayout.getVisibility() == VISIBLE
                && (scm.getText().toString().trim().isEmpty()
                || (!scm.getText().toString().trim().equalsIgnoreCase(installationModel.getScm())
                && !scm.getText().toString().trim().equalsIgnoreCase(installationModel.getScm2())
                && !scm.getText().toString().trim().equalsIgnoreCase(installationModel.getScm3())))) {

            Toast.makeText(this, "Please Enter Valid SCM.", Toast.LENGTH_SHORT).show();
            return;
        } /*else if (pending_reason.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please Select Close Reason.", Toast.LENGTH_SHORT).show();
            return;
        }*//* else if (jobLocation.getText ().toString ().trim ().equals ("")) {
            Toast.makeText (this, "Please Mark location.", Toast.LENGTH_SHORT).show ();
            return;
        }*/ else {
            JSONObject jsonObject = new JSONObject();
            JSONArray partConsumeArray = new JSONArray();
            JSONObject jsonObjectImg = new JSONObject();
            try {
                // jsonObject.put ("gst_no", "");
                jsonObject.put("job_no", installationModel.getInstallation_no());
                jsonObject.put("eid", sharedPrefs.getEngId());
                jsonObject.put("name", installationModel.getName());
                jsonObject.put("contact_no", installationModel.getContact_no());
                jsonObject.put("serial_no", serial_no.getText().toString());
                jsonObject.put("warranty_status", installationModel.getWarrantyStatus());
                jsonObject.put("model", installationModel.getModelname());
                jsonObject.put("model_id", installationModel.getModel_id());
                jsonObject.put("product_id", installationModel.getProduct_id());
                jsonObject.put("product_name", installationModel.getProduct_name());
                jsonObject.put("repair_status", repairStatusList.get(status.getSelectedItemPosition()).getStatus_id());
                jsonObject.put("customer_id", installationModel.getCust_id());
                jsonObject.put("c_type", installationModel.getC_type());
                jsonObject.put("dop", dopTextView.getText().toString());
                jsonObject.put("scm", "");
                jsonObject.put("close_reason", "");
                jsonObject.put("remark", remark.getText().toString());
                jsonObject.put("request_reason", "");
                jsonObject.put("latitude", String.valueOf(lat));
                jsonObject.put("longitude", String.valueOf(lon));
                jsonObject.put("location_address", jobLocation.getText().toString());
                jsonObject.put("app_version", VERSION_NAME);

                if (cancelReasonLay.getVisibility() == VISIBLE) {
                    jsonObject.put("cancel_reason", cancelList.get(cancel_reason.getSelectedItemPosition()).getId());
                }
                if (ImagePath1 != "") {
                    String fileNameSegments[] = ImagePath1.split("/");
                    String fileName = fileNameSegments[fileNameSegments.length - 1];
                    jsonObjectImg.put("fileName", fileName);
                    jsonObject.put("path_img", fileName);
                    if (new File(ImagePath1).exists()) {
                        Bitmap bitmap = Shrinkmethod(ImagePath1, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        ByteArrayOutputStream stream = new ByteArrayOutputStream();
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream);
                        byte[] byte_arr = stream.toByteArray();
                        jsonObjectImg.put("encodedString", Base64.encodeToString(byte_arr, 0));
                    } else {
                        jsonObjectImg.put("encodedString", "");
                    }
                } else {
                    jsonObjectImg.put("fileName", "");
                    jsonObject.put("path_img", "");
                }
                if (ImagePath2 != "") {
                    String fileNameSegments[] = ImagePath2.split("/");
                    String fileName = fileNameSegments[fileNameSegments.length - 1];
                    jsonObjectImg.put("fileName1", fileName);
                    jsonObject.put("path_img1", fileName);
                    if (new File(ImagePath2).exists()) {
                        Bitmap bitmap = Shrinkmethod(ImagePath2, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        ByteArrayOutputStream stream = new ByteArrayOutputStream();
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream);
                        byte[] byte_arr = stream.toByteArray();
                        // Encode Image to String
                        jsonObjectImg.put("encodedString1", Base64.encodeToString(byte_arr, 0));
                    } else {
                        jsonObjectImg.put("encodedString1", "");
                    }
                } else {
                    jsonObjectImg.put("fileName1", "");
                    jsonObject.put("path_img1", "");
                }
                if (ImagePath3 != "") {
                    String fileNameSegments[] = ImagePath3.split("/");
                    String fileName = fileNameSegments[fileNameSegments.length - 1];
                    jsonObjectImg.put("fileName2", fileName);
                    jsonObject.put("path_img2", fileName);
                    if (new File(ImagePath3).exists()) {
                        Bitmap bitmap = Shrinkmethod(ImagePath3, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                        ByteArrayOutputStream stream = new ByteArrayOutputStream();
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream);
                        byte[] byte_arr = stream.toByteArray();
                        jsonObjectImg.put("encodedString2", Base64.encodeToString(byte_arr, 0));
                    } else {
                        jsonObjectImg.put("encodedString2", "");
                    }
                } else {
                    jsonObjectImg.put("fileName2", "");
                    jsonObject.put("path_img2", "");
                }
                jsonObjectImg.put("encodedString3", "");
                jsonObjectImg.put("fileName3", "");
                jsonObjectImg.put("encodedString4", encodedProdImg);
                jsonObjectImg.put("fileName4", fileName);
                jsonObject.put("path_img_sign", fileName);
                jsonObjectImg.put("job_no", installationModel.getInstallation_no());
                jsonObject.put("part_consume", partConsumeArray);
                JSONArray jsonArrayImg = new JSONArray();
                JSONArray jsonArray = new JSONArray();
                jsonArray.put(jsonObject);
                jsonArrayImg.put(jsonObjectImg);
                Log.d(TAG, "saveInstallation: " + jsonObject.toString());
                Log.d(TAG, "saveInstallation: " + jsonObjectImg.toString());
                ImageUploadInstall(jsonArrayImg, jsonArray);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }



    public void ImageUploadInstall(JSONArray jsonArrayImg, JSONArray jsonArray) {
        save.setVisibility(GONE);
        System.out.println("ImageUpload------>");
        RequestParams params = new RequestParams();
        pd.show();
        try {
            StringRequest stringRequest = new StringRequest(Request.Method.POST, SharedPere.Companion.getBaseUrl() + WebApi.IMAGE_UPLOAD, response -> {

                save.setVisibility(GONE);
                CallingAPIPost(jsonArray.toString());
            }, error -> {
                save.setVisibility(View.VISIBLE);
                Log.d("DEMO20:", "EROOR: response =>ERROR----" + error);
                error.printStackTrace();
                pd.dismiss();
            }) {
                @Override
                protected Response<String> parseNetworkResponse(NetworkResponse response) {
                    if (response.headers == null) {
                        // cant just set a new empty map because the member is final.
                        response = new NetworkResponse(
                                response.statusCode,
                                response.data,
                                Collections.<String, String>emptyMap(), // this is the important line, set an empty but non-null map.
                                response.notModified,
                                response.networkTimeMs);
                    }
                    return super.parseNetworkResponse(response);
                }

                @Override
                protected Map<String, String> getParams() {
                    HashMap<String, String> map = new HashMap<>();
                    map.put("ImageUpload", jsonArrayImg.toString());
                    return map;
                }
            };

            stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                    (1000 * 60) * 5,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(stringRequest);
            requestQueue.getCache().clear();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void CallingAPIPost(String s) {
        if (this != null) {
            try {

                StringRequest postRequest = new StringRequest(Request.Method.POST, SharedPere.Companion.getBaseUrl() + WebApi.SAVE_COMPLAINT,
                        response -> {
                            Log.d("ResponseReg:", "ResponseIns" + response);
                            if (response != null) {
                                try {
                                    save.setVisibility(View.VISIBLE);
                                    JSONArray jsonArray = new JSONArray(response);
                                    for (int i = 0; i < jsonArray.length(); i++) {
                                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                                        if (jsonObject.has("status")) {
                                            String status = jsonObject.getString("status");
                                            if (status.equals("1")) {
                                                if (pd.isShowing())
                                                    pd.dismiss();
                                                Toast.makeText(InstallationEdit.this, "Saved Successfully", Toast.LENGTH_SHORT).show();
                                                Intent intent = new Intent(this, InstallPendingList.class);
                                                setResult(Constant.REFRESH_INSTALLATION, intent);
                                                finish();
                                            } else {
                                                Toast.makeText(InstallationEdit.this, "Somthing Went Wrong", Toast.LENGTH_SHORT).show();
                                            }
                                        }
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            }
                        }, error -> {
                    save.setVisibility(View.VISIBLE);
                    Log.d("Error.Response", error.getMessage());
                    if (pd.isShowing())
                        pd.dismiss();
                }
                ) {
                    @Override
                    protected Map<String, String> getParams() {
                        Map<String, String> param = new HashMap<>();
                        param.put("usersJSON", s);
                        return param;
                    }
                };
                postRequest.setRetryPolicy(new DefaultRetryPolicy(
                        (1000 * 60) * 5,
                        DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
                RequestQueue queue = Volley.newRequestQueue(this);
                queue.getCache().clear();
                queue.add(postRequest);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /*@Override
    public void onReturnValue(ContentValues contentValues, String serialno) {

        mContentValues = contentValues;
        mSerialno = serialno;
        flagCanUpdate = true;
        if (contentValues != null) {
            serial_no.setText(contentValues.getAsString("serial_no"));  //set serial that is for user.
            model.setText(contentValues.getAsString("model")); //set model for user.
            model_id = contentValues.getAsString("model_id");
            installationModel.setModel(model_id);
            installationModel.setModelname(contentValues.getAsString("model"));
            installationModel.setWarrantyStatus(contentValues.getAsString("warranty_status"));
            if (contentValues.getAsString("dop").equalsIgnoreCase("0000-00-00")) {
                dop = "0000-00-00";
                dopTextView.setText("0000-00-00");
                installationModel.setDop(dop);
            } else {
                dop = contentValues.getAsString("dop");
                dopTextView.setText(contentValues.getAsString("dop"));
            }
            if (!contentValues.getAsString("warranty_status").equalsIgnoreCase("")) {
            }

            manufacturing_date = contentValues.getAsString("mfd");
            primary_sale_date = contentValues.getAsString("primary_sale_date");
            updateDop(false);

        } else {
            String na = "OUT";
            serial_no.setText(serialno);  //set serial that is for user.
            model.setText(na); //set model for user.
            ContentValues cv = new ContentValues();
            cv.put("serial_no", serialno);
            cv.put("model_id", "NA");
            cv.put("model", "NA");
            model_id = "NA";
        }

        Toast.makeText(this, "SerialUpdate", Toast.LENGTH_SHORT).show();
    }
*/


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        IntentResult intentResult = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);

        if(requestCode== Constant.REFRESH_INSTALLATION){
            setResult(Constant.REFRESH_INSTALLATION, data);
            finish();
        }

        if (requestCode == 207 && resultCode == RESULT_OK) {

            Intent resultIntent = new Intent();

            resultIntent.putExtra(
                    "result_data",
                    data.getStringExtra("result_data")
            );

            setResult(RESULT_OK, resultIntent);
            finish();
        }

        if (requestCode== Constant.PENDING_RETURN) {
            if(resultCode==Constant.PENDING_RETURN){
                Toast.makeText(this, "Payment Successful...", Toast.LENGTH_SHORT).show();

                showPaymentGatewayBtn(false);
                viewModel.getPaymentStatus(installationModel.getJob_no());
            }
            else if(resultCode==Constant.PAY_FAILED){
                isPaymentStatusSuccessful = false;
                PaymentLayoutAndOptionValidation(PaymentStatus.PAYMENT_FAILED,false);
            }
            else{
                isPaymentStatusSuccessful = false;
                PaymentLayoutAndOptionValidation(PaymentStatus.PAYMENT_EXPIRE,false);
            }

        }


        if (resultCode == Constant.RETURN_PENDING_LIST) {
            Intent resultIntent = new Intent();
            setResult(Constant.REFRESH_INSTALLATION, resultIntent);
            finish();
        }

      /*  if (intentResult != null) {
            if (intentResult.getContents() != null) {
                if (myAlert != null) {
                    myAlert.setScannedSerialNumber(intentResult.getContents());
                }
                String path = data.getStringExtra("SCAN_RESULT_IMAGE_PATH");
                println(path + "--Activity result content is ok" + data.getStringExtra("SCAN_RESULT_FORMAT"));
            } else {
                println("Activity getContents is null");
            }
        } else {
            println("Activity Intent is null");
        }*/

        Log.d("requestCode:", "onActivityResult:" + requestCode);
        switch (requestCode) {
            // Check for the integer request code originally supplied to startResolutionForResult().
            case GPSTracker.REQUEST_CHECK_SETTINGS:
                switch (resultCode) {
                    case Activity.RESULT_OK:
                        Log.d("TAG", "User agreed to make required location settings changes.");
                        gpsTracker.startLocationUpdates();
                        break;
                    case Activity.RESULT_CANCELED:
                        Log.d("TAG", "User chose not to make required location settings changes.");
                        if (pd.isShowing()) {
                            pd.dismiss();
                        }
                        break;
                }
                break;
        }
        if (requestCode != GPSTracker.REQUEST_CHECK_SETTINGS && resultCode != Activity.RESULT_CANCELED) {
            switch (requestCode) {

                /*case GPSTracker.REQUEST_CHECK_SETTINGS:

                    switch (resultCode) {

                        case Activity.RESULT_OK:
                            Log.d("TAG", "User agreed to make required location settings changes.");
                            Log.d("response", "11");
                            gpsTracker.startLocationUpdates();
                            break;
                        case Activity.RESULT_CANCELED:

                            Log.d("TAG", "User chose not to make required location settings changes.");
                            Log.d("response", "12");
                            if (pd.isShowing()) {
                                pd.dismiss();
                                Log.d("response", "13");
                            }

                            break;
                    }
                    break;*/
                case 0:
                    String path1 = ImagePath1;
                    file = new File(path1);
                    Log.d("TAG", "onActivityResultIP1: " + ImagePath1);
                    Log.d("TAG", "onActivityResultP1: " + path1);
                    scanFile(path1);
                    Bitmap bitmap;
                    BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
                    bitmap = BitmapFactory.decodeFile(file.getAbsolutePath(),
                            bitmapOptions);
                    //Reducing file size by reducing image quality by Sudhakar 23August 2018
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
                    captureImage.setImageBitmap(bitmap);
                    BitmapFactory.Options bitmapOptions111 = new BitmapFactory.Options();
                    Bitmap bitmap111;
                    bitmap111 = BitmapFactory.decodeFile(file.getAbsolutePath(),
                            bitmapOptions111);
                    Log.d("TAG", "ResultSignImgPath: +" + file.getAbsolutePath());
                    bitmap111 = Shrinkmethod(file.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    bitmap111.compress(Bitmap.CompressFormat.PNG, 90, stream);
                    byte[] byte_arr = stream.toByteArray();
                    // Encode Image to String
                    encodedStr1 = Base64.encodeToString(byte_arr, 0);
                    Log.d("TAG", "onActEncodedStr1 " + encodedStr1);
                    String fileNameSegments[] = file.getAbsolutePath().split("/");
                    Log.d("ImageUplaodInstall", "path:" + file.getAbsolutePath());
                    fileName1 = file.getAbsolutePath().substring(file.getAbsolutePath().lastIndexOf("/") + 1);
                    Log.d("TAG", "onActFileName1: " + fileName1);
                    ic = true;
                    break;
                case 1:
                    String path2 = ImagePath2;
                    file1 = new File(path2);
                    scanFile(path2);
                    Bitmap bitmap1;
                    BitmapFactory.Options bitmapOptions1 = new BitmapFactory.Options();
                    bitmap1 = BitmapFactory.decodeFile(file1.getAbsolutePath(),
                            bitmapOptions1);
                    //Reducing file size by reducing image quality by Sudhakar 23August 2018
                    FileOutputStream out1 = null;
                    try {
                        out1 = new FileOutputStream(path2);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }
                    bitmap1 = ImageHelper.compressImage(bitmap1, bitmapOptions1, path2);
                    bitmap1.compress(Bitmap.CompressFormat.JPEG, 95, out1);
                    captureImage1.setImageBitmap(bitmap1);
                    BitmapFactory.Options bitmapOptions222 = new BitmapFactory.Options();
                    Bitmap bitmap222;
                    bitmap222 = BitmapFactory.decodeFile(file1.getAbsolutePath(),
                            bitmapOptions222);
                    Log.d("TAG", "ResultSignImgPath: +" + file1.getAbsolutePath());
                    bitmap222 = Shrinkmethod(file1.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream2 = new ByteArrayOutputStream();
                    bitmap222.compress(Bitmap.CompressFormat.PNG, 90, stream2);
                    byte[] byte_arr2 = stream2.toByteArray();
                    // Encode Image to String
                    encodedStr2 = Base64.encodeToString(byte_arr2, 0);
                    Log.d("TAG", "onActEncodedStr1 " + encodedStr1);
                    String fileNameSegments2[] = file1.getAbsolutePath().split("/");
                    Log.d("ImageUplaodInstall", "path:" + file1.getAbsolutePath());
                    fileName2 = file1.getAbsolutePath().substring(file1.getAbsolutePath().lastIndexOf("/") + 1);
                    Log.d("TAG", "onActFileName1: " + fileName2);
                    ic1 = true;
                    break;
                case 2:
                    String path3 = ImagePath3;
                    file2 = new File(path3);
                    scanFile(path3);
                    Bitmap bitmap2;
                    BitmapFactory.Options bitmapOptions2 = new BitmapFactory.Options();
                    bitmap2 = BitmapFactory.decodeFile(file2.getAbsolutePath(),
                            bitmapOptions2);
                    //Reducing file size by reducing image quality by Sudhakar 23August 2018
                    FileOutputStream out2 = null;
                    try {
                        out2 = new FileOutputStream(path3);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }
                    bitmap2 = ImageHelper.compressImage(bitmap2, bitmapOptions2, path3);
                    bitmap2.compress(Bitmap.CompressFormat.JPEG, 95, out2);
                    captureImage2.setImageBitmap(bitmap2);
                    BitmapFactory.Options bitmapOptions333 = new BitmapFactory.Options();
                    Bitmap bitmap333;
                    bitmap333 = BitmapFactory.decodeFile(file2.getAbsolutePath(),
                            bitmapOptions333);
                    Log.d("TAG", "ResultSignImgPath: +" + file2.getAbsolutePath());
                    bitmap333 = Shrinkmethod(file2.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream3 = new ByteArrayOutputStream();
                    bitmap333.compress(Bitmap.CompressFormat.PNG, 90, stream3);
                    byte[] byte_arr3 = stream3.toByteArray();
                    // Encode Image to String
                    encodedStr3 = Base64.encodeToString(byte_arr3, 0);
                    Log.d("TAG", "onActEncodedStr1 " + encodedStr1);
                    String fileNameSegments3[] = file2.getAbsolutePath().split("/");
                    Log.d("ImageUplaodInstall", "path:" + file2.getAbsolutePath());
                    fileName3 = file2.getAbsolutePath().substring(file2.getAbsolutePath().lastIndexOf("/") + 1);
                    Log.d("TAG", "onActFileName1: " + fileName2);
                    ic2 = true;
                    break;
            /*case 3:
                String path4 = ImagePath4;
                file3 = new File(path4);
                scanFile(path4);
                Bitmap bitmap3;
                BitmapFactory.Options bitmapOptions3 = new BitmapFactory.Options();
                bitmap3 = BitmapFactory.decodeFile(file3.getAbsolutePath(), bitmapOptions3);
                //Reducing file size by reducing image quality by Sudhakar 23August 2018
                FileOutputStream out3 = null;
                try {
                    out3 = new FileOutputStream(path4);
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                }
                bitmap3 = ImageHelper.compressImage(bitmap3, bitmapOptions3, path4);
                bitmap3.compress(Bitmap.CompressFormat.JPEG, 95, out3);
                serialNumberSRCIV.setImageBitmap(bitmap3);
                BitmapFactory.Options bitmapOptions444 = new BitmapFactory.Options();
                Bitmap bitmap444;
                bitmap444 = BitmapFactory.decodeFile(file3.getAbsolutePath(),
                        bitmapOptions444);
                Log.d("TAG", "ResultSignImgPath: +" + file3.getAbsolutePath());
                bitmap444 = Shrinkmethod(file3.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream4 = new ByteArrayOutputStream();
                bitmap444.compress(Bitmap.CompressFormat.PNG, 90, stream4);
                byte[] byte_arr4 = stream4.toByteArray();
                // Encode Image to String
                encodedStrSerial = Base64.encodeToString(byte_arr4, 0);
                Log.d("TAG", "onActEncodedStr1 " + encodedStrSerial);
                String fileNameSegments4[] = file3.getAbsolutePath().split("/");
                Log.d("ImageUplaodInstall", "path:" + file3.getAbsolutePath());
                serialFileName = file3.getAbsolutePath().substring(file3.getAbsolutePath().lastIndexOf("/") + 1);
                Log.d("TAG", "onActFileName1: " + serialFileName);
                break;*/
                case 11:
                    if (resultCode == Activity.RESULT_OK) {
                        Uri selectImage = data.getData();
                        try {
                            File mFile = new File(ImagePath1);
                            file = mFile;
                            ImagePath1 = file.getAbsolutePath();
                            InputStream inputStream = getContentResolver().openInputStream(selectImage);
                            Bitmap bitmap11 = BitmapFactory.decodeStream(inputStream);
                            FileOutputStream out11 = new FileOutputStream(ImagePath1);
                            try {
                                String filePath = PathUtil.getPath(this, selectImage);
                                //  encodedMethodImg1(filePath);
                                bitmap11 = ImageHelper.compressImageFromURI(filePath, this);
                            } catch (Exception e) {
                                e.printStackTrace();
                                Log.d("error:", "URISyntaxException");
                                bitmap11 = Utils.scaleBitmap(bitmap11, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }
                            bitmap11.compress(Bitmap.CompressFormat.JPEG, 90, out11);
                            Picasso.get().load(file).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).
                                    centerCrop().into(captureImage);
                            System.out.println("Image is browsed from gallary");
                            bp = bitmap11;
                            ig = true;
                            encodedMethodImg1(ImagePath1);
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
                case 12:
                    if (resultCode == Activity.RESULT_OK) {
                        Uri selectImage1 = data.getData();
                        try {
                            File mFile = new File(ImagePath2);
                            file1 = mFile;
                            ImagePath2 = file1.getAbsolutePath();
                            InputStream inputStream = getContentResolver().openInputStream(selectImage1);
                            Bitmap bitmap12 = BitmapFactory.decodeStream(inputStream);
                            FileOutputStream out12 = new FileOutputStream(ImagePath2);
                            try {
                                String filePath = PathUtil.getPath(this, selectImage1);
//                                encodedMethodImg2(filePath);
                                bitmap12 = ImageHelper.compressImageFromURI(filePath, this);
                            } catch (Exception e) {
                                e.printStackTrace();
                                Log.d("error:", "URISyntaxException");
                                bitmap12 = Utils.scaleBitmap(bitmap12, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }
                            bitmap12.compress(Bitmap.CompressFormat.JPEG, 90, out12);
                            Picasso.get().load(file1).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).
                                    centerCrop().into(captureImage1);
                            System.out.println("Image is browsed from gallary");
                            bp1 = bitmap12;
                            ig1 = true;
                            encodedMethodImg2(ImagePath2);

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
                case 13:
                    if (resultCode == Activity.RESULT_OK) {
                        Uri selectImage3 = data.getData();
                        try {
                            File mFile = new File(ImagePath3);
                            file2 = mFile;
                            ImagePath3 = file2.getAbsolutePath();
                            InputStream inputStream = getContentResolver().openInputStream(selectImage3);
                            Bitmap bitmap13 = BitmapFactory.decodeStream(inputStream);
                            FileOutputStream out13 = new FileOutputStream(ImagePath3);
                            try {
                                String filePath = PathUtil.getPath(this, selectImage3);
                                // encodedMethodImg3 (filePath);
                                bitmap13 = ImageHelper.compressImageFromURI(filePath, this);
                            } catch (Exception e) {
                                e.printStackTrace();
                                Log.d("error:", "URISyntaxException");
                                bitmap13 = Utils.scaleBitmap(bitmap13, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }
                            bitmap13.compress(Bitmap.CompressFormat.JPEG, 90, out13);
                            Picasso.get().load(file2).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).
                                    centerCrop().into(captureImage2);
                            System.out.println("Image is browsed from gallary");
                            bp2 = bitmap13;
                            ig2 = true;
                            encodedMethodImg3(ImagePath3);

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
            }
        }

        if (requestCode == 200 && resultCode != Activity.RESULT_CANCELED) {
            String signatureImagePath = data.getStringExtra("signatureImagePath");
            fileSignature = new File(signatureImagePath);
            scanFile(signatureImagePath);
            Bitmap bitmap;
            BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
            bitmap = BitmapFactory.decodeFile(fileSignature.getAbsolutePath(),
                    bitmapOptions);
            Log.d("TAG", "ResultSignImgPath: +" + fileSignature.getAbsolutePath());
            Bitmap bitmap1 = Shrinkmethod(fileSignature.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 90, stream);
            byte[] byte_arr = stream.toByteArray();
            // Encode Image to String
            encodedProdImg = Base64.encodeToString(byte_arr, 0);
            Log.d("TAG", "onActEncoded " + encodedProdImg);
            String fileNameSegments[] = fileSignature.getAbsolutePath().split("/");
            Log.d("ImageUplaodInstall", "path:" + fileSignature.getAbsolutePath());
            fileName = fileSignature.getAbsolutePath().substring(fileSignature.getAbsolutePath().lastIndexOf("/") + 1);
            Log.d("TAG", "onActFileName: " + fileName);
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
        } else if (requestCode == 200 && resultCode == Activity.RESULT_CANCELED) {
            Toast.makeText(this, "RESULT_CANCELED", Toast.LENGTH_SHORT).show();
            fileSignature = null;
            signatureImageView.setImageBitmap(null);
        }
    }

    private void encodedMethodImg1(String path) {
        if (path != null) {
            String fileNameSegments[] = path.split("/");
            fileName1 = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();

                bitmap.compress(Bitmap.CompressFormat.PNG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                // Encode Image to String
                encodedStr1 = Base64.encodeToString(byte_arr, 0);
                Log.d("image_check", "EncodeGal1 :" + encodedStr1);
                Log.d("TAG", "galFileName1 : " + fileName1);
            } else {
                encodedStr1 = null;
                Log.d("image_check", " null SendImageToencodedProdImg: " + encodedStr1);
            }
        } else {
            fileName1 = null;
            encodedStr1 = null;
        }
    }

    private void encodedMethodImg2(String path) {
        if (path != null) {
            String fileNameSegments[] = path.split("/");
            fileName2 = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();

                bitmap.compress(Bitmap.CompressFormat.PNG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                // Encode Image to String
                encodedStr2 = Base64.encodeToString(byte_arr, 0);
                Log.d("image_check", "EncodeGal2 :" + encodedStr2);
                Log.d("TAG", "galFileName2 : " + fileName2);
            } else {
                encodedStr2 = null;
                Log.d("image_check", " null SendImageToencodedProdImg: " + encodedStr2);
            }
        } else {
            fileName2 = null;
            encodedStr2 = null;
        }
    }

    private void encodedMethodImg3(String path) {
        if (path != null) {
            String fileNameSegments[] = path.split("/");
            fileName3 = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();

                bitmap.compress(Bitmap.CompressFormat.PNG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                // Encode Image to String
                encodedStr3 = Base64.encodeToString(byte_arr, 0);
                Log.d("image_check", "EncodeGal3 :" + encodedStr3);
                Log.d("TAG", "galFileName3 : " + fileName3);
            } else {
                encodedStr3 = null;
                Log.d("image_check", " null SendImageToencodedProdImg: " + encodedStr3);
            }
        } else {
            fileName3 = null;
            encodedStr3 = null;
        }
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

    private void scanFile(String file) {

        MediaScannerConnection.scanFile(this,
                new String[]{file}, null,
                (path, uri) -> {
                    Log.i("ExternalStorage", "Scanned " + path + ":");
                    Log.i("ExternalStorage", "-> uri=" + uri);
                });
    }

   /* @Override
    public void onClickScan() {

        scanBarcode();
    }

    @Override
    public void setSerialNumberImgMandatory(boolean isMandatory) {
        this.flagSerialNumberImageMandatory = isMandatory;
    }*/

    private void scanBarcode() {

        IntentIntegrator intentIntegrator = new IntentIntegrator(this);
        intentIntegrator.setPrompt("");
        intentIntegrator.setCameraId(0);
        intentIntegrator.setBeepEnabled(true);
        intentIntegrator.setCaptureActivity(BarcodePortrait.class);
        intentIntegrator.initiateScan(IntentIntegrator.ALL_CODE_TYPES);
    }

    private void getAttendanceStatus() {

        try {
            if (NetUtils.checkConnection(this)) {
                pdm = new ProgressDialogHandler(this);
                pdm.show();
                attendence_status();
            } else {
                Toast.makeText(this, "Connect to internet ...!!!", Toast.LENGTH_SHORT).show();
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        finish();
                    }
                }, 1000);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void attendence_status() {

        String id = sharedPrefs.getEngId();
        String URL = SharedPere.Companion.getBaseUrl() + WebApi.GET_ATTENDANCE_REPORT + getCurrentDate() + "&to=" + getCurrentDate() + "&eng_id=" + id;
        Log.d("TAG", "attendence_status: " + URL);
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(URL, response -> {
            String resp = response.toString();
            System.out.println("resopnse --- >" + resp);
            pdm.hide();
            parseData(response);
        }, error -> {
        });
        requestQueue.add(jsonArrayRequest);
    }

    private void parseData(JSONArray jsonArray) {

        Log.d("response", "attendance response:" + jsonArray);
        try {
            if (jsonArray.length() > 0) {
                String status_in = "", status_out = "";
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = (JSONObject) jsonArray.get(i);
                    status_in = jsonObject.getString("status_in");
                    status_out = jsonObject.getString("status_out");
                }
                if (status_in.isEmpty()) {
                    Toast.makeText(getBaseContext(), "Attendance not marked..", Toast.LENGTH_SHORT).show();
                    finish();
                } else {

                }
                if (!status_out.isEmpty()) {
                    Toast.makeText(getBaseContext(), "Attendance marked Out. Can't Edit", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                }
            } else {
                Toast.makeText(getBaseContext(), "Attendance not marked..", Toast.LENGTH_SHORT).show();
                finish();
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Invalid response obtained from server!", Toast.LENGTH_SHORT).show();
        }
    }

    public String getCurrentDate() {

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat mdformat = new SimpleDateFormat("yyyy-MM-dd");
        return mdformat.format(calendar.getTime());
    }

    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {
        if (apiNumber == 1) {
            parseInstallationPostResponse(response.toString());
        } else if (apiNumber == 2) {
            parseInstallationDetails(response.toString());
        } else if (apiNumber == 3) {
            parseRepairStatus(response.toString());
        } else if (apiNumber == 4) {
            parseCloseReason(response.toString());
        } else if (apiNumber == 5) {
            //parseReqReason (response.toString ());
            parsePendingReason(response.toString());
        } else if (apiNumber == 6) {
            parsePartConsumeListResponse(response.toString());
        } else if (apiNumber == 7) {
            updateCancelResponse(response);
        }
    }


    ArrayList<CancelReasonModel> cancelList = new ArrayList<>();
    private Spinner cancel_reason;
    private LinearLayout cancelReasonLay;

    private void updateCancelResponse(JSONArray response) {
        cancelList.clear();
        CancelReasonModel cancelReasonModel = new CancelReasonModel();
        cancelReasonModel.setName("Please Select");
        cancelReasonModel.setId("");
        cancelList.add(0, cancelReasonModel);
        try {

            if (response.length() != 0) {
                for (int i = 0; i < response.length(); i++) {
                    JSONObject obj = (JSONObject) response.get(i);
                    String reason = obj.has("name") ? obj.getString("name") : "";
                    String id = obj.has("id") ? obj.getString("id") : "";
                    CancelReasonModel model = new CancelReasonModel();
                    model.setName(reason);
                    model.setId(id);
                    cancelList.add(model);
                }

                ArrayAdapter<CancelReasonModel> cancelAdapter = new ArrayAdapter<>(this, R.layout.spinnertext, cancelList);
                cancelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                cancel_reason.setAdapter(cancelAdapter);
            }
        } catch (JSONException e) {
            Toast.makeText(this, "Response Json Error" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void parsePartConsumeListResponse(String response) {

        partConsumeList = new ArrayList<>();
        partConsumeList.add(0, new Stock("", "Please Select"));
        try {
            JSONArray jsonArray = new JSONArray(response);
            if (jsonArray.length() != 0) {
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = (JSONObject) jsonArray.get(i);
                    Stock partMaster = new Stock();
                    partMaster.setPartcode(obj.getString("partcode"));
                    partMaster.setPartname(obj.getString("partname"));
                    partConsumeList.add(partMaster);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void parseReqReason(String jsonArray) {

        Log.d("TAG", "parseReqReason: " + jsonArray);
        reqReasonList1 = new ArrayList<>();
        reqReasonList1.add(0, new RequestReasonModel("", "Please Select"));
        try {
            JSONArray arr = new JSONArray(jsonArray);
            System.out.println(arr.length());
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = (JSONObject) arr.get(i);
                RequestReasonModel repairStatusModel = new RequestReasonModel();
                repairStatusModel.setId(obj.getString("id"));
                repairStatusModel.setReason(obj.getString("reason"));
                reqReasonList1.add(repairStatusModel);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        reqReasonAdapter1 = new ArrayAdapter<>(this, R.layout.spinnertext, reqReasonList1);
        reqReasonAdapter1.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        pending_reason.setAdapter(reqReasonAdapter1);
    }

    private void parsePendingReason(String jsonArray) {

        reqReasonList = new ArrayList<>();
        reqReasonList.add(0, new InstaPendingReasonModel("", "Please Select"));
        try {
            JSONArray arr = new JSONArray(jsonArray);
            System.out.println(arr.length());
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = (JSONObject) arr.get(i);
                InstaPendingReasonModel repairStatusModel = new InstaPendingReasonModel();
                repairStatusModel.setId(obj.getString("id"));
                repairStatusModel.setReason(obj.getString("name"));
                reqReasonList.add(repairStatusModel);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        reqReasonAdapter = new ArrayAdapter<>(this, R.layout.spinnertext, reqReasonList);
        reqReasonAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        pending_reason.setAdapter(reqReasonAdapter);

    }

    private void parseCloseReason(String jsonArray) {

        closeReasonList = new ArrayList<>();
        closeReasonList.add(0, "Please Select");

        try {
            JSONArray arr = new JSONArray(jsonArray);
            System.out.println(arr.length());
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = (JSONObject) arr.get(i);
                closeReasonList.add(obj.getString("reason"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        closeReasonAdapter = new ArrayAdapter<>(this, R.layout.spinnertext, closeReasonList);
        closeReasonAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        closeReason.setAdapter(closeReasonAdapter);
    }

    private void parseRepairStatus(String jsonArray) {
        repairStatusList = new ArrayList<>();
        repairStatusList.add(0, new RepairStatusModel("", "Please Select"));
        try {
            JSONArray arr = new JSONArray(jsonArray);
            System.out.println(arr.length());
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = (JSONObject) arr.get(i);
                RepairStatusModel repairStatusModel = new RepairStatusModel();
                repairStatusModel.setId(obj.getString("id"));
                repairStatusModel.setStatus_id(obj.getString("status_id"));
                repairStatusModel.setStatus(obj.getString("status"));

                if(installationModel.getAllow_serial_change().equalsIgnoreCase("True") && repairStatusModel.getStatus_id().equalsIgnoreCase("48")) {
                    //
                }
                if (!installationModel.getSr_appr_jobwise().equalsIgnoreCase("Y") && repairStatusModel.getStatus_id().equalsIgnoreCase("48")) {
                    //
                }/*if((installationModel.getAllow_serial_change().equalsIgnoreCase("True") ||  )&& repairStatusModel.getStatus_id().equalsIgnoreCase("48")){
                   //
                }*/ else {
                    repairStatusList.add(repairStatusModel);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        statusAdapter = new ArrayAdapter<>(this, R.layout.spinnertext, repairStatusList);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        status.setAdapter(statusAdapter);
    }

    private boolean isTypeEnterpriseOrCorporate() {
        return installationModel.getCustomer_type().equalsIgnoreCase(Constant.ENTERPRISE_TYPE) || installationModel.getCustomer_type().equalsIgnoreCase(Constant.Corporate_TYPE);
    }

    private void parseInstallationDetails(String jsonArray) {

        try {
            JSONArray arr = new JSONArray(jsonArray);
            System.out.println(arr.length());
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = (JSONObject) arr.get(i);
                installationModel = new InstallationModel();
                installationModel.setName(obj.get("name").toString());
                installationModel.setCust_city(obj.get("cust_city").toString());
                installationModel.setInstallation_cat(obj.get("installation_cat").toString());
                installationModel.setAllow_serial_change(obj.get("allow_serial_change").toString());
                eng_name.setText(obj.get("name").toString());
                installationModel.setCust_id(obj.get("customer_id").toString());
                customer_id.setText(obj.get("customer_id").toString());
                installationModel.setDate_intallation(obj.get("installation_date").toString());
                installation_date.setText(obj.get("installation_date").toString());
                installationModel.setSerial_no(obj.get("serial_no").toString());
                serial_no.setText(obj.get("serial_no").toString());
                installationModel.setProduct_name(obj.get("product_name").toString());
                product_name.setText(obj.get("product_name").toString());
                installationModel.setProduct_id(obj.getString("product_id"));
                installationModel.setModelname(obj.get("model").toString());
                installationModel.setSr_appr_jobwise(obj.get("sr_appr_jobwise").toString());
                model.setText(obj.get("model").toString());
                installationModel.setModel_id(obj.get("model_id").toString());
                installationModel.setWarrantyStatus(obj.getString("warranty_status"));
                //pending_reason.setText(obj.get("pending_reason").toString());
                date_installation.setText(Utils.getCurrentDate());
                //proposed_date_of_installation.setText(obj.get("proposed_install_date").toString());
                customer_address1.setText(obj.get("address1").toString());
                installationModel.setAddress1(obj.get("address1").toString());
                //customer_address2.setText(obj.get("address2").toString());
                customer_city.setText(obj.get("city").toString());
                installationModel.setCity(obj.get("city").toString());
                installationModel.setPincode(obj.get("pincode").toString());
                customer_state.setText(obj.get("state").toString());
                installationModel.setState(obj.get("state").toString());
                customer_mobile.setText(obj.get("contact_no").toString());
                installationModel.setContact_no(obj.get("contact_no").toString());
                installationModel.setJob_no(obj.get("job_no").toString());
                installation_no.setText(obj.get("job_no").toString());
                installationModel.setInstallation_no(obj.get("job_no").toString());
                installationModel.setRejection_reason(obj.get("rejection_reason").toString());
                installationModel.setRejection_reason_date_time(obj.get("rejection_reason_date_time").toString());
                installationModel.setFrt_flag(obj.get("frt_flag").toString());
                installationModel.setSr_validate_status(obj.has("sr_validate_status") ? obj.getString("sr_validate_status") : "");
                installationModel.setInstallation_type(obj.has("installation_type") ? obj.getString("installation_type") : "");
                installationModel.setSr_prd_reg_type(obj.has("sr_prd_reg_type") ? obj.getString("sr_prd_reg_type") : "");
                installationModel.setService_charge(obj.has("service_charge") ? obj.getString("service_charge") : "");
                installationModel.setService_charge_ext(obj.has("service_charge_ext") ? obj.getString("service_charge_ext") : "");
                installationModel.setCustomer_type(obj.has("customer_type") ? obj.getString("customer_type") : "");
                installationModel.setCust_gst(obj.has("cust_gst") && !obj.isNull("cust_gst")? obj.getString("cust_gst") : "");

                installationModel.setWhatsapp_no_flag(obj.has("whatsapp_no_flag") && !obj.isNull("whatsapp_no_flag") ? obj.getString("whatsapp_no_flag") : "");
                installationModel.setWhatsapp_no(obj.has("whatsapp_no") && !obj.isNull("whatsapp_no") ? obj.getString("whatsapp_no") : "");


                if(isLithiumBuild()){
                    whatsAppSpinnerLty2.setVisibility(VISIBLE);
                    initWhatsappSpinner();
                }else{
                    whatsAppSpinnerLty2.setVisibility(GONE);
                }


                binding.pincodeEd.setText(installationModel.getPincode());
                binding.gstConfirm.setEnabled(false);
                if(!installationModel.getCust_gst().isEmpty()){

                    binding.originalGstTv.setText(installationModel.getCust_gst());
                    binding.originalGstTv.setTextColor(getResources().getColor(R.color.black,null));

                    if(installationModel.getCust_gst().length()==15){
                        binding.editAddress.setEnabled(false);
                        binding.editAddress.setBackground(getResources().getDrawable(R.drawable.grey_circle,null));

                        binding.editName.setEnabled(false);
                        binding.editName.setBackground(getResources().getDrawable(R.drawable.grey_circle,null));
                    }

                }

                binding.customerCatgry.setText(installationModel.getCustomer_type());

                if(installationModel.getService_charge().isEmpty()){
                    binding.serviceChargeLay.setVisibility(GONE);
                }else{
                    binding.serviceChargeLay.setVisibility(VISIBLE);
                    setFinalTotalAmt(installationModel.getService_charge());
                }

                findPincodeBtnVisibility();
                binding.instalCategry.setText(installationModel.getInstallation_cat());

                if (!(obj.has("sr_appr_date_time") ? obj.getString("sr_appr_date_time") : "").equalsIgnoreCase("")) {
                    binding.lytApprovalDataTime.setVisibility(VISIBLE);
                    binding.srApprovalTime.setText(obj.getString("sr_appr_date_time"));
                } else {
                    binding.lytApprovalDataTime.setVisibility(View.GONE);
                }

                if(installationModel.getSr_prd_reg_type().equalsIgnoreCase(getResources().getString(R.string.PapperlessWarrantyApproval))){
                    binding.otherImgEdit.setVisibility(VISIBLE);
                }else{
                    binding.otherImgEdit.setVisibility(GONE);
                }

                String sr_appr_by = (obj.has("sr_appr_by") ? obj.getString("sr_appr_by") : "");

                if (installationModel.getSr_validate_status().equalsIgnoreCase("Pending")) {
                    binding.srValidateStatus.setText(installationModel.getSr_validate_status());
                } else {
                    if (sr_appr_by.isEmpty()) {
                        binding.srValidateStatus.setText(installationModel.getSr_validate_status());
                    } else {
                        binding.srValidateStatus.setText(sr_appr_by);
                    }
                }

                if (installationModel.getRejection_reason().isEmpty() && installationModel.getRejection_reason_date_time().isEmpty()) {
                    binding.rejectionReasonLty.setVisibility(GONE);
                } else {
                    binding.rejectionReasonLty.setVisibility(VISIBLE);
                    binding.rejectionReason.setText(installationModel.getRejection_reason());
                    binding.rejectionReasonDateTime.setText(installationModel.getRejection_reason_date_time());
                }

                if (installationModel.getAllow_serial_change().equalsIgnoreCase("False")) {
                    binding.alert.setVisibility(GONE);
                } else {
                    binding.alert.setVisibility(VISIBLE);
                }

                /*Call Done Visiable */
                if (installationModel.getFrt_flag().equalsIgnoreCase("Y")) {
                    binding.PHONESave.setVisibility(GONE);
                } else {
                    binding.PHONESave.setVisibility(VISIBLE);
                }

                if (installationModel.getName().equalsIgnoreCase(Constant.FRT_EDITABLE)) {
                    binding.editName.setVisibility(VISIBLE);
                }/*else if(installationModel.getName().equalsIgnoreCase(Constant.REGISTER_CUSTOMER)){
                    binding.editName.setVisibility(VISIBLE);
                }*/ else {
                    binding.editName.setVisibility(GONE);
                }


                dopTextView.setText(obj.get("dop").toString());
                installationModel.setDop(obj.get("dop").toString());
                installationModel.setC_type(obj.getString("c_type"));
                installationModel.setScm(obj.optString("scm", ""));
                installationModel.setScm2(obj.optString("scm2", ""));
                installationModel.setScm3(obj.optString("scm3", ""));

                dataSyncService.getMethod(SharedPere.Companion.getBaseUrl() + WebApi.GET_ENG_STOCK + sharedPrefs.getEngId(), 6);

                validateFromServer(installationModel.getSerial_no());
                viewModel.getPartnerType(installationModel.getPincode());

                dataSyncService.getMethod(SharedPere.Companion.getBaseUrl() + WebApi.REPAIR_STATUS_INSTALLATION, 3);
                if(viewModel.isPaymentBuild()){
                    viewModel.getPaymentStatus(installationModel.getJob_no());
                }

                CustomerTypeValidation(false);

                viewModel.getBankNameList();
            }
        }
        catch (JSONException e) {
            Toast.makeText(getApplicationContext(), "Response Json Error" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void parseInstallationPostResponse(String jsonArray) {
        Log.d("TAG", "parseInstallationPostResponse: " + jsonArray);
        try {
            JSONArray arr = new JSONArray(jsonArray);
            System.out.println(arr.length());
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = (JSONObject) arr.get(i);
                System.out.println(obj.get("id"));
                System.out.println(obj.get("status"));
                if (obj.get("status").toString().equalsIgnoreCase("yes")) {
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), "Response Json Error" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onAPIError(int apiNumber, VolleyError error) {
        if (apiNumber == 1) {
            parseInstallationPostResponse("[]");
        } else if (apiNumber == 2) {
            parseInstallationDetails("[]");
        } else if (apiNumber == 3) {
            parseRepairStatus("[]");
        } else if (apiNumber == 4) {
            parseCloseReason("[]");
        } else if (apiNumber == 5) {
            parseReqReason("[]");
        } else if (apiNumber == 6) {
            parsePartConsumeListResponse("[]");
        }
    }


    @Override
    public void onLocationChanged(Location location) {
        if (location != null) {
            if (flagCanUpdateLocation) {
                flagCanUpdateLocation = false;
                jobLocation.setText("Latitude:" + location.getLatitude() + "\nLongitude:" + location.getLongitude());
                Log.d(TAG, "onLocationChanged:" + jobLocation);
                lat = location.getLatitude();
                lon = location.getLongitude();
                revGeocode(location);
                Toast.makeText(getApplicationContext(), "Longitude:" + Double.toString(location.getLatitude()) + "\nLatitude:" + Double.toString(location.getLongitude()), Toast.LENGTH_SHORT).show();
            }
        } else {
            if (pd.isShowing()) {
                pd.dismiss();
            }
            Toast.makeText(getApplicationContext(), "Could not get Location .Please try Again", Toast.LENGTH_SHORT).show();
        }

    }


    private void getCurrentLocation() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                requestPermissions(permsLocation, permsRequestCodeLocation);
            } catch (Exception e) {
                Log.e("Exception", e.toString());
            }
        } else {
            if (NetUtils.checkConnection(getApplicationContext())) {

                gpsTracker.checkLocationSettings();
                flagCanUpdateLocation = true;

            } else {
                Toast.makeText(getApplicationContext(), "Please turn on internet", Toast.LENGTH_LONG).show();
            }
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        try {
            if (requestCode == 401) {

                ACCESS_COARSE_LOCATION = grantResults[0] == PackageManager.PERMISSION_GRANTED;
                ACCESS_FINE_LOCATION = grantResults[1] == PackageManager.PERMISSION_GRANTED;

                if (ACCESS_FINE_LOCATION && ACCESS_COARSE_LOCATION) {

                    if (NetUtils.checkConnection(getApplicationContext())) {

                        //  pd.show();
                        gpsTracker.checkLocationSettings();
                        flagCanUpdateLocation = true;

                      /*  new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                if (pd.isShowing()) {
                                    pd.dismiss();
                                }

                            }
                        }, TIME_INTERVAL);*/

                    } else {
                        Toast.makeText(getApplicationContext(), "Please turn on internet", Toast.LENGTH_LONG).show();
                    }

                } else {
                    Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission not Granted");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }


    private void revGeocode(Location location) {


        new AsyncTask<Void, Void, Void>() {

            String finalAdd = "";

            @Override
            protected void onPreExecute() {
                super.onPreExecute();
            }

            @Override
            protected Void doInBackground(Void... voids) {

                Geocoder geocoder = new Geocoder(InstallationEdit.this, Locale.getDefault());

                if (geocoder.isPresent()) {

                    String add = "";

                    Log.d("location:", "present");

                    try {


                        List<Address> address = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);

                        Log.d("location", "in location listener " + address.size() + address.toString());

                        int i = 0;

                        if (address.size() > 0) {

                            add = address.get(0).getAddressLine(0);

                            Log.d("location:", add);

                            finalAdd = add;


                        }

                    } catch (IOException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }

                } else {

                    Log.d("location:", " not present");

                    /* reverseGeocode(locationTrack.getLatitude(),locationTrack.getLongitude());*/
                    reverseGeocode(location.getLatitude(), location.getLongitude());

                }

                return null;
            }

            @Override
            protected void onPostExecute(Void aVoid) {
                super.onPostExecute(aVoid);
                if (pd.isShowing()) {
                    pd.dismiss();
                }
                if (finalAdd != null && !"".equalsIgnoreCase(finalAdd.trim()))
                    jobLocation.setText(finalAdd);
                jobLocationString = finalAdd;

                getTime();

            }

        }.execute();


    }

    private void reverseGeocode(final double lat, final double longi) {

        RequestQueue queue = Volley.newRequestQueue(this);

       /* String url = "https://maps.googleapis.com/maps/api/geocode/json?latlng=" +
                lat + "," + longi + "&key=AIzaSyDHUUxyCEUkajeD7v6ag5TzMz_DhA1DgpI";*/

        String url = "https://maps.googleapis.com/maps/api/geocode/json?latlng=" +
                lat + "," + longi + "&key=AIzaSyDLkvmH6Ux8dBGErwDUFFzPDVWz35qo9AI";

        new Handler().post(new Runnable() {
            @Override
            public void run() {
                if (pd.isShowing()) {
                    pd.dismiss();
                }
                pd.show();
            }
        });

        JsonObjectRequest js = new JsonObjectRequest(url, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                if (pd != null && pd.isShowing()) {
                    pd.dismiss();
                }
                try {
                    parseJSON(response);
                } catch (JSONException e) {
                    e.printStackTrace();
                    Toast.makeText(InstallationEdit.this,
                            "unable to get location please try later", Toast.LENGTH_SHORT).show();
                }
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {

                try {

                    if (pd != null && pd.isShowing()) {
                        pd.dismiss();
                    }
                    Toast.makeText(InstallationEdit.this,
                            "unable to get location please try later", Toast.LENGTH_SHORT).show();

                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        });

        queue.add(js);
    }


    private void parseJSON(JSONObject response) throws JSONException {

        String status = response.getString("status");

        if (status.equalsIgnoreCase("OK")) {

            JSONArray js = response.getJSONArray("results");
            JSONObject jss = js.getJSONObject(0);
            jobLocationString = jss.getString("formatted_address");
            jobLocation.setText(jobLocationString);
            getTime();
        } else {
            Toast.makeText(InstallationEdit.this,
                    "unable to get location please try later", Toast.LENGTH_SHORT).show();
        }
    }

    private void getTime() {

        RequestQueue queue = Volley.newRequestQueue(this);

        String url = SharedPere.Companion.getBaseUrl() + WebApi.GET_SERVER_DATETIME;
        pd.show();

        JsonArrayRequest js = new JsonArrayRequest(url, response -> {
            if (pd != null && pd.isShowing()) {
                pd.dismiss();
            }
            try {
                JSONObject js1 = response.getJSONObject(0);
                realTimeStr = js1.getString("server_date") + " " + js1.getString("server_time");

                try {

                    if (Utils.isTimeBetweenTwoTime("22:45:00", "00:15:00", js1.getString("server_time"))) {

                        AlertDialog.Builder builder;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            builder = new AlertDialog.Builder(InstallationEdit.this, android.R.style.Theme_Material_Dialog_Alert);
                        } else {
                            builder = new AlertDialog.Builder(InstallationEdit.this);
                        }
                        builder.setTitle("Can not edit.")
                                .setCancelable(false)
                                .setMessage("Current time lies between 10:45 PM to 12:15 AM. Please try after some time.")
                                .setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog, int which) {
                                        // continue with delete
                                        InstallationEdit.this.finish();
                                    }
                                })
                                .setNegativeButton(android.R.string.no, new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog, int which) {
                                        InstallationEdit.this.finish();
                                        // do nothing
                                    }
                                })
                                .setIcon(android.R.drawable.ic_dialog_alert)
                                .show();
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                realTime.setText(realTimeStr);
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(InstallationEdit.this,
                        "unable to get location please try later", Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            if (pd != null && pd.isShowing()) {
                pd.dismiss();
            }
            Toast.makeText(InstallationEdit.this,
                    "unable to get time please try later", Toast.LENGTH_SHORT).show();
        });
        queue.add(js);
        queue.getCache().clear();
    }

    @Override
    public void onConnectionSuspended(int cause) {

    }

    @Override
    public void onConnectionFailed(ConnectionResult result) {

    }

    @Override
    public void onConnected(Bundle connectionHint) {

    }

    @Override
    public void onExecuted(final Location location) {

        if (canGetLocation) {

            canGetLocation = false;

            pd.dismiss();

            lat = location.getLatitude();
            lon = location.getLongitude();

            Log.d(TAG, "onExecuted: " + lat);
            Log.d(TAG, "onExecuted: " + lat);

            //reverseGeocode(lat, lon);
            //revGeocode(location);
        }


    }

    public void onFailed(int failCode) {
        if (pd != null && pd.isShowing()) {
            pd.dismiss();
            Toast.makeText(this, "Unable to get location please try later", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        gpsTracker.onStart();
    }

    IntentFilter filter;

    @Override
    protected void onResume() {

        super.onResume();
        Utils.checkSimValidation(this, sharedPrefs);
        if (gpsTracker != null)
            gpsTracker.onResume();

        try {
            registerReceiver(callDurationReceiver, filter);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    protected void onPause() {
        super.onPause();
        // Stop location updates to save battery, but don't disconnect the GoogleApiClient object.
        gpsTracker.onPause();
    }

    @Override
    protected void onStop() {
        super.onStop();
        gpsTracker.onStop();
    }


    @Override
    protected void onDestroy() {
        try {
            this.unregisterReceiver(callDurationReceiver);
        } catch (Exception e) {
            e.printStackTrace();
        }
        super.onDestroy();

    }


    @Override
    public void updated(String newValue, EditCustomer type) {
        if (newValue != null && !newValue.isEmpty()) {
            if (type.equals(EditCustomer.ADDRESS)) {
                binding.customerAddress1.setText(newValue);
            } else if (type.equals(EditCustomer.NAME)) {
                binding.engName.setText(newValue);
            }

        }
    }

    @Override
    @NotNull
    public InstallEditVM getViewModel() {
        GenericViewModelFactory<InstallEditVM> factory = new GenericViewModelFactory<>(InstallEditVM.class, () -> {
            return  new InstallEditVM(new InstallationUseCase(new CommonRepositoryImp()));
        });
        return new ViewModelProvider(this,factory).get(InstallEditVM.class);
    }

    @Override
    @NotNull
    public InstallationPendingBinding getViewBinding() {
        return InstallationPendingBinding.inflate(getLayoutInflater());
    }

    @Override
    public void onBackPressed() {
        showExitDialog();
    }

    private void showExitDialog() {

        LayoutInflater inflater = (LayoutInflater) getSystemService(LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.exit_logout, null);

        final Dialog dialog = new Dialog(this);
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

}