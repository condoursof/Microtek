package com.csplmrepair.microtek.ui.service.complaints.pending.batteryRepair;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import static com.csplmrepair.microtek.ui.server.ServerNameKt.getToolbarHeading;
import static com.csplmrepair.microtek.ui.server.ServerNameKt.isLithiumBuild;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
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
import android.text.Editable;
import android.text.TextWatcher;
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
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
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
import com.csplmrepair.microtek.BuildConfig;
import com.csplmrepair.imageaccesslib.launcher.ImageAccessPicker;
import com.csplmrepair.imageaccesslib.model.ImageResult;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.MyApplication;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.BatteryPreviewModel;
import com.csplmrepair.microtek.data.model.CancelReasonModel;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;
import com.csplmrepair.microtek.data.model.EngPartnerTypeDistributorModel;
import com.csplmrepair.microtek.data.model.FieldResultModel;
import com.csplmrepair.microtek.data.model.FieldSolutionModel;
import com.csplmrepair.microtek.data.model.NonRecommendedModel;
import com.csplmrepair.microtek.data.model.PartnerLocationModel;
import com.csplmrepair.microtek.data.model.PartnerTypeModel;
import com.csplmrepair.microtek.data.model.PendingReasonModel;
import com.csplmrepair.microtek.data.model.PhysicalConditionModel;
import com.csplmrepair.microtek.data.model.ProblemObserverModel;
import com.csplmrepair.microtek.data.model.RepairStatusModel;
import com.csplmrepair.microtek.data.model.SerialNoModelValidateModel;
import com.csplmrepair.microtek.databinding.ActivityBatteryRepairBinding;
import com.csplmrepair.microtek.ui.service.complaints.pending.inverter.PendingEdit;
import com.csplmrepair.microtek.ui.service.shared.CustomerSignatureActivity;
import com.csplmrepair.microtek.ui.service.shared.batteryinspection.VisualInspectionEditSave;
import com.csplmrepair.microtek.ui.service.shared.batteryinspection.VisualInspectionView;
import com.csplmrepair.microtek.ui.service.shared.batteryinspection.met.TestMethodMet;
import com.csplmrepair.microtek.ui.service.shared.telephonicresolved.presenter.TelephonicResolved;
import com.csplmrepair.microtek.ui.utils.CallDurationReceiver;
import com.csplmrepair.microtek.ui.utils.Constant;
import com.csplmrepair.microtek.ui.utils.DataSingleton;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.DateUtil;
import com.csplmrepair.microtek.ui.utils.DialerHelper;
import com.csplmrepair.microtek.ui.utils.ImageHelper;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.NewSyncCallback;
import com.csplmrepair.microtek.ui.utils.NotifyUserUtils;
import com.csplmrepair.microtek.ui.utils.PathUtil;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.Validate;
import com.csplmrepair.microtek.ui.utils.WebApi;
import com.csplmrepair.microtek.ui.utils.dopvalidation.complaint.SerialValidationActivity;
import com.csplmrepair.microtek.ui.utils.editviews.CusDetailsUpdated;
import com.csplmrepair.microtek.ui.utils.editviews.EditAlert;
import com.csplmrepair.microtek.ui.utils.editviews.EditCustomer;
import com.csplmrepair.microtek.ui.utils.editviews.CusDetailsFromMobileAlert;
import com.csplmrepair.microtek.ui.utils.service.GPSTracker;
import com.csplmrepair.microtek.ui.utils.validation.ValidationManagerKt;
import com.csplmrepair.microtek.ui.utils.validation.ValidationResult;
import com.google.android.gms.common.ConnectionResult;
import com.google.gson.Gson;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.squareup.picasso.MemoryPolicy;
import com.squareup.picasso.Picasso;
import com.toptoche.searchablespinnerlibrary.SearchableSpinner;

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
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class BatteryRepairEdit extends BaseActivity<ActivityBatteryRepairBinding, BatteryRepairEditVM> implements NewSyncCallback,
        GPSTracker.GPSTrackerListener,
        EditAlert.EditListener,
        CusDetailsFromMobileAlert.CustomerRegUpdateListener
{

    private ProgressDialog pd;
    private ConstraintLayout rel_layout;
    private boolean flagSerialNumberImageMandatory = true;
    private CallDurationReceiver callDurationReceiver = new CallDurationReceiver();
    private TextView  rej_reason_tv;
    private LinearLayout rejection_lay,lytApprovalDataTime;
    private SharedPrefs sharedPrefs;
    private PopupWindow pwindo;
    private String complaint_no,product_id,customerId,wtty;
    private DataSync dataSyncService;
    private RequestQueue requestQueue;
    private ComplaintMasterModel complaintMasterModel;
    Bitmap bp = null;
    Bitmap bp1 = null;
    Bitmap bp2 = null;
    Bitmap bp6 = null;
    private SerialNoModelValidateModel.Data data;
    private String manufacturing_date="",primary_sale_date="",secondary_sale_date="",tertiary_sale_date="";
    private ArrayList<PartnerTypeModel> partnerTypeList =new ArrayList<>();
    private final ArrayList<EngPartnerTypeDistributorModel> distributorList =new ArrayList<>();
    Uri picUri1, picUri2, picUri3, picUri4, picUriDigi, p_consume_uri, picUriOther, old_serial_uri;
    String ImagePath1, ImagePath2, ImagePath3, ImagePath18, ImagePath4, ImagePath5, ImagePath6, DigImgPath, p_consume_imagePath, old_serail_imagePath;
    String encodedStr1 = "",batteryEncodedStr1 = "", encodedStr2 = "", encodedStr3="",encodedStr18 = "", encodedStrSerial = "", encodedStrSign = "", digiEncodedStr = "", pconsume_encodedStr = "", other_encodedStr = "", oldSerail_encodedStr = "";
    String fileName1 = "",BatteryIVFile1="", fileName2 = "", fileName3 = "",fileName18 = "", serialFileName = "", signFileName = "", digiFileName = "", pconsume_fileName, fileName6 = "", old_serailFilname = "";
    File file, file1, file2,file18, file3, file4, fileSignature, fileDigi, p_consume_file, old_serial_file;
    private static Bitmap serialimg = null, singImg = null, img_as1 = null,img_as101=null, img_as2 = null, img_as3 = null,img_as18=null, img_other = null;
    private int RESULT_CODE = -1;
    private File folder;
    private String PATH;
    String jobLocationString = "";
    boolean flagCanUpdatePunchLocation = false;
    boolean isCameraSelected=false,isCamera2Selected=false;
    int permsRequestCodeLocationPunch = 402;
    private final ArrayList<PhysicalConditionModel> physicalConditionList =new ArrayList<PhysicalConditionModel>();
    private final ArrayList<PartnerLocationModel> partnerLocationList =new ArrayList<PartnerLocationModel>();
    private final ArrayList<ProblemObserverModel> problemObserverList = new ArrayList<ProblemObserverModel>();
    private final ArrayList<FieldSolutionModel> fieldSolutionList = new ArrayList<FieldSolutionModel>();
    private final ArrayList<CancelReasonModel> cancelReasonList = new ArrayList<CancelReasonModel>();
    private final ArrayList<RepairStatusModel> repairStatusList = new ArrayList<RepairStatusModel>();
    private final ArrayList<FieldResultModel> fieldResultList = new ArrayList<FieldResultModel>();
    private final ArrayList<PendingReasonModel> pendingReasonList= new ArrayList<PendingReasonModel>();
    private IntentFilter filter;
    public static String callDuration, call_jobno;
    private boolean ChargerInstalledFlag=false;
    private BatteryRepairEditVM viewModel;
    private final String CHARGER_INSTALLED_CALLER = "ChargerInstalledDate";
    private final HashSet<String> filedSolutionCode = new HashSet<>();
    private EditText dummyEditText;
    private String cityName = "";
    private final Map<String,String> cityMap=new HashMap<>();
    private  Map<String,Integer> pendingReasonMap;
    private  Map<String,Integer> problemObserverBackupMap;
    private Set<String> problemObserverBackupSet;
    private  String origin="";
    private boolean isPartnerCustomer;
    private boolean isChargerInstalled,isFieldSolutionReplacement;
    private boolean isRepairStatusPending;
    private boolean isScmResend;
    private File batteryImageFile;
    String wtryImagePath="", invImagePath="", chargerInstalImagePath="", OCVImagePath="";
    boolean wtryImageFlag=false, invImageFlag=false, chargerInstalImageFlag=false, OCVImageFlag=false;
    private ActivityBatteryRepairBinding binding;
    private ImageAccessPicker serialPicker, wtyPicker, invoicePicker, chargerPicker, ocvPicker;
    private ImageAccessPicker signaturePicker, batteryPicker, pConsumePicker, oldSerialPicker, digiPicker;
    ArrayAdapter<String> chargerInstalledAdapter;
    List<String> fullList = Arrays.asList("Please Select", "Yes", "No", "Frm INV");
    List<String> filteredListYes = Arrays.asList("Please Select", "Yes", "No");
    String[] permsLocation = {"android.permission.ACCESS_COARSE_LOCATION", "android.permission.ACCESS_FINE_LOCATION"};
    int permsRequestCodeLocation = 401;
    GPSTracker gpsTracker;
    private final Map<String,String> repairStatusMap = new HashMap<>();
    ImageView digiPayCap;
    Boolean digiImgFlag = false;
    boolean flagCanUpdateLocation = false;
    double latitude=0.0, longitude=0.0;
    String  realTimePunchDate = "", realTimePunchTime = "";
    double punchLat, punchLon;
    String  jobLocationStringPunch = "";
    String realTimeStr = "";
    boolean ACCESS_COARSE_LOCATION;
    boolean ACCESS_FINE_LOCATION;
    ArrayList<String> topLidList = new ArrayList<>();
    ArrayList<String> pendingContainerList = new ArrayList<>();
    ArrayList<String> pendingTerminalList = new ArrayList<>();
    ArrayList<String> productUsedInList = new ArrayList<>();

    ArrayList<String> METInstalledList = new ArrayList<>();

    private List<NonRecommendedModel> nonRecommendedModelsList;

    private final ExecutorService executorService= Executors.newSingleThreadExecutor();
    private boolean isDataLoaded = false;

    private String otp= "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setStatusAndNavigation(getBind().main);
        SharedPere.Companion.getInstance(this);

        binding = getBind();


        initIntent();
        initToolbar();

        initView();

        initComponent();
        initLauncher();
        initListener();
        initObserver();
        initSpinnerSelection();
        initWatcher();


        apiCallBeforePunchIn();

    }

    private void initLauncher() {
        serialPicker = new ImageAccessPicker(this, result -> { handleSerialResult(result); return kotlin.Unit.INSTANCE; });
        wtyPicker = new ImageAccessPicker(this, result -> { handleWtyResult(result); return kotlin.Unit.INSTANCE; });
        invoicePicker = new ImageAccessPicker(this, result -> { handleInvoiceResult(result); return kotlin.Unit.INSTANCE; });
        chargerPicker = new ImageAccessPicker(this, result -> { handleChargerResult(result); return kotlin.Unit.INSTANCE; });
        ocvPicker = new ImageAccessPicker(this, result -> { handleOcvResult(result); return kotlin.Unit.INSTANCE; });
        signaturePicker = new ImageAccessPicker(this, result -> { handleSignatureResult(result); return kotlin.Unit.INSTANCE; });
        batteryPicker = new ImageAccessPicker(this, result -> { handleBatteryResult(result); return kotlin.Unit.INSTANCE; });
        pConsumePicker = new ImageAccessPicker(this, result -> { handlePConsumeResult(result); return kotlin.Unit.INSTANCE; });
        oldSerialPicker = new ImageAccessPicker(this, result -> { handleOldSerialResult(result); return kotlin.Unit.INSTANCE; });
        digiPicker = new ImageAccessPicker(this, result -> { handleDigiResult(result); return kotlin.Unit.INSTANCE; });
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
                } catch (FileNotFoundException e) { e.printStackTrace(); }
                bitmap3 = ImageHelper.compressImage(bitmap3, bitmapOptions3, ImagePath4);
                bitmap3.compress(Bitmap.CompressFormat.JPEG, 95, out3);
                if (serialNumberImageView != null) {
                    serialNumberImageView.setImageBitmap(bitmap3);
                    flagSerialNumberImageMandatory=false;
                }
                serialimg = bitmap3;
                Bitmap bitmap444 = Shrinkmethod(file3.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream4 = new ByteArrayOutputStream();
                bitmap444.compress(Bitmap.CompressFormat.PNG, 90, stream4);
                byte[] byte_arr4 = stream4.toByteArray();
                encodedStrSerial = Base64.encodeToString(byte_arr4, 0);
                serialFileName = file3.getAbsolutePath().substring(file3.getAbsolutePath().lastIndexOf("/") + 1);
            }
        }
    }

    private void handleWtyResult(ImageResult result) {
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
                } catch (FileNotFoundException e) { e.printStackTrace(); }
                bitmap = ImageHelper.compressImage(bitmap, bitmapOptions, ImagePath1);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out);
                if (binding != null && binding.batteryImage1 != null) {
                    binding.batteryImage1.setImageBitmap(bitmap);
                    wtryImageFlag = true;
                }
                img_as1 = bitmap;
                Bitmap bitmap111 = Shrinkmethod(file.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap111.compress(Bitmap.CompressFormat.PNG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                encodedStr1 = Base64.encodeToString(byte_arr, 0);
                fileName1 = file.getAbsolutePath().substring(file.getAbsolutePath().lastIndexOf("/") + 1);
            }
        }
    }

    private void handleInvoiceResult(ImageResult result) {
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
                } catch (FileNotFoundException e) { e.printStackTrace(); }
                bitmap1 = ImageHelper.compressImage(bitmap1, bitmapOptions1, ImagePath2);
                bitmap1.compress(Bitmap.CompressFormat.JPEG, 95, out1);
                if (binding != null && binding.batteryImage2 != null) binding.batteryImage2.setImageBitmap(bitmap1);
                img_as2 = bitmap1;
                Bitmap bitmap222 = Shrinkmethod(file1.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream2 = new ByteArrayOutputStream();
                bitmap222.compress(Bitmap.CompressFormat.PNG, 90, stream2);
                byte[] byte_arr2 = stream2.toByteArray();
                encodedStr2 = Base64.encodeToString(byte_arr2, 0);
                fileName2 = file1.getAbsolutePath().substring(file1.getAbsolutePath().lastIndexOf("/") + 1);
            }
        }
    }

    private void handleChargerResult(ImageResult result) {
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
                } catch (FileNotFoundException e) { e.printStackTrace(); }
                bitmap2 = ImageHelper.compressImage(bitmap2, bitmapOptions2, ImagePath3);
                bitmap2.compress(Bitmap.CompressFormat.JPEG, 95, out2);
                if (binding != null && binding.batteryImage3 != null) binding.batteryImage3.setImageBitmap(bitmap2);
                img_as3 = bitmap2;
                Bitmap bitmap333 = Shrinkmethod(file2.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream3 = new ByteArrayOutputStream();
                bitmap333.compress(Bitmap.CompressFormat.PNG, 90, stream3);
                byte[] byte_arr3 = stream3.toByteArray();
                encodedStr3 = Base64.encodeToString(byte_arr3, 0);
                fileName3 = file2.getAbsolutePath().substring(file2.getAbsolutePath().lastIndexOf("/") + 1);
            }
        }
    }

    private void handleOcvResult(ImageResult result) {
        if (result != null) {
            file18 = result.asFileBlocking(this);
            if (file18 != null) {
                ImagePath18 = file18.getAbsolutePath();
                scanFile(ImagePath18);
                BitmapFactory.Options bitmapOptions18 = new BitmapFactory.Options();
                Bitmap bitmap18 = BitmapFactory.decodeFile(file18.getAbsolutePath(), bitmapOptions18);
                FileOutputStream out18 = null;
                try {
                    out18 = new FileOutputStream(ImagePath18);
                } catch (FileNotFoundException e) { e.printStackTrace(); }
                bitmap18 = ImageHelper.compressImage(bitmap18, bitmapOptions18, ImagePath18);
                bitmap18.compress(Bitmap.CompressFormat.JPEG, 95, out18);
                if (binding != null && binding.batteryImage4 != null) binding.batteryImage4.setImageBitmap(bitmap18);
                img_as18 = bitmap18;
                Bitmap bitmap1818 = Shrinkmethod(file18.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream18 = new ByteArrayOutputStream();
                bitmap1818.compress(Bitmap.CompressFormat.PNG, 90, stream18);
                byte[] byte_arr18 = stream18.toByteArray();
                encodedStr18 = Base64.encodeToString(byte_arr18, 0);
                fileName18 = file18.getAbsolutePath().substring(file18.getAbsolutePath().lastIndexOf("/") + 1);
            }
        }
    }

    private void handleSignatureResult(ImageResult result) {
        if (result != null) {
            fileSignature = result.asFileBlocking(this);
            if (fileSignature != null) {
                scanFile(fileSignature.getAbsolutePath());
                BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
                Bitmap bitmap = BitmapFactory.decodeFile(fileSignature.getAbsolutePath(), bitmapOptions);
                FileOutputStream out = null;
                try {
                    out = new FileOutputStream(fileSignature.getAbsolutePath());
                } catch (FileNotFoundException e) { e.printStackTrace(); }
                bitmap = ImageHelper.compressImage(bitmap, bitmapOptions, fileSignature.getAbsolutePath());
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out);
                if (signatureImageView != null) signatureImageView.setImageBitmap(bitmap);
                singImg = bitmap;
                Bitmap bitmap555 = Shrinkmethod(fileSignature.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream5 = new ByteArrayOutputStream();
                bitmap555.compress(Bitmap.CompressFormat.PNG, 90, stream5);
                byte[] byte_arr5 = stream5.toByteArray();
                encodedStrSign = Base64.encodeToString(byte_arr5, 0);
                signFileName = fileSignature.getAbsolutePath().substring(fileSignature.getAbsolutePath().lastIndexOf("/") + 1);
            }
        }
    }

    private void handleBatteryResult(ImageResult result) {
        if (result != null) {
            file4 = result.asFileBlocking(this);
            if (file4 != null) {
                ImagePath6 = file4.getAbsolutePath();
                scanFile(ImagePath6);
                BitmapFactory.Options bitmapOptions4 = new BitmapFactory.Options();
                Bitmap bitmap4 = BitmapFactory.decodeFile(file4.getAbsolutePath(), bitmapOptions4);
                FileOutputStream out4 = null;
                try {
                    out4 = new FileOutputStream(ImagePath6);
                } catch (FileNotFoundException e) { e.printStackTrace(); }
                bitmap4 = ImageHelper.compressImage(bitmap4, bitmapOptions4, ImagePath6);
                bitmap4.compress(Bitmap.CompressFormat.JPEG, 95, out4);
                if (binding != null && binding.batteryImageViewIV != null) binding.batteryImageViewIV.setImageBitmap(bitmap4);
                img_other = bitmap4;
                Bitmap bitmap666 = Shrinkmethod(file4.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream6 = new ByteArrayOutputStream();
                bitmap666.compress(Bitmap.CompressFormat.PNG, 90, stream6);
                byte[] byte_arr6 = stream6.toByteArray();
                other_encodedStr = Base64.encodeToString(byte_arr6, 0);
                fileName6 = file4.getAbsolutePath().substring(file4.getAbsolutePath().lastIndexOf("/") + 1);
            }
        }
    }

    private void handlePConsumeResult(ImageResult result) {
        if (result != null) {
            p_consume_file = result.asFileBlocking(this);
            if (p_consume_file != null) {
                p_consume_imagePath = p_consume_file.getAbsolutePath();
                scanFile(p_consume_imagePath);
                BitmapFactory.Options bitmapOptions5 = new BitmapFactory.Options();
                Bitmap bitmap5 = BitmapFactory.decodeFile(p_consume_file.getAbsolutePath(), bitmapOptions5);
                FileOutputStream out5 = null;
                try {
                    out5 = new FileOutputStream(p_consume_imagePath);
                } catch (FileNotFoundException e) { e.printStackTrace(); }
                bitmap5 = ImageHelper.compressImage(bitmap5, bitmapOptions5, p_consume_imagePath);
                bitmap5.compress(Bitmap.CompressFormat.JPEG, 95, out5);
                Bitmap bitmap55 = Shrinkmethod(p_consume_file.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream5 = new ByteArrayOutputStream();
                bitmap55.compress(Bitmap.CompressFormat.PNG, 90, stream5);
                byte[] byte_arr5 = stream5.toByteArray();
                pconsume_encodedStr = Base64.encodeToString(byte_arr5, 0);
                pconsume_fileName = p_consume_file.getAbsolutePath().substring(p_consume_file.getAbsolutePath().lastIndexOf("/") + 1);
            }
        }
    }

    private void handleOldSerialResult(ImageResult result) {
        if (result != null) {
            old_serial_file = result.asFileBlocking(this);
            if (old_serial_file != null) {
                old_serail_imagePath = old_serial_file.getAbsolutePath();
                scanFile(old_serail_imagePath);
                BitmapFactory.Options bitmapOptions7 = new BitmapFactory.Options();
                Bitmap bitmap7 = BitmapFactory.decodeFile(old_serial_file.getAbsolutePath(), bitmapOptions7);
                FileOutputStream out7 = null;
                try {
                    out7 = new FileOutputStream(old_serail_imagePath);
                } catch (FileNotFoundException e) { e.printStackTrace(); }
                bitmap7 = ImageHelper.compressImage(bitmap7, bitmapOptions7, old_serail_imagePath);
                bitmap7.compress(Bitmap.CompressFormat.JPEG, 95, out7);
                Bitmap bitmap77 = Shrinkmethod(old_serial_file.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream7 = new ByteArrayOutputStream();
                bitmap77.compress(Bitmap.CompressFormat.PNG, 90, stream7);
                byte[] byte_arr7 = stream7.toByteArray();
                oldSerail_encodedStr = Base64.encodeToString(byte_arr7, 0);
                old_serailFilname = old_serial_file.getAbsolutePath().substring(old_serial_file.getAbsolutePath().lastIndexOf("/") + 1);
            }
        }
    }

    private void handleDigiResult(ImageResult result) {
        if (result != null) {
            fileDigi = result.asFileBlocking(this);
            if (fileDigi != null) {
                DigImgPath = fileDigi.getAbsolutePath();
                scanFile(DigImgPath);
                BitmapFactory.Options bitmapOptions8 = new BitmapFactory.Options();
                Bitmap bitmap8 = BitmapFactory.decodeFile(fileDigi.getAbsolutePath(), bitmapOptions8);
                FileOutputStream out8 = null;
                try {
                    out8 = new FileOutputStream(DigImgPath);
                } catch (FileNotFoundException e) { e.printStackTrace(); }
                bitmap8 = ImageHelper.compressImage(bitmap8, bitmapOptions8, DigImgPath);
                bitmap8.compress(Bitmap.CompressFormat.JPEG, 95, out8);
                if (digiPayCap != null) digiPayCap.setImageBitmap(bitmap8);
                Bitmap bitmap88 = Shrinkmethod(fileDigi.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream8 = new ByteArrayOutputStream();
                bitmap88.compress(Bitmap.CompressFormat.PNG, 90, stream8);
                byte[] byte_arr8 = stream8.toByteArray();
                digiEncodedStr = Base64.encodeToString(byte_arr8, 0);
                digiFileName = fileDigi.getAbsolutePath().substring(fileDigi.getAbsolutePath().lastIndexOf("/") + 1);
            }
        }
    }

    private void initWatcher() {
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



    }

    void validTemp(Editable s){
        try {
            int value = Integer.parseInt(s.toString());
            if (!invalideTemp(s)) {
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


    boolean invalideTemp(Editable s){

        try{
            int length =  Integer.parseInt(s.toString());
           // return length < -30 || length > 60;
            return length < 0 || length > 60;
        }catch (Exception e){
            return true;
        }

    }

    private void initIntent() {
        Intent i = getIntent();
        complaint_no = i.getStringExtra("id")==null?"":i.getStringExtra("id");
        product_id = i.getStringExtra("product_id")==null?"":i.getStringExtra("product_id");
        customerId = i.getStringExtra("customerId")==null?"":i.getStringExtra("customerId");
        wtty = i.getStringExtra("wtty")==null?"":i.getStringExtra("wtty");
    }

    private void initObserver(){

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



        viewModel.getServerDateAndTimeLiveData().observe(this, serverDateAndTimeModel -> {
            if (serverDateAndTimeModel != null) {

                if(serverDateAndTimeModel.getCallerType().equalsIgnoreCase(CHARGER_INSTALLED_CALLER)){

                    String currentDate =serverDateAndTimeModel.getServer_date()+" "+serverDateAndTimeModel.getServer_time();
                    String startDateTime = complaintMasterModel.getCharger_install_date() + " " + complaintMasterModel.getCharger_install_time();
                  /*  if(isTimeOut(chargerInstalledEnd24Date,currentDate,format) || areDateTimesEqual(chargerInstalledEnd24Date, currentDate, format) )*/

                    if(viewModel.isChargerInstalled(complaintMasterModel) ){
                        //TODo changedate 29-08-2025 getCharger_installed replaced getInitial_btr_met_status
                        if(complaintMasterModel.getInitial_btr_met_status().equalsIgnoreCase(getResources().getString(R.string.MET))){
                            fixedChargerField(DateUtil.isTimeOut(DateUtil.formateDate(currentDate),DateUtil.calculate1HoursLater(startDateTime)));
                        }
                        else if(complaintMasterModel.getInitial_btr_met_status().equalsIgnoreCase(getResources().getString(R.string.MANUAL))){
                          fixedChargerField(DateUtil.isTimeOut(DateUtil.formateDate(currentDate),DateUtil.calculate24HoursLater(startDateTime)));
                        }

                    }

                }
            }
        });

        viewModel.getPendingReasonLiveData().observe(this, this::pendingReasonResponse);
        viewModel.getLoaderLiveData().observe(this,this::pdLoader);
        viewModel.getErrorLiveData().observe(this,this::toastMsg);
        viewModel.getMessageLiveData().observe(this,this::toastMsg);

        viewModel.cityStateLiveData.observe(this, cityStateList -> {
            if (cityStateList != null && !cityStateList.isEmpty()) {

                if(cityStateList.get(0).getErrorCode()!=null && "1".equalsIgnoreCase(cityStateList.get(0).getErrorCode())){
                    Toast.makeText(this, cityStateList.get(0).getMsg(), Toast.LENGTH_SHORT).show();
                }else {

                    pincodeSaveBtnVisiblity(true);
                    com.csplmrepair.microtek.data.model.CityStateModel model = cityStateList.get(0);

                    if (model.getCityName() != null && !model.getCityName().isEmpty()) {
                        binding.customerCityTv.setText(model.getCityName());
                    }
                    if (model.getStateName() != null && !model.getStateName().isEmpty()) {
                        binding.customerState.setText(model.getStateName());
                    }
                    if (complaintMasterModel != null) {
                        if (model.getCityName() != null) complaintMasterModel.setCity(model.getCityName());
                        if (model.getStateName() != null) complaintMasterModel.setState(model.getStateName());
                    }
                    Toast.makeText(BatteryRepairEdit.this, "Location fetched successfully", Toast.LENGTH_SHORT).show();

                }

            }
        });
        viewModel.pincodeUpdateLiveData.observe(this, response -> {
            if (response != null && !response.isEmpty()) {
                findPincodeBtnVisibility();
                com.csplmrepair.microtek.data.model.SaveCompResp res = response.get(0);
                Toast.makeText(BatteryRepairEdit.this, res.getMsg() != null ? res.getMsg() : "Pincode updated successfully", Toast.LENGTH_SHORT).show();
            }
        });
        viewModel.getPhysicalConditionLiveData().observe(this, physicalConditionList -> {
            if (!physicalConditionList.isEmpty()) {
                physicalConditionResponse(physicalConditionList);
            }
        });
        viewModel.getSerialNoModelValidateLiveData().observe(this, validateModel -> {
         if(validateModel!=null){
             if(validateModel.getCalulationSource()!=null){
                 DataSingleton.getInstance().setCalulation_source(validateModel.getCalulationSource());
             }else{
                 DataSingleton.getInstance().setCalulation_source("");
             }

            if(!validateModel.getCurlJson().isEmpty()){

                Gson gson = new Gson();
                JSONObject jsonObject = null,dataJsonObject=null;
               try{

                   jsonObject = new JSONObject(validateModel.getCurlJson());
                   dataJsonObject = jsonObject.getJSONObject("data");
                   data = gson.fromJson(dataJsonObject.toString(), SerialNoModelValidateModel.Data.class);
                   DataSingleton.getInstance().setDataList(data);

               }catch(Exception ee){
                  Log.e("SerialNoModelValidate",ee.getMessage());
               }

            }

         }
        });
        viewModel.getRepairStatusLiveData().observe(this, repairStatusLists -> {
            if(repairStatusLists!=null){
                repairStatusResponse(repairStatusLists);
            }
        });
        viewModel.getFieldSolutionLiveData().observe(this, fieldSolutionModels -> {
            if(fieldSolutionModels!=null){
                fieldSolutionResponse(fieldSolutionModels);
            }
        });
        viewModel.getNonRecommendedLiveData().observe(this,this::NonRecommdedObserver);
        viewModel.getProblemObserverLiveData().observe(this,this::problemObserver);
        viewModel.isImagesAutoFilledLiveData().observe(this, aBoolean -> {
            if(aBoolean){
                executorService.execute(() -> {
                    encodedStr1 = DataSingleton.getInstance().getConvetedWtyImages();
                    encodedStr2 = DataSingleton.getInstance().getConvetedInvImages();
                    encodedStr3 = DataSingleton.getInstance().getConvetedChargerImages();
                    other_encodedStr = DataSingleton.getInstance().getConvetedOcvImages();
                });
            }
        });
        viewModel.cancelReasonLiveData.observe(this, cancelReasonList -> {
            if(cancelReasonList!=null){
                if(!cancelReasonList.isEmpty()){
                    cancelReasonAPI(cancelReasonList);
                }
            }
        });
        viewModel.getPartnerLocationLiveData().observe(this, partnerLocationModelList -> {
            if(complaintMasterModel!=null && binding.partnerLocationTv.getVisibility()==VISIBLE && !"".equals(complaintMasterModel.getPartner_location())){
                getCityCodeByName(partnerLocationModelList);
            }else{
                partnerLocationResponse(partnerLocationModelList);
            }
        });
        viewModel.getPartnerTypeLiveData().observe(this,this::PartnerType);

    }

    private void cancelReasonAPI(List<CancelReasonModel> cancelReasonList) {

        this.cancelReasonList.clear();

        CancelReasonModel model1=new CancelReasonModel();
        model1.setId("");
        model1.setName("Please Select");
        this.cancelReasonList.add(0,model1);
        this.cancelReasonList.addAll(cancelReasonList);

        try {

            ArrayAdapter<CancelReasonModel> cancelReasonAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, this.cancelReasonList);
            cancelReasonAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerCancelReason.setAdapter(cancelReasonAdapter);

        }
        catch (Exception ee){
            ee.printStackTrace();
        }
    }

    private void findPincodeBtnVisibility() {
        if(complaintMasterModel!=null && (complaintMasterModel.getPincode().length()!=6 || complaintMasterModel.getCity().isEmpty() || complaintMasterModel.getState().isEmpty())){
            binding.btnFindPincode.setVisibility(VISIBLE);
        }
        else if(binding.pincodeEd.length()!=6 || binding.customerCityTv.getText().toString().isEmpty() || binding.customerState.getText().toString().isEmpty()){
            binding.btnFindPincode.setVisibility(VISIBLE);
        }else{
            binding.btnFindPincode.setVisibility(GONE);
            pincodeSaveBtnVisiblity(false);
            binding.pincodeEd.setEnabled(false);
        }
    }

    private void fixedChargerField(boolean isChargerInstalledOnce) {

        if(isChargerInstalledOnce){

            if(complaintMasterModel!=null)
            {

              if(complaintMasterModel.getCharger_installed().equalsIgnoreCase("YES")){

                 spinnerChargerInstalled.setSelection(1);
              }
              else
              {

                 spinnerChargerInstalled.setSelection(3);

              }

              spinnerChargerInstalled.setEnabled(false);

            }

            // GONE 24 hrs. Highlighter.
            ltyChargerInstalledHilight.setVisibility(GONE);

            // Fill After Charging.
            btnAfterCharging.setVisibility(VISIBLE);

            // Charger Removed AutoFill Dismiss
            spinnerChargerRemoved.setEnabled(true);

            // Repair Status  Enable
            spinnerRepairStatus.setEnabled(true);

            //  Pending Reason  Enable
            spinnerPendingReason.setEnabled(true);

        }
        else
        {

            // AutoFill Charger Installed...
            if(complaintMasterModel.getCharger_installed().equalsIgnoreCase("YES"))
            {
                spinnerChargerInstalled.setSelection(1);
                spinnerChargerInstalled.setEnabled(false);
                ChargerInstalledFlag=true;
                ltyChargerInstalledHilight.setVisibility(VISIBLE);
            }
            else
            {
                spinnerChargerInstalled.setSelection(3);
                spinnerChargerInstalled.setEnabled(false);
                ChargerInstalledFlag=true;
                ltyChargerInstalledHilight.setVisibility(VISIBLE);
            }

            // Charger Removed AutoFill Dismiss
            spinnerChargerRemoved.setSelection(2);
            spinnerChargerRemoved.setEnabled(false);

            //Autofill Pending Reason and Repair Status
            repairStatusSelection(Constant.REPAIR_PENDING);
            spinnerRepairStatus.setEnabled(false);

            spinnerPendingReason.setSelection(1);
            spinnerPendingReason.setEnabled(false);

            btnAfterCharging.setVisibility(GONE);

        }
    }


    private void problemObserver(List<ProblemObserverModel> list) {
        if(list!=null){
            if(!list.isEmpty()){
                problemObserveResponse((ArrayList<ProblemObserverModel>) list);
            }
        }

    }


    private void NonRecommdedObserver(List<NonRecommendedModel> nonRecommendedModels) {
        if(nonRecommendedModels!=null){

            nonRecommendedModelsList.clear();

            NonRecommendedModel model=new NonRecommendedModel();
            model.setId("");
            model.setName("Please Select");

            nonRecommendedModelsList.add(0,model);
            nonRecommendedModelsList.addAll(nonRecommendedModels);

            ArrayAdapter<NonRecommendedModel>  nonRecommendedAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, nonRecommendedModelsList);
            nonRecommendedAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerNonRecommended.setAdapter(nonRecommendedAdapter);

            int npos =   viewModel.nonRecommendedIndex(nonRecommendedModelsList,complaintMasterModel);
            if(npos!=0){
                spinnerNonRecommended.setSelection(npos);
                spinnerNonRecommended.setEnabled(false);
            }

        }
    }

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
            spinnerPartnerType.setAdapter(engPartnerTypeDealerAdapter);


            if(complaintMasterModel!=null){
                if(!complaintMasterModel.getPartner_id().isEmpty()){
                    for(int i=0;i<partnerTypeList.size();i++){
                        if(partnerTypeList.get(i).getSapId().equalsIgnoreCase(complaintMasterModel.getPartner_id())){
                            spinnerPartnerType.setSelection(i);
                            break;
                        }
                    }
                }

            }

        }
    }

    private void toastMsg(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    private void pdLoader(Boolean aBoolean) {
        if(aBoolean){
            pd.show();
        }else{
            pd.dismiss();
        }
    }

    private boolean isStartWithZNonValidate() {
        return (binding.SerialWrtyValidationTV.getText().toString().startsWith("Z") || binding.SerialWrtyValidationTV.getText().toString().startsWith("z")) && (complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("")||
                complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("NO")) && !complaintMasterModel.getAllow_serial_start_with_z().equalsIgnoreCase("Y");
    }

    private void initSpinnerSelection() {

        ArrayList<String> complaintAttendPointList = new ArrayList<>();

        complaintAttendPointList.add(0, "Please Select");
        complaintAttendPointList.add(getResources().getString(R.string.customer));
        complaintAttendPointList.add(getResources().getString(R.string.dealer));
        complaintAttendPointList.add(getResources().getString(R.string.distributor));
        complaintAttendPointList.add(getResources().getString(R.string.service_center));


        ArrayAdapter<String> complaintAttendPointAdaptor = new ArrayAdapter(this, R.layout.spinnertext1, complaintAttendPointList);
        complaintAttendPointAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        compAttendSpinner.setAdapter(complaintAttendPointAdaptor);

        setChargerInstalledAdapter(fullList);

        METInstalledList.add(0, "Please Select");
        METInstalledList.add(getResources().getString(R.string.MANUAL));
        METInstalledList.add(getResources().getString(R.string.MET));

        ArrayAdapter<String> metInstalledAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, METInstalledList);
        metInstalledAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerMETInstalled.setAdapter(metInstalledAdapter);

        ArrayList<String> chargerRemovedList = new ArrayList<>();
        chargerRemovedList.add(0, "Please Select");
        chargerRemovedList.add("Yes");
        chargerRemovedList.add("No");

        ArrayAdapter<String> chargerRemovedAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, chargerRemovedList);
        chargerRemovedAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerChargerRemoved.setAdapter(chargerRemovedAdapter);

        ArrayList<String> soldUnsoldList = new ArrayList<>();
        soldUnsoldList.add(0, "Please Select");
        soldUnsoldList.add(getResources().getString(R.string.sold));
        soldUnsoldList.add(getResources().getString(R.string.unsold));

        ArrayAdapter<String> soldUnsoldAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, soldUnsoldList);
        soldUnsoldAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        soldUnsoldSpinnner.setAdapter(soldUnsoldAdapter);

        ArrayList<String> replacementRequestList = new ArrayList<>();
        replacementRequestList.add(0, "Please Select");
        replacementRequestList.add("Replacement Request");

        ArrayAdapter<String> replacementRequestAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, replacementRequestList);
        replacementRequestAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerReplacementRequest.setAdapter(replacementRequestAdaptor);

        topLidList.add(0, "Please Select");
        topLidList.add("Okay");
        topLidList.add("Physical Damaged");
        topLidList.add("Melted");
        topLidList.add("Burst");

        ArrayAdapter<String> topLidAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, topLidList);
        topLidAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTopLidPending.setAdapter(topLidAdaptor);

        pendingContainerList.add(0, "Please Select");
        pendingContainerList.add("Okay");
        pendingContainerList.add("Physical Damaged");
        pendingContainerList.add("Melted");
        pendingContainerList.add("Burst");
        pendingContainerList.add("Bulged");

        ArrayAdapter<String> pendingContainerAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, pendingContainerList);
        pendingContainerAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerContainer.setAdapter(pendingContainerAdaptor);

        pendingTerminalList = new ArrayList<>();
        pendingTerminalList.add(0, "Please Select");
        pendingTerminalList.add("Okay");
        pendingTerminalList.add("Physical Damaged");
        pendingTerminalList.add("Melted");

        ArrayAdapter<String> pendingTerminalAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, pendingTerminalList);
        pendingTerminalAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPendingTerminal.setAdapter(pendingTerminalAdaptor);

        ArrayList<String> waterlevelList = new ArrayList<>();
        waterlevelList.add(0, "Please Select");
        waterlevelList.add("Okay");
        waterlevelList.add("Dry");
        waterlevelList.add("Low");

        ArrayAdapter<String> waterlevelAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, waterlevelList);
        waterlevelAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerWaterlevel.setAdapter(waterlevelAdaptor);

        productUsedInList.add(0, "Please Select");
        productUsedInList.add("Recommended");
        productUsedInList.add("Non Recommended");

        ArrayAdapter<String> productUsedInAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, productUsedInList);
        productUsedInAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerProductUsedIn.setAdapter(productUsedInAdaptor);

        binding.spinnerMETInstalled.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                metValidation(CallBY.SPINNER_CALLER);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spinnerProductUsedIn.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if(spinnerProductUsedIn.getSelectedItem().toString().equalsIgnoreCase("Non Recommended")){
                   ltyNonRecommended.setVisibility(VISIBLE);
                }else{
                    ltyNonRecommended.setVisibility(GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spinnerPartnerType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

               if(position==0){
                    tvPartnerTypeDetails.setText("");
               }else{
                   if(!partnerTypeList.isEmpty()){
                       String type =partnerTypeList.get(position).getType();
                       if(type.equalsIgnoreCase("1")){
                           tvPartnerTypeDetails.setText(Constant.DISTRIBUTOR);
                       }else if(type.equalsIgnoreCase("2")){
                           tvPartnerTypeDetails.setText(Constant.DIRECT_DEALER);
                       }else if(type.equalsIgnoreCase("3")){
                           tvPartnerTypeDetails.setText(Constant.RETAILER);
                       }
                   }
               }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spinnerRepairStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id){

                if(isStartWithZNonValidate() && (repairStatusList.get(spinnerRepairStatus.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("81")||
                        repairStatusList.get(spinnerRepairStatus.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("10") )) {

                    if(repairStatusList.get(spinnerRepairStatus.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("81")){
                        NotifyUserUtils.showResponse(Constant.INVALIDE_DOP_REPL, BatteryRepairEdit.this);
                    }else{
                        NotifyUserUtils.showResponse(Constant.INVALIDE_DOP_CLOSE, BatteryRepairEdit.this);
                    }

                    spinnerRepairStatus.setSelection(0);
                    ltyCancelReason.setVisibility(GONE);
                    ltyPendingReason.setVisibility(GONE);
                    isRepairStatusPending=false;

                }else if(complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN") &&
                        ( complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("") || complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("NO") ) &&
                        (repairStatusList.get(spinnerRepairStatus.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("81")|| repairStatusList.get(spinnerRepairStatus.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("10") ) )
                {

                    if(repairStatusList.get(spinnerRepairStatus.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("81")){
                        NotifyUserUtils.showResponse(Constant.INVALIDE_DOP_REPL, BatteryRepairEdit.this);
                    }else{
                        NotifyUserUtils.showResponse(Constant.INVALIDE_DOP_CLOSE, BatteryRepairEdit.this);
                    }

                    spinnerRepairStatus.setSelection(0);
                    ltyCancelReason.setVisibility(GONE);
                    ltyPendingReason.setVisibility(GONE);
                    isRepairStatusPending=false;

                }
                else if(repairStatusList.get(spinnerRepairStatus.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("12")){
                    ltyCancelReason.setVisibility(VISIBLE);
                    ltyPendingReason.setVisibility(GONE);
                    isRepairStatusPending=false;
                }
                else if(repairStatusList.get(spinnerRepairStatus.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("7")){
                    ltyPendingReason.setVisibility(VISIBLE);
                    ltyCancelReason.setVisibility(GONE);
                    isRepairStatusPending=true;

                }
                else if(repairStatusList.get(spinnerRepairStatus.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("81")){

                    if(spinnerChargerInstalled.getSelectedItem().toString().equalsIgnoreCase("YES")
                            && spinnerChargerRemoved.getSelectedItem().toString().equalsIgnoreCase("No")){
                        showResponse("Due to Charger Not Removed Yet. You are not allowed to create Request For Replacement Approval");
                        spinnerRepairStatus.setSelection(0);

                    }

                    ltyCancelReason.setVisibility(GONE);
                    ltyPendingReason.setVisibility(GONE);
                    isRepairStatusPending=false;

                }
                else{
                    ltyPendingReason.setVisibility(GONE);
                    ltyCancelReason.setVisibility(GONE);
                    isRepairStatusPending=false;
                }

                if(parent.getSelectedItem()!=null && parent.getSelectedItem().toString().equalsIgnoreCase("Closed") && invalideNameAddress()) {
                    NotifyUserUtils.showResponse(Constant.INVALIDE_NAME_ADDRESS, BatteryRepairEdit.this);
                    spinnerRepairStatus.setSelection(0);
                }


                if(chargerNotRemovedValid() && position!=0 && !repairStatusList.get(position).getStatus_id().equalsIgnoreCase("7") && !repairStatusList.get(position).getStatus_id().equalsIgnoreCase("81")){
                    showResponse("Due to Charger Not Removed Yet. You are not allowed to create Request For Replacement Approval");
                    binding.spinnerRepairStatus.setSelection(0);
                }

                scmValidation();

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent){
                Log.e("repairStatus","onNothingSelected: position="+parent.getSelectedItemPosition());
            }

        });

        spinnerFieldSolution.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if(wtty.equalsIgnoreCase("OUT")){
                    Log.i("SolutionGiven", "onItemSelected: Charger Installed");
                } else if(isChargerInstalled){
                    Log.i("SolutionGiven", "onItemSelected: Charger Installed");
                }
                else if(!repairStatusList.isEmpty() && fieldSolutionList.get(spinnerFieldSolution.getSelectedItemPosition()).getSolution().equalsIgnoreCase("REPLACEMENT RECOMMENDED")) {
                    if (!repairStatusList.get(spinnerRepairStatus.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("81")) {
                        viewModel.getReplacementPosAsync(repairStatusList, rPos -> {
                            if (rPos != 0) {
                                if(complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN") &&
                                        ( complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("") ||
                                                complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("NO") )
                                ){

                                    Toast.makeText(BatteryRepairEdit.this, Constant.INVALIDE_DOP_REPL, Toast.LENGTH_SHORT).show();

                                }
                                else if(spinnerChargerInstalled.getSelectedItem().toString().equalsIgnoreCase("YES")
                                        && spinnerChargerRemoved.getSelectedItem().toString().equalsIgnoreCase("No")){

                                    Toast.makeText(BatteryRepairEdit.this, "Request For Replacement Approval Can't possible Remove Charger First.", Toast.LENGTH_SHORT).show();

                                }
                                else{
                                    spinnerRepairStatus.setSelection(rPos);
                                    spinnerRepairStatus.setEnabled(false);
                                    ltyCancelReason.setVisibility(GONE);
                                    ltyPendingReason.setVisibility(GONE);
                                    isRepairStatusPending=false;
                                }

                            }
                        });
                    }
                }
                else if(fieldSolutionList.get(spinnerFieldSolution.getSelectedItemPosition()).getSolutioncode().equalsIgnoreCase("SG001") ||
                        fieldSolutionList.get(spinnerFieldSolution.getSelectedItemPosition()).getSolutioncode().equalsIgnoreCase("SG016")||
                        fieldSolutionList.get(spinnerFieldSolution.getSelectedItemPosition()).getSolutioncode().equalsIgnoreCase("SG031"))
                {
                    // Field Solution Flag
                    isFieldSolutionReplacement=true;

                    repairStatusSelection(Constant.REPAIR_REPLACEMENT);
                    spinnerRepairStatus.setEnabled(false);

                }
                else if(ltyVisualInspactionSpinner.getVisibility()==VISIBLE &&
                        (!spinnerTopLidPending.getSelectedItem().toString().equalsIgnoreCase("Okay") && spinnerTopLidPending.getSelectedItemPosition()!=0) ||
                        (!spinnerContainer.getSelectedItem().toString().equalsIgnoreCase("Okay")&& spinnerContainer.getSelectedItemPosition()!=0)){


                    repairStatusSelection(Constant.REPAIR_REPLACEMENT);
                    spinnerRepairStatus.setEnabled(false);


                }
                else{

                    // Repair Status Not Replacment you can also make complaint Close and Pending.
                    isFieldSolutionReplacement=false;

                    // Enable user to select Repair Status
                    spinnerRepairStatus.setEnabled(true);

                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        compAttendSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if(position ==0){
                    ltyComplaintAttendDetail.setVisibility(GONE);

                }
                else {

                    ltyComplaintAttendDetail.setVisibility(View.VISIBLE);

                    if(position == 1){
                        soldUnsoldSpinnner.setEnabled(false);
                        soldUnsoldSpinnner.setSelection(1);
                    }
                    else
                    {

                        if(complaintMasterModel!=null && complaintMasterModel.getSold_unsold().isEmpty()){
                            soldUnsoldSpinnner.setEnabled(true);
                            soldUnsoldSpinnner.setSelection(0);
                        }

                    }

                    if(partnerLocationSpinner.getVisibility()==VISIBLE && partnerLocationList.isEmpty() && complaintMasterModel!=null){
                        viewModel.getPartnerLocation(complaintMasterModel.getCust_id());
                    }

                    partnerNameEd.setText("");
                    partnerMobileEd.setText("");


                }

                editNameVisabile();

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}

        });

        binding.soldUnsoldSpinnner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                editNameVisabile();
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        spinnerProblemObserver.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String low_backup =problemObserverList.get(spinnerProblemObserver.getSelectedItemPosition()).getSymp_code();

                if(position>0){
                   viewModel.getFieldSolution(product_id,low_backup);
                }

                if(problemObserverBackupSet.contains(low_backup)){

                    // Visible Backup in hrs and min
                    ly_backin_min.setVisibility(VISIBLE);
                    ly_backin_hrs.setVisibility(VISIBLE);

                  /*  if(!viewModel.isChargerInstalled(complaintMasterModel)){
                        //GONE CHARGER INSTALLED AND CHARGER REMOVED
                        installCharger(false);
                    }else{
                        showResponse("Charger Is Installed!");
                        spinnerProblemObserver.setSelection(0);
                    }*/

                }else{

                    // GONE Backup in hrs and min
                    ly_backin_min.setVisibility(GONE);
                    ly_backin_hrs.setVisibility(GONE);

                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spinnerChargerInstalled.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

               String  selection = (String) parent.getItemAtPosition(position);

              if(wtty.equalsIgnoreCase("OUT")){

              }
              else if(selection.equalsIgnoreCase("YES") || selection.equalsIgnoreCase(Constant.INV) ) {
                   chargerInstalled();
              }
              else {
                  chargerUninstalled();
              }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}

        });

        spinnerChargerRemoved.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if(spinnerChargerRemoved.getSelectedItem().toString().equalsIgnoreCase("YES")){
                    // Visible Backup in hrs and min
                    ly_backin_min.setVisibility(VISIBLE);
                    ly_backin_hrs.setVisibility(VISIBLE);

                }
                else{

                     if(!repairStatusList.isEmpty() && repairStatusList.get(spinnerRepairStatus.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("81")){
                         if(spinnerChargerInstalled.getSelectedItem().toString().equalsIgnoreCase("YES")
                                 && spinnerChargerRemoved.getSelectedItem().toString().equalsIgnoreCase("No")){
                             showResponse("Due to Charger Not Removed Yet. You are not allowed to create Request For Replacement Approval");
                             spinnerChargerRemoved.setSelection(0);
                         }
                         else{
                            // GONE Backup in hrs and min
                            ly_backin_min.setVisibility(GONE);
                            ly_backin_hrs.setVisibility(GONE);
                        }
                    }else{
                        // GONE Backup in hrs and min
                        ly_backin_min.setVisibility(GONE);
                        ly_backin_hrs.setVisibility(GONE);
                    }



                }

               /* if(position!=0){
                    if(chargerNotRemovedValid()){
                        binding.spinnerRepairStatus.setSelection(findIndexByStatusId(repairStatusList,"7"));
                        binding.spinnerRepairStatus.setEnabled(false);
                    }else{
                        binding.spinnerRepairStatus.setEnabled(true);
                    }
                }*/

            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spinnerTopLidPending.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {


                //here is new code for implementation
                if(wtty.equalsIgnoreCase("OUT"))
                {
                    // If Wtty Status Out, Code here.
                } else if(isChargerInstalled)
                {
                    // In Case of Charger Installed, Code here.
                }
                else if ((position!=0 || spinnerContainer.getSelectedItemPosition()!=0)) {
                    if ((position!=0 && !spinnerTopLidPending.getSelectedItem().toString().equalsIgnoreCase("Okay")) ||
                            (spinnerContainer.getSelectedItemPosition()!=0 && !spinnerContainer.getSelectedItem().toString().equalsIgnoreCase("Okay"))) {

                            repairStatusSelection(Constant.REPAIR_REPLACEMENT);
                            spinnerRepairStatus.setEnabled(false);
                            spinnerRepairStatus.setClickable(false);


                           /* if(!viewModel.isSerialValidate(complaintMasterModel)){
                               installCharger(false);
                            }*/

                    }
                    else if(spinnerFieldSolution.getSelectedItemPosition()>0 &&
                            filedSolutionCode.contains(fieldSolutionList.get(spinnerFieldSolution.getSelectedItemPosition()).getSolutioncode())
                    ){

                            repairStatusSelection(Constant.REPAIR_REPLACEMENT);
                            spinnerRepairStatus.setEnabled(false);
                            spinnerRepairStatus.setClickable(false);

                    }else
                    {

                            spinnerRepairStatus.setEnabled(true);
                            spinnerRepairStatus.setClickable(true);

                         /*  if(!viewModel.isSerialValidate(complaintMasterModel)){
                               installCharger(true);
                           }*/

                    }
                }
                else if(spinnerFieldSolution.getSelectedItemPosition()>0 &&
                        filedSolutionCode.contains(fieldSolutionList.get(spinnerFieldSolution.getSelectedItemPosition()).getSolutioncode()))
                {

                    repairStatusSelection(Constant.REPAIR_REPLACEMENT);
                    spinnerRepairStatus.setEnabled(false);
                    spinnerRepairStatus.setClickable(false);
                }
                else
                {

                    if ((!fieldSolutionList.isEmpty() && spinnerFieldSolution.getSelectedItemPosition()>0 )&&
                            filedSolutionCode.contains(fieldSolutionList.get(spinnerFieldSolution.getSelectedItemPosition()).getSolutioncode()))
                    {
                            repairStatusSelection(Constant.REPAIR_REPLACEMENT);
                            spinnerRepairStatus.setEnabled(false);
                            spinnerRepairStatus.setClickable(false);

                    }
                    else
                    {
                     spinnerRepairStatus.setEnabled(true);
                     spinnerRepairStatus.setClickable(true);

                    }



                }

               // installCharger(installChargerValidate());

                topLidContainerValidation(CallBY.SPINNER_CALLER);

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent){}

        });

        spinnerContainer.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if(wtty.equalsIgnoreCase("OUT")){
                    // If Wtty Status Out, Code here.
                } else if(isChargerInstalled) {
                    // Charger installed "YES"
                }else if(spinnerContainer.getSelectedItem().toString().equalsIgnoreCase("Okay")
                        && spinnerContainer.getSelectedItemPosition()!=0
                        && spinnerTopLidPending.getSelectedItemPosition()!=0
                        && spinnerTopLidPending.getSelectedItem().toString().equalsIgnoreCase("Okay")){

                   /* if(!viewModel.isSerialValidate(complaintMasterModel)){
                        installCharger(true);

                    }*/
                    if ((!fieldSolutionList.isEmpty() &&spinnerFieldSolution.getSelectedItemPosition()>0 )&&
                            filedSolutionCode.contains(fieldSolutionList.get(spinnerFieldSolution.getSelectedItemPosition()).getSolutioncode()))
                    {

                        repairStatusSelection(Constant.REPAIR_REPLACEMENT);
                        spinnerRepairStatus.setEnabled(false);
                        spinnerRepairStatus.setClickable(false);


                    }else
                    {

                        spinnerRepairStatus.setEnabled(true);
                        spinnerRepairStatus.setClickable(true);

                        /*if(!viewModel.isSerialValidate(complaintMasterModel)){
                            installCharger(false);
                        }*/
                    }
                }else{

                  /*  if(!viewModel.isSerialValidate(complaintMasterModel)){
                        installCharger(false);
                    }*/
                }

                if(wtty.equalsIgnoreCase("OUT")){
                     // If Wtty Status Out, Code here.
                }
                else if(isChargerInstalled) {
                   //
                }
                else if ((position!=0 || spinnerTopLidPending.getSelectedItemPosition()!=0))
                {
                    if ((position!=0 && !spinnerContainer.getSelectedItem().toString().equalsIgnoreCase("Okay")) || (spinnerTopLidPending.getSelectedItemPosition()!=0 &&
                         spinnerTopLidPending.getSelectedItem() != null && !spinnerTopLidPending.getSelectedItem().toString().equalsIgnoreCase("Okay")))
                    {

                        repairStatusSelection(Constant.REPAIR_REPLACEMENT);
                        spinnerRepairStatus.setEnabled(false);
                        spinnerRepairStatus.setClickable(false);

                       /* if(!viewModel.isSerialValidate(complaintMasterModel)){
                            installCharger(false);
                        }*/

                    }
                    else if (spinnerFieldSolution.getSelectedItemPosition() > 0 &&
                         filedSolutionCode.contains(fieldSolutionList.get(spinnerFieldSolution.getSelectedItemPosition()).getSolutioncode()))
                    {

                        repairStatusSelection(Constant.REPAIR_REPLACEMENT);
                        spinnerRepairStatus.setEnabled(false);
                        spinnerRepairStatus.setClickable(false);

                    }
                    else {
                        spinnerRepairStatus.setEnabled(true);
                        spinnerRepairStatus.setClickable(true);

                        /*if(!viewModel.isSerialValidate(complaintMasterModel)){
                            installCharger(true);
                        }*/
                    }
                }
                else if (spinnerFieldSolution.getSelectedItemPosition()>0 &&
                        filedSolutionCode.contains(fieldSolutionList.get(spinnerFieldSolution.getSelectedItemPosition()).getSolutioncode()))
                {

                    repairStatusSelection(Constant.REPAIR_REPLACEMENT);
                    spinnerRepairStatus.setEnabled(false);
                    spinnerRepairStatus.setClickable(false);

                }
                else
                {

                    if ((!fieldSolutionList.isEmpty() &&spinnerFieldSolution.getSelectedItemPosition()>0 )&&
                        filedSolutionCode.contains(fieldSolutionList.get(spinnerFieldSolution.getSelectedItemPosition()).getSolutioncode()))
                    {

                        repairStatusSelection(Constant.REPAIR_REPLACEMENT);
                        spinnerRepairStatus.setEnabled(false);
                        spinnerRepairStatus.setClickable(false);

                    }
                    else {
                        spinnerRepairStatus.setEnabled(true);
                        spinnerRepairStatus.setClickable(true);
                    }

                    /*if(!viewModel.isSerialValidate(complaintMasterModel)){
                       installCharger(false);
                    }*/

                }


               // installCharger(installChargerValidate());

                topLidContainerValidation(CallBY.SPINNER_CALLER);

            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spinnerPendingTerminal.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                topLidContainerValidation(CallBY.SPINNER_CALLER);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        backupInMinEd.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(!s.toString().isEmpty()){
                    if(Integer.parseInt(s.toString()) > 59 || Integer.parseInt(s.toString()) <0){
                        Toast.makeText(BatteryRepairEdit.this, "Backup In Min should be less than 59", Toast.LENGTH_SHORT).show();
                        backupInMinEd.setText("");
                        backupInMinEd.setError("Backup In Min should be less than 59");
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}

        });

        partnerMobileEd.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if(s.length()<10){
                    partnerMobileEd.setError("Enter Valid Mobile Number");
                }
                if(s.length()==10){
                    partnerMobileEd.setError(null);
                }
            }
        });

        physicalConditionSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if(position!=0){
                   viewModel.getProblemObserver(product_id,physicalConditionList.get(position).getId());
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

    }

    public static Integer findIndexByStatusId(List<RepairStatusModel> list, String targetStatusId) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getStatus_id().equalsIgnoreCase(targetStatusId)) {
                return i;
            }
        }

        return 0;
    }

    private boolean invalideNameAddress() {
        return complaintMasterModel.getName().isEmpty() || complaintMasterModel.getName().startsWith(Constant.FRT_EDITABLE) ||
                registerCustomerValid() ||
                complaintMasterModel.getAddress1().isEmpty() ||
                complaintMasterModel.getAddress1().startsWith("FSE Please update customer address during FRT") || invalideName() ;
    }

    private boolean invalideName() {

        if(binding.customerNameTv.getText().toString().isEmpty() ||
                binding.customerNameTv.getText().toString().startsWith(Constant.FRT_EDITABLE) ||
                binding.customerNameTv.getText().toString().startsWith(Constant.REGISTER_CUSTOMER)||
                binding.customerNameTv.getText().toString().startsWith(Constant.REGISTER_CUSTOMER2) || binding.customerNameTv.getText().toString().startsWith(Constant.FSE)
        ){
            return true;
        }

        return false;

    }

    private boolean registerCustomerValid() {
        return complaintMasterModel.getName().equalsIgnoreCase(Constant.REGISTER_CUSTOMER) ||
                complaintMasterModel.getName().equalsIgnoreCase(Constant.REGISTER_CUSTOMER2);
    }

    private void setChargerInstalledAdapter(List<String> chargerInstalledList) {

        chargerInstalledAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, chargerInstalledList);
        chargerInstalledAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerChargerInstalled.setAdapter(chargerInstalledAdapter);

    }

    private void beforeAndAfterSavedMET() {

        if(complaintMasterModel.getInitial_btr().equalsIgnoreCase("D") && complaintMasterModel.getFinal_btr().equalsIgnoreCase("D")){
            binding.btnBeforeCharging.setVisibility(VISIBLE);
            binding.btnAfterCharging.setVisibility(VISIBLE);
        }
        else if(complaintMasterModel.getInitial_btr().equalsIgnoreCase("P")){

            binding.btnBeforeCharging.setVisibility(VISIBLE);
            binding.btnAfterCharging.setVisibility(GONE);

        }else if(complaintMasterModel.getInitial_btr().equalsIgnoreCase("D") && complaintMasterModel.getFinal_btr().equalsIgnoreCase("P")){
            binding.btnBeforeCharging.setVisibility(VISIBLE);
            binding.btnAfterCharging.setVisibility(VISIBLE);
        }


    }

    private boolean installChargerValidate(){

       // if(viewModel.isSerialValidate(complaintMasterModel)) return false;

       // if(!viewModel.isChargerInstalled(complaintMasterModel)) return false;

       // if(completed24hrsInstalled()) return false;

        if(wtty.equalsIgnoreCase("OUT")) return false;

        return isTopLidOkay() && isContainerOkay();
    }

    private boolean isContainerOkay() {
        if(ltyVisualInspactionView.getVisibility()==GONE){
            if(spinnerContainer==null) return false;
            if(spinnerContainer.getSelectedItem()==null) return false;
            if (spinnerContainer.getSelectedItemPosition()==0) return false;
            return spinnerContainer.getSelectedItem().toString().equalsIgnoreCase("Okay");
        }else {
            return tvContainer.getText().toString().equalsIgnoreCase("Okay");
        }

    }

    private boolean isTopLidOkay() {

        if(ltyVisualInspactionView.getVisibility()==GONE){
            if(spinnerTopLidPending==null) return false;
            if(spinnerTopLidPending.getSelectedItem()==null) return false;
            if(spinnerTopLidPending.getSelectedItemPosition()==0) return false;
            return spinnerTopLidPending.getSelectedItem().toString().equalsIgnoreCase("Okay");
        }else {
            return tvTopLidPending.getText().toString().equalsIgnoreCase("Okay");
        }


    }

    private void installCharger(boolean installCharger){
        if(installCharger){
            ltyChargerInstalled.setVisibility(VISIBLE);
        }else{
            ltyChargerInstalled.setVisibility(GONE);
            spinnerChargerInstalled.setSelection(0);
            ltyChargerRemove.setVisibility(GONE);
            spinnerChargerRemoved.setSelection(0);
            ltyChargerInstalledHilight.setVisibility(GONE);
            btnBeforeCharging.setVisibility(GONE);

        }
    }

    private void chargerUninstalled(){


        isChargerInstalled=false;

        btnBeforeCharging.setVisibility(GONE);


        ltyChargerRemove.setVisibility(GONE);
        spinnerChargerRemoved.setEnabled(true);
        spinnerChargerRemoved.setSelection(0);


        // Enable user to select Repair Status
        if(isBtrDamageMeltedBlast() || isFieldSolutionReplacement() ||(isBtrDamageMeltedBlast() && isFieldSolutionReplacement())){
            repairStatusSelection(Constant.REPAIR_REPLACEMENT);
            spinnerRepairStatus.setEnabled(false);
        }else{
            spinnerRepairStatus.setEnabled(true);
//            repairStatusSelection(Constant.ZERO);
        }

        // Pending Reason will be Change hit API for New List of Pending Reasons
        viewModel.getPendingReason(Constant.PENDING);


    }

    private void chargerInstalled() {

        // Charger Installed Flag
        isChargerInstalled=true;
      //  binding.spinnerChargerInstalled.setSelection(1);

      //  metInstalledValid();
     //   binding.ltyMETInstalled.setVisibility(VISIBLE);


        // Before Charging Button will be Visible
        btnBeforeCharging.setVisibility(VISIBLE);

        // Charger Removed  Visible and Auto Select "NO".
        ltyChargerRemove.setVisibility(VISIBLE);
        spinnerChargerRemoved.setSelection(2);
        spinnerChargerRemoved.setEnabled(false);

        // Repair Status will be "Pending" and Not Changeable
        repairStatusSelection(Constant.REPAIR_PENDING);
        spinnerRepairStatus.setEnabled(false);

        // Pending Reason will be Change hit API for New List of Pending Reasons
        if(complaintMasterModel.getCharger_installed().isEmpty()){
            viewModel.getPendingReason(Constant.btr);
        }else{viewModel.getPendingReason(Constant.PENDING);}


    }

    private boolean isChargerInstalled(){

        if(spinnerChargerInstalled==null){
            return false;
        }
        if(spinnerChargerInstalled.getSelectedItem()==null){
            return false;
        }

        return spinnerChargerInstalled.getSelectedItem().toString().equalsIgnoreCase(Constant.INV) ||
                spinnerChargerInstalled.getSelectedItem().toString().equalsIgnoreCase(Constant.YES);
    }

    private boolean isBtrDamageMeltedBlast(){

        if(spinnerTopLidPending==null || spinnerContainer==null){
            return false;
        }
        if(spinnerTopLidPending.getSelectedItem()==null || spinnerContainer.getSelectedItem()==null){
            return false;
        }

        if(ltyVisualInspactionSpinner.getVisibility()==VISIBLE &&
                (!spinnerTopLidPending.getSelectedItem().toString().equalsIgnoreCase("Okay") && spinnerTopLidPending.getSelectedItemPosition()!=0) ||
                (!spinnerContainer.getSelectedItem().toString().equalsIgnoreCase("Okay")&& spinnerContainer.getSelectedItemPosition()!=0)){
             return true;
        }

        return false;
    }

    private boolean isFieldSolutionReplacement(){

        if(spinnerFieldSolution==null){
            return false;
        }
        if(spinnerFieldSolution.getSelectedItem()==null){
            return false;
        }

        if(fieldSolutionList.isEmpty()){
            return false;
        }

        if(filedSolutionCode.isEmpty()){
            return false;
        }

        if(fieldSolutionList.size()<=spinnerFieldSolution.getSelectedItemPosition()){
            return false;
        }

       if (spinnerFieldSolution.getSelectedItemPosition()>0 &&
                filedSolutionCode.contains(fieldSolutionList.get(spinnerFieldSolution.getSelectedItemPosition()).getSolutioncode()))
        {
            return true;

        }

        return false;
    }

    private void apiCallBeforePunchIn() {

        getAttendanceStatus();

        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.getJobDetails +complaint_no, Constant.JOB_DETAIL_API);
        dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.ELECTRIC_FAIL, Constant.ELECTRIC_FAIL_RESPONSE);


    }

    private void editDetails(EditCustomer editType) {

        Bundle bundle = new Bundle ();

        bundle.putString("doc_no",complaintMasterModel.getJob_no());
        bundle.putString("customer_id",complaintMasterModel.getCust_id());
        bundle.putString("type","JOB");
        bundle.putString("eid",sharedPrefs.getEngId());

        if(editType.equals(EditCustomer.NAME)){
            bundle.putString("EDIT_TO",EditCustomer.NAME.name());
            bundle.putString("old",complaintMasterModel.getName());
            EditAlert addressEditAlert1 = new EditAlert();
            addressEditAlert1.setEditListener(this);
            addressEditAlert1.show(getFragmentManager(),"");
            addressEditAlert1.setArguments(bundle);
        }else if(editType.equals(EditCustomer.ADDRESS)){
            bundle.putString("EDIT_TO",EditCustomer.ADDRESS.name());
            bundle.putString("old",complaintMasterModel.getAddress1());
            EditAlert addressEditAlert1 = new EditAlert();
            addressEditAlert1.setEditListener(this);
            addressEditAlert1.show(getFragmentManager(),"");
            addressEditAlert1.setArguments(bundle);
        }else if(editType.equals(EditCustomer.REGISTER)){
            bundle.putString("job",complaintMasterModel.getJob_no());
            bundle.putString("mob",complaintMasterModel.getContact_no());
            bundle.putString("from","Btr");
            CusDetailsFromMobileAlert addressEditAlert1 = new CusDetailsFromMobileAlert();
            addressEditAlert1.setListener(this);
            addressEditAlert1.show(getFragmentManager(),"");
            addressEditAlert1.setArguments(bundle);
        }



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


        binding.otherImgEdit.setOnClickListener(view -> {

            Intent i = new Intent(this, SerialValidationActivity.class);
            i.putExtra("status","BTR");
            i.putExtra("id", complaintMasterModel.getJob_no());
            i.putExtra("serial_no", complaintMasterModel.getSerial_no());
            startActivityForResult(i,Constant.RETURN_PENDING_LIST);
        });

        binding.editName.setOnClickListener(v -> {
           // editDetails(EditCustomer.NAME);
            if(registerCustomerValid()){
                editDetails(EditCustomer.REGISTER);
            }else{
                editDetails(EditCustomer.NAME);
            }
        });

        edit_address.setOnClickListener(v -> {editDetails(EditCustomer.ADDRESS);});

        binding.btnFindPincode.setOnClickListener(v -> {

            pincodeSaveBtnVisiblity(false);

            String pin = binding.pincodeEd.getText().toString().trim();
            if(pin.isEmpty()){
                Toast.makeText(this, "Please Enter Pincode", Toast.LENGTH_SHORT).show();
            }else if(pin.length()!=6){
                Toast.makeText(this, "Invalid Pincode length shoulb be 6", Toast.LENGTH_SHORT).show();
            }else{
                viewModel.fetchLocationByPincode(pin);
            }
        });

        binding.btnSavePincode.setOnClickListener(v -> {
            String pin = binding.pincodeEd.getText().toString().trim();

            if(pin.isEmpty()){
                Toast.makeText(this, "Pincode can't be empty", Toast.LENGTH_SHORT).show();
            }else if(pin.length()!=6){
                Toast.makeText(this, "Invalid Pincode length shoulb be 6", Toast.LENGTH_SHORT).show();
            }else {
                String type = "JOB";
                String docNo = complaintMasterModel != null ? complaintMasterModel.getJob_no() : "";
                String custId = complaintMasterModel != null ? complaintMasterModel.getCust_id() : "";
                String state = complaintMasterModel != null && complaintMasterModel.getState() != null ? complaintMasterModel.getState() : "";
                String city = complaintMasterModel != null && complaintMasterModel.getCity() != null ? complaintMasterModel.getCity() : "";
                String eid = sharedPrefs != null ? sharedPrefs.getEngId() : "";
                viewModel.updateCustomerPincode(type, docNo, custId, pin, state, city, eid, "", "", "");
            }
        });

        binding.metDataBtn.setOnClickListener(c-> {
            Intent intent = new Intent(BatteryRepairEdit.this, TestMethodMet.class);
            intent.putExtra("jobNo",complaint_no);
            startActivity(intent);
        });

        btnTelephoniceResolved.setOnClickListener(v->{
            if(!invalideNameAddress()){
                Intent intent =new Intent(this, TelephonicResolved.class);
                intent.putExtra("jobNo",complaintMasterModel.getJob_no());
                intent.putExtra("typeBtr","true");
                startActivityForResult(intent,Constant.TELEPHONIC_RESOLVED);
            }else{
                showResponse("Please Edit Customer Detail First : Name and Address ");
            }

        });

        serialNumberImageCamera.setOnClickListener(v -> serialPicker.captureFromCamera());
        serialNumberImageGallery.setOnClickListener(v -> serialPicker.pickFromGallery());

        serialNumberImageView.setOnClickListener((View v) -> imageview3());

        batteryCam1.setOnClickListener(v -> wtyPicker.captureFromCamera());
        batteryGallary1.setOnClickListener(v -> wtyPicker.pickFromGallery());

        batteryCam2.setOnClickListener(v -> invoicePicker.captureFromCamera());
        batteryGallary2.setOnClickListener(v -> invoicePicker.pickFromGallery());

        batteryCam3.setOnClickListener(v -> chargerPicker.captureFromCamera());
        batteryGallary3.setOnClickListener(v -> chargerPicker.pickFromGallery());

        batteryCam4.setOnClickListener(v -> ocvPicker.captureFromCamera());
        batteryGallary4.setOnClickListener(v -> ocvPicker.pickFromGallery());

        captureSignatureImageView.setOnClickListener((View view) -> signatureView());
        signatureImageViewGallery.setOnClickListener(v -> signaturePicker.pickFromGallery());

        batteryImageCameraIV.setOnClickListener(v -> batteryPicker.captureFromCamera());
        batteryImageGalleryIV.setOnClickListener(v -> batteryPicker.pickFromGallery());

        LocationBtn.setOnClickListener((View v) -> attendence_statusLoc());
        serialNumberValidate.setOnClickListener((View v) -> serialNumberValidate());

        punchInBtn.setOnClickListener(view -> punchInClick());
        previewBtn.setOnClickListener(view -> previewClick());
        SCMBtn.setOnClickListener(v -> scmCodeReSend());
        rejectionBtn.setOnClickListener(v -> onBackPressed());

        binding.customerPhoneTv.setOnClickListener((View v) -> {

            try {
                registerReceiver(callDurationReceiver, filter);
            } catch (Exception e) {
              Log.e("Exception", e.getMessage());
            }
            String Number ="";
            if(complaintMasterModel.getUse_alt_no().equalsIgnoreCase("Yes") && !complaintMasterModel.getAlternate_contact().isEmpty()){
                callDuration = complaintMasterModel.getAlternate_contact();
                Number = complaintMasterModel.getAlternate_contact();
            }else{
                callDuration = binding.customerPhoneTv.getText().toString();
                Number = binding.customerPhoneTv.getText().toString();
            }

            PendingEdit.callsave = 1;
            DialerHelper.open(this,Number);

        });

        btnBeforeCharging.setOnClickListener(v ->{
            Intent intent;

            if(complaintMasterModel.getInitial_btr().equalsIgnoreCase("D")){
                intent = new Intent(BatteryRepairEdit.this, VisualInspectionView.class);
            }
            else{
                intent = new Intent(BatteryRepairEdit.this, VisualInspectionEditSave.class);
            }
            intent.putExtra("btn","starting");
            intent.putExtra("MetStatus",binding.spinnerMETInstalled.getSelectedItem().toString());
            intent.putExtra("job_no",complaint_no);
            intent.putExtra("job_type","btr");
            startActivityForResult(intent, 10001);
        });

        btnAfterCharging.setOnClickListener(v -> {

            Intent intent;
            if(complaintMasterModel.getFinal_btr().equalsIgnoreCase("D")) {
                intent = new Intent(BatteryRepairEdit.this, VisualInspectionView.class);
            }
            else {
                intent = new Intent(BatteryRepairEdit.this, VisualInspectionEditSave.class);
            }
            intent.putExtra("btn", "After");
            intent.putExtra("MetStatus",binding.spinnerMETInstalled.getSelectedItem().toString());
            intent.putExtra("job_no", complaint_no);
            intent.putExtra("job_type","btr");
            startActivityForResult(intent, 10002);

        });

    }

    private void pincodeSaveBtnVisiblity(boolean b) {
        if(b){
            binding.btnSavePincode.setVisibility(VISIBLE);
        }else{
            binding.btnSavePincode.setVisibility(GONE);
        }

    }

    public void scmCodeReSend(){

        try {

            String API =SharedPere.Companion.getBaseUrl()+WebApi.SND_SMS + complaint_no;

            ProgressDialog progressDialog = new ProgressDialog(this);
            progressDialog.setMessage("Please wait..");
            progressDialog.setCancelable(false);
            progressDialog.show();

            StringRequest strreq = new StringRequest(Request.Method.POST, API, response -> {
                try {
                    progressDialog.dismiss();
                    if(response != null){
                        try {
                            JSONArray jsonArray = new JSONArray(response);
                            JSONObject obj = (JSONObject) jsonArray.get(0);
                            Toast.makeText(this, ""+obj.getString("err_msg"), Toast.LENGTH_SHORT).show();
                            String scm_code= obj.getString("scm");
                            String scm_code2= obj.getString("scm2");
                            String scm_code3= obj.getString("scm3");
                            complaintMasterModel.setScm(scm_code);
                            complaintMasterModel.setScm2(scm_code2);
                            complaintMasterModel.setScm3(scm_code3);
                            isScmResend =true;
                        }catch (Exception e){
                            e.printStackTrace();
                            isScmResend =false;
                        }
                    }
                    Toast.makeText(getApplicationContext(), "SMS has been sent..", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    e.printStackTrace();
                    isScmResend =false;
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
                isScmResend =false;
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


    private void previewClick(){

     //  viewModel.getModelValidation(complaintMasterModel.getSerial_no());

        if(!ValidateInput()){
            return;
        }

        if(ltyCancelReason.getVisibility()==VISIBLE && !ValidateCancel()){
           return ;
        }

        JSONArray saveDetailJson = saveDetailJsonValidation();
        JSONArray imageJson = imageJsonValidation();

        String partner_name,partner_mobile,charger_removed="",pending_reason="",scm_code="",partnerLocation="",replacment_request="";

        if(isScmResend){
            scm_code=SCMEd.getText().toString();
        }

        if(partnerLocationSpinner.getSelectedItem()!=null){
            partnerLocation = partnerLocationSpinner.getVisibility()==VISIBLE? partnerLocationSpinner.getSelectedItem().toString():partnerLocationTv.getText().toString();
        }else{
            partnerLocation= partnerLocationTv.getText().toString()==null?"":partnerLocationTv.getText().toString();
        }

        partner_mobile = partnerMobileEd.getVisibility()==VISIBLE?partnerMobileEd.getText().toString():partnerMobileTv.getText().toString();
        partner_name = partnerNameEd.getVisibility()==VISIBLE?partnerNameEd.getText().toString():partnerNameTv.getText().toString();


        if(spinnerChargerRemoved !=null && spinnerChargerRemoved.getSelectedItem()!=null){
            if(isChargerInstalled){
                charger_removed=spinnerChargerRemoved.getSelectedItem().toString()==null?"":spinnerChargerRemoved.getSelectedItem().toString();
            }
        }

        if(spinnerPendingReason !=null && spinnerPendingReason.getSelectedItem()!=null){
            if(isRepairStatusPending){
                pending_reason=spinnerPendingReason.getSelectedItem().toString();
            }
        }

        String partnerType="",partnerTypeName="";

        if(spinnerPartnerType.getSelectedItem()!=null && spinnerPartnerType.getSelectedItemPosition()!=0){
          partnerType = spinnerPartnerType.getSelectedItem().toString();
          partnerTypeName =tvPartnerTypeDetails.getText().toString()==null?"":tvPartnerTypeDetails.getText().toString();
        }


        if(spinnerReplacementRequest !=null && spinnerReplacementRequest.getSelectedItem()!=null && spinnerReplacementRequest.getVisibility()==VISIBLE){
            if(isFieldSolutionReplacement){
                replacment_request=spinnerReplacementRequest.getSelectedItem().toString();
            }
        }

        String productUseInData="",nonRecommendedData="";
        if(spinnerProductUsedIn.getSelectedItem()!=null && spinnerProductUsedIn.getSelectedItemPosition()!=0){
            productUseInData = spinnerProductUsedIn.getSelectedItem().toString();
            if(spinnerNonRecommended.getSelectedItem()!=null && spinnerNonRecommended.getSelectedItemPosition()!=0){
                nonRecommendedData = spinnerNonRecommended.getSelectedItem().toString();
            }
        }

        BatteryPreviewModel batteryPreviewModel = new BatteryPreviewModel();
        batteryPreviewModel.setComplaintMasterModel(complaintMasterModel);


        batteryPreviewModel.setPhysical_condition(physicalConditionSpinner.getSelectedItem().toString());
        batteryPreviewModel.setComplaint_attent_point(compAttendSpinner.getSelectedItem().toString());
        batteryPreviewModel.setPartnerIsCustomer(isPartnerCustomer);

        batteryPreviewModel.setPartner_name(partner_name);
        batteryPreviewModel.setPartner_mobile(partner_mobile);
        batteryPreviewModel.setPartner_location(partnerLocation);

        batteryPreviewModel.setSoldUnsold(soldUnsoldSpinnner.getSelectedItem().toString());
        batteryPreviewModel.setInvoice(partnerInvoiceTv.getText().toString());
        batteryPreviewModel.setBackupInMin(backupInMinEd.getText().toString());
        batteryPreviewModel.setBackup_in_hrs(backupInHrsEd.getText().toString());
        batteryPreviewModel.setLatitude(punchLat);
        batteryPreviewModel.setLongitude(punchLon);

        batteryPreviewModel.setProblem_observer(spinnerProblemObserver.getSelectedItem().toString());
        batteryPreviewModel.setRepair_status_code(repairStatusList.get(spinnerRepairStatus.getSelectedItemPosition()).getStatus_id());

        if(ltyVisualInspactionSpinner.getVisibility()==VISIBLE){
            batteryPreviewModel.setTop_lid(spinnerTopLidPending.getSelectedItem().toString());
            batteryPreviewModel.setTerminal(spinnerPendingTerminal.getSelectedItem().toString());
            batteryPreviewModel.setContainer(spinnerContainer.getSelectedItem().toString());
            batteryPreviewModel.setWaterLevel(spinnerWaterlevel.getSelectedItem().toString());
        }else{
            batteryPreviewModel.setTop_lid(tvTopLidPending.getText().toString());
            batteryPreviewModel.setTerminal(tvPendingTerminal.getText().toString());
            batteryPreviewModel.setContainer(tvContainer.getText().toString());
            batteryPreviewModel.setWaterLevel(tvWaterlevel.getText().toString());
        }

        batteryPreviewModel.setCharger_installed(spinnerChargerInstalled.getSelectedItem().toString());
        batteryPreviewModel.setIsChargerInstalled(isChargerInstalled);
        batteryPreviewModel.setCharger_removed(charger_removed);

        batteryPreviewModel.setField_solution(spinnerFieldSolution.getSelectedItem().toString());
        batteryPreviewModel.setIsFieldSolutionReplacement(isFieldSolutionReplacement);
        batteryPreviewModel.setReplacement_request(replacment_request);
        batteryPreviewModel.setRepair_status(spinnerRepairStatus.getSelectedItem().toString());
        batteryPreviewModel.setComplaintIsPending(isRepairStatusPending);
        batteryPreviewModel.setPending_reason(pending_reason);

        batteryPreviewModel.setExpected_closer_date(ExpectedCloserDateTV.getText().toString());

        batteryPreviewModel.setElectric_failer_in_hrs(electricFailureInHrsSpinner.getSelectedItem().toString());
        batteryPreviewModel.setIs_scm_resend(isScmResend);
        batteryPreviewModel.setScm_code_resend(scm_code);
        batteryPreviewModel.setComplaint_remark(complainRemarks.getText().toString());
        batteryPreviewModel.setCurrent_loc_time(currentTimeTv.getText().toString());
        batteryPreviewModel.setCurrent_loc(currentLocationLty.getText().toString());
        batteryPreviewModel.setProductUseIn(productUseInData);
        batteryPreviewModel.setNonRecommanded(nonRecommendedData);

        batteryPreviewModel.setImage1Path(file);
        batteryPreviewModel.setImage2Path(file1);
        batteryPreviewModel.setImage3Path(file2);
        batteryPreviewModel.setImage4Path(file4);
        batteryPreviewModel.setImageSerialNoPath(file3);
        batteryPreviewModel.setImageBtrPath(batteryImageFile);
        batteryPreviewModel.setImageSingnaturePath(fileSignature);

        batteryPreviewModel.setPartnerType(partnerType);
        batteryPreviewModel.setPartnerTypeName(partnerTypeName);

        DataSingleton.getInstance().setJsonArray(imageJson);
        DataSingleton.getInstance().setBatteryPreviewModel(batteryPreviewModel);
        DataSingleton.getInstance().setComplaintSaveJson(saveDetailJson);

        Intent intent = new Intent(this, BatteryPreviewSave.class);
        startActivityForResult(intent, Constant.PENDING_LIST_REFRESH_REQUEST_CODE);

    }

    private boolean ValidateCancel() {

        if(spinnerCancelReason.getSelectedItemPosition()==0){
            Toast.makeText(this, "Please Select Cancel Reason", Toast.LENGTH_SHORT).show();
            return false;
        }

      /*  else if(scmLty.getVisibility()==VISIBLE && SCMEd.getText().toString().isEmpty() && notRepairStatus()) {
            Toast.makeText(this, "Enter SCM code", Toast.LENGTH_SHORT).show();
            return false;
        }*/

      /*  else if (scmLty.getVisibility()==VISIBLE && !SCMEd.getText().toString().equalsIgnoreCase(complaintMasterModel.getScm()) && notRepairStatus()) {
            Toast.makeText(this, "Invalid SCM Code, Resend SCM code", Toast.LENGTH_SHORT).show();
            return false;
        }*/

        return true;
    }

    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    private void punchJob(JSONArray jsonArray) {

        try{
            if (jsonArray.length() > 0) {

                JSONObject obj = (JSONObject) jsonArray.get(0);

                if (obj.getInt("status") == 1 ) {
                    Toast.makeText(this, "Success Msg: Status=" + obj.getInt("status"), Toast.LENGTH_SHORT).show();
                    dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.getJobDetails +complaint_no, Constant.JOB_DETAIL_API);
                }
                else {
                    Toast.makeText(this, "Error Msg: Status=" + obj.getInt("status"), Toast.LENGTH_SHORT).show();
                }

            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    private JSONArray imageJsonValidation() {

        JSONArray jsonArray =new JSONArray();
        JSONObject jsonObject =new JSONObject();

        try {

            String wty_img_file="",invoice_img_file="",charger_img_file="",ocv_img_file="";
            String wty_img_Base64="",invoice_img_Base64="",charger_img_Base64="",ocv_img_Base64="";

            if(fileName1.isEmpty()){
                wty_img_file=wtryImagePath;
            }else{
                wty_img_file=fileName1;
                wty_img_Base64=encodedStr1;
            }

            if(fileName2.isEmpty()){
                invoice_img_file=invImagePath;
            }else{
                invoice_img_file=fileName2;
                invoice_img_Base64=encodedStr2;
            }

            if(fileName3.isEmpty()){
                charger_img_file=chargerInstalImagePath;
            }else{
                charger_img_file=fileName3;
                charger_img_Base64=encodedStr3;
            }

            if(fileName6.isEmpty()){
                ocv_img_file=OCVImagePath;
            }else{
                ocv_img_file=fileName6;
                ocv_img_Base64=other_encodedStr;
            }

            jsonObject.put("job_no", complaint_no);

            jsonObject.put("fileName", wty_img_file);
            jsonObject.put("fileName1", invoice_img_file);
            jsonObject.put("fileName2", charger_img_file);

            jsonObject.put("fileName5", ocv_img_file);
            jsonObject.put("fileName3",complaintMasterModel.getSr_img_path().isEmpty()? serialFileName:complaintMasterModel.getSr_img_path());

            jsonObject.put("fileName4", signFileName);
            jsonObject.put("fileName5_btr",BatteryIVFile1);

            jsonObject.put("encodedString3", encodedStrSerial);
            jsonObject.put("encodedString",wty_img_Base64 );
            jsonObject.put("encodedString1", invoice_img_Base64);
            jsonObject.put("encodedString2",charger_img_Base64 );
            jsonObject.put("encodedString5",ocv_img_Base64);
            jsonObject.put("encodedString4", encodedStrSign);
            jsonObject.put("encodedString5_btr", batteryEncodedStr1);

            jsonArray.put(0,jsonObject);

        }catch (Exception ee){

        }

        return  jsonArray;
    }

    public void getCityCodeByName(List<PartnerLocationModel> partnerLocationModelList) {
        for(int i=0;i<partnerLocationModelList.size();i++){
            PartnerLocationModel model =partnerLocationModelList.get(i);
            if(complaintMasterModel.getPartner_location().equalsIgnoreCase(model.getCity_code())){
                cityName = model.getCity();
                partnerLocationTv.setText(cityName);
            }

        }

    }

    private JSONArray saveDetailJsonValidation() {

        JSONArray jsonArray =new JSONArray();

        JSONObject jsonObject = new JSONObject();

        try {

            if(complaintMasterModel!=null){

                String job_no = complaintMasterModel.getJob_no()==null?"":complaintMasterModel.getJob_no();
                String model = complaintMasterModel.getModel()==null?"":complaintMasterModel.getModel();
                String model_id = complaintMasterModel.getModelid()==null?"":complaintMasterModel.getModelid();
                String watty_status = complaintMasterModel.getWarranty_status()==null?"":complaintMasterModel.getWarranty_status();
                String dop = complaintMasterModel.getDop()==null?"":complaintMasterModel.getDop();
                String serial_no = complaintMasterModel.getSerial_no()==null?"":complaintMasterModel.getSerial_no();
                String backup_in_min = backupInMinEd.getText() ==null?"":backupInMinEd.getText().toString();
                String backup_in_hrs = backupInHrsEd.getText() ==null?"":backupInHrsEd.getText().toString();
                String expected_close_date = ExpectedCloserDateTV.getText() ==null?"":ExpectedCloserDateTV.getText().toString();
                String scm = SCMEd.getText() == null?"":SCMEd.getText().toString();
                String complaint_remark = complainRemarks .getText() ==null?"":complainRemarks.getText().toString();
                String physical_condition = physicalConditionSpinner.getSelectedItemPosition() == 0?"":physicalConditionList.get(physicalConditionSpinner.getSelectedItemPosition()).getId();
                String sold_unsold = soldUnsoldSpinnner.getSelectedItemPosition() == 0?"":soldUnsoldSpinnner.getSelectedItem().toString();
                String comp_attend = compAttendSpinner.getSelectedItemPosition() == 0?"":compAttendSpinner.getSelectedItem().toString();
                String problem_observerd = spinnerProblemObserver.getSelectedItemPosition() == 0?"":problemObserverList.get(spinnerProblemObserver.getSelectedItemPosition()).getSymp_code();
                String charger_installed = spinnerChargerInstalled.getSelectedItemPosition() == 0?"":spinnerChargerInstalled.getSelectedItem().toString();
                String field_solution = spinnerFieldSolution.getSelectedItemPosition() == 0?"":fieldSolutionList.get(spinnerFieldSolution.getSelectedItemPosition()).getSolutioncode();
                String electric_fail_in_hrs = electricFailureInHrsSpinner.getSelectedItemPosition() == 0?"":electricFailureInHrsSpinner.getSelectedItem().toString();
                String invoice_no = partnerInvoiceTv.getText() ==null?"":partnerInvoiceTv.getText().toString().toUpperCase();

                String repiar_status = repairStatusList.get(spinnerRepairStatus.getSelectedItemPosition()).getStatus_id();
                String app_version = getPackageManager().getPackageInfo(getPackageName(),0).versionName;
                String replacement_request ="";
                if(isFieldSolutionReplacement){
                   replacement_request = "Replacement Request";
                }

                jsonObject.put("job_no",job_no);
                jsonObject.put("eid",sharedPrefs.getEngId());
                jsonObject.put("latitude", Double.toString(latitude));
                jsonObject.put("longitude", Double.toString(longitude));
                jsonObject.put("app_version",app_version);
                jsonObject.put("date_time", currentTimeTv.getText().toString());
                jsonObject.put("location_address", currentLocationTv.getText().toString());
                jsonObject.put("serial_no",serial_no);
                jsonObject.put("model",model);
                jsonObject.put("model_id",model_id);
                jsonObject.put("dop",dop);
                jsonObject.put("backup_in_min",backup_in_min);
                jsonObject.put("backup_in_hours",backup_in_hrs);
                jsonObject.put("physical_condition",physical_condition);
                jsonObject.put("warranty_status",watty_status);
                jsonObject.put("remark",complaint_remark);
                jsonObject.put("solution_code",field_solution);
                jsonObject.put("repl_req_flag",replacement_request);
                jsonObject.put("repair_status",repiar_status);
                jsonObject.put("c_type","Repair");
                jsonObject.put("voc_code",problem_observerd);
                jsonObject.put("expected_close_date",expected_close_date);
                jsonObject.put("electric_fail_hrs",electric_fail_in_hrs);
                jsonObject.put("s_c_m",scm);
                jsonObject.put("invoice_no",invoice_no);
                jsonObject.put("sold_unsold",sold_unsold);
                jsonObject.put("comp_attend",comp_attend);

                if(ltyVisualInspactionSpinner.getVisibility()==VISIBLE){

                    jsonObject.put("top_lid",spinnerTopLidPending.getSelectedItem().toString());
                    jsonObject.put("containter",spinnerContainer.getSelectedItem().toString());
                    jsonObject.put("terminal",spinnerPendingTerminal.getSelectedItem().toString());
                    jsonObject.put("water_level",spinnerWaterlevel.getSelectedItem().toString());

                }
                else{

                    jsonObject.put("top_lid",tvTopLidPending.getText().toString());
                    jsonObject.put("containter",tvContainer.getText().toString());
                    jsonObject.put("terminal",tvPendingTerminal.getText().toString());
                    jsonObject.put("water_level",tvWaterlevel.getText().toString());

                }

                jsonObject.put("path_img_serial",complaintMasterModel.getSr_img_path().isEmpty()? serialFileName:complaintMasterModel.getSr_img_path());
                jsonObject.put("path_img",fileName1);
                jsonObject.put("path_img1",fileName2);
                jsonObject.put("path_img2",fileName3);
                jsonObject.put("fileName5",fileName6);
                jsonObject.put("path_img_sign",signFileName);
                jsonObject.put("path_img4_btr",BatteryIVFile1);

               String partner_location="";

               if(partnerLocationList!=null && partnerLocationList.size()>0){
                  partner_location  = partnerLocationSpinner.getVisibility()==VISIBLE?partnerLocationList.get(partnerLocationSpinner.getSelectedItemPosition()).getCity_code():complaintMasterModel.getPartner_location();
               }

               String  partner_mobile = partnerMobileEd.getVisibility()==VISIBLE?partnerMobileEd.getText().toString():partnerMobileTv.getText().toString();
               String  partner_name = partnerNameEd.getVisibility()==VISIBLE?partnerNameEd.getText().toString():partnerNameTv.getText().toString();


               jsonObject.put("partner_name",partner_name);
               jsonObject.put("partner_mobile",partner_mobile);
               jsonObject.put("partner_location",partner_location);


               JSONArray jsonArrayPartnerDetail= new JSONArray();

                if(compAttendSpinner.getSelectedItemPosition()!=0 || soldUnsoldSpinnner.getSelectedItemPosition()==1){

                    JSONObject jsonObjectPertnerDetail = new JSONObject();

                    jsonObjectPertnerDetail.put("partner_name",partner_name);
                    jsonObjectPertnerDetail.put("partner_mobile",partner_mobile);
                    jsonObjectPertnerDetail.put("partner_location",partner_location);

                    jsonArrayPartnerDetail.put(0,jsonObjectPertnerDetail);

                }

                if(compAttendSpinner.getSelectedItemPosition()==1){
                    jsonObject.put("customer_detail",jsonArrayPartnerDetail);
                }else if(compAttendSpinner.getSelectedItemPosition()==1){
                    jsonObject.put("dealer_detail",jsonArrayPartnerDetail);
                }else if(compAttendSpinner.getSelectedItemPosition()==1){
                    jsonObject.put("detail_detail",jsonArrayPartnerDetail);
                }else{
                    jsonObject.put("comp_attend_detail",jsonArrayPartnerDetail);
                }

                jsonObject.put("charger_installed",charger_installed);

                if(spinnerChargerInstalled.getSelectedItem().toString().equalsIgnoreCase(Constant.INV) ||
                        spinnerChargerInstalled.getSelectedItem().toString().equalsIgnoreCase("YES")){
                    String charger_removed = spinnerChargerRemoved.getSelectedItemPosition() == 0?"":spinnerChargerRemoved.getSelectedItem().toString();
                    jsonObject.put("charger_removed",charger_removed);
                }

                if(ltyPendingReason.getVisibility() == VISIBLE ){
                    String pending_status = spinnerPendingReason.getSelectedItemPosition() == 0?"":pendingReasonList.get(spinnerPendingReason.getSelectedItemPosition()).getId();
                    jsonObject.put("close_reason",spinnerRepairStatus.getSelectedItem().toString());
                    jsonObject.put("pending_reason",pending_status);
                }

                //Load in Wtt
                jsonObject.put("load_in_wtt",tvLoadInWtt.getText().toString());

                String partnerid="",partnerType="";

                if(!partnerTypeList.isEmpty()){
                    partnerid = partnerTypeList.get(spinnerPartnerType.getSelectedItemPosition()).getSapId();
                    partnerType= partnerTypeList.get(spinnerPartnerType.getSelectedItemPosition()).getType();
                }

                jsonObject.put("partnerId",partnerid);
                jsonObject.put("partnerType",partnerType);

                String productUseInData="",nonRecommendedData="";
                if(spinnerProductUsedIn.getSelectedItem()!=null && spinnerProductUsedIn.getSelectedItemPosition()!=0){
                    productUseInData = spinnerProductUsedIn.getSelectedItem().toString();
                    if(spinnerNonRecommended.getSelectedItemPosition()!=0 && !nonRecommendedModelsList.isEmpty()){
                        nonRecommendedData = nonRecommendedModelsList.get(spinnerNonRecommended.getSelectedItemPosition()).getId();
                    }
                }

                jsonObject.put("product_used_in",productUseInData);
                jsonObject.put("non_recommended",nonRecommendedData);

                if(ltyCancelReason.getVisibility()==VISIBLE){
                   jsonObject.put("cancel_reason",cancelReasonList.get(spinnerCancelReason.getSelectedItemPosition()).getId());
                }

                if(binding.ltyMETInstalled.getVisibility()==VISIBLE && binding.spinnerMETInstalled.getSelectedItemPosition()!=0
                        && binding.spinnerMETInstalled.getSelectedItem()==null){
                   jsonObject.put("test_met",binding.spinnerMETInstalled.getSelectedItem().toString());
                }
                else{
                    jsonObject.put("test_met","");
                }

                jsonObject.put("temp",binding.tvLTemp.getText().toString());

            }

        } catch (Exception ee){
            ee.printStackTrace();
        }
        jsonArray.put(jsonObject);
        return jsonArray;
    }

    private boolean ValidateInput() {

        if(ltyCancelReason.getVisibility()==VISIBLE){
         return true;
      }
        String name = ValidationManagerKt.validateName(binding.customerNameTv.getText().toString());
        String phone  = ValidationManagerKt.isPhoneValid(binding.customerPhoneTv.getText().toString());
        String address  = ValidationManagerKt.validateAddress(binding.customerAddressTv.getText().toString());

        if(!name.isEmpty()){
            Toast.makeText(this, "Invalid Name:\n"+name, Toast.LENGTH_SHORT).show();
            return false;
        }

        if(!phone.isEmpty()){
            Toast.makeText(this, "Invalid Phone:\n"+phone, Toast.LENGTH_SHORT).show();
            return false;
        }

        if(!address.isEmpty()){
            Toast.makeText(this, "Invalid Address\n"+address, Toast.LENGTH_SHORT).show();
            return false;
        }

        ValidationResult pincodeResult = ValidationManagerKt.validatePinCode(binding.pincodeEd.getText().toString());

        if (pincodeResult instanceof ValidationResult.Invalid) {

            ValidationResult.Invalid invalid = (ValidationResult.Invalid) pincodeResult;

            Toast.makeText(this, invalid.getMessage(), Toast.LENGTH_SHORT).show();
            return false;
        }

        if(binding.customerCityTv.getText().toString().isEmpty()){
            Toast.makeText(this, "Invalid City", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(binding.customerState.getText().toString().isEmpty()){
            Toast.makeText(this, "Invalid State", Toast.LENGTH_SHORT).show();
            return false;
        }
        if(binding.customerAddressTv.getText().toString().isEmpty() || binding.customerAddressTv.getText().toString().startsWith("FSE Please update customer address during FRT")){
            Toast.makeText(this, "Customer Address cannot be blank.", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(binding.customerNameTv.getText().toString().isEmpty() || binding.customerNameTv.getText().toString().startsWith(Constant.FRT_EDITABLE)){
            Toast.makeText(this, "Customer name cannot be blank.", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (binding.whatsAppSpinnerLty2.getVisibility() == VISIBLE  && complaintMasterModel.getWhatsapp_no().isEmpty()){
            Toast.makeText(this, "Please save WhatsApp Number", Toast.LENGTH_SHORT).show();
            return false;
        }

      int backinmin =backupInMinEd.getText().toString().isEmpty()?0:Integer.parseInt(backupInMinEd.getText().toString());

      if(physicalConditionSpinner.getSelectedItemPosition()==0){
            Toast.makeText(this, "Select Physical Condition", Toast.LENGTH_SHORT).show();
            return false;
        }else if(compAttendSpinner.getSelectedItemPosition()==0){
            Toast.makeText(this, "Select Complaint Attend Point", Toast.LENGTH_SHORT).show();
            return false;
        }
        else if(ltyComplaintAttendDetail.getVisibility() == VISIBLE && partnerNameEd.getText().toString().isEmpty() && partnerNameEd.getVisibility()==VISIBLE){
            Toast.makeText(this, " Enter "+partnerNameTitle.getText().toString(), Toast.LENGTH_SHORT).show();
            return false;
        }
        else if((ltyComplaintAttendDetail.getVisibility() == VISIBLE &&
                partnerMobileEd.getVisibility()==VISIBLE) && (partnerMobileEd.getText().toString().isEmpty() || partnerMobileEd.getText().toString().length() < 10)){
            Toast.makeText(this, "Enter "+partnerMobileTitle.getText().toString(), Toast.LENGTH_SHORT).show();
            return false;
        }else if(ltyComplaintAttendDetail.getVisibility() == VISIBLE && partnerLocationSpinner.getSelectedItemPosition()==0  && partnerLocationSpinner.getVisibility()==VISIBLE){
            Toast.makeText(this, "Select "+partnerLocationTitle.getText().toString(), Toast.LENGTH_SHORT).show();
            return false;
        }else if(soldUnsoldSpinnner.getSelectedItemPosition()==0){
            Toast.makeText(this, "Select Sold/Unsold", Toast.LENGTH_SHORT).show();
            return false;
        }else if(SerialWrtyValidationTV.getText().toString().trim().equalsIgnoreCase("")){
            Toast.makeText(this, "Invalide serial number cann't be empty", Toast.LENGTH_SHORT).show();
            return false;
        }/*else if(SerialWrtyValidationTV.getText().toString().trim().equalsIgnoreCase("")||SerialWrtyValidationTV.getText().toString().startsWith("Z") ||
                SerialWrtyValidationTV.getText().toString().startsWith("z")){
            showResponse("Invalide Serial Number, Please Edit Serial No.");
            return false;
        }*/else if((serialNumberImageView.getDrawable() == null || flagSerialNumberImageMandatory ) && complaintMasterModel.getSr_img_flag().equalsIgnoreCase("FALSE") ){
            showResponse("Serial Number Image Mandatory");
            return false;
        }else if(spinnerWaterlevel.getSelectedItemPosition()==0 && binding.ltyheadingVisualInspection.getVisibility()==VISIBLE && ltyVisualInspactionSpinner.getVisibility()==VISIBLE && spinnerWaterlevel.getVisibility()==VISIBLE) {
          Toast.makeText(this, "Select Water Level First", Toast.LENGTH_SHORT).show();
          return false;
        }else if(spinnerTopLidPending.getSelectedItemPosition()==0 && binding.ltyheadingVisualInspection.getVisibility()==VISIBLE && ltyVisualInspactionSpinner.getVisibility()==VISIBLE && spinnerTopLidPending.getVisibility()==VISIBLE) {
          Toast.makeText(this, "Please Select Top Lid ", Toast.LENGTH_SHORT).show();
          return false;
        }else if(spinnerContainer.getSelectedItemPosition()==0 && binding.ltyheadingVisualInspection.getVisibility()==VISIBLE && ltyVisualInspactionSpinner.getVisibility()==VISIBLE && spinnerContainer.getVisibility()==VISIBLE) {
          Toast.makeText(this, "Please Select Container", Toast.LENGTH_SHORT).show();
          return false;
        }else if(spinnerPendingTerminal.getSelectedItemPosition()==0 && binding.ltyheadingVisualInspection.getVisibility()==VISIBLE && ltyVisualInspactionSpinner.getVisibility()==VISIBLE && spinnerPendingTerminal.getVisibility()==VISIBLE) {
          Toast.makeText(this, "Please Select Terminal", Toast.LENGTH_SHORT).show();
          return false;
        }
        else if(!complaintMasterModel.getInitial_btr().equalsIgnoreCase("D")
                && btnBeforeCharging.getVisibility()==VISIBLE) {
            Toast.makeText(this, "Please fill \"Report Before Test\" readings first", Toast.LENGTH_SHORT).show();
            return false;
        }
        else if(!complaintMasterModel.getFinal_btr().equalsIgnoreCase("D")
                && btnAfterCharging.getVisibility()==VISIBLE) {
            Toast.makeText(this, "Please fill \"Report After Test\"   readings first", Toast.LENGTH_SHORT).show();
            return false;
        }else if(spinnerProblemObserver.getSelectedItemPosition()==0){
            Toast.makeText(this, "Select Problem Observer", Toast.LENGTH_SHORT).show();
            return false;
        }else if(ltyChargerInstalled.getVisibility()==VISIBLE && spinnerChargerInstalled.getSelectedItemPosition()==0 ){
            Toast.makeText(this, "Select Charger Installed", Toast.LENGTH_SHORT).show();
            return false;
        }else if(ltyChargerRemove.getVisibility() ==VISIBLE  && spinnerChargerRemoved.getSelectedItemPosition()==0){
            Toast.makeText(this, "Select Charger Removed", Toast.LENGTH_SHORT).show();
            return false;
        }
        else if(binding.ltyMETInstalled.getVisibility() ==VISIBLE  && binding.spinnerMETInstalled.getSelectedItemPosition()==0){
            Toast.makeText(this, "Select Test Met", Toast.LENGTH_SHORT).show();
            return false;
        }else if(binding.ltyTemp.getVisibility() ==VISIBLE  && (binding.tvLTemp.getText().toString() !=null && binding.tvLTemp.getText().toString().isEmpty())){
            Toast.makeText(this, "Please Enter Temperature", Toast.LENGTH_SHORT).show();
            return false;
        }else if(binding.ltyTemp.getVisibility() ==VISIBLE && invalideTemp(binding.tvLTemp.getText())){
            Toast.makeText(this, "invalide Temperature", Toast.LENGTH_SHORT).show();
            return false;
        }else if(backupInMinEd.getText().toString().isEmpty() && ly_backin_min.getVisibility()==VISIBLE){
            Toast.makeText(this, "Enter Backup In Min ", Toast.LENGTH_SHORT).show();
            return false;
        }else if(backinmin > 59 && ly_backin_min.getVisibility()==VISIBLE ){
            Toast.makeText(this, "Invalid Backup In Min, should be less than 59 min ", Toast.LENGTH_SHORT).show();
            return false;
        }
        else if(backupInHrsEd.getText().toString().isEmpty() && ly_backin_hrs.getVisibility()==VISIBLE){
            Toast.makeText(this, "Enter Backup In Hrs", Toast.LENGTH_SHORT).show();
            return false;
        }else if(spinnerFieldSolution.getSelectedItemPosition()==0){
            Toast.makeText(this, "Select Field Solution", Toast.LENGTH_SHORT).show();
            return false;
        }else if(spinnerRepairStatus.getSelectedItemPosition()==0){
            Toast.makeText(this, "Select Repair Status", Toast.LENGTH_SHORT).show();
            return false;
        }else if(repairStatusList.get(spinnerRepairStatus.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("81") &&
                     (spinnerFieldSolution.getSelectedItem().toString().equalsIgnoreCase("FOUND OK") ||
                     spinnerProblemObserver.getSelectedItem().toString().equalsIgnoreCase("FOUND OK")) ){
            showResponse("You can not Replace part for Found OK Solution or Problem Observer");
            return false;
        }
        else if(spinnerPartnerType.getSelectedItemPosition()==0){
            Toast.makeText(this, "Select Partner Name", Toast.LENGTH_SHORT).show();
            return false;
        }else if(tvPartnerTypeDetails.getText().toString().isEmpty()){
            Toast.makeText(this, "Select Partner Type", Toast.LENGTH_SHORT).show();
            return false;
        }else if(spinnerProductUsedIn.getSelectedItemPosition()==0){
            Toast.makeText(this, "Select Product Used In", Toast.LENGTH_SHORT).show();
            return false;
        }else if(spinnerNonRecommended.getSelectedItemPosition()==0 && ltyNonRecommended.getVisibility()==VISIBLE){
            Toast.makeText(this, "Select  Non Recommended", Toast.LENGTH_SHORT).show();
            return false;
        }else if(ltyPendingReason.getVisibility()== VISIBLE && spinnerPendingReason.getSelectedItemPosition()==0){
            Toast.makeText(this, "Select Pending Reason", Toast.LENGTH_SHORT).show();
            return false;
        }/*else if(electricFailureInHrsSpinner.getSelectedItemPosition()==0){
            Toast.makeText(this, "Select Electric Failure in Day(Hrs)", Toast.LENGTH_SHORT).show();
            return false;
        }*/else if(scmLty.getVisibility()==VISIBLE && SCMEd.getText().toString().isEmpty() && !notItemProblemObserver() && notRepairStatus()) {
            Toast.makeText(this, "Enter SCM code", Toast.LENGTH_SHORT).show();
            return false;}
      else if (scmLty.getVisibility() == VISIBLE
              && !SCMEd.getText().toString().trim().equalsIgnoreCase(complaintMasterModel.getScm())
              && !SCMEd.getText().toString().trim().equalsIgnoreCase(complaintMasterModel.getScm2())
              && !SCMEd.getText().toString().trim().equalsIgnoreCase(complaintMasterModel.getScm3())
              && !notItemProblemObserver()
              && notRepairStatus()) {

          Toast.makeText(this, "Invalid SCM Code, Resend SCM code", Toast.LENGTH_SHORT).show();
          return false;
      }
        else if (complainRemarks.getText().toString().isEmpty()) {
            Toast.makeText(this, "Enter  Remark", Toast.LENGTH_SHORT).show();
            return false;
        }
        else   if (!Validate.remarkValidation(complainRemarks.getText().toString())) {
          showResponse(Validate.msg);
          return false;
      }
        else if(battery_image1.getDrawable() == null || !wtryImageFlag ){
          showResponse("Battery Condition Image Mandatory");
          return false;
        }
      /*  else if(battery_image2.getDrawable() == null || !invImageFlag ){
          showResponse("Other Image Mandatory");
          return false;
       }*/
       /* else if(battery_image3.getDrawable() == null || !chargerInstalImageFlag){
          showResponse("Charger Inastall Image Mandatory");
          return false;
       }
        else if((battery_image4.getDrawable() == null || !OCVImageFlag)  ){
          showResponse("OCV Reading Image Mandatory");
          return false;
       }*//*else if(encodedStr1.isEmpty() || encodedStr3.isEmpty() || encodedStr2.isEmpty() || other_encodedStr.isEmpty()) {
          Toast.makeText(this, "All Images Mandatory", Toast.LENGTH_SHORT).show();
          return false;
      }*/
      /*else if (batteryEncodedStr1.isEmpty()) {
            Toast.makeText(this, "Battery Images Mandatory", Toast.LENGTH_SHORT).show();
            return false;
        }*/
        /*else if (encodedStrSign.isEmpty()) {
            Toast.makeText(this, "Signature Image Mandatory", Toast.LENGTH_SHORT).show();
            return false;
        }*/else if (currentLocationTv.getText().toString().trim().equals("") && currentTimeTv.getText().toString().trim().equals("")) {
            showResponse("Please Mark location");
            return false;
        }
        else { return true; }


    }

    private boolean notRepairStatus() {

        if(repairStatusList.get(spinnerRepairStatus.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("7")){
            return false;
        }

        return true;
    }


    private boolean notItemProblemObserver() {
        return (problemObserverList.get(spinnerProblemObserver.getSelectedItemPosition()).getSymp_code().equalsIgnoreCase("D2721") ||
                problemObserverList.get(spinnerProblemObserver.getSelectedItemPosition()).getSymp_code().equalsIgnoreCase("D2722"));
    }

    public void showResponse(String res) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(res).setCancelable(false).setPositiveButton("OK", (dialog, id) -> dialog.cancel());
        AlertDialog alert = builder.create();
        alert.setTitle(getString(R.string.app_name));
        alert.show();
    }

    private void signatureView(){
        fileSignature = getOutputMediaFile("_signature");
        if (fileSignature != null) {
            Intent intent = new Intent(BatteryRepairEdit.this, CustomerSignatureActivity.class);
            intent.putExtra("signatureImagePath", fileSignature.getAbsolutePath());
            startActivityForResult(intent, 200);
        }
    }
    private void parseElectricFailResponse(String response) {

        ArrayList<String> electricFailureInHrsList = new ArrayList<>();
        electricFailureInHrsList.add(0, "Please Select");
        int position = 0;
        try {
            JSONArray jsonArray = new JSONArray(response);
            if (jsonArray.length() != 0) {
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = (JSONObject) jsonArray.get(i);
                   /* if (complaintMaster.getElectric_fail_hrs().equalsIgnoreCase(obj.getString("name"))) {
                        position = i + 1;
                    }*/
                    electricFailureInHrsList.add(obj.getString("name"));
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }


        ArrayAdapter<String> electricFailureAdapter = new ArrayAdapter<String>(this, R.layout.spinnertext1, electricFailureInHrsList);

        electricFailureAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        electricFailureInHrsSpinner.setAdapter(electricFailureAdapter);

    }
    private void punchInClick(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                requestPermissions(permsLocation, permsRequestCodeLocationPunch);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        else {
            if(NetUtils.checkConnection(getApplicationContext())) {
                gpsTracker.checkLocationSettings();
                flagCanUpdatePunchLocation = true;

            } else {
                Toast.makeText(getApplicationContext(), "Please turn on internet", Toast.LENGTH_LONG).show();
            }
        }

    }

    public void gallarySignature() {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK);
        photoPickerIntent.setType("image/*"); // Limit to image MIME type
        fileSignature = new File(PATH + "_GL_signature.jpg");
        ImagePath5 = fileSignature.getAbsolutePath();
        RESULT_CODE = 15;
        startActivityForResult(photoPickerIntent, 15);
    }

    private void serialNumberValidate() {

        Intent i = new Intent(this, SerialValidationActivity.class);
        i.putExtra("status","BTR");
        i.putExtra("id", complaintMasterModel.getJob_no());
        i.putExtra("serial_no", complaintMasterModel.getSerial_no());
        startActivityForResult(i,1001);

    }

    public void attendence_statusLoc() {

        pd.show();
        String URL =SharedPere.Companion.getBaseUrl()+WebApi.GET_ATTENDANCE_REPORT + getCurrentDate() + "&to=" + getCurrentDate() + "&eng_id=" +sharedPrefs.getEngId();
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(URL, response ->
        {
            pd.dismiss();
            parseAttendanceDataForLoc(response);
        }, error -> {
            pd.dismiss();
            Toast.makeText(getBaseContext(), "Timeout; Please try Again...", Toast.LENGTH_SHORT).show();
            new Handler(Looper.getMainLooper()).postDelayed(() -> finish(), 1000);
        });
        requestQueue.getCache().clear();
        requestQueue.add(jsonArrayRequest);

    }

    private void getCurrentLocation() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                requestPermissions(permsLocation, permsRequestCodeLocation);
            }
            catch (Exception e) {
               Log.e("Exception",e.toString());
            }
        }
        else
        {
            if (NetUtils.checkConnection(getApplicationContext())) {

                gpsTracker.checkLocationSettings();
                flagCanUpdateLocation = true;

            }
            else {
                Toast.makeText(getApplicationContext(), "Please turn on internet", Toast.LENGTH_LONG).show();
            }
        }
    }

    public void imageview3() {
        loadPhoto(serialNumberImageView);
    }

    public void WtyGalleryClicked() {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK);
        photoPickerIntent.setType("image/*"); // Limit to image MIME type
        file = new File(PATH + "_GL_1.jpg");
        ImagePath1 = file.getAbsolutePath();
        RESULT_CODE = 11;
        startActivityForResult(photoPickerIntent, 11);
    }

    public void btrGallaryClicked() {

        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK);
        photoPickerIntent.setType("image/*"); // Limit to image MIME type
        batteryImageFile = new File(PATH + "_GL_110.jpg");
        batteryImageFilePath = batteryImageFile.getAbsolutePath();

        RESULT_CODE = 110;
        startActivityForResult(photoPickerIntent, 110);
    }
    public void OCVGalleryClicked() {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK);
        photoPickerIntent.setType("image/*"); // Limit to image MIME type
        file4 = new File(PATH + "_GL_Other.jpg");
        ImagePath6 = file4.getAbsolutePath();
        RESULT_CODE = 21;
        startActivityForResult(photoPickerIntent, 21);
    }
    public void InvoiceGalleryClicked() {
        isCamera2Selected=false;
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK);
        photoPickerIntent.setType("image/*"); // Limit to image MIME type
        file1 = new File(PATH + "_GL_2.jpg");
        ImagePath2 = file1.getAbsolutePath();
        RESULT_CODE = 12;
        startActivityForResult(photoPickerIntent, 12);
    }

    public void ChargerInstalledGalleryClicked() {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK);
        photoPickerIntent.setType("image/*");
        file2 = new File(PATH + "_GL_3.jpg");
        ImagePath3 = file2.getAbsolutePath();
        RESULT_CODE = 13;
        startActivityForResult(photoPickerIntent, 13);
    }


    private void parseAttendanceDataForLoc(JSONArray jsonArray) {

        try
        {
            if (jsonArray.length() > 0) {

                String status_in = "", status_out = "";

                for (int i = 0; i < jsonArray.length(); i++)
                {
                    JSONObject jsonObject = (JSONObject) jsonArray.get(i);
                    status_in = jsonObject.getString("status_in");
                    status_out = jsonObject.getString("status_out");
                }

                if (!status_in.isEmpty())
                {
                    getCurrentLocation();
                }
                else
                {
                    Toast.makeText(BatteryRepairEdit.this, "Mark Attendance first...!!!", Toast.LENGTH_SHORT).show();
                    finish();
                }

            }
            else
            {
                Toast.makeText(getBaseContext(), "Attendance not marked..", Toast.LENGTH_SHORT).show();
                finish();
            }

        }
        catch (JSONException e)
        {
            Toast.makeText(this, "Invalid response obtained from server!", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadPhoto(ImageView imageView) {

        try {
            LayoutInflater inflater = (LayoutInflater) this.getSystemService(LAYOUT_INFLATER_SERVICE);
            View layout = inflater.inflate(R.layout.image_show, findViewById(R.id.layout_root));
            ImageView image = layout.findViewById(R.id.fullimage);
            image.setImageDrawable(imageView.getDrawable());
            image.setRotation(90);
            pwindo = new PopupWindow(layout, 900, 1200, true);
            pwindo.showAtLocation(layout, Gravity.CENTER, 0, 0);
            image.setOnClickListener(cancel_button_click_listener);
        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
        }
    }

    private final View.OnClickListener cancel_button_click_listener = new View.OnClickListener() {
        public void onClick(View v) {
            pwindo.dismiss();
        }
    };
    TextView partnerLocationTv,text_reason_rej,text_datatime_rej,tvLoadInWtt,
             currentTimeTv, currentLocationTv,SerialWrtyValidationTV,sr_validate_status,partnerNameTv,partnerMobileTv,tvPartnerTypeDetails,
             productTv,modelTv,dealLocTv,warrantyTv,customerRemarkTv,dopTv,productDetailTv,ExpectedCloserDateTV,estimatedAmtTv, partnerNameTitle,
             partnerMobileTitle,partnerLocationTitle,currentTimeLty,currentLocationLty,tvPendingTerminal,tvContainer,tvTopLidPending,tvWaterlevel, sr_approval_time;
    ImageView battery_image1,battery_image2,battery_image3,battery_image4,invoiceImageView,productImageView,
            serialNumberImageCamera,serialNumberImageGallery,serialNumberImageView,signatureImageView,
            batteryGallary1,batteryGallary2,batteryGallary3,batteryGallary4,batteryCam1,batteryCam2,batteryCam3,batteryCam4,
            captureSignatureImageView,signatureImageViewGallery,addPendingPartRow,removePendingPartRow,batteryImageCameraIV,batteryImageGalleryIV,batteryImageViewIV;
    Button btnTelephoniceResolved,punchInBtn,rejectionBtn,LocationBtn,serialNumberValidate, previewBtn,SCMBtn,btnBeforeCharging,btnAfterCharging,edit_address;

    LinearLayout punchInLyt,lytTelephoniceResolved,remarkPunchInpLyt,ltyComplaintAttendDetail,ltyChargerRemove,lytPendingPart,ltyProductInvoiceImages,ly_backin_hrs,ly_backin_min,ltyChargerInstalled,
            partPendingContainerLayout,ltyPendingReason,ltyCancelReason,ltySaveLtyDetail,ltyReplacementRequest,ltyChargerInstalledHilight,ltyVisualInspactionView,
            ltyVisualInspactionSpinner,ltyNonRecommended,ltyProductUsedIn,scmLty;
    Spinner electricFailureInHrsSpinner,physicalConditionSpinner, compAttendSpinner,partnerLocationSpinner,soldUnsoldSpinnner,spinnerReplacementRequest,
            spinnerFieldResult, spinnerRepairStatus,spinnerPendingReason,spinnerChargerRemoved,spinnerCancelReason,
            spinnerChargerInstalled,spinnerPendingTerminal,spinnerContainer,spinnerTopLidPending,spinnerWaterlevel,spinnerPartnerType,
            spinnerNonRecommended,spinnerProductUsedIn;
    EditText backupInMinEd,backupInHrsEd, partnerNameEd, partnerMobileEd,partnerInvoiceTv, SCMEd,complainRemarks,otherActivityRemarksEd;

    SearchableSpinner spinnerProblemObserver,spinnerFieldSolution;
    private void initView() {

        btnTelephoniceResolved =findViewById(R.id.btn_telephonice_resolved);
        lytTelephoniceResolved =findViewById(R.id.lyt_telephonice_resolved);

        currentLocationTv =findViewById(R.id.currentLocationLty);
        currentTimeTv =findViewById(R.id.currentTimeLty);
        SerialWrtyValidationTV =findViewById(R.id.SerialWrtyValidationTV);
        sr_validate_status =findViewById(R.id.sr_validate_status);
        productTv =findViewById(R.id.productTv);
        modelTv =findViewById(R.id.modelTv);
        dealLocTv =findViewById(R.id.dealLocTv);
        dopTv =findViewById(R.id.dopTv);
        warrantyTv =findViewById(R.id.warrantyTv);
        productDetailTv =findViewById(R.id.productDetailTv);
        customerRemarkTv =findViewById(R.id.customerRemarkTv);
        ExpectedCloserDateTV =findViewById(R.id.ExpectedCloserDateTV);
        estimatedAmtTv =findViewById(R.id.estimatedAmtTv);
        partnerInvoiceTv =findViewById(R.id.partnerInvoiceTv);
        partnerNameTitle =findViewById(R.id.partnerNameTitle);
        partnerMobileTitle =findViewById(R.id.partnerMobileTitle);
        partnerLocationTitle =findViewById(R.id.partnerLocationTitle);
        tvPendingTerminal =findViewById(R.id.tvPendingTerminal);
        tvContainer =findViewById(R.id.tvContainer);
        tvTopLidPending =findViewById(R.id.tvTopLidPending);
        tvWaterlevel =findViewById(R.id.tvWaterlevel);
        sr_approval_time =findViewById(R.id.sr_approval_time);
        partnerLocationTv =findViewById(R.id.partnerLocationTv);
        partnerMobileTv =findViewById(R.id.partnerMobileTv);
        partnerNameTv =findViewById(R.id.partnerNameTv);
        text_datatime_rej =findViewById(R.id.text_datatime_rej);
        text_reason_rej =findViewById(R.id.text_reason_rej);
        tvLoadInWtt =findViewById(R.id.tvLoadInWtt);

        currentTimeLty =findViewById(R.id.currentTimeLty);
        currentLocationLty =findViewById(R.id.currentLocationLty);
        ltyChargerInstalled =findViewById(R.id.ltyChargerInstalled);

        battery_image1 =findViewById(R.id.battery_image1);
        battery_image2 =findViewById(R.id.battery_image2);
        battery_image3 =findViewById(R.id.battery_image3);
        battery_image4 =findViewById(R.id.battery_image4);
        serialNumberImageCamera =findViewById(R.id.serialNumberImageCamera);
        serialNumberImageGallery =findViewById(R.id.serialNumberImageGallery);
        serialNumberImageView =findViewById(R.id.serialNumberImageView);
        signatureImageView =findViewById(R.id.signatureImageView);
        batteryCam1 =findViewById(R.id.batteryCam1);
        batteryCam2 =findViewById(R.id.batteryCam2);
        batteryCam3 =findViewById(R.id.batteryCam3);
        batteryCam4 =findViewById(R.id.batteryCam4);
        batteryGallary1 =findViewById(R.id.batteryGallary1);
        batteryGallary2 =findViewById(R.id.batteryGallary2);
        batteryGallary3 =findViewById(R.id.batteryGallary3);
        batteryGallary4 =findViewById(R.id.batteryGallary4);
        captureSignatureImageView =findViewById(R.id.captureSignatureImageView);
        signatureImageViewGallery =findViewById(R.id.signatureImageViewGallery);
        signatureImageViewGallery =findViewById(R.id.signatureImageViewGallery);
        removePendingPartRow =findViewById(R.id.removePendingPartRow);
        addPendingPartRow =findViewById(R.id.addPendingPartRow);
        batteryImageCameraIV =findViewById(R.id.batteryImageCameraIV);
        batteryImageGalleryIV =findViewById(R.id.batteryImageGalleryIV);
        batteryImageViewIV =findViewById(R.id.batteryImageViewIV);
        invoiceImageView =findViewById(R.id.invoiceImageView);
        productImageView =findViewById(R.id.productImageView);

        backupInMinEd =findViewById(R.id.backupInMinEd);
        backupInHrsEd =findViewById(R.id.backupInHrsEd);
        partnerNameEd =findViewById(R.id.partnerNameEd);
        partnerMobileEd =findViewById(R.id.partnerMobileEd);
        SCMEd =findViewById(R.id.SCMEd);
        otherActivityRemarksEd =findViewById(R.id.otherActivityRemarksEd);
        complainRemarks =findViewById(R.id.complainRemarks);

        electricFailureInHrsSpinner =findViewById(R.id.electricFailureInHrsSpinner);
        physicalConditionSpinner =findViewById(R.id.physicalConditionSpinner);
        compAttendSpinner =findViewById(R.id.compAttendSpinner);
        partnerLocationSpinner =findViewById(R.id.partnerLocationSpinner);
        soldUnsoldSpinnner =findViewById(R.id.soldUnsoldSpinnner);
        spinnerProblemObserver =findViewById(R.id.spinnerProblemObserver);
        spinnerFieldResult =findViewById(R.id.spinnerFieldResult);
        spinnerFieldSolution =findViewById(R.id.spinnerFieldSolution);
        spinnerRepairStatus =findViewById(R.id.spinnerRepairStatus);
        spinnerPendingReason =findViewById(R.id.spinnerPendingReason);
        spinnerCancelReason =findViewById(R.id.spinnerCancelReason);
        spinnerChargerRemoved =findViewById(R.id.spinnerChargerRemoved);
        spinnerChargerInstalled =findViewById(R.id.spinnerChargerInstalled);
        spinnerReplacementRequest =findViewById(R.id.spinnerReplacementRequest);
        ltyReplacementRequest =findViewById(R.id.ltyReplacementRequest);
        spinnerPendingTerminal =findViewById(R.id.spinnerPendingTerminal);
        spinnerContainer =findViewById(R.id.spinnerContainer);
        spinnerTopLidPending =findViewById(R.id.spinnerTopLidPending);
        spinnerWaterlevel =findViewById(R.id.spinnerWaterlevel);
        spinnerPartnerType =findViewById(R.id.spinnerPartnerType);
        tvPartnerTypeDetails =findViewById(R.id.tvPartnerTypeDetails);

        spinnerNonRecommended =findViewById(R.id.spinnerNonRecommended);
        spinnerProductUsedIn =findViewById(R.id.spinnerProductUsedIn);

       // custMobileSaveBtn =findViewById(R.id.custMobileSaveBtn);
        punchInBtn =findViewById(R.id.punchInBtn);
        rejectionBtn =findViewById(R.id.rejectionBtn);
        LocationBtn =findViewById(R.id.LocationBtn);
        serialNumberValidate =findViewById(R.id.serialNumberValidate);
        previewBtn =findViewById(R.id.previewBtn);
        SCMBtn =findViewById(R.id.SCMBtn);
        scmLty =findViewById(R.id.scm_lty);
        btnAfterCharging =findViewById(R.id.btnAfterCharging);
        edit_address =findViewById(R.id.edit_address);
        btnBeforeCharging =findViewById(R.id.btnBeforeCharging);

        punchInLyt =findViewById(R.id.punchInLyt);
        ltyProductInvoiceImages =findViewById(R.id.ltyProductInvoiceImages);
        remarkPunchInpLyt =findViewById(R.id.remarkPunchInpLyt);
        ltyComplaintAttendDetail =findViewById(R.id.ltyComplaintAttendDetail);
        ltyChargerRemove =findViewById(R.id.ltyChargerRemove);
        lytPendingPart =findViewById(R.id.lytPendingPart);
        partPendingContainerLayout =findViewById(R.id.partPendingContainerLayout);
        ltyPendingReason =findViewById(R.id.ltyPendingReason);
        ltyCancelReason =findViewById(R.id.ltyCancelReason);
        ltySaveLtyDetail =findViewById(R.id.ltySaveLtyDetail);
        ltyChargerInstalledHilight =findViewById(R.id.ltyChargerInstalledHilight);
        ltyVisualInspactionView =findViewById(R.id.ltyVisualInspactionView);
        ltyVisualInspactionSpinner =findViewById(R.id.ltyVisualInspactionSpinner);
        ly_backin_hrs =findViewById(R.id.ly_backin_hrs);
        ly_backin_min =findViewById(R.id.ly_backin_min);
        ltyNonRecommended =findViewById(R.id.ltyNonRecommended);
        ltyProductUsedIn =findViewById(R.id.ltyProductUsedIn);

        rejection_lay = findViewById(R.id.rejection_lay);
        lytApprovalDataTime = findViewById(R.id.lytApprovalDataTime);
        rej_reason_tv = findViewById(R.id.text_reason_rej);
        rel_layout = findViewById(R.id.rel_layout);

    }

    private void initComponent() {

        pd = new ProgressDialog(this);
        pd.setMessage("Please wait...");
        pd.setCancelable(false);

        filedSolutionCode.add("SG001");
        filedSolutionCode.add("SG016");
        filedSolutionCode.add("SG031");

        dummyEditText = complainRemarks;

        sharedPrefs = new SharedPrefs(this);
        problemObserverBackupSet =new HashSet<>();
        problemObserverBackupSet.add("P1225");
        problemObserverBackupSet.add("P1227");
        problemObserverBackupSet.add("P1228");
        problemObserverBackupSet.add("P1230");
        problemObserverBackupSet.add("P1233");
        problemObserverBackupSet.add("P1234");
        problemObserverBackupSet.add("P1235");
        problemObserverBackupSet.add("D2734");
        problemObserverBackupSet.add("D2765");
        problemObserverBackupSet.add("D2798");

        dataSyncService = new DataSync(this);
        DataSync.setSyncCallback(this);
        pendingReasonMap=new HashMap<>();

        requestQueue = Volley.newRequestQueue(this);
        nonRecommendedModelsList =new ArrayList<>();
        partnerTypeList = new ArrayList<>();

        ArrayAdapter<PartnerTypeModel> engPartnerTypeDealerAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, partnerTypeList);
        engPartnerTypeDealerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
       // spinnerPartnerType.setAdapter(engPartnerTypeDealerAdapter);

        SimpleDateFormat sdf = new SimpleDateFormat("ddMMyyyyHHmmss");
        String imageDate = sdf.format(new Date());
        String newPicFile = complaint_no;

        folder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).getAbsolutePath() + "/Microtek Image");
        if (!folder.exists()) {
            folder.mkdir();
        }

        PATH = folder.getAbsolutePath() + File.separator + imageDate + newPicFile;
        batteryImageFile = new File(PATH + "_GL_110.jpg");

        gpsTracker = new GPSTracker();
        gpsTracker.setListener(this);
        gpsTracker.init(this);

        filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        viewModel =getVm();

        ExpectedCloserDateTV.setText(getCurrentDate());

        FieldSolutionModel model1=new FieldSolutionModel();
        model1.set_id("");
        model1.setProduct_id("");
        model1.setPart_replace("");
        model1.setSolutioncode("");
        model1.setProduct_cat("");
        model1.setSolution("Please Select");

        fieldSolutionList.add(0,model1);

        ArrayAdapter<FieldSolutionModel> stockEngArrayAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, fieldSolutionList);
        stockEngArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFieldSolution.setAdapter(stockEngArrayAdapter);

        ProblemObserverModel problemObsModel=new ProblemObserverModel();

        problemObsModel.setProduct_id("");
        problemObsModel.setSymp_code("");
        problemObsModel.setProduct_id("");
        problemObsModel.setDetails("Please Select");

        problemObserverList.add(0,problemObsModel);

        ArrayAdapter<ProblemObserverModel> problemObserverAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, problemObserverList);
        problemObserverAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerProblemObserver.setAdapter(problemObserverAdapter);

        CancelReasonModel model=new CancelReasonModel();
        model.setId("");
        model.setName("Please Select");

        this.cancelReasonList.add(0,model);
        ArrayAdapter<CancelReasonModel> cancelReasonAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, this.cancelReasonList);
        cancelReasonAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCancelReason.setAdapter(cancelReasonAdapter);

    }

    private void getAttendanceStatus() {

        try {
            if (NetUtils.checkConnection(this)) {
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
        }
        catch (Exception e) {
            Log.e("Exception",""+e.getMessage());
        }
    }

    public void attendence_status() {

        pd.show();

        String id = sharedPrefs.getEngId();
        String URL =SharedPere.Companion.getBaseUrl()+WebApi.GET_ATTENDANCE_REPORT + getCurrentDate() + "&to=" + getCurrentDate() + "&eng_id=" + id;

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(URL, response -> {
            String resp = response.toString();
            pd.dismiss();
            parseData(response);
        }, error -> {
            pd.dismiss();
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
    private void parseData(JSONArray jsonArray) {

        try {
            if (jsonArray.length() > 0) {
                String status_in = "", status_out = "";
                for (int i = 0; i < jsonArray.length(); i++){
                    JSONObject jsonObject = (JSONObject) jsonArray.get(i);
                    status_in = jsonObject.getString("status_in");
                    status_out = jsonObject.getString("status_out");
                }
                if (status_in.isEmpty()) {
                    Toast.makeText(getBaseContext(), "Attendance not marked..", Toast.LENGTH_SHORT).show();
                    finish();
                }
                if (!status_out.isEmpty()) {
                    Toast.makeText(getBaseContext(), "Attendance marked Out. Can't Edit", Toast.LENGTH_SHORT).show();
                    finish();
                }
            } else {
                Toast.makeText(getBaseContext(), "Attendance not marked..", Toast.LENGTH_SHORT).show();
                finish();
            }
        } catch (JSONException e) {
            Toast.makeText(this, "Invalid response obtained from server!", Toast.LENGTH_SHORT).show();
        }
    }

    public static String calculate24HoursLater(String dateTime, String format) {
        SimpleDateFormat sdf = new SimpleDateFormat(format);
        try {

            Date date = sdf.parse(dateTime);

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(Calendar.HOUR, 24);

            return sdf.format(calendar.getTime());

        } catch (ParseException e) {
            return "Invalid date/time format";
        }
    }


    public String getCurrentDate() {

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat mdformat = new SimpleDateFormat("yyyy-MM-dd");
        return mdformat.format(calendar.getTime());

    }

    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {

        if (apiNumber == Constant.JOB_DETAIL_API) {
            getJobDetails(response);
        }
        else if (apiNumber == Constant.ELECTRIC_FAIL_RESPONSE) {
            parseElectricFailResponse(response.toString());
        }
        else if (apiNumber == Constant.PHYSICAL_CONDITION) {
           // physicalConditionResponse(response);
        }
        else if (apiNumber == Constant.CUSTOMER_ATTEND_PARTNER_LOCATION_API) {
           // partnerLocationResponse(response);
        } else if (apiNumber == Constant.PARTNER_LOCATION_API) {
            cityMapResponse(response);
        }
        else if (apiNumber == Constant.FIELD_RESULT_API) {
            fieldResultResponse(response);
        }  else if (apiNumber == Constant.REPAIR_STATUS_API) {
            repairStatusResponse(response);
        } else if (apiNumber == Constant.PROBLEM_OBSERVE_API) {
            problemObserveResponse(response);
        } else if (apiNumber == Constant.PENDING_REASON_API_CODE) {

        }/*else if (apiNumber == Constant.PUNCH_IN_API) {
            punchJob(response);
        }*/
    }

    private void cityMapResponse(JSONArray response) {
        for(int i=0;i<response.length();i++){
            JSONObject jsonObject = null;
            try {
                jsonObject = response.getJSONObject(i);
                cityMap.put(jsonObject.getString("city_code"),jsonObject.getString("city"));
            } catch (JSONException e) {}
        }
    }

    private void pendingReasonResponse(List<PendingReasonModel> pendingReasonModelsList) {

        pendingReasonList.clear();

        PendingReasonModel model1=new PendingReasonModel();
        model1.setId("");
        model1.setStatus("");
        model1.setReason("Select Reason");
        pendingReasonList.add(0,model1);
        try {

            for(int i=0;i<pendingReasonModelsList.size();i++){

                PendingReasonModel model=pendingReasonModelsList.get(i);

                pendingReasonMap.put(model.getId(),i+1);
                pendingReasonList.add(model);

            }

            ArrayAdapter<PendingReasonModel> stockEngArrayAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, pendingReasonList);
            stockEngArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerPendingReason.setAdapter(stockEngArrayAdapter);

            if(!"00:00:00".equalsIgnoreCase(complaintMasterModel.getCharger_install_time())){
                viewModel.getServerDateAndTime(CHARGER_INSTALLED_CALLER);
            }

        }
        catch (Exception ee){
            ee.printStackTrace();
        }
    }
    private void repairStatusResponse(JSONArray jsonArray) {

        repairStatusList.clear();

        RepairStatusModel model1=new RepairStatusModel();
        model1.setId("");
        model1.setStatus_id("");
        model1.setStatus("Please Select");

        repairStatusList.add(0,model1);

        try {

            for(int i=0;i<jsonArray.length();i++){

                JSONObject jsonObject =jsonArray.getJSONObject(i);

                RepairStatusModel model=new RepairStatusModel();
                model.setId(jsonObject.getString("id"));
                model.setStatus_id(jsonObject.getString("status_id"));
                model.setStatus(jsonObject.getString("status"));

                if((ChargerInstalledFlag && model.getStatus().equalsIgnoreCase("Closed"))){}
                else if(complaintMasterModel!=null){
                    if(!(complaintMasterModel.getWarranty_status().equalsIgnoreCase("OUT") && model.getStatus_id().equalsIgnoreCase("81"))){
                        repairStatusList.add(model);
                    }
                }
                else{
                    repairStatusList.add(model);
                }

            }

            ArrayAdapter<RepairStatusModel> repairStatusAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, repairStatusList);
            repairStatusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerRepairStatus.setAdapter(repairStatusAdapter);

        }
        catch (Exception ee){
           Log.e("Exception",ee.getMessage());
        }
    }


    private void repairStatusResponse(List<RepairStatusModel> repairStatusLists) {

        repairStatusList.clear();
        repairStatusMap.clear();

        RepairStatusModel model1=new RepairStatusModel();
        model1.setId("");
        model1.setStatus_id("");
        model1.setStatus("Please Select");

        repairStatusList.add(0,model1);

        try {
            int count=0;
            for(int i=0;i<repairStatusLists.size();i++){

                count=i+1;
                RepairStatusModel model= repairStatusLists.get(i);

                if((ChargerInstalledFlag && model.getStatus().equalsIgnoreCase("Closed"))){}
                else if(complaintMasterModel!=null && complaintMasterModel.getWarranty_status().equalsIgnoreCase("OUT")){
                    if(model.getStatus_id().equalsIgnoreCase("12") || model.getStatus_id().equalsIgnoreCase("10"))  repairStatusList.add(model);

                }else if(complaintMasterModel!=null && !(complaintMasterModel.getWarranty_status().equalsIgnoreCase("OUT") && model.getStatus_id().equalsIgnoreCase("81"))){
                        repairStatusList.add(model);
                        repairStatusMap.put(model.getStatus_id(),Integer.toString(count));

                }else{
                    repairStatusList.add(model);
                    repairStatusMap.put(model.getStatus_id(),model.getStatus_id());
                }

            }

            ArrayAdapter<RepairStatusModel> repairStatusAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, repairStatusList);
            repairStatusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerRepairStatus.setAdapter(repairStatusAdapter);


            for(int i=0;i<repairStatusList.size();i++){
                repairStatusMap.put(repairStatusList.get(i).getStatus_id(),Integer.toString(i));
            }

          /*  if(complaintMasterModel.getWarranty_status().equalsIgnoreCase("OUT")){
               // spinnerRepairStatus.setSelection(1);
                repairStatusSelection(Constant.REPAIR_CLOSED);
                spinnerRepairStatus.setEnabled(false);

            }else{
                spinnerRepairStatus.setEnabled(true);

            }*/

        }
        catch (Exception ee){
            ee.printStackTrace();
        }
    }



    private void fieldSolutionResponse(List<FieldSolutionModel> fieldSolutionLists) {

        fieldSolutionList.clear();

        FieldSolutionModel model1 = new FieldSolutionModel();
        model1.set_id("");
        model1.setProduct_id("");
        model1.setPart_replace("");
        model1.setSolutioncode("");
        model1.setProduct_cat("");
        model1.setSolution("Please Select");

        fieldSolutionList.add(model1);
        fieldSolutionList.addAll(fieldSolutionLists);

        try {

            ArrayAdapter<FieldSolutionModel> stockEngArrayAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, fieldSolutionList);
            stockEngArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerFieldSolution.setAdapter(stockEngArrayAdapter);

            String jobSolutionGiven = complaintMasterModel.getJob_solution_given();

            boolean isSelected = false;

            if (jobSolutionGiven != null && !jobSolutionGiven.trim().isEmpty()) {

                for (int i = 0; i < fieldSolutionList.size(); i++) {

                    FieldSolutionModel item = fieldSolutionList.get(i);

                    if (item.getSolutioncode() != null && item.getSolutioncode().equalsIgnoreCase(jobSolutionGiven.trim())) {
                        binding.spinnerFieldSolution.setSelection(i);
                        isSelected = true;
                        break;
                    }
                }
                binding.spinnerFieldSolution.setEnabled(false);
            }

            if (!isSelected && complaintMasterModel.getWarranty_status().equalsIgnoreCase("OUT")) {

                for (int i = 0; i < fieldSolutionList.size(); i++) {

                    FieldSolutionModel item = fieldSolutionList.get(i);

                    if ("SG014".equalsIgnoreCase(item.getSolutioncode())) {
                        binding.spinnerFieldSolution.setSelection(i);
                        isSelected = true;
                        break;
                    }
                }

                binding.spinnerFieldSolution.setEnabled(false);

            }else if (!isSelected) {
                binding.spinnerFieldSolution.setEnabled(true);
            }

        } catch (Exception ee) {
            ee.printStackTrace();
        }
    }

    private void fieldResultResponse(JSONArray jsonArray) {
        fieldResultList.clear();

        FieldResultModel model1=new FieldResultModel();
        model1.setFault_id("");
        model1.setFault("Please Select");
        fieldResultList.add(0,model1);

        try {

            for(int i=0;i<jsonArray.length();i++){

                JSONObject jsonObject =jsonArray.getJSONObject(i);

                FieldResultModel model=new FieldResultModel();
                model.setFault_id(jsonObject.getString("city_code"));
                model.setFault(jsonObject.getString("city"));

                fieldResultList.add(model);

            }

            ArrayAdapter<FieldResultModel> stockEngArrayAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, fieldResultList);
            stockEngArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerFieldResult.setAdapter(stockEngArrayAdapter);

        }
        catch (Exception ee){
            ee.printStackTrace();
        }
    }

    private void problemObserveResponse(JSONArray jsonArray) {

        problemObserverList.clear();

        ProblemObserverModel model1=new ProblemObserverModel();
        model1.setId("");
        model1.setProduct_id("");
        model1.setSymp_code("");
        model1.setDetails("Please Select");
        problemObserverList.add(0,model1);

        try {

            for(int i=0;i<jsonArray.length();i++){

                JSONObject jsonObject =jsonArray.getJSONObject(i);

                ProblemObserverModel model=new ProblemObserverModel();
                model.setId(jsonObject.getString("id"));
                model.setProduct_id(jsonObject.getString("product_id"));
                model.setSymp_code(jsonObject.getString("symp_code"));
                model.setDetails(jsonObject.getString("details"));

                problemObserverList.add(model);

            }

            ArrayAdapter<ProblemObserverModel> stockEngArrayAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, problemObserverList);
            stockEngArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerProblemObserver.setAdapter(stockEngArrayAdapter);

        }
        catch (Exception ee){
            ee.printStackTrace();
        }
    }

    private void problemObserveResponse(ArrayList<ProblemObserverModel> list) {

        problemObserverList.clear();

        ProblemObserverModel model1=new ProblemObserverModel();
        model1.setId("");
        model1.setProduct_id("");
        model1.setSymp_code("");
        model1.setDetails("Please Select");
        problemObserverList.add(0,model1);
        problemObserverList.addAll(list);

        ArrayAdapter<ProblemObserverModel> stockEngArrayAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, problemObserverList);
        stockEngArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerProblemObserver.setAdapter(stockEngArrayAdapter);

        if(complaintMasterModel!=null){
               for(ProblemObserverModel item:problemObserverList){
                   if(!complaintMasterModel.getJob_problem_observe().isEmpty() && item.getSymp_code().equalsIgnoreCase(complaintMasterModel.getJob_problem_observe())){
                       binding.spinnerProblemObserver.setSelection(problemObserverList.indexOf(item));
                   }else if(item.getSymp_code().equalsIgnoreCase("D2732") && complaintMasterModel.getWarranty_status().equalsIgnoreCase("OUT")){
                       binding.spinnerProblemObserver.setSelection(problemObserverList.indexOf(item));
                       binding.spinnerProblemObserver.setEnabled(false);
                   }
               }

        }
    }


    private void physicalConditionResponse(List<PhysicalConditionModel> physicalConditionList1) {

        physicalConditionList.clear();

        PhysicalConditionModel model1=new PhysicalConditionModel();
        model1.setId("");
        model1.setName("Please Select");

        physicalConditionList.add(0,model1);
        physicalConditionList.addAll(physicalConditionList1);

        ArrayAdapter<PhysicalConditionModel> stockEngArrayAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, physicalConditionList);
        stockEngArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.physicalConditionSpinner.setAdapter(stockEngArrayAdapter);

        for(int i=1;i<physicalConditionList.size();i++){

            if(complaintMasterModel!=null && complaintMasterModel.getPhysical_condition()!=null){

               if(!complaintMasterModel.getPhysical_condition().isEmpty() && complaintMasterModel.getPhysical_condition().equalsIgnoreCase(physicalConditionList.get(i).getId())){
                   binding.physicalConditionSpinner.setSelection(i);
                   break;
               }
               else if(physicalConditionList.get(i).getId().equalsIgnoreCase("1") && complaintMasterModel.getWarranty_status().equalsIgnoreCase("OUT")){
                   binding.physicalConditionSpinner.setSelection(i);
                   binding.physicalConditionSpinner.setEnabled(false);
               }
            }

        }


    }


    private void partnerLocationResponse(List<PartnerLocationModel> partnerLocationModelList) {


        partnerLocationList.clear();

        PartnerLocationModel model1=new PartnerLocationModel();
        model1.setCity_code("");
        model1.setCity("Please Select");
        partnerLocationList.add(0,model1);
        partnerLocationList.addAll(partnerLocationModelList);

        for(int i=0;i<partnerLocationModelList.size();i++){
            cityMap.put(partnerLocationModelList.get(i).getCity_code(),partnerLocationModelList.get(i).getCity());
        }

        ArrayAdapter<PartnerLocationModel> stockEngArrayAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, partnerLocationList);
        stockEngArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        partnerLocationSpinner.setAdapter(stockEngArrayAdapter);


    }

    @Override
    public void onAPIError(int apiNumber, VolleyError error) {
        if (apiNumber == 0) {
            Toast.makeText(this, ""+error.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }


    private void initToolbar() {

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#173584"));

        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(view -> onBackPressed());

        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText(getToolbarHeading("Battery", complaint_no));

    }

    public void LastCall(View view) {

        binding.callDoneBtn.setBackground(getResources().getDrawable(R.drawable.button_color_bg));

        pd = new ProgressDialog(this);
        pd.setMessage("Please wait...");
        pd.setCancelable(false);
        pd.setIndeterminate(false);

        pd.show();

        try {

            StringBuffer sb = new StringBuffer();
            Cursor cur = getContentResolver().query(CallLog.Calls.CONTENT_URI, null, null, null, android.provider.CallLog.Calls.DATE + " DESC");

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
                    String num="";
                    if(complaintMasterModel.getUse_alt_no().equalsIgnoreCase("Yes") && !complaintMasterModel.getAlternate_contact().isEmpty()){
                         num = complaintMasterModel.getAlternate_contact();
                    }else{
                         num = binding.customerPhoneTv.getText().toString();
                    }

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
                            jsonObject.put("job_no",complaint_no);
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
            if (pd.isShowing()) {
                pd.dismiss();
            }
        }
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

        binding.callDoneBtn.setBackground(getResources().getDrawable(R.drawable.button_color_bg));
        RequestQueue requestQueue = Volley.newRequestQueue(context);
        if (NetUtils.checkConnection(context)) {

            pd.show();

            JSONArray jsonArray = new JSONArray();
            jsonArray.put(map);
            StringRequest request = new StringRequest(Request.Method.POST,SharedPere.Companion.getBaseUrl()+WebApi.calllog, response -> {
                Log.d("TAG", "onResponseUpdateR: " + response);

                if (response != null) {
                    try {

                        JSONArray jsonArray1 = new JSONArray(response);
                        for (int i = 0; i < jsonArray1.length(); i++) {
                            JSONObject jsonObject = jsonArray1.getJSONObject(i);
                            if (jsonObject.has("status")) {
                                String status = jsonObject.getString("status");
                                String msg = jsonObject.getString("msg");
                                if (status.equals("1")) {
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                                    binding.callDoneBtn.setBackground(getResources().getDrawable(R.drawable.cardview_bg));
                                } else {
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();

                                }
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }

                if (pd.isShowing()) {
                    pd.dismiss();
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
            // Toast.makeText(this, "Please Connect to internet", Toast.LENGTH_SHORT).show();
        }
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

    private void getJobDetails(JSONArray jsonArray) {


        if (jsonArray.length() > 0) {
            Constant.customerDetailsUpdated2 = false;

            viewModel.getPhysicalCondition();
            viewModel.getCancelReason();

            for(int i = 0; i < jsonArray.length(); i++){
                try {
                    JSONObject obj = (JSONObject) jsonArray.get(i);
                    complaintMasterModel = new ComplaintMasterModel();
                    complaintMasterModel.setSerial_validate(obj.has("serial_validate") ? obj.getString("serial_validate") : "");
                    complaintMasterModel.setSr_validate_status(obj.has("sr_validate_status") ? obj.getString("sr_validate_status") : "");
                    complaintMasterModel.setGst_no(obj.has("gst_no") ? obj.getString("gst_no") : "");
                    complaintMasterModel.setCust_id(obj.getString("cust_id"));
                    complaintMasterModel.setJob_no(obj.getString("job_no"));
                    complaintMasterModel.setSr_img_flag(obj.has("sr_img_flag") ? obj.getString("sr_img_flag") : "FALSE");
                    complaintMasterModel.setSr_img_path(obj.getString("sr_img_path"));
                    complaintMasterModel.setOpen_date(obj.getString("open_date"));
                    complaintMasterModel.setSerial_no(obj.getString("serial_no"));
                    complaintMasterModel.setCust_city(obj.getString("cust_city"));
                    complaintMasterModel.setAmc_expiry_date(obj.getString("amc_expiry_date"));
                    complaintMasterModel.setAmcid(obj.getString("amcid"));
                    complaintMasterModel.setProblem_detail(obj.getString("problem_detail"));
                    complaintMasterModel.setWarranty_status(obj.getString("warranty_status"));
                    complaintMasterModel.setModel(obj.getString("model"));
                    complaintMasterModel.setProduct_id(obj.getString("product_id"));
                    complaintMasterModel.setProduct(obj.getString("product_name"));
                    complaintMasterModel.setStatus(obj.getString("repair_status"));
                    complaintMasterModel.setDop(obj.getString("dop"));
                    complaintMasterModel.setScm(obj.getString("scm"));
                    complaintMasterModel.setScm2(obj.getString("scm2"));
                    complaintMasterModel.setScm3(obj.getString("scm3"));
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
                    complaintMasterModel.setTop_lid(obj.getString("top_lid"));
                    complaintMasterModel.setWater_level(obj.getString("water_level"));
                    complaintMasterModel.setContainter(obj.getString("containter"));
                    complaintMasterModel.setTerminal(obj.getString("terminal"));
                    complaintMasterModel.setPunch_time(obj.has("punch_time") ? obj.getString("punch_time") : "");
                    complaintMasterModel.setRepeatcount(obj.has("repeatcount") ? obj.getString("repeatcount") : "");
                    complaintMasterModel.setCall_type(obj.has("call_type") ? obj.getString("call_type") : "");
                    complaintMasterModel.setInitial_btr(obj.has("initial_btr") ? obj.getString("initial_btr") : "");
                    complaintMasterModel.setInitial_btr_met_status(obj.has("initial_btr_met_status") ? obj.getString("initial_btr_met_status") : "");
                    complaintMasterModel.setTest_met(obj.has("test_met") ? obj.getString("test_met") : "");
                    complaintMasterModel.setFinal_btr(obj.has("final_btr") ? obj.getString("final_btr") : "");
                    complaintMasterModel.setComp_attend(obj.has("comp_attend") ? obj.getString("comp_attend") : "");
                    complaintMasterModel.setAllow_serial_change(obj.has("allow_serial_change") ? obj.getBoolean("allow_serial_change") : false);
                    complaintMasterModel.setComp_attend_detail(obj.has("comp_attend_detail") ? obj.getString("comp_attend_detail") : "");
                    complaintMasterModel.setPartner_met_name(obj.has("partner_met_name") ? obj.getString("partner_met_name") : "");
                    complaintMasterModel.setPartner_name(obj.has("partner_name") ? obj.getString("partner_name") : "");
                    complaintMasterModel.setPartner_contact(obj.has("partner_mobile") ? obj.getString("partner_mobile") : "");
                    complaintMasterModel.setPartner_location(obj.has("partner_location") ? obj.getString("partner_location") : "");
                    complaintMasterModel.setRejection_reason(obj.has("rejection_reason") ? obj.getString("rejection_reason") : "");
                    complaintMasterModel.setRejection_reason_date_time(obj.has("rejection_reason_date_time") ? obj.getString("rejection_reason_date_time") : "");
                    complaintMasterModel.setInv_img_path(obj.has("inv_img_path") ? obj.getString("inv_img_path") : "");
                    complaintMasterModel.setPrd_img_path(obj.has("prd_img_path") ? obj.getString("prd_img_path") : "");
                    complaintMasterModel.setSr_appr_reject(obj.has("sr_appr_reject") ? obj.getString("sr_appr_reject") : "");
                    complaintMasterModel.setSr_appr_jobwise(obj.has("sr_appr_jobwise") ? obj.getString("sr_appr_jobwise") : "");
                    complaintMasterModel.setCharger_installed(obj.has("charger_installed") ? obj.getString("charger_installed") : "");
                    complaintMasterModel.setProduct_used_in(obj.has("product_used_in") ? obj.getString("product_used_in") : "");
                    complaintMasterModel.setNon_recommended(obj.has("non_recommended") ? obj.getString("non_recommended") : "");
                    complaintMasterModel.setCharger_removed(obj.has("charger_removed") ? obj.getString("charger_removed") : "");
                    complaintMasterModel.setPending_reason(obj.has("pending_reason") ? obj.getString("pending_reason") : "");
                    complaintMasterModel.setLoad_in_wtt(obj.has("load_in_wtt") ? obj.getString("load_in_wtt") : "");
                    complaintMasterModel.setUse_alt_no(obj.has("use_alt_no") ? obj.getString("use_alt_no") : "");
                    complaintMasterModel.setSold_unsold(obj.has("sold_unsold") ? obj.getString("sold_unsold") : "");
                    complaintMasterModel.setPhysical_condition(obj.has("physical_condition") ? obj.getString("physical_condition") : "");
                    complaintMasterModel.setFrt_flag(obj.has("frt_flag") ? obj.getString("frt_flag") : "");
                    complaintMasterModel.setCharger_install_date(obj.has("charger_installed_date") ? obj.getString("charger_installed_date") : "");
                    complaintMasterModel.setCharger_install_time(obj.has("charger_installed_time") ? obj.getString("charger_installed_time") : "");
                    complaintMasterModel.setPartner_id(obj.has("partner_id") ? obj.getString("partner_id") : "");
                    complaintMasterModel.setPartner_type(obj.has("partner_type") ? obj.getString("partner_type") : "");
                    complaintMasterModel.setJob_problem_observe(obj.has("job_problem_observe") ? obj.getString("job_problem_observe") : "");
                    complaintMasterModel.setJob_solution_given(obj.has("job_solution_given") ? obj.getString("job_solution_given") : "");
                    complaintMasterModel.setTemp(obj.has("temp") ? obj.getString("temp") : "");
                    complaintMasterModel.setSr_prd_reg_type(obj.has("sr_prd_reg_type") ? obj.getString("sr_prd_reg_type") : "");
                    complaintMasterModel.setProduct_name(obj.has("product_name") ? obj.getString("product_name") : "");
                    complaintMasterModel.setCust_state(obj.has("cust_state") && !obj.isNull("cust_state") ? obj.getString("cust_state") : "");


                    complaintMasterModel.setWrt_card_img_path(obj.has("wrt_card_img_path") ? obj.getString("wrt_card_img_path") : "");
                    complaintMasterModel.setInv_job_img_path(obj.has("inv_job_img_path") ? obj.getString("inv_job_img_path") : "");
                    complaintMasterModel.setCharg_img_path(obj.has("charg_img_path") ? obj.getString("charg_img_path") : "");
                    complaintMasterModel.setOcv_img_path(obj.has("ocv_img_path") ? obj.getString("ocv_img_path") : "");


                    complaintMasterModel.setWrt_card_img_flag(obj.getBoolean("wrt_card_img_flag"));
                    complaintMasterModel.setInv_job_img_flag( obj.getBoolean("inv_job_img_flag"));
                    complaintMasterModel.setCharg_img_flag( obj.getBoolean("charg_img_flag"));
                    complaintMasterModel.setOcv_img_flag(obj.getBoolean("ocv_img_flag"));

                    complaintMasterModel.setWhatsapp_no_flag(obj.has("whatsapp_no_flag") && !obj.isNull("whatsapp_no_flag") ? obj.getString("whatsapp_no_flag") : "");
                    complaintMasterModel.setWhatsapp_no(obj.has("whatsapp_no") && !obj.isNull("whatsapp_no") ? obj.getString("whatsapp_no") : "");


                    complaintMasterModel.setAllow_serial_start_with_z((!obj.has("allow_serial_start_with_z") || obj.isNull("allow_serial_start_with_z")) //&& !obj.isNull("allow_serial_change")
                            ? ""
                            : obj.getString("allow_serial_start_with_z")
                    );


                    if(complaintMasterModel.getSr_prd_reg_type().equalsIgnoreCase(getResources().getString(R.string.PapperlessWarrantyApproval))){
                        binding.otherImgEdit.setVisibility(VISIBLE);
                    }else{
                        binding.otherImgEdit.setVisibility(GONE);
                    }

                    apiCallGetDetails();

                    frtValidation();

                    binding.customerCityTv.setText(complaintMasterModel.getCust_city());

                    binding.complaintNoTv.setText(complaintMasterModel.getJob_no());
                    binding.customerNameTv.setText(complaintMasterModel.getName());
                    binding.customerPhoneTv.setText(complaintMasterModel.getContact_no());
                    binding.customerAddressTv.setText(complaintMasterModel.getAddress1());
                    binding.customerResidenceNoTv.setText(complaintMasterModel.getResidence_number());
                    binding.pincodeEd.setText(complaintMasterModel.getPincode());
                    binding.customerState.setText(complaintMasterModel.getCust_state());

                    productTv.setText(complaintMasterModel.getProduct());
                    modelTv.setText(complaintMasterModel.getModel());
                    dopTv.setText(complaintMasterModel.getDop());
                    warrantyTv.setText(complaintMasterModel.getWarranty_status());
                    productDetailTv.setText(complaintMasterModel.getProblem_detail());
                    customerRemarkTv.setText(complaintMasterModel.getComplaint_remark());
                    SerialWrtyValidationTV.setText(complaintMasterModel.getSerial_no());


                    findPincodeBtnVisibility();
                    String rejection_reason=(obj.has("rejection_reason") ? obj.getString("rejection_reason") : "");
                    String rejection_datetime=(obj.has("rejection_reason_date_time") ? obj.getString("rejection_reason_date_time") : "");

                    if(!rejection_reason.isEmpty() && !rejection_datetime.isEmpty()){
                        rejection_lay.setVisibility(VISIBLE);
                        text_reason_rej.setText(rejection_reason);
                        text_datatime_rej.setText(rejection_datetime);
                    }
                    else if(!rejection_reason.isEmpty()){
                        rejection_lay.setVisibility(VISIBLE);
                        text_reason_rej.setText(rejection_reason);
                        text_datatime_rej.setVisibility(GONE);
                    }
                    else if(!rejection_datetime.isEmpty()){
                        rejection_lay.setVisibility(VISIBLE);
                        text_datatime_rej.setText(rejection_datetime);
                        text_reason_rej.setVisibility(GONE);
                    }
                    else {
                        rejection_lay.setVisibility(View.GONE);
                    }

                    if(!(obj.has("sr_appr_date_time")?obj.getString("sr_appr_date_time") : "").equalsIgnoreCase("")){
                        lytApprovalDataTime.setVisibility(VISIBLE);
                        sr_approval_time.setText(obj.getString("sr_appr_date_time"));
                    }else{
                        lytApprovalDataTime.setVisibility(View.GONE);
                    }

                    if(!complaintMasterModel.getLoad_in_wtt().isEmpty()){
                        tvLoadInWtt.setText(complaintMasterModel.getLoad_in_wtt());
                    }
                    else{

                        String productId = complaintMasterModel.getProduct_id();

                        if(!productId.isEmpty()){
                            if(productId.equals("50") || productId.equals("46")){
                                tvLoadInWtt.setText("400");
                            }else{
                                tvLoadInWtt.setText("200");
                            }
                        }
                    }

                    editNameVisabile();


                    if(!complaintMasterModel.getSold_unsold().isEmpty()){
                        soldUnsoldSpinnner.setEnabled(false);
                       if(complaintMasterModel.getSold_unsold().toString().equalsIgnoreCase("Sold")){
                          soldUnsoldSpinnner.setSelection(1);
                       }else{
                           soldUnsoldSpinnner.setSelection(2);
                       }
                    }

                   if(!complaintMasterModel.getInv_img_path().isEmpty() || !complaintMasterModel.getPrd_img_path().isEmpty() ){
                       ltyProductInvoiceImages.setVisibility(VISIBLE);
                       Picasso.get()
                               .load("https://microtek.cancrm.in/" + complaintMasterModel.getInv_img_path())
                               .into(invoiceImageView);
                       Picasso.get()
                               .load("https://microtek.cancrm.in/" + complaintMasterModel.getPrd_img_path())
                               .into(productImageView);
                   }else{
                       ltyProductInvoiceImages.setVisibility(GONE);
                   }

                    wtryImagePath = complaintMasterModel.getWrt_card_img_path();
                    invImagePath = complaintMasterModel.getInv_job_img_path();
                    chargerInstalImagePath = complaintMasterModel.getCharg_img_path();
                    OCVImagePath = complaintMasterModel.getOcv_img_path();

                    wtryImageFlag = complaintMasterModel.isWrt_card_img_flag();
                    invImageFlag = complaintMasterModel.isInv_job_img_flag();
                    chargerInstalImageFlag = complaintMasterModel.isCharg_img_flag();
                    OCVImageFlag = complaintMasterModel.isOcv_img_flag();

                    if(wtryImageFlag){

                        Picasso.get()
                                .load("https://microtek.cancrm.in/" + wtryImagePath)
                                .into(battery_image1);
                        //t2222

                        DataSingleton.getInstance().convertWtyImages(wtryImagePath);
                    }
                    if(invImageFlag){

                        Picasso.get()
                                .load("https://microtek.cancrm.in/" +invImagePath)
                                .into(battery_image2);

                        DataSingleton.getInstance().convertInvImages(invImagePath);
                    }

                    if(chargerInstalImageFlag){

                        Picasso.get()
                                .load("https://microtek.cancrm.in/" +chargerInstalImagePath)
                                .into(battery_image3);

                        DataSingleton.getInstance().convertChargerImages(chargerInstalImagePath);
                    }

                    if(OCVImageFlag){

                        Picasso.get()
                                .load("https://microtek.cancrm.in/" + OCVImagePath)
                                .into(battery_image4);

                        DataSingleton.getInstance().convertOcvImages(OCVImagePath);
                    }


                    visualInspectionValidation();


                    if(!complaintMasterModel.getPartner_met_name().equals("")){
                        partnerNameEd.setText(complaintMasterModel.getPartner_met_name());
                        partnerNameEd.setEnabled(false);
                    }

                    boolean SerialChange = complaintMasterModel.getAllow_serial_change();

                    if (SerialChange) {
                        serialNumberValidate.setVisibility(VISIBLE);

                    } else {
                        serialNumberValidate.setVisibility(GONE);

                    }


                    if(isLithiumBuild()){
                        binding.whatsAppSpinnerLty2.setVisibility(VISIBLE);
                        initWhatsappSpinner();
                    }else{
                        binding.whatsAppSpinnerLty2.setVisibility(GONE);
                    }

                    telephonicBtnValidation();

                    installCharger(installChargerValidate());


                    if ("".equalsIgnoreCase(complaintMasterModel.getPunch_time()) || "00:00:00".equalsIgnoreCase(complaintMasterModel.getPunch_time())) {
                        punchInLyt.setVisibility(VISIBLE);
                        remarkPunchInpLyt.setVisibility(View.GONE);
                        ltySaveLtyDetail.setVisibility(View.GONE);
                    }
                    else {
                        punchInLyt.setVisibility(View.GONE);
                        remarkPunchInpLyt.setVisibility(VISIBLE);
                        ltySaveLtyDetail.setVisibility(VISIBLE);
                    }

                    if(complaintMasterModel.getSr_img_flag().equalsIgnoreCase("TRUE")){
                        autoFillSerialImage();
                    }

                    String sr_appr_by=(obj.has("sr_appr_by") ? obj.getString("sr_appr_by") : "");

                    if(complaintMasterModel.getSr_validate_status().equalsIgnoreCase("Pending")){
                        sr_validate_status.setText(complaintMasterModel.getSr_validate_status());
                    }

                    else{
                        if(sr_appr_by.isEmpty()){
                            sr_validate_status.setText(complaintMasterModel.getSr_validate_status());
                        }
                        else {
                            sr_validate_status.setText(sr_appr_by);
                        }
                    }

                    if("00:00:00".equalsIgnoreCase(complaintMasterModel.getCharger_install_time())){
                        spinnerChargerInstalled.setEnabled(true);
                        spinnerChargerInstalled.setSelection(0);
                        ChargerInstalledFlag=false;
                        ltyChargerInstalledHilight.setVisibility(GONE);

                        viewModel.getPendingReason(Constant.PENDING);

                    }
                    else { viewModel.getPendingReason(Constant.btr); }

                    if(!"00:00:00".equalsIgnoreCase(complaintMasterModel.getCharger_install_time()) && !complaintMasterModel.getCharger_installed().toString().equalsIgnoreCase("NO")){
                        spinnerChargerInstalled.setEnabled(false);

                        if(complaintMasterModel.getCharger_installed().toString().equalsIgnoreCase("YES")){
                            spinnerChargerInstalled.setSelection(1);
                        }else{
                            spinnerChargerInstalled.setSelection(3);

                        }
                    }

                    getCustAttenPointDetails();

                    topLidContainerValidation(CallBY.GET_JOB_DETAILS_CALLER);

                    metValidation(CallBY.GET_JOB_DETAILS_CALLER);

                    getChargingBtnDetails();

                    productUsedInValidation();


                    if(complaintMasterModel.getWarranty_status().equalsIgnoreCase("OUT")){

                        if(!complaintMasterModel.getPhysical_condition().isEmpty()){
                            binding.physicalConditionSpinner.setEnabled(false);
                        }

                        if(!complaintMasterModel.getJob_problem_observe().isEmpty()){
                            binding.spinnerProblemObserver.setEnabled(false);
                        }

                        if(!complaintMasterModel.getJob_solution_given().isEmpty()){
                            binding.spinnerFieldSolution.setEnabled(false);
                        }

                        binding.ltyheadingVisualInspection.setVisibility(GONE);
                    }





                }
                catch (Exception ee){
                   Toast.makeText(this, ee.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        }else{
            Toast.makeText(this, "Customer Details not found..", Toast.LENGTH_SHORT).show();
        }
    }

    private void editNameVisabile() {
        if(isPointOfServiceVisibilityValid()){
            binding.editName.setVisibility(VISIBLE);
        }else{
            binding.editName.setVisibility(GONE);
        }
    }

    private boolean isPointOfServiceVisibilityValid() {

        if(complaintMasterModel!=null && complaintMasterModel.getComp_attend()!=null && complaintMasterModel.getSold_unsold()!=null){
            if((complaintMasterModel.getComp_attend().equalsIgnoreCase(getResources().getString(R.string.dealer)) ||
                    complaintMasterModel.getComp_attend().equalsIgnoreCase(getResources().getString(R.string.distributor))) && complaintMasterModel.getSold_unsold().equalsIgnoreCase(getResources().getString(R.string.sold))){
                return true;
            }
        }

        if(binding.compAttendSpinner.getSelectedItem()!=null && binding.soldUnsoldSpinnner.getSelectedItem()!=null){
            if((binding.compAttendSpinner.getSelectedItem().toString().equalsIgnoreCase(getResources().getString(R.string.dealer)) ||
                    binding.compAttendSpinner.getSelectedItem().toString().equalsIgnoreCase(getResources().getString(R.string.distributor)) )
                    && binding.soldUnsoldSpinnner.getSelectedItem().toString().equalsIgnoreCase(getResources().getString(R.string.sold))){
                return true;
            }
        }

        if(complaintMasterModel!=null && complaintMasterModel.getName()!=null){
            if(complaintMasterModel.getName().equalsIgnoreCase(Constant.FRT_EDITABLE) || registerCustomerValid()){
                return true;
            }
        }

        return false;
    }

    private void scmValidation() {

        if(scmVisibilityValid()){
            scmLty.setVisibility(VISIBLE);
        }else{
            scmLty.setVisibility(GONE);
        }

    }

    private boolean scmVisibilityValid() {

        if(notCloseAndReplace()){
            return false;
        }

        return true;
    }

    private boolean chargerNotRemovedValid() {

        if(spinnerChargerRemoved.getSelectedItemPosition()!=0 && spinnerChargerRemoved.getSelectedItem().toString().equalsIgnoreCase("No")){
            //  Toast.makeText(this, "Charger Removed is Mandatory,Please Remove the Charger First", Toast.LENGTH_SHORT).show();
            return true;
        }

        if(spinnerChargerRemoved.getSelectedItemPosition()!=0 && spinnerChargerRemoved.getSelectedItem().toString().equalsIgnoreCase("Yes")){
            //  Toast.makeText(this, "Charger Removed is Mandatory,Please Remove the Charger First", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(complaintMasterModel!=null && complaintMasterModel.getCharger_installed().equalsIgnoreCase("YES") &&
                complaintMasterModel.getCharger_removed().equalsIgnoreCase("No")){
           // Toast.makeText(this, "Charger Removed is Mandatory,Please Remove the Charger First", Toast.LENGTH_SHORT).show();
            return true;
        }

        return false;
    }



    private boolean notCloseAndReplace() {
        if(spinnerRepairStatus.getSelectedItem()==null) return false;
        return (repairStatusList.get(spinnerRepairStatus.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("12") ||
                repairStatusList.get(spinnerRepairStatus.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("7"));
    }

    private void autoFillSerialImage() {

        Picasso.get()
                .load("https://microtek.cancrm.in/" + complaintMasterModel.getSr_img_path())
                .into(serialNumberImageView);
        flagSerialNumberImageMandatory=false;
        serialNumberImageGallery.setClickable(false);
        serialNumberImageCamera.setClickable(false);

    }

    private void frtValidation() {

        if(complaintMasterModel.getFrt_flag().equalsIgnoreCase("Y")){
            binding.callDoneBtn.setVisibility(GONE);
        }else{
            binding.callDoneBtn.setVisibility(VISIBLE);
        }

        if(!complaintMasterModel.getAlternate_contact().isEmpty()){
           alternativeNoLtyVisiblity(true);
           binding.customerAlternativeNoTv.setText(complaintMasterModel.getAlternate_contact());
        }else{
            alternativeNoLtyVisiblity(false);
        }

    }

    private void alternativeNoLtyVisiblity(boolean b) {
        if(b){
            binding.customerAlternativeNoTitle.setVisibility(VISIBLE);
            binding.customerAlternativeNoTv.setVisibility(VISIBLE);
        }else{
            binding.customerAlternativeNoTitle.setVisibility(GONE);
            binding.customerAlternativeNoTv.setVisibility(GONE);
        }
    }

    private void apiCallGetDetails() {
        viewModel.getRepairStatus(Constant.REPAIR_STATUS_CODE);
        viewModel.getPartnerType(complaintMasterModel.getPincode());
        viewModel.getPartnerLocation(complaintMasterModel.getCust_id());
        viewModel.getNonRecommended();
    }

    private void telephonicBtnValidation() {
        if(complaintMasterModel.getWarranty_status().equalsIgnoreCase("OUT") || complaintMasterModel.getAllow_serial_change()){
            lytTelephoniceResolved.setVisibility(GONE);
        }
        else { lytTelephoniceResolved.setVisibility(VISIBLE); }
    }

    private void productUsedInValidation() {

        int pos =   viewModel.productUseInIndex(productUsedInList,complaintMasterModel);

        if(pos!=0){

            spinnerProductUsedIn.setSelection(pos);
            spinnerProductUsedIn.setEnabled(false);

        }

    }

    private void visualInspectionValidation() {
        if((complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN") &&
                (complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("")||
                        complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("NO")))) {

            visualInspectionVisibility(false);
            binding.ltyMETInstalled.setVisibility(GONE);
            binding.ltyChargerInstalled.setVisibility(GONE);

        }
        else if(!complaintMasterModel.getTop_lid().isEmpty()){

             visualInspectionVisibility(true);

            ltyVisualInspactionView.setVisibility(VISIBLE);
            ltyVisualInspactionSpinner.setVisibility(GONE);

            tvContainer.setText(complaintMasterModel.getContainter());
            tvTopLidPending.setText(complaintMasterModel.getTop_lid());
            tvWaterlevel.setText(complaintMasterModel.getWater_level());
            tvPendingTerminal.setText(complaintMasterModel.getTerminal());

        }
        else{

            visualInspectionVisibility(true);

            ltyVisualInspactionView.setVisibility(GONE);
            ltyVisualInspactionSpinner.setVisibility(VISIBLE);
        }
    }

    private void visualInspectionVisibility(boolean b) {
        if(b){
            if(!complaintMasterModel.getWarranty_status().equalsIgnoreCase("OUT")){
                binding.ltyheadingVisualInspection.setVisibility(VISIBLE);
            }
        }
        else{
            binding.ltyheadingVisualInspection.setVisibility(GONE);
        }
    }

    private void getCustAttenPointDetails() {

        if(!complaintMasterModel.getComp_attend().isEmpty()){

            String attent =complaintMasterModel.getComp_attend();

            if(attent.equalsIgnoreCase("Customer")){
                compAttendSpinner.setSelection(1);
                compAttendSpinner.setEnabled(false);
            }
            else if(attent.equalsIgnoreCase("Dealer")){
                compAttendSpinner.setSelection(2);
                compAttendSpinner.setEnabled(false);
            }
            else if(attent.equalsIgnoreCase("Distributor")){
                compAttendSpinner.setSelection(3);
                compAttendSpinner.setEnabled(false);
            }
            else{
                compAttendSpinner.setSelection(0);
                compAttendSpinner.setEnabled(true);
            }

            if(!complaintMasterModel.getPartner_name().isEmpty()){
                partnerMobileEd.setVisibility(GONE);
                partnerMobileTv.setVisibility(VISIBLE);
                partnerMobileTv.setText(complaintMasterModel.getPartner_contact());

                partnerNameEd.setVisibility(GONE);
                partnerNameTv.setVisibility(VISIBLE);
                partnerNameTv.setText(complaintMasterModel.getPartner_name());

                partnerLocationTv.setVisibility(VISIBLE);
                partnerLocationSpinner.setVisibility(GONE);
            }else{
                CustAttenspinnerVisiable();
            }


        }
        else {

          compAttendSpinner.setSelection(0);
          compAttendSpinner.setEnabled(true);

          CustAttenspinnerVisiable();

        }


    }

    private void CustAttenspinnerVisiable() {

        partnerMobileEd.setText("");
        partnerMobileTv.setText("");
        partnerMobileEd.setVisibility(VISIBLE);
        partnerMobileTv.setVisibility(GONE);

        partnerNameEd.setText("");
        partnerNameTv.setText("");
        partnerNameEd.setVisibility(VISIBLE);
        partnerNameTv.setVisibility(GONE);

        partnerLocationTv.setVisibility(GONE);
        partnerLocationTv.setText("");
        partnerLocationSpinner.setVisibility(VISIBLE);
    }

    private void topLidContainerValidation(CallBY valid) {
        switch (valid){
            case GET_JOB_DETAILS_CALLER -> topLidContainerJoDetailsCase();
            case SPINNER_CALLER -> topLidContainerSpinnerCase();

        }
    }

    private void topLidContainerSpinnerCase() {
        if((complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN") &&
                (complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("")||
                        complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("NO")))) {

            visualInspectionVisibility(false);
            binding.ltyMETInstalled.setVisibility(GONE);
            binding.ltyChargerInstalled.setVisibility(GONE);

        }else
        if(spinnerContainer.getSelectedItem()!=null && spinnerTopLidPending.getSelectedItem()!=null && spinnerPendingTerminal.getSelectedItem()!=null){
            if(metSpinnerValidVisiability()){
                binding.ltyMETInstalled.setVisibility(VISIBLE);

            }
            else{

                binding.spinnerMETInstalled.setSelection(0);
                binding.ltyMETInstalled.setVisibility(GONE);
                pleaseSelectedMET();

            }
        }
        else{

            binding.spinnerMETInstalled.setSelection(0);
            binding.ltyMETInstalled.setVisibility(GONE);
            pleaseSelectedMET();
        }

    }



    private void topLidContainerJoDetailsCase() {
        if((complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN") &&
                (complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("")||
                        complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("NO")))) {

            visualInspectionVisibility(false);
            binding.ltyMETInstalled.setVisibility(GONE);
            binding.ltyChargerInstalled.setVisibility(GONE);

        }
        else {

            if ((!complaintMasterModel.getTop_lid().isEmpty() && !complaintMasterModel.getTop_lid().equals("Okay")) ||
                (!complaintMasterModel.getContainter().isEmpty() && !complaintMasterModel.getContainter().equals("Okay"))) {
            repairStatusSelection(Constant.REPAIR_REPLACEMENT);
            spinnerRepairStatus.setEnabled(false);

            }

            if(complaintMasterModel!=null){
                if(metGetValidVisiability()){
                    binding.ltyMETInstalled.setVisibility(VISIBLE);
                }
            }
        }


    }

    private boolean metSpinnerValidVisiability() {
        return spinnerContainer.getSelectedItem().toString().equalsIgnoreCase("Okay") &&
                spinnerTopLidPending.getSelectedItem().toString().equalsIgnoreCase("Okay") &&
                ( spinnerPendingTerminal.getSelectedItem().toString().equalsIgnoreCase("Okay") ||
                        spinnerPendingTerminal.getSelectedItem().toString().equalsIgnoreCase("Physical Damaged") );
    }

    private boolean metGetValidVisiability() {
        return  complaintMasterModel.getTop_lid().equalsIgnoreCase("Okay") &&
                complaintMasterModel.getContainter().equalsIgnoreCase("Okay")  &&
                ( complaintMasterModel.getTerminal().toString().equalsIgnoreCase("Okay") ||
                        complaintMasterModel.getTerminal().toString().equalsIgnoreCase("Physical Damaged") );
    }

    private void getChargingBtnDetails() {

        if(complaintMasterModel.getInitial_btr().equalsIgnoreCase("D")){
            btnBeforeCharging.setText(getResources().getString(R.string.view_before_cherging));
            btnBeforeCharging.setBackgroundColor(getResources().getColor(R.color.light_green));
            btnBeforeCharging.setTextColor(getResources().getColor(R.color.white));

        }else{
            btnBeforeCharging.setText("REPORT BEFORE TEST");
            btnBeforeCharging.setBackgroundColor(getResources().getColor(R.color.white));
            btnBeforeCharging.setTextColor(getResources().getColor(R.color.black));
        }

        if(complaintMasterModel.getFinal_btr().equalsIgnoreCase("D")){
            btnAfterCharging.setText(getResources().getString(R.string.view_after_cherging));
            btnAfterCharging.setBackgroundColor(getResources().getColor(R.color.light_green));
            btnAfterCharging.setTextColor(getResources().getColor(R.color.white));
            binding.metDataBtn.setVisibility(VISIBLE);

        }else{
            btnAfterCharging.setText("REPORT AFTER TEST");
            btnAfterCharging.setBackgroundColor(getResources().getColor(R.color.white));
            btnAfterCharging.setTextColor(getResources().getColor(R.color.black));
        }
    }

    private void metValidation(CallBY metType) {
        switch(metType){
            case GET_JOB_DETAILS_CALLER ->  getJobDetailMetCheck();
            case SPINNER_CALLER -> metSpinnerSelectionCheck();
        }
    }

    private void metSpinnerSelectionCheck() {
        if((complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN") &&
                (complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("")||
                        complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("NO")))) {

            visualInspectionVisibility(false);
            binding.ltyMETInstalled.setVisibility(GONE);
            binding.ltyChargerInstalled.setVisibility(GONE);

        }else
        if(binding.spinnerMETInstalled.getSelectedItem()!=null){
            filterMet(binding.spinnerMETInstalled.getSelectedItem().toString());
        }else{
            pleaseSelectedMET();
        }
    }

    private void filterMet(String txt){

        if(txt.equalsIgnoreCase(getResources().getString(R.string.MET)) || txt.equalsIgnoreCase(getResources().getString(R.string.yes))){
            int pos = METInstalledList.indexOf(getResources().getString(R.string.MET));
            binding.spinnerMETInstalled.setSelection(pos);
            selectedMet();
        }
        else if(txt.equalsIgnoreCase(getResources().getString(R.string.MANUAL)) || txt.equalsIgnoreCase(getResources().getString(R.string.no))){
            int pos = METInstalledList.indexOf(getResources().getString(R.string.MANUAL));
            binding.spinnerMETInstalled.setSelection(pos);
            selectedManual();
        }
        else{ pleaseSelectedMET(); }

    }

    private void pleaseSelectedMET(){
        binding.ltyTemp.setVisibility(GONE);

      //  binding.metDataBtn.setVisibility(GONE);

        binding.ltyLoadInWtt.setVisibility(GONE);

        binding.ltyChargerInstalled.setVisibility(GONE);
        binding.spinnerChargerInstalled.setSelection(0);

       // beforeAndAfterSavedMET();
    }

    private void selectedMet(){

      //  if(binding.ltyTemp.getVisibility()==GONE){ binding.ltyTemp.setVisibility(VISIBLE); }

       // binding.metDataBtn.setVisibility(VISIBLE);

        binding.ltyLoadInWtt.setVisibility(GONE);

        binding.ltyChargerInstalled.setVisibility(VISIBLE);
        binding.tvChargerInstalled.setText(R.string.met_installed);
        binding.tvChargerRemoved.setText(R.string.met_removed);

        installCharger(installChargerValidate());

        setChargerInstalledAdapter(filteredListYes);

    }

    private void selectedManual(){

     //   if(binding.ltyTemp.getVisibility()==GONE){ binding.ltyTemp.setVisibility(VISIBLE); }

      //  binding.metDataBtn.setVisibility(GONE);

        binding.ltyLoadInWtt.setVisibility(VISIBLE);

        binding.ltyChargerInstalled.setVisibility(VISIBLE);
        binding.tvChargerInstalled.setText(R.string.charger_installed);
        binding.tvChargerRemoved.setText(R.string.charger_removed);

        installCharger(installChargerValidate()); // included charger btn logic

        setChargerInstalledAdapter(fullList);

    }

    private void getJobDetailMetCheck() {

        if((complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN") &&
                (complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("")||
                        complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("NO")))) {

            visualInspectionVisibility(false);
            binding.ltyMETInstalled.setVisibility(GONE);
            binding.ltyChargerInstalled.setVisibility(GONE);

        }else if(complaintMasterModel.getInitial_btr().equalsIgnoreCase("D")){

            if(complaintMasterModel.getTop_lid().isEmpty() || complaintMasterModel.getContainter().isEmpty()){
                int topOkayPos = topLidList.indexOf("Okay");
                int containerOkayPos = pendingContainerList.indexOf("Okay");
                int terminalOkayPos = pendingTerminalList.indexOf("Okay");

                binding.spinnerTopLidPending.setSelection(topOkayPos);
                binding.spinnerContainer.setSelection(containerOkayPos);
                binding.spinnerPendingTerminal.setSelection(terminalOkayPos);

                binding.spinnerTopLidPending.setEnabled(false);
                binding.spinnerContainer.setEnabled(false);
                binding.spinnerPendingTerminal.setEnabled(false);
            }

            filterMet(complaintMasterModel.getInitial_btr_met_status());

            binding.spinnerMETInstalled.setEnabled(false);

            if(complaintMasterModel.getTemp()!=null && !complaintMasterModel.getTemp().isEmpty()){
                binding.tvLTemp.setText(complaintMasterModel.getTemp());
                binding.tvLTemp.setEnabled(false);
            }


        }
        else {

            String txt = complaintMasterModel.getTest_met();
            int pos = METInstalledList.indexOf(txt);
            binding.spinnerMETInstalled.setSelection(pos);

            binding.tvLTemp.setText(complaintMasterModel.getTemp());

        }

    }

    private  void repairStatusSelection(String selectionString){

        String position="0";

        if(repairStatusMap.containsKey(selectionString)){
            position = repairStatusMap.get(selectionString)==null?"":repairStatusMap.get(selectionString);
        }

        spinnerRepairStatus.setSelection(Integer.parseInt(position));

    }

    public void WtyCameraClicked() {
        isCameraSelected=true;
        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        File file = getOutputMediaFile("_1");
        if (file != null) {

            ImagePath1 = file.getAbsolutePath();

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                picUri1 = Uri.fromFile(file); // create
            } else {
                picUri1 = FileProvider.getUriForFile(getApplicationContext(), getApplicationContext().getPackageName() + ".provider", file);
            }

            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            i.putExtra(MediaStore.EXTRA_OUTPUT, picUri1); // set the image file
            startActivityForResult(i, 0);

            RESULT_CODE = 0;

        } else {
            Toast.makeText(this, "Could not create file", Toast.LENGTH_SHORT).show();
        }
    }

    private String BatteryIVFileName ="_10";
    private String batteryImageFilePath;
    public void btrCameraClicked() {

        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        File file = getOutputMediaFileBattery(BatteryIVFileName);

        if (file != null) {

            batteryImageFilePath = file.getAbsolutePath();

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                picUri1 = Uri.fromFile(file); // create
            } else {
                picUri1 = FileProvider.getUriForFile(getApplicationContext(), getApplicationContext().getPackageName() + ".provider", file);
            }

            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            i.putExtra(MediaStore.EXTRA_OUTPUT, picUri1); // set the image file
            startActivityForResult(i, 101);

            RESULT_CODE = 101;

        } else {
            Toast.makeText(this, "Could not create file", Toast.LENGTH_SHORT).show();
        }
    }
    private File getOutputMediaFile(String fileName) {

        File mediaStorageDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).getAbsolutePath(), "/MicrotekImages");
        /** Create the storage directory if it does not exist */
        if (!mediaStorageDir.exists()) {
            if (!mediaStorageDir.mkdirs()) {
                return null;
            }
        }
        /** Create a media file name */
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        File mediaFile;
        mediaFile = new File(mediaStorageDir.getPath() + File.separator + "IMG_" + timeStamp + complaint_no + fileName + ".jpg");
        return mediaFile;
    }

    private File getOutputMediaFileBattery(String fileName) {

        File mediaStorageDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).getAbsolutePath(), "/MicrotekImages");
        /** Create the storage directory if it does not exist */
        if (!mediaStorageDir.exists()) {
            if (!mediaStorageDir.mkdirs()) {
                return null;
            }
        }
        /** Create a media file name */
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        File mediaFile;
        mediaFile = new File(mediaStorageDir.getPath() + File.separator + "IMG_" + timeStamp + complaint_no + fileName + ".jpg");
        return mediaFile;
    }
    @SuppressLint("SimpleDateFormat")
    public void InvoiceCameraClicked() {
        isCamera2Selected=true;
        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        File file = getOutputMediaFile("_2");
        if (file != null) {
            ImagePath2 = file.getAbsolutePath();
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                picUri2 = Uri.fromFile(file); // create
            } else {
                picUri2 = FileProvider.getUriForFile(getApplicationContext(), getApplicationContext().getPackageName() + ".provider", file);
            }
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            i.putExtra(MediaStore.EXTRA_OUTPUT, picUri2); // set the image file
            startActivityForResult(i, 1);
            Log.d("requestCode:", ":" + 1);
            RESULT_CODE = 1;
        } else {
            Toast.makeText(this, "Could not create file", Toast.LENGTH_SHORT).show();
        }
    }

    public void ChargerInstalledCameraClicked() {

        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        File file = getOutputMediaFile("_3");
        if (file != null) {
            ImagePath3 = file.getAbsolutePath();
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                picUri3 = Uri.fromFile(file); // create
            } else {
                picUri3 = FileProvider.getUriForFile(getApplicationContext(), getApplicationContext().getPackageName() + ".provider", file);
            }
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            i.putExtra(MediaStore.EXTRA_OUTPUT, picUri3); // set the image file
            startActivityForResult(i, 2);
            Log.d("requestCode:", ":" + 2);
            RESULT_CODE = 2;
        } else {
            Toast.makeText(this, "Could not create file", Toast.LENGTH_SHORT).show();
        }
    }

    private void OCVCameraClicked() {

        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        File file = getOutputMediaFile("_OtherImg");
        if (file != null) {
            ImagePath6 = file.getAbsolutePath();
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                picUriOther = Uri.fromFile(file); // create
            } else {
                picUriOther = FileProvider.getUriForFile(getApplicationContext(), getApplicationContext().getPackageName() + ".provider", file);
            }
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            i.putExtra(MediaStore.EXTRA_OUTPUT, picUriOther); // set the image file
            startActivityForResult(i, 20);
            RESULT_CODE = 20;
            Log.d("requestCode:", ":" + 20);
        } else {
            Toast.makeText(this, "Could not create file", Toast.LENGTH_SHORT).show();
        }
    }


     public void serialNumberGalry() {
      // Create an intent to pick an image from the gallery
      Intent photoPickerIntent = new Intent(Intent.ACTION_PICK);
      photoPickerIntent.setType("image/*"); // Limit to image MIME type
      file3 = new File(PATH + "_SNo.jpg");
      ImagePath4 = file3.getAbsolutePath();
      RESULT_CODE = 14;
      startActivityForResult(photoPickerIntent, RESULT_CODE);
  }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);

        try {

            picUri1 = savedInstanceState.getParcelable("picUri1");
            picUri2 = savedInstanceState.getParcelable("picUri2");
            picUri3 = savedInstanceState.getParcelable("picUri3");
            picUri4 = savedInstanceState.getParcelable("picUri4");
            picUriOther = savedInstanceState.getParcelable("picUriOther");

            ImagePath1 = savedInstanceState.getString("ImagePath1");
            ImagePath2 = savedInstanceState.getString("ImagePath2");
            ImagePath3 = savedInstanceState.getString("ImagePath3");
            ImagePath4 = savedInstanceState.getString("ImagePath4");
            ImagePath6 = savedInstanceState.getString("ImagePath6");

            RESULT_CODE = savedInstanceState.getInt("RESULT_CODE", -1);

            if(ImagePath1 != null && RESULT_CODE != 0){

                try {

                    String path1 = ImagePath1;

                    file = new File(path1);

                    scanFile(path1);

                    Bitmap bitmap;

                    BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();

                    bitmap = BitmapFactory.decodeFile(file.getAbsolutePath(), bitmapOptions);

                    battery_image1.setImageBitmap(bitmap);
                    img_as1 = bitmap;

                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
            if (batteryImageFilePath != null && RESULT_CODE != 101) {

                try {

                    String path101 = batteryImageFilePath;

                    batteryImageFile = new File(path101);

                    scanFile(path101);

                    Bitmap bitmap101;

                    BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();

                    bitmap101 = BitmapFactory.decodeFile(batteryImageFile.getAbsolutePath(), bitmapOptions);

                    batteryImageViewIV.setImageBitmap(bitmap101);
                    img_as101 = bitmap101;

                } catch (Exception e) {
                    e.printStackTrace();
                }

            }

            if (ImagePath2 != null && RESULT_CODE != 1) {

                try {

                    String path2 = ImagePath2;

                    file1 = new File(path2);

                    scanFile(path2);

                    Bitmap bitmap1;

                    BitmapFactory.Options bitmapOptions1 = new BitmapFactory.Options();

                    bitmap1 = BitmapFactory.decodeFile(file1.getAbsolutePath(), bitmapOptions1);

                    battery_image2.setImageBitmap(bitmap1);

                    img_as2 = bitmap1;

                } catch (Exception e) {
                    e.printStackTrace();
                }

            }

            if (ImagePath3 != null && RESULT_CODE != 2) {

                try {

                    String path3 = ImagePath3;

                    file2 = new File(path3);


                    scanFile(path3);

                    Bitmap bitmap2;

                    BitmapFactory.Options bitmapOptions2 = new BitmapFactory.Options();

                    bitmap2 = BitmapFactory.decodeFile(file2.getAbsolutePath(), bitmapOptions2);

                    battery_image3.setImageBitmap(bitmap2);
                    img_as3 = bitmap2;

                } catch (Exception e) {
                    e.printStackTrace();
                }


            } if (ImagePath18 != null && RESULT_CODE != 18) {

                try {

                    String path3 = ImagePath18;

                    file18 = new File(path3);


                    scanFile(path3);

                    Bitmap bitmap18;

                    BitmapFactory.Options bitmapOptions2 = new BitmapFactory.Options();

                    bitmap18 = BitmapFactory.decodeFile(file18.getAbsolutePath(), bitmapOptions2);

                    serialNumberImageView.setImageBitmap(bitmap18);
                    img_as18 = bitmap18;

                } catch (Exception e) {
                    e.printStackTrace();
                }


            }

            if (ImagePath4 != null && RESULT_CODE != 3) {

                try {


                    String path4 = ImagePath4;

                    file3 = new File(path4);


                    scanFile(path4);

                    Bitmap bitmap3;

                    BitmapFactory.Options bitmapOptions3 = new BitmapFactory.Options();

                    bitmap3 = BitmapFactory.decodeFile(file3.getAbsolutePath(), bitmapOptions3);

                    serialNumberImageView.setImageBitmap(bitmap3);
                    serialimg = bitmap3;

                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
            if (ImagePath6 != null && RESULT_CODE != 20) {

                try {


                    String path4 = ImagePath6;

                    file4 = new File(path4);


                    scanFile(path4);

                    Bitmap bitmap3;

                    BitmapFactory.Options bitmapOptions3 = new BitmapFactory.Options();

                    bitmap3 = BitmapFactory.decodeFile(file3.getAbsolutePath(), bitmapOptions3);

                    battery_image4.setImageBitmap(bitmap3);
                    img_other = bitmap3;

                } catch (Exception e) {
                    e.printStackTrace();
                }

            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }
    private void scanFile(String file) {

        MediaScannerConnection.scanFile(this, new String[]{file}, null, new MediaScannerConnection.OnScanCompletedListener() {
            public void onScanCompleted(String path, Uri uri) {
                Log.i("ExternalStorage", "Scanned " + path + ":");
                Log.i("ExternalStorage", "-> uri=" + uri);
            }
        });

    }
    private void com3() {

        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        File file = getOutputMediaFile("_SRNO");
        if (file != null) {
            ImagePath4 = file.getAbsolutePath();
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                picUri4 = Uri.fromFile(file); // create
            } else {
                picUri4 = FileProvider.getUriForFile(getApplicationContext(), getApplicationContext().getPackageName() + ".provider", file);
            }
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            i.putExtra(MediaStore.EXTRA_OUTPUT, picUri4); // set the image file
            startActivityForResult(i, 3);
            RESULT_CODE = 3;
            Log.d("requestCode:", ":" + 3);
        } else {
            Toast.makeText(this, "Could not create file", Toast.LENGTH_SHORT).show();
        }
    }

    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        IntentResult intentResult = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        View currentFocusView = getCurrentFocus();

        if (resultCode == Constant.DOPUpdatesCusDetais) {

            String name = data.getStringExtra("n");
            String mobile = data.getStringExtra("m");
            String address = data.getStringExtra("a");

            CusDetailsUpdated cusDetailsUpdated = (CusDetailsUpdated) data.getSerializableExtra("cusDetailsUpdated");

            complaintMasterModel.setName(name);
            complaintMasterModel.setContact_no(mobile);
            complaintMasterModel.setAddress1(address);

            binding.customerNameTv.setText(name);
            binding.customerPhoneTv.setText(mobile);
            binding.customerAddressTv.setText(address);

            Constant.customerDetailsUpdated2 = false;

            if(cusDetailsUpdated!=null){

                String pin = cusDetailsUpdated.getPinCode();
                String state = cusDetailsUpdated.getState();
                String city = cusDetailsUpdated.getCity();

                complaintMasterModel.setPincode(pin);
                complaintMasterModel.setState(state);
                complaintMasterModel.setCity(city);

                binding.customerCityTv.setText(city);

            }
        }

        if (currentFocusView instanceof EditText) {
            dummyEditText = (EditText) currentFocusView;
            dummyEditText.clearFocus();
        }


        if (resultCode == Constant.RETURN_PENDING_LIST) {
            Intent resultIntent = new Intent();
            setResult(Constant.PENDING_RETURN, resultIntent);
            finish();
        }

        if (requestCode == Constant.PENDING_LIST_REFRESH_REQUEST_CODE && resultCode == RESULT_OK) {
            Intent resultIntent = new Intent();
            setResult(RESULT_OK, resultIntent);
            finish();
        }
        try {
            if (resultCode == 10001) {

                complaintMasterModel.setInitial_btr(data.getStringExtra("initial_btr"));
                complaintMasterModel.setInitial_btr_met_status(data.getStringExtra("met_status"));

                if(complaintMasterModel.getInitial_btr().equalsIgnoreCase("D")){
                    btnBeforeCharging.setText(getResources().getString(R.string.view_before_cherging));
                    btnBeforeCharging.setBackgroundColor(getResources().getColor(R.color.light_green));
                    btnBeforeCharging.setTextColor(getResources().getColor(R.color.white));

                }else{
                    btnBeforeCharging.setText("REPORT BEFORE TEST");
                    btnBeforeCharging.setBackgroundColor(getResources().getColor(R.color.white));
                    btnBeforeCharging.setTextColor(getResources().getColor(R.color.black));
                }

                if(!complaintMasterModel.getInitial_btr_met_status().isEmpty()){
                    if(complaintMasterModel.getInitial_btr_met_status().equalsIgnoreCase(getResources().getString(R.string.MET))){
                        binding.spinnerMETInstalled.setSelection(2);
                    }else if(complaintMasterModel.getInitial_btr_met_status().equalsIgnoreCase(getResources().getString(R.string.MANUAL))){
                        binding.spinnerMETInstalled.setSelection(1);
                    }
                    binding.spinnerMETInstalled.setEnabled(false);

                }
            }


            if(resultCode == 1001) {

             /*  // complaintMasterModel.setAllow_serial_change("TRUE");
                boolean SerialChange = complaintMasterModel.getAllow_serial_change() ? complaintMasterModel.getAllow_serial_change() : FALSE;

                if (SerialChange) {
                    serialNumberValidate.setVisibility(VISIBLE);
                } else {
                    serialNumberValidate.setVisibility(View.GONE);
                }*/

                Intent resultIntent = new Intent();
                setResult(RESULT_OK, resultIntent);
                finish();
            }
            else if (resultCode == 10002) {

                complaintMasterModel.setFinal_btr(data.getStringExtra("final_btr"));

                if(complaintMasterModel.getFinal_btr().equalsIgnoreCase("D")){
                    btnAfterCharging.setText(getResources().getString(R.string.view_after_cherging));
                    btnAfterCharging.setBackgroundColor(getResources().getColor(R.color.light_green));
                    btnAfterCharging.setTextColor(getResources().getColor(R.color.white));
                    binding.metDataBtn.setVisibility(VISIBLE);

                }else{
                    btnAfterCharging.setText("REPORT AFTER TEST");
                    btnAfterCharging.setBackgroundColor(getResources().getColor(R.color.white));
                    btnAfterCharging.setTextColor(getResources().getColor(R.color.black));
                }
            }



        }
        catch (Exception e) {
            e.printStackTrace();
        }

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


        if (resultCode != Activity.RESULT_CANCELED && requestCode == 200) {
            String signatureImagePath = data.getStringExtra("signatureImagePath");
            Log.d("signatureImagePath", "onActivityResult:" + signatureImagePath);
            fileSignature = new File(signatureImagePath);
            Log.d("signatureImagePath", "onActivityResult:" + fileSignature.getAbsolutePath());
            scanFile(signatureImagePath);
            Bitmap bitmap;
            BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
            bitmap = BitmapFactory.decodeFile(fileSignature.getAbsolutePath(), bitmapOptions);
            //Reducing file size by reducing image quality by Sudhakar 23August 2018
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
            singImg = bitmap;
            BitmapFactory.Options bitmapOptions555 = new BitmapFactory.Options();
            Bitmap bitmap555;
            bitmap555 = BitmapFactory.decodeFile(fileSignature.getAbsolutePath(), bitmapOptions555);
            Log.d("TAG", "ResultSignImgPath: +" + fileSignature.getAbsolutePath());
            bitmap555 = Shrinkmethod(fileSignature.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
            ByteArrayOutputStream stream5 = new ByteArrayOutputStream();
            bitmap555.compress(Bitmap.CompressFormat.PNG, 90, stream5);
            byte[] byte_arr5 = stream5.toByteArray();
            // Encode Image to String
            encodedStrSign = Base64.encodeToString(byte_arr5, 0);
            Log.d("TAG", "onActSignEncodedStr " + encodedStrSign);
            String[] fileNameSegments5 = fileSignature.getAbsolutePath().split("/");
            Log.d("ImageUplaodInstall", "path:" + fileSignature.getAbsolutePath());
            signFileName = fileSignature.getAbsolutePath().substring(fileSignature.getAbsolutePath().lastIndexOf("/") + 1);
            Log.d("TAG", "onActFileNameSign: " + signFileName);
        }
        else if (requestCode == 200 && resultCode == Activity.RESULT_CANCELED) {
            fileSignature = null;
            signatureImageView.setImageBitmap(null);
            singImg = null;
        }
        if (requestCode != GPSTracker.REQUEST_CHECK_SETTINGS && resultCode != Activity.RESULT_CANCELED) {
            Log.d("requestCode:", "onActivityResult:" + requestCode);
            switch (requestCode) {

                case 0:

                    String path1 = ImagePath1;
                    file = new File(path1);

                    scanFile(path1);

                    Bitmap bitmap;
                    BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
                    bitmap = BitmapFactory.decodeFile(file.getAbsolutePath(), bitmapOptions);
                    FileOutputStream out = null;

                    try {
                        out = new FileOutputStream(path1);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }

                    bitmap = ImageHelper.compressImage(bitmap, bitmapOptions, path1);
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out);
                    battery_image1.setImageBitmap(bitmap);
                    img_as1 = bitmap;
                    BitmapFactory.Options bitmapOptions111 = new BitmapFactory.Options();
                    Bitmap bitmap111;
                    bitmap111 = BitmapFactory.decodeFile(file.getAbsolutePath(), bitmapOptions111);

                    bitmap111 = Shrinkmethod(file.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    bitmap111.compress(Bitmap.CompressFormat.PNG, 90, stream);

                    byte[] byte_arr = stream.toByteArray();

                    encodedStr1 = Base64.encodeToString(byte_arr, 0);
                    wtryImageFlag =true;

                    String[] fileNameSegments = file.getAbsolutePath().split("/");

                    fileName1 = file.getAbsolutePath().substring(file.getAbsolutePath().lastIndexOf("/") + 1);

                    break;

                    case 101:

                    String path101 = batteryImageFilePath;

                    batteryImageFile = new File(path101);

                    scanFile(path101);

                    Bitmap bitmap101;

                    BitmapFactory.Options bitmapOptions101 = new BitmapFactory.Options();

                    bitmap101 = BitmapFactory.decodeFile(batteryImageFile.getAbsolutePath(), bitmapOptions101);

                    FileOutputStream out101 = null;

                    try {
                        out101 = new FileOutputStream(path101);
                    } catch (FileNotFoundException e){
                        e.printStackTrace();
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }

                    bitmap101 = ImageHelper.compressImage(bitmap101, bitmapOptions101, path101);
                    bitmap101.compress(Bitmap.CompressFormat.JPEG, 95, out101);

                    batteryImageViewIV.setImageBitmap(bitmap101);

                    img_as101 = bitmap101;
                    BitmapFactory.Options bitmapOptions1011 = new BitmapFactory.Options();

                    Bitmap bitmap1110;
                    bitmap1110 = BitmapFactory.decodeFile(batteryImageFile.getAbsolutePath(), bitmapOptions1011);
                    bitmap1110 = Shrinkmethod(batteryImageFile.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);

                    ByteArrayOutputStream stream101 = new ByteArrayOutputStream();

                    bitmap1110.compress(Bitmap.CompressFormat.PNG, 90, stream101);

                    byte[] byte_arr101 = stream101.toByteArray();

                    batteryEncodedStr1 = Base64.encodeToString(byte_arr101, 0);

                    String[] fileNameSegments101 = batteryImageFile.getAbsolutePath().split("/");

                    BatteryIVFile1 = batteryImageFile.getAbsolutePath().substring(batteryImageFile.getAbsolutePath().lastIndexOf("/") + 1);

                    break;
                case 1:
                    String path2 = ImagePath2;
                    file1 = new File(path2);
                    scanFile(path2);
                    Bitmap bitmap1;
                    BitmapFactory.Options bitmapOptions1 = new BitmapFactory.Options();
                    bitmap1 = BitmapFactory.decodeFile(file1.getAbsolutePath(), bitmapOptions1);

                    FileOutputStream out1 = null;
                    try {
                        out1 = new FileOutputStream(path2);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }
                    bitmap1 = ImageHelper.compressImage(bitmap1, bitmapOptions1, path2);
                    bitmap1.compress(Bitmap.CompressFormat.JPEG, 95, out1);
                    battery_image2.setImageBitmap(bitmap1);
                    img_as2 = bitmap1;
                    BitmapFactory.Options bitmapOptions222 = new BitmapFactory.Options();
                    Bitmap bitmap222;
                    bitmap222 = BitmapFactory.decodeFile(file1.getAbsolutePath(), bitmapOptions222);

                    bitmap222 = Shrinkmethod(file1.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream2 = new ByteArrayOutputStream();
                    bitmap222.compress(Bitmap.CompressFormat.PNG, 90, stream2);
                    byte[] byte_arr2 = stream2.toByteArray();

                    encodedStr2 = Base64.encodeToString(byte_arr2, 0);

                    invImageFlag=true;

                    String[] fileNameSegments2 = file1.getAbsolutePath().split("/");

                    fileName2 = file1.getAbsolutePath().substring(file1.getAbsolutePath().lastIndexOf("/") + 1);

                    break;
                case 2:
                    String path3 = ImagePath3;
                    file2 = new File(path3);
                    scanFile(path3);
                    Bitmap bitmap2;
                    BitmapFactory.Options bitmapOptions2 = new BitmapFactory.Options();
                    bitmap2 = BitmapFactory.decodeFile(file2.getAbsolutePath(), bitmapOptions2);

                    FileOutputStream out2 = null;
                    try {
                        out2 = new FileOutputStream(path3);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }
                    bitmap2 = ImageHelper.compressImage(bitmap2, bitmapOptions2, path3);
                    bitmap2.compress(Bitmap.CompressFormat.JPEG, 95, out2);
                    battery_image3.setImageBitmap(bitmap2);
                    img_as3 = bitmap2;
                    BitmapFactory.Options bitmapOptions333 = new BitmapFactory.Options();
                    Bitmap bitmap333;
                    bitmap333 = BitmapFactory.decodeFile(file2.getAbsolutePath(), bitmapOptions333);
                    bitmap333 = Shrinkmethod(file2.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream3 = new ByteArrayOutputStream();
                    bitmap333.compress(Bitmap.CompressFormat.PNG, 90, stream3);
                    byte[] byte_arr3 = stream3.toByteArray();
                    encodedStr3 = Base64.encodeToString(byte_arr3, 0);

                    chargerInstalImageFlag =true;

                    Log.d("TAG", "onActEncodedStr1 " + encodedStr1);
                    String[] fileNameSegments3 = file2.getAbsolutePath().split("/");
                    Log.d("ImageUplaodInstall", "path:" + file2.getAbsolutePath());
                    fileName3 = file2.getAbsolutePath().substring(file2.getAbsolutePath().lastIndexOf("/") + 1);
                    Log.d("TAG", "onActFileName1: " + fileName2);

                    break;
                case 3:
                    String path4 = ImagePath4;
                    file3 = new File(path4);
                    scanFile(path4);
                    Bitmap bitmap3;
                    BitmapFactory.Options bitmapOptions3 = new BitmapFactory.Options();
                    bitmap3 = BitmapFactory.decodeFile(file3.getAbsolutePath(), bitmapOptions3);

                    FileOutputStream out3 = null;
                    try {
                        out3 = new FileOutputStream(path4);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }
                    bitmap3 = ImageHelper.compressImage(bitmap3, bitmapOptions3, path4);
                    bitmap3.compress(Bitmap.CompressFormat.JPEG, 95, out3);
                    serialNumberImageView.setImageBitmap(bitmap3);
                    serialimg = bitmap3;
                    BitmapFactory.Options bitmapOptions444 = new BitmapFactory.Options();
                    Bitmap bitmap444;
                    bitmap444 = BitmapFactory.decodeFile(file3.getAbsolutePath(), bitmapOptions444);
                    Log.d("TAG", "ResultSignImgPath: +" + file3.getAbsolutePath());
                    bitmap444 = Shrinkmethod(file3.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream4 = new ByteArrayOutputStream();
                    bitmap444.compress(Bitmap.CompressFormat.PNG, 90, stream4);
                    byte[] byte_arr4 = stream4.toByteArray();
                    // Encode Image to String
                    encodedStrSerial = Base64.encodeToString(byte_arr4, 0);
                    Log.d("TAG", "onActEncodedStr1 " + encodedStrSerial);
                    String[] fileNameSegments4 = file3.getAbsolutePath().split("/");
                    Log.d("ImageUplaodInstall", "path:" + file3.getAbsolutePath());
                    serialFileName = file3.getAbsolutePath().substring(file3.getAbsolutePath().lastIndexOf("/") + 1);
                    flagSerialNumberImageMandatory=false;
                    Log.d("TAG", "onActFileName1: " + serialFileName);
                    break;

                case 20:
                    String path6 = ImagePath6;
                    file4 = new File(path6);
                    scanFile(path6);
                    Bitmap bitmap6;
                    BitmapFactory.Options bitmapOptions6 = new BitmapFactory.Options();
                    bitmap6 = BitmapFactory.decodeFile(file4.getAbsolutePath(), bitmapOptions6);
                    //Reducing file size by reducing image quality by Sudhakar 23August 2018
                    FileOutputStream out6 = null;
                    try {
                        out6 = new FileOutputStream(path6);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }
                    bitmap6 = ImageHelper.compressImage(bitmap6, bitmapOptions6, path6);
                    bitmap6.compress(Bitmap.CompressFormat.JPEG, 95, out6);
                    battery_image4.setImageBitmap(bitmap6);
                    img_other = bitmap6;
                    BitmapFactory.Options bitmapOptions666 = new BitmapFactory.Options();
                    Bitmap bitmap666;
                    bitmap666 = BitmapFactory.decodeFile(file4.getAbsolutePath(), bitmapOptions666);
                    bitmap666 = Shrinkmethod(file4.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream6 = new ByteArrayOutputStream();
                    bitmap666.compress(Bitmap.CompressFormat.PNG, 90, stream6);
                    byte[] byte_arr6 = stream6.toByteArray();

                    other_encodedStr = Base64.encodeToString(byte_arr6, 0);

                    OCVImageFlag =true;

                    String[] fileNameSegments6 = file4.getAbsolutePath().split("/");

                    fileName6 = file4.getAbsolutePath().substring(file4.getAbsolutePath().lastIndexOf("/") + 1);

                    break;
                case 21:
                    if (resultCode == Activity.RESULT_OK) {
                        Uri selectImage = data.getData();
                        try {
                            File mFile = new File(ImagePath6);
                            file4 = mFile;
                            ImagePath6 = file4.getAbsolutePath();

                            InputStream inputStream = getContentResolver().openInputStream(selectImage);
                            Bitmap bitmap11 = BitmapFactory.decodeStream(inputStream);
                            FileOutputStream out11 = new FileOutputStream(ImagePath6);

                            try {
                                String filePath = PathUtil.getPath(this, selectImage);
                                //file4 = new File(filePath);
                                bitmap11 = ImageHelper.compressImageFromURI(filePath, this);
                            } catch (Exception e) {
                                bitmap11 = Utils.scaleBitmap(bitmap11, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }
                            bitmap11.compress(Bitmap.CompressFormat.JPEG, 90, out11);
                            Picasso.get().load(file4).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(battery_image4);
                            bp6 = bitmap11;
                            img_other = bitmap11;
                            encodedMethodImg6(ImagePath6);

                            OCVImageFlag =true;

                        } catch (FileNotFoundException e1) {
                            Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                    }
                    break;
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
                                bitmap11 = ImageHelper.compressImageFromURI(filePath, this);
                            } catch (Exception e) {
                                bitmap11 = Utils.scaleBitmap(bitmap11, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }


                            bitmap11.compress(Bitmap.CompressFormat.JPEG, 90, out11);
                            Picasso.get().load(file).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(battery_image1);

                            bp = bitmap11;

                            encodedMethodImg1(ImagePath1);

                            wtryImageFlag =true;

                        } catch (FileNotFoundException e1) {
                            Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                    }
                    break;

                    case 110:
                    if (resultCode == Activity.RESULT_OK) {

                        Uri selectImage110 = data.getData();

                        try {

                            File mFile101 = new File(batteryImageFilePath);

                            batteryImageFile = mFile101;
                            batteryImageFilePath = batteryImageFile.getAbsolutePath();

                            InputStream inputStream = getContentResolver().openInputStream(selectImage110);
                            Bitmap bitmap110 = BitmapFactory.decodeStream(inputStream);
                            FileOutputStream out110 = new FileOutputStream(batteryImageFilePath);
                            try {
                                String filePath101 = PathUtil.getPath(this, selectImage110);

                                bitmap110 = ImageHelper.compressImageFromURI(filePath101, this);
                            }
                            catch (Exception e) {
                                bitmap110 = Utils.scaleBitmap(bitmap110, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }

                            bitmap110.compress(Bitmap.CompressFormat.JPEG, 90, out110);

                            Picasso.get().load(batteryImageFile).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(batteryImageViewIV);

                            bp = bitmap110;

                            batteryencodedMethodImg1(batteryImageFilePath);

                        } catch (FileNotFoundException e1) {
                            Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode", Toast.LENGTH_SHORT).show();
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
                               // file1 = new File(filePath);
                                /*encodedMethodImg2 (filePath);*/
                                bitmap12 = ImageHelper.compressImageFromURI(filePath, this);
                            } catch (Exception e) {
                                e.printStackTrace();
                                Log.d("error:", "URISyntaxException");
                                bitmap12 = Utils.scaleBitmap(bitmap12, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }
                            bitmap12.compress(Bitmap.CompressFormat.JPEG, 90, out12);
                            Picasso.get().load(file1).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(battery_image2);
                            System.out.println("Image is browsed from gallary");
                            bp1 = bitmap12;

                            encodedMethodImg2(ImagePath2);

                            invImageFlag=true;

                        } catch (FileNotFoundException e1) {
                            // TODO Auto-generated catch block
                            Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode", Toast.LENGTH_SHORT).show();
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
                                bitmap13 = ImageHelper.compressImageFromURI(filePath, this);
                            } catch (Exception e) {
                                bitmap13 = Utils.scaleBitmap(bitmap13, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }

                            bitmap13.compress(Bitmap.CompressFormat.JPEG, 90, out13);
                            Picasso.get().load(file2).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(battery_image3);
                            bp2 = bitmap13;

                            encodedMethodImg3(ImagePath3);

                            chargerInstalImageFlag = true;

                        } catch (FileNotFoundException e1) {
                            Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                    }
                    break;
                   /* case 18:
                    if (resultCode == Activity.RESULT_OK) {
                        Uri selectImage3 = data.getData();
                        try {
                            File mFile = new File(ImagePath18);
                            file18 = mFile;
                            ImagePath18 = file18.getAbsolutePath();
                            InputStream inputStream = getContentResolver().openInputStream(selectImage3);
                            Bitmap bitmap18 = BitmapFactory.decodeStream(inputStream);
                            FileOutputStream out13 = new FileOutputStream(ImagePath18);
                            try {
                                String filePath = PathUtil.getPath(this, selectImage3);
                                //   encodedMethodImg3 (filePath);
                                bitmap18 = ImageHelper.compressImageFromURI(filePath, this);
                            } catch (Exception e) {
                                e.printStackTrace();
                                Log.d("error:", "URISyntaxException");
                                bitmap18= Utils.scaleBitmap(bitmap18, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }
                            bitmap18.compress(Bitmap.CompressFormat.JPEG, 90, out13);
                            Picasso.get().load(file18).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(serialNumberImageView);
                            System.out.println("Image is browsed from gallary");
                            flagSerialNumberImageMandatory=false;
                            img_as18 = bitmap18;
                            encodedMethodSerial(ImagePath4);
                        } catch (FileNotFoundException e1) {
                            // TODO Auto-generated catch block
                            Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                    }
                    break;*/
                case 14:
                    if (resultCode == Activity.RESULT_OK) {
                        Uri selectImage4 = data.getData();
                        try {
                            File mFile = new File(ImagePath4);
                            file3 = mFile;
                            ImagePath4 = file3.getAbsolutePath();
                            InputStream inputStream = getContentResolver().openInputStream(selectImage4);
                            Bitmap bitmap14 = BitmapFactory.decodeStream(inputStream);
                            FileOutputStream out14 = new FileOutputStream(ImagePath4);
                            try {
                                String filePath = PathUtil.getPath(this, selectImage4);
                                //  encodedMethodSerial (filePath);
                                bitmap14 = ImageHelper.compressImageFromURI(filePath, this);
                            } catch (Exception e) {
                                e.printStackTrace();
                                Log.d("error:", "URISyntaxException");
                                bitmap14 = Utils.scaleBitmap(bitmap14, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }
                            bitmap14.compress(Bitmap.CompressFormat.JPEG, 90, out14);
                            Picasso.get().load(file3).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(serialNumberImageView);
                            System.out.println("Image is browsed from gallary");
                            flagSerialNumberImageMandatory=false;
                            encodedMethodSerial(ImagePath4);
                        } catch (FileNotFoundException e1) {
                            // TODO Auto-generated catch block
                            Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                    }
                    break;
                case 15:
                    if (resultCode == Activity.RESULT_OK) {
                        Uri selectImage4 = data.getData();
                        try {
                            File mFile = new File(ImagePath5);
                            fileSignature = mFile;
                            ImagePath5 = fileSignature.getAbsolutePath();
                            InputStream inputStream = getContentResolver().openInputStream(selectImage4);
                            Bitmap bitmap15 = BitmapFactory.decodeStream(inputStream);
                            FileOutputStream out15 = new FileOutputStream(ImagePath5);
                            try {
                                String filePath = PathUtil.getPath(this, selectImage4);
                                //encodedMethodSign (filePath);
                                bitmap15 = ImageHelper.compressImageFromURI(filePath, this);
                            } catch (Exception e) {
                                e.printStackTrace();
                                Log.d("error:", "URISyntaxException");
                                bitmap15 = Utils.scaleBitmap(bitmap15, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }
                            bitmap15.compress(Bitmap.CompressFormat.JPEG, 90, out15);
                            Picasso.get().load(fileSignature).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(signatureImageView);
                            System.out.println("Image is browsed from gallary");
                            encodedMethodSign(ImagePath5);
                        } catch (FileNotFoundException e1) {
                            // TODO Auto-generated catch block
                            Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                    }
                    break;
                case 88:
                    String digipath = DigImgPath;
                    fileDigi = new File(digipath);
                    scanFile(digipath);
                    Bitmap bitmapDigi;
                    BitmapFactory.Options bitmapOptionsDigi = new BitmapFactory.Options();
                    bitmapDigi = BitmapFactory.decodeFile(fileDigi.getAbsolutePath(), bitmapOptionsDigi);
                    //Reducing file size by reducing image quality by Sudhakar 23August 2018
                    FileOutputStream outDigi = null;
                    try {
                        outDigi = new FileOutputStream(digipath);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }
                    bitmapDigi = ImageHelper.compressImage(bitmapDigi, bitmapOptionsDigi, digipath);
                    bitmapDigi.compress(Bitmap.CompressFormat.JPEG, 95, outDigi);
                    digiPayCap.setImageBitmap(bitmapDigi);
                    digiImgFlag = true;
                    BitmapFactory.Options bitmapOptionsdigi = new BitmapFactory.Options();
                    Bitmap bitmapdigi;
                    bitmapdigi = BitmapFactory.decodeFile(fileDigi.getAbsolutePath(), bitmapOptionsdigi);
//                    Log.d("TAG", "ResultSignImgPath: +" + file3.getAbsolutePath());
                    bitmapdigi = Shrinkmethod(fileDigi.getAbsolutePath(), Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream streamdigi = new ByteArrayOutputStream();
                    bitmapdigi.compress(Bitmap.CompressFormat.PNG, 90, streamdigi);
                    byte[] byte_arrdigi = streamdigi.toByteArray();
                    // Encode Image to String
                    digiEncodedStr = Base64.encodeToString(byte_arrdigi, 0);
                    Log.d("TAG", "onActEncodedStr1 " + digiEncodedStr);
                    String[] fileNameSegments44 = fileDigi.getAbsolutePath().split("/");
                    Log.d("ImageUplaodInstall", "path:" + fileDigi.getAbsolutePath());
                    digiFileName = fileDigi.getAbsolutePath().substring(fileDigi.getAbsolutePath().lastIndexOf("/") + 1);

                    //Log.d("TAG", "onActFileName1: " + serialFileName);

                    break;

                case 89:
                    if (resultCode == Activity.RESULT_OK) {
                        Uri selectImageDigi = data.getData();
                        try {

                            File mFile = new File(DigImgPath);

                            fileDigi = mFile;

                            DigImgPath = fileDigi.getAbsolutePath();

                            InputStream inputStream = getContentResolver().openInputStream(selectImageDigi);
                            Bitmap bitmap13Dig = BitmapFactory.decodeStream(inputStream);


                            FileOutputStream out13Dig = new FileOutputStream(DigImgPath);


                            try {

                                String filePath = PathUtil.getPath(this, selectImageDigi);

                                encodedMethodDigi(filePath);

                                bitmap13Dig = ImageHelper.compressImageFromURI(filePath, this);

                            } catch (Exception e) {
                                e.printStackTrace();
                                Log.d("error:", "URISyntaxException");
                                bitmap13Dig = Utils.scaleBitmap(bitmap13Dig, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }


                            bitmap13Dig.compress(Bitmap.CompressFormat.JPEG, 90, out13Dig);


                            Picasso.get().load(fileDigi).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(digiPayCap);
                            digiImgFlag = true;

                            System.out.println("Image is browsed from gallary");
                            bp2 = bitmap13Dig;

                        } catch (FileNotFoundException e1) {
                            // TODO Auto-generated catch block
                            Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode", Toast.LENGTH_SHORT).show();

                        }

                    } else {
                        Toast.makeText(this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                    }

               break;
            }
        }


        if (resultCode == Constant.TELEPHONIC_RESOLVED) {
            Intent resultIntent = new Intent();
            resultIntent.putExtra("msg", "Telephonic Resolved Saved Successfull");
            setResult(RESULT_OK, resultIntent);
            finish();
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




    @Override
    public void onLocationChanged(Location location) {
        if (location != null) {
            if (flagCanUpdateLocation) {
                flagCanUpdateLocation = false;
                latitude = location.getLatitude();
                longitude = location.getLongitude();
                revGeocode(location);
                Toast.makeText(getApplicationContext(), "Longitude:" + location.getLatitude() + "\nLatitude:" + location.getLongitude(), Toast.LENGTH_SHORT).show();
            }

            if (flagCanUpdatePunchLocation) {
                flagCanUpdatePunchLocation = false;
                punchLat = location.getLatitude();
                punchLon = location.getLongitude();
                revGeocodePunch(location);
                Toast.makeText(getApplicationContext(), "Longitude:" + location.getLatitude() + "\nLatitude:" + location.getLongitude(), Toast.LENGTH_SHORT).show();
            }

        }
        else {
            if (pd.isShowing()) {
                pd.dismiss();
            }
            Toast.makeText(getApplicationContext(), "Could not get Location .Please try Again", Toast.LENGTH_SHORT).show();
        }

    }



    @SuppressLint("StaticFieldLeak")
    private void revGeocodePunch(Location location) {

        new AsyncTask<Void, Void, Void>() {

            String finalAdd = "";

            @Override
            protected void onPreExecute() {
                super.onPreExecute();
            }

            @Override
            protected Void doInBackground(Void... voids) {

                if (Geocoder.isPresent()) {
                    finalAdd = getAddress(location.getLatitude(),location.getLongitude());
                }
                else {
                    reverseGeocodePunch(location.getLatitude(), location.getLongitude());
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
                    //jobLocation.setText(finalAdd);
                    jobLocationStringPunch = finalAdd;
                getTimePunch();
            }

        }.execute();
    }



    private String getAddress(double latitude, double longitude) {
        try {
            Geocoder geocoder = new Geocoder(BatteryRepairEdit.this, Locale.getDefault());
            List<Address> address = geocoder.getFromLocation(latitude,longitude, 1);
            if(address!=null){
                return address.get(0).getAddressLine(0);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return "";
    }

    private void reverseGeocodePunch(final double lat, final double longi) {

        RequestQueue queue = Volley.newRequestQueue(this);

        String url = "https://maps.googleapis.com/maps/api/geocode/json?latlng=" + lat + "," + longi + "&key=AIzaSyDLkvmH6Ux8dBGErwDUFFzPDVWz35qo9AI";

        pd.show();

        JsonObjectRequest js = new JsonObjectRequest(url, response -> {
            if (pd != null && pd.isShowing()) {
                pd.dismiss();
            }
            try {
                parseJSONPunch(response);
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(BatteryRepairEdit.this, "unable to get location please try later", Toast.LENGTH_SHORT).show();
            }
        }, error -> {

            if (pd != null && pd.isShowing()) {
                pd.dismiss();
            }
            Toast.makeText(BatteryRepairEdit.this, "unable to get location please try later", Toast.LENGTH_SHORT).show();

        });

        queue.getCache().clear();
        queue.add(js);

    }

    private void parseJSONPunch(JSONObject response) throws JSONException {

        String status = response.getString("status");

        if (status.equalsIgnoreCase("OK")) {

            JSONArray js = response.getJSONArray("results");
            JSONObject jss = js.getJSONObject(0);
            jobLocationStringPunch = jss.getString("formatted_address");
            getTimePunch();

        } else {
            Toast.makeText(BatteryRepairEdit.this, "unable to get location please try later", Toast.LENGTH_SHORT).show();
        }
    }

    private void getTimePunch() {

        RequestQueue queue = Volley.newRequestQueue(this);

        String url =SharedPere.Companion.getBaseUrl()+WebApi.GET_SERVER_DATETIME;
        pd.show();

        JsonArrayRequest js = new JsonArrayRequest(url, response -> {
            if (pd != null && pd.isShowing()) {
                pd.dismiss();
            }
            try {

                JSONObject js1 = response.getJSONObject(0);

                realTimePunchDate = js1.getString("server_date");
                realTimePunchTime = js1.getString("server_time");

                try {

                    if (Utils.isTimeBetweenTwoTime("22:45:00", "00:15:00", js1.getString("server_time"))) {

                        AlertDialog.Builder builder;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            builder = new AlertDialog.Builder(BatteryRepairEdit.this, android.R.style.Theme_Material_Dialog_Alert);
                        }else {
                            builder = new AlertDialog.Builder(BatteryRepairEdit.this);
                        }
                        builder.setTitle("Can not edit.").setCancelable(false).setMessage("Current time lies between 10:45 PM to 12:15 AM. Please try after some time.").setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                BatteryRepairEdit.this.finish();
                            }
                        }).setNegativeButton(android.R.string.no, (dialog, which) -> BatteryRepairEdit.this.finish()).setIcon(android.R.drawable.ic_dialog_alert).show();
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }

                JSONArray jsonArray = new JSONArray();
                JSONObject jsonObject = new JSONObject();

                try {

                    jsonObject.put("job_no", complaintMasterModel.getJob_no());
                    jsonObject.put("eng_id", sharedPrefs.getEngId());
                    jsonObject.put("punch_latitude", punchLat);
                    jsonObject.put("punch_longitude", punchLon);
                    jsonObject.put("punch_address", jobLocationStringPunch);
                    jsonObject.put("punch_date", realTimePunchDate);
                    jsonObject.put("punch_time", realTimePunchTime);

                    jsonArray.put(jsonObject);

                } catch (Exception e) {
                    e.printStackTrace();
                }

                postDataToSERVER(SharedPere.Companion.getBaseUrl()+WebApi.POST_PUNCH_DETAILS, "punchJSON", jsonArray.toString());

            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(BatteryRepairEdit.this, "unable to get location please try later", Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            if (pd != null && pd.isShowing()) {
                pd.dismiss();
            }
            Toast.makeText(BatteryRepairEdit.this, "unable to get time please try later", Toast.LENGTH_SHORT).show();
        });
        queue.add(js);
        queue.getCache().clear();
    }

    public void postDataToSERVER(String API, final String key, final String body) {

        try {

            StringRequest strreq = new StringRequest(Request.Method.POST, API, new Response.Listener<String>() {
                @Override
                public void onResponse(String Response) {
                    try {
                        Log.d("Response: ", "Punch Support Response : " + Response);
                        pd.dismiss();
                        JSONArray jsonArray = new JSONArray(Response);
                        punchJob(jsonArray);

                    } catch(Exception e) {
                        e.printStackTrace();
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    error.printStackTrace();
                    pd.dismiss();
                    if (error instanceof TimeoutError) {
                        Log.d("VOLLEY", "error  TimeoutError=>" + error.toString());
                    } else if (error instanceof ServerError) {
                        Log.d("VOLLEY", "error ServerError =>" + error.toString());
                    } else if (error instanceof AuthFailureError) {
                        Log.d("VOLLEY", "error AuthFailureError =>" + error.toString());
                    } else if (error instanceof NetworkError) {
                        Log.d("VOLLEY", "error  NetworkError=>" + error.toString());
                    } else if (error instanceof ParseError) {
                        Log.d("VOLLEY", "error ParseError =>" + error.toString());
                    } else {
                        Log.d("VOLLEY", "error nothingg =>" + error.toString());
                    }
                }
            }) {
                @Override
                public Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<>();
                    params.put(key, body);
                    return params;
                }
            };
            int socketTimeout = 100000;
            RetryPolicy policy = new DefaultRetryPolicy(socketTimeout, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
            strreq.setRetryPolicy(policy);
            requestQueue.add(strreq);
        }
        catch (Exception e) {
            e.printStackTrace();
            pd.dismiss();
        }
    }

    @SuppressLint("StaticFieldLeak")
    private void revGeocode(Location location) {
        new AsyncTask<Void, Void, Void>() {
            String finalAdd = "";

            @Override
            protected void onPreExecute() {
                super.onPreExecute();
            }

            @Override
            protected Void doInBackground(Void... voids) {

                Geocoder geocoder = new Geocoder(BatteryRepairEdit.this, Locale.getDefault());

                if (Geocoder.isPresent()) {

                    String add = "";

                    Log.d("location:", "present");

                    try {

                        List<Address> address = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);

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

                } else {reverseGeocode(location.getLatitude(), location.getLongitude());}

                return null;
            }

            @Override
            protected void onPostExecute(Void aVoid) {
                super.onPostExecute(aVoid);
                if (pd.isShowing()) {
                    pd.dismiss();
                }

                currentLocationTv.setText(finalAdd);
                jobLocationString = finalAdd;
                getTime();

            }

        }.execute();
    }

    private void reverseGeocode(final double lat, final double longi) {

        RequestQueue queue = Volley.newRequestQueue(this);

        String url = "https://maps.googleapis.com/maps/api/geocode/json?latlng=" + lat + "," + longi + "&key=AIzaSyDLkvmH6Ux8dBGErwDUFFzPDVWz35qo9AI";

        pd.show();
        JsonObjectRequest js = new JsonObjectRequest(url, response -> {
            if (pd != null && pd.isShowing()){
                pd.dismiss();
            }
            try {
                parseJSON(response);
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(BatteryRepairEdit.this, "unable to get location please try later", Toast.LENGTH_SHORT).show();
            }
        }, error -> {

            if (pd != null && pd.isShowing()) {
                pd.dismiss();
            }

            Toast.makeText(BatteryRepairEdit.this, "unable to get location please try later", Toast.LENGTH_SHORT).show();
        });

        queue.getCache().clear();
        queue.add(js);

    }

    private void parseJSON(JSONObject response) throws JSONException {

        String status = response.getString("status");

        if (status.equalsIgnoreCase("OK")) {

            JSONArray js = response.getJSONArray("results");
            JSONObject jss = js.getJSONObject(0);
            jobLocationString = jss.getString("formatted_address");

            getTime();


        } else {
            Toast.makeText(BatteryRepairEdit.this, "unable to get location please try later", Toast.LENGTH_SHORT).show();
        }
    }


    private void getTime() {

        RequestQueue queue = Volley.newRequestQueue(this);

        String url =SharedPere.Companion.getBaseUrl()+WebApi.GET_SERVER_DATETIME;

        pd.show();

        JsonArrayRequest js = new JsonArrayRequest(url, response -> {
            if (pd != null && pd.isShowing()) {
                pd.dismiss();
            }
            try {

                JSONObject js1 = response.getJSONObject(0);

                realTimeStr = js1.getString("server_date") + " " + js1.getString("server_time");
                Log.d("Date"," Server Time and Date: "+realTimeStr);

                try {

                    if (Utils.isTimeBetweenTwoTime("22:45:00", "00:15:00", js1.getString("server_time"))) {

                        AlertDialog.Builder builder;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            builder = new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert);
                        } else {
                            builder = new AlertDialog.Builder(this);
                        }
                        builder.setTitle("Can not edit.").setCancelable(false).setMessage("Current time lies between 10:45 PM to 12:15 AM. Please try after some time.").setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                               finish();
                            }
                        }).setNegativeButton(android.R.string.no, (dialog, which) -> finish()).setIcon(android.R.drawable.ic_dialog_alert).show();
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "unable to get location please try later", Toast.LENGTH_SHORT).show();
                }
                currentTimeTv.setText(realTimeStr);

            } catch (JSONException e) {
                Toast.makeText(this, "unable to get location please try later", Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            if (pd != null && pd.isShowing()) {
                pd.dismiss();
            }
            Toast.makeText(this, "unable to get time please try later", Toast.LENGTH_SHORT).show();
        });
        queue.add(js);
        queue.getCache().clear();

    }
    @Override
    public void onConnectionSuspended(int cause) {
        Toast.makeText(this, "onConnectionSuspended..", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onConnectionFailed(ConnectionResult result) {
        Toast.makeText(this, "onConnectionFailed..", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onConnected(Bundle connectionHint) {
        Toast.makeText(this, "onConnected..", Toast.LENGTH_SHORT).show();
    }
    private void encodedMethodImg1(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split("/");
            fileName1 = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                // Encode Image to String
                encodedStr1 = Base64.encodeToString(byte_arr, 0);
                Log.d("image_check", "EncodeGal1 :" + encodedStr1);
                Log.d("TAG", "galFileName1 : " + fileName1);
            } else {
                encodedStr1 = "";
                Log.d("image_check", " null SendImageToencodedProdImg: " + encodedStr1);
            }
        } else {
            fileName1 = "";
            encodedStr1 = "";
        }
    }
   private void batteryencodedMethodImg1(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split("/");
            BatteryIVFile1 = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                // Encode Image to String
                batteryEncodedStr1 = Base64.encodeToString(byte_arr, 0);

            } else {
                batteryEncodedStr1 = "";

            }
        } else {
            BatteryIVFile1 = "";
            batteryEncodedStr1 = "";
        }
    }
    private void encodedMethodImg6(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split("/");
            fileName6 = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                // Encode Image to String
                other_encodedStr = Base64.encodeToString(byte_arr, 0);
                Log.d("image_check", "EncodeGal1 :" + other_encodedStr);
                Log.d("TAG", "galFileName1 : " + fileName6);
            } else {
                other_encodedStr = "";
                Log.d("image_check", " null SendImageToencodedProdImg: " + other_encodedStr);
            }
        } else {
            fileName6 = "";
            other_encodedStr = "";
        }
    }
    private void encodedMethodImg2(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split("/");
            fileName2 = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                // Encode Image to String
                encodedStr2 = Base64.encodeToString(byte_arr, 0);
            }
            else {
                encodedStr2 = "";
                Log.d("image_check", " null SendImageToencodedProdImg: " + encodedStr2);
            }
        } else {
            fileName2 = "";
            encodedStr2 = "";
        }
    }
    private void encodedMethodImg3(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split("/");
            fileName3 = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();

                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                encodedStr3 = Base64.encodeToString(byte_arr, 0);

            } else {
                encodedStr3 = "";
            }
        } else {
            fileName3 = "";
            encodedStr3 = "";
        }
    }
    private void encodedMethodDigi(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split("/");
            digiFileName = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();

                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                byte[] byte_arr = stream.toByteArray();

                digiEncodedStr = Base64.encodeToString(byte_arr, 0);

            } else {
                digiEncodedStr = "";

            }
        } else {
            digiFileName = "";
            digiEncodedStr = "";
        }
    }
    private void encodedMethodSerial(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split("/");
            serialFileName = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();

                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                encodedStrSerial = Base64.encodeToString(byte_arr, 0);

            } else {
                encodedStrSerial = "";

            }
        } else {
            serialFileName = "";
            encodedStrSerial = "";
        }
    }
    private void encodedMethodSign(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split("/");
            signFileName = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();

                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                encodedStrSign = Base64.encodeToString(byte_arr, 0);

            } else {
                encodedStrSign = "";
            }
        } else {
            signFileName = "";
            encodedStrSign = "";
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

                        gpsTracker.checkLocationSettings();
                        flagCanUpdateLocation = true;

                    } else {
                        Toast.makeText(getApplicationContext(), "Please turn on internet", Toast.LENGTH_LONG).show();
                    }

                } else {
                    Log.d(Constant.TAG, "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission not Granted");
                }

            }

            if (requestCode == 402) {

                ACCESS_COARSE_LOCATION = grantResults[0] == PackageManager.PERMISSION_GRANTED;
                ACCESS_FINE_LOCATION = grantResults[1] == PackageManager.PERMISSION_GRANTED;

                if (ACCESS_FINE_LOCATION && ACCESS_COARSE_LOCATION) {

                    if (NetUtils.checkConnection(getApplicationContext())) {

                        gpsTracker.checkLocationSettings();
                        flagCanUpdatePunchLocation = true;

                    }
                    else {
                        Toast.makeText(getApplicationContext(), "Please turn on internet", Toast.LENGTH_LONG).show();
                    }

                } 
                else {
                    Log.d(Constant.TAG, "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission not Granted");
                }
            }
        } 
        catch (Exception e) {
            Log.d(Constant.TAG, "Catch Exception:"+e.getMessage());
        }

    }

    @Override
    protected void onStart() {
        super.onStart();
        gpsTracker.onStart();
        try {
            registerReceiver(callDurationReceiver, filter);
        } catch (Exception e) {
            Log.d(Constant.TAG, "Catch Exception:"+e.getMessage());
        }

//        if(Constant.customerDetailsUpdated2){
//            dataSyncService.getMethod(SharedPere.Companion.getBaseUrl()+WebApi.getJobDetails +complaint_no, Constant.JOB_DETAIL_API);
//        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        gpsTracker.onPause();
        ((MyApplication) getApplication()).setNetworkListener(null);

    }

    @Override
    protected void onStop() {
        super.onStop();
        gpsTracker.onStop();
        try {
            this.unregisterReceiver(callDurationReceiver);
        } catch (Exception e) {
            Log.d(Constant.TAG, "Catch Exception:"+e.getMessage());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.checkSimValidation(this, sharedPrefs);
        isDataLoaded = false;

        if (gpsTracker != null) gpsTracker.onResume();
        MyApplication app = (MyApplication) getApplication();

        app.setNetworkListener(new MyApplication.NetworkListener() {
            @Override
            public void onNetworkAvailable() {
                runOnUiThread(() -> {
                    Log.d("NET", "Internet BACK → auto reload");

                    isDataLoaded = false; // allow reload again
                    rel_layout.setVisibility(VISIBLE);
                    binding.msgImg.setVisibility(GONE);
                    binding.msgTv.setVisibility(GONE);
                });
            }

            @Override
            public void onNetworkLost() {
                runOnUiThread(() -> {
                    Log.d("NET", "Internet LOST");
                    rel_layout.setVisibility(View.GONE);
                    binding.msgImg.setVisibility(VISIBLE);
                    binding.msgTv.setVisibility(VISIBLE);
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
    
    @Override
    public void updated(String newValue, EditCustomer type) {
        if(newValue!=null && !newValue.isEmpty()){
            if(type.equals(EditCustomer.ADDRESS)){
                binding.customerAddressTv.setText(newValue);
            }else if(type.equals(EditCustomer.NAME)){
                binding.customerNameTv.setText(newValue);
            }
        }
    }

    @Override
    public void updates() {
        finish();
    }

    @Override
    @NotNull
    public BatteryRepairEditVM getViewModel() {
        return new ViewModelProvider(this).get(BatteryRepairEditVM.class);
    }

    @Override
    @NotNull
    public ActivityBatteryRepairBinding getViewBinding() {
        return ActivityBatteryRepairBinding.inflate(getLayoutInflater());
    }

    enum CallBY {
        GET_JOB_DETAILS_CALLER, SPINNER_CALLER
    }

}