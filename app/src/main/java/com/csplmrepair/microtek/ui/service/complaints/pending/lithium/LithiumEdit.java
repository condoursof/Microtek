package com.csplmrepair.microtek.ui.service.complaints.pending.lithium;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static com.csplmrepair.microtek.ui.server.ServerNameKt.getToolbarHeading;
import com.csplmrepair.microtek.ui.service.complaints.pending.DummySerialFieldHelper;

import static com.csplmrepair.microtek.ui.server.ServerNameKt.isLithiumBuild;
import static com.csplmrepair.microtek.ui.utils.common.AppVersionControlKt.isPaymentVersion;
import static com.csplmrepair.microtek.ui.utils.validation.ValidationManagerKt.validateAmount;
import static com.csplmrepair.microtek.ui.utils.validation.ValidationManagerKt.validateUpiTransactionId;
import static org.apache.commons.lang3.ClassUtils.getPackageName;
import static java.lang.Boolean.FALSE;
import static java.lang.System.out;

import android.Manifest;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.FragmentManager;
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
import android.graphics.drawable.Drawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.media.MediaScannerConnection;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.CallLog;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.Editable;
import android.text.Html;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.style.UnderlineSpan;
import android.util.Base64;
import android.util.Log;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnLongClickListener;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewbinding.ViewBinding;

import com.airbnb.lottie.LottieAnimationView;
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
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.aabrandutils.takeimage.TakePicture;
import com.csplmrepair.microtek.data.imp.CommonRepositoryImp;
import com.csplmrepair.microtek.data.model.BankNameModel;
import com.csplmrepair.microtek.data.model.BillPartnerTypeModel;
import com.csplmrepair.microtek.data.model.BillToMobileResponse;
import com.csplmrepair.microtek.data.model.ComplaintMasterModelLithium;
import com.csplmrepair.microtek.data.model.DummySerialModel;
import com.csplmrepair.microtek.data.model.FaultyResult;
import com.csplmrepair.microtek.data.model.GstDTO;
import com.csplmrepair.microtek.data.model.GstInfoDTO;
import com.csplmrepair.microtek.data.model.InventorStockModel;
import com.csplmrepair.microtek.data.model.LithiumIssueModel;
import com.csplmrepair.microtek.data.model.PartnerDetailsModel;
import com.csplmrepair.microtek.data.model.PaymentItem;
import com.csplmrepair.microtek.data.model.PaymentStatusDetailModel;
import com.csplmrepair.microtek.data.model.ReceiveCustomerFaultyModel;
import com.csplmrepair.microtek.data.model.SaveComplaintResponse;
import com.csplmrepair.microtek.databinding.ActivityLithiumEditBinding;
import com.csplmrepair.microtek.databinding.PartQuotationViewBinding;
import com.csplmrepair.microtek.databinding.PaymentDoneViewBinding;
import com.csplmrepair.microtek.domain.usecase.PendingInvtUseCase;
import com.csplmrepair.microtek.ui.MyApplication;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.BomPartQtyModel;
import com.csplmrepair.microtek.data.model.CancelReasonModel;
import com.csplmrepair.microtek.data.model.ModelMaster;
import com.csplmrepair.microtek.data.model.PartModel;
import com.csplmrepair.microtek.data.model.PartQuotationModel;
import com.csplmrepair.microtek.data.model.PartnerTypeModel;
import com.csplmrepair.microtek.data.model.PhysicalConditionModel;
import com.csplmrepair.microtek.data.model.PnadetailsModel;
import com.csplmrepair.microtek.data.model.RepairStatusModel;
import com.csplmrepair.microtek.data.model.RequestReasonModel;
import com.csplmrepair.microtek.data.model.SerialPartModel;
import com.csplmrepair.microtek.data.model.SolutionModel;
import com.csplmrepair.microtek.data.model.Stock;
import com.csplmrepair.microtek.data.model.VocModel;
import com.csplmrepair.microtek.data.remote.paymentgatway.DoPaymentPreview;
import com.csplmrepair.microtek.databinding.ChildFaultRepairLayoutBinding;
import com.csplmrepair.microtek.ui.base.GenericViewModelFactory;
import com.csplmrepair.microtek.ui.server.ServerNameKt;
import com.csplmrepair.microtek.ui.service.complaints.pending.inverter.PendingEdit;
import com.csplmrepair.microtek.ui.service.shared.CustomerSignatureActivity;
import com.csplmrepair.microtek.ui.service.shared.batteryinspection.VisualInspectionEditSave;
import com.csplmrepair.microtek.ui.service.shared.batteryinspection.VisualInspectionView;
import com.csplmrepair.microtek.ui.service.shared.telephonicresolved.presenter.TelephonicResolved;
import com.csplmrepair.microtek.ui.utils.BarcodePortrait;
import com.csplmrepair.microtek.ui.utils.CallDurationReceiver;
import com.csplmrepair.microtek.ui.utils.ChildType;
import com.csplmrepair.microtek.ui.utils.Constant;
import com.csplmrepair.microtek.ui.utils.CryptoUtils;
import com.csplmrepair.microtek.ui.utils.CustomDialog;
import com.csplmrepair.microtek.ui.utils.DataSingleton;
import com.csplmrepair.microtek.ui.utils.DataSingletonJson;
import com.csplmrepair.microtek.ui.utils.DataSync;
import com.csplmrepair.microtek.ui.utils.DateUtil;
import com.csplmrepair.microtek.ui.utils.DialerHelper;
import com.csplmrepair.microtek.ui.utils.ImageHelper;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.NewScanActivity;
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
import com.csplmrepair.microtek.ui.utils.dopvalidation.complaint.SerialValidationActivity;
import com.csplmrepair.microtek.ui.utils.editviews.CusDetailsUpdated;
import com.csplmrepair.microtek.ui.utils.editviews.EditAlert;
import com.csplmrepair.microtek.ui.utils.editviews.EditCustomer;
import com.csplmrepair.microtek.ui.utils.editviews.CusDetailsFromMobileAlert;
import com.csplmrepair.microtek.ui.utils.location_module.StalkerCallback;
import com.csplmrepair.microtek.ui.utils.service.GPSTracker;
import com.csplmrepair.microtek.ui.utils.validation.ValidationManagerKt;
import com.csplmrepair.microtek.ui.utils.validation.ValidationResult;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.squareup.picasso.MemoryPolicy;
import com.squareup.picasso.Picasso;
import com.toptoche.searchablespinnerlibrary.SearchableSpinner;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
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
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

public class LithiumEdit extends BaseActivity<ActivityLithiumEditBinding, LithiumEditViewModel> implements StalkerCallback,
        OnClickListener,
        EditAlert.EditListener,
        CusDetailsFromMobileAlert.CustomerRegUpdateListener,
        GPSTracker.GPSTrackerListener,
        CustomDialog.CustomDialogListener,
        NewSyncCallback,
        OnLongClickListener
{

    private  boolean  oldSerialScanned = true;
    private final CallDurationReceiver callDurationReceiver = new CallDurationReceiver();
    private IntentFilter filter;
    public ImageView p_consume_sNSRCIV, p_consume_img_serial_GL, p_consume_serialNClickIV, old_serail_serialNClickIV, old_serail_img_serial_GL, old_serail_sNSRCIV;
    public static boolean p_ConsumeImage = false, clickImage = false, oldSerailQrcode = false, clickImage1 = false;
    public JSONArray partConsumeImage = new JSONArray();
    public JSONArray oldSerailImage = new JSONArray();
    public static EditText partcodename_fault, partcodename, partcodename_pna, oldSerialInput;
    private final int TIME_INTERVAL = 30000;
    public String name, job_no, phone, job1, address, serialno, scmCode,scmCode2,scmCode3, unHappyCode,  war_st_st;
    public int RESULT_CODE = -1;
    protected float partAmt;
    public ArrayList<SolutionModel> solList;
    private final ArrayList<GstDTO.AddressList> gstAddressList = new ArrayList<>();
    public static String callDuration, call_jobno;
    public static int callsave = 0;
    ArrayList<String> reasonList, warrantyReasonList;
    ArrayList<CancelReasonModel>  cancelList;
    ArrayList<String> batteryBrandList;
    public ArrayList<VocModel> pro_LIst;
    ArrayList<Stock> alterPart_List;
    ArrayAdapter<String> reasonAd;
    ArrayAdapter<String> cancelAdapter;
    ArrayList<PnadetailsModel> pnadetailsModelArrayList;
    private boolean isChargerInstalled;
    ArrayAdapter<String> batteryBrandAdapter;



    TextView txtname, sr_validate_status,text_reason_rej,text_datatime_rej, txtcontact, srNo, prDtl, address_txt, model,product, warr_st, faultyReturnPriceAmt;
    EditText complainRemarks, cr_book_no, cr_no, received_amount, transaction_id;
    String modelid = "";
    String products_id, as, GST_No = "";
    ImageView btnClosePopup,invoiceImageView,productImageView;
    Button SAVE, sendPayLinkBtn, preview_btn;
    private static CountDownTimer countDownTimer;
    TextView tv_timer;
    LinearLayout pending_edit,warrantyEndDateLayout,rejection_lay,ltyProductInvoiceImages, oldSerialLinLay, cancelpendingReasonLty, warranty_void_layout, warranty_void_reason_layout, paylay, cancelReasonLay, returnAmtLay, receiveable_amt_layout, serviceChargeLay;
    Spinner reason_sp, warranty_void_Spinner, warranty_void_reason_Spinner, cancel_reason;
    String flagFaulty = "";
    ImageView captureImage, captureImage1, captureImage2;
    Bitmap bp = null;
    Bitmap bp1 = null;
    Bitmap bp2 = null;
    Bitmap bp6 = null;
    double lat, lon;
    double punchLat, punchLon;
    File file, file1, file2, file3, file4, fileSignature, fileDigi, p_consume_file, old_serial_file;
    Display display;

    Spinner part2, part3, part4, part5;
    AutoCompleteTextView part1;
    EditText srno1, srno2, srno3, srno4, srno5, qt1, qt2, qt3, qt4, qt5;

    TextView jobLocation;
    Button bt_get_location;
    String jobLocationString = "", jobLocationStringPunch = "";
    String realTimeStr = "", realTimePunchDate = "", realTimePunchTime = "";
    String[] permsLocation = {"android.permission.ACCESS_COARSE_LOCATION", "android.permission.ACCESS_FINE_LOCATION"};
    int permsRequestCodeLocation = 401;
    int permsRequestCodeLocationPunch = 402;
    File folder;
    String PATH;
    private final String CHARGER_INSTALLED_CALLER = "ChargerInstalledDate";
    private boolean ChargerInstalledFlag=false;
    Uri picUri1, picUri2, picUri3, picUri4, picUriDigi, p_consume_uri, picUriOther, old_serial_uri;
    String ImagePath1, ImagePath2, ImagePath3, ImagePath4, ImagePath5, ImagePath6, DigImgPath, p_consume_imagePath, old_serail_imagePath;
    AlertDialog alert;
    GPSTracker gpsTracker;
    ImageView captureSignatureImageView, signatureImageView;
    TextView dopTextView,txt_warranty_end_date;
    RequestQueue requestQueue;
    String model_id = "";
    String dop = "", warranty_ed_date = "";
    LinearLayout signatureLayout;
    LinearLayout chargesMainLayout, partChargesLayout, serviceChargesLayout, totalLayout;
    TextView partChargeTextView, totalTextView;
    EditText serviceChargeEditText;
    ImageView imageView_GL1, imageView_GL2, imageView_GL3, imageView_serial_GL, imageView_signature_GL ;
    String warranty;
    SharedPrefs sharedPrefs;
    ProgressDialogHandler pdm;

    String mSerialno;
    boolean flagCanUpdate = false;

    boolean flagCanUpdateLocation = false;
    boolean flagCanUpdatePunchLocation = false;
    boolean ACCESS_COARSE_LOCATION;
    boolean ACCESS_FINE_LOCATION;
    boolean flagSerialNumberImageMandatory = true;
    double mPartCharges;
    ProgressDialog pDialog;
    DataSync dataSyncService;

    LinearLayout container_layout;

    ComplaintMasterModelLithium complaintMasterModel;

    TextView partCost;
    androidx.appcompat.app.AlertDialog partD;
    //Spinner proObserSpinner, solGivSpinner, partSpinner;
    boolean proObserValue, solGivenValue;
    //EditText oldSerialInput;
    double service = 0;
    ContentValues mContentValues;
    String service_charge = "0.00", oldService_charge = "", repeatcount = "",punchTime ="";

    private DatePicker datePicker;
    private TextView residenceNumber;
    private int mYear, mMonth, mDay;
    private String residence_number;

    private String serial_no_image = "";

    private Calendar calendar;
    private EditText editSCMcode, editSCMcodePartialClosed;

    Spinner repairStatusSpinner;
    List<RepairStatusModel> repairStatusList;
    String repairStatusId;
    ImageButton addFaultButton, removeFaultButton;
    LinearLayout child_layout_fault;
    String voc_detail = "", voc_code = "", voc_id = "", solutionCode = "";
    String partCode = "", partPrice = "", serialSpinnerSelectedValue = "", oldSerial = "", qtyFault = "";
    String selectedSerial = "";
    Spinner serialSpinner, pcb_repairSpinner;
    LinearLayout parentFaultLayout;
    ArrayAdapter<String> chargerInstalledAdapter;
    List<String> fullList = Arrays.asList("Please Select", "Yes", "No", "Frm INV");
    List<String> filteredListYes = Arrays.asList("Please Select", "Yes", "No");
    LinearLayout addRemoveFaultLayout;
    String serialize = "";
    ArrayList<SerialPartModel> partSerailList;
    JSONObject jsonObjectWIP, jsonObjectPNA, jsonObjectEP, totalPartObject;
    double totalEpPartAmt = 0, serviceChargee = 0, serviceTax = 0;
    LinearLayout child_layout_part, child_layout_pna, pnaView_layout, header_pnaView, pnaLayoutshow;
    Button part_show;
    int partShow = 0;
    ImageButton addPartButton, removePartButton, addPnaButton, removePnaButton;
    LinearLayout pnaPartLayoutContainer;
    LinearLayout pnaUsedLayout;
    EditText price_ep, qty_ep;
    SearchableSpinner partSpinner_ep;
    String part_detail = "", part_code = "";
    String partEpPrice = "", partEpQty = "";
    TextView ep_partChargeTextView, ep_taxtAmtTextView, ep_serviceChargeEditText, ep_serviceTaxEditText, ep_totalTextView, totalPartTextView;
    double total, totalService, totalPart;
    ImageView digiPayCap;
    boolean openRepair;
    LinearLayout layout_root6, layout_saveImg;
    Boolean digiImgFlag = false, epNoDataFlag = false;
    TextView taxtAmtTextView, serviceTaxEditText;
    Spinner requestForSpinner;
    LinearLayout reqeustForLinLay;
    String requestReasonSelectedId = "";
    LinearLayout closeReasonLinLay, batteryLinLay, battery_otherLay;
    EditText editother_battery;
    Spinner closeReasonSpinner, battery_makeSpinner;
    String closeReasonSelectedId = "";
    TextView partCodeEp, totalPartAmt, serviceChargeTotal, alltotalPartAmt, totalServiceView;
    double totalServiceCharge = 0;
    double saveUnique = 0;
    String fileName1 = "", fileName2 = "", fileName3 = "", serialFileName = "", signFileName = "", digiFileName = "", pconsume_fileName, fileName6 = "", old_serailFilname = "";
    String encodedStr1 = "", encodedStr2 = "", encodedStr3 = "", encodedStrSerial = "", encodedStrSign = "", digiEncodedStr = "", pconsume_encodedStr = "", other_encodedStr = "", oldSerail_encodedStr = "";
    ArrayList<ModelMaster> mModelMasterArrList = new ArrayList<>();
    ArrayList<RequestReasonModel> mCloseReasonList = new ArrayList<>();
    ArrayList<RequestReasonModel> mRequestForReasonList = new ArrayList<>();
    public ArrayList<Stock> stockList1 = new ArrayList<>();
    public ArrayList<PartModel> partModelArrayList = new ArrayList<>();
    public ArrayList<String> YNList = new ArrayList<>();
    LinearLayout scmLay, topMainLayout;
    RadioGroup radioGroup;

    ImageView tansaction_image_GL,tansaction_image,cheque_image,cheque_image_GL,tansaction_image_view,cheque_image_view;


    TextView serviceChargeEdt;
    String checkPaymentRadioBtn = "";
    public ArrayList<String> partConsumedList = new ArrayList<>();
    private TextView realTime;
    private Button edit;
    private  Spinner complaint_attent_Spinner;
    private TextView product_id;

    private ImageView serialNumberClickIV, serialNumberSRCIV;
    public static Bitmap serialimg = null, singImg = null, img_as1 = null, img_as2 = null, img_as3 = null, img_other = null;
    private TextView dopApproveTxtView;
    private ProgressDialog pd;
    private TextView refreshWarrantyStatusForDop,text_approveby,sr_approval_time;
    private Button sendSms, sendSmsPartialCloed;
    private PopupWindow pwindo;
    private LinearLayout punch_in_layout, punchInLayout,lytApprovalDataTime;
    Button reject, punchIn;
    String call_processing_charges = "", processing_partcode = "";
    private final OnClickListener cancel_button_click_listener = new OnClickListener() {
        public void onClick(View v) {
            pwindo.dismiss();
        }
    };
    private boolean canGetLocation = true,calldone=false;
    private LinearLayout bottomMainLayout;
    EditText locOnPcbTxt;
    LinearLayout locationOnPCBLin, amcCollectedLay,tabStrip;
    Spinner amcCollectedSpinner;
    private String VERSION_NAME ="";
    private String otp= "";
    private ArrayList<String> attenPointList = new ArrayList<>();
    private ArrayAdapter<String> attenPointAdapter;
    private ActivityResultLauncher<String> galleryLauncher;
    private ArrayList<PaymentItem> paymentDonePartList = new ArrayList<>();

    public boolean countFrequencies(ArrayList<String> list, String partCode, Integer avlQty) {
        // hashmap to store the frequency of element
        Map<String, Integer> hm = new HashMap<>();
        for (String i : list) {
            Integer j = hm.get(i);
            hm.put(i, (j == null) ? 1 : j + 1);
        }
        // displaying the occurrence of elements in the arraylist
        for (Map.Entry<String, Integer> val : hm.entrySet()) {
            out.println("Element " + val.getKey() + " " + "occurs" + ": " + val.getValue() + " times");
        }
        Integer consumedQty = hm.get(partCode);
        if (consumedQty > avlQty) {
            return true;
        }
        return false;
    }

    Spinner electricFailureInHrsSpinner;
    private LithiumEditViewModel viewModel;
    private ActivityLithiumEditBinding binding;

    private boolean isOtherMakeSolutionGiven = false;
    private boolean isFoundOkSolutionGiven = false;

    private boolean isDataLoaded = false;
    ArrayList<String> lithiumList = new ArrayList<>();
    ArrayList<String> motorCapList = new ArrayList<>();
    ArrayList<String> controlCapList = new ArrayList<>();
    ArrayList<String> chargerCapList = new ArrayList<>();
    ArrayList<String> ledList = new ArrayList<>();
    ArrayList<String> cabinetList = new ArrayList<>();
    ArrayList<String> bezelList = new ArrayList<>();
    ArrayList<String> terminalList = new ArrayList<>();
    ArrayList<String> offSwitchList = new ArrayList<>();
    ArrayList<String> displaylList = new ArrayList<>();
    ArrayList<String> mcbList = new ArrayList<>();
    ArrayList<String> connectionESSList = new ArrayList<>();
    ArrayList<String> connectionERList = new ArrayList<>();
    ArrayList<String> communciationList = new ArrayList<>();
    ArrayList<String> productSerialList = new ArrayList<>();
    ArrayList<String> warningList = new ArrayList<>();

    ArrayList<String> waterlevelList = new ArrayList<>();
    ArrayList<String> topLidList = new ArrayList<>();
    ArrayList<String> pendingContainerList = new ArrayList<>();
    ArrayList<String> pendingTerminalList = new ArrayList<>();
    ArrayList<String> tempSensorList = new ArrayList<>();
    ArrayList<String> cellSensorList = new ArrayList<>();
    ArrayList<String> cellWelding = new ArrayList<>();
    ArrayList<String> chargerRemovedList = new ArrayList<>();
    ArrayList<String> METInstalledList = new ArrayList<>();
    ArrayList<String> METESSERList = new ArrayList<>();

    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    @SuppressLint("NewApi")
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = getBind();


        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        setStatusAndNavigation(getBind().main);

        View rootView = findViewById(android.R.id.content);

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            int imeHeight = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;

            v.setPadding(
                    0,
                    0,
                    0,
                    imeHeight
            );

            return insets;
        });
        SharedPere.Companion.getInstance(this);
        try {
            VERSION_NAME = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            Log.d("TAGGGGGG","Catch Exception: "+e.getMessage());
        }

        initView();
        initComponent();
        initLauncher();
        initListener();
        initItemSelected();
        initObserver();
        initApiRequest();

    }

    private String BASE_URL ="";

    private void initApiRequest() {

        dataSyncService.getMethod(BASE_URL+WebApi.getJobDetailsNew + job1, 0);
        dataSyncService.getMethod(BASE_URL+WebApi.getRepairStatus + "repair", 16);

        dataSyncService.getMethod(BASE_URL+WebApi.GET_CLOSE_REASON + "type=Pending",8);
        dataSyncService.getMethod(BASE_URL+WebApi.GET_CLOSE_REASON, 2);
        dataSyncService.getMethod(BASE_URL+WebApi.GET_REQUEST_REASON, 1);
        dataSyncService.getMethod(BASE_URL+WebApi.GET_CANCEL_REASON + Constant.EMPTY, 5);

        dataSyncService.getMethod(BASE_URL+WebApi.ELECTRIC_FAIL, 20);
        dataSyncService.getMethod(BASE_URL+WebApi.battery_brand, 21);


        viewModel.getEngWiseInventoryStock(sharedPrefs.getEngId());
        viewModel.getEngStock(sharedPrefs.getEngId());

        getAttendanceStatus();

    }

    private void initView() {

        edit = findViewById(R.id.alert);
        complaint_attent_Spinner = findViewById(R.id.complaint_attent_Spinner);
        punch_in_layout = findViewById(R.id.punch_in_layout);
        text_approveby = findViewById(R.id.text_approveby);
        sr_approval_time = findViewById(R.id.sr_approval_time);
        punchInLayout = findViewById(R.id.punchInLayout);
        lytApprovalDataTime = findViewById(R.id.lytApprovalDataTime);
        punchIn = findViewById(R.id.punchIn);
        reject = findViewById(R.id.reject);
        product_id = findViewById(R.id.product_id);
        txtname = findViewById(R.id.NAME1);
        sr_validate_status = findViewById(R.id.sr_validate_status);
        rejection_lay = findViewById(R.id.rejection_lay);
        ltyProductInvoiceImages = findViewById(R.id.ltyProductInvoiceImages);
        text_reason_rej = findViewById(R.id.text_reason_rej);
        text_datatime_rej = findViewById(R.id.text_datatime_rej);
        txtcontact = findViewById(R.id.PHONE1);
        address_txt = findViewById(R.id.address1);
        srNo = findViewById(R.id.srNo);
        prDtl = findViewById(R.id.PrDetl);
        model = findViewById(R.id.model);
        product = findViewById(R.id.product);
        warr_st = findViewById(R.id.war_st);
        warranty_void_layout = findViewById(R.id.warranty_void_layout);
        warranty_void_Spinner = findViewById(R.id.warranty_void_Spinner);
        serviceChargeEdt = findViewById(R.id.serviceChargeEdt);
        electricFailureInHrsSpinner = findViewById(R.id.electricFailureInHrsSpinner);
        warranty_void_reason_layout = findViewById(R.id.warranty_void_reason_layout);
        warranty_void_reason_Spinner = findViewById(R.id.warranty_void_reason_Spinner);
        residenceNumber = findViewById(R.id.residenceNumber);

        dopApproveTxtView = findViewById(R.id.dopApproveTxtView);
        refreshWarrantyStatusForDop = findViewById(R.id.refreshWarrantyStatusForDop);
        signatureLayout = findViewById(R.id.signatureLayout);
        bottomMainLayout = findViewById(R.id.bottomMainLayout);
        bottomMainLayout.setVisibility(VISIBLE);
        chargesMainLayout = findViewById(R.id.chargesMainLayout);
        partChargesLayout = findViewById(R.id.partChargesLayout);
        serviceChargesLayout = findViewById(R.id.serviceChargesLayout);
        ep_serviceChargeEditText = findViewById(R.id.serviceChargeEditText);
        ep_serviceTaxEditText = findViewById(R.id.serviceTaxEditText);
        totalServiceView = findViewById(R.id.totalServiceView);
        totalPartTextView = findViewById(R.id.totalPartTextView);
        totalLayout = findViewById(R.id.totalLayout);
        imageView_GL1 = findViewById(R.id.imageView_GL1);
        imageView_GL2 = findViewById(R.id.imageView_GL2);
        imageView_GL3 = findViewById(R.id.imageView_GL3);
        imageView_serial_GL = findViewById(R.id.imageView_serial_GL);
        imageView_signature_GL = findViewById(R.id.imageView_signature_GL);

        scmLay = findViewById(R.id.scmLay);
        topMainLayout = findViewById(R.id.topMainLayout);
        partChargeTextView = findViewById(R.id.partChargeTextView);
        taxtAmtTextView = findViewById(R.id.taxtAmtTextView);
        serviceTaxEditText = findViewById(R.id.serviceTaxEditText);
        serviceChargeEditText = findViewById(R.id.serviceChargeEditText);
        captureSignatureImageView = findViewById(R.id.captureSignatureImageView);
        signatureImageView = findViewById(R.id.signatureImageView);
        dopTextView = findViewById(R.id.dopTextView);
        txt_warranty_end_date = findViewById(R.id.txt_warranty_end_date);
        complainRemarks = findViewById(R.id.complainRemarks);
        warrantyEndDateLayout = findViewById(R.id.warrantyEndDateLayout);
        pending_edit = findViewById(R.id.pending_edit);

        realTime = findViewById(R.id.real_time);
        serialNumberClickIV = findViewById(R.id.serialNumberClickIV);
        serialNumberSRCIV = findViewById(R.id.serialNumberSRCIV);
        jobLocation = findViewById(R.id.location_job);
        sendSms = findViewById(R.id.sendSms);
        sendSmsPartialCloed = findViewById(R.id.sendSmsPartialClosed);
        sendSmsPartialCloed.setOnClickListener(v -> callSendSms());
        sendSms.setOnClickListener(v -> callSendSms());
        locationOnPCBLin = findViewById(R.id.locationOnPCBLin);
        amcCollectedSpinner = findViewById(R.id.amcCollectedSpinner);
        amcCollectedLay = findViewById(R.id.amcCollectedLay);
        locOnPcbTxt = findViewById(R.id.locOnPcbTxt);
        bt_get_location = findViewById(R.id.bt_get_location);
        editSCMcode = findViewById(R.id.editSCMcode);
        reason_sp = findViewById(R.id.reason);
        cancelpendingReasonLty = findViewById(R.id.reasonLay);
        cancel_reason = findViewById(R.id.cancel_reason);
        cancelReasonLay = findViewById(R.id.cancelReasonLay);
        paylay = findViewById(R.id.paylay);
        sendPayLinkBtn = findViewById(R.id.sendPayLinkBtn);

        tv_timer = findViewById(R.id.tv_timer);
        invoiceImageView = findViewById(R.id.invoiceImageView);
        productImageView = findViewById(R.id.productImageView);
        cr_book_no = findViewById(R.id.cr_book_no);
        cr_no = findViewById(R.id.cr_no);
        radioGroup = findViewById(R.id.radioGroup);

        tansaction_image = findViewById(R.id.tansaction_image);
        tansaction_image_GL = findViewById(R.id.tansaction_image_GL);
        tansaction_image_view = findViewById(R.id.tansaction_image_view);

        cheque_image = findViewById(R.id.cheque_image);
        cheque_image_GL = findViewById(R.id.cheque_image_GL);
        cheque_image_view = findViewById(R.id.cheque_image_view);

        received_amount = findViewById(R.id.received_amount);
        transaction_id = findViewById(R.id.transaction_id);

        SAVE = findViewById(R.id.imageView3);
        preview_btn = findViewById(R.id.preview_btn);
        captureImage = findViewById(R.id.imageView2);
        captureImage1 = findViewById(R.id.imageView4);
        captureImage2 = findViewById(R.id.imageView6);
        addFaultButton = findViewById(R.id.addFaultButton);
        removeFaultButton = findViewById(R.id.removeFaultButton);
        child_layout_fault = findViewById(R.id.child_layout_fault);
        repairStatusSpinner = findViewById(R.id.repairStatusSpinner);
        parentFaultLayout = findViewById(R.id.parentFaultLayout);
        addRemoveFaultLayout = findViewById(R.id.addRemoveFaultLayout);
        pnaPartLayoutContainer = findViewById(R.id.partUsedLayout);
        pnaUsedLayout = findViewById(R.id.pnaUsedLayout);
        child_layout_part = findViewById(R.id.child_layout_part);
        child_layout_pna = findViewById(R.id.child_layout_pna);
        pnaView_layout = findViewById(R.id.pnaView_layout);
        pnaLayoutshow = findViewById(R.id.pnaLayoutshow);
        header_pnaView = findViewById(R.id.header_pnaView);
        part_show = findViewById(R.id.part_show);
        removePartButton = findViewById(R.id.removePartButton);
        addPartButton = findViewById(R.id.addPartButton);
        addPnaButton = findViewById(R.id.addPnaButton);
        removePnaButton = findViewById(R.id.removePnaButton);
        reqeustForLinLay = findViewById(R.id.reqeustForLinLay);
        requestForSpinner = findViewById(R.id.requestForSpinner);
        closeReasonLinLay = findViewById(R.id.closeReasonLinLay);
        closeReasonSpinner = findViewById(R.id.closeReasonSpinner);
        faultyReturnPriceAmt = findViewById(R.id.faultyReturnPriceAmt);
        returnAmtLay = findViewById(R.id.returnAmtLay);

        receiveable_amt_layout = findViewById(R.id.receiveable_amt_layout);
        serviceChargeLay = findViewById(R.id.serviceChargeLay);

        battery_otherLay = findViewById(R.id.battery_otherLay);
        batteryLinLay = findViewById(R.id.batteryLinLay);
        battery_makeSpinner = findViewById(R.id.battery_makeSpinner);
        editother_battery = findViewById(R.id.editother_battery);
        tabStrip = (LinearLayout) binding.tabLayout.getChildAt(0);

    }

    private void punchIn(){

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Alert Message");
        builder.setMessage("You haven’t punched in yet. Please punch in before proceeding.");


        builder.setNegativeButton("Close", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (openRepair){
                    finish();
                }else{
                    dialog.dismiss();
                }

            }
        });




        builder.setPositiveButton("Tap to Punch In", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                punchButtonAction();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.setCancelable(false);
        dialog.show();
    }

    private void showPaymentGatewayBtn(boolean b){

        if(ispaymentStatusSuccessful){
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

    private void updateTotalAmt(String value){

        if(ispaymentStatusSuccessful){
            binding.totalAmtText.setText(totalAmtOnPayment);
            binding.receivedAmount.setText(totalAmtOnPayment);
        }
        else{
            try {
                if (value != null && !value.trim().isEmpty()) {
                    double amt = Utils.roundTo2Decimal(Double.parseDouble(value));
                    // Always show 2 decimal places
                    String formatted = String.format("%.2f", amt);

                    binding.totalAmtText.setText(formatted);
                    binding.receivedAmount.setText(formatted);
                }

            } catch (NumberFormatException e) {
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }

    }

    private void initItemSelected() {

        binding.lithiumSpinnner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if(position!=0){
                    lithumProcessSelection(binding.lithiumSpinnner.getSelectedItem().toString());
                }else {
                    binding.lyLithiumDetails.getRoot().setVisibility(GONE);
                    binding.ltyVisualInsp.getRoot().setVisibility(GONE);
                    binding.ltyVisualInsp.ltyVisualESSSpinner.setVisibility(GONE);
                    binding.ltyVisualInsp.ltyVisualLeadSpinner.setVisibility(GONE);
                    binding.ltyVisualInsp.spinnerWaterlevel.setSelection(0);
                    binding.ltyVisualInsp.spinnerTopLidPending.setSelection(0);
                    binding.ltyVisualInsp.spinnerContainer.setSelection(0);
                    binding.ltyVisualInsp.spinnerPendingTerminal.setSelection(0);
                    binding.lyPhysicalCond.setVisibility(VISIBLE);
                    binding.phyconditionLithium.getRoot().setVisibility(GONE);
                    binding.phyconditionLithium.spinnerBezel.setSelection(0);
                    binding.phyconditionLithium.spinnerTerminals.setSelection(0);
                    binding.phyconditionLithium.spinnerOnoffSwitch.setSelection(0);
                    binding.phyconditionLithium.spinnerDisplay.setSelection(0);
                    binding.phyconditionLithium.spinnerMCB.setSelection(0);
                    binding.phyconditionLithium.spinnerCommunication.setSelection(0);
                    binding.phyconditionLithium.spinnerConnectors.setSelection(0);
                    binding.phyconditionLithium.spinnerCabinet.setSelection(0);
                    binding.phyconditionLithium.spinnerProductSerial.setSelection(0);
                    binding.ltyVisualInsp.spinnerInternalCondition.setSelection(0);
                    binding.ltyVisualInsp.spinnerCellCondition.setSelection(0);
                    binding.ltyVisualInsp.spinnerConditionBMS.setSelection(0);
                    binding.ltyChargerMet.ltyMETESSInstalled.setVisibility(GONE);
                    binding.ltyChargerMet.getRoot().setVisibility(GONE);
                    binding.lyLithiumDetails.motorMakeTv.setText("");
                  //  binding.lyLithiumDetails.motorCapaTv.setText("");


                    binding.lyLithiumDetails.controllerMakeTv.setText("");
                   // binding.lyLithiumDetails.contCapacityTv.setText("");
                    binding.lyLithiumDetails.chargerMakeTv.setText("");
                    //binding.lyLithiumDetails.chargerCapaTv.setText("");
                    binding.lyLithiumDetails.oemNameTv.setText("");
                    binding.lyLithiumDetails.oemCodeTv.setText("");
                    binding.lyLithiumDetails.serviceNameTv.setText("");
                    binding.lyLithiumDetails.serviceCodeTv.setText("");
                    binding.lyLithiumDetails.serviceCityTv.setText("");

                    binding.lyLithiumDetails.motorCapaTv.setSelection(0);
                    binding.lyLithiumDetails.chargerCapaTv.setSelection(0);
                    binding.lyLithiumDetails.contCapacityTv.setSelection(0);

                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}

        });

        setChargerInstalledAdapter(fullList);
        chargerRemovedList.add(0, "Please Select");
        chargerRemovedList.add("Yes");
        chargerRemovedList.add("No");

        ArrayAdapter<String> chargerRemovedAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, chargerRemovedList);
        chargerRemovedAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.ltyChargerMet.spinnerChargerRemoved.setAdapter(chargerRemovedAdapter);

        cellWelding.add(0, "Please Select");
        cellWelding.add("Okay");
        cellWelding.add("Disconnect");

        ArrayAdapter<String> cellWeldingAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, cellWelding);
        cellWeldingAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
       // binding.ltyChargerMet.spinnerCellWelding.setAdapter(cellWeldingAdapter);
          binding.spinnerCellWelding.setAdapter(cellWeldingAdapter);


        cellSensorList.add(0, "Please Select");
        cellSensorList.add("Okay");
        cellSensorList.add("Loose");
        cellSensorList.add("Damaged");

        ArrayAdapter<String> cellSensorAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, cellSensorList);
        cellSensorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
       // binding.ltyChargerMet.spinnerVoltageSensor.setAdapter(cellSensorAdapter);
        binding.spinnerVoltageSensor.setAdapter(cellSensorAdapter);

        tempSensorList.add(0, "Please Select");
        tempSensorList.add("Okay");
        tempSensorList.add("Loose");
        tempSensorList.add("Damaged");
        tempSensorList.add("Faulty");

        ArrayAdapter<String> tempSensorAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, tempSensorList);
        tempSensorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
       // binding.ltyChargerMet.spinnerTempSensor.setAdapter(tempSensorAdapter);
        binding.spinnerTempSensor.setAdapter(tempSensorAdapter);

        binding.ltyChargerMet.spinnerMETESSInstalled.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                metValidation(CallBY.SPINNER_CALLER);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });


        lithiumList.add(0, "Please Select");
        lithiumList.add("Lead Acid");
        lithiumList.add("Lithium ESS");
        lithiumList.add("Lithium ER");

        ArrayAdapter<String> lithiumAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, lithiumList);
        lithiumAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.lithiumSpinnner.setAdapter(lithiumAdaptor);

        motorCapList.add(0, "Please Select");
        motorCapList.add("48V/900W");
        motorCapList.add("48V/1000W");
        motorCapList.add("48V/1100W");
        motorCapList.add("48V/1200W");
        motorCapList.add("48V/1250W");
        motorCapList.add("48V/1500W");
        motorCapList.add("48V/1600W");
        motorCapList.add("48V/1800W");
        motorCapList.add("48V/2000W");

        ArrayAdapter<String> motorCpAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, motorCapList);
        motorCpAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.lyLithiumDetails.motorCapaTv.setAdapter(motorCpAdaptor);

        ////////////////////////////////////////////////////////////////////////
        chargerCapList.add(0, "Please Select");
        chargerCapList.add("48V/10A");
        chargerCapList.add("48V/15A");
        chargerCapList.add("48V/18A");
        chargerCapList.add("48V/20A");
        chargerCapList.add("48V/22A");
        chargerCapList.add("48V/25A");
        chargerCapList.add("48V/30A");


        ArrayAdapter<String> chargerCpAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, chargerCapList);
        chargerCpAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.lyLithiumDetails.chargerCapaTv.setAdapter(chargerCpAdaptor);



      ////////////////////////////////////////////////////////////////////////////////////////

        controlCapList.add(0, "Please Select");
        controlCapList.add("48V/30A");
        controlCapList.add("48V/40A");
        controlCapList.add("48V/50A");
        controlCapList.add("48V/55A");
        controlCapList.add("48V/60A");
        controlCapList.add("48V/70A");
        controlCapList.add("48V/80A");
        controlCapList.add("48V/100A");
        controlCapList.add("48V/120A");


        ArrayAdapter<String> controlCpAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, controlCapList);
        controlCpAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.lyLithiumDetails.contCapacityTv.setAdapter(controlCpAdaptor);

      ////////////////////////////////////////////////////////////////////////////////////////

        ledList.add(0, "Please Select");
        ledList.add("Error(Red)");
        ledList.add("Running(Green)");

        ArrayAdapter<String> ledAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, ledList);
        ledAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.ltyVisualInsp.spinnerLedIndicator.setAdapter(ledAdaptor);

        cabinetList.add(0, "Please Select");
        cabinetList.add("Okay");
        cabinetList.add("Damage");
        cabinetList.add("Tempered");
        cabinetList.add("Scratches");
        cabinetList.add("Handle Insert Damaged");

        ArrayAdapter<String> cabinetAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, cabinetList);
        cabinetAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.phyconditionLithium.spinnerCabinet.setAdapter(cabinetAdaptor);

        bezelList.add(0, "Please Select");
        bezelList.add("Okay");
        bezelList.add("Damage");
        bezelList.add("Scratches");

        ArrayAdapter<String> bezelAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, bezelList);
        bezelAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.phyconditionLithium.spinnerBezel.setAdapter(bezelAdaptor);

        terminalList.add(0, "Please Select");
        terminalList.add("Okay");
        terminalList.add("Damage");
        terminalList.add("Burnt");
        terminalList.add("Loose");

        ArrayAdapter<String> terminalAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, terminalList);
        terminalAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.phyconditionLithium.spinnerTerminals.setAdapter(terminalAdaptor);

        offSwitchList.add(0, "Please Select");
        offSwitchList.add("Okay");
        offSwitchList.add("Damaged");

        ArrayAdapter<String> offSwitchAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, offSwitchList);
        offSwitchAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.phyconditionLithium.spinnerOnoffSwitch.setAdapter(offSwitchAdaptor);

        displaylList.add(0, "Please Select");
        displaylList.add("Okay");
        displaylList.add("Damaged");

        ArrayAdapter<String> displayAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, displaylList);
        displayAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.phyconditionLithium.spinnerDisplay.setAdapter(displayAdaptor);

        mcbList.add(0, "Please Select");
        mcbList.add("Okay");
        mcbList.add("Dolly Free");
        mcbList.add("Damaged");

        ArrayAdapter<String> mcbAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, mcbList);
        mcbAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.phyconditionLithium.spinnerMCB.setAdapter(mcbAdaptor);

        communciationList.add(0, "Please Select");
        communciationList.add("Okay");
        communciationList.add("Damaged");
        communciationList.add("Missing");

        ArrayAdapter<String> communciationAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, communciationList);
        communciationAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.phyconditionLithium.spinnerCommunication.setAdapter(communciationAdaptor);

        productSerialList.add(0, "Please Select");
        productSerialList.add("Okay");
        productSerialList.add("Serial No QR Code Tempered");
        productSerialList.add("Serial No QR Code Missing");
        productSerialList.add("Engraved S NO Does Not Match With QR Code");
        productSerialList.add("Engraved S NO Tempered");

        ArrayAdapter<String> productSerialAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, productSerialList);
        productSerialAdaptor.setDropDownViewResource(R.layout.spinnertext1);
        binding.phyconditionLithium.spinnerProductSerial.setAdapter(productSerialAdaptor);

        warningList.add(0, "Please Select");
        warningList.add("Y(Error)");
        warningList.add("N(Okay)");

        ArrayAdapter<String> warningAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, warningList);
        warningAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.ltyVisualInsp.spinnerWarning.setAdapter(warningAdaptor);

        waterlevelList.add(0, "Please Select");
        waterlevelList.add("Okay");
        waterlevelList.add("Dry");
        waterlevelList.add("Low");

        ArrayAdapter<String> waterlevelAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, waterlevelList);
        waterlevelAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.ltyVisualInsp.spinnerWaterlevel.setAdapter(waterlevelAdaptor);

        topLidList.add(0, "Please Select");
        topLidList.add("Okay");
        topLidList.add("Physical Damaged");
        topLidList.add("Melted");
        topLidList.add("Burst");

        ArrayAdapter<String> topLidAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, topLidList);
        topLidAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.ltyVisualInsp.spinnerTopLidPending.setAdapter(topLidAdaptor);

        pendingContainerList.add(0, "Please Select");
        pendingContainerList.add("Okay");
        pendingContainerList.add("Physical Damaged");
        pendingContainerList.add("Melted");
        pendingContainerList.add("Burst");

        ArrayAdapter<String> pendingContainerAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, pendingContainerList);
        pendingContainerAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.ltyVisualInsp.spinnerContainer.setAdapter(pendingContainerAdaptor);


        pendingTerminalList = new ArrayList<>();
        pendingTerminalList.add(0, "Please Select");
        pendingTerminalList.add("Okay");
        pendingTerminalList.add("Physical Damaged");
        pendingTerminalList.add("Melted");

        ArrayAdapter<String> pendingTerminalAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, pendingTerminalList);
        pendingTerminalAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.ltyVisualInsp.spinnerPendingTerminal.setAdapter(pendingTerminalAdaptor);

        binding.ltyChargerMet.spinnerChargerInstalled.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                String  selection = (String) parent.getItemAtPosition(position);

                if(complaintMasterModel.getWarranty_status().equalsIgnoreCase("OUT")){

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

        binding.ltyChargerMet.spinnerChargerRemoved.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if(binding.ltyChargerMet.spinnerChargerRemoved.getSelectedItem().toString().equalsIgnoreCase("YES")){
                    // Visible Backup in hrs and min
                    binding.ltyChargerMet.lyBackinMin.setVisibility(VISIBLE);
                    binding.ltyChargerMet.lyBackinHrs.setVisibility(VISIBLE);

                }
                else{

                    binding.ltyChargerMet.lyBackinMin.setVisibility(GONE);
                    binding.ltyChargerMet.lyBackinHrs.setVisibility(GONE);

                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        binding.partnerPhnText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.msgPhnValidation.setVisibility(GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {

                if(s.length()==10){
                    viewModel.validateBillPhone(s.toString());
                }

            }
        });

        binding.gstSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if(position == 1){
                    binding.gstLayout.setVisibility(VISIBLE);
                    binding.ltyPartnerName.setVisibility(GONE);
                    binding.partnerAddressLayout.setVisibility(GONE);
                    binding.partnerPhnLayout.setVisibility(GONE);
                    binding.partnerPinLayout.setVisibility(GONE);
                    billPhoneFlag = false;
                    binding.partnerPhnText.setText("");
                    binding.partnerAddressText.setText("");
                    binding.partnerPinText.setText("");

                }else if (position == 2){
                    binding.gstLayout.setVisibility(GONE);
                    binding.ltyPartnerName.setVisibility(VISIBLE);
                    binding.gstltyPartnerName.setVisibility(GONE);
                    binding.billgstAddressLty.setVisibility(GONE);
                    binding.partnerAddressLayout.setVisibility(GONE);
                    binding.partnerPhnLayout.setVisibility(GONE);
                    binding.partnerPinLayout.setVisibility(GONE);
                    binding.msgGstValidation.setVisibility(GONE);
                    binding.msgPhnValidation.setVisibility(GONE);
                    binding.partnerStateLayout.setVisibility(GONE);
                    binding.partnerCityLayout.setVisibility(GONE);
                    billPhoneFlag = false;
                    binding.partnerPhnText.setText("");
                    binding.partnerAddressText.setText("");
                    binding.partnerPinText.setText("");
                    binding.spinnerPartnerName.setSelection(0);
                    binding.gstEdTo.setText("");
                }
                else {
                    binding.ltyPartnerName.setVisibility(GONE);
                    binding.gstltyPartnerName.setVisibility(GONE);
                    binding.gstLayout.setVisibility(GONE);
                    binding.partnerAddressLayout.setVisibility(GONE);
                    binding.partnerPhnLayout.setVisibility(GONE);
                    binding.partnerPinLayout.setVisibility(GONE);
                    binding.msgGstValidation.setVisibility(GONE);
                    binding.msgPhnValidation.setVisibility(GONE);
                    binding.billgstAddressLty.setVisibility(GONE);
                    binding.partnerStateLayout.setVisibility(GONE);
                    binding.partnerCityLayout.setVisibility(GONE);
                    billPhoneFlag = false;
                    binding.partnerPhnText.setText("");
                    binding.partnerAddressText.setText("");
                    binding.partnerPinText.setText("");
                    binding.spinnerPartnerName.setSelection(0);
                    binding.gstEdTo.setText("");
                    binding.partnerStateText.setText("");
                    binding.partnerCityText.setText("");
                    binding.gstSpinner.setSelection(0);

                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}

        });

        binding.billToSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if(position == 2){
                    binding.gstSpinnerLayout.setVisibility(VISIBLE);

                }else {
                    binding.ltyPartnerName.setVisibility(GONE);
                    binding.gstltyPartnerName.setVisibility(GONE);
                    binding.gstLayout.setVisibility(GONE);
                    binding.partnerAddressLayout.setVisibility(GONE);
                    binding.partnerPhnLayout.setVisibility(GONE);
                    binding.partnerPinLayout.setVisibility(GONE);
                    binding.msgGstValidation.setVisibility(GONE);
                    binding.msgPhnValidation.setVisibility(GONE);
                    binding.gstSpinnerLayout.setVisibility(GONE);
                    binding.partnerStateLayout.setVisibility(GONE);
                    binding.partnerCityLayout.setVisibility(GONE);
                    binding.billgstAddressLty.setVisibility(GONE);

                    binding.partnerPhnText.setText("");
                    binding.partnerAddressText.setText("");
                    binding.partnerPinText.setText("");
                    binding.partnerStateText.setText("");
                    binding.partnerCityText.setText("");
                    binding.spinnerPartnerName.setSelection(0);
                    binding.gstSpinner.setSelection(0);
                    binding.gstEdTo.setText("");

                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}

        });

        binding.spinnerPartnerName.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if (position == 0){
                    binding.partnerAddressLayout.setVisibility(GONE);
                    binding.partnerPhnLayout.setVisibility(GONE);
                    binding.partnerPinLayout.setVisibility(GONE);

                    binding.partnerPhnText.setText("");
                    binding.partnerAddressText.setText("");
                    binding.partnerPinText.setText("");
                }else {
                    String sapId = billpartnerTypeList.get(position).getSapId();
                    binding.partnerAddressLayout.setVisibility(VISIBLE);
                    binding.partnerPhnLayout.setVisibility(VISIBLE);
                    binding.partnerPinLayout.setVisibility(VISIBLE);
                    binding.textFieldPhn.setText("Partner Phone");
                    binding.textFieldPin.setText("Partner Pincode");
                    binding.partnerPhnText.setText("");
                    binding.partnerAddressText.setText("");
                    binding.partnerPinText.setText("");
                    viewModel.getPartnerDetail(sapId);
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        binding.gstEdTo.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.msgGstValidation.setVisibility(GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {

                if(s.length()==15){
                    viewModel.validateBillGST(s.toString());
                }

            }
        });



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

        binding.spinnerPartnerType.setOnItemSelectedListener(new OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if(position==0){
                    binding.tvPartnerTypeDetails.setText("");
                    binding.ltyPartnerTypeDetails.setVisibility(GONE);
                }
                else{
                    if(!partnerTypeList.isEmpty()){
                        binding.ltyPartnerTypeDetails.setVisibility(VISIBLE);
                        String type =partnerTypeList.get(position).getType();
                        if(type.equalsIgnoreCase("1")){
                            binding.tvPartnerTypeDetails.setText(Constant.DISTRIBUTOR);
                        }
                        else if(type.equalsIgnoreCase("2")){
                            binding.tvPartnerTypeDetails.setText(Constant.DIRECT_DEALER);
                        }
                        else if(type.equalsIgnoreCase("3")){
                            binding.tvPartnerTypeDetails.setText(Constant.RETAILER);
                        }
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        repairStatusSpinner.setOnItemSelectedListener(new OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                if (i == 0) {

                    paylay.setVisibility(View.GONE);
                    receiveable_amt_layout.setVisibility(View.GONE);
                    cancelpendingReasonLty.setVisibility(View.GONE);
                    pnaPartLayoutContainer.setVisibility(View.GONE);
                    reqeustForLinLay.setVisibility(View.GONE);
                    closeReasonLinLay.setVisibility(View.GONE);
                    batteryLinLay.setVisibility(View.GONE);
                    battery_otherLay.setVisibility(View.GONE);
                    topMainLayout.setVisibility(View.GONE);
                    pnaUsedLayout.setVisibility(View.GONE);
                    amcCollectedLay.setVisibility(View.GONE);
                    cancelReasonLay.setVisibility(View.GONE);
                    addRemoveFaultLayout.setVisibility(View.GONE);
                    binding.quotationNoLty.setVisibility(View.GONE);
                    binding.additionAmtLty.setVisibility(View.GONE);
                    binding.ltyPartnerType.setVisibility(GONE);
                    hideBillToSection();

                    child_layout_fault.removeAllViews();
                    child_layout_part.removeAllViews();
                    child_layout_pna.removeAllViews();

                    return;
                }

                RepairStatusModel selectRepairStatusModel = (RepairStatusModel) repairStatusSpinner.getSelectedItem();

                repairStatusId = selectRepairStatusModel.getStatus_id();
                paylay.setVisibility(GONE);
                binding.billToLayout.setVisibility(GONE);
                receiveable_amt_layout.setVisibility(GONE);
                partReplacementLty(false);
                child_layout_fault.removeAllViews();
                partConsumedList.clear();
                partConsumeImage = new JSONArray();
                amcCollectedSpinner.setSelection(0);
                pnaQtryMap.clear();
                scmValidation();
                binding.quotationNoLty.setVisibility(GONE);
                binding.additionAmtLty.setVisibility(VISIBLE);
                updatePaymentMode("");

                partnerTypeLtyVisibility(false);

                oldBTCLength = -1;
                newBTCLength = -1;
                newVerifyLength = -1;
                oldVerifyLength = -1;

                serviceChargeValidation();

                if("81".equalsIgnoreCase(repairStatusId)) {
                    if((complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN") &&
                            (complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("")||
                                    complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("NO")))) {
                        NotifyUserUtils.showResponse(Constant.INVALIDE_DOP_REPL, LithiumEdit.this);
                        repairSelectionValidation();
                    }
                    else{
                        child_layout_fault.removeAllViews();
                        addViewForFault2();
                        partReplacementLty(true);
                    }
                    removePartEstimation();
                    cancelpendingReasonLty.setVisibility(GONE);
                    pnaPartLayoutContainer.setVisibility(GONE);
                    reqeustForLinLay.setVisibility(GONE);
                    closeReasonLinLay.setVisibility(GONE);
                    batteryLinLay.setVisibility(GONE);
                    battery_otherLay.setVisibility(GONE);
                    topMainLayout.setVisibility(GONE);
                    pnaUsedLayout.setVisibility(GONE);
                    amcCollectedLay.setVisibility(GONE);
                    cancelReasonLay.setVisibility(GONE);
                    addRemoveFaultLayout.setVisibility(GONE);
                    partnerTypeLtyVisibility(true);
                    hideBillToSection();

                }
                else if("7".equalsIgnoreCase(repairStatusId)) {
                    child_layout_fault.removeAllViews();
                    partReplacementLty(false);
                    cancelpendingReasonLty.setVisibility(VISIBLE);
                    pnaPartLayoutContainer.setVisibility(GONE);
                    reqeustForLinLay.setVisibility(GONE);
                    closeReasonLinLay.setVisibility(GONE);
                    batteryLinLay.setVisibility(GONE);
                    battery_otherLay.setVisibility(GONE);
                    topMainLayout.setVisibility(GONE);
                    pnaUsedLayout.setVisibility(GONE);
                    amcCollectedLay.setVisibility(GONE);
                    cancelReasonLay.setVisibility(GONE);
                    removePartEstimation();
                    hideBillToSection();
                }
                else if("10".equalsIgnoreCase(repairStatusId) || "19".equalsIgnoreCase(repairStatusId)) {

                   /* if(isPaymentVersion()){
                       selectedUPIPaymentDoneSaveModeUPI(getString(R.string.ByUPI));
                    }*/

                    if(invalideNameAddress()) {
                        NotifyUserUtils.showResponse(Constant.INVALIDE_NAME_ADDRESS, LithiumEdit.this);
                        repairSelectionValidation();
                    }

                    else if(viewModel.isPaymentBuild() && isPaymentDoneCheck()) {


                        binding.repairStatusSpinner.setEnabled(false);

                        closeSection(false);

                        closeReasonLinLay.setVisibility(VISIBLE);

                        replacementSection(false);

                        cancelSection(false);

                        pnaSection(false);

                        //  amcCollectedLay.setVisibility(GONE);

                        binding.paylay.setVisibility(VISIBLE);
                        binding.billToLayout.setVisibility(VISIBLE);
                        binding.receiveableAmtLayout.setVisibility(VISIBLE);
                        binding.serviceChargeLay.setVisibility(VISIBLE);
                        // binding.radioGroupLty.setVisibility(VISIBLE);
                        binding.additionAmtLty.setVisibility(GONE);


                    }
                    else if(isStartWithZNonValidate()) {
                        NotifyUserUtils.showResponse(Constant.INVALIDE_DOP_CLOSE, LithiumEdit.this);
                        repairSelectionValidation();

                    }
                    else if((complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN") &&
                            (complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("")||
                                    complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("NO")))) {

                        NotifyUserUtils.showResponse(Constant.INVALIDE_DOP_CLOSE, LithiumEdit.this);
                        repairSelectionValidation();
                    }
                    else if((complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y"))){

                        partQuotationApproved(true);
                        binding.paylay.setVisibility(VISIBLE);
                        binding.billToLayout.setVisibility(VISIBLE);
                        binding.receiveableAmtLayout.setVisibility(VISIBLE);
                        closeCommonViewsVisiable();
                        binding.quotationNoLty.setVisibility(VISIBLE);
                        binding.quotatioNo.setText(complaintMasterModel.getQuot_no());
                        checqueValidation();

                    }
                    else {

                        partQuotationApproved(false);

                        child_layout_fault.removeAllViews();
                        addViewForFault();

                        addRemoveFaultLayout.setVisibility(VISIBLE);

                        closeCommonViewsVisiable();

                        if (warr_st.getText().toString().equalsIgnoreCase("IN")) {

                            receiveable_amt_layout.setVisibility(GONE);

                            if(warranty_void_Spinner.getSelectedItem().toString().equalsIgnoreCase("Yes")) {
                                serviceChargeLay.setVisibility(VISIBLE);
                            }
                            else {
                                serviceChargeLay.setVisibility(GONE);
                            }

                            paylay.setVisibility(GONE);
                            binding.billToLayout.setVisibility(GONE);

                        }
                        else {

                            paylay.setVisibility(VISIBLE);
                            binding.billToLayout.setVisibility(VISIBLE);
                            receiveable_amt_layout.setVisibility(VISIBLE);
                            serviceChargeLay.setVisibility(VISIBLE);
                            amcCollectedLay.setVisibility(VISIBLE);

                        }

                        checqueValidation();

                    }

                    cancelReasonLay.setVisibility(GONE);
                    cancelpendingReasonLty.setVisibility(GONE);
                    pnaPartLayoutContainer.setVisibility(GONE);
                    reqeustForLinLay.setVisibility(GONE);
                    topMainLayout.setVisibility(GONE);
                    pnaUsedLayout.setVisibility(GONE);
                    selectedUPIMode();

                }
                else if ("3".equalsIgnoreCase(repairStatusId)) {
                    if (complaintMasterModel.getAllow_serial_change()
                            && complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN")
                            && checkAgiing.equalsIgnoreCase("Y")) {
                        showResponse(getResources().getString(R.string.dop_valide_beforePNA));
                        repairSelectionValidation();
                        pnaUsedLayout.setVisibility(GONE);
                        child_layout_pna.setVisibility(GONE);

                    } else {
                        pnaUsedLayout.setVisibility(VISIBLE);
                        child_layout_pna.setVisibility(VISIBLE);
                        child_layout_pna.removeAllViews();
                        pnaViewLayout();

                    }
                    removePartEstimation();
                    cancelpendingReasonLty.setVisibility(GONE);
                    partReplacementLty(false);
                    reqeustForLinLay.setVisibility(GONE);
                    amcCollectedLay.setVisibility(GONE);
                    pnaPartLayoutContainer.setVisibility(GONE);
                    closeReasonLinLay.setVisibility(GONE);
                    batteryLinLay.setVisibility(GONE);
                    battery_otherLay.setVisibility(GONE);
                    //  scmLay.setVisibility(View.GONE);
                    topMainLayout.setVisibility(GONE);
                    cancelReasonLay.setVisibility(GONE);
                    hideBillToSection();
                }
                else if ("5".equalsIgnoreCase(repairStatusId)) {
                    removePartEstimation();
                    child_layout_part.removeAllViews();
                    cancelpendingReasonLty.setVisibility(GONE);
                    partReplacementLty(false);
                    amcCollectedLay.setVisibility(GONE);
                    pnaPartLayoutContainer.setVisibility(VISIBLE);
                    pnaUsedLayout.setVisibility(GONE);
                    reqeustForLinLay.setVisibility(GONE);
                    closeReasonLinLay.setVisibility(GONE);
                    batteryLinLay.setVisibility(GONE);
                    battery_otherLay.setVisibility(GONE);
                    topMainLayout.setVisibility(GONE);
                    // scmLay.setVisibility(View.GONE);
                    cancelReasonLay.setVisibility(GONE);
                    hideBillToSection();
                    if (partModelArrayList != null && partModelArrayList.size() > 1) {

                        ep_serviceChargeEditText.setText("" + Double.parseDouble(serviceChargeEdt.getText().toString()));
                        double serviceCharge = 0, serviceChargeTax = 0;
                        if (!ep_serviceChargeEditText.getText().toString().isEmpty()) {
                            serviceCharge = stringToDouble(serviceChargeEdt.getText().toString()); /*Double.parseDouble(serviceChargeEdt.getText().toString());*/
                            serviceChargeTax = (serviceCharge * 18) / 100;
                            Log.d("TAG", "partViewLayoutServiceCh: " + serviceChargeTax);
                            serviceChargee = serviceCharge;
                            serviceTax = serviceChargeTax;
                            serviceTaxEditText.setText("" + serviceTax);
                            if (warranty_void_Spinner.getSelectedItem().toString().equalsIgnoreCase("No")) {
                                totalServiceCharge = 0.0;
                                ep_serviceChargeEditText.setText("0.0");
                            } else {
                                totalServiceCharge = serviceCharge /*+ serviceChargeTax*/;
                            }
                            totalServiceView.setText("" + totalServiceCharge);

                            totalPartTextView.setText("" + totalServiceCharge);

                        }
                    }
                    partViewLayout();
                }
                else if ("50".equalsIgnoreCase(repairStatusId)) {
                    cancelpendingReasonLty.setVisibility(GONE);
                    partReplacementLty(false);
                    pnaPartLayoutContainer.setVisibility(GONE);
                    amcCollectedLay.setVisibility(GONE);
                    reqeustForLinLay.setVisibility(VISIBLE);
                    closeReasonLinLay.setVisibility(GONE);
                    batteryLinLay.setVisibility(GONE);
                    battery_otherLay.setVisibility(GONE);
                    //  scmLay.setVisibility(View.GONE);
                    topMainLayout.setVisibility(GONE);
                    pnaUsedLayout.setVisibility(GONE);
                    cancelReasonLay.setVisibility(GONE);
                    removePartEstimation();
                    hideBillToSection();
                }
                else if ("11".equalsIgnoreCase(repairStatusId)) {
                    cancelpendingReasonLty.setVisibility(GONE);
                    partReplacementLty(false);
                    pnaPartLayoutContainer.setVisibility(GONE);
                    amcCollectedLay.setVisibility(GONE);
                    reqeustForLinLay.setVisibility(GONE);
                    closeReasonLinLay.setVisibility(GONE);
                    batteryLinLay.setVisibility(GONE);
                    battery_otherLay.setVisibility(GONE);
                    //  scmLay.setVisibility(View.GONE);
                    topMainLayout.setVisibility(GONE);
                    pnaUsedLayout.setVisibility(GONE);
                    cancelReasonLay.setVisibility(GONE);
                    removePartEstimation();
                    hideBillToSection();
                }
                else if ("12".equalsIgnoreCase(repairStatusId)) {

                    amcCollectedLay.setVisibility(GONE);
                    cancelpendingReasonLty.setVisibility(GONE);
                    partReplacementLty(false);
                    pnaPartLayoutContainer.setVisibility(GONE);
                    reqeustForLinLay.setVisibility(GONE);
                    closeReasonLinLay.setVisibility(GONE);
                    batteryLinLay.setVisibility(GONE);
                    battery_otherLay.setVisibility(GONE);
                    topMainLayout.setVisibility(GONE);
                    pnaUsedLayout.setVisibility(GONE);

                    if(invalideName()) {
                        NotifyUserUtils.showResponse(Constant.INVALIDE_NAME, LithiumEdit.this);
                        repairSelectionValidation();
                        cancelReasonLay.setVisibility(GONE);
                    }else{
                        cancelReasonLay.setVisibility(VISIBLE);
                    }

                    removePartEstimation();
                    hideBillToSection();

                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });

        amcCollectedSpinner.setOnItemSelectedListener(new OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                serviceChargeValidation();

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        warranty_void_Spinner.setOnItemSelectedListener(new OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {


                if(isPaymentDoneCheck()) {
                    Log.d("TESTINGTAG","IGNORE PAYMENT DONE WTY VOID SELECTION");
                }
                else{
                    warranty_void_reason_Spinner.setSelection(0);
                    repairSelectionValidation();

                    if (i == 1) {

                        /// Yes ///
                        warranty_void_reason_layout.setVisibility(VISIBLE);
                        dataSyncService.getMethod(BASE_URL+WebApi.WARRANTY_REASON, 18);
                        warr_st.setText("OUT");
                        txt_warranty_end_date.setVisibility(View.INVISIBLE);

                        /// WTY IN and Wty void yes service charge will be zero ///
                        dataSyncService.getMethod(BASE_URL+WebApi.Get_Service_charge + complaintMasterModel.getCall_type() + "&modelid=" + complaintMasterModel.getModelid(), 35);

                    }
                    else {

                        warranty_void_reason_layout.setVisibility(GONE);
                        warr_st.setText(complaintMasterModel.getWarranty_status());
                        amcCollectedLay.setVisibility(GONE);
                        amcCollectedSpinner.setSelection(0);
                        totalServiceCharge = 0.0;
                        txt_warranty_end_date.setVisibility(VISIBLE);
                    }
                }

                checqueValidation();

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        radioGroup.setOnCheckedChangeListener((radioGroup, i) -> {

            RadioButton cashRB = radioGroup.findViewById(radioGroup.getCheckedRadioButtonId());

            updatePaymentMode((String) cashRB.getText());

            binding.transactionId.getText().clear();

            if (binding.radioCash.isChecked()) {

                if(discountAllowedAndByCashAlert()){
                    android. content. res. Resources res = getResources();
                    showAlertBox(res.getString(R.string.qts_discount_already_apply),res.getString(R.string.discount_already_apply), "OK");
                }
                else{

                    updatePaymentMode(getString(R.string.ByCASH));

                    showCashInHand(true);
                    setTotalAmount();
                    showPaymentGatewayBtn(false);
                    paymentSuccessfulStatusTV(false);

                    showTransactionIdField(false);
                    binding.transactionId.getText().clear();

                    binding.tansactionImageView.setImageDrawable(null);
                    binding.transactionImageLayout.setVisibility(GONE);



                    binding.chequeNoEd.getText().clear();
                    binding.chequeImageView.setImageDrawable(null);
                    binding.chequeNoEd.setVisibility(GONE);
                    binding.chequeImageLayout.setVisibility(GONE);
                    binding.bankBranchNameLty.setVisibility(GONE);
                    binding.bankNameLty.setVisibility(GONE);
                    binding.bankIFSCCodeLty.setVisibility(GONE);
                }



            }
            else if (binding.radioUpi.isChecked()) {
                selectedUPIMode();
            }
            else if (binding.radioCard.isChecked()) {
                cardMode();
            }
            else if(binding.radioCheque.isChecked()) {


                updatePaymentMode(getString(R.string.ByCheque));

                showCashInHand(false);
                setTotalAmount();
                showPaymentGatewayBtn(false);
                paymentSuccessfulStatusTV(false);

                binding.transactionImageLayout.setVisibility(GONE);
                showTransactionIdField(false);
                binding.transactionId.getText().clear();
                binding.tansactionImageView.setImageDrawable(null);

                binding.chequeNoEd.getText().clear();
                binding.chequeImageView.setImageDrawable(null);
                binding.bankBranchNameLty.setVisibility(VISIBLE);
                binding.bankNameLty.setVisibility(VISIBLE);
                binding.bankIFSCCodeLty.setVisibility(VISIBLE);
                binding.chequeNoEd.setVisibility(VISIBLE);
                binding.chequeImageLayout.setVisibility(VISIBLE);


            }
            else if (binding.radioNetBanking.isChecked()) {

                updatePaymentMode(getString(R.string.ByNetBanking));

                showCashInHand(false);
                setTotalAmount();
                showPaymentGatewayBtn(false);
                paymentSuccessfulStatusTV(false);

                binding.transactionImageLayout.setVisibility(VISIBLE);
                showTransactionIdField(true);
                binding.transactionId.getText().clear();
                binding.tansactionImageView.setImageDrawable(null);

                binding.chequeNoEd.getText().clear();
                binding.chequeImageView.setImageDrawable(null);
                binding.bankBranchNameLty.setVisibility(GONE);
                binding.bankNameLty.setVisibility(GONE);
                binding.bankIFSCCodeLty.setVisibility(GONE);
                binding.chequeNoEd.setVisibility(GONE);
                binding.chequeImageLayout.setVisibility(GONE);


            }

        });



        attenPointList.add(getResources().getString(R.string.customer));
        attenPointList.add(getResources().getString(R.string.dealer));
        attenPointList.add(getResources().getString(R.string.distributor));
        attenPointList.add(getResources().getString(R.string.service_center));

        attenPointList.add(0, "Please Select");

        attenPointAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, attenPointList);
        attenPointAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.complaintAttentSpinner.setAdapter(attenPointAdapter);



        binding.complaintAttentSpinner.setOnItemSelectedListener(new OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if(position != 0){

                    String serviceModel = (String) parent.getAdapter().getItem(position);

                    if(serviceModel.equalsIgnoreCase("Customer") || complaintMasterModel.getSold_unsold().equalsIgnoreCase("Sold")){
                        binding.soldUnsoldSpinnner.setEnabled(false);
                        binding.soldUnsoldSpinnner.setSelection(1);
                    }else{
                        binding.soldUnsoldSpinnner.setEnabled(true);
                    }
                }
                position = attenPointAdapter.getPosition(complaintMasterModel.getComp_attend());

                if(position >= 0) {
                    binding.complaintAttentSpinner.setSelection(position);
                    binding.complaintAttentSpinner.setEnabled(false);
                }
//                else{
//                    binding.soldUnsoldSpinnner.setEnabled(true);
//                }

                editNameVisabile();

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }

        });

        binding.soldUnsoldSpinnner.setOnItemSelectedListener(new OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                editNameVisabile();
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });


    }

    private void lithumProcessSelection(String str) {

        /*
        lithiumList.add("Lead Acid"); //POS=1
        lithiumList.add("Lithium ESS");//POS=2
        lithiumList.add("Lithium ER"); //POS=3

        * */
        if(str.equalsIgnoreCase("Lithium ER") || str.equalsIgnoreCase("ER")) {

            binding.lyLithiumDetails.getRoot().setVisibility(View.VISIBLE);

            binding.ltyVisualInsp.ltyVisualESSSpinner.setVisibility(VISIBLE);
            binding.ltyVisualInsp.ltyVisualLeadSpinner.setVisibility(GONE);
            binding.ltyVisualInsp.getRoot().setVisibility(VISIBLE);


            binding.ltyVisualInsp.spinnerWaterlevel.setSelection(0);
            binding.ltyVisualInsp.spinnerTopLidPending.setSelection(0);
            binding.ltyVisualInsp.spinnerContainer.setSelection(0);
            binding.ltyVisualInsp.spinnerPendingTerminal.setSelection(0);

            binding.lyPhysicalCond.setVisibility(GONE);
            binding.phyconditionLithium.getRoot().setVisibility(VISIBLE);
            binding.phyconditionLithium.lytCabinet.setVisibility(VISIBLE);
            binding.phyconditionLithium.lytConnectors.setVisibility(VISIBLE);
            binding.phyconditionLithium.lytBezel.setVisibility(GONE);
            binding.phyconditionLithium.lytTerminals.setVisibility(GONE);
            binding.phyconditionLithium.lytOnoffSwitch.setVisibility(GONE);
            binding.phyconditionLithium.lytDisplay.setVisibility(GONE);
            binding.phyconditionLithium.lytMCB.setVisibility(GONE);
            binding.phyconditionLithium.lytCommunication.setVisibility(GONE);


            binding.ltyChargerMet.ltyMETESSInstalled.setVisibility(VISIBLE);
            binding.ltyChargerMet.headingVisualInspection.setVisibility(GONE);
            binding.ltyChargerMet.getRoot().setVisibility(VISIBLE);

            binding.lyLithiumDetails.motorMakeLty.setVisibility(GONE);
            binding.lyLithiumDetails.controllerMakeLty.setVisibility(GONE);
            binding.lyLithiumDetails.oemCodeLty.setVisibility(GONE);



        }
        else if(str.equalsIgnoreCase("Lithium ESS") || str.equalsIgnoreCase("ESS")){

            binding.lyLithiumDetails.getRoot().setVisibility(GONE);

            binding.ltyVisualInsp.ltyVisualESSSpinner.setVisibility(VISIBLE);
            binding.ltyVisualInsp.ltyVisualLeadSpinner.setVisibility(GONE);
            binding.ltyVisualInsp.getRoot().setVisibility(VISIBLE);
            binding.ltyVisualInsp.spinnerWaterlevel.setSelection(0);
            binding.ltyVisualInsp.spinnerTopLidPending.setSelection(0);
            binding.ltyVisualInsp.spinnerContainer.setSelection(0);
            binding.ltyVisualInsp.spinnerPendingTerminal.setSelection(0);

            binding.lyPhysicalCond.setVisibility(GONE);
            binding.phyconditionLithium.getRoot().setVisibility(VISIBLE);
            binding.phyconditionLithium.lytCabinet.setVisibility(VISIBLE);
            binding.phyconditionLithium.lytConnectors.setVisibility(VISIBLE);
            binding.phyconditionLithium.lytBezel.setVisibility(VISIBLE);
            binding.phyconditionLithium.lytTerminals.setVisibility(VISIBLE);
            binding.phyconditionLithium.lytOnoffSwitch.setVisibility(VISIBLE);
            binding.phyconditionLithium.lytDisplay.setVisibility(VISIBLE);
            binding.phyconditionLithium.lytMCB.setVisibility(VISIBLE);
            binding.phyconditionLithium.lytCommunication.setVisibility(VISIBLE);

            binding.ltyChargerMet.ltyMETESSInstalled.setVisibility(VISIBLE);
            binding.ltyChargerMet.headingVisualInspection.setVisibility(VISIBLE);
            binding.ltyChargerMet.getRoot().setVisibility(VISIBLE);

            binding.lyLithiumDetails.motorMakeLty.setVisibility(VISIBLE);
            binding.lyLithiumDetails.controllerMakeLty.setVisibility(VISIBLE);
            binding.lyLithiumDetails.oemCodeLty.setVisibility(VISIBLE);

        }
        else {

            binding.ltyVisualInsp.getRoot().setVisibility(VISIBLE);

            binding.ltyVisualInsp.ltyVisualESSSpinner.setVisibility(GONE);
            binding.ltyVisualInsp.ltyVisualLeadSpinner.setVisibility(VISIBLE);
            binding.lyLithiumDetails.getRoot().setVisibility(GONE);

            binding.lyPhysicalCond.setVisibility(VISIBLE);
            binding.phyconditionLithium.getRoot().setVisibility(GONE);
            binding.phyconditionLithium.spinnerBezel.setSelection(0);
            binding.phyconditionLithium.spinnerTerminals.setSelection(0);
            binding.phyconditionLithium.spinnerOnoffSwitch.setSelection(0);
            binding.phyconditionLithium.spinnerDisplay.setSelection(0);
            binding.phyconditionLithium.spinnerMCB.setSelection(0);
            binding.phyconditionLithium.spinnerCommunication.setSelection(0);
            binding.phyconditionLithium.spinnerConnectors.setSelection(0);
            binding.phyconditionLithium.spinnerCabinet.setSelection(0);
            binding.phyconditionLithium.spinnerProductSerial.setSelection(0);
            binding.ltyVisualInsp.spinnerInternalCondition.setSelection(0);
            binding.ltyVisualInsp.spinnerCellCondition.setSelection(0);
            binding.ltyVisualInsp.spinnerConditionBMS.setSelection(0);

            binding.ltyChargerMet.ltyMETESSInstalled.setVisibility(VISIBLE);
            binding.ltyChargerMet.headingVisualInspection.setVisibility(VISIBLE);
            binding.ltyChargerMet.getRoot().setVisibility(VISIBLE);

            binding.lyLithiumDetails.motorMakeLty.setVisibility(VISIBLE);
            binding.lyLithiumDetails.controllerMakeLty.setVisibility(VISIBLE);
            binding.lyLithiumDetails.oemCodeLty.setVisibility(VISIBLE);

            binding.lyLithiumDetails.motorMakeTv.setText("");
           // binding.lyLithiumDetails.motorCapaTv.setText("");
            binding.lyLithiumDetails.controllerMakeTv.setText("");
            //binding.lyLithiumDetails.contCapacityTv.setText("");
            binding.lyLithiumDetails.chargerMakeTv.setText("");
           // binding.lyLithiumDetails.chargerCapaTv.setText("");
            binding.lyLithiumDetails.oemNameTv.setText("");
            binding.lyLithiumDetails.oemCodeTv.setText("");
            binding.lyLithiumDetails.serviceNameTv.setText("");
            binding.lyLithiumDetails.serviceCodeTv.setText("");
            binding.lyLithiumDetails.serviceCityTv.setText("");

            binding.lyLithiumDetails.motorCapaTv.setSelection(0);
            binding.lyLithiumDetails.chargerCapaTv.setSelection(0);
            binding.lyLithiumDetails.contCapacityTv.setSelection(0);

        }

    }

    private void repairSelectionValidation() {

        if(!openRepair){
            binding.repairStatusSpinner.setSelection(0);
        }
    }

    private void setChargerInstalledAdapter(List<String> chargerInstalledList) {

        chargerInstalledAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, chargerInstalledList);
        chargerInstalledAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.ltyChargerMet.spinnerChargerInstalled.setAdapter(chargerInstalledAdapter);

    }
    private void getChargingBtnDetails() {

        if(complaintMasterModel.getInitial_btr().equalsIgnoreCase("D")){
            binding.ltyChargerMet.btnBeforeCharging.setText(getResources().getString(R.string.view_before_cherging));
            binding.ltyChargerMet.btnBeforeCharging.setBackgroundColor(getResources().getColor(R.color.light_green));
            binding.ltyChargerMet.btnBeforeCharging.setTextColor(getResources().getColor(R.color.white));

        }else{
            binding.ltyChargerMet.btnBeforeCharging.setText("REPORT BEFORE TEST");
            binding.ltyChargerMet.btnBeforeCharging.setBackgroundColor(getResources().getColor(R.color.white));
            binding.ltyChargerMet.btnBeforeCharging.setTextColor(getResources().getColor(R.color.black));
        }

        if(complaintMasterModel.getFinal_btr().equalsIgnoreCase("D")){
            binding.ltyChargerMet.btnAfterCharging.setText(getResources().getString(R.string.view_after_cherging));
            binding.ltyChargerMet.btnAfterCharging.setBackgroundColor(getResources().getColor(R.color.light_green));
            binding.ltyChargerMet.btnAfterCharging.setTextColor(getResources().getColor(R.color.white));
            binding.ltyChargerMet.metDataBtn.setVisibility(VISIBLE);

        }else{
            binding.ltyChargerMet.btnAfterCharging.setText("REPORT AFTER TEST");
            binding.ltyChargerMet.btnAfterCharging.setBackgroundColor(getResources().getColor(R.color.white));
            binding.ltyChargerMet.btnAfterCharging.setTextColor(getResources().getColor(R.color.black));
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
            binding.ltyChargerMet.ltyMETESSInstalled.setVisibility(GONE);
            binding.ltyChargerMet.headingVisualInspection.setVisibility(GONE);
            binding.ltyChargerMet.ltyChargerInstalled.setVisibility(GONE);

        }else
        if(binding.ltyChargerMet.spinnerMETESSInstalled.getSelectedItem()!=null){
            filterMet(binding.ltyChargerMet.spinnerMETESSInstalled.getSelectedItem().toString());
        }else{
            pleaseSelectedMET();
        }
    }

    private void getJobDetailMetCheck() {

        if((complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN") &&
                (complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("")||
                        complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("NO")))) {

            visualInspectionVisibility(false);
            binding.ltyChargerMet.ltyMETESSInstalled.setVisibility(GONE);
            binding.ltyChargerMet.headingVisualInspection.setVisibility(GONE);
            binding.ltyChargerMet.ltyChargerInstalled.setVisibility(GONE);

        }else if(complaintMasterModel.getInitial_btr().equalsIgnoreCase("D")){

            filterMet(complaintMasterModel.getInitial_btr_met_status());

            binding.ltyChargerMet.spinnerMETESSInstalled.setEnabled(false);

            if(complaintMasterModel.getTemp()!=null && !complaintMasterModel.getTemp().isEmpty()){
                binding.ltyChargerMet.tvLTemp.setText(complaintMasterModel.getTemp());
                binding.ltyChargerMet.tvLTemp.setEnabled(false);
            }

        }
        else {

            String txt = complaintMasterModel.getTest_met();
            int pos = METESSERList.indexOf(txt);
            binding.ltyChargerMet.spinnerMETESSInstalled.setSelection(pos);

            binding.ltyChargerMet.tvLTemp.setText(complaintMasterModel.getTemp());

        }

    }

    private void filterMet(String txt){

        if(txt.equalsIgnoreCase(getResources().getString(R.string.MET)) || txt.equalsIgnoreCase(getResources().getString(R.string.yes))){
            int pos = METESSERList.indexOf(getResources().getString(R.string.MET));
            binding.ltyChargerMet.spinnerMETESSInstalled.setSelection(pos);
            selectedMet();
        }
        else if(txt.equalsIgnoreCase(getResources().getString(R.string.MANUAL)) || txt.equalsIgnoreCase(getResources().getString(R.string.no))){
            int pos = METESSERList.indexOf(getResources().getString(R.string.MANUAL));
            binding.ltyChargerMet.spinnerMETESSInstalled.setSelection(pos);
            selectedManual();
        }
        else{ pleaseSelectedMET(); }

    }

    private void selectedMet(){

        //  if(binding.ltyTemp.getVisibility()==GONE){ binding.ltyTemp.setVisibility(VISIBLE); }

        // binding.metDataBtn.setVisibility(VISIBLE);

        binding.ltyChargerMet.ltyLoadInWtt.setVisibility(GONE);

        binding.ltyChargerMet.tvChargerInstalled.setText(R.string.met_installed);
        binding.ltyChargerMet.tvChargerRemoved.setText(R.string.met_removed);

        installCharger(installChargerValidate());

        setChargerInstalledAdapter(filteredListYes);

    }

    private void selectedManual(){

        //   if(binding.ltyTemp.getVisibility()==GONE){ binding.ltyTemp.setVisibility(VISIBLE); }

        //  binding.metDataBtn.setVisibility(GONE);

        binding.ltyChargerMet.ltyLoadInWtt.setVisibility(VISIBLE);

        binding.ltyChargerMet.ltyChargerInstalled.setVisibility(VISIBLE);
        binding.ltyChargerMet.tvChargerInstalled.setText(R.string.charger_installed);
        binding.ltyChargerMet.tvChargerRemoved.setText(R.string.charger_removed);

        installCharger(installChargerValidate()); // included charger btn logic

        setChargerInstalledAdapter(fullList);

    }

    private void pleaseSelectedMET(){
        binding.ltyChargerMet.ltyTemp.setVisibility(GONE);

        //  binding.metDataBtn.setVisibility(GONE);

        binding.ltyChargerMet.ltyLoadInWtt.setVisibility(GONE);

        binding.ltyChargerMet.ltyChargerInstalled.setVisibility(GONE);
        binding.ltyChargerMet.spinnerChargerInstalled.setSelection(0);

        // beforeAndAfterSavedMET();
    }

    private void visualInspectionVisibility(boolean b) {
        if(b){
            if(!complaintMasterModel.getWarranty_status().equalsIgnoreCase("OUT")){
                binding.ltyVisualInsp.getRoot().setVisibility(VISIBLE);
            }
        }
        else{
            binding.ltyVisualInsp.getRoot().setVisibility(VISIBLE);
        }
    }
    private void installCharger(boolean installCharger){
        if(installCharger){
            binding.ltyChargerMet.ltyChargerInstalled.setVisibility(VISIBLE);
        }else{
            binding.ltyChargerMet.ltyChargerInstalled.setVisibility(GONE);
            binding.ltyChargerMet.spinnerChargerInstalled.setSelection(0);
            binding.ltyChargerMet.ltyChargerRemove.setVisibility(GONE);
            binding.ltyChargerMet.spinnerChargerRemoved.setSelection(0);
            binding.ltyChargerMet.ltyChargerInstalledHilight.setVisibility(GONE);
            binding.ltyChargerMet.btnBeforeCharging.setVisibility(GONE);

        }
    }
    private boolean installChargerValidate(){

        // if(viewModel.isSerialValidate(complaintMasterModel)) return false;

        // if(!viewModel.isChargerInstalled(complaintMasterModel)) return false;

        // if(completed24hrsInstalled()) return false;

        if (complaintMasterModel.getWarranty_status() != null
                && complaintMasterModel.getWarranty_status().equalsIgnoreCase("OUT")) {

            return false;
        }

        return true;

    }

    private void chargerUninstalled(){


        isChargerInstalled=false;

        binding.ltyChargerMet.btnBeforeCharging.setVisibility(GONE);


        binding.ltyChargerMet.ltyChargerRemove.setVisibility(GONE);
        binding.ltyChargerMet.spinnerChargerRemoved.setEnabled(true);
        binding.ltyChargerMet.spinnerChargerRemoved.setSelection(0);

    }

    private void chargerInstalled() {

        isChargerInstalled=true;

        binding.ltyChargerMet.btnBeforeCharging.setVisibility(VISIBLE);


        binding.ltyChargerMet.ltyChargerRemove.setVisibility(VISIBLE);
        binding.ltyChargerMet.spinnerChargerRemoved.setSelection(2);
        binding.ltyChargerMet.spinnerChargerRemoved.setEnabled(false);


    }

    private void fixedChargerField(boolean isChargerInstalledOnce) {

        if(isChargerInstalledOnce){

            if(complaintMasterModel!=null)
            {

                if(complaintMasterModel.getCharger_installed().equalsIgnoreCase("YES")){

                    binding.ltyChargerMet.spinnerChargerInstalled.setSelection(1);
                }
                else
                {

                    binding.ltyChargerMet.spinnerChargerInstalled.setSelection(3);

                }

                binding.ltyChargerMet.spinnerChargerInstalled.setEnabled(false);

            }

            // GONE 24 hrs. Highlighter.
            binding.ltyChargerMet.ltyChargerInstalledHilight.setVisibility(GONE);

            // Fill After Charging.
            binding.ltyChargerMet.btnAfterCharging.setVisibility(VISIBLE);

            // Charger Removed AutoFill Dismiss
            binding.ltyChargerMet.spinnerChargerRemoved.setEnabled(true);


        }
        else
        {

            // AutoFill Charger Installed...
            if(complaintMasterModel.getCharger_installed().equalsIgnoreCase("YES"))
            {
                binding.ltyChargerMet.spinnerChargerInstalled.setSelection(1);
                binding.ltyChargerMet.spinnerChargerInstalled.setEnabled(false);
                ChargerInstalledFlag=true;
                binding.ltyChargerMet.ltyChargerInstalledHilight.setVisibility(VISIBLE);
            }
            else
            {
                binding.ltyChargerMet.spinnerChargerInstalled.setSelection(3);
                binding.ltyChargerMet.spinnerChargerInstalled.setEnabled(false);
                ChargerInstalledFlag=true;
                binding.ltyChargerMet.ltyChargerInstalledHilight.setVisibility(VISIBLE);
            }

            // Charger Removed AutoFill Dismiss
            binding.ltyChargerMet.spinnerChargerRemoved.setSelection(2);
            binding.ltyChargerMet.spinnerChargerRemoved.setEnabled(false);


            binding.ltyChargerMet.btnAfterCharging.setVisibility(GONE);

        }
    }
    private void hideBillToSection() {

        binding.billToLayout.setVisibility(GONE);
        binding.billToSpinner.setSelection(0);
        binding.ltyPartnerName.setVisibility(GONE);
        binding.gstLayout.setVisibility(GONE);
        binding.msgGstValidation.setVisibility(GONE);
        binding.partnerAddressLayout.setVisibility(GONE);
        binding.partnerPhnLayout.setVisibility(GONE);
        binding.partnerPinLayout.setVisibility(GONE);
        binding.partnerStateLayout.setVisibility(GONE);
        binding.partnerCityLayout.setVisibility(GONE);
        binding.billgstAddressLty.setVisibility(GONE);
        binding.gstltyPartnerName.setVisibility(GONE);
        binding.gstSpinnerLayout.setVisibility(GONE);
        binding.gstSpinner.setSelection(0);
        binding.msgPhnValidation.setVisibility(GONE);
    }

    private void clearPatnerType() {

        binding.ltyPartnerType.setVisibility(GONE);
        binding.ltyPartnerTypeDetails.setVisibility(GONE);
        binding.spinnerPartnerType.setSelection(0);
        binding.spinnerPartnerTv.setText("");
        binding.tvPartnerTypeDetails.setText("");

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






    private void partnerTypeLtyVisibility(boolean visiable){
        if(visiable){
            binding.ltyPartnerType.setVisibility(VISIBLE);
        }else{

            if(binding.ltyPartnerType.getVisibility()==VISIBLE){
                binding.ltyPartnerType.setVisibility(GONE);
                clearPatnerType();
            }
        }
    }

    private void selectedUPIMode() {

        updatePaymentMode(getString(R.string.ByUPI));

        showCashInHand(false);
        setTotalAmount();

        showPaymentGatewayBtn(false);

        if(viewModel.isPaymentBuild()){

            if(isPaymentDoneCheck()){

                showPaymentGatewayBtn(false);
                showTransactionIdField(true);
                paymentSuccessfulStatusTV(true);
            }else{
                showPaymentGatewayBtn(true);
                binding.transactionId.getText().clear();
                showTransactionIdField(false);
                paymentSuccessfulStatusTV(false);
            }

            binding.tansactionImageView.setImageDrawable(null);
            binding.transactionImageLayout.setVisibility(GONE);

        }else{
            showPaymentGatewayBtn(false);
            binding.tansactionImageView.setImageDrawable(null);
            binding.transactionImageLayout.setVisibility(VISIBLE);
            binding.transactionId.getText().clear();
            showTransactionIdField(true);
        }

        binding.chequeNoEd.getText().clear();
        binding.chequeImageView.setImageDrawable(null);

        binding.bankBranchNameLty.setVisibility(GONE);
        binding.bankNameLty.setVisibility(GONE);
        binding.bankIFSCCodeLty.setVisibility(GONE);
        binding.chequeNoEd.setVisibility(GONE);
        binding.chequeImageLayout.setVisibility(GONE);

    }

    private void cardMode() {

        updatePaymentMode(getString(R.string.ByCard));

        showCashInHand(false);
        setTotalAmount();

        showPaymentGatewayBtn(false);

        if(viewModel.isPaymentBuild()){

            if(isPaymentDoneCheck()){
                showPaymentGatewayBtn(false);
                showTransactionIdField(true);
                paymentSuccessfulStatusTV(true);
            }else{
                showPaymentGatewayBtn(true);
                binding.transactionId.getText().clear();
                showTransactionIdField(false);
                paymentSuccessfulStatusTV(false);
            }

            binding.tansactionImageView.setImageDrawable(null);
            binding.transactionImageLayout.setVisibility(GONE);

        }
        else{
            showPaymentGatewayBtn(false);

            binding.tansactionImageView.setImageDrawable(null);
            binding.transactionImageLayout.setVisibility(VISIBLE);
            binding.transactionId.getText().clear();
            showTransactionIdField(true);
        }

        // binding.radioUpi.setVisibility(GONE);

        binding.chequeNoEd.getText().clear();
        binding.chequeImageView.setImageDrawable(null);
        binding.bankBranchNameLty.setVisibility(GONE);
        binding.bankNameLty.setVisibility(GONE);
        binding.bankIFSCCodeLty.setVisibility(GONE);
        binding.chequeNoEd.setVisibility(GONE);
        binding.chequeImageLayout.setVisibility(GONE);

    }

    private boolean isAmcCollected() {
        if(binding.amcCollectedLay.getVisibility()==GONE || binding.amcCollectedSpinner.getSelectedItem()==null) return false;

        return binding.amcCollectedSpinner.getSelectedItem().toString().equalsIgnoreCase("YES");
    }

    private void pnaSection(boolean gone) {
        if(gone){
            pnaPartLayoutContainer.setVisibility(GONE);
            pnaUsedLayout.setVisibility(GONE);
        }else{

        }
    }

    private void cancelSection(boolean gone) {
        if(gone){
            cancelpendingReasonLty.setVisibility(GONE);
            cancelReasonLay.setVisibility(GONE);
        }else{

        }

    }

    private void closeSection(boolean gone) {
        if(gone){
            child_layout_fault.removeAllViews();
            removePartEstimation();
        }else{

        }
    }

    private void replacementSection(boolean gone) {
        if(gone){
            partReplacementLty(false);
        }else{

        }
    }



    private boolean isPaymentDoneCheck() {
        return viewModel.isPaymentBuild() && paymentRadioBtns() && binding.dopayment.getVisibility()==GONE && binding.transactionId.getVisibility()==VISIBLE && !binding.transactionId.getText().toString().isEmpty() && ispaymentStatusSuccessful;
    }

    private boolean doPaymentButtonVisibilityValid() {
        return viewModel.isPaymentBuild() && paymentRadioBtns() && binding.dopayment.getVisibility()==GONE && !ispaymentStatusSuccessful ;
    }

    private boolean discountAllowedAndByCashAlert() {

        if(viewModel.isPaymentBuild() && binding.dopayment.getVisibility()==VISIBLE && binding.transactionId.getVisibility()==VISIBLE && binding.transactionId.getText().toString().equalsIgnoreCase(getResources().getString(R.string.failed)) ){
            return true;
        }

        return false;
    }

    private boolean paymentRadioBtns() {
        return binding.radioUpi.isChecked() || binding.radioCard.isChecked();
    }

    private void showTransactionIdField(boolean b) {

        binding.transactionImageLayout.setVisibility(GONE);

        if(ispaymentStatusSuccessful){
            binding.transactionId.setVisibility(VISIBLE);
        }
        else{

            if(binding.radioNetBanking.isChecked() /*|| binding.radioCheque.isChecked()*/){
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

    private  void setPartPriceOnCloser(EditText priceEd ,String price){

        priceEd.setText(price);

        setTotalAmount();

    }

    private void finalAmtOnRadioSection() {

        if(!ispaymentStatusSuccessful){

            String isCashSelectedBefore = binding.chargesCashHand.getText().toString();

            String totalAmt = binding.totalAmtText.getText().toString();

            double finalTotalAmt = 0.00;

            if(binding.radioCash.isChecked()){

                viewModel.percentValue = 0.00;

                if(binding.chargesCashHandLty.getVisibility()==VISIBLE){

                    String cash = getCashInHand();
                    binding.chargesCashHand.setText(cash);

                    double amtAfterAddingCashCharges = viewModel.addCashInHand(totalAmt,cash);
                    setFinalTotalAmt(amtAfterAddingCashCharges);

                }
                else{

                    if(!isCashSelectedBefore.isEmpty()){

                        updateTotalAmt(totalAmt);
                        binding.chargesCashHand.setText("");
                    }


                }
            }
           /* else if(binding.radioNetBanking.isChecked()) {

                viewModel.percentValue = 0.00;

                binding.chargesCashHand.setText("");
                finalTotalAmt = viewModel.addCardCharges(totalAmt);


                setFinalTotalAmt(finalTotalAmt);

            }*/
            else if(binding.radioCard.isChecked()){

                viewModel.percentValue = 0.00;

                binding.chargesCashHand.setText("");
                finalTotalAmt = viewModel.addCardCharges(totalAmt);

                setFinalTotalAmt(finalTotalAmt);

            }
            else{

                viewModel.percentValue = 0.00;
                binding.chargesCashHand.setText("");
                updateTotalAmt(totalAmt);


            }

        }


    }

    private void setFinalTotalAmt(double amt) {
        String finalAmount = String.valueOf(amt);
        updateTotalAmt(finalAmount);
    }


    private String getCashInHand() {

        String totalAmt = binding.totalAmtText.getText().toString();

        if(totalAmt.isEmpty() || totalAmt.startsWith("0") || totalAmt.startsWith("-")) return "";

        if(Double.parseDouble(totalAmt)<=1500) return "100";
        if(Double.parseDouble(totalAmt)>1500) return "200";


        return "";
    }

    private void showCashInHand(boolean show) {
        if(show){
            binding.chargesCashHandLty.setVisibility(VISIBLE);
        }else{
            binding.chargesCashHandLty.setVisibility(GONE);
        }
    }

    private void removePartEstimation() {
        binding.partQuotationLty.setVisibility(GONE);
    }

    private void closeCommonViewsVisiable() {

        closeReasonLinLay.setVisibility(VISIBLE);

        batteryLinLay.setVisibility(VISIBLE);
        battery_makeSpinner.setSelection(0);

        batteryBrandAdapter = new ArrayAdapter<>(LithiumEdit.this, R.layout.spinnertext, batteryBrandList);
        batteryBrandAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        battery_makeSpinner.setAdapter(batteryBrandAdapter);

    }

    private void partQuotationApproved(boolean b) {
        if(b){
            partReplacementLty(false);
            binding.partQuotationLty.setVisibility(VISIBLE);
        }else{
            partReplacementLty(true);
            binding.partQuotationLty.setVisibility(GONE);
        }
    }

    private void partReplacementLty(boolean b) {
        if(b){
            parentFaultLayout.setVisibility(VISIBLE);
        }else{

            parentFaultLayout.setVisibility(GONE);
        }
    }

    private void initComponent() {

        BASE_URL = SharedPere.Companion.getBaseUrl();
        openRepair = getIntent().getBooleanExtra("OPEN_REPAIR", false);

        filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);

        sharedPrefs = new SharedPrefs(this);
        pDialog = new ProgressDialog(this);
        pDialog.setIndeterminate(false);
        pDialog.setCancelable(false);
        pDialog.setMessage("Getting Response....");

        requestQueue = Volley.newRequestQueue(this);

        gpsTracker = new GPSTracker();
        gpsTracker.setListener(this);
        gpsTracker.init(this);

        viewModel = getVm();

        CustomDialog.setCustomDialogListener(this);

        display = getWindowManager().getDefaultDisplay();

        dataSyncService = new DataSync(LithiumEdit.this);
        DataSync.setSyncCallback(this);



        Intent i = getIntent();
        String extraId = i.getStringExtra("id");
        job1 = extraId == null ? "" : extraId;
        String title = getToolbarHeading("Lithium", job1);
        setTitle(title);


        alterPart_List = new ArrayList<>();
        Stock stock1 = new Stock();
        stock1.setPartname("Please Select");
        alterPart_List.add(0, stock1);

        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText(title);

        batteryBrandList = new ArrayList<>();
        batteryBrandList.add(0, "Select Battery");

        reasonList = new ArrayList<>();
        reasonList.add(0, "Please Select");
        cancelList = new ArrayList<>();

        pro_LIst = new ArrayList<>();
        VocModel vocModel = new VocModel();
        vocModel.setDetails("Please Select");
        pro_LIst.add(0, vocModel);

        solList = new ArrayList<>();
        SolutionModel solutionModel = new SolutionModel();
        solutionModel.setSolution("Please Select");
        solList.add(0, solutionModel);

        alert = new ProgressDialog(LithiumEdit.this);


        YNList.add(0, "Please Select");
        YNList.add("Yes");
        YNList.add("No");

        ArrayAdapter<String> warrantyVoidAdapter = new ArrayAdapter<>(this, R.layout.spinnertext, YNList);
        warrantyVoidAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        warranty_void_Spinner.setAdapter(warrantyVoidAdapter);

        warrantyReasonList = new ArrayList<>();
        warrantyReasonList.add("Please Select");

        ArrayAdapter warrantyReasonAdapter = new ArrayAdapter(this, R.layout.spinnertext1, warrantyReasonList);
        warrantyReasonAdapter.setDropDownViewResource(R.layout.spinnertext);
        warranty_void_reason_Spinner.setAdapter(warrantyReasonAdapter);

        dopApproveTxtView.setText(Html.fromHtml("<u>Approve</u>"));

        ArrayAdapter<String> amcCollectedAdapter = new ArrayAdapter<>(this, R.layout.spinnertext, YNList);
        amcCollectedAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        amcCollectedSpinner.setAdapter(amcCollectedAdapter);

        pd = new ProgressDialog(this);
        pd.setMessage("Please wait...");
        pd.setCancelable(false);
        pd.setIndeterminate(false);

        reasonAd = new ArrayAdapter<>(this, R.layout.spinnertext, reasonList);
        reasonAd.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        reason_sp.setAdapter(reasonAd);

        folder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).getAbsolutePath() + "/Microtek Image");
        if (!folder.exists()) {
            folder.mkdir();
        }

        repairStatusList = new ArrayList<>();
        RepairStatusModel repairStatusModel = new RepairStatusModel();
        repairStatusModel.setStatus("Please Select");
        repairStatusModel.setStatus_id("");
        repairStatusList.add(0, repairStatusModel);

        SimpleDateFormat sdf = new SimpleDateFormat("ddMMyyyyHHmmss");
        String imageDate = sdf.format(new Date());
        String newPicFile = job1;
        out.println("JOBNOIS2: " + job1);
        PATH = folder.getAbsolutePath() + File.separator + imageDate + newPicFile;


        binding.radioUpi.setChecked(true);
        binding.radioGroup.check(binding.radioUpi.getId());


    }

    private void initLauncher() {

        tranLaunchertst  = registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
            if (success) {
                tansaction_image_view.setImageURI(transcationUri);
                viewModel.createEncodedString(this, CGName.TRANSACTION, transcationUri);
            }
        });

        galleryLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {

                // This is your image URI from gallery
                tansaction_image_view.setImageURI(uri);

                // Process however you need
                viewModel.createEncodedString(this, CGName.TRANSACTION, uri);
            }
        });

        chequeLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result-> {

            if (result.getResultCode() == Activity.RESULT_OK) {

                Uri uri = result.getData()==null? chequeUri:(chequeUri = result.getData().getData());

                cheque_image_view.setImageURI(uri);

                viewModel.createEncodedString(this, CGName.CHEQUE,uri);

            }

        });

    }

    private Uri transcationUri,chequeUri;
    private ActivityResultLauncher<Intent> tranLauncher,chequeLauncher;
    private ActivityResultLauncher<Uri> tranLaunchertst;
    private String  calulation_source="",  primary_sale_date="", checkAgiing="",origin="", manufacturing_date="", secondary_sale_date="", tertiary_sale_date="";


    private void editDetails(EditCustomer editType){

        Bundle bundle = new Bundle ();

        bundle.putString("doc_no",complaintMasterModel.getJob_no());
        bundle.putString("customer_id",complaintMasterModel.getCust_id());
        bundle.putString("type","JOB");
        bundle.putString("eid",sharedPrefs.getEngId());

        if(editType.equals(EditCustomer.NAME)){

            bundle.putString("EDIT_TO",EditCustomer.NAME.name());
            bundle.putString("old",binding.NAME1.getText().toString());
            bundle.putBoolean("Reg",false);

            EditAlert addressEditAlert1 = new EditAlert();
            addressEditAlert1.setEditListener(this);
            addressEditAlert1.show(getFragmentManager(),"");
            addressEditAlert1.setArguments(bundle);

        }
        else if(editType.equals(EditCustomer.REGISTER)){
            bundle.putString("job",complaintMasterModel.getJob_no());
            bundle.putString("mob",complaintMasterModel.getContact_no());
            bundle.putString("from","PE");
            CusDetailsFromMobileAlert addressEditAlert1 = new CusDetailsFromMobileAlert();
            addressEditAlert1.setListener(this);
            addressEditAlert1.show(getFragmentManager(),"");
            addressEditAlert1.setArguments(bundle);
        }
        else if(editType.equals(EditCustomer.ADDRESS)){

            bundle.putString("EDIT_TO",EditCustomer.ADDRESS.name());
            bundle.putString("old",complaintMasterModel.getAddress1());
            bundle.putBoolean("Reg",false);

            EditAlert addressEditAlert1 = new EditAlert();
            addressEditAlert1.setEditListener(this);
            addressEditAlert1.show(getFragmentManager(),"");
            addressEditAlert1.setArguments(bundle);
        }

    }



    private void getCloseJsonTest() {

        JSONObject closeJsonObject = null;

        try
        {

            closeJsonObject = getCompaintBaseJson();

            String random =  Utils.generateUnixTimestamp();
            closeJsonObject.put("unique_flag",random);

            Log.d("TAGGGGGGGG","random= "+random);

            JSONObject paymentJson = createJson(repairStatusId,closeJsonObject);

            if(paymentJson!=null){

                JSONObject jsonObject = new JSONObject();
                JSONArray saveJson = new JSONArray().put(closeJsonObject);
                jsonObject.put("job_no",job1);
                jsonObject.put("order_amt",binding.totalAmtText.getText().toString());
                jsonObject.put("cust_id",complaintMasterModel.getCust_id());
                jsonObject.put("cust_mobile",complaintMasterModel.getContact_no());
                jsonObject.put("job_detail_json",saveJson);

                String data =  jsonObject.toString();

                byte[] bytes = hexToBytes(sharedPrefs.getAppToken());

                String encodedJson = CryptoUtils.encryptAES(data,bytes);

                DataSingletonJson.getInstance().setSaveArray(encodedJson);

                upiPayment();

            }
            else{
                Toast.makeText(this, "Invalid Payment Details: Try with another Details", Toast.LENGTH_SHORT).show();
            }

        }
        catch (Exception e) {  Toast.makeText(this, "Invalid Payment Details Catch:"+e.getMessage(), Toast.LENGTH_SHORT).show(); }

    }

    public static byte[] hexToBytes(String hex) {
        byte[] result = new byte[hex.length() / 2];
        for (int i = 0; i < hex.length(); i += 2) {
            result[i / 2] = (byte) Integer.parseInt(hex.substring(i, i + 2), 16);
        }
        return result;
    }

    private void punchButtonAction(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {

                requestPermissions(permsLocation, permsRequestCodeLocationPunch);

            } catch (Exception e) {
                Log.d("TAG", "Exception Punch In API:" + e.getMessage());
            }
        } else {
            if (NetUtils.checkConnection(getApplicationContext())) {
                pd.show();
                gpsTracker.checkLocationSettings();
                flagCanUpdatePunchLocation = true;

                new Handler().postDelayed(() -> {
                    if (pd.isShowing()) {
                        pd.dismiss();

                        HashMap<String, String> hashMap = new HashMap<>();
                        JSONObject jsonObject = new JSONObject();
                        try {
                            jsonObject.put("job_no", complaintMasterModel.getJob_no());
                            jsonObject.put("eng_id", sharedPrefs.getEngId());
                            jsonObject.put("punch_latitude", punchLat);
                            jsonObject.put("punch_longitude", punchLon);
                            jsonObject.put("punch_address", jobLocationStringPunch);
                            jsonObject.put("punch_date", realTimePunchDate);
                            jsonObject.put("punch_time", realTimePunchTime);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        hashMap.put("punchJSON", jsonObject.toString());


                    }
                }, 10000);
            } else {
                Toast.makeText(getApplicationContext(), "Please turn on internet", Toast.LENGTH_LONG).show();
            }
        }
    }



    private void repairSaveBtnVisibility(boolean visible){
        if(visible){
            binding.btnNextRepair.setVisibility(VISIBLE);
            binding.btnPbRepair.setVisibility(GONE);
        }else{
            binding.btnNextRepair.setVisibility(GONE);
            binding.btnPbRepair.setVisibility(VISIBLE);
        }

    }

    private Map<String,String> dummySerialMap = new HashMap<>();
    private void initListener() {

        binding.ltyVisualInsp.spinnerSOCStatus.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Called before the text changes
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Called as the text is changing
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Called after the text has changed
                String currentText = s.toString();
                if(!currentText.isEmpty() && Integer.parseInt(currentText)>100){
                    Toast.makeText(LithiumEdit.this, " Invalid SOC%. Enter a value from 0 - 100.", Toast.LENGTH_SHORT).show();
                    binding.ltyVisualInsp.spinnerSOCStatus.getText().clear();
                }
            }
        });

        binding.ltyChargerMet.tvLTemp.addTextChangedListener(new TextWatcher() {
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

        binding.ltyChargerMet.btnBeforeCharging.setOnClickListener(v ->{
            Intent intent;

            if(complaintMasterModel.getInitial_btr().equalsIgnoreCase("D")){
                intent = new Intent(this, VisualInspectionView.class);
            }
            else{
                intent = new Intent(this, VisualInspectionEditSave.class);
            }
            intent.putExtra("btn","starting");
            intent.putExtra("MetStatus",binding.ltyChargerMet.spinnerMETESSInstalled.getSelectedItem().toString());
            intent.putExtra("job_no",job1);
            intent.putExtra("job_type",getResources().getString(R.string.jobTypeLithium));
            startActivityForResult(intent, 10001);
        });

        binding.ltyChargerMet.btnAfterCharging.setOnClickListener(v -> {

            Intent intent;
            if(complaintMasterModel.getFinal_btr().equalsIgnoreCase("D")) {
                intent = new Intent(this, VisualInspectionView.class);
            }
            else {
                intent = new Intent(this, VisualInspectionEditSave.class);
            }
            intent.putExtra("btn", "After");
            intent.putExtra("MetStatus",binding.ltyChargerMet.spinnerMETESSInstalled.getSelectedItem().toString());
            intent.putExtra("job_no", job1);
            intent.putExtra("job_type", getResources().getString(R.string.jobTypeLithium));
            startActivityForResult(intent, 10002);

        });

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
            String pin = binding.pincodeEd.getText().toString().trim();

            if(pin.isEmpty()){
                Toast.makeText(this, "Pincode can't be empty", Toast.LENGTH_SHORT).show();
            }else if(pin.length()!=6){
                Toast.makeText(this, "Invalid Pincode length shoulb be 6", Toast.LENGTH_SHORT).show();
            }else{
                viewModel.fetchLocationByPincode(pin);
            }
        });

        binding.btnSavePincode.setOnClickListener(v -> {
            String pin = binding.pincodeEd.getText().toString().trim();

            if (pin.isEmpty()){
                Toast.makeText(this, "Pincode can't be empty", Toast.LENGTH_SHORT).show();
            }else if (pin.length()!=6){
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

        binding.gstConfirm.setOnClickListener(v -> {

            if(binding.gstEd.getText().length()!=15 || !gstDetailsFlag){
                Toast.makeText(LithiumEdit.this, "Invalid GST No...", Toast.LENGTH_SHORT).show();
            }
            else if(binding.NAME1.getText().toString().isEmpty() || binding.address1.getText().toString().isEmpty() || binding.stateLayout.customerCity.getText().toString().isEmpty()){
                Toast.makeText(LithiumEdit.this, "Invalid GST Details: verify name,address,city", Toast.LENGTH_SHORT).show();
            }
            else if(binding.gstAddressLty.getVisibility()==VISIBLE && binding.gstAddressSpinner.getSelectedItemPosition()==0){
                Toast.makeText(LithiumEdit.this, "Please Select GST Address First..", Toast.LENGTH_SHORT).show();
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
                            binding.gstEd.getText().toString(),
                            gstDetailsList.get(0),
                            // gstDetailsList.get(1),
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

        binding.gstEd.addTextChangedListener(new TextWatcher() {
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

        binding.dopayment.setOnClickListener(view -> {

            if(paymentItemJsonIsValid()){
                getCloseJsonTest();
            }

        });

        binding.otherImgEdit.setOnClickListener(view -> {
            if (punchTime == null ||
                    punchTime.isEmpty() ||
                    "00:00:00".equals(punchTime)) {
                punchIn();

            }else {
                Intent i = new Intent(LithiumEdit.this, SerialValidationActivity.class);
                i.putExtra("status", complaintMasterModel.getStatus());
                i.putExtra("id", complaintMasterModel.getJob_no());
                i.putExtra("serial_no", complaintMasterModel.getSerial_no());
                startActivityForResult(i, Constant.RETURN_PENDING_LIST);
            }
        });

        findViewById(R.id.toolbar_back).setOnClickListener(view -> onBackPressed());

        findViewById(R.id.btn_telephonice_resolved).setOnClickListener(v->{
            if(!invalideNameAddress()){
                Intent intent =new Intent(this, TelephonicResolved.class);
                intent.putExtra("jobNo",job1);
                intent.putExtra("typeBtr","false");
                startActivityForResult(intent,Constant.TELEPHONIC_RESOLVED);
            }else{
                showResponse("Please Edit Customer Detail First : Name and Address ");
            }

        });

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

        reject.setOnClickListener(v -> onBackPressed());

        punchIn.setOnClickListener(view -> {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                try {

                    requestPermissions(permsLocation, permsRequestCodeLocationPunch);

                } catch (Exception e) {
                    Log.d("TAG", "Exception Punch In API:" + e.getMessage());
                }
            } else {
                if (NetUtils.checkConnection(getApplicationContext())) {
                    pd.show();
                    gpsTracker.checkLocationSettings();
                    flagCanUpdatePunchLocation = true;

                    new Handler().postDelayed(() -> {
                        if (pd.isShowing()) {
                            pd.dismiss();

                            HashMap<String, String> hashMap = new HashMap<>();
                            JSONObject jsonObject = new JSONObject();
                            try {
                                jsonObject.put("job_no", complaintMasterModel.getJob_no());
                                jsonObject.put("eng_id", sharedPrefs.getEngId());
                                jsonObject.put("punch_latitude", punchLat);
                                jsonObject.put("punch_longitude", punchLon);
                                jsonObject.put("punch_address", jobLocationStringPunch);
                                jsonObject.put("punch_date", realTimePunchDate);
                                jsonObject.put("punch_time", realTimePunchTime);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            hashMap.put("punchJSON", jsonObject.toString());


                        }
                    }, 10000);
                } else {
                    Toast.makeText(getApplicationContext(), "Please turn on internet", Toast.LENGTH_LONG).show();
                }
            }

        });

        imageView_GL1.setOnClickListener(v -> gallary1());

        imageView_GL2.setOnClickListener(v -> gallary2());

        imageView_serial_GL.setOnClickListener(v -> gallarySerial());

        imageView_signature_GL.setOnClickListener(v -> gallarySignature());

        dopApproveTxtView.setOnClickListener(v -> {
            pDialog.show();
            if (serialNumberSRCIV.getDrawable() == null && flagSerialNumberImageMandatory) {
                pDialog.dismiss();
                showResponse("Serial Number Image Mandatory");
            } else {
                pDialog.dismiss();
                dopApproveTxtView.setTextColor(getResources().getColor(R.color.colorApp));
                postDOPValidationData();
            }
        });

        refreshWarrantyStatusForDop.setOnClickListener(v -> {
            refreshWarrantyStatusForDop.setTextColor(getResources().getColor(R.color.colorApp));
            getDOPStatus();
        });

        serialNumberClickIV.setOnClickListener((View v) -> com3());
        serialNumberSRCIV.setOnClickListener((View v) -> imageview3());
        bt_get_location.setOnClickListener((View v) -> attendence_statusLoc());

        String directoryName = CGUtils.Companion.directoryName();


        tansaction_image.setOnClickListener(v -> {

            String fileName = CGUtils.Companion.appFileName(CGName.TRANSACTION,job1);

            DataSingleton.getInstance().filePathMap.put(CGName.TRANSACTION,fileName);

            File file = CGUtils.Companion.getFile(directoryName,fileName);

            DataSingleton.getInstance().fileMap.put(CGName.TRANSACTION,file);

            Log.d("tttttt","Take Pic From Camera Path: "+ fileName);

            transcationUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".provider",
                    file
            );

            tranLaunchertst.launch(transcationUri);

        });

        tansaction_image_GL.setOnClickListener(v -> {
            String fileName = CGUtils.Companion.appFileName(CGName.TRANSACTION,job1);
            DataSingleton.getInstance().filePathMap.put(CGName.TRANSACTION,"");
            DataSingleton.getInstance().filePathMap.put(CGName.TRANSACTION,fileName);

            galleryLauncher.launch("image/*");
        });


        cheque_image.setOnClickListener(v -> {

            String fileName = CGUtils.Companion.appFileName(CGName.CHEQUE,job1);

            File file = CGUtils.Companion.getFile(directoryName,fileName);

            DataSingleton.getInstance().fileMap.put(CGName.CHEQUE,file);

            chequeUri = new TakePicture(LithiumEdit.this, chequeLauncher).fromCamera(file);

        });

        cheque_image_GL.setOnClickListener(v -> {
            DataSingleton.getInstance().fileMap.put(CGName.CHEQUE,null);
            new TakePicture(LithiumEdit.this, chequeLauncher).fromGallery();
        });

        addFaultButton.setOnClickListener(view -> {

            if(!partConsaptionAllValidation(true)){
                return ;
            }

            if(clickImage) {
                if(partConsumeImage.length() < child_layout_fault.getChildCount()) {
                    Toast.makeText(LithiumEdit.this, "Please first click image", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            else if(oldSerialLinLay.getVisibility() == VISIBLE) {

                if(oldSerialInput.getText().toString().isEmpty()) {
                    Toast.makeText(LithiumEdit.this, "Please enter old serail no", Toast.LENGTH_SHORT).show();
                    return;
                }
                else if(clickImage1) {
                    if(oldSerailImage.length() < child_layout_fault.getChildCount()) {
                        Toast.makeText(LithiumEdit.this, "Please first click old serail image", Toast.LENGTH_SHORT).show();
                        return;
                    }
                }

                oldSerialInput.setEnabled(false);

            }


            if (child_layout_fault.getChildCount() < 20) {
                oldBTCLength = -1;
                newBTCLength = -1;
                newVerifyLength = -1;
                oldVerifyLength = -1;

                addChildView();
            }
            else {
                Toast.makeText(this, "You can not add more then 20 repair detail", Toast.LENGTH_SHORT).show();
            }


        });

        removeFaultButton.setOnClickListener(v -> {

            if (child_layout_fault.getChildCount() > 1) {

                Integer layout = child_layout_fault.getChildCount();
                String partcode = layoutPartCodeMap.get(layout);
                partChanged(partcode);
                layoutPartCodeMap.remove(layout);

                child_layout_fault.removeViewAt(child_layout_fault.getChildCount() - 1);

                try {
                    partConsumedList.remove(partConsumedList.size() - 1);
                } catch(Exception e){
                    Log.d("TAG", "removeFaultButton: "+e.getMessage());
                }

                View faultView = child_layout_fault.getChildAt(child_layout_fault.getChildCount() - 1);
                LinearLayout faultypart_return_layout = faultView.findViewById(R.id.faulty_part_return_layout);

                Spinner faultypart_return_Spinner = faultView.findViewById(R.id.faulty_part_return_Spinner);
                Spinner problemObser = faultView.findViewById(R.id.probObserSpinner);
                Spinner solutionGiven = faultView.findViewById(R.id.solGivenSpinner);
                Spinner partConsume = faultView.findViewById(R.id.partSpinner);
                Spinner customer_faultySppiner = faultView.findViewById(R.id.customer_faultySpinner);
                SearchableSpinner customer_faultyPartSpinner = faultView.findViewById(R.id.customer_faultyPartSpinner);

                LinearLayout oldSerialLinLay = faultView.findViewById(R.id.oldSerialLinLay);
                EditText oldSerialTxt = faultView.findViewById(R.id.old_serial_txt);

                if(viewModel.isWMSBuild() && oldSerialLinLay.getVisibility()==VISIBLE && dummySerialMap.containsKey(oldSerialTxt.getText().toString()) ){
                    try{
                        dummySerialMap.remove(oldSerialTxt.getText().toString(),"Y");
                    }catch (Exception ee){}
                }

                problemObser.setEnabled(true);
                solutionGiven.setEnabled(true);
                partConsume.setEnabled(true);
                customer_faultySppiner.setEnabled(true);



                if (faultypart_return_layout.getVisibility() == VISIBLE) {
                    faultypart_return_Spinner.setEnabled(true);
                }

                if (customer_faultySppiner.getSelectedItemPosition() == 2) {
                    customer_faultyPartSpinner.setEnabled(true);
                }

                clickImage = false;
                clickImage1 = false;
                p_ConsumeImage = false;
                oldSerailQrcode = false;

                try {
                    partConsumeImage.remove(child_layout_fault.getChildCount());
                } catch (Exception e) {
                    Log.d("TAG", "removeFaultButton: " + e.getMessage());
                }

                setTotalAmount();

            } else {
                Toast.makeText(this, "Please select atleast 1 detail", Toast.LENGTH_SHORT).show();
            }
        });

        txtcontact.setOnClickListener((View v) -> {
            try {
                registerReceiver(callDurationReceiver, filter);
            } catch (Exception e) {
                e.printStackTrace();
            }

            String Number ="";

            if(complaintMasterModel.getUse_alt_no().equalsIgnoreCase("Yes") && !complaintMasterModel.getAlternate_contact().isEmpty()){
                callDuration = complaintMasterModel.getAlternate_contact();
                Number = complaintMasterModel.getAlternate_contact();
            }else{
                callDuration = txtcontact.getText().toString();
                Number = txtcontact.getText().toString();
            }

            LithiumEdit.callsave = 1;
            DialerHelper.open(LithiumEdit.this, Number);

        });

        edit.setOnClickListener(this);
        preview_btn.setOnClickListener(this);

        battery_makeSpinner.setOnItemSelectedListener(new OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (i != 0 && getSpinnerSelectedItem(battery_makeSpinner).equalsIgnoreCase("Others") && "10".equalsIgnoreCase(repairStatusId)) {
                    battery_otherLay.setVisibility(VISIBLE);
                }
                else {
                    battery_otherLay.setVisibility(GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
                battery_otherLay.setVisibility(GONE);
            }

        });

        sendPayLinkBtn.setOnClickListener(v -> {
            pd.show();
            new Handler().postDelayed(() -> pd.dismiss(),1000);
            dataSyncService.getMethod(BASE_URL+WebApi.PAY_LINK_POST + complaintMasterModel.getContact_no() + "&jobNo=" + complaintMasterModel.getJob_no() + "&amt=" + received_amount.getText().toString(), 19);
        });

        captureSignatureImageView.setOnClickListener((View view) -> {
            fileSignature = getOutputMediaFile("_signature");
            if (fileSignature != null) {
                Intent intent = new Intent(LithiumEdit.this, CustomerSignatureActivity.class);
                intent.putExtra("signatureImagePath", fileSignature.getAbsolutePath());
                startActivityForResult(intent, 200);
            }
        });

        captureImage.setOnLongClickListener(this);
        captureImage1.setOnLongClickListener(this);
//        captureImage2.setOnLongClickListener(this);

        SAVE.setOnClickListener(this);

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
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Customer Details"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Product/Problem Details"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Repair Action"));

        tabStrip.getChildAt(2).setEnabled(true);

        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (complaintMasterModel == null) {
                    Toast.makeText(LithiumEdit.this,
                            "Please wait, data is loading...",
                            Toast.LENGTH_SHORT).show();

                    binding.tabLayout.selectTab(binding.tabLayout.getTabAt(0));
                    return;
                }
                if (tab.getPosition() == 1 || tab.getPosition() == 2) {

                    if (!validateCustomerDetails()) {
                        binding.tabLayout.selectTab(binding.tabLayout.getTabAt(0));
                        return;
                    }
                }

                if (binding.whatsAppSpinnerLty2.getVisibility() == VISIBLE  && complaintMasterModel.getWhatsapp_no().isEmpty() && tab.getPosition() == 2){
                    binding.tabLayout.selectTab(binding.tabLayout.getTabAt(1));
                    Toast.makeText(LithiumEdit.this, "Please save WhatsApp Number", Toast.LENGTH_SHORT).show();
                    return ;
                }

                binding.customerLayout.setVisibility(GONE);
                binding.productLayout.setVisibility(GONE);
                binding.repairLayout.setVisibility(GONE);

                switch (tab.getPosition()) {
                    case 0:
                        binding.customerLayout.setVisibility(VISIBLE);
                        break;
                    case 1:
                        binding.productLayout.setVisibility(VISIBLE);
                        productSaveFlag();
                        break;
                    case 2:
                        binding.repairLayout.setVisibility(VISIBLE);
                        break;
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        binding.btnNext.setOnClickListener(view -> {
            if (punchTime == null ||
                    punchTime.isEmpty() ||
                    "00:00:00".equals(punchTime)) {
                punchButtonAction();
            }else if (validateCustomerDetails()) {
                binding.productLayout.setVisibility(View.VISIBLE);
                binding.customerLayout.setVisibility(View.GONE);
                binding.tabLayout.selectTab(binding.tabLayout.getTabAt(1));
            }
        });

        binding.btnPreProduct.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.productLayout.setVisibility(GONE);
                binding.customerLayout.setVisibility(VISIBLE);
                binding.tabLayout.selectTab(binding.tabLayout.getTabAt(0));

            }
        });

        binding.btnPunchIn.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                if (punchTime == null ||
                        punchTime.isEmpty() ||
                        "00:00:00".equals(punchTime)) {
                    punchButtonAction();

                }
            }
        });

        binding.btnNextProduct.setOnClickListener(view -> {

            if (binding.whatsAppSpinnerLty2.getVisibility() == VISIBLE  && complaintMasterModel.getWhatsapp_no().isEmpty()){
                Toast.makeText(this, "Please save WhatsApp Number", Toast.LENGTH_SHORT).show();
                return ;
            }

            if ("Y".equalsIgnoreCase(complaintMasterModel.getPro_upd_flag())) {
                binding.repairLayout.setVisibility(View.VISIBLE);
                binding.productLayout.setVisibility(View.GONE);
                binding.previewBtn.setVisibility(View.GONE);
                tabStrip.getChildAt(2).setEnabled(true);
                binding.tabLayout.selectTab(binding.tabLayout.getTabAt(2));
                return;
            }
            if (validateProductDetails()) {

                saveComplaintProductApi();
            }
        });

        binding.btnPreRepair.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.repairLayout.setVisibility(GONE);
                binding.productLayout.setVisibility(VISIBLE);
                binding.tabLayout.selectTab(binding.tabLayout.getTabAt(1));
                productSaveFlag();
            }
        });

        binding.btnNextRepair.setOnClickListener(view -> {

            repairSaveBtnVisibility(false);

            if(repairStatusId.equalsIgnoreCase("10") && paylay.getVisibility()==VISIBLE && viewModel.isPaymentBuild() && !isPaymentDoneCheck() && !paymentRadioBtns()){
                viewModel.saveValidation(complaintMasterModel.getJob_no());
            }
            else{

                if (validateRepairDetails()){
                    saveRepairProductApi();
                }
                else{
                    repairSaveBtnVisibility(true);
                }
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

    private void productSaveFlag() {
        if (complaintMasterModel == null) {
            return;
        }

        if (punchTime == null ||
                punchTime.isEmpty() ||
                "00:00:00".equals(punchTime)) {

            binding.btnPunchIn.setVisibility(View.VISIBLE);
            binding.btnNextProduct.setVisibility(View.GONE);
            binding.btnPreProduct.setVisibility(GONE);

            tabStrip.getChildAt(2).setEnabled(false);
            return;
        }

        binding.btnPunchIn.setVisibility(View.GONE);
        binding.btnNextProduct.setVisibility(View.VISIBLE);
        binding.btnPreProduct.setVisibility(VISIBLE);

        if ("Y".equalsIgnoreCase(complaintMasterModel.getPro_upd_flag())) {
            binding.btnNextProduct.setText("Next");
            tabStrip.getChildAt(2).setEnabled(true);
           /* binding.alert.setEnabled(false);
            binding.alert.setAlpha(0.5f);
            binding.otherImgEdit.setEnabled(false);
            binding.otherImgEdit.setAlpha(0.5f);*/
            binding.btnNextRepair.setVisibility(VISIBLE);
        } else {
            binding.btnNextProduct.setText("Save");
         //   tabStrip.getChildAt(2).setEnabled(false);
            tabStrip.getChildAt(2).setEnabled(true);
            binding.btnNextRepair.setVisibility(GONE);

        }
    }

    void upiPayment() {

        Intent intent = new Intent(LithiumEdit.this, DoPaymentPreview.class);
        intent.putExtra("name",binding.NAME1.getText().toString());
        intent.putExtra("mobile",complaintMasterModel.getContact_no());
        intent.putExtra("jobNo",job1);
        intent.putExtra("paymentMode",checkPaymentRadioBtn);
        intent.putExtra("customerId",complaintMasterModel.getCust_id());
        intent.putExtra("total_amt",binding.totalAmtText.getText().toString());
        intent.putExtra("additional_amt",binding.serviceChargeEdt.getText().toString());

        startActivityForResult(intent,Constant.PENDING_RETURN); //@kajalTesting18
    }

    private void addChildView() {

        if (child_layout_fault.getChildCount() > 0) {

            View faultView = child_layout_fault.getChildAt(child_layout_fault.getChildCount()-1);

            if(validationFailed(faultView)){
                return;
            }

            partReplacedPrevLtyEnable(false,faultView);

            addViewForFault();

        }
    }

    private boolean validationFailed(View faultView) {

        LinearLayout faultypart_return_layout = faultView.findViewById(R.id.faulty_part_return_layout);
        Spinner faultypart_return_Spinner = faultView.findViewById(R.id.faulty_part_return_Spinner);
        Spinner problemObser = faultView.findViewById(R.id.probObserSpinner);
        Spinner solutionGiven = faultView.findViewById(R.id.solGivenSpinner);
        LinearLayout solutionGivenLty = faultView.findViewById(R.id.solutionGivenLty);
        LinearLayout ll_autocompleate = faultView.findViewById(R.id.ll_autocompleate);
        LinearLayout pcbRepairableLay = faultView.findViewById(R.id.pcbRepairableLay);
        Spinner pcb_repairSpinner = faultView.findViewById(R.id.pcb_repairSpinner);
        Spinner customer_faultySppiner = faultView.findViewById(R.id.customer_faultySpinner);
        Spinner customer_faultyPartSpinner = faultView.findViewById(R.id.customer_faultyPartSpinner);

        LinearLayout qtyLinLay = faultView.findViewById(R.id.qtyLinLay);
        Spinner partConsume = faultView.findViewById(R.id.partSpinner);
        EditText newSerial = faultView.findViewById(R.id.new_serial_txt);
        EditText oldSerial = faultView.findViewById(R.id.old_serial_txt);
        EditText partcodename_fault = faultView.findViewById(R.id.partcodename_fault);
        EditText quantityEditText1 = faultView.findViewById(R.id.quantityEditText);

        if (stockList1.isEmpty()) {
            Toast.makeText(LithiumEdit.this, "Part is not found user inventory is empty", Toast.LENGTH_SHORT).show();
            return true;
        }else if (problemObser.getSelectedItemPosition() == 0) {
            Toast.makeText(LithiumEdit.this, "Please select problem observed", Toast.LENGTH_SHORT).show();
            return true;
        } else if(solutionGivenLty.getVisibility()==VISIBLE && solutionGiven.getSelectedItemPosition() == 0) {
            Toast.makeText(LithiumEdit.this, "Please select solution given", Toast.LENGTH_SHORT).show();
            return true;
        } else if (qtyLinLay.getVisibility() == VISIBLE && customer_faultySppiner.getSelectedItemPosition() == 0) {
            Toast.makeText(LithiumEdit.this, "Please select  customer faulty", Toast.LENGTH_SHORT).show();
            return true;
        } else if (customer_faultySppiner.getSelectedItemPosition() == 2 && customer_faultyPartSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(LithiumEdit.this, "Please select receving customer faulty", Toast.LENGTH_SHORT).show();
            return true;
        } else if (faultypart_return_layout.getVisibility() == VISIBLE && faultypart_return_Spinner.getSelectedItemPosition() == 0) {
            Toast.makeText(LithiumEdit.this, "Please select faulty return", Toast.LENGTH_SHORT).show();
            return true;
        } else if (solList.get(solutionGiven.getSelectedItemPosition()).getPart_replace().equals("Y") && partConsume.getSelectedItemPosition() == 0) {
            Toast.makeText(LithiumEdit.this, "Please select part", Toast.LENGTH_SHORT).show();
            return true;
        } else if (stockList1.get(partConsume.getSelectedItemPosition()).getPartSerial().equals("Y") && newSerial.getText().length() < 10) {
            Toast.makeText(LithiumEdit.this, "Please enter new serial", Toast.LENGTH_SHORT).show();
            return true;
        } else if (stockList1.get(partConsume.getSelectedItemPosition()).getPartSerial().equals("Y") && oldSerial.getText().length() < 10) {
            Toast.makeText(LithiumEdit.this, "Please enter old serial", Toast.LENGTH_SHORT).show();
            return true;
        } else if (stockList1.get(partConsume.getSelectedItemPosition()).getPartSerial().equals("Y") && partcodename_fault.getText().toString().length() < 0) {
            Toast.makeText(LithiumEdit.this, "Please enter partcode serial no minimum 10 digit", Toast.LENGTH_SHORT).show();
            return true;
        } else if ((quantityEditText1.getText().toString().isEmpty() || quantityEditText1.getText().toString().equals("0")) && qtyLinLay.getVisibility() == VISIBLE) {
            Toast.makeText(LithiumEdit.this, "Please enter minimum qty 1", Toast.LENGTH_SHORT).show();
            return true;
        }
        else if (pcbRepairableLay.getVisibility() == VISIBLE && pcb_repairSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(LithiumEdit.this, "Please select faulty part repairable", Toast.LENGTH_SHORT).show();
            return true;
        }

        return false;
    }

    private void partReplacedPrevLtyEnable(boolean b, View faultView) {

        Spinner customer_faultySppiner = faultView.findViewById(R.id.customer_faultySpinner);
        pcb_repairSpinner = faultView.findViewById(R.id.pcb_repairSpinner);

        partcodename_fault = faultView.findViewById(R.id.partcodename_fault);

        if(b){
            faultView.findViewById(R.id.probObserSpinner).setEnabled(true);
            faultView.findViewById(R.id.solGivenSpinner).setEnabled(true);
            faultView.findViewById(R.id.partSpinner).setEnabled(true);
            faultView.findViewById(R.id.quantityEditText).setEnabled(true);
            faultView.findViewById(R.id.quantityEditText).setClickable(true);
            pcb_repairSpinner.setEnabled(true);
            partcodename_fault.setEnabled(true);
            partcodename_fault.setClickable(true);
            faultView.findViewById(R.id.customer_faultySpinner).setEnabled(true);
            if (faultView.findViewById(R.id.faulty_part_return_layout).getVisibility() == VISIBLE) {
                faultView.findViewById(R.id.faulty_part_return_Spinner).setEnabled(true);
            }
            if (customer_faultySppiner.getSelectedItemPosition() == 2) {
                faultView.findViewById(R.id.customer_faultyPartSpinner).setEnabled(true);
            }
        }
        else
        {

            faultView.findViewById(R.id.probObserSpinner).setEnabled(false);
            faultView.findViewById(R.id.solGivenSpinner).setEnabled(false);
            faultView.findViewById(R.id.partSpinner).setEnabled(false);
            faultView.findViewById(R.id.quantityEditText).setEnabled(false);
            faultView.findViewById(R.id.quantityEditText).setClickable(false);

            pcb_repairSpinner.setEnabled(false);
            partcodename_fault.setEnabled(false);
            partcodename_fault.setClickable(false);

            faultView.findViewById(R.id.customer_faultySpinner).setEnabled(false);
            if (faultView.findViewById(R.id.faulty_part_return_layout).getVisibility() == VISIBLE) {
                faultView.findViewById(R.id.faulty_part_return_Spinner).setEnabled(false);
            }
            if (customer_faultySppiner.getSelectedItemPosition() == 2) {
                faultView.findViewById(R.id.customer_faultyPartSpinner).setEnabled(false);
            }
        }
    }

    private List<PartQuotationModel> partQuotationList = new ArrayList<>();


    private  void setbankNameAdapter(List<BankNameModel> bankNameModelList){
        ArrayAdapter<BankNameModel> bankNameAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, bankNameModelList);
        bankNameAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.bankNameSpinner.setAdapter(bankNameAdapter);
    }

    private boolean ispaymentStatusSuccessful = false;
    private boolean paymentTypeIsCard = false;
    private String totalAmtOnPayment = "";

    /* Live COde*/


    private void gstDialogBox(){

        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setTitle("Invalid GST No.");
        builder.setCancelable(false);
        builder.setMessage("Please check your name. Do you want to clear or re-enter?");

        builder.setPositiveButton("Clear", (dialog, which) -> {
            setUserDetails(true);
            dialog.dismiss();
        });


    /*   builder.setNegativeButton("Re-enter", (dialog, which) -> {
           dialog.dismiss();
       });*/


        builder.setNeutralButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private final ArrayList<String> gstDetailsList = new ArrayList<>();

    private boolean gstDetailsFlag = false;

    private boolean billGstDetailsFlag = false;

    private boolean billPhoneFlag = false;

    private void scanBtnVisibilty(Button btn ,boolean b) {
        if(b){
            btn.setVisibility(VISIBLE);
        }else{
            btn.setVisibility(GONE);
        }
    }

    private void initObserver() {

        viewModel.saveValidationLiveData.observe(this, paymentModel -> {

            int selectedId = binding.radioGroup.getCheckedRadioButtonId();

            if (selectedId != -1) {

                RadioButton selectedRadioButton = findViewById(selectedId);
                String selectedText = selectedRadioButton.getText().toString();

                if(paymentModel!=null && !paymentModel.isEmpty()) {

                    if("CHARGED".equalsIgnoreCase(paymentModel.get(0).getPaymentStatus()) && !paymentRadioBtns()) {
                        Toast.makeText(this, "Payment is done, selected wrong method:"+selectedText, Toast.LENGTH_SHORT).show();
                        repairSaveBtnVisibility(true);
                    }
                    else {
                        if (validateRepairDetails()){
                            saveRepairProductApi();
                        }
                        else{
                            repairSaveBtnVisibility(true);
                        }
                    }
                }
                else {

                    if (validateRepairDetails()){
                        saveRepairProductApi();
                    }
                    else{
                        repairSaveBtnVisibility(true);
                    }
                }

            }
            else {
                Toast.makeText(LithiumEdit.this, "Please select an option", Toast.LENGTH_SHORT).show();
                repairSaveBtnVisibility(true);
            }


        });

        viewModel.dummySerialNumberLiveData.observe(this, dummySerialModel -> {


            if (dummySerialModel != null) {

                int i = dummySerialModel.getChildPos();

                checkChildLayoutFaultyQt(dummySerialModel.getChildPos(), dummySerialModel.getChildType(), dummySerialModel);
            }
            else {
                Toast.makeText(this, "ReposeNull, Please contact Admin", Toast.LENGTH_SHORT).show();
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

        viewModel.internalConditionLiveData.observe(this, internalConditionList -> {
            if (!internalConditionList.isEmpty()) {
                internalConditionResponse(internalConditionList);
            }
        });

        viewModel.cellConditionLiveData.observe(this, cellConditionList -> {
            if (!cellConditionList.isEmpty()) {
                cellConditionResponse(cellConditionList);
            }
        });

        viewModel.bmsConditionLiveData.observe(this, bmsConditionList -> {
            if (!bmsConditionList.isEmpty()) {
                bmsConditionResponse(bmsConditionList);
            }
        });

        viewModel.billPhoneLiveData.observe(this, mobileList -> {

            if (mobileList != null && !mobileList.isEmpty()) {

                BillToMobileResponse partner = mobileList.get(0);

                if ("1".equals(partner.getStatus())) {
                    billPhoneFlag = true;
                    binding.msgPhnValidation.setVisibility(GONE);
                    Toast.makeText(this, "Success", Toast.LENGTH_SHORT).show();
                } else {
                    billPhoneFlag = false;
                    binding.msgPhnValidation.setVisibility(VISIBLE);
                }

            } else {

                billPhoneFlag = false;
                binding.msgPhnValidation.setVisibility(VISIBLE);

            }
        });

        viewModel.billgstLiveData.observe(this, gstModel -> {

            if(binding.billgstAddressLty.getVisibility()==VISIBLE){
                binding.billgstAddressLty.setVisibility(GONE);
            }

            if(gstModel!=null){

                Toast.makeText(this, gstModel.getMsgg(), Toast.LENGTH_SHORT).show();

                if("1".equalsIgnoreCase(gstModel.getStatus())){

                    binding.partnerCityText.setText("");
                    binding.partnerStateText.setText("");

                    binding.gstltyPartnerName.setVisibility(VISIBLE);
                    binding.gstSpinnerPartnerName.setText(gstModel.getTradeName());
                    binding.partnerPhnLayout.setVisibility(VISIBLE);
                    binding.partnerPhnText.setVisibility(VISIBLE);
                    binding.textFieldPhn.setText("Phone");
                    binding.textFieldPin.setText("Pincode");
                    binding.partnerPhnText.setEnabled(true);
                    binding.partnerPhnText.setHint("Enter Phone Number");
                    binding.phnSetText.setVisibility(GONE);
                    binding.billgstAddressLty.setVisibility(VISIBLE);
                    binding.partnerStateLayout.setVisibility(VISIBLE);
                    binding.partnerStateText.setText(gstModel.getStateName());
                    binding.partnerCityLayout.setVisibility(VISIBLE);
                    binding.partnerCityText.setText(gstModel.getCityName());
                    binding.partnerPinLayout.setVisibility(VISIBLE);
                    binding.partnerPinText.setText(gstModel.getPincode());

                    billGstDetailsFlag = true;
                    binding.msgGstValidation.setVisibility(GONE);

//                    if(gstModel.getAddressList()!=null && !gstModel.getAddressList().isEmpty() ){
//
//                        GstDTO.AddressList model = new GstDTO.AddressList();
//                        model.setAddress("Please Select");
//                        gstAddressList.add(0, model);
//                        gstAddressList.addAll(gstModel.getAddressList());
//
//                        ArrayAdapter<GstDTO.AddressList> faultCodeSpinnerAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1,gstAddressList);
//                        faultCodeSpinnerAdapter.setDropDownViewResource(R.layout.spinnertext);
//                        binding.billgstAddressSpinner.setAdapter(faultCodeSpinnerAdapter);
//
//                    }

                    gstAddressList.clear();

                    if (gstModel.getAddressList() != null && !gstModel.getAddressList().isEmpty()) {

                        GstDTO.AddressList defaultItem = new GstDTO.AddressList();
                        defaultItem.setAddress("Please Select");
                        gstAddressList.add(defaultItem);

                        gstAddressList.addAll(gstModel.getAddressList());

                        int selectedPosition = 0;

                        for (int i = 1; i < gstAddressList.size(); i++) {
                            if (gstModel.getPrincipalAddress() != null &&
                                    gstModel.getPrincipalAddress().trim().equalsIgnoreCase(
                                            gstAddressList.get(i).getAddress().trim())) {

                                selectedPosition = i;
                                break;
                            }
                        }

                        ArrayAdapter<GstDTO.AddressList> adapter =
                                new ArrayAdapter<>(this, R.layout.spinnertext1, gstAddressList);
                        adapter.setDropDownViewResource(R.layout.spinnertext);
                        binding.billgstAddressSpinner.setAdapter(adapter);

                        binding.billgstAddressSpinner.setSelection(selectedPosition);

                    } else {

                        GstDTO.AddressList address = new GstDTO.AddressList();
                        address.setAddress(gstModel.getPrincipalAddress());

                        gstAddressList.add(address);

                        ArrayAdapter<GstDTO.AddressList> adapter =
                                new ArrayAdapter<>(this, R.layout.spinnertext1, gstAddressList);
                        adapter.setDropDownViewResource(R.layout.spinnertext);
                        binding.billgstAddressSpinner.setAdapter(adapter);

                        binding.billgstAddressSpinner.setSelection(0);
                    }

                }
                else{
                    billGstDetailsFlag = false;
                    binding.msgGstValidation.setVisibility(VISIBLE);
                    binding.gstltyPartnerName.setVisibility(GONE);
                }

            }
            else{
                Toast.makeText(gpsTracker, "GST: No Response Found", Toast.LENGTH_SHORT).show();
                billGstDetailsFlag = false;
            }



        });

        viewModel.partnerDetailLiveData.observe(this, partnerList -> {

            if (partnerList != null && !partnerList.isEmpty()) {

                PartnerDetailsModel partner = partnerList.get(0);

                binding.phnSetText.setVisibility(VISIBLE);
                binding.partnerPhnText.setVisibility(GONE);
                binding.partnerAddressText.setText(partner.getAddress());
                binding.partnerPinText.setText(partner.getPincode());
                binding.phnSetText.setText(partner.getMobile());


            } else {
                Toast.makeText(this, "No partner details found", Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.saveRepairLiveData.observe(this, response -> {

            if (response == null || response.isEmpty()) {
                repairSaveBtnVisibility(true);
                Toast.makeText(this, "Empty response from server", Toast.LENGTH_SHORT).show();
                return;
            }

            SaveComplaintResponse res = response.get(0);

            if (res.isSuccess()) {
                Toast.makeText(this, "Job Saved Successfully", Toast.LENGTH_SHORT).show();
                finish();

            }
            else {
                repairSaveBtnVisibility(true);
                Toast.makeText(this, res.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        viewModel.saveProductLiveData.observe(this, response -> {

            if (response == null || response.isEmpty()) {
                Toast.makeText(this, "Empty response from server", Toast.LENGTH_SHORT).show();
                return;
            }

            SaveComplaintResponse res = response.get(0);

            if (res.isSuccess()) {

                Toast.makeText(this, "Product Details Saved Successfully", Toast.LENGTH_SHORT).show();

                complaintMasterModel.setPro_upd_flag("Y");
                binding.repairLayout.setVisibility(View.VISIBLE);
                binding.productLayout.setVisibility(View.GONE);
                binding.previewBtn.setVisibility(View.GONE);
                binding.tabLayout.selectTab(binding.tabLayout.getTabAt(2));
              /*  binding.alert.setEnabled(false);
                binding.alert.setAlpha(0.5f);
                binding.otherImgEdit.setEnabled(false);
                binding.otherImgEdit.setAlpha(0.5f);*/
                binding.btnNextRepair.setVisibility(VISIBLE);
            }
            else {
                Toast.makeText(this, res.getMessage(), Toast.LENGTH_LONG).show();
            }

        });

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

        viewModel.cityStateLiveData.observe(this, cityStateList -> {
            if (cityStateList != null && !cityStateList.isEmpty()) {

                if(cityStateList.get(0).getErrorCode()!=null && "1".equalsIgnoreCase(cityStateList.get(0).getErrorCode())){
                    Toast.makeText(this, cityStateList.get(0).getMsg(), Toast.LENGTH_SHORT).show();
                }else {
                    pincodeSaveBtnVisiblity(true);

                    com.csplmrepair.microtek.data.model.CityStateModel model = cityStateList.get(0);

                    if (model.getCityName() != null && !model.getCityName().isEmpty()) {
                        binding.stateLayout.customerCity.setText(model.getCityName());
                    }
                    if (model.getStateName() != null && !model.getStateName().isEmpty()) {
                        binding.stateLayout.customerState.setText(model.getStateName());
                    }

                    if (complaintMasterModel != null) {
                        if (model.getCityName() != null) complaintMasterModel.setCity(model.getCityName());
                        if (model.getStateName() != null) complaintMasterModel.setState(model.getStateName());
                    }
                    Toast.makeText(LithiumEdit.this, "Location fetched successfully", Toast.LENGTH_SHORT).show();
                }
            }
        });

        viewModel.pincodeUpdateLiveData.observe(this, response -> {
            if (response != null && !response.isEmpty()) {
                findPincodeBtnVisibility();
                com.csplmrepair.microtek.data.model.SaveCompResp res = response.get(0);
                Toast.makeText(LithiumEdit.this, res.getMsg() != null ? res.getMsg() : "Pincode updated successfully", Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.gstInfoLiveData.observe(this, gstInfoDTOS -> {
            if(gstInfoDTOS.isEmpty()){
                Toast.makeText(LithiumEdit.this, "No Response Found: Contact to Admin", Toast.LENGTH_SHORT).show();
            }
            else{

                GstInfoDTO  gstDetailResponse = gstInfoDTOS.get(0);

                if(gstDetailResponse!=null){

                    Toast.makeText(LithiumEdit.this, "msg: "+gstDetailResponse.getMsgg(), Toast.LENGTH_SHORT).show();

                    if("1".equalsIgnoreCase(gstDetailResponse.getStatus())){

                        if(gstDetailResponse.getGst_no()!=null && !gstDetailResponse.getGst_no().isEmpty()){
                            binding.originalGstTv.setText(gstDetailResponse.getGst_no());
                            binding.originalGstTv.setTextColor(getResources().getColor(R.color.black,null));
                        }else{
                            binding.originalGstTv.setText("No GST No. Found");
                            binding.originalGstTv.setTextColor(getResources().getColor(R.color.appRedColor,null));
                        }


                        binding.NAME1.setText(gstDetailsList.get(0));
//                        binding.address1.setText(gstDetailsList.get(1));
                        binding.address1.setText(gstAddressList.get(binding.gstAddressSpinner.getSelectedItemPosition()).getAddress());
                        binding.stateLayout.customerCity.setText(gstDetailsList.get(2)+", "+gstDetailsList.get(3));

                        if(Constant.CUSTOMER_TYPE.equalsIgnoreCase(complaintMasterModel.getCustomer_type())){
                            complaintMasterModel.setCustomer_type(Constant.Corporate_TYPE);
                            binding.customerCatgry.setText(Constant.Corporate_TYPE);
                            repairSelectionValidation();
                        }

                        binding.gstAddressLty.setVisibility(GONE);
                        binding.editAddress.setEnabled(false);
                        binding.editAddress.setBackground(getResources().getDrawable(R.drawable.grey_circle,null));

                        binding.editName.setEnabled(false);
                        binding.editName.setBackground(getResources().getDrawable(R.drawable.grey_circle,null));

                        binding.gstConfirm.setEnabled(false);
                        binding.gstConfirm.setBackground(getResources().getDrawable(R.drawable.grey_circle,null));

                    }

                    binding.gstEd.getText().clear();

                }
                else{
                    Toast.makeText(LithiumEdit.this, "Response Found Null : Contact to Admin", Toast.LENGTH_SHORT).show();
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



        });

        viewModel.bankNameLiveData.observe(this, bankNameModelList -> {
            if(!bankNameModelList.isEmpty()){
                setbankNameAdapter(bankNameModelList);
            }
        });

        viewModel.paymentStatusLiveData.observe(this, paymentStatusList -> {

            if (!paymentStatusList.isEmpty()) {

                PaymentStatusDetailModel payStatusModel = paymentStatusList.get(0);

                if(payStatusModel != null && payStatusModel.getPaymentStatus() != null) {

                    if(payStatusModel.getPaymentStatus().equalsIgnoreCase("CHARGED")) {


                        viewModel.setOnlinePaymentDone(true);

                        if(child_layout_fault.getChildCount()>=0){
                            child_layout_fault.removeAllViews();
                        }

                        binding.partQuotationLty.setVisibility(GONE);

                        binding.repairStatusSpinner.setSelection(2);
                        binding.repairStatusSpinner.setEnabled(false);

                        paymentTypeIsCard = payStatusModel.getPaymentMethod().equalsIgnoreCase(getResources().getString(R.string.paymentMethodCard));
                        isPaymentDone(true, paymentTypeIsCard);

                        paymentSuccessfulStatusTV(true);
                        ispaymentStatusSuccessful = true;
                        transactionDate = payStatusModel.getTxnDate();

                        showTransactionIdField(true);
                        binding.transactionId.setText(payStatusModel.getTxnId());

                        viewModel.savePartAtTimeOfPay(complaintMasterModel.getJob_no());

                        totalAmtOnPayment = payStatusModel.getAmount();
                        updatePaymentMode(payStatusModel.getPaymentMethod());


                    }
                    else {

                        viewModel.setOnlinePaymentDone(false);
                        ispaymentStatusSuccessful = false;
                        isPaymentDone(false,false);


                    }

                }

            }
            else
            {
                isPaymentDone(false,false);
                paymentSuccessfulStatusTV(false);
                ispaymentStatusSuccessful = false;
            }

        });

        viewModel.paymentItemLiveData.observe(this, paymentItem -> {
            if(!paymentItem.isEmpty()){
                createViewForPaymentItem(paymentItem);
            }
        });

        viewModel.quotationLiveData.observe(this, partQuotationModels -> {
            if(!partQuotationModels.isEmpty()){
                this.partQuotationList.clear();
                this.partQuotationList = partQuotationModels;
                createViewForAllPart(partQuotationModels);
            }
        });

        viewModel.partnerTypeLiveData.observe(this,this::PartnerType);

        viewModel.billpartnerTypeLiveData.observe(this,this::BillPartnerType);

        viewModel.bomPartQtyLiveData.observe(this, bomPartQtyModels -> {
            if(!bomPartQtyModels.isEmpty()){
                updateBomQty(bomPartQtyModels.get(0));
            }
        });

        viewModel.physicalConditionLiveData.observe(this, physicalConditionList -> {
            if (!physicalConditionList.isEmpty()) {
                physicalConditionResponse(physicalConditionList);
            }
        });

        viewModel.serialNoModelValidateModel.observe(this, validateModel -> {

            if(validateModel!=null)
            {

                primary_sale_date = validateModel.getPrimarySaleDate();
                calulation_source = validateModel.getCalulationSource();

                origin = validateModel.getOrigin();
                manufacturing_date = validateModel.getMfd();
                secondary_sale_date = validateModel.getSecondarySaleDate();
                tertiary_sale_date = validateModel.getTertiarySaleDate();

                String attent = "";
                if(complaint_attent_Spinner.getSelectedItem()!=null){
                    attent =complaint_attent_Spinner.getSelectedItem().toString();
                }
                viewModel.checkUnderAgingComplaintCall(complaintMasterModel.getProduct_id(),
                        calulation_source,complaintMasterModel.getDop(),
                        attent,primary_sale_date);
            }

        });

        viewModel.CheckUnderAgingComplaintCallLiveData.observe(this, list -> {
            if(list!=null && !list.isEmpty()){
                if(list.get(0)!=null){
                    checkAgiing = list.get(0).getNot_allow_pna();
                }
            }
        });

        viewModel.getErrorLiveData().observe(this, s -> {
            if(s.startsWith("GSTFailed") || s.startsWith("GSTException:")) {
                Toast.makeText(LithiumEdit.this, s, Toast.LENGTH_SHORT).show();
                binding.gstConfirm.setEnabled(true);
                gstDetailsFlag = false;
                binding.gstEd.getText().clear();
            }else if(s.equalsIgnoreCase("PaymentStatusFailed")){
                Toast.makeText(LithiumEdit.this, "payment API Failed", Toast.LENGTH_SHORT).show();
            }
        });


    }

    boolean isDummaryGeneratted = false;
    private void checkChildLayoutFaultyQt(int i, @Nullable ChildType childType, DummySerialModel dummySerialModel) {

        Button oldSerialFlagBtn = null;
        EditText oldSerialTv = null;
        ImageView oldSerialScanImg = null;


        if (childType instanceof ChildType.FaultRepair) {

            LinearLayout childLayout = (LinearLayout) child_layout_fault.getChildAt(i);
            ChildFaultRepairLayoutBinding partBinding = ChildFaultRepairLayoutBinding.bind(childLayout);

            oldSerialFlagBtn = partBinding.oldSerialScanBtn;
            oldSerialTv = partBinding.oldSerialTxt;
            oldSerialScanImg = partBinding.imgQrcodeOld;

        }
        else  if (childType instanceof ChildType.PartQuotation) {

            View view = binding.partQuotationParent.getChildAt(i);
            PartQuotationViewBinding childBinding = PartQuotationViewBinding.bind(view);

            oldSerialFlagBtn = childBinding.oldSerialScanBtn;
            oldSerialTv = childBinding.oldSerialTxt;
            oldSerialScanImg = childBinding.imgQrcodeOld;

        }

        if(oldSerialTv!=null && oldSerialFlagBtn!=null) {

            if (i >= 0 && (i < child_layout_fault.getChildCount() || i < binding.partQuotationParent.getChildCount())) {


                if ("1".equals(dummySerialModel.getStatus())) {

                    isDummaryGeneratted = true;
                    if (childType instanceof ChildType.FaultRepair && stockList1 != null && i < stockList1.size()) {
                        stockList1.get(i).setDummyGenerated(true);
                    }

                    DummySerialFieldHelper.setDummySerial(oldSerialTv, dummySerialModel.getDsrNo());
                    isDummaryGeneratted = false;

                    oldSerialScanImg.setVisibility(GONE);
                    scanBtnVisibilty(oldSerialFlagBtn, false);

                    dummySerialMap.put(oldSerialTv.getText().toString(),"Y");

                    new AlertDialog.Builder(this)
                            .setTitle("Generated Dummy Serial No: " + dummySerialModel.getDsrNo())
                            .setMessage("Paste a blank sticker on the part and write the dummy serial number on it.")
                            .setPositiveButton("OK", null)
                            .show();


                    Toast.makeText(this, dummySerialModel.getMsg(), Toast.LENGTH_SHORT).show();

                }
                else if (dummySerialModel.getMsg() != null && !dummySerialModel.getMsg().isEmpty()) {
                    Toast.makeText(this, dummySerialModel.getMsg(), Toast.LENGTH_SHORT).show();
                    scanBtnVisibilty(oldSerialFlagBtn, true);
                } else {
                    Toast.makeText(this, "Somthing Wrong, Try Again...", Toast.LENGTH_SHORT).show();
                    scanBtnVisibilty(oldSerialFlagBtn, true);
                }

            }
            else {
                Toast.makeText(this, "PartPositionNotFound, Please contact Admin", Toast.LENGTH_SHORT).show();
            }

        }
    }

    private void findPincodeBtnVisibility() {
        if(complaintMasterModel!=null && (complaintMasterModel.getPincode().length()!=6 || complaintMasterModel.getCity().isEmpty() || complaintMasterModel.getState().isEmpty())){
            binding.btnFindPincode.setVisibility(VISIBLE);
        }
        else if(binding.pincodeEd.length()!=6 || binding.stateLayout.customerCity.getText().toString().isEmpty() || binding.stateLayout.customerState.getText().toString().isEmpty()){
            binding.btnFindPincode.setVisibility(VISIBLE);
        }else{
            binding.btnFindPincode.setVisibility(GONE);
            pincodeSaveBtnVisiblity(false);
            binding.pincodeEd.setEnabled(false);
        }
    }
    private final ArrayList<LithiumIssueModel> internalConditionList =new ArrayList<LithiumIssueModel>();
    private void internalConditionResponse(List<LithiumIssueModel> internalConditionList1) {
        internalConditionList.clear();

        LithiumIssueModel model1=new LithiumIssueModel();
        model1.setName("");
        model1.setDisc("Please Select");

        internalConditionList.add(0,model1);

       // internalConditionList.addAll(internalConditionList1);

        for(int i=0;i<internalConditionList1.size();i++){

            /*(complaintMasterModel.getModelid().equalsIgnoreCase("M1818") || complaintMasterModel.getModelid().equalsIgnoreCase("M1901"))*/
            if(complaintMasterModel!=null && !complaintMasterModel.getInternal_condition().equalsIgnoreCase("Y") &&
                    internalConditionList1.get(i).getName().startsWith("Fuse Blown")){

            }else{

                internalConditionList.add(internalConditionList1.get(i));
            }


        }

        ArrayAdapter<LithiumIssueModel> stockEngArrayAdapter = new ArrayAdapter<>(this, R.layout.spinnertext, internalConditionList);
        stockEngArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.ltyVisualInsp.spinnerInternalCondition.setAdapter(stockEngArrayAdapter);

        for(int i=1;i<internalConditionList.size();i++){

            //count=i+1;
            if(complaintMasterModel!=null && complaintMasterModel.getInternal_condition()!=null){

                if(!complaintMasterModel.getInternal_condition().isEmpty() && complaintMasterModel.getInternal_condition().equalsIgnoreCase(internalConditionList.get(i).getDisc())){
                    binding.ltyVisualInsp.spinnerInternalCondition.setSelection(i);
                    binding.ltyVisualInsp.spinnerInternalCondition.setEnabled(false);
                    break;
                }
            }

        }

    }

    private final ArrayList<LithiumIssueModel> cellConditionList =new ArrayList<LithiumIssueModel>();
    private void cellConditionResponse(List<LithiumIssueModel> cellConditionList1) {
        cellConditionList.clear();

        LithiumIssueModel model1=new LithiumIssueModel();
        model1.setName("");
        model1.setDisc("Please Select");

        cellConditionList.add(0,model1);
        cellConditionList.addAll(cellConditionList1);

        ArrayAdapter<LithiumIssueModel> stockEngArrayAdapter = new ArrayAdapter<>(this, R.layout.spinnertext, cellConditionList);
        stockEngArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.ltyVisualInsp.spinnerCellCondition.setAdapter(stockEngArrayAdapter);

        for(int i=1;i<cellConditionList.size();i++){

            //count=i+1;
            if(complaintMasterModel!=null && complaintMasterModel.getCell_condition()!=null){

                if(!complaintMasterModel.getCell_condition().isEmpty() && complaintMasterModel.getCell_condition().equalsIgnoreCase(cellConditionList.get(i).getDisc())){
                    binding.ltyVisualInsp.spinnerCellCondition.setSelection(i);
                    binding.ltyVisualInsp.spinnerCellCondition.setEnabled(false);
                    break;
                }
            }

        }
    }

    private final ArrayList<LithiumIssueModel> bmsConditionList =new ArrayList<LithiumIssueModel>();
    private void bmsConditionResponse(List<LithiumIssueModel> bmsConditionList1) {
        bmsConditionList.clear();

        LithiumIssueModel model1=new LithiumIssueModel();
        model1.setName("");
        model1.setDisc("Please Select");

        bmsConditionList.add(0,model1);
        bmsConditionList.addAll(bmsConditionList1);

        ArrayAdapter<LithiumIssueModel> stockEngArrayAdapter = new ArrayAdapter<>(this, R.layout.spinnertext, bmsConditionList);
        stockEngArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.ltyVisualInsp.spinnerConditionBMS.setAdapter(stockEngArrayAdapter);

        for(int i=1;i<bmsConditionList.size();i++){

            //count=i+1;
            if(complaintMasterModel!=null && complaintMasterModel.getCondition_bms()!=null){

                if(!complaintMasterModel.getCondition_bms().isEmpty() && complaintMasterModel.getCondition_bms().equalsIgnoreCase(bmsConditionList.get(i).getDisc())){
                    binding.ltyVisualInsp.spinnerConditionBMS.setSelection(i);
                    binding.ltyVisualInsp.spinnerConditionBMS.setEnabled(false);
                    break;
                }
            }

        }
    }

    private void updatePaymentMode(String paymentMode) {

        if(ispaymentStatusSuccessful){
            if(paymentTypeIsCard){
                checkPaymentRadioBtn = getResources().getString(R.string.ByCard);
            }else{
                checkPaymentRadioBtn = getResources().getString(R.string.ByUPI);
            }
        }
        else{
            int selectedId = binding.radioGroup.getCheckedRadioButtonId();

            if (selectedId != -1) {
                RadioButton selectedRadio = findViewById(selectedId);
                checkPaymentRadioBtn= selectedRadio.getText().toString();
                //  Toast.makeText(this, "Selected: " + checkPaymentRadioBtn, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void isPaymentDone(boolean b,boolean isCard) {

        if(b){

            if(isCard){
                binding.radioCard.setChecked(true);
                binding.radioUpi.setEnabled(false);
            }
            else{
                binding.radioUpi.setChecked(true);
                binding.radioCard.setEnabled(false);
            }

            showPaymentGatewayBtn(false);

            showTransactionIdField(true);
            binding.transactionId.setEnabled(false);

            binding.radioGroup.setEnabled(false);

            binding.radioCheque.setEnabled(false);
            binding.radioNetBanking.setEnabled(false);
            binding.radioCash.setEnabled(false);

        }
        else{

            showPaymentGatewayBtn(true);
            showTransactionIdField(false);
            binding.radioGroup.setEnabled(true);
            binding.transactionId.setEnabled(true);
            binding.radioCheque.setEnabled(true);
            binding.radioNetBanking.setEnabled(true);
            binding.radioCash.setEnabled(true);
        }
    }



    private int childPosition=-1;
    private void createViewForAllPart(List<PartQuotationModel> partQuotationModels) {
        try{

            String sc ="";
            double total = 0.0;

            for(int i=0;i<partQuotationList.size();i++){
                PartQuotationModel model = partQuotationModels.get(i);
                String partCode = model.getPartcode();
                if (partCode != null && !partCode.isEmpty() && !partCode.equals("39")) {
                    viewModel.getReceivedCusFaultyList(partCode,i);
                    initQuotationView(i);
                }
                else if (partCode.equals("39")) {
                    sc=model.getTotal_amount();
                }

                total=total+Double.parseDouble(partQuotationList.get(i).getTotal_amount());
            }

            String amountStr = String.format("%.2f", total);
            received_amount.setText(amountStr);
            updateTotalAmt(amountStr);
            binding.serviceChargeEdt.setText(sc);

            setReceivedCustomerFaultyAdaptor();

        }
        catch(Exception ee){ Toast.makeText(this, "Quotation Found Invalid Details- Contact to Admin", Toast.LENGTH_SHORT).show(); }

    }

    private void initQuotationView(int childPos) {

        int i = childPos;

        if(i>-1 && !partQuotationList.isEmpty() ){

            Set<String> uniquePartCode = new HashSet<>();

            PartQuotationViewBinding quotationBinding = PartQuotationViewBinding.inflate(getLayoutInflater(), binding.partQuotationParent, false);

            PartQuotationModel model = partQuotationList.get(i);

            if(model!=null){

                ArrayAdapter<VocModel> faultCodeSpinnerAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1,pro_LIst);
                faultCodeSpinnerAdapter.setDropDownViewResource(R.layout.spinnertext);
                quotationBinding.probObserSpinner.setAdapter(faultCodeSpinnerAdapter);
                quotationBinding.solGivenSpinner.setText("PART REPLACED");
                quotationBinding.partName.setText(model.getPart_name()+" | "+model.getPartcode());
                quotationBinding.partPrice.setText(model.getTotal_amount());
                quotationBinding.partStatusTV.setText(model.getPart_status());

                String partSerialize = partQuotationList.get(i).getPart_searilized();

                if (partSerialize!=null && partSerialize.equalsIgnoreCase("Y")) {


                    quotationBinding.newSerialLty.setVisibility(VISIBLE);
                    quotationBinding.newSerialImgLty.setVisibility(VISIBLE);


                    editTextMap.put(quotationBinding.oldSerialTxt.getText().toString(),childPos);

                    scanBtnVisibilty(quotationBinding.oldSerialScanBtn,false);

                    if(ServerNameKt.isWMSBuild()){

                        if(model.getPart_status().equalsIgnoreCase("Faulty Not Return")){
                            quotationBinding.oldSerialLinLay.setVisibility(GONE);
                            quotationBinding.oldSerialScanBtn.setVisibility(GONE);
                        }else{
                            quotationBinding.oldSerialScanBtn.setVisibility(VISIBLE);
                            quotationBinding.oldSerialLinLay.setVisibility(VISIBLE);
                        }

                        quotationBinding.oldSerialScanBtn.setOnClickListener(view -> {
                            viewModel.getDummySerialNumber(complaintMasterModel.getJob_no(), model.getPartcode(),  childPos, ChildType.PartQuotation.INSTANCE);
                        });
                    }


                }
                else {

                    quotationBinding.newSerialLty.setVisibility(GONE);
                    quotationBinding.newSerialImgLty.setVisibility(GONE);
                    quotationBinding.oldSerialLinLay.setVisibility(GONE);

                }

                if(!currtPartQtyMap.containsKey(partQuotationList.get(i).getPartcode())){
                    uniquePartCode.add(partQuotationList.get(i).getPartcode());
                }

                int count = currtPartQtyMap.getOrDefault(model.getPartcode(),0);
                currtPartQtyMap.put(model.getPartcode(),count+1);

                initPartQuotationOtherViews(quotationBinding,i);

                QuotationEdWatchers(quotationBinding,model.getPartcode());

                binding.partQuotationParent.addView(quotationBinding.getRoot());
            }

            if(!partQuotationList.isEmpty() && !uniquePartCode.isEmpty()){
                viewModel.bomAllPartQty(model_id,uniquePartCode);
            }
        }

    }

    private void createViewForPaymentItem(List<PaymentItem> paymentItemList) {

        paymentDonePartList = new ArrayList<>();

        if(binding.paymentDoneContainer.getChildCount()>=0){
            binding.paymentDoneContainer.removeAllViews();
        }

        if(!paymentItemList.isEmpty()){

            paymentDonePartList.addAll(paymentItemList);

            PaymentItem firstIndexmodel = paymentItemList.get(0);

            /*binding.repairStatusSpinner.setSelection(2);
            binding.repairStatusSpinner.setEnabled(false);*/

            oldSerialScanned = viewModel.updateOldSerialScanFlag(firstIndexmodel.getScan_flag());

            if(firstIndexmodel.getCloseReason()!=null && !firstIndexmodel.getCloseReason().isEmpty() && !firstIndexmodel.getCloseReason().equalsIgnoreCase("Please Select")){
                binding.closeReasonSpinner.setVisibility(GONE);
                binding.closeReasonTV.setVisibility(VISIBLE);
                binding.closeReasonTV.setText(firstIndexmodel.getCloseReason());
            }

            if(firstIndexmodel.getBatteryOption()!=null && !firstIndexmodel.getBatteryOption().isEmpty()){
                binding.batteryLinLay.setVisibility(VISIBLE);

                binding.batteryMakeSpinner.setVisibility(GONE);
                binding.batteryMakeTv.setVisibility(VISIBLE);

                binding.batteryMakeTv.setText(firstIndexmodel.getBatteryOption());

            }

            if(!firstIndexmodel.getWarrantyStatus().isEmpty()){

                binding.warSt.setText(firstIndexmodel.getWarrantyStatus());


                if(!firstIndexmodel.getWarrantyVoid().isEmpty()){


                    if(firstIndexmodel.getWarrantyVoid().equalsIgnoreCase("Y")){

                        binding.warrantyVoidSpinner.setSelection(1);
                        binding.warrantyVoidSpinner.setEnabled(false);

                        binding.warrantyVoidReasonLayout.setVisibility(VISIBLE);
                        binding.warrantyVoidReasonSpinner.setVisibility(GONE);

                        binding.warrantyVoidReasonTV.setVisibility(VISIBLE);
                        binding.warrantyVoidReasonTV.setText(firstIndexmodel.getWarrantyVoidReason());

                    }

                    binding.batteryMakeSpinner.setVisibility(GONE);
                    binding.batteryMakeTv.setVisibility(VISIBLE);

                    binding.batteryMakeTv.setText(firstIndexmodel.getBatteryOption());


                }

            }

            if(firstIndexmodel.getOtherBatteryOption()!=null && !firstIndexmodel.getOtherBatteryOption().isEmpty()){
                binding.batteryOtherLay.setVisibility(VISIBLE);

                binding.editotherBattery.setText(firstIndexmodel.getOtherBatteryOption());
            }

//          if(firstIndexmodel.getPhysicalConditionName()!=null && !firstIndexmodel.getPhysicalConditionName().isEmpty()){
//               binding.physicalConditionSpinner.setVisibility(GONE);
//               binding.physicalConditionTv.setVisibility(VISIBLE);
//               binding.physicalConditionTv.setText(firstIndexmodel.getPhysicalConditionName());
//          }

            if (firstIndexmodel.getPhysicalConditionName() != null
                    && !firstIndexmodel.getPhysicalConditionName().isEmpty()) {

                String selectedName = firstIndexmodel.getPhysicalConditionName();

                for (int i = 0; i < physicalConditionList.size(); i++) {

                    PhysicalConditionModel model = physicalConditionList.get(i);

                    if (model.getName() != null &&
                            model.getName().equalsIgnoreCase(selectedName)) {

                        binding.physicalConditionSpinner.setSelection(i);
                        binding.physicalConditionSpinner.setEnabled(false);
                        break;
                    }
                }
            }

            if(firstIndexmodel.getCompAttend()!=null && !firstIndexmodel.getCompAttend().isEmpty()){

                String complaintName = firstIndexmodel.getCompAttend();

                int position = attenPointAdapter.getPosition(complaintName);

                if(position >= 0) {
                    binding.complaintAttentSpinner.setSelection(position);
                    binding.complaintAttentSpinner.setEnabled(false);
                }

//                binding.complaintAttentSpinner.setVisibility(GONE);
//                binding.complaintAttentTv.setVisibility(VISIBLE);
//
//                binding.complaintAttentTv.setText(firstIndexmodel.getCompAttend());


                if(firstIndexmodel.getCompAttend().equalsIgnoreCase("Customer")){

                    binding.soldUnsoldSpinnner.setSelection(1);
                }else{

                    binding.soldUnsoldSpinnner.setSelection(2);
                }

            }

            if(firstIndexmodel.getPartnerName()!=null && !firstIndexmodel.getPartnerName().isEmpty()){
                binding.spinnerPartnerType.setVisibility(GONE);
                binding.spinnerPartnerTv.setVisibility(VISIBLE);
                binding.spinnerPartnerTv.setText(firstIndexmodel.getPartnerName());
                binding.ltyPartnerTypeDetails.setVisibility(VISIBLE);
                binding.tvPartnerTypeDetails.setText(firstIndexmodel.getPartnerTypeName());
            }

            if(firstIndexmodel.getServiceCharge()!=null && !firstIndexmodel.getServiceCharge().isEmpty()){
                binding.serviceChargeLay.setVisibility(VISIBLE);
                binding.serviceChargeEdt.setText(firstIndexmodel.getServiceCharge());
            }
            else{
                binding.serviceChargeLay.setVisibility(GONE);
            }

            if(firstIndexmodel.getAmcCollected()!=null && !firstIndexmodel.getAmcCollected().isEmpty()){
                binding.amcCollectedLay.setVisibility(VISIBLE);
                binding.amcCollectedTv.setVisibility(VISIBLE);
                binding.amcCollectedSpinner.setVisibility(GONE);
                binding.amcCollectedTv.setText(firstIndexmodel.getAmcCollected());
            }

            for(int i=0;i<paymentItemList.size();i++){

                PaymentDoneViewBinding rowBinding = PaymentDoneViewBinding.inflate(getLayoutInflater());

                PaymentItem model = paymentItemList.get(i);

                rowBinding.probObserSpinner.setText(model.getVocName());
                rowBinding.solGivenSpinner.setText(model.getSolutionName());
                rowBinding.payPartName.setText(model.getPartCode());
                rowBinding.priceTv.setText(model.getPartPrice());

                if(model.getPartName()!=null && !model.getPartName().isEmpty()){
                    rowBinding.partNameLty.setVisibility(VISIBLE);
                    rowBinding.payPartName.setText(model.getPartName());
                }
                else{
                    rowBinding.partNameLty.setVisibility(GONE);
                }


                if(model.getPartPrice()!=null && !model.getPartPrice().isEmpty()){
                    rowBinding.priceLinLay.setVisibility(VISIBLE);
                    rowBinding.priceTv.setText(model.getPartPrice());
                }else{
                    rowBinding.priceLinLay.setVisibility(GONE);
                }


                if(model.getRecevingCusFaulty()!=null && !model.getRecevingCusFaulty().isEmpty()){
                    rowBinding.customerFaultyPartLty.setVisibility(VISIBLE);
                    rowBinding.customerFaultyPart.setText(model.getRecevingCusFaulty());
                }else{
                    rowBinding.customerFaultyPartLty.setVisibility(GONE);
                }


                if(model.getCustomerFaulty()!=null && model.getCustomerFaulty() instanceof String){
                    String val = (String) model.getCustomerFaulty();
                    if(!val.isEmpty()){
                        rowBinding.customerFaultyLty.setVisibility(VISIBLE);
                        rowBinding.customerFaultyTv.setText(val);
                    }else{
                        rowBinding.customerFaultyLty.setVisibility(GONE);
                    }
                }else{
                    rowBinding.customerFaultyLty.setVisibility(GONE);
                }

                if(model.getFaultyFlag()!=null && model.getFaultyFlag() instanceof String){
                    String val = (String) model.getFaultyFlag();
                    if(!val.isEmpty()  && val.equalsIgnoreCase("Y")){
                        rowBinding.faultyPartReturnLayout.setVisibility(VISIBLE);
                        rowBinding.faultyPartReturnTV.setText("Yes");
                    }else if(!val.isEmpty()  && val.equalsIgnoreCase("N")){
                        rowBinding.faultyPartReturnLayout.setVisibility(VISIBLE);
                        rowBinding.faultyPartReturnTV.setText("No");
                    }else{
                        rowBinding.faultyPartReturnLayout.setVisibility(GONE);
                    }
                }else{
                    rowBinding.faultyPartReturnLayout.setVisibility(GONE);
                }


                if(model.getNewSerial()!=null && !model.getNewSerial().isEmpty()){

                    rowBinding.partSerialNo.setVisibility(VISIBLE);
                    rowBinding.partSerialNo.setText(model.getNewSerial());

                    rowBinding.newSerialLinLay.setVisibility(VISIBLE);
                    rowBinding.newSerialTxt.setText(model.getNewSerial());

                }
                else{
                    rowBinding.partSerialNo.setVisibility(GONE);
                    rowBinding.newSerialLinLay.setVisibility(GONE);
                }

                if(model.getOldSerial()!=null && !model.getOldSerial().isEmpty()){
                    rowBinding.oldSerialTxt.setVisibility(VISIBLE);
                    rowBinding.oldSerialTxt.setText(model.getOldSerial());
                }else{
                    rowBinding.oldSerialTxt.setVisibility(GONE);
                }

                if(model.getPcbRepairable()!=null && !model.getPcbRepairable().isEmpty()){
                    rowBinding.pcbRepairableLay.setVisibility(VISIBLE);
                    rowBinding.pcbRepairVal.setText(model.getPcbRepairable());
                }else{
                    rowBinding.pcbRepairableLay.setVisibility(GONE);
                }

                binding.paymentDoneContainer.addView(rowBinding.getRoot());

            }


            binding.serviceChargeEdt.setText(firstIndexmodel.getServiceCharge());

            if(firstIndexmodel.getTotalPartAmt()!=null && !firstIndexmodel.getTotalPartAmt().isEmpty()){
                updateTotalAmt(firstIndexmodel.getTotalPartAmt());
                binding.receivedAmount.setText(firstIndexmodel.getTotalPartAmt());
                totalAmtOnPayment = firstIndexmodel.getTotalPartAmt();
            }


            if(firstIndexmodel.getCardCharges()!=null && !firstIndexmodel.getCardCharges().isEmpty()) {
                viewModel.percentValue = Double.parseDouble(firstIndexmodel.getCardCharges());
            }

            paymentSuccessfulStatusTV(true);

        }


        if(complaintMasterModel.getAllow_serial_change() || complaintMasterModel.getSr_prd_reg_type().equalsIgnoreCase(getResources().getString(R.string.PapperlessWarrantyApproval)) ){
            binding.alert.setEnabled(false);
            binding.alert.setBackground(getResources().getDrawable(R.drawable.cardview_bg_grey));
            binding.otherImgEdit.setEnabled(false);
            binding.serialvalidateMsgTv.setVisibility(VISIBLE);
        }


        child_layout_fault.removeAllViews();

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
            binding.spinnerPartnerType.setAdapter(engPartnerTypeDealerAdapter);


            if(complaintMasterModel!=null){
                if(!complaintMasterModel.getPartner_id().isEmpty()){
                    for(int i=0;i<partnerTypeList.size();i++){
                        if(partnerTypeList.get(i).getSapId().equalsIgnoreCase(complaintMasterModel.getPartner_id())){
                            binding.spinnerPartnerType.setSelection(i);
                            break;
                        }
                    }
                }

            }

        }
    }

    private ArrayList<BillPartnerTypeModel> billpartnerTypeList =new ArrayList<>();

    private void BillPartnerType(List<BillPartnerTypeModel> billPartnerTypeDealerModels) {
        if(billPartnerTypeDealerModels!=null){

            billpartnerTypeList.clear();

            BillPartnerTypeModel model=new BillPartnerTypeModel();
            model.setUserid("");
            model.setSapId("");
            model.setType("");
            model.setMobile("");
            model.setName("Please Select");

            billpartnerTypeList.add(0,model);
            billpartnerTypeList.addAll(billPartnerTypeDealerModels);


            ArrayAdapter<BillPartnerTypeModel> billPartnerTypeDealerAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, billpartnerTypeList);
            billPartnerTypeDealerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            binding.spinnerPartnerName.setAdapter(billPartnerTypeDealerAdapter);


            if(complaintMasterModel!=null){
                if(!complaintMasterModel.getPartner_id().isEmpty()){
                    for(int i=0;i<billpartnerTypeList.size();i++){
                        if(billpartnerTypeList.get(i).getSapId().equalsIgnoreCase(complaintMasterModel.getPartner_id())){
                            binding.spinnerPartnerName.setSelection(i);
                            break;
                        }
                    }
                }

            }

        }
    }

    private void initRepairStatus(JSONArray jsonArray) {

        repairStatusList = new ArrayList<>();
        RepairStatusModel repairStatusModel = new RepairStatusModel();
        repairStatusModel.setStatus("Please Select");
        repairStatusModel.setStatus_id("");

        repairStatusList.add(0, repairStatusModel);

        if (jsonArray.length() > 0) {
            for (int i = 0; i < jsonArray.length(); i++) {

                try {

                    JSONObject obj = (JSONObject) jsonArray.get(i);

                    RepairStatusModel repairStatusModel1 = new RepairStatusModel();
                    repairStatusModel1.setId(obj.get("id").toString());
                    repairStatusModel1.setStatus_id(obj.get("status_id").toString());
                    repairStatusModel1.setStatus(obj.get("status").toString());

                    if ("P".equalsIgnoreCase(complaintMasterModel.getSerial_validate()) &&
                            !"Closed".equalsIgnoreCase(repairStatusModel1.getStatus())) {

                        repairStatusList.add(repairStatusModel1);
                    }
                    if (("P".equalsIgnoreCase(complaintMasterModel.getSerial_validate()) ||
                            "D".equalsIgnoreCase(complaintMasterModel.getSerial_validate()))
                            && "Closed".equalsIgnoreCase(repairStatusModel1.getStatus())
                            && "OUT".equalsIgnoreCase(warr_st.getText().toString().trim())) {

                        repairStatusList.add(repairStatusModel1);
                    }
                    else if ("D".equalsIgnoreCase(complaintMasterModel.getSerial_validate())) {
                        repairStatusList.add(repairStatusModel1);
                    }


                }
                catch (JSONException e) {
                    Log.d("TAG", "initRepairStatus: " + e.getMessage());
                }
            }

            ArrayAdapter<RepairStatusModel> reparStatusAdapter = new ArrayAdapter<RepairStatusModel>(this, R.layout.spinnertext, repairStatusList);
            reparStatusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            repairStatusSpinner.setAdapter(reparStatusAdapter);


            if (openRepair){
//                String punchTime = complaintMasterModel.getPunch_time();

                if (punchTime == null ||
                        punchTime.isEmpty() ||
                        "00:00:00".equals(punchTime)) {

                    punchIn();

                }
                tabStrip.getChildAt(2).setEnabled(true);
                tabStrip.getChildAt(1).setEnabled(false);
                tabStrip.getChildAt(0).setEnabled(true);
                binding.tabLayout.selectTab(binding.tabLayout.getTabAt(2));
                binding.repairLayout.setVisibility(VISIBLE);
                binding.btnPreRepair.setVisibility(GONE);
                binding.btnNext.setVisibility(GONE);

                int pos =  getIdByName(repairStatusList,"12");
                binding.repairStatusSpinner.setSelection(pos);
                binding.repairStatusSpinner.setEnabled(false);

            }

        }
    }

    private boolean invalideNameAddress() {

        if(binding.address1.getText().toString().isEmpty() || binding.address1.getText().toString().startsWith("FSE Please update customer address during FRT")){
            return true;
        }


    /*return (complaintMasterModel.getName().isEmpty() || complaintMasterModel.getName().startsWith(Constant.FRT_EDITABLE)) ||
            (complaintMasterModel.getAddress1().isEmpty() ||
            complaintMasterModel.getAddress1().startsWith("FSE Please update customer address during FRT")) ;*/

        return invalideName();
    }

    private boolean invalideName() {


        if(binding.NAME1.getText().toString().isEmpty() ||
                binding.NAME1.getText().toString().startsWith(Constant.FRT_EDITABLE) ||
                binding.NAME1.getText().toString().startsWith(Constant.REGISTER_CUSTOMER)||
                binding.NAME1.getText().toString().startsWith(Constant.REGISTER_CUSTOMER2) || binding.NAME1.getText().toString().startsWith(Constant.FSE)
        ){
            return true;
        }

        return false;

    }

    public void pnaViewLayout() {

        LinearLayout linearLayout = (LinearLayout) getLayoutInflater().inflate(R.layout.child_pna_part_layout, null);
        partSpinner_ep = linearLayout.findViewById(R.id.partNameSpinner);
        partSpinner_ep.setPositiveButton("");
        partSpinner_ep.setTitle("");
        price_ep = linearLayout.findViewById(R.id.price);
        qty_ep = linearLayout.findViewById(R.id.qty);
        partcodename_pna = linearLayout.findViewById(R.id.partcodename_pna);
        LottieAnimationView img_qrcode = linearLayout.findViewById(R.id.img_qrcode);
        TextView  partCodepna = linearLayout.findViewById(R.id.partCode);


        img_qrcode.setOnClickListener(v -> {
            Intent intent = new Intent(LithiumEdit.this, NewScanActivity.class);
            intent.putExtra("activity", "chid_part_pna_li");
            startActivity(intent);
        });

        if (partModelArrayList != null && partModelArrayList.size() > 0) {

            ArrayAdapter<PartModel> faultCodeSpinnerAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, partModelArrayList);

            partSpinner_ep.setAdapter(faultCodeSpinnerAdapter);

            faultCodeSpinnerAdapter.setDropDownViewResource(R.layout.spinnertext);

            lastSelectedPostion=-1;

            isSelected=false;

            partSpinner_ep.setOnItemSelectedListener(new OnItemSelectedListener() {
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                    PartModel vocModel = (PartModel) partSpinner_ep.getSelectedItem();

                    viewModel.setBomPartQty(model_id,vocModel.getPartcode());

                    new Handler().postDelayed(() -> {

                        if(lastSelectedPostion!=-1 && isSelected){ selectionChanged();}

                        if(!partSpinner_ep.getSelectedItem().equals("Please Select") && partSpinner_ep.getSelectedItemPosition() != 0){

                            part_code = vocModel.getPartcode();
                            part_detail = vocModel.getPartname();

                            price_ep.setText(vocModel.getSaleprice());

                            partEpPrice = vocModel.getSaleprice();

                            partEpQty = qty_ep.getText().toString();

                            partCodepna.setText(part_code);


                            if(isPartQtyGreaterBOMQty(part_code)){
                                //  Toast.makeText(PendingEdit.this,getResources().getString(R.string.BOM_QTY_EXCEED),Toast.LENGTH_SHORT).show();
                                showResponse("Part code : "+part_code+getResources().getString(R.string.INVT_AVAILABLE));
                                partSpinner_ep.setSelection(0);
                            }
                            else{

                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                    int n = pnaQtryMap.compute(part_code, (k, v) -> (v == null) ? 1 : v + 1);
                                    pnaQtryMap.put(part_code,n);

                                }

                                isSelected=true;
                                lastSelectedPostion=position;
                            }

                        }
                    },400);


                }

                public void onNothingSelected(AdapterView<?> parent) {}

            });

        }

        child_layout_pna.addView(linearLayout);

        addPnaButton.setOnClickListener(view -> {
            if (partSpinner_ep.getSelectedItemPosition() == 0) {
                Toast.makeText(LithiumEdit.this, "Please select part", Toast.LENGTH_SHORT).show();
                return;
            }

            partSpinner_ep.setEnabled(false);

            pnaViewLayout();

        });

        removePnaButton.setOnClickListener(this::removeViewForPNA);

    }
    private int lastSelectedPostion=0;
    private boolean isSelected;
    private void selectionChanged() {

        if(lastSelectedPostion>0){
            String partcode = partModelArrayList.get(lastSelectedPostion).getPartcode();
            removePnaQty(partcode);
        }

    }

    int  requiredQty = 0;
    private boolean isPartQtyGreaterBOMQty(String partCode) {

        Integer value = pnaQtryMap.get(partCode);
        //Integer value =pnaQtryMap.get(partCode)==null?0:pnaQtryMap.get(partCode);
        int currQty = (value != null) ? value : 0;

      /*  Integer value2 = requireQtryMap.get(partCode);
        int bomQty = (value2 != null) ? value2 : 0;*/

        int bomQty = requiredQty;

        String str = inventoryStockMap.get(partCode)==null?"0":inventoryStockMap.get(partCode);
        Integer value3 = Integer.valueOf(str);
        int InvQty = (value3 != null) ? value3 : 0;

        int totalQty = Math.abs(bomQty - InvQty);

        if(totalQty<0) totalQty=0;

        return currQty >= totalQty;
    }


    public void partViewLayout() {

        LinearLayout linearLayout = (LinearLayout) getLayoutInflater().inflate(R.layout.child_part_layout, null);
        partSpinner_ep = linearLayout.findViewById(R.id.partNameSpinner);
        partSpinner_ep.setPositiveButton("");
        partSpinner_ep.setTitle("");
        partcodename = linearLayout.findViewById(R.id.partcodename);
        LottieAnimationView img_qrcode = linearLayout.findViewById(R.id.img_qrcode);
        price_ep = linearLayout.findViewById(R.id.price);
        qty_ep = linearLayout.findViewById(R.id.qty);
        ep_partChargeTextView = linearLayout.findViewById(R.id.partChargeTextView);
        ep_taxtAmtTextView = linearLayout.findViewById(R.id.taxtAmtTextView);
        partCodeEp = linearLayout.findViewById(R.id.partCode);
        totalPartAmt = linearLayout.findViewById(R.id.totalPartAmt);
        alltotalPartAmt = linearLayout.findViewById(R.id.alltotalPartAmt);
        serviceChargeTotal = linearLayout.findViewById(R.id.serviceChargeTotal);
        TextView ep_totalTextView = findViewById(R.id.totalPartTextView);

        /************QR COde scane**********/
        img_qrcode.setOnClickListener(v -> {
            //ScanActivity
            Intent intent = new Intent(LithiumEdit.this, NewScanActivity.class);
            intent.putExtra("activity", "chid_part_layout_li");
            startActivity(intent);
        });


        if (partModelArrayList != null && partModelArrayList.size() > 0) {

            ArrayAdapter<PartModel> faultCodeSpinnerAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, partModelArrayList);
            partSpinner_ep.setAdapter(faultCodeSpinnerAdapter);
            faultCodeSpinnerAdapter.setDropDownViewResource(R.layout.spinnertext);

            partSpinner_ep.setOnItemSelectedListener(new OnItemSelectedListener() {
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                    if (!partSpinner_ep.getSelectedItem().equals("Please Select") && position != 0) {

                        PartModel vocModel = (PartModel) partSpinner_ep.getSelectedItem();
                        part_code = vocModel.getPartcode();
                        part_detail = vocModel.getPartname();
                        price_ep.setText(vocModel.getSaleprice());
                        partEpPrice = vocModel.getSaleprice();
                        partEpQty = qty_ep.getText().toString();
                        partCodeEp.setText(part_code);
                        ep_partChargeTextView.setText(partEpPrice);
                        double partAmtInt = Double.parseDouble(partEpPrice);
                        double taxtAmtInt = (partAmtInt * 18) / 100;
                        ep_taxtAmtTextView.setText("" + taxtAmtInt);
                        totalPart = /*taxtAmtInt + */partAmtInt;
                        totalPartAmt.setText("" + totalPart);
                        total =/* taxtAmtInt + */partAmtInt;
                        alltotalPartAmt.setText("" + total);
                        totalService = Double.parseDouble(vocModel.getServicecost());
                        serviceChargeTotal.setText("" + totalServiceCharge);

                        saveUnique = totalPart;


                        float partCostAmount = 0;
                        for (int i = 0; i < child_layout_part.getChildCount(); i++) {
                            float priceFl = 0;
                            View vx1 = child_layout_part.getChildAt(i);
                            EditText priceEditText = vx1.findViewById(R.id.price);
                            EditText quantityEditText = vx1.findViewById(R.id.qty);
                            if (priceEditText.getText().length() > 0) {
                                priceFl = Float.parseFloat(priceEditText.getText().toString());
                            }
                            int qt = Integer.valueOf(quantityEditText.getText().toString());
                            partCostAmount += (qt * priceFl);
                        }
                        float serviceCharge = Float.parseFloat(String.valueOf(totalServiceCharge));
                        partCostAmount += serviceCharge;
                        ep_totalTextView.setText(partCostAmount + "");


                    }
                }

                public void onNothingSelected(AdapterView<?> parent) {

                }
            });

        }
        child_layout_part.addView(linearLayout);
        addPartButton.setOnClickListener(view -> {
            if (partSpinner_ep.getSelectedItemPosition() == 0) {
                Toast.makeText(LithiumEdit.this, "Please select part", Toast.LENGTH_SHORT).show();
                return;
            }
            partViewLayout();
        });


        removePartButton.setOnClickListener(v -> removeViewForPart(v));
    }

    public void addViewForFault2() {

        LinearLayout linearLayout = (LinearLayout) getLayoutInflater().inflate(R.layout.child_fault_repair_layout, null);
        ChildFaultRepairLayoutBinding childLayoutProblemSolutionBinding = ChildFaultRepairLayoutBinding.bind(linearLayout);
        childLayoutProblemSolutionBinding.partLinLay.setVisibility(GONE);
        childLayoutProblemSolutionBinding.faultyPartReturnLayout.setVisibility(GONE);
        childLayoutProblemSolutionBinding.priceLinLay.setVisibility(GONE);
        childLayoutProblemSolutionBinding.qtyLinLay.setVisibility(GONE);

        ArrayAdapter<VocModel> faultCodeSpinnerAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, pro_LIst);
        childLayoutProblemSolutionBinding.probObserSpinner.setAdapter(faultCodeSpinnerAdapter);

        ArrayAdapter<SolutionModel> repairCodeSpinnerAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, solList);
        childLayoutProblemSolutionBinding.solGivenSpinner.setAdapter(repairCodeSpinnerAdapter);
        repairCodeSpinnerAdapter.setDropDownViewResource(R.layout.spinnertext);

        child_layout_fault.addView(linearLayout);

    }
    public void addViewForFault() {

        LinearLayout linearLayout = (LinearLayout) getLayoutInflater().inflate(R.layout.child_fault_repair_layout, null);
        ChildFaultRepairLayoutBinding partBinding = ChildFaultRepairLayoutBinding.bind(linearLayout);

        partBinding.probObserSpinner.setPositiveButton("");
        partBinding.probObserSpinner.setTitle("");
        partBinding.customerFaultyPartSpinner.setPositiveButton("");
        partBinding.customerFaultyPartSpinner.setTitle("");
        partBinding.solGivenSpinner.setPositiveButton("");
        partBinding.solGivenSpinner.setTitle("");
        partBinding.partSpinner.setPositiveButton("");
        partBinding.partSpinner.setTitle("");

        partcodename_fault = linearLayout.findViewById(R.id.partcodename_fault);
        oldSerialInput = linearLayout.findViewById(R.id.old_serial_txt);
        p_consume_sNSRCIV = linearLayout.findViewById(R.id.p_consume_sNSRCIV);
        p_consume_img_serial_GL = linearLayout.findViewById(R.id.p_consume_img_serial_GL);
        p_consume_serialNClickIV = linearLayout.findViewById(R.id.p_consume_serialNClickIV);
        old_serail_serialNClickIV = linearLayout.findViewById(R.id.old_serail_serialNClickIV);
        old_serail_img_serial_GL = linearLayout.findViewById(R.id.old_serail_img_serial_GL);
        old_serail_sNSRCIV = linearLayout.findViewById(R.id.old_serail_sNSRCIV);
        oldSerialLinLay = linearLayout.findViewById(R.id.oldSerialLinLay);
        serialSpinner = linearLayout.findViewById(R.id.serial_spin);

        Spinner faultypart_return_Spinner = linearLayout.findViewById(R.id.faulty_part_return_Spinner);
        LinearLayout ll_autocompleate = linearLayout.findViewById(R.id.ll_autocompleate);
        Spinner pcb_repairSpinner = linearLayout.findViewById(R.id.pcb_repairSpinner);
        TextView pcb_repairable_val = linearLayout.findViewById(R.id.pcb_repairable_val);
        TextView pcb_price = linearLayout.findViewById(R.id.pcb_price);

        EditText priceEditText = linearLayout.findViewById(R.id.priceEditText);
        EditText quantityEditText = linearLayout.findViewById(R.id.quantityEditText);
        LinearLayout qtyLinLay = linearLayout.findViewById(R.id.qtyLinLay);
        final EditText partid = linearLayout.findViewById(R.id.part_code_txt);

        LinearLayout newSerialLinLay = linearLayout.findViewById(R.id.newSerialLinLay);
        LinearLayout newSerialEditLinLay = linearLayout.findViewById(R.id.new_SerialLinLay);
        LinearLayout priceLinLay = linearLayout.findViewById(R.id.priceLinLay);
        LinearLayout partLinLay = linearLayout.findViewById(R.id.partLinLay);
        LinearLayout pcbRepairableLay = linearLayout.findViewById(R.id.pcbRepairableLay);
        TextView vocCode = linearLayout.findViewById(R.id.vocCode);
        TextView partCode1 = linearLayout.findViewById(R.id.partCode);
        TextView solCode = linearLayout.findViewById(R.id.solCode);

        EditText new_serial_txt = linearLayout.findViewById(R.id.new_serial_txt);


        if(ServerNameKt.isWMSBuild()){
            partBinding.oldSerialScanBtn.setVisibility(VISIBLE);
        }
        else{
            partBinding.oldSerialScanBtn.setVisibility(GONE);
        }

        initPartReplacedView();
        InWrantyFieldVisable(partBinding);
        initPartReplacedListener(partBinding,child_layout_fault.getChildCount()-1);
        ReplacementPartEdWatchers(partBinding);


        if (pro_LIst != null && !pro_LIst.isEmpty()) {

            ArrayAdapter<VocModel> faultCodeSpinnerAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, pro_LIst);
            faultCodeSpinnerAdapter.setDropDownViewResource(R.layout.spinnertext);
            partBinding.probObserSpinner.setAdapter(faultCodeSpinnerAdapter);

            partBinding.probObserSpinner.setOnItemSelectedListener(new OnItemSelectedListener() {
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                    try {

                        VocModel vocModel = (VocModel) partBinding.probObserSpinner.getSelectedItem();
                        voc_code = vocModel.getVoc_code();
                        voc_detail = vocModel.getDetails();
                        voc_id = vocModel.getId();
                        vocCode.setText(voc_code);


                        if(otherMake(partBinding.probObserSpinner.getSelectedItem().toString()) || ( partBinding.solGivenSpinner.getSelectedItem()!=null &&
                                otherMake(partBinding.solGivenSpinner.getSelectedItem().toString()))){

                            // solutionGiveVisible(false,partBinding);

                            hidePartLayout(partBinding);

                            //setTotalAmount(); //16Oct2025

                            hidePartAddAndRemoveLty(false);

                            partBinding.faultyPartReturnLayout.setVisibility(GONE);

                            if(partBinding.probObserSpinner.getSelectedItem().toString().startsWith(getResources().getString(R.string.FOUNDOK))){
                                foundOkPlaymentLtyValidation(partBinding);
                                otherMakeValidation(true);
                            }else{
                                showPaymentLayout();
                                otherMakeValidation(false);
                            }
                        }
                        else{

                            solutionGiveVisible(true, partBinding);
                            foundOkPlaymentLtyValidation(partBinding);
                        }
                    }
                    catch (Exception e) {
                        Log.d("Exception",e.toString());
                    }


                }

                public void onNothingSelected(AdapterView<?> parent) {

                }
            });



            if (stockList1==null && stockList1.isEmpty()) {
                if(stockList1==null){
                    Stock stock1 = new Stock();
                    stock1.setPartname("Please Select");
                    stock1.setPartSerial("");
                    stockList1.add(stock1);
                }
                Toast.makeText(LithiumEdit.this, "No Part Issued to you", Toast.LENGTH_LONG).show();
            }


            ArrayAdapter<Stock> stockEngArrayAdapter = new ArrayAdapter<>(LithiumEdit.this, R.layout.spinnertext1, stockList1);
            stockEngArrayAdapter.setDropDownViewResource(R.layout.spinnertext);
            partBinding.partSpinner.setAdapter(stockEngArrayAdapter);

            ArrayList<String> YNList = new ArrayList<>();
            YNList.add(0, "Please Select");
            YNList.add("Yes");
            YNList.add("No");

            ArrayAdapter<String> pcbRepairableAdapter = new ArrayAdapter<String>(this, R.layout.spinnertext, YNList);
            pcbRepairableAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            pcb_repairSpinner.setAdapter(pcbRepairableAdapter);


        }

        ArrayAdapter<SolutionModel> repairCodeSpinnerAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, solList);
        partBinding.solGivenSpinner.setAdapter(repairCodeSpinnerAdapter);
        repairCodeSpinnerAdapter.setDropDownViewResource(R.layout.spinnertext);

        final Stock[] selection = new Stock[1];

        partBinding.faultyPartReturnSpinner.setOnItemSelectedListener(new OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                if(stockList1.isEmpty()){
                    Toast.makeText(LithiumEdit.this, "Part is not found user inventory is empty", Toast.LENGTH_SHORT).show();
                    partBinding.faultyPartReturnSpinner.setSelection(0);
                }else{
                    Stock stock = stockList1.get(partBinding.partSpinner.getSelectedItemPosition());

                    if (i != 0 && partLinLay.getVisibility() == VISIBLE) {
                        if (stockList1.get(partBinding.partSpinner.getSelectedItemPosition()).getPart_group().equalsIgnoreCase("PCB")) {
                            pcbRepairableLay.setVisibility(VISIBLE);
                        } else {
                            pcbRepairableLay.setVisibility(GONE);
                            pcb_repairSpinner.setSelection(0);
                        }
                    }

                    if(ServerNameKt.isWMSBuild() && isWtyOut() && i!=2 && partBinding.oldSerialScanBtn.getVisibility() == GONE &&
                            partBinding.partSpinner.getSelectedItemPosition()!=0 && stock.getPartSerial().equalsIgnoreCase("Y") ){

                        if(child_layout_fault.getChildCount()!=0 && !stockList1.get(child_layout_fault.getChildCount()-1).isDummyGenerated()){
                            partBinding.oldSerialScanBtn.setVisibility(VISIBLE);
                        }

                        partBinding.oldSerialLinLay.setVisibility(VISIBLE);
                    }

                    if(faultypart_return_Spinner.getSelectedItemPosition() == 2){
                        pcbRepairableLay.setVisibility(GONE);
                        pcb_repairSpinner.setSelection(0);

                        if(ServerNameKt.isWMSBuild() && isWtyOut()){
                            partBinding.oldSerialScanBtn.setVisibility(GONE);
                            partBinding.oldSerialLinLay.setVisibility(GONE);
                        }

                        //// Case NO ////
                        if (partBinding.partSpinner.getSelectedItemPosition() != 0) {
                            //double amountOfPart = Double.parseDouble(stock.getPrice());
                            double amountOfPart = Double.parseDouble(partPrice(stock));
                            double additional_price = Double.parseDouble(stock.getAdditional_price());

                            double twiceOfPartCost = amountOfPart + additional_price;

                            /*Ravi sir - remove this */
                       /* double twiceOfPartCost = 0.0;
                        if (additional_price > 0.0) {
                            twiceOfPartCost = amountOfPart + additional_price;
                        } else {
                            twiceOfPartCost = 2 * amountOfPart;
                        }*/

                            // priceEditText.setText(String.format("%s", twiceOfPartCost)); //16Oct2025
                            setPartPriceOnCloser(priceEditText,String.format("%s", twiceOfPartCost));
                        }

                        flagFaulty = "N";

                    }
                    else if (child_layout_fault.getChildCount() > 0) {
                        double amountOfPart = Double.parseDouble(stock.getPrice());
                        if (faultypart_return_Spinner.getSelectedItemPosition() == 1 && pcb_repairSpinner.getSelectedItemPosition() == 2) {
                            /* Case Faulty:Y and PCB: N */

                            double twiceOfPartCost = 1.5 * amountOfPart;

                            if(pcbRepairableLay.getVisibility()==VISIBLE && pcb_repairSpinner.getSelectedItemPosition() == 2){
                                // double dd = 2*amountOfPart;
                                double dd = 1.5*amountOfPart;
                                // priceEditText.setText(String.format(String.valueOf(dd))); //16Oct2025
                                setPartPriceOnCloser(priceEditText,String.format(String.valueOf(dd)));
                            }else{
                                // priceEditText.setText(String.format("%s", twiceOfPartCost)); //16Oct2025
                                setPartPriceOnCloser(priceEditText,String.format("%s", twiceOfPartCost));
                            }
                            flagFaulty = "Y";
                        }
                        else {
                            if(pcbRepairableLay.getVisibility()==VISIBLE && pcb_repairSpinner.getSelectedItemPosition() == 1){
                                /* Case Faulty:Y and PCB: Y */
                                if(stock.isUnderDays()){
                                    // priceEditText.setText("0.00");//16Oct2025
                                    setPartPriceOnCloser(priceEditText,"0.00");
                                }
                                else{
                                    pcb_price.setText(stock.getPrice());
                                    //  priceEditText.setText(pcb_price.getText().toString()); //16Oct2025
                                    setPartPriceOnCloser(priceEditText,pcb_price.getText().toString());
                                    flagFaulty = "Y";
                                }
                            }
                            else{
                                /* Case Faulty:Y and PCB: N */

                                if(pcbRepairableLay.getVisibility()==VISIBLE && pcb_repairSpinner.getSelectedItemPosition() == 2){
                                    double dd = 1.5*amountOfPart;
                                    // priceEditText.setText(String.format(String.valueOf(dd))); //16Oct2025
                                    setPartPriceOnCloser(priceEditText,String.format(String.valueOf(dd)));
                                }else{
                                    pcb_price.setText(stock.getPrice());
                                    // priceEditText.setText(pcb_price.getText().toString()); //16Oct2025
                                    setPartPriceOnCloser(priceEditText,pcb_price.getText().toString());
                                    flagFaulty = "Y";
                                }

                            }

                        }

                    }
                    else {
                        //// Case Yes No Part Selected ////
                        if(pcbRepairableLay.getVisibility()==VISIBLE && pcb_repairSpinner.getSelectedItemPosition() == 1){
                            /* Case Faulty:Y and PCB: Y */
                            if(stock.isUnderDays()){
                                // priceEditText.setText("0.00"); ////16Oct2025
                                setPartPriceOnCloser(priceEditText,"0.00");
                            }
                            else{
                                //priceEditText.setText(pcb_price.getText().toString()); ////16Oct2025
                                flagFaulty = "Y";
                                setPartPriceOnCloser(priceEditText,pcb_price.getText().toString());
                            }
                        }
                        else{
                            /* Case Faulty:Y and PCB: N */
                            // priceEditText.setText(pcb_price.getText().toString()); //16Oct2025
                            flagFaulty = "Y";

                            setPartPriceOnCloser(priceEditText,pcb_price.getText().toString());
                        }

                    }
                }


                if(i==0){
                    pcbRepairableLay.setVisibility(GONE);
                    pcb_repairSpinner.setSelection(0);
                }

                if(partBinding.oldSerialVerifyBtn.getVisibility()==VISIBLE && partBinding.oldSerialVerifyBtn.getText().toString().equalsIgnoreCase(getResources().getString(R.string.valid))){
                    partBinding.oldSerialScanBtn.setVisibility(GONE);
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        partBinding.customerFaultySpinner.setOnItemSelectedListener(new OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
                if (position != 0) {
                    if (position == 1) {
                        partBinding.faultyLayout.setVisibility(GONE);
                    }
                    else {
                        partBinding.faultyLayout.setVisibility(VISIBLE);
                        if (alterPart_List != null && alterPart_List.size() > 0) {
                            ArrayAdapter<Stock> alterPartAdpter = new ArrayAdapter<>(LithiumEdit.this, R.layout.spinnertext1, alterPart_List);
                            partBinding.customerFaultyPartSpinner.setAdapter(alterPartAdpter);
                            alterPartAdpter.setDropDownViewResource(R.layout.spinnertext);

                        }
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
                partBinding.faultyLayout.setVisibility(GONE);
            }
        });

        partBinding.customerFaultyPartSpinner.setOnItemSelectedListener(new OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (i != 0) {
                    String partcode = alterPart_List.get(partBinding.customerFaultyPartSpinner.getSelectedItemPosition()).getPartcode();
                    partBinding.partCode1.setText(partcode);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });

        partBinding.partSpinner.setOnItemSelectedListener(new OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if(position!=0){

                    String partCode = stockList1.get(position).getPartcode();
                    Integer layout = child_layout_fault.getChildCount();

                    if(partChanged(layout)){
                        String oldPartCode =layoutPartCodeMap.get(layout);
                        partChanged(oldPartCode);
                    }

                    if(currtPartQtyMap.containsKey(partCode)){
                        Integer qty = currtPartQtyMap.get(partCode)+1;
                        currtPartQtyMap.put(partCode,qty);
                    }else{
                        currtPartQtyMap.put(partCode,1);
                    }

                    layoutPartCodeMap.put(layout,partCode);
                    viewModel.setBomPartQty(model_id,partCode);

                }

                if(!partBinding.partSpinner.getSelectedItem().toString().equals("Please Select")) {

                    if(faultypart_return_Spinner.isEnabled()){
                        faultypart_return_Spinner.setSelection(0);
                    }

                    amcCollectedSpinner.setSelection(0);
                    partBinding.customerFaultySpinner.setSelection(0);

                    if(partBinding.probObserSpinner.getVisibility() == VISIBLE) {
                        partBinding.customerFaultyPartSpinner.setSelection(0);
                        if (alterPart_List != null && !alterPart_List.isEmpty()) {
                            ArrayAdapter<Stock> alterPartAdpter = new ArrayAdapter<>(LithiumEdit.this, R.layout.spinnertext1, alterPart_List);
                            partBinding.customerFaultyPartSpinner.setAdapter(alterPartAdpter);
                            alterPartAdpter.setDropDownViewResource(R.layout.spinnertext);
                        }
                    }

                    Stock StockEng = (Stock) partBinding.partSpinner.getSelectedItem();
                    partCode = StockEng.getPartcode();

                    if (!stockList1.get(position).getUom().equalsIgnoreCase("PCS")) {
                        quantityEditText.setEnabled(true);
                        quantityEditText.setClickable(true);
                    }
                    else {
                        quantityEditText.setEnabled(false);
                        quantityEditText.setClickable(false);
                    }

                    quantityEditText.setText("1");
                    String avlQty = StockEng.getFreshQty();

                    if (partConsumedList.size() == child_layout_fault.getChildCount()) {
                        partConsumedList.set(child_layout_fault.getChildCount() - 1, partCode);
                    }
                    else {
                        int a = partConsumedList.size();
                        partConsumedList.add(a, partCode);
                    }

                    if (partBinding.partSpinner.getSelectedItemPosition() > 0 && countFrequencies(partConsumedList, partCode, Integer.parseInt(avlQty))) {
                        Toast.makeText(LithiumEdit.this, "You can not consume more then stock qty", Toast.LENGTH_SHORT).show();
                        partBinding.partSpinner.setSelection(0);
                        return;
                    }

                    partCode1.setText(partCode);

                    selection[0] = (Stock) parent.getItemAtPosition(position);

                    String priceOfPart = selection[0].getPrice();

                    serialize = selection[0].getPartSerial();
                    partid.setText(selection[0].getPartcode());
                    pcb_price.setText(selection[0].getPrice());

                    if (selection[0].getPart_group().equalsIgnoreCase("PCB")) {
                        pcbRepairableLay.setVisibility(VISIBLE);
                    }
                    else {
                        pcbRepairableLay.setVisibility(GONE);
                    }

                    dataSyncService.getMethod(BASE_URL+WebApi.GET_PART_SERIAL + sharedPrefs.getEngId() + "&partcode=" + selection[0].getPartcode(), 17);
                    dataSyncService.getMethod(BASE_URL+WebApi.getAlternate_Part + selection[0].getPartcode(), 22);

                    // priceEditText.setText(selection[0].getPrice()); // //@kajal16Oct2025

                    partPrice = selection[0].getPrice();

                    // setTotalAmount(); //@kajal16Oct2025

                    setPartPriceOnCloser(priceEditText,selection[0].getPrice());

                    qtyFault = quantityEditText.getText().toString();

                    if (serialize.equalsIgnoreCase("N")) {
                        newSerialLinLay.setVisibility(GONE);
                        newSerialEditLinLay.setVisibility(GONE);
                        qtyLinLay.setVisibility(VISIBLE);
                        oldSerialLinLay.setVisibility(GONE);
                        ll_autocompleate.setVisibility(GONE);
                    }
                    else if (serialize.equalsIgnoreCase("Y")) {
                        newSerialLinLay.setVisibility(GONE);
                        newSerialEditLinLay.setVisibility(VISIBLE);
                        qtyLinLay.setVisibility(VISIBLE);
                        oldSerialLinLay.setVisibility(VISIBLE);
                        ll_autocompleate.setVisibility(VISIBLE);
                        oldSerial = oldSerialInput.getText().toString();
                        new_serial_txt.setText(partcodename_fault.getText().toString());
                    }


                }
                else {
                    partCode1.setText("");
                    partid.setText("");
                    // priceEditText.setText(""); //16Oct2025
                    quantityEditText.setText("1");
                    if (partBinding.faultyLayout.getVisibility() == VISIBLE) {
                        partBinding.customerFaultyPartSpinner.setSelection(0);
                    }

                    // setTotalAmount();  //@kajal16Oct2025

                    setPartPriceOnCloser(priceEditText,"");
                }

                if(partBinding.probObserSpinner.getSelectedItem()!=null){
                    if(partBinding.probObserSpinner.getSelectedItem().toString().startsWith(getResources().getString(R.string.FOUNDOK))){
                        showResponse("Invalid Replacement","Part can not Replace in Found OK Observation");
                    }
                }

                if(position!=0){

                    if(partBinding.newSerialLinLay.getVisibility()==VISIBLE){
                        verifyNewSerialWithInventory(partBinding.newSerialLinLay.getVisibility()==VISIBLE,partBinding.newSerialTxt.getText().toString(),partBinding.newSerialVerifyPb,partBinding.newSerialVerifyBtn,stockList1.get(position).getPartcode(),partBinding);
                    }

                    verifyOldSerialWithTrioDetails(partBinding.oldSerialLinLay.getVisibility()==VISIBLE,partBinding.oldSerialTxt.getText().toString(),partBinding.oldSerialVerifyPb,partBinding.oldSerialVerifyBtn,stockList1.get(position).getPartcode(),partBinding);


                }

                serviceChargeValidation();
            }

            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        partBinding.pcbRepairSpinner.setOnItemSelectedListener(new OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if(stockList1.isEmpty()){
                    Toast.makeText(LithiumEdit.this, "Part is not found user inventory is empty", Toast.LENGTH_SHORT).show();
                    partBinding.pcbRepairSpinner.setSelection(0);
                }else if (pcb_repairSpinner.getSelectedItemPosition() == 2) {
                    //// Case NO ////

                    if (!priceEditText.getText().toString().isEmpty()) {

                        // priceEditText.setText(""); //16Oct2025
                        setPartPriceOnCloser(priceEditText,"");
                        Stock stock = stockList1.get(partBinding.partSpinner.getSelectedItemPosition());
                        String price = partPrice(stock);
                        double amountOfPart = Double.parseDouble(price);
                        double additional_price = Double.parseDouble(stock.getAdditional_price());

                        /*TODO if pc==n && faulty==n  then part price * 2*/
                        /*change by  babu date 19/07/2022*/

                        if(faultypart_return_Spinner.getSelectedItemPosition() == 2 && pcb_repairSpinner.getSelectedItemPosition() == 2) {
                            double twiceOfPartCost = 0.0;
                            if (additional_price > 0.0) {
                                twiceOfPartCost = amountOfPart + additional_price;
                            } else {
                                twiceOfPartCost = 2 * amountOfPart;
                            }

                            // priceEditText.setText(String.format(String.valueOf(twiceOfPartCost))); //16Oct2025
                            pcb_price.setText(String.format("%s", twiceOfPartCost));
                            setPartPriceOnCloser(priceEditText,String.format(String.valueOf(twiceOfPartCost)));
                        }
                        else {
                            // faulty Y
                            double twiceOfPartCost = 0.0;

                            if(isLithiumBuild()){
                                twiceOfPartCost = 2 * amountOfPart;
                            }else{
                                twiceOfPartCost = 1.5 * amountOfPart;
                            }

                            pcb_price.setText(String.format("%s", twiceOfPartCost));
                            // priceEditText.setText(String.format("%s", twiceOfPartCost)); //16Oct2025
                            setPartPriceOnCloser(priceEditText,String.format("%s", twiceOfPartCost));
                        }

                        pcb_repairable_val.setText("No");

                        /*change by  babu date 21/09/2022*/
                        if(warr_st.getText().toString().equalsIgnoreCase("IN")) {
                            // priceEditText.setText(stock.getPrice()); //16Oct2025
                            pcb_repairable_val.setText("No");
                            pcb_price.setText(stock.getPrice());
                            setPartPriceOnCloser(priceEditText,stock.getPrice());
                        }


                    }

                    //flagFaulty = "N";
                }
                else {

                    //// Case pcb:Yes ////


                    Stock stock = stockList1.get(partBinding.partSpinner.getSelectedItemPosition());


                    if(faultypart_return_Spinner.getSelectedItemPosition() == 2 && pcb_repairSpinner.getSelectedItemPosition() == 1) {
                        /// Case Faulty:N and Pcb:Y////
                        double amountOfPart = Double.parseDouble(stock.getPrice());
                        double additional_price = Double.parseDouble(stock.getAdditional_price());

                        double twiceOfPartCost;
                        if(additional_price > 0.0) {
                            twiceOfPartCost = amountOfPart + additional_price;
                        }
                        else {
                            twiceOfPartCost = 2 * amountOfPart;
                        }

                        // priceEditText.setText(String.format("%s", twiceOfPartCost)); //////16Oct2025
                        pcb_price.setText(String.format("%s", twiceOfPartCost));
                        setPartPriceOnCloser(priceEditText,String.format("%s", twiceOfPartCost));

                    }
                    else {
                        /// Case Faulty:Y and Pcb:Y////
                        if(faultypart_return_Spinner.getSelectedItemPosition() == 1){
                            if(stock.isUnderDays()){
                                //priceEditText.setText("0.00"); ////16Oct2025
                                setPartPriceOnCloser(priceEditText,"0.00");
                                pcb_price.setText(stock.getPrice());
                            }else{
                                // priceEditText.setText(stock.getPrice()); ////16Oct2025
                                pcb_price.setText(stock.getPrice());
                                setPartPriceOnCloser(priceEditText,stock.getPrice());
                            }
                        }else{
                            // priceEditText.setText(stock.getPrice()); //16Oct2025
                            pcb_price.setText(stock.getPrice());
                            setPartPriceOnCloser(priceEditText,stock.getPrice());
                        }

                    }

                    pcb_repairable_val.setText("Yes");



                }




            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        partBinding.solGivenSpinner.setOnItemSelectedListener(new OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                isFoundOkSolutionGiven = false;
                isOtherMakeSolutionGiven = false;


                try {

                    SolutionModel solutionModel = (SolutionModel)  partBinding.solGivenSpinner.getSelectedItem();

                    solutionCode = solutionModel.getSolutioncode();

                    solCode.setText(solutionCode);
                    serviceChargeValidation();
                    setTotalAmount();
                    new_serial_txt.setText("");
                    partBinding.partSpinner.setSelection(0);
                    oldSerialInput.setText("");


                    if(isLithiumBuild()){
                        /* Compiled - UAT Eng app & Web (sheet point- 60 ) 15Dec2026 */
                        if(solutionModel.getPart_replace().equalsIgnoreCase("Y")){
                            InWrantyFieldVisable(partBinding);
                            partBinding.customerFaultyLty.setVisibility(VISIBLE);
                        }else{
                            partBinding.faultyPartReturnLayout.setVisibility(GONE);
                            partBinding.customerFaultyLty.setVisibility(GONE);
                            partBinding.faultyLayout.setVisibility(GONE);
                            partBinding.customerFaultyPartSpinner.setSelection(0);
                        }
                    }


                    if(partBinding.solGivenSpinner.getSelectedItem().toString().equalsIgnoreCase(getResources().getString(R.string.FOUNDOK))){

                        hidePartLayout(partBinding);

                        // setTotalAmount(); //16Oct2025

                        hidePartAddAndRemoveLty(false);

                        otherMakeValidation(true);

                        partBinding.faultyPartReturnLayout.setVisibility(GONE);

                        foundOkPlaymentLtyValidation(partBinding);

                        isFoundOkSolutionGiven = true;

                        serviceChargeValidation(getResources().getString(R.string.FOUNDOK));

                    }
                    else if(otherMake(partBinding.solGivenSpinner.getSelectedItem().toString())){


                        hidePartLayout(partBinding);

                        // setTotalAmount(); //16Oct2025

                        showPaymentLayout();

                        hidePartAddAndRemoveLty(false);

                        otherMakeValidation(false);

                        partBinding.faultyPartReturnLayout.setVisibility(GONE);

                        isOtherMakeSolutionGiven = true;

                        serviceChargeValidation(getResources().getString(R.string.OtherMake));

                    }
                    else if (position != 0) {

                        updateTotalAmt("");

                        amcCollectedLay.setVisibility(VISIBLE);
                        if(binding.warSt.getText().toString().startsWith("IN")){
                            binding.paylay.setVisibility(GONE);
                            binding.billToLayout.setVisibility(GONE);
                            receiveable_amt_layout.setVisibility(GONE);
                        }

                        partBinding.faultyPartReturnLayout.setVisibility(VISIBLE); //@kajalNot29OctScanFlag

                        if(binding.warSt.getText().toString().startsWith("IN")){
                            partBinding.faultyPartReturnSpinner.setSelection(1);
                            partBinding.faultyPartReturnSpinner.setEnabled(false);
                        }


                        otherMakeValidation(true);
                        /* @kajal_serverce charge delete =>setupServiceCharge();*/
                        // setupServiceCharge();
                        hidePartAddAndRemoveLty(true);


                        if ( partBinding.solGivenSpinner.getSelectedItem().toString().equalsIgnoreCase("CONNECTOR REPLACED") ||
                                partBinding.solGivenSpinner.getSelectedItem().toString().equalsIgnoreCase("CONNECTOR TIGHTENED") ||
                                partBinding.solGivenSpinner.getSelectedItem().toString().equalsIgnoreCase("RESOLDERING DONE")) {
                            locationOnPCBLin.setVisibility(VISIBLE);
                        }
                        else {
                            locationOnPCBLin.setVisibility(GONE);
                        }

                        if(partBinding.probObserSpinner.getSelectedItem()!=null){
                            if(partBinding.probObserSpinner.getSelectedItem().toString().startsWith(getResources().getString(R.string.FOUNDOK)) &&
                                    partBinding.solGivenSpinner.getSelectedItem().toString().equalsIgnoreCase("PART REPLACED")){
                                showResponse("Invalid Replacement","Part can not Replace in Found OK Observation");
                                partBinding.solGivenSpinner.setSelection(0);
                                foundOkPlaymentLtyValidation(partBinding);
                            }
                        }

                        if (!solutionModel.getSolution().equals("Please Select")) {

                            if(solutionModel.getPart_replace().equals("Y")) {
                                partLinLay.setVisibility(VISIBLE);
                                priceLinLay.setVisibility(VISIBLE);
                                qtyLinLay.setVisibility(VISIBLE);
                                ll_autocompleate.setVisibility(VISIBLE);
                                quantityEditText.setText("1");
                                newSerialEditLinLay.setVisibility(GONE);
                                oldSerialLinLay.setVisibility(GONE);

                            }
                            else {
                                ll_autocompleate.setVisibility(GONE);
                                partLinLay.setVisibility(GONE);
                                priceLinLay.setVisibility(GONE);
                                qtyLinLay.setVisibility(GONE);
                                newSerialEditLinLay.setVisibility(GONE);
                                oldSerialLinLay.setVisibility(GONE);

                                pcbRepairableLay.setVisibility(GONE);
                                pcb_price.setText("0");
                                // priceEditText.setText("0"); //16Oct2025
                                quantityEditText.setText("0");
                                partCode1.setText("");
                                partid.setText("");
                                //  setTotalAmount(); //16Oct2025
                                setPartPriceOnCloser(priceEditText,"0");

                            }

                        }

                    }


                } catch (Exception e) {
                    Log.e("solution", ""+e.getMessage());
                }


            }

            public void onNothingSelected(AdapterView<?> parent) {}

        });


        child_layout_fault.addView(linearLayout);

         editTextMap.put( partBinding.oldSerialTxt.getText().toString(),child_layout_fault.getChildCount()-1);
        Log.d("TESTMICROTECK", "child =" + (child_layout_fault.getChildCount() - 1));
    }

    private void initPartReplacedView() {

        selectedSerial = "";

        String getSerial = oldSerialInput.getText().toString();

        if (!selectedSerial.contains(getSerial)) {
            if (!selectedSerial.isEmpty()) {
                selectedSerial = selectedSerial + ",'" + getSerial + "'";
            } else {
                selectedSerial = selectedSerial + "'" + getSerial + "'";
            }
        }

    }

    int oldBTCLength = -1;
    int newBTCLength = -1;
    int newVerifyLength = -1;
    int oldVerifyLength = -1;



    private void QuotationEdWatchers(PartQuotationViewBinding quotationBinding,String partcode) {

        quotationBinding.oldSerialTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                DummySerialFieldHelper.onBeforeTextChanged(quotationBinding.oldSerialTxt, s, start, count, after);
                if (!DummySerialFieldHelper.hasActiveDummy(quotationBinding.oldSerialTxt)
                        && !DummySerialFieldHelper.isInternalUpdate(quotationBinding.oldSerialTxt)) {
                    oldSerialBTC(s, quotationBinding);
                }
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (DummySerialFieldHelper.isInternalUpdate(quotationBinding.oldSerialTxt)) {
                    return;
                }
                if (s.toString().isEmpty()) {
                    if (ServerNameKt.isWMSBuild()) {
                        quotationBinding.oldSerialScanBtn.setVisibility(VISIBLE);
                    }
                    quotationBinding.imgQrcodeOld.setVisibility(VISIBLE);
                } else if (!oldSerailQrcode) {
                    quotationBinding.oldSerialScanBtn.setVisibility(GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (DummySerialFieldHelper.handleAfterTextChanged(
                        quotationBinding.oldSerialTxt,
                        s,
                        dummySerialMap,
                        () -> {
                            isDummaryGeneratted = false;
                            if (ServerNameKt.isWMSBuild()) {
                                quotationBinding.oldSerialScanBtn.setVisibility(VISIBLE);
                            }
                            quotationBinding.imgQrcodeOld.setVisibility(VISIBLE);
                            quotationBinding.oldSerialVerifyPb.setVisibility(GONE);
                            quotationBinding.oldSerialVerifyBtn.setVisibility(GONE);
                        })) {
                    return;
                }
                if (s.toString().isEmpty()) {
                    quotationBinding.oldSerialVerifyPb.setVisibility(GONE);
                    quotationBinding.oldSerialVerifyBtn.setVisibility(GONE);
                }
                oldSerialATC(s, quotationBinding, partcode);
            }
        });
        quotationBinding.newSerialEd.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                newSerialBTC(s,quotationBinding);

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                newSerialATC(s,quotationBinding,partcode);
            }
        });
    }
    private void newSerialBTC(CharSequence s, ViewBinding childBinding) {

        if(viewModel.isWMSBuild()) {

            Button newSerialVerifyBtn = null;
            ProgressBar newSerialVerifyPb = null;

            if (childBinding instanceof ChildFaultRepairLayoutBinding bindChild) {

                newSerialVerifyBtn = bindChild.newSerialVerifyBtn;
                newSerialVerifyPb = bindChild.newSerialVerifyPb;

            } else if (childBinding instanceof PartQuotationViewBinding bindChild) {

                newSerialVerifyBtn = bindChild.newSerialVerifyBtn;
                newSerialVerifyPb = bindChild.newSerialVerifyPb;

            }

            if (newSerialVerifyBtn == null) return;


            if (s.length() < 10) {
                newSerialVerifyPb.setVisibility(GONE);
                newSerialVerifyBtn.setVisibility(GONE);
                return;
            }

            if (s.length() == 9) {
                newBTCLength = -1;
                return;
            }

            if (newBTCLength < s.length()) {

                newSerialVerifyPb.setVisibility(GONE);
                newSerialVerifyBtn.setVisibility(GONE);

                if (newBTCLength == -1) {
                    newBTCLength = s.toString().length();
                } else {
                    newBTCLength++;
                }

            } else {

                if (newBTCLength != -1) {
                    newBTCLength--;
                }

            }
        }
    }
    private void oldSerialBTC(CharSequence s, ViewBinding childBinding) {

        if(viewModel.isWMSBuild()) {
            Button oldSerialVerifyBtn = null;
            ProgressBar oldSerialVerifyPb = null;
            Button oldSerialFlagTV = null;

            if (childBinding instanceof ChildFaultRepairLayoutBinding bindChild) {

                oldSerialVerifyBtn = bindChild.oldSerialVerifyBtn;
                oldSerialVerifyPb = bindChild.oldSerialVerifyPb;
                oldSerialFlagTV = bindChild.oldSerialScanBtn;

            } else if (childBinding instanceof PartQuotationViewBinding bindChild) {

                oldSerialVerifyBtn = bindChild.oldSerialVerifyBtn;
                oldSerialVerifyPb = bindChild.oldSerialVerifyPb;
                oldSerialFlagTV = bindChild.oldSerialScanBtn;

            }



           /* if(oldSerialFlagTV!=null && sharedPrefs.getNotScanAttempt()>2){
                oldSerialFlagTV.setVisibility(VISIBLE);
            }*/

            if (oldSerialVerifyBtn == null) return;

            if (s.toString().isEmpty()) {
                oldSerialVerifyPb.setVisibility(GONE);
                oldSerialVerifyBtn.setVisibility(GONE);
                return;
            }

            if (s.length() == 9) {
                oldBTCLength = -1;
                return;
            }
            if (s.length() < 10) {

                oldSerialVerifyPb.setVisibility(GONE);
                oldSerialVerifyBtn.setVisibility(GONE);
                return;
            }

            if (oldBTCLength < s.length()) {

                oldSerialVerifyPb.setVisibility(GONE);
                oldSerialVerifyBtn.setVisibility(GONE);

                if (oldBTCLength == -1) {
                    oldBTCLength = s.toString().length();
                } else {
                    oldBTCLength++;
                }
            } else {
                if (oldBTCLength != -1) {
                    oldBTCLength--;
                }

            }
        }
    }


    private void newSerialATC(Editable s,ViewBinding childBinding,String partcode){
        if(viewModel.isWMSBuild()) {
            try {

                EditText newSerialNumber = null;
                Button newSerialVerfiyBtn = null;
                ProgressBar newSerialVerifyPb = null;

                if (childBinding instanceof ChildFaultRepairLayoutBinding bindChild) {

                    newSerialNumber = bindChild.partcodenameFault;
                    newSerialVerfiyBtn = bindChild.newSerialVerifyBtn;
                    newSerialVerifyPb = bindChild.newSerialVerifyPb;

                } else if (childBinding instanceof PartQuotationViewBinding bindChild) {

                    newSerialNumber = bindChild.newSerialEd;
                    newSerialVerfiyBtn = bindChild.newSerialVerifyBtn;
                    newSerialVerifyPb = bindChild.newSerialVerifyPb;

                }

                if (newSerialVerfiyBtn != null) {

                    if (s.length() == 9) {
                        newVerifyLength = -1;
                    }

                    if (s.length() < 10) {
                        newSerialVerifyPb.setVisibility(GONE);
                        newSerialVerfiyBtn.setVisibility(GONE);
                        return;
                    }

                    verifyNewSerialWithInventory(true, s.toString(), newSerialVerifyPb, newSerialVerfiyBtn, partcode,childBinding);

                }

            } catch (Exception e) {
                Log.d("MicroteckCare", "Catch Exception In NewSerialATC: " + e.getMessage());
            }
        }
    }
    private void oldSerialATC(Editable s, ViewBinding childBinding, String partcode){
        if(viewModel.isWMSBuild()) {
            try {

                Button oldSerialVerifyBtn = null;
                ProgressBar oldSerialVerifyPb = null;

                if (childBinding instanceof ChildFaultRepairLayoutBinding bindChild) {
                    oldSerialVerifyBtn = bindChild.oldSerialVerifyBtn;
                    oldSerialVerifyPb = bindChild.oldSerialVerifyPb;
                } else if (childBinding instanceof PartQuotationViewBinding bindChild) {
                    oldSerialVerifyBtn = bindChild.oldSerialVerifyBtn;
                    oldSerialVerifyPb = bindChild.oldSerialVerifyPb;
                }

                if (oldSerialVerifyBtn != null && oldSerialVerifyPb != null) {
                    if (s.length() == 9) {
                        oldVerifyLength = -1;
                        return;
                    }
                    if (s.length() < 10) {
                        oldSerialVerifyPb.setVisibility(GONE);
                        oldSerialVerifyBtn.setVisibility(GONE);
                        return;
                    }

                    verifyOldSerialWithTrioDetails(true, s.toString(), oldSerialVerifyPb, oldSerialVerifyBtn, partcode, childBinding);
                }

            } catch (Exception e) {
                Log.d("MicroteckCare", "Catch Exception In OldSerialATC: " + e.getMessage());
            }
        }
    }

    private void verifyNewSerialWithInventory(boolean isContainerVisibility ,String newSerialNumberV,ProgressBar pb,Button verifyBtn,String partcode,Object childBinding) {

        if(viewModel.isWMSBuild()) {
            if (newSerialNumberV.isEmpty()) {
                pb.setVisibility(GONE);
                verifyBtn.setVisibility(GONE);
                return;
            }

            if (newSerialNumberV.length() < 10) {
                pb.setVisibility(GONE);
                return;
            }

           /* if (newSerialNumberV.length() >= 10) {
                pb.setVisibility(VISIBLE);
            }*/


            if (viewModel.isBasicRequirementFullFill(isContainerVisibility, newSerialNumberV)) {
                if (newVerifyLength < newSerialNumberV.length()) {


                    if(!isLithiumBuild()){
                        verifySerial(viewModel.isPartSerialFoundInInventory(partcode, newSerialNumberV), pb, verifyBtn,false);
                    }else{


                        if(viewModel.isPartSerialFoundInInventory(partcode, newSerialNumberV)){

                            if(Boolean.TRUE.equals(viewModel.engSerialUsedInPart.getOrDefault(newSerialNumberV, false))){
                                Toast.makeText(LithiumEdit.this, "This Serial is already used", Toast.LENGTH_SHORT).show();
                                refreshNewSerialEdittext(childBinding);
                            }else{
                                viewModel.engSerialUsedInPart.put(newSerialNumberV, true);
                                verifySerial(true, pb, verifyBtn,false);
                            }

                        }else{
                            verifySerial(false, pb, verifyBtn,false);
                        }
                    }


                    if (newVerifyLength == -1) {
                        newVerifyLength = newSerialNumberV.length();
                    } else {
                        newVerifyLength++;
                    }
                } else {
                    if (newVerifyLength != -1) {
                        newVerifyLength--;
                    }
                }
            }else{
                verifySerial(false, pb, verifyBtn,false);
            }
        }
    }

    private void refreshNewSerialEdittext(Object childBinding) {

        if (childBinding instanceof ChildFaultRepairLayoutBinding bindChild) {
            bindChild.partcodenameFault.getText().clear();
        } else if (childBinding instanceof PartQuotationViewBinding bindChild) {
            bindChild.newSerialEd.getText().clear();

        }
    }

    private void refreshOldSerialEdittext(Object childBinding) {

        if (childBinding instanceof ChildFaultRepairLayoutBinding bindChild) {
            bindChild.oldSerialTxt.getText().clear();
            bindChild.oldSerialScanBtn.setVisibility(VISIBLE);
        } else if (childBinding instanceof PartQuotationViewBinding bindChild) {
            bindChild.oldSerialTxt.getText().clear();
            bindChild.oldSerialScanBtn.setVisibility(VISIBLE);
        }
    }
    private final Map<String,Boolean> trioSerialUsedInPart = new HashMap<>();

    private void verifyOldSerialWithTrioDetails(boolean isContainerVisibility , String oldSerialNumberV, ProgressBar pb, Button verifyBtn, String partcode, Object childBinding) {

        if(viewModel.isWMSBuild()) {
            if (viewModel.getTrioDetails() == null) {
                refreshOldSerialEdittext(childBinding);
                Toast.makeText(this, "Trio Details not Available", Toast.LENGTH_SHORT).show();
                pb.setVisibility(GONE);
                verifyBtn.setVisibility(GONE);
                return;
            }

            if (oldSerialNumberV.isEmpty()) {
                pb.setVisibility(GONE);
                verifyBtn.setVisibility(GONE);
                return;
            }

            if (oldSerialNumberV.length() < 10) {
                pb.setVisibility(GONE);
                return;
            }

            if (viewModel.getTrioDetails().isEmpty()) {
                refreshOldSerialEdittext(childBinding);
                Toast.makeText(this, "Trio Details not Available", Toast.LENGTH_SHORT).show();
                pb.setVisibility(GONE);
                verifyBtn.setVisibility(GONE);
                return;
            }

            /*if (oldSerialNumberV.length() >= 10) {
                pb.setVisibility(VISIBLE);
            }*/

            if (viewModel.isBasicRequirementFullFill(isContainerVisibility, oldSerialNumberV)) {

                pb.setVisibility(GONE);

                if (oldVerifyLength < oldSerialNumberV.length()) {


                    if(!isLithiumBuild()){
                        String trioPartCode = viewModel.isTrioDetailsContainsSerial(oldSerialNumberV);
                        verifySerial(!trioPartCode.isEmpty(), pb, verifyBtn,true);
                    }else{

                        String trioPartCode = viewModel.isTrioDetailsContainsSerial(partcode, oldSerialNumberV);

                        boolean isSerialFoundInTrio = !trioPartCode.isEmpty();

                        if(isSerialFoundInTrio){

                            if(Boolean.TRUE.equals(trioSerialUsedInPart.getOrDefault(oldSerialNumberV, false))){
                                Toast.makeText(LithiumEdit.this, "This Serial is already used", Toast.LENGTH_SHORT).show();
                                refreshOldSerialEdittext(childBinding);
                            }else{

                                trioSerialUsedInPart.put(oldSerialNumberV, true);
                                verifySerial(true, pb, verifyBtn,true);
                            }

                        }else{
                            refreshOldSerialEdittext(childBinding);
                            verifySerial(false, pb, verifyBtn,true);
                        }
                    }



                    if (oldVerifyLength == -1) {
                        oldVerifyLength = oldSerialNumberV.length();
                    } else {
                        oldVerifyLength++;
                    }
                }
                else {
                    if (oldVerifyLength != -1) {
                        oldVerifyLength--;
                    }
                }
            }
            else{
                verifySerial(false, pb, verifyBtn,true);
            }
        }
    }

    private boolean partConsaptionAllValidation(boolean validateSerialValidationOnly) {
        if (repairStatusId.equalsIgnoreCase("10") && viewModel.isPaymentBuild() && isPaymentDoneCheck()) {

            //part will autofill and new and old serial as well do not check validation // @kajal10Mar2026
            return true;
        }
        else if (repairStatusId.equalsIgnoreCase("10") && !complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y")) {

            for (int i = 0; i < child_layout_fault.getChildCount(); i++) {

                View viewX = child_layout_fault.getChildAt(i);
                ChildFaultRepairLayoutBinding childBinding = ChildFaultRepairLayoutBinding.bind(viewX);

                if (!validatePartSerialsOnCloser(childBinding, i)) {
                    repairSaveBtnVisibility(true);
                    return false;
                }

                if (!faultyConsumeValidationBeforeSave(childBinding, i) && !validateSerialValidationOnly) {
                    repairSaveBtnVisibility(true);
                    return false;
                }

            }

        }
        else if (repairStatusId.equalsIgnoreCase("10") && complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y")) {
            for (int i = 0; i < binding.partQuotationParent.getChildCount(); i++) {

                View view = binding.partQuotationParent.getChildAt(i);
                PartQuotationViewBinding childBinding = PartQuotationViewBinding.bind(view);

                if (!validatePartSerialsOnCloser(childBinding, i)) {
                    repairSaveBtnVisibility(true);
                    return false;
                }
                if (!faultyConsumeValidationBeforeSaveForQuotation(childBinding, i) && !validateSerialValidationOnly) {
                    repairSaveBtnVisibility(true);
                    return false;
                }

            }
        }

        return true;
    }

    private void verifySerial(boolean isSuccessful, ProgressBar pb,Button verifyBtn , boolean fromOldSerialNumber) {

        if(!isDummaryGeneratted || !fromOldSerialNumber){

            pb.setVisibility(GONE);
            Drawable drawable= null;

            if(isSuccessful){
                drawable= getResources().getDrawable(R.drawable.cardview_bg2,null);
                showSnackBar("Verification successful.Serial no. is valid.",getResources().getColor(android.R.color.holo_green_dark));
                verifyBtn.setText(getResources().getString(R.string.valid));
            }
            else{
                drawable= getResources().getDrawable(R.drawable.cardview_red,null);
                verifyBtn.setText(getResources().getString(R.string.invalid));
            }

            verifyBtn.setBackground(drawable);

            if(!viewModel.isVisible(verifyBtn)){
                verifyBtn.setVisibility(VISIBLE);
            }
        }

        if((fromOldSerialNumber && isDummaryGeneratted)){
            isDummaryGeneratted = false;
        }


    }

    private void showSnackBar(String msg, int color) {
        Snackbar snackbar = Snackbar.make(
                findViewById(android.R.id.content),
                msg,
                Snackbar.LENGTH_SHORT
        );

        snackbar.getView().setBackgroundColor(color);

        snackbar.show();
    }


    private void ReplacementPartEdWatchers(ChildFaultRepairLayoutBinding partBinding) {

        oldSerialInput = partBinding.oldSerialTxt;

        partBinding.oldSerialTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                DummySerialFieldHelper.onBeforeTextChanged(partBinding.oldSerialTxt, s, start, count, after);
                if (!DummySerialFieldHelper.hasActiveDummy(partBinding.oldSerialTxt)
                        && !DummySerialFieldHelper.isInternalUpdate(partBinding.oldSerialTxt)) {
                    oldSerialBTC(s, partBinding);
                }
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (DummySerialFieldHelper.isInternalUpdate(partBinding.oldSerialTxt)) {
                    return;
                }
                if (s.toString().isEmpty()) {
                    if (ServerNameKt.isWMSBuild()) {
                        partBinding.oldSerialScanBtn.setVisibility(VISIBLE);
                    }
                    partBinding.imgQrcodeOld.setVisibility(VISIBLE);
                } else if (!oldSerailQrcode) {
                    partBinding.oldSerialScanBtn.setVisibility(GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (DummySerialFieldHelper.handleAfterTextChanged(
                        partBinding.oldSerialTxt,
                        s,
                        dummySerialMap,
                        () -> {
                            isDummaryGeneratted = false;
                            int idx = child_layout_fault.indexOfChild(partBinding.getRoot());
                            if (stockList1 != null && idx >= 0 && idx < stockList1.size()) {
                                stockList1.get(idx).setDummyGenerated(false);
                            }
                            if (ServerNameKt.isWMSBuild()) {
                                partBinding.oldSerialScanBtn.setVisibility(VISIBLE);
                            }
                            partBinding.imgQrcodeOld.setVisibility(VISIBLE);
                            partBinding.oldSerialVerifyPb.setVisibility(GONE);
                            partBinding.oldSerialVerifyBtn.setVisibility(GONE);
                        })) {
                    return;
                }
                try {
                    if (!s.toString().isEmpty()) {
                        if (!oldSerailQrcode) {
                            partBinding.imgLayoutOldSerial.setVisibility(VISIBLE);
                            clickImage1 = true;
                        } else {
                            partBinding.imgLayoutOldSerial.setVisibility(GONE);
                            clickImage1 = false;
                            addImageOldSNJson("", "", "S");
                        }

                        oldSerialATC(s, partBinding, viewModel.getParCodeIfAvailable(stockList1, partBinding.partSpinner.getSelectedItemPosition()));
                    } else {
                        partBinding.oldSerialVerifyPb.setVisibility(GONE);
                        partBinding.oldSerialVerifyBtn.setVisibility(GONE);
                    }
                }
                catch (Exception e) {
                }
            }
        });

        partBinding.newSerialTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                newSerialBTC(s,partBinding);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {

                String partcode = viewModel.getParCodeIfAvailable(stockList1,partBinding.partSpinner.getSelectedItemPosition());
                newSerialATC(s,partBinding,partcode);

            }
        });

        partBinding.quantityEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                String qtypart = s.toString();
                try {
                    if (partBinding.partSpinner.getSelectedItemPosition() != 0) {
                        if (Integer.parseInt(stockList1.get(partBinding.partSpinner.getSelectedItemPosition()).getFreshQty()) < Integer.parseInt(qtypart)) {
                            Toast.makeText(LithiumEdit.this, "You can not consume more then stock qty", Toast.LENGTH_SHORT).show();
                            partBinding.partSpinner.setSelection(0);

                            partBinding.quantityEditText.setText("1");
                            //  partBinding.priceEditText.setText("0"); //16Oct2025
                            //  setTotalAmount();
                            setPartPriceOnCloser(partBinding.priceEditText,"0");
                        } else {
                            if (Integer.parseInt(qtypart) == 0) {
                                partBinding.quantityEditText.setText("1");
                            }
                            setTotalAmount();
                        }

                        // TODO this conditon check alredy consume part fresh qty avilable and not avilable then part not showing in drop dwon
                        if (child_layout_fault.getChildCount() > 0) {
                            for (int a = 0; a <= child_layout_fault.getChildCount(); a++) {
                                View faultView = child_layout_fault.getChildAt(a);
                                Spinner partConsume = faultView.findViewById(R.id.partSpinner);
                                int count = 0;
                                for (int e = 0; e <= a; e++) {
                                    View faultView1 = child_layout_fault.getChildAt(e);
                                    EditText quantityEditText1 = faultView1.findViewById(R.id.quantityEditText);
                                    Spinner partConsume1 = faultView1.findViewById(R.id.partSpinner);
                                    if (stockList1.get(partConsume1.getSelectedItemPosition()).getPartcode().equals(stockList1.get(partConsume.getSelectedItemPosition()).getPartcode())) {
                                        count = count + Integer.parseInt(quantityEditText1.getText().toString());
                                        if (count > Integer.parseInt(stockList1.get(partConsume.getSelectedItemPosition()).getFreshQty())) {
                                            partConsume1.setSelection(0);
                                            Toast.makeText(LithiumEdit.this, "Not avilable more then qty this part", Toast.LENGTH_SHORT).show();
                                            return;
                                        }
                                    }
                                }
                            }

                        }

                    }
                    else {
                       /* partBinding.priceEditText.setText("0");
                        setTotalAmount();*/ //16Oct2025

                        setPartPriceOnCloser(partBinding.priceEditText,"0");
                    }

                } catch (Exception e) {
                    Log.e(Constant.MICROTEK_ERROR, "Catch Exception PartCodeNameWatcher: "+e.getMessage());
                }
            }
        });

        partcodename_fault.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {

                String a = s.toString();

                try {

                    partBinding.newSerialTxt.setText(a);

                    if (!p_ConsumeImage) {
                        partBinding.pConsumeImgLayout.setVisibility(VISIBLE);
                        clickImage = true;
                    } else {
                        partBinding.pConsumeImgLayout.setVisibility(GONE);
                        clickImage = false;
                        addIamgeJson("", "", "S");
                    }

                } catch (Exception e) {
                    Log.e(Constant.MICROTEK_ERROR, "Catch Exception PartCodeNameWatcher: "+e.getMessage());
                }
            }
        });
    }


    private void initPartQuotationOtherViews(PartQuotationViewBinding quotationBinding, int i) {


        oldSerialInput = quotationBinding.oldSerialTxt;
        old_serail_sNSRCIV = quotationBinding.oldSerialNumberView;

        partcodename_fault = quotationBinding.newSerialEd;
        p_consume_sNSRCIV = quotationBinding.newSerialImgView;

        quotationBinding.oldSNCam.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                clickedChildIndex = i;
                old_serail_cam(view);
            }
        });

        quotationBinding.oldSNGL.setOnClickListener(view -> {
            clickedChildIndex = i;
            gallarypartoldSerail(view);
        });

        quotationBinding.newSNCam.setOnClickListener(view -> {
            clickedChildIndex = i;
            p_consume_cam(view);
        });

        quotationBinding.newSNGL.setOnClickListener(view -> {
            clickedChildIndex = i;
            gallarypartConsume(view);
        });
        quotationBinding.customerFaultySpinner.setOnTouchListener((v, event) -> {

            if (event.getAction() == MotionEvent.ACTION_DOWN) {

                if (!validatePartInventory()) {
                    return true;
                }
            }

            return false;
        });

        quotationBinding.customerFaultySpinner.setOnItemSelectedListener(new OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int itemPosition, long id) {

                String  selectedItem =  (String) parent.getItemAtPosition(itemPosition);

                if(itemPosition!=0 && selectedItem!=null){
                    if(selectedItem.equalsIgnoreCase("Same")){
                        quotationBinding.receiveCusFaultyLayout.setVisibility(GONE);
                    }else{
                        quotationBinding.receiveCusFaultyLayout.setVisibility(VISIBLE);
                    }
                }
                else{
                    quotationBinding.receiveCusFaultyLayout.setVisibility(GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        quotationBinding.imgQrcodeOld.setOnClickListener(v -> {
            clickedChildIndex = i;
            Intent intent = new Intent(LithiumEdit.this, NewScanActivity.class);
            intent.putExtra("activity", "chid_fault_reapir_old_li");
            intent.putExtra("pos",i);
            oldSerailQrcode = true;
            oldSerialScanned = true;
            startActivityForResult(intent, 2001);
        });

        quotationBinding.imgQrcode.setOnClickListener(v -> {
            clickedChildIndex = i;
            Intent intent = new Intent(LithiumEdit.this, NewScanActivity.class);
            intent.putExtra("activity", "chid_fault_reapir_new_li");
            p_ConsumeImage = true;
            startActivityForResult(intent,2002);
        });

        quotationBinding.oldSerialTxt.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                try {
                    if (!s.toString().isEmpty()) {
                        quotationBinding.imgLayoutOldSerial.setVisibility(VISIBLE);
//                        if (!oldSerailQrcode) {
//                            quotationBinding.imgLayoutOldSerial.setVisibility(VISIBLE);
//                        }
//                        else {
//                            quotationBinding.imgLayoutOldSerial.setVisibility(GONE);
//                            addImageOldSNJson("", "", "S");
//                        }
                    }
                }
                catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });



    }

    private void setReceivedCustomerFaultyAdaptor() {

        for(FaultyResult faultyResult:viewModel.receivedCustomerFaultyMap){
            if(faultyResult != null && faultyResult.getList()!=null){

                View view = binding.partQuotationParent.getChildAt(faultyResult.getIndex());
                if(view!=null){
                    Spinner receiveCusFaultySpinner = view.findViewById(R.id.receiveCusFaultySpinner);

                    ArrayAdapter<ReceiveCustomerFaultyModel> adapter =
                            new ArrayAdapter<>(this,
                                    R.layout.spinnertext1,
                                    faultyResult.getList());

                    adapter.setDropDownViewResource(R.layout.spinnertext);
                    receiveCusFaultySpinner.setAdapter(adapter);
                }
            }
        }

    }
    private final Map<String, Integer> editTextMap = new HashMap<>();
    private void initPartReplacedListener(ChildFaultRepairLayoutBinding partBinding, int i) {

        partBinding.imgQrcodeOld.setOnClickListener(v -> {
            Intent intent = new Intent(LithiumEdit.this, NewScanActivity.class);
            intent.putExtra("activity", "chid_fault_reapir_old_li");
            intent.putExtra("pos",child_layout_fault.getChildCount() - 1);
            oldSerailQrcode = true;
            oldSerialScanned = true;
            startActivityForResult(intent, 2001);
        });

        partBinding.imgQrcode.setOnClickListener(v -> {
            Intent intent = new Intent(LithiumEdit.this, NewScanActivity.class);
            intent.putExtra("activity", "chid_fault_reapir_li");
            p_ConsumeImage = true;
            startActivity(intent);
        });

        if(ServerNameKt.isWMSBuild()){
            /*ScanFlagKajal*/
            partBinding.oldSerialScanBtn.setOnClickListener(view -> {


                if (partBinding.partSpinner.getSelectedItemPosition() == 0) {
                    Toast.makeText(this, "Please select part first", Toast.LENGTH_SHORT).show();
                }
                else if (complaintMasterModel != null) {
                    scanBtnVisibilty(partBinding.oldSerialScanBtn,true);
                    String selectedPartCode = stockList1.get(partBinding.partSpinner.getSelectedItemPosition()).getPartcode();

                    int childIndex = Math.max(child_layout_fault.indexOfChild(partBinding.getRoot()), 0);
                    viewModel.getDummySerialNumber(complaintMasterModel.getJob_no(), selectedPartCode, childIndex, ChildType.FaultRepair.INSTANCE);
                }

            });
        }

    }

    private void InWrantyFieldVisable(ChildFaultRepairLayoutBinding partBinding) {

        if (warr_st.getText().toString().equalsIgnoreCase("IN")){
            partBinding.faultyPartReturnLayout.setVisibility(GONE);
            partBinding.faultyPartReturnSpinner.setSelection(0);
        }
        else {
            partBinding.faultyPartReturnLayout.setVisibility(VISIBLE);
            partBinding.faultyPartReturnSpinner.setSelection(0);
        }

    }

    private void solutionGiveVisible(boolean b, ChildFaultRepairLayoutBinding partBinding) {
        if(b){
            if(partBinding.solutionGivenLty.getVisibility() == GONE){
                partBinding.solutionGivenLty.setVisibility(VISIBLE);
            }
        }else{
            partBinding.solutionGivenLty.setVisibility(GONE);
            partBinding.solGivenSpinner.setSelection(0);
        }
    }


    private void foundOkPlaymentLtyValidation(ChildFaultRepairLayoutBinding partBinding) {
        if(warr_st!=null && warr_st.getText()!=null && warr_st.getVisibility()==VISIBLE){
            if(warr_st.getText().toString().equalsIgnoreCase("IN")){
                hidePaymentLayout(partBinding);
                updateTotalAmt("0.00");
            }
            else{
                if(warr_st.getText().toString().equalsIgnoreCase("OUT") && repairUnderDaysSr){

                    //  oldService_charge = serviceChargeEdt.getText().toString();
                    binding.paylay.setVisibility(VISIBLE);
                    binding.billToLayout.setVisibility(VISIBLE);
                    receiveable_amt_layout.setVisibility(VISIBLE);
                    checqueValidation();
                    /* @kajal-service_charger delete => setText both total amount and server charger*/

                }
                else{
                    showPaymentLayout();
                }

            }
        }
    }

    private boolean notPartReplaced(SolutionModel solutionModel) {
        return !solutionModel.getPart_replace().equals("Y");
    }

    private void otherMakeValidation(boolean b) {

        if(b){
            amcCollectedLay.setVisibility(VISIBLE);
        }else{
            amcCollectedLay.setVisibility(GONE);
        }

    }

    private void hidePartAddAndRemoveLty(boolean b) {
        if(b){
            addRemoveFaultLayout.setVisibility(VISIBLE);
        }else{
            addRemoveFaultLayout.setVisibility(GONE);
        }

    }

    private void foundOKNotReplaced(ChildFaultRepairLayoutBinding partBinding, SolutionModel solutionModel) {
        if(solutionModel.getPart_replace().equals("Y") &&
                partBinding.probObserSpinner.getSelectedItem().toString().startsWith(getResources().getString(R.string.FOUNDOK)) ){
            showResponse("Invalid PART REPLACED","If the observation is 'FOUND OK', selecting 'PART REPLACED' in the 'Solution Given' field is not allowed. Please choose a more appropriate option.");
            partBinding.solGivenSpinner.setSelection(0);
        }
    }

    private void showPaymentLayout() {

        serviceChargeLay.setVisibility(VISIBLE);

        binding.paylay.setVisibility(VISIBLE);
        binding.billToLayout.setVisibility(VISIBLE);
        receiveable_amt_layout.setVisibility(VISIBLE);
        checqueValidation();

    }

    private boolean isPaymentBuildAndPaymentDone() {
        return viewModel.isPaymentBuild() && isPaymentDoneCheck();
    }

    private boolean isWtyOut() {
        return binding.warSt.getText().toString().startsWith("OUT") || binding.warSt.getText().toString().equalsIgnoreCase("OUT");
    }

    private void hidePaymentLayout(ChildFaultRepairLayoutBinding partBinding) {

        serviceChargeLay.setVisibility(GONE);
        binding.receiveableAmtLayout.setVisibility(GONE);

        binding.paylay.setVisibility(GONE);
        binding.billToLayout.setVisibility(GONE);
        receiveable_amt_layout.setVisibility(GONE);

    }

    private void hidePartLayout(ChildFaultRepairLayoutBinding binding) {

        binding.llAutocompleate.setVisibility(GONE);
        binding.partLinLay.setVisibility(GONE);
        binding.qtyLinLay.setVisibility(GONE);
        binding.newSerialLinLay.setVisibility(GONE);
        binding.priceLinLay.setVisibility(GONE);
        oldSerialLinLay.setVisibility(GONE);

        binding.pcbRepairableLay.setVisibility(GONE);
        binding.pcbPrice.setText("0");
        binding.quantityEditText.setText("0");
        binding.partCode1.setText("");
        binding.partCodeTxt.setText("");

        setPartPriceOnCloser(binding.priceEditText,"0");

    }



    private String partPrice(Stock stock) {

        if (stock == null) {
            return "";
        }

        if(stock.getPrice().equalsIgnoreCase("0.00")) {
            return stock.getSale_price_ext();
        }

        return stock.getPrice();
    }



    private void partChanged(String oldPartCode) {
        if(currtPartQtyMap.containsKey(oldPartCode) &&  currtPartQtyMap.get(oldPartCode)!=null){
            Integer oldPartQty = currtPartQtyMap.get(oldPartCode);
            if(oldPartQty==1){
                currtPartQtyMap.remove(oldPartCode);
            }else{
                currtPartQtyMap.put(oldPartCode,oldPartQty-1);
            }
        }
    }

    private boolean partChanged(Integer layout) {
        return layoutPartCodeMap.containsKey(layout);
    }


    private void setTotalAmount() {

        if(viewModel.isPaymentBuild()){
            if(isPaymentDoneCheck()){
                serviceChargeValidation();
            }
            else{
                calculateTotalPrice();
            }
        }
        else{
            calculateTotalPrice();
        }

    }


    private void calculateTotalPrice() {

        String value = serviceChargeEdt.getText().toString();

        double partCostAmount = 0.00;

        if(!value.isEmpty()){
            partCostAmount = stringToDouble(serviceChargeEdt.getText().toString());
        }

        if(complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y") ){

            if(binding.partQuotationParent.getChildCount()>0){

                for (int i = 0; i < binding.partQuotationParent.getChildCount(); i++) {

                    View childViewQuo = binding.partQuotationParent.getChildAt(i);
                    PartQuotationViewBinding quotationBinding = PartQuotationViewBinding.bind(childViewQuo);


                    String price = quotationBinding.partPrice.getText().toString();
                    String qty = quotationBinding.partQuantity.getText().toString();

                   /* String price = partQuotationList.get(i).getTotal_amount();
                    String qty =  partQuotationList.get(i).getQty();*/

                    double priceFl = 0.0;

                    if (viewModel.validateData(validateAmount(price))) {
                        priceFl = Double.parseDouble(price);
                    }

                    int qt = Integer.parseInt(qty);

                    partCostAmount += (qt * priceFl);


                }

            }

        }
        else if (warr_st.getText().toString().equalsIgnoreCase("OUT") && child_layout_fault.getChildCount()>0) {

            for (int i = 0; i < child_layout_fault.getChildCount(); i++) {

                double priceFl = 0.0;

                View vx1 = child_layout_fault.getChildAt(i);

                EditText priceEditText = vx1.findViewById(R.id.priceEditText);
                EditText quantityEditText = vx1.findViewById(R.id.quantityEditText);

                if (viewModel.validateData(validateAmount(priceEditText.getText().toString()))) {
                    priceFl = Double.parseDouble(priceEditText.getText().toString());
                }

                int qt = Integer.parseInt(quantityEditText.getText().toString());

                partCostAmount += (qt * priceFl);


            }


        }

        viewModel.totalAmtPartServiceOnly = partCostAmount;

        setFinalTotalAmt(partCostAmount);

        performActionOnPriceChange();

    }

    private void performActionOnPriceChange(){

        finalAmtOnRadioSection();

    }


    private void serviceChargeValidation() {

        if(serviceChargeVisibility()){

            if(isPaymentBuildAndPaymentDone()){
                // serviceLayoutVisible(false);
            }
            else{

                String value= serviceChargeAmount();

                if(!value.equalsIgnoreCase("q")){

                    serviceLayoutVisible(true);

                    binding.serviceChargeEdt.setText(value);

                    setTotalAmount();
                }
            }

        }
        else{

            serviceLayoutVisible(false);

        }
    }

    private void serviceChargeValidation(String item) {

        if(!serviceChargeAmount().equalsIgnoreCase("q")){

            if(otherMake(item)){

                String value = getServiceCharge();

                serviceLayoutVisible(true);

                binding.serviceChargeEdt.setText(value);

                updateTotalAmt(value);

            }

            if(foundOk(item)){

                serviceLayoutVisible(true);

                String value ="0.00";

                if(isWtyOut()){
                    binding.serviceChargeEdt.setText(complaintMasterModel.getService_charge());
                }else{
                    binding.serviceChargeEdt.setText(value);
                }

                updateTotalAmt(value);

            }

            setTotalAmount();

        }

    }

    private String serviceChargeAmount(){

        if(complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y")) return "q";

        if(isOtherMakeSolutionGiven) return getServiceCharge();

        if(binding.warSt.getText().toString().equalsIgnoreCase("IN") || (warranty_void_Spinner.getSelectedItem()!=null &&
                warranty_void_Spinner.getSelectedItem().toString().equalsIgnoreCase("YES"))){
            return "0.00";
        }

        if(isAmcCollected()){

            if(viewModel.validateData(validateAmount(complaintMasterModel.getServiceCharge()))){
                double value = Double.parseDouble(complaintMasterModel.getServiceCharge());
                return String.format("%s", value/2);
            }else{
                return complaintMasterModel.getServiceCharge();
            }

        }

        if(isFoundOkSolutionGiven) return getServiceCharge(); //Todo if "Found OK" no need to check under AGING Case

        if(stockList1!=null && !stockList1.isEmpty() && stockList1.size()>1 ){
            if(stockList1.get(1).isRepairUnderDaysSr())   return "0.00";
        }

        if(repairUnderDaysSr) return "0.00";


        return getServiceCharge();
    }

    private String getServiceCharge(){

        if(complaintMasterModel== null)  return "0.00";

        if(complaintMasterModel.getServiceCharge()!= null && !complaintMasterModel.getServiceCharge().isEmpty()){
            return complaintMasterModel.getServiceCharge();
        }

        if(complaintMasterModel.getService_charge_ext()!= null && !complaintMasterModel.getService_charge_ext().isEmpty()){
            return complaintMasterModel.getService_charge_ext();
        }

        return "";
    }

    private boolean serviceChargeVisibility(){

        if(complaintMasterModel.getWarranty_status().equalsIgnoreCase("OUT") ) return true;

        if(warranty_void_Spinner.getSelectedItem()!=null &&
                complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN") &&
                warranty_void_Spinner.getSelectedItem().toString().equalsIgnoreCase("YES")){
            return true;
        }

        return false;
    }

    private void serviceLayoutVisible(boolean visible){
        if (visible) {
            binding.serviceChargeLay.setVisibility(VISIBLE);
        }
        else {
            binding.serviceChargeLay.setVisibility(GONE);
        }
    }

    public void removeViewForPart(View v) {
        if (child_layout_part.getChildCount() > 1) {
            child_layout_part.removeViewAt(child_layout_part.getChildCount() - 1);
        }
    }

    public void removeViewForPNA(View v) {

        if (child_layout_pna.getChildCount() > 1) {

            partSpinner_ep = child_layout_pna.getChildAt(child_layout_pna.getChildCount() - 1).findViewById(R.id.partNameSpinner);
            String partCode = partModelArrayList.get(partSpinner_ep.getSelectedItemPosition()).getPartcode();
            removePnaQty(partCode);

            child_layout_pna.removeViewAt(child_layout_pna.getChildCount() - 1);

            partSpinner_ep = child_layout_pna.getChildAt(child_layout_pna.getChildCount() - 1).findViewById(R.id.partNameSpinner);
            partSpinner_ep.setEnabled(true);

        }


    }

    private void removePnaQty(String partCode) {

        if(pnaQtryMap!=null && pnaQtryMap.containsKey(partCode)){

            Integer value = pnaQtryMap.get(partCode);
            int count = value!=null?value:0;

            if(count>1){
                pnaQtryMap.put(partCode,value-1);
            }
            else if(count==1){
                pnaQtryMap.remove(partCode);
            }

        }

    }

    private void parseAttendanceDataForLoc(JSONArray jsonArray) {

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
                            requestPermissions(permsLocation, permsRequestCodeLocation);
                        } catch (Exception e) {
                            Log.d("TAG","Catch Exception: "+e.getMessage());
                        }
                    } else {
                        if (NetUtils.checkConnection(getApplicationContext())) {
                            pd.show();
                            gpsTracker.checkLocationSettings();
                            flagCanUpdateLocation = true;

                            new Handler().postDelayed(() -> {
                                if (pd.isShowing()) {
                                    pd.dismiss();
                                }
                            }, TIME_INTERVAL);
                        } else {
                            Toast.makeText(getApplicationContext(), "Please turn on internet", Toast.LENGTH_LONG).show();
                        }
                    }
                } else {
                    Toast.makeText(LithiumEdit.this, "Mark Attendance first...!!!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getBaseContext(), "Attendance not marked..", Toast.LENGTH_SHORT).show();
                finish();
            }
        } catch (JSONException e) {
            Log.d("TAG","Catch Exception: "+e.getMessage());
            Toast.makeText(this, "Invalid response obtained from server!", Toast.LENGTH_SHORT).show();
        }
    }

    private void getStock(String model_id) {

        JsonArrayRequest jsonObjectRequest = new JsonArrayRequest(Request.Method.GET,BASE_URL+WebApi.getStockModelWise + sharedPrefs.getEngId() + "&model_id=" + model_id + "&job_no=" + job1 + "&serial_no=" + srNo.getText().toString(), response -> {
            try {
                updateStockMaster(response);
            } catch (Exception es) {
                Log.d("TAG","Catch Exception: "+es.getMessage());
            }
        },
                error -> {
                    Toast.makeText(this,"Error",Toast.LENGTH_SHORT).show();
                });

        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy((1000 * 60) * 5, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(jsonObjectRequest);
        requestQueue.getCache().clear();

    }

    private void getDOPStatus() {

        String reqURL =BASE_URL+WebApi.GET_DOP_STATUS + job1;

        JsonArrayRequest viewArrayRequest = new JsonArrayRequest(Request.Method.GET, reqURL, response -> {
            Log.d("viewDetail:", response.toString());
            parseDOPStatusData(response);
        }, error -> {
            Log.d("ErrorResponse", "Error: " + error);
            Toast.makeText(LithiumEdit.this, "error" + error, Toast.LENGTH_LONG).show();
        });

        viewArrayRequest.setRetryPolicy(new DefaultRetryPolicy((1000 * 60) * 5, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(viewArrayRequest);
        requestQueue.getCache().clear();

    }

    private void parseDOPStatusData(JSONArray response) {

        if (response.length() > 0) {
            for (int i = 0; i < response.length(); i++) {
                String status;
                try {
                    JSONObject jsonObject = (JSONObject) response.get(i);
                    status = jsonObject.getString("Approve Status");
                    Log.d("Check", "parseDOPStatusData: " + warranty);
                    if (status.equalsIgnoreCase("Approve")) {
                        warranty = jsonObject.getString("warranty");
                        war_st_st = warranty;
                        warr_st.setText(warranty);

                        refreshWarrantyStatusForDop.setTextColor(getResources().getColor(R.color.colorApp));
                        dopApproveTxtView.setTextColor(getResources().getColor(R.color.colorApp));
                        showResponse("Your Request has been approved");
                    } else if (status.equalsIgnoreCase("pending")) {
                        showResponse("Your Approval has been pending");
                        dopApproveTxtView.setTextColor(getResources().getColor(R.color.uclaBlue));
                    } else {
                        Toast.makeText(LithiumEdit.this, "Something went wrong ", Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) {
                    Toast.makeText(LithiumEdit.this, "Exception: " + e, Toast.LENGTH_SHORT).show();
                }
            }
        } else {
            Log.e("ErrorResponse", "Else: " + "");
        }
    }

    private void postDOPValidationData() {

        pDialog.show();
        try {

            String[] fileNameSegments1 = ImagePath4.split("/");

            String fileName1 = ImagePath4.substring(ImagePath4.lastIndexOf("/") + 1);

            Bitmap bitmap120 = BitmapFactory.decodeFile(ImagePath4);
            ByteArrayOutputStream stream = new ByteArrayOutputStream();

            bitmap120.compress(Bitmap.CompressFormat.PNG, 90, stream);
            byte[] byte_arr = stream.toByteArray();

            String encodedString1 = Base64.encodeToString(byte_arr, 0);
            String URLL =BASE_URL+WebApi.POST_DOP_STATUS + job1 + "&serial_no=" + srNo.getText().toString() + "&warranty=" + warr_st.getText().toString() + "&dop=" + dopTextView.getText().toString() + "&eid=" + sharedPrefs.getEngId() + "&modelid=" + model_id;
            StringRequest stringRequest = new StringRequest(Request.Method.POST, URLL, response -> {
                try {
                    JSONObject jsonObject = new JSONObject(response);
                    String status = jsonObject.getString("status");
                    Log.d("Check", "viewDetail:" + status);
                    if(status.equals("Data Inserted Into Table")) {
                        pDialog.dismiss();
                        //showResponse("Your Request has been submitted");
                        Toast.makeText(LithiumEdit.this, "Your Request has been submitted", Toast.LENGTH_SHORT).show();
                        dopApproveTxtView.setTextColor(getResources().getColor(R.color.colorApp));
                    } else {
                        pDialog.dismiss();
                        Toast.makeText(LithiumEdit.this, "Your Request has been already submitted", Toast.LENGTH_SHORT).show();
                        dopApproveTxtView.setTextColor(getResources().getColor(R.color.uclaBlue));
                    }
                } catch (JSONException e) {
                    Log.d("Check", "viewDetail:" + e);
                }
            }, error -> {
            }) {
                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    HashMap<String, String> hashMap = new HashMap<>();
                    hashMap.put("serial_number_image", encodedString1);
                    hashMap.put("imageName", fileName1);
                    return hashMap;
                }
            };
            requestQueue.add(stringRequest);
            requestQueue.getCache().clear();
        } catch (Exception e) {
            Log.d("Check", "postDOPValidationData: " + e);
        }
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

    public void attendence_statusLoc() {
        String id = as = sharedPrefs.getEngId();
        String URL = BASE_URL+ WebApi.GET_ATTENDANCE_REPORT + getCurrentDate() + "&to=" + getCurrentDate() + "&eng_id=" + id;
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(URL, response -> {
            String resp = response.toString();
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

    public void attendence_status() {

        String id = as = sharedPrefs.getEngId();
        String URL =BASE_URL+WebApi.GET_ATTENDANCE_REPORT + getCurrentDate() + "&to=" + getCurrentDate() + "&eng_id=" + id;

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(URL, response -> {
            pdm.hide();
            parseData(response);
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

    private void parseData(JSONArray jsonArray) {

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
                if (!status_out.isEmpty()) {
                    Toast.makeText(getBaseContext(), "Attendance marked Out. Can't Edit", Toast.LENGTH_SHORT).show();
                    finish();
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
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        file = new File(PATH + "_GL_1.jpg");
        ImagePath1 = file.getAbsolutePath();
        RESULT_CODE = 11;
        startActivityForResult(photoPickerIntent, 11);
    }

    public void gallaryOther() {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        file4 = new File(PATH + "_GL_Other.jpg");
        ImagePath6 = file4.getAbsolutePath();
        RESULT_CODE = 21;
        startActivityForResult(photoPickerIntent, 21);
    }

    public void gallary2() {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        file1 = new File(PATH + "_GL_2.jpg");
        ImagePath2 = file1.getAbsolutePath();
        RESULT_CODE = 12;
        startActivityForResult(photoPickerIntent, 12);
    }

    public void gallary3() {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        file2 = new File(PATH + "_GL_3.jpg");
        ImagePath3 = file2.getAbsolutePath();
        RESULT_CODE = 13;
        startActivityForResult(photoPickerIntent, 13);
    }

    public void gallaryDigi() {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        fileDigi = new File(PATH + "_digiGal.jpg");
        DigImgPath = fileDigi.getAbsolutePath();
        RESULT_CODE = 89;
        startActivityForResult(photoPickerIntent, 89);
    }

    public void gallarySerial() {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        file3 = new File(PATH + "_GL_serial.jpg");
        ImagePath4 = file3.getAbsolutePath();
        RESULT_CODE = 14;
        startActivityForResult(photoPickerIntent, 14);
    }

    public void gallarySignature() {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        fileSignature = new File(PATH + "_GL_signature.jpg");
        ImagePath5 = fileSignature.getAbsolutePath();
        RESULT_CODE = 15;
        startActivityForResult(photoPickerIntent, 15);
    }

    public void callSendSms() {

        try {
            String API =BASE_URL+WebApi.SND_SMS + job1;

            ProgressDialog progressDialog = new ProgressDialog(this);
            progressDialog.setMessage("Please wait..");
            progressDialog.setCancelable(false);
            progressDialog.show();
            StringRequest strreq = new StringRequest(Request.Method.POST, API, Response -> {
                progressDialog.dismiss();
                Toast.makeText(getApplicationContext(), "SMS has been sent..", Toast.LENGTH_SHORT).show();
            },
                    error -> {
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
                            Log.d("VOLLEY", "error nothingg =>" + error.toString());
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

    @Override
    protected void onStart() {
        super.onStart();
        gpsTracker.onStart();


    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.checkSimValidation(this, sharedPrefs);
        Log.e("PendingEdit", "onResume");
        isDataLoaded = false;


        if (gpsTracker != null) gpsTracker.onResume();
        try {
            registerReceiver(callDurationReceiver, filter);
        } catch (Exception e) {
            e.printStackTrace();
        }
        MyApplication app = (MyApplication) getApplication();

        app.setNetworkListener(new MyApplication.NetworkListener() {
            @Override
            public void onNetworkAvailable() {
                runOnUiThread(() -> {
                    Log.d("NET", "Internet BACK → auto reload");

                    isDataLoaded = false; // allow reload again
//                    checkInternetStatus();
                    pending_edit.setVisibility(VISIBLE);
                    binding.tabLayout.setVisibility(VISIBLE);
                    binding.msgImg.setVisibility(GONE);
                    binding.msgTv.setVisibility(GONE);
                });
            }

            @Override
            public void onNetworkLost() {
                runOnUiThread(() -> {
                    Log.d("NET", "Internet LOST");
                    pending_edit.setVisibility(View.GONE);
                    binding.tabLayout.setVisibility(GONE);
                    binding.msgImg.setVisibility(VISIBLE);
                    binding.msgTv.setVisibility(VISIBLE);
                });
            }
        });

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
    }

    @Override
    public void onLocationChanged(Location location) {
        if (location != null) {
            if (flagCanUpdateLocation) {

                flagCanUpdateLocation = false;

                lat = location.getLatitude();
                lon = location.getLongitude();

                revGeocode(location);

                Toast.makeText(getApplicationContext(), "Longitude:" + location.getLatitude() +"\nLatitude:" + location.getLongitude(), Toast.LENGTH_SHORT).show();

            }

            if (flagCanUpdatePunchLocation) {

                flagCanUpdatePunchLocation = false;

                punchLat = location.getLatitude();
                punchLon = location.getLongitude();

                revGeocodePunch(location);

                Toast.makeText(getApplicationContext(), "Longitude:" + location.getLatitude() + "\nLatitude:" +
                        location.getLongitude(), Toast.LENGTH_SHORT).show();

            }

        }
        else {
            if (pd.isShowing()) {
                pd.dismiss();
            }
            Toast.makeText(getApplicationContext(), "Could not get Location .Please try Again", Toast.LENGTH_SHORT).show();
        }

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

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            clearBackStack();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        showExitDialog();
    }

    //CLEAR BACK STACK.
    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    private void clearBackStack() {
        final FragmentManager fragmentManager = getFragmentManager();
        while (fragmentManager.getBackStackEntryCount() != 0) {
            fragmentManager.popBackStackImmediate();
        }
    }


    @SuppressWarnings("deprecation")
    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.alert) {

            if (punchTime == null ||
                    punchTime.isEmpty() ||
                    "00:00:00".equals(punchTime)) {
                punchIn();

            }
            else {
                Intent i = new Intent(this, SerialValidationActivity.class);
                i.putExtra("status", complaintMasterModel.getStatus());
                i.putExtra("id", complaintMasterModel.getJob_no());
                i.putExtra("serial_no", complaintMasterModel.getSerial_no());
//            startActivity(i);
                startActivityForResult(i, Constant.DOPUpdatesCusDetais);

//            Intent i = new Intent(PendingEdit.this, SerialValidationActivity.class);
//
//            i.putExtra("status", complaintMasterModel.getStatus());
//            i.putExtra("id", complaintMasterModel.getJob_no());
//            i.putExtra("serial_no", complaintMasterModel.getSerial_no());
//
//            serialLauncher.launch(i);
            }

        }
        else if (v.getId() == R.id.imageView3) {
            if (repairStatusSpinner.getSelectedItemPosition() == 0) {
                Toast.makeText(LithiumEdit.this, "Please Select Repair Status", Toast.LENGTH_SHORT).show();
                return;
            }
            if (jobLocation.getText().toString().trim().equals("")) {
                showResponse("Please Mark location");
                return;
            }
            if (complainRemarks.getText().length() == 0) {
                showResponse("Please Enter Remark");
            } else if (!Validate.remarkValidation(complainRemarks.getText().toString())) {
                showResponse(Validate.msg);
            }

        }
        else if (v.getId() == R.id.preview_btn) {

            pDialog.show();
            if (validateData()) {

                pDialog.dismiss();
            } else {
                pDialog.dismiss();
            }

        }
    }


    private boolean isStartWithZNonValidate() {
        return (binding.srNo.getText().toString().startsWith("Z") || binding.srNo.getText().toString().startsWith("z")) && (complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("")||
                complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("NO")) && !complaintMasterModel.getAllow_serial_start_with_z().equalsIgnoreCase("Y");
    }


    private boolean isOther(String string) {
        if(string==null) return  false;
        if(string.isEmpty()) return  false;
        return binding.bankNameSpinner.getSelectedItem().toString().equalsIgnoreCase("Other");
    }

    private boolean validateData() {


       /* if(!complaintMasterModel.getHDFCPaymentFlag() && !gstDetailsFlag && !binding.gstTv.getText().toString().isEmpty() &&
                binding.NAME1.getText().toString().isEmpty() && binding.address1.getText().toString().isEmpty() && binding.PHONE1.getText().toString().isEmpty()){
            showResponse("Invalid GST No.","Please either enter valid GST or make field Empty ");
            return false;
        }*/

        if(viewModel.isPaymentBuild() && isPaymentIsValid(binding.warSt.getText().toString().equalsIgnoreCase("OUT"),repairStatusId.equalsIgnoreCase("10"))){
            viewModel.getPaymentStatus(complaintMasterModel.getJob_no());
        }

        if(repairStatusId.equalsIgnoreCase("81")){
            if(binding.physicalConditionSpinner.getSelectedItemPosition()==0){
                Toast.makeText(this, "Select Physical Condition", Toast.LENGTH_SHORT).show();
                return false;
            }
            else if(binding.ltyPartnerType.getVisibility()==VISIBLE && binding.spinnerPartnerType.getSelectedItemPosition()==0){
                Toast.makeText(this, "Select Partner Name", Toast.LENGTH_SHORT).show();
                return false;
            }else if(binding.soldUnsoldSpinnner.getSelectedItemPosition()==0){
                Toast.makeText(this, "Select Sold and Unsold", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        if (repairStatusSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(LithiumEdit.this, "Please Select Repair Status", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (repairStatusId.equals("10") && complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y")) {
            for(Map.Entry<String,Integer> currMap:currtPartQtyMap.entrySet()){
                if(!viewModel.partCodeEngInventory.contains(currMap.getKey())){
                    showResponse("This partcode("+currMap.getKey()+") is not available in the inventory ");
                    return false;
                }
                else if(viewModel.partCache.containsKey(currMap.getKey())){
                    String partCode = currMap.getKey();
                    Integer currQty = currMap.getValue();
                    int reqQty = Integer.parseInt(viewModel.partCache.get(partCode));
                    if(currQty > reqQty){
                        String partName = partFromPartCode(partCode);
                        showResponse(partName,"Part Code "+partName+" Qty ="+currMap.getValue()+" and Expected="+viewModel.partCache.get(currMap.getKey()));
                        return false;
                    }
                }
            }
        }
        else if (repairStatusId.equals("10")){
            for(Map.Entry<String,Integer> currMap:currtPartQtyMap.entrySet()){
                if(!viewModel.partCodeEngInventory.contains(currMap.getKey())){
                    showResponse("This partcode("+currMap.getKey()+") is not available in the inventory ");
                    return false;
                }else if(requireQtryMap.containsKey(currMap.getKey())){
                    String partCode = currMap.getKey();
                    Integer currQty = currMap.getValue();
                    Integer reqQty = requireQtryMap.get(partCode);
                    if(currQty > reqQty /*|| currQty < reqQty*/){
                        String partName = partFromPartCode(partCode);
                        showResponse(partName,"Part Code Qty ="+currMap.getValue()+" and Expected="+requireQtryMap.get(currMap.getKey()));
                        return false;
                    }
                }
            }
        }

        if (repairStatusId.equals("3")) {
            for(Map.Entry<String,String> currMap:inventoryStockMap.entrySet()){
                String partCode = currMap.getKey();
                if(pnaQtryMap.containsKey(partCode)){
                    int currQty = Integer.parseInt(currMap.getValue());
                    int reqQty = pnaQtryMap.get(partCode);
                    if(reqQty<=currQty){
                        String partName = partNameFromPartCodePNA(partCode);
                        showResponse(partName,"Part code :"+partName+getResources().getString(R.string.INVT_AVAILABLE));
                        return false;
                    }
                }
            }
        }

        if(repairStatusId.equals("10") && binding.paylay.getVisibility()==VISIBLE){

            if(viewModel.isPaymentBuild() && paymentRadioBtns() && isTotalAmountNotEmptyAndNullAndZero() && binding.dopayment.getVisibility()==VISIBLE && !ispaymentStatusSuccessful) {
                Toast.makeText(this, "Do Payment First...", Toast.LENGTH_SHORT).show();
                return false;
            }
            else if(paymentRadioBtns()) {

                if(binding.transactionId.getVisibility()==VISIBLE && binding.transactionId.getText().toString().isEmpty()){
                    Toast.makeText(this, "Please Enter Transaction Id", Toast.LENGTH_SHORT).show();
                    return false;
                }

                if(binding.transactionId.getVisibility() ==VISIBLE && binding.transactionId.getText().length()<12) {
                    Toast.makeText(this, "Enter 12 or greater Transaction Id", Toast.LENGTH_SHORT).show();
                    return false;
                }


                if(binding.transactionImageLayout.getVisibility()==VISIBLE && binding.tansactionImageView.getDrawable()==null){
                    Toast.makeText(this, "Please select transaction Image", Toast.LENGTH_SHORT).show();
                    return false;
                }

            }
            else if((binding.radioCheque.getVisibility()==VISIBLE && binding.radioCheque.isChecked()) || (binding.radioNetBanking.getVisibility()==VISIBLE && binding.radioNetBanking.isChecked())) {
                if(binding.radioNetBanking.isChecked()){

                    if(binding.transactionId.getVisibility()==VISIBLE && binding.transactionId.getText().toString().isEmpty()){
                        Toast.makeText(this, "Please Enter Transaction Id", Toast.LENGTH_SHORT).show();
                        return false;
                    }

                    if(binding.transactionId.getVisibility() ==VISIBLE && binding.transactionId.getText().length()<12) {
                        Toast.makeText(this, "Enter 12 or greater Transaction Id", Toast.LENGTH_SHORT).show();
                        return false;
                    }


                    if(binding.transactionImageLayout.getVisibility()==VISIBLE && binding.tansactionImageView.getDrawable()==null){
                        Toast.makeText(this, "Please select transaction Image", Toast.LENGTH_SHORT).show();
                        return false;
                    }


                }
                else{

                    boolean containsDigit = binding.transactionId.getText().toString().chars().allMatch(Character::isDigit);

                    if(binding.chequeNoEd.getVisibility()==VISIBLE && binding.chequeNoEd.getText().toString().isEmpty()){
                        Toast.makeText(this, "Please Enter Cheque Number", Toast.LENGTH_SHORT).show();
                        return false;
                    }

                    if(binding.chequeNoEd.getVisibility() ==VISIBLE && !containsDigit) {
                        Toast.makeText(this, "Enter digits only...", Toast.LENGTH_SHORT).show();
                        return false;
                    }

                    if(binding.chequeNoEd.getVisibility() ==VISIBLE && binding.chequeNoEd.getText().length()!=6) {
                        Toast.makeText(this, "Enter 6 digit Cheque No.", Toast.LENGTH_SHORT).show();
                        return false;
                    }

                    if(binding.bankNameEd.getVisibility()==VISIBLE && isOther(binding.bankNameSpinner.getSelectedItem().toString()) && binding.bankNameEd.getText().toString().isEmpty()){
                        Toast.makeText(this, "Please Enter Bank Name", Toast.LENGTH_SHORT).show();
                        return false;
                    }

                    if(binding.bankIFSCCode.getText().length()!=11){
                        Toast.makeText(this, "IFSC Code length should be 11 ", Toast.LENGTH_SHORT).show();
                        return false;
                    }

                    if(binding.bankbranchName.length()==0){
                        Toast.makeText(this, "Please Enter Branch Name", Toast.LENGTH_SHORT).show();
                        return false;
                    }

                    if(binding.chequeImageView.getVisibility()==VISIBLE && binding.chequeImageView.getDrawable()==null){
                        Toast.makeText(this, "Please select Cheque Image", Toast.LENGTH_SHORT).show();
                        return false;
                    }

                }

            }

            if(binding.transactionRemark.getVisibility()==VISIBLE && binding.transactionRemark.getText().toString().isEmpty()){
                Toast.makeText(this, "Please select transaction Remark", Toast.LENGTH_SHORT).show();
                return false;
            }
        }


        if(repairStatusId.equals("10") && isTransactionValid()){

            if(transaction_id.getText().toString().isEmpty()) {
                showResponse("Please Enter Transaction Id");
                return false;
            }
            if(!viewModel.validateData(validateUpiTransactionId(binding.transactionId.getText().toString()))) {
                showResponse("Enter 12 or greater Transaction Id");
                return false;
            }

            if(binding.transactionImageLayout.getVisibility()==VISIBLE && binding.tansactionImageView.getDrawable()==null){
                showResponse("Transaction Image Mandatory");
                return false;
            }
        }

     /* if (repairStatusId.equals("3") && complaintMasterModel.getAllow_serial_change() && complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN")) {
            Toast.makeText(PendingEdit.this, "You can't request Complaint In Waranty and not serialized", Toast.LENGTH_SHORT).show();
            return false;
        }*/

        if (cancel_reason.getSelectedItemPosition() == 0 && repairStatusId.equals("12")) {
            showResponse("Please Select Cancel Reason");
            return false;
        }

        if (warr_st.getText().toString().isEmpty()) {
            showResponse("Warranty Status Couldn't be Blank");
            return false;
        }

        if (jobLocation.getText().toString().trim().isEmpty()) {
            showResponse("Please Mark location");
            return false;
        }

        /*if ((editSCMcode.getText().length() == 0 || !editSCMcode.getText().toString().equals(complaintMasterModel.getScm())) &&
                (repairStatusId.equalsIgnoreCase("10")|| repairStatusId.equalsIgnoreCase("12") )) {
            showResponse("Please Enter Correct SCM Code");
            return false;
        }*/

        if((editSCMcode.getText().toString().isEmpty() || !editSCMcode.getText().toString().equals(complaintMasterModel.getScm())) &&
                repairStatusId.equalsIgnoreCase("10"))
        {
            showResponse("Please Enter Correct SCM Code");
            return false;
        }

        if (complainRemarks.getText().toString().isEmpty() && !repairStatusId.equals("12")) {
            showResponse("Please Enter Remark");
            return false;
        }

        if (!Validate.remarkValidation(complainRemarks.getText().toString()) && !repairStatusId.equals("12")) {
            showResponse(Validate.msg);
            return false;
        }

        else if(isStartWithZNonValidate() && (repairStatusId.equalsIgnoreCase("81")||
                repairStatusId.equalsIgnoreCase("10"))) {
            NotifyUserUtils.showResponse(Constant.INVALIDE_DOP_CLOSE, LithiumEdit.this);
            return false;
        }if((complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN") &&
                (complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("")||
                        complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("NO"))) &&
                (repairStatusId.equalsIgnoreCase("81")||
                        repairStatusId.equalsIgnoreCase("10"))) {

            if(repairStatusId.equalsIgnoreCase("81")){
                NotifyUserUtils.showResponse(Constant.INVALIDE_DOP_REPL, LithiumEdit.this);
            }
            else{
                NotifyUserUtils.showResponse(Constant.INVALIDE_DOP_CLOSE, LithiumEdit.this);
            }

            return false;
        }

        if( (complaintMasterModel.getWarranty_status().equalsIgnoreCase("Out") || (
                complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN") &&
                        warranty_void_Spinner.getSelectedItem().toString().equalsIgnoreCase("YES"))
        ) && repairStatusId.equalsIgnoreCase("81")) {

            NotifyUserUtils.showResponse(Constant.REPLACEMENT_INVALID, this);

            return false;
        }

        if(viewModel.isPaymentBuild() && isTotalAmountNotEmptyAndNullAndZero() && isPaymentIsValid(binding.warSt.getText().toString().equalsIgnoreCase("OUT"), repairStatusId.equalsIgnoreCase("10")) && !viewModel.getOnlinePaymentDone()){
            showPaymentGatewayBtn(true);
            showResponse("Make Payment",getResources().getString(R.string.transaction_missing_on_closer_msg));
            return false;
        }

        return true;

    }

    private boolean isTotalAmountNotEmptyAndNullAndZero() {
        if(binding.totalAmtText.getText()==null) return false;
        if(binding.totalAmtText.getText().toString()==null) return false;
        return !binding.totalAmtText.getText().toString().isEmpty() && !binding.totalAmtText.getText().toString().startsWith("0");
    }


    private boolean paymentItemJsonIsValid() {

      /*  if(!gstDetailsFlag && !binding.gstTv.getText().toString().isEmpty() && binding.NAME1.getText().toString().isEmpty() && binding.address1.getText().toString().isEmpty() && binding.PHONE1.getText().toString().isEmpty()){
            showResponse("Invalid GST No.","Please either enter valid GST or make field Empty ");
            return false;
        }*/

        if(repairStatusSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(LithiumEdit.this, "Please Select Repair Status", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (binding.lyPhysicalCond.getVisibility() == View.VISIBLE
                && binding.physicalConditionSpinner.getSelectedItemPosition()==0) {
            Toast.makeText(LithiumEdit.this, "Please Select Physical Condition", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (binding.complaintAttentSpinner.getSelectedItemPosition()==0) {
            Toast.makeText(LithiumEdit.this, "Please Select Point Of Service", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (binding.ltyPartnerType.getVisibility()==VISIBLE && binding.spinnerPartnerType.getSelectedItemPosition()==0) {
            Toast.makeText(LithiumEdit.this, "Please Select Partner Name", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (binding.soldUnsoldSpinnner.getSelectedItemPosition()==0) {
            Toast.makeText(LithiumEdit.this, "Please Select Sold/Unsold", Toast.LENGTH_SHORT).show();
            return false;
        }



        if(warr_st.getText().toString().isEmpty()) {
            showResponse("Warranty Status Couldn't be Blank");
            return false;
        }

        else if(isStartWithZNonValidate()) {
            NotifyUserUtils.showResponse(Constant.INVALIDE_DOP_CLOSE, LithiumEdit.this);
            return false;
        } if((complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN") && (complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("")||
                complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("NO")))) {

            NotifyUserUtils.showResponse(Constant.INVALIDE_DOP_CLOSE, LithiumEdit.this);

            return false;
        }

        if (getWtyVoidSpValid()) {
            Toast.makeText(LithiumEdit.this, "Please Select Warranty Void", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y")) {
            for (Map.Entry<String, Integer> currMap : currtPartQtyMap.entrySet()) {
                if (viewModel.partCache.containsKey(currMap.getKey())) {
                    String partCode = currMap.getKey();
                    Integer currQty = currMap.getValue();
                    int reqQty = Integer.parseInt(viewModel.partCache.get(partCode));
                    if (currQty > reqQty) {
                        String partName = partFromPartCode(partCode);
                        showResponse(partName, "Part Code Qty =" + currMap.getValue() + " and Expected=" + viewModel.partCache.get(currMap.getKey()));
                        return false;
                    }
                }
            }
        }
        else {
            for (Map.Entry<String, Integer> currMap : currtPartQtyMap.entrySet()) {
                if (requireQtryMap.containsKey(currMap.getKey())) {
                    String partCode = currMap.getKey();
                    Integer currQty = currMap.getValue();
                    Integer reqQty = requireQtryMap.get(partCode);
                    if (currQty > reqQty /*|| currQty < reqQty*/) {
                        String partName = partFromPartCode(partCode);
                        showResponse(partName, "Part Code Qty =" + currMap.getValue() + " and Expected=" + requireQtryMap.get(currMap.getKey()));
                        return false;
                    }
                }

            }
        }


        if(getWtyVoidReasonValid()) {
            Toast.makeText(LithiumEdit.this, "Please Select Warranty Void Reason", Toast.LENGTH_SHORT).show();
            return false;
        }


        if (closeReasonSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(LithiumEdit.this, "Please Select Close Reason", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (battery_makeSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(LithiumEdit.this, "Please Select Battery Make Option", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (getSpinnerSelectedItem(battery_makeSpinner).equalsIgnoreCase("Others") && editother_battery.getText().toString().isEmpty()) {
            Toast.makeText(LithiumEdit.this, "Please Enter Others Battery Name", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(!partConsaptionAllValidation(true)){
            return false;
        }

        if(!closePartValid2()){ return false;}

        if (warr_st.getText().toString().equalsIgnoreCase("OUT")) {

            if (warranty_void_Spinner.getSelectedItem().toString().equalsIgnoreCase("No")) {
                if (!repeatcount.isEmpty() && !repeatcount.equals("") && !repeatcount.equals("null")) {
                    if (repeatcount.equals("0") && serviceChargeEdt.getText().toString().equals("0.00")) {
                        Toast.makeText(LithiumEdit.this, "Service Charge can't be 0", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                }
            }

            if (amcCollectedLay.getVisibility() == VISIBLE && amcCollectedSpinner.getSelectedItemPosition() == 0) {
                Toast.makeText(LithiumEdit.this, "Select AMC Collected", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (checkPaymentRadioBtn.equalsIgnoreCase("")) {
                Toast.makeText(LithiumEdit.this, "Select Payment mode", Toast.LENGTH_SHORT).show();
                return false;
            }

            /*if (noPaymentModeSelected()) {
                Toast.makeText(PendingEdit.this, "Select Payment mode", Toast.LENGTH_SHORT).show();
                return false;
            }*/

        }

        return true;

    }

    private boolean noPaymentModeSelected() {
        return !binding.radioCash.isChecked() && !paymentRadioBtns() && !binding.radioCheque.isChecked() && !binding.radioNetBanking.isChecked();
    }

    private boolean getWtyVoidSpValid() {
        return warr_st.getText().toString().equalsIgnoreCase("IN") &&
                binding.warrantyVoidLayout.getVisibility()==VISIBLE
                && binding.warrantyVoidSpinner.getVisibility()==VISIBLE &&
                warranty_void_Spinner.getSelectedItemPosition() == 0;
    }

    private boolean getWtyVoidReasonValid() {
        return  warr_st.getText().toString().equalsIgnoreCase("IN") && binding.warrantyVoidLayout.getVisibility()==VISIBLE &&
                binding.warrantyVoidSpinner.getVisibility()==VISIBLE &&
                warranty_void_Spinner.getSelectedItemPosition() == 1 &&
                binding.warrantyVoidReasonSpinner.getVisibility()==VISIBLE &&
                binding.warrantyVoidReasonSpinner.getSelectedItemPosition()==0;
    }

    private boolean getWtyVoidReasonTVValid() {
        return binding.warrantyVoidReasonLayout.getVisibility()==VISIBLE &&
                binding.warrantyVoidReasonSpinner.getVisibility()==GONE &&
                binding.warrantyVoidReasonTV.getVisibility()==VISIBLE;
    }

    private boolean closePartValid2()
    {

        for (int i = 0; i < child_layout_fault.getChildCount(); i++) {

            View viewX = child_layout_fault.getChildAt(i);

            LinearLayout ll_autocompleate = viewX.findViewById(R.id.ll_autocompleate);
            Spinner probObserSpinner = viewX.findViewById(R.id.probObserSpinner);
            Spinner solGivenSpinner = viewX.findViewById(R.id.solGivenSpinner);
            LinearLayout solGivenSpinnerLty = viewX.findViewById(R.id.solutionGivenLty);
            Spinner partSpinner = viewX.findViewById(R.id.partSpinner);
            Spinner customer_faultySpinner = viewX.findViewById(R.id.customer_faultySpinner);
            Spinner customer_faultyPartSpinner = viewX.findViewById(R.id.customer_faultyPartSpinner);
            LinearLayout faulty_part_return_layout = viewX.findViewById(R.id.faulty_part_return_layout);
            Spinner faulty_part_return_Spinner = viewX.findViewById(R.id.faulty_part_return_Spinner);
            EditText quantityEditText = viewX.findViewById(R.id.quantityEditText);
            LinearLayout qtyLinLay = viewX.findViewById(R.id.qtyLinLay);
            EditText oldSerial = viewX.findViewById(R.id.old_serial_txt);
            EditText new_serial = viewX.findViewById(R.id.new_serial_txt);
            LinearLayout pcbRepairableLay = viewX.findViewById(R.id.pcbRepairableLay);
            Spinner pcb_repairSpinner = viewX.findViewById(R.id.pcb_repairSpinner);

            EditText partcodename_fault = viewX.findViewById(R.id.partcodename_fault);


            if (faulty_part_return_layout.getVisibility() == VISIBLE && faulty_part_return_Spinner.getSelectedItemPosition() == 0) {
                Toast.makeText(LithiumEdit.this, "Please select faulty return", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (probObserSpinner.getSelectedItemPosition() == 0) {
                Toast.makeText(LithiumEdit.this, "Please select Problem Observed", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (solGivenSpinnerLty.getVisibility() == VISIBLE && solGivenSpinner.getSelectedItemPosition() == 0) {
                Toast.makeText(LithiumEdit.this, "Please select solution given", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (qtyLinLay.getVisibility() == VISIBLE) {
                if (quantityEditText.getText().toString().isEmpty() || quantityEditText.getText().toString().equals("0")) {
                    Toast.makeText(LithiumEdit.this, "Please enter minimum 1 qty", Toast.LENGTH_SHORT).show();
                    return false;
                } else if (customer_faultySpinner.getSelectedItemPosition() == 0) {
                    Toast.makeText(LithiumEdit.this, "Please enter customer faulty", Toast.LENGTH_SHORT).show();
                    return false;
                } else if (customer_faultySpinner.getSelectedItemPosition() == 2) {
                    if (customer_faultyPartSpinner.getSelectedItemPosition() == 0) {
                        Toast.makeText(LithiumEdit.this, "Please select receving customer faulty", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                }
            }
            if (locationOnPCBLin.getVisibility() == VISIBLE) {
                if (locOnPcbTxt.getText().toString().isEmpty()) {
                    Toast.makeText(LithiumEdit.this, "Please enter Location On PCB", Toast.LENGTH_SHORT).show();
                    return false;
                }
            }

            if (pcbRepairableLay.getVisibility() == VISIBLE) {
                if (pcb_repairSpinner.getSelectedItemId() == 0) {
                    Toast.makeText(LithiumEdit.this, "Please select faulty  Part Repairable", Toast.LENGTH_SHORT).show();
                    return false;
                }
            }


            if (stockList1.get(partSpinner.getSelectedItemPosition()).getPartSerial().equalsIgnoreCase("Y")) {

                if (oldSerial.getText().length() < 10) {
                    Toast.makeText(LithiumEdit.this, "Please Enter vaid Old Serial No.", Toast.LENGTH_SHORT).show();
                    return false;
                }

                if (new_serial.getText().length() < 10) {
                    Toast.makeText(LithiumEdit.this, "Please Enter valid New Serial No.", Toast.LENGTH_SHORT).show();
                    return false;
                }
                if (!oldSerial.getText().toString().isEmpty() && !new_serial.getText().toString().isEmpty()) {
                    if (oldSerial.getText().toString().equals(new_serial.getText().toString())) {
                        Toast.makeText(LithiumEdit.this, "Old & New Serial Number can't be same.", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                }
                if (ll_autocompleate.getVisibility() == VISIBLE && partcodename_fault.getText().toString().isEmpty()) {
                    Toast.makeText(LithiumEdit.this, "Please enter part code serial no", Toast.LENGTH_SHORT).show();
                    return false;
                }
            }


            if (solList.get(solGivenSpinner.getSelectedItemPosition()).getPart_replace().equalsIgnoreCase("Y") && partSpinner.getSelectedItemPosition() == 0) {
                Toast.makeText(LithiumEdit.this, "Please select Part", Toast.LENGTH_SHORT).show();
                return false;
            }

        }

        return true;
    }

    private String partFromPartCode(String partCode) {
        for(int i=0;i<stockList1.size();i++){
            if(stockList1.get(i).getPartcode().equalsIgnoreCase(partCode)){
                return  stockList1.get(i).getPartname();
            }
        }

        return "Microteck Care";
    }

    private String partNameFromPartCodePNA(String partCode) {
        for(int i=1;i<partModelArrayList.size();i++){
            String current =partModelArrayList.get(i).getPartcode();
            if(current!=null && !current.isEmpty()){
                if(partModelArrayList.get(i).getPartcode().equalsIgnoreCase(partCode)){
                    return  partModelArrayList.get(i).getPartname();
                }
            }

        }
        return "Microteck Care";
    }




    private  String transactionDate ="";

    private JSONArray getPaymentArray() {

        JSONObject payJsonObject = new JSONObject();
        JSONArray  payJsonArray = new JSONArray();

        try{

            payJsonObject.put("cr_book_no", cr_book_no.getText().toString());
            payJsonObject.put("cr_no",cr_no.getText().toString());

            payJsonObject.put("payment_mode", checkPaymentRadioBtn);
            if(!paymentDonePartList.isEmpty()){
                payJsonObject.put("card_charges", paymentDonePartList.get(0).getCardCharges());
            }else{
                payJsonObject.put("card_charges",viewModel.percentValue);
            }

            payJsonObject.put ("payment_receive", binding.totalAmtText.getText());

            if(paymentRadioBtns()){

                payJsonObject.put("trn_no",binding.transactionId.getText().toString());


                if(viewModel.isPaymentBuild()){
                    payJsonObject.put("txn_date",transactionDate);
                    payJsonObject.put("payment_path","");
                    payJsonObject.put("fileName_payment","");
                    payJsonObject.put("encodedString_payment","");
                }
                else{
                    payJsonObject.put("txn_date",binding.realTime.getText());
                    payJsonObject.put("encodedString_payment","");
                    payJsonObject.put("fileName_payment", DataSingleton.getInstance().filePathMap.getOrDefault(CGName.TRANSACTION,""));
                    payJsonObject.put("payment_path",  DataSingleton.getInstance().filePathMap.getOrDefault(CGName.TRANSACTION,""));
                }

                payJsonObject.put("bank_name","");
                payJsonObject.put("ifsc_code","");
                payJsonObject.put("branch_name","");

            }
            else if(binding.radioCash.isChecked()){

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

                payJsonObject.put("fileName_payment", DataSingleton.getInstance().filePathMap.getOrDefault(CGName.TRANSACTION,""));
                payJsonObject.put("payment_path",  DataSingleton.getInstance().filePathMap.getOrDefault(CGName.TRANSACTION,""));

                payJsonObject.put("bank_name","");
                payJsonObject.put("ifsc_code","");
                payJsonObject.put("branch_name","");

            }
            else if(binding.radioCheque.isChecked()){

                payJsonObject.put("trn_no",binding.chequeNoEd.getText().toString());
                payJsonObject.put("txn_date",binding.realTime.getText());

                payJsonObject.put("encodedString_payment","");
                payJsonObject.put("fileName_payment", CGUtils.Companion.getPath(CGName.CHEQUE,job1));
                payJsonObject.put("payment_path",CGUtils.Companion.getPath(CGName.CHEQUE,job1));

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

            payJsonArray.put(payJsonObject);

            return payJsonArray;

        }catch (Exception ee){
            return  payJsonArray;
        }



    }


    private JSONObject createJson(String repairStatusId, JSONObject compJson) {

        try {

            compJson.put("repair_status", repairStatusId);

            switch (repairStatusId){

                case "81": {

                    compJson.put("sold_unsold",binding.soldUnsoldSpinnner.getSelectedItem().toString());
                    compJson.put("physical_condition", physicalConditionList.get(binding.physicalConditionSpinner.getSelectedItemPosition()).getId());
                    compJson.put("s_c_m",editSCMcode.getText().toString());
                    compJson.put("faultRepairList", getPartJson());
                    compJson.put("pnaList", new JSONArray());
                    compJson.put("paymentList", new JSONArray());
                    compJson.put("epList", new JSONArray());

                }

                case "10":{

                    if(closeReasonSpinner.getSelectedItemPosition()!=0){
                        compJson.put("close_reason", closeReasonSpinner.getSelectedItem() == null ? "" : closeReasonSpinner.getSelectedItem().toString());
                    }else{
                        compJson.put("close_reason","");
                    }

                    compJson.put("warranty_void", warranty_void_Spinner.getSelectedItemPosition() == 1 ? "Y" : "N");
                    compJson.put("warranty_void_reason", warranty_void_reason_Spinner.getSelectedItemPosition() == 0 ? "" : warranty_void_reason_Spinner.getSelectedItem().toString());

                    compJson.put("battery_option",getSpinnerSelectedItem(battery_makeSpinner));
                    compJson.put("other_battery_option", "");


                    if(battery_otherLay.getVisibility() == VISIBLE) {compJson.put("other_battery_option", editother_battery.getText().toString());}


                    if(partQuotationValid())
                    {
                        compJson.put("quotation_no",binding.quotatioNo.getText().toString());
                        compJson.put("totalPartAmt", binding.totalAmtText.getText());
                        compJson.put("service_charge",binding.serviceChargeEdt.getText());

                    }
                    else
                    {

                        // compJson.put("faultRepairList", getClosePartJson());

                        if(warr_st.getText().toString().equalsIgnoreCase("OUT")) {

                            compJson.put("amc_collected", amcCollectedSpinner.getSelectedItem());
                            if(checkPaymentRadioBtn.equalsIgnoreCase(getString(R.string.ByCASH)) && binding.radioCash.isChecked()){ compJson.put("cash_handle_charg", binding.chargesCashHand.getText().toString()); }
                            if(binding.serviceChargeLay.getVisibility() == GONE) { compJson.put("service_charge", serviceChargeEdt.getText().toString());}

                            compJson.put("totalPartAmt", binding.totalAmtText.getText().toString());
                            compJson.put("service_charge",binding.serviceChargeEdt.getText());


                        }
                        else{

                            if(child_layout_fault!=null && child_layout_fault.getChildAt(0)!=null){
                                Spinner solGiven = child_layout_fault.getChildAt(0).findViewById(R.id.solGivenSpinner);
                                if(warr_st.getText().toString().startsWith("IN") && otherMake(getSpinnerSelectedItem(solGiven))) {
                                    if(viewModel.isPaymentBuild() && binding.dopayment.getVisibility() ==GONE){
                                        compJson.put("totalPartAmt", binding.totalAmtText.getText().toString());
                                        compJson.put("service_charge","");
                                    }
                                    else{
                                        compJson.put("totalPartAmt", binding.totalAmtText.getText().toString());
                                        compJson.put("service_charge","");
                                    }

                                }

                                compJson.put("amc_collected","");
                                compJson.put("service_charge", "");
                                compJson.put("call_processing_charges", "");
                                compJson.put("processing_partcode", "");

                            }
                            else{

                                compJson.put("totalPartAmt","");
                                compJson.put("service_charge","");
                                compJson.put("amc_collected","");
                                compJson.put("cash_handle_charg","");
                                compJson.put("service_charge", "");
                                compJson.put("call_processing_charges", "");
                                compJson.put("processing_partcode", "");
                            }

                        }


                    }

                    compJson.put("s_c_m", editSCMcode.getText().toString());

                    if(binding.amcCollectedLay.getVisibility() == VISIBLE){
                        compJson.put("amc_collected", amcCollectedSpinner.getSelectedItem());
                    }
                    else{
                        compJson.put("amc_collected","");
                    }

                    if(binding.paylay.getVisibility() == VISIBLE || binding.serviceChargeLay.getVisibility()==VISIBLE){
                        compJson.put("totalPartAmt", binding.totalAmtText.getText().toString());
                        compJson.put("service_charge",binding.serviceChargeEdt.getText());
                    }else{
                        compJson.put("totalPartAmt","");
                        compJson.put("service_charge","");
                    }

                    if(checkPaymentRadioBtn.equalsIgnoreCase(getString(R.string.ByCASH)) && binding.radioCash.isChecked()){ compJson.put("cash_handle_charg", binding.chargesCashHand.getText().toString()); }
                    else{ compJson.put("cash_handle_charg","");}


                    JSONArray saveSelectedPartListJson = getFaultConsumed();

                    if(saveSelectedPartListJson==null){
                        showResponse("Invalid Details Of Faulty","If you have select parts, Data is not valid,try with another data \n\nContact to Admin");
                        throw new IllegalArgumentException("FaultyDetailsInvalid");
                    }else{
                        compJson.put("faultRepairList", saveSelectedPartListJson);
                    }

                    compJson.put("paymentList", getPaymentArray());

                    compJson.put("pnaList",  new JSONArray());
                    compJson.put("epList", new JSONArray());
                    compJson.put("requestForReson", "");
                    compJson.put("pending_reason", "");
                    compJson.put("cancel_reason", "");

                }
            }
            return compJson;
        }
        catch (Exception ee){
            return null;
        }
    }

    private JSONArray getPartJson() {

        JSONArray partArray = new JSONArray();

        for (int i = 0; i < child_layout_fault.getChildCount(); i++) {

            View viewX = child_layout_fault.getChildAt(i);

            Spinner probObserSpinner = viewX.findViewById(R.id.probObserSpinner);
            Spinner solGivenSpinner = viewX.findViewById(R.id.solGivenSpinner);

            JSONObject replaceSaveJson = new JSONObject();

            try{

                replaceSaveJson.put("voc_code",probObserSpinner.getSelectedItem());
                replaceSaveJson.put("solution_code",solGivenSpinner.getSelectedItem());

            } catch (Exception e) {

            }

            partArray.put(replaceSaveJson);

        }

        return partArray;
    }


    private boolean partQuotationValid() {
        return complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y");
    }

    private JSONObject getCompaintBaseJson() {

        JSONObject pendingObj = new JSONObject();

        try{

            pendingObj.put("battery_option", "");
            pendingObj.put("other_battery_option", "");
            pendingObj.put("job_no", job1);
            pendingObj.put("eid", sharedPrefs.getEngId());
            pendingObj.put("latitude", String.valueOf(lat));
            pendingObj.put("longitude", String.valueOf(lon));
            pendingObj.put("date_time", realTime.getText().toString());
            pendingObj.put("location_address", jobLocation.getText().toString());
            pendingObj.put("warranty_status", warr_st.getText().toString());
            pendingObj.put("app_version", VERSION_NAME);
            pendingObj.put("dop", dopTextView.getText().toString());
            pendingObj.put("serial_no", srNo.getText().toString());
            pendingObj.put("model_id", model_id);
            pendingObj.put("model", model.getText().toString());
            pendingObj.put("remark", complainRemarks.getText().toString().trim());
            pendingObj.put("path_img", fileName1);
            pendingObj.put("path_img1", fileName2);
            pendingObj.put("path_img2", fileName3);
            pendingObj.put("fileName5", fileName6);
            pendingObj.put("path_img_serial", complaintMasterModel.getSr_img_path().isEmpty()? serialFileName:complaintMasterModel.getSr_img_path());
            pendingObj.put("path_img_sign", signFileName);
            pendingObj.put("c_type", "Repair");

            pendingObj.put("comp_attend", "");
            pendingObj.put("comp_attend_detail", "");
            pendingObj.put("partner_met_name", "");
            pendingObj.put("sold_unsold", "");
            pendingObj.put("repl_req_flag", "");
            pendingObj.put("partner_name", "");
            pendingObj.put("partner_mobile", "");
            pendingObj.put("partner_location", "");
            pendingObj.put("origin", origin);
            pendingObj.put("manufacturing_date", manufacturing_date);
            pendingObj.put("primary_sale_date", primary_sale_date);
            pendingObj.put("physical_condition", "");
            pendingObj.put("secondary_sale_date", secondary_sale_date);
            pendingObj.put("tertiary_sale_date", tertiary_sale_date);
            pendingObj.put("calulation_source", calulation_source);
            pendingObj.put("product_used_in", "");
            pendingObj.put("non_recommended", "");
            pendingObj.put("close_reason", "");
            pendingObj.put("service_charge", "");
            pendingObj.put("pending_reason", "");
            pendingObj.put("quotation_no", "");
            pendingObj.put("electric_fail_hrs", electricFailureInHrsSpinner.getSelectedItem().toString());

            if(!physicalConditionList.isEmpty() && binding.physicalConditionSpinner.getSelectedItemPosition()!=0){
                pendingObj.put("physical_condition",physicalConditionList.get(binding.physicalConditionSpinner.getSelectedItemPosition()).getId());
            }else{
                pendingObj.put("physical_condition","");
            }

            String partnerid="",partnerType="";


            if(binding.ltyPartnerType.getVisibility()==VISIBLE && !partnerTypeList.isEmpty() && binding.spinnerPartnerType.getSelectedItemPosition()!=0){
                partnerid = partnerTypeList.get(binding.spinnerPartnerType.getSelectedItemPosition()).getSapId();
                partnerType= partnerTypeList.get(binding.spinnerPartnerType.getSelectedItemPosition()).getType();

                pendingObj.put("partnerId",partnerid);
                pendingObj.put("partnerType",partnerType);
            }
            else{
                pendingObj.put("partnerId","");
                pendingObj.put("partnerType","");
            }

            if(binding.complaintAttentSpinner.getSelectedItemPosition()!=0){
                pendingObj.put("comp_attend",binding.complaintAttentSpinner.getSelectedItem());
                pendingObj.put("sold_unsold",binding.soldUnsoldSpinnner.getSelectedItem().toString());
            }



        }catch (Exception ee){

        }

        return pendingObj;
    }

    private boolean validatePartSerialsOnCloser(ViewBinding childBinding, int i) {

        EditText newSerialNumber =null;
        boolean newSerialNumberLtyVisibility = false;
        Button newSerialVerfiyBtn = null;

        EditText oldSerialNumber =null;
        boolean  oldSerialNumberLtyVisibility = false;
        Button   oldSerialVerifyBtn = null;

        if(childBinding instanceof ChildFaultRepairLayoutBinding bindChild){

            newSerialNumber = bindChild.partcodenameFault;
            newSerialNumberLtyVisibility = bindChild.llAutocompleate.getVisibility()==VISIBLE;
            newSerialVerfiyBtn = bindChild.newSerialVerifyBtn;

            oldSerialNumber = bindChild.oldSerialTxt;
            oldSerialNumberLtyVisibility = bindChild.oldSerialLinLay.getVisibility()==VISIBLE;
            oldSerialVerifyBtn = bindChild.oldSerialVerifyBtn;
        }
        else if(childBinding instanceof PartQuotationViewBinding bindChild){

            newSerialNumber = bindChild.newSerialEd;
            newSerialNumberLtyVisibility = bindChild.newSerialLty.getVisibility()==VISIBLE;
            newSerialVerfiyBtn = bindChild.newSerialVerifyBtn;

            oldSerialNumber = bindChild.oldSerialTxt;
            oldSerialNumberLtyVisibility = bindChild.oldSerialLinLay.getVisibility()==VISIBLE;
            oldSerialVerifyBtn = bindChild.oldSerialVerifyBtn;
        }


        if(newSerialNumber==null) {
            return false;
        }


        if(newSerialNumberLtyVisibility && newSerialNumber.getText().toString().isEmpty()) {
            Toast.makeText(this, "Empty New Serial No. In Part( " +(i+1)+" )", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(newSerialNumberLtyVisibility && newSerialNumber.getText().length()<10) {
            Toast.makeText(this, "New Serial Length Should Be 10 Or Greater ", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(complaintMasterModel.getApp_special_action().equalsIgnoreCase("1") && viewModel.isWMSBuild()){
            if (newSerialNumberLtyVisibility &&
                    (
                            newSerialVerfiyBtn.getVisibility()==GONE ||
                                    (
                                            newSerialVerfiyBtn.getVisibility()==VISIBLE &&
                                                    (
                                                            newSerialVerfiyBtn.getText().toString().equalsIgnoreCase(getResources().getString(R.string.invalid)) ||
                                                                    newSerialVerfiyBtn.getText().toString().equalsIgnoreCase(getResources().getString(R.string.verify))
                                                    )
                                    )
                    )
            )
            {
                showResponse("Invalid New Serial No.",getResources().getString(R.string.invalidNewSerialNoNotInEngStock));
                newSerialNumber.getText().clear();
                newSerialNumber.setEnabled(true);
                return false;
            }
        }



        if(oldSerialNumberLtyVisibility && oldSerialNumber.getText().toString().isEmpty()) {
            Toast.makeText(this, "Old Serial No. Empty In Part( " +(i+1)+" )", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(oldSerialNumberLtyVisibility && oldSerialNumber.getText().length()<10) {
            Toast.makeText(this, "Old Serial Length: Should Be 10 Or Greater ", Toast.LENGTH_SHORT).show();
            return false;
        }

       /* if( complaintMasterModel.getApp_special_action().equalsIgnoreCase("1") && viewModel.getTrioDetails()!=null && !viewModel.getTrioDetails().isEmpty() && oldSerialNumberLtyVisibility && viewModel.isWMSBuild()){

            if (oldSerialVerifyBtn.getVisibility()==GONE || (oldSerialVerifyBtn.getVisibility()==VISIBLE && (
                    oldSerialVerifyBtn.getText().toString().equalsIgnoreCase(getResources().getString(R.string.invalid)) ||
                            oldSerialVerifyBtn.getText().toString().equalsIgnoreCase(getResources().getString(R.string.verify))
            ))

            )
            {
                showResponse("Invalid Old Serial No.",getResources().getString(R.string.invalidOldSerialNumber));
                oldSerialNumber.getText().clear();
                oldSerialNumber.setEnabled(true);
                return false;

            }
        }*/

        if(viewModel.isWMSBuild() && complaintMasterModel.getApp_special_action().equalsIgnoreCase("1")){
            if (oldSerialNumber != null && dummySerialMap.containsKey(oldSerialNumber.getText().toString()) &&
                    "Y".equalsIgnoreCase(dummySerialMap.getOrDefault(oldSerialNumber.getText().toString(), ""))
            ) {

            }
            else if (viewModel.getTrioDetails()!=null && !viewModel.getTrioDetails().isEmpty() && oldSerialNumberLtyVisibility)
            {

                if (oldSerialVerifyBtn.getVisibility()==GONE || (oldSerialVerifyBtn.getVisibility()==VISIBLE && (
                        oldSerialVerifyBtn.getText().toString().equalsIgnoreCase(getResources().getString(R.string.invalid)) ||
                                oldSerialVerifyBtn.getText().toString().equalsIgnoreCase(getResources().getString(R.string.verify)))))
                {
                    showResponse("Invalid Old Serial No.",getResources().getString(R.string.invalidOldSerialNumber));
                    oldSerialNumber.getText().clear();
                    oldSerialNumber.setEnabled(true);
                    return false;

                }

            }
        }

        return true;
    }


    private boolean isAmountDiscrepancyFound() {

        String ttlAmtFound = binding.totalAmtText.getText().toString().trim();
        String sc = binding.serviceChargeEdt.getText().toString().trim();

        double partPrice = 0.0;
        double ttlAmt = 0.0;
        double scc = 0.0;

        if (isValidAmount(ttlAmtFound) && isValidAmount(sc)) {

            scc = Double.parseDouble(sc);
            ttlAmt = Double.parseDouble(ttlAmtFound);

            // Total amount == service charge
            if (Double.compare(ttlAmt, scc) != 0) {

                // No parts/payment
                if (paymentDonePartList == null || paymentDonePartList.isEmpty()) {
                    return true;
                }

                for (int i = 0; i < paymentDonePartList.size(); i++) {

                    PaymentItem model = paymentDonePartList.get(i);

                    if (model != null
                            && model.getPartCode() != null
                            && !model.getPartCode().trim().isEmpty()
                            && model.getPartPrice() != null
                            && isValidAmount(model.getPartPrice())) {

                        partPrice += Double.parseDouble(
                                model.getPartPrice().trim()
                        );
                    }
                }

                double calculatedTotal = partPrice + scc;

                try{

                    if(isValidAmount(complaintMasterModel.getCard_charges()) && complaintMasterModel.getJob_mode_of_payment().equalsIgnoreCase("BY CARD")){
                        calculatedTotal = calculatedTotal+Double.parseDouble(complaintMasterModel.getCard_charges());
                    }
                    else if(isValidAmount(complaintMasterModel.getJob_cash_handle_charg()) && complaintMasterModel.getJob_mode_of_payment().equalsIgnoreCase("BY CASH")){
                        calculatedTotal = calculatedTotal+Double.parseDouble(complaintMasterModel.getJob_cash_handle_charg());
                    }

                   /* if(isValidAmount(complaintMasterModel.getother_make_charges())){
                        calculatedTotal = calculatedTotal +Double.parseDouble(complaintMasterModel.getother_make_charges());
                    }*/
                }
                catch (Exception ee){}

                return Double.compare(ttlAmt, calculatedTotal) != 0;
            }
        }

        return false;
    }

    private boolean isValidAmount(String amt) {
        return !amt.isEmpty() && !amt.isBlank() ;
    }

    private boolean validateCustomerDetails(){

        String name = ValidationManagerKt.validateName(binding.NAME1.getText().toString());
        String phone  = ValidationManagerKt.isPhoneValid(binding.PHONE1.getText().toString());
        String address  = ValidationManagerKt.validateAddress(binding.address1.getText().toString());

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

        if(binding.stateLayout.customerCity.getText().toString().isEmpty()){
            Toast.makeText(this, "Invalid City", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(binding.stateLayout.customerState.getText().toString().isEmpty()){
            Toast.makeText(this, "Invalid State", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(binding.address1.getText().toString().isEmpty() || binding.address1.getText().toString().startsWith("FSE Please update customer address during FRT")){
            Toast.makeText(LithiumEdit.this, "Customer Address cannot be blank.", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(binding.NAME1.getText().toString().isEmpty() || binding.NAME1.getText().toString().startsWith(Constant.FRT_EDITABLE)){
            Toast.makeText(LithiumEdit.this, "Customer name cannot be blank.", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private boolean validateProductDetails(){

        if (!validateCustomerDetails()) {
            return false;
        }

        if (isStartWithZNonValidate()) {

            NotifyUserUtils.showResponse(Constant.INVALIDE_DOP_CLOSE2, LithiumEdit.this);
            repairStatusSpinner.setSelection(0);
            return false;
        }

        if (complaintMasterModel.getAllow_serial_change()
                && "IN".equalsIgnoreCase(complaintMasterModel.getWarranty_status())
                && "Y".equalsIgnoreCase(checkAgiing)) {

            showResponse(getResources().getString(R.string.dop_valide_beforePNA2));
            return false;
        }

        if ("IN".equalsIgnoreCase(complaintMasterModel.getWarranty_status()) &&
                ("".equalsIgnoreCase(complaintMasterModel.getSr_appr_jobwise()) ||
                        "NO".equalsIgnoreCase(complaintMasterModel.getSr_appr_jobwise()))) {

            NotifyUserUtils.showResponse(Constant.INVALIDE_DOP_CLOSE2, LithiumEdit.this);
            repairStatusSpinner.setSelection(0);
            return false;
        }

        if (srNo.getText().toString().trim().equalsIgnoreCase("") ) {
            Toast.makeText(this, "Invalide serial number cann't be empty", Toast.LENGTH_SHORT).show();
            return false;
        }


        if (serialNumberSRCIV.getDrawable() == null && flagSerialNumberImageMandatory) {
            showResponse("Serial Number Image Mandatory");
            return false;
        }


        if (binding.lyPhysicalCond.getVisibility() == View.VISIBLE
                && binding.physicalConditionSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(LithiumEdit.this, "Please Select Physical Condition", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (complaint_attent_Spinner.getSelectedItemPosition() == 0) {
            Toast.makeText(LithiumEdit.this, "Please Select Point of service", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (binding.soldUnsoldSpinnner.getSelectedItemPosition()==0) {
            Toast.makeText(LithiumEdit.this, "Please Select Sold/Unsold", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (binding.lyLithiumDetails.getRoot().getVisibility() == View.VISIBLE){

            if (binding.lyLithiumDetails.motorMakeLty.getVisibility()==VISIBLE && binding.lyLithiumDetails.motorMakeTv.getText().toString().isEmpty()){
                Toast.makeText(LithiumEdit.this, "Please Enter Motor make", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.lyLithiumDetails.motorCapaTv.getSelectedItemPosition()==0){
                Toast.makeText(LithiumEdit.this, "Please Enter Motor Capacity", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.lyLithiumDetails.controllerMakeLty.getVisibility()==VISIBLE && binding.lyLithiumDetails.controllerMakeTv.getText().toString().isEmpty()){
                Toast.makeText(LithiumEdit.this, "Please Enter Controller Make", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (/*binding.lyLithiumDetails.contCapacityTv.getText().toString().isEmpty() */binding.lyLithiumDetails.contCapacityTv.getSelectedItemPosition()==0){
                Toast.makeText(LithiumEdit.this, "Please Enter Controller Capacity", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.lyLithiumDetails.chargerMakeTv.getText().toString().isEmpty()){
                Toast.makeText(LithiumEdit.this, "Please Enter Charger Make", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (/*binding.lyLithiumDetails.chargerCapaTv.getText().toString().isEmpty()*/ binding.lyLithiumDetails.chargerCapaTv.getSelectedItemPosition()==0){
                Toast.makeText(LithiumEdit.this, "Please Enter Charger Capacity", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.lyLithiumDetails.oemNameTv.getText().toString().isEmpty()){
                Toast.makeText(LithiumEdit.this, "Please Enter OEM Name", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.lyLithiumDetails.oemCodeLty.getVisibility()==VISIBLE && binding.lyLithiumDetails.oemCodeTv.getText().toString().isEmpty()){
                Toast.makeText(LithiumEdit.this, "Please Enter OEM Code", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.lyLithiumDetails.serviceNameTv.getText().toString().isEmpty()){
                Toast.makeText(LithiumEdit.this, "Please Enter Service Hub Name", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.lyLithiumDetails.serviceCodeTv.getText().toString().isEmpty()){
                Toast.makeText(LithiumEdit.this, "Please Enter Service Hub Code", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.lyLithiumDetails.serviceCityTv.getText().toString().isEmpty()){
                Toast.makeText(LithiumEdit.this, "Please Enter Service Hub City", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        if (binding.phyconditionLithium.getRoot().getVisibility() == View.VISIBLE){

            if (binding.phyconditionLithium.lytCabinet.getVisibility() == View.VISIBLE
                    && binding.phyconditionLithium.spinnerCabinet.getSelectedItemPosition() == 0){
                Toast.makeText(LithiumEdit.this, "Please Select Cabinet", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.phyconditionLithium.lytBezel.getVisibility() == View.VISIBLE
                    && binding.phyconditionLithium.spinnerBezel.getSelectedItemPosition() == 0){
                Toast.makeText(LithiumEdit.this, "Please Select Bezel", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.phyconditionLithium.lytTerminals.getVisibility() == View.VISIBLE
                    && binding.phyconditionLithium.spinnerTerminals.getSelectedItemPosition() == 0){
                Toast.makeText(LithiumEdit.this, "Please Select Terminals", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.phyconditionLithium.lytOnoffSwitch.getVisibility() == View.VISIBLE
                    && binding.phyconditionLithium.spinnerOnoffSwitch.getSelectedItemPosition() == 0){
                Toast.makeText(LithiumEdit.this, "Please Select On Off Switch", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.phyconditionLithium.lytDisplay.getVisibility() == View.VISIBLE
                    && binding.phyconditionLithium.spinnerDisplay.getSelectedItemPosition() == 0){
                Toast.makeText(LithiumEdit.this, "Please Select Display", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.phyconditionLithium.lytMCB.getVisibility() == View.VISIBLE
                    && binding.phyconditionLithium.spinnerMCB.getSelectedItemPosition() == 0){
                Toast.makeText(LithiumEdit.this, "Please Select MCB", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.phyconditionLithium.lytConnectors.getVisibility() == View.VISIBLE
                    && binding.phyconditionLithium.spinnerConnectors.getSelectedItemPosition() == 0){
                Toast.makeText(LithiumEdit.this, "Please Select Connectors", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.phyconditionLithium.lytCommunication.getVisibility() == View.VISIBLE
                    && binding.phyconditionLithium.spinnerCommunication.getSelectedItemPosition() == 0){
                Toast.makeText(LithiumEdit.this, "Please Select Communication FRC Cable", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.phyconditionLithium.lytProductSerial.getVisibility() == View.VISIBLE
                    && binding.phyconditionLithium.spinnerProductSerial.getSelectedItemPosition() == 0){
                Toast.makeText(LithiumEdit.this, "Please Select Product Serial No.", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (binding.ltyVisualInsp.lytSOCStatus.getVisibility() == View.VISIBLE && binding.ltyVisualInsp.spinnerSOCStatus.getText().toString().isEmpty()){
                Toast.makeText(LithiumEdit.this, "Please Enter SOC status", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.ltyVisualInsp.lytSOCStatus.getVisibility() == View.VISIBLE && binding.ltyVisualInsp.spinnerSOCStatus.getText().toString().isEmpty()
                    && (Integer.parseInt(binding.ltyVisualInsp.spinnerSOCStatus.getText().toString())>100 || Integer.parseInt(binding.ltyVisualInsp.spinnerSOCStatus.getText().toString())<0)

            ){
                Toast.makeText(LithiumEdit.this, " Invalid SOC%. Enter a value from 0 - 100.", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (binding.ltyVisualInsp.lytWarning.getVisibility() == View.VISIBLE
                    && binding.ltyVisualInsp.spinnerWarning.getSelectedItemPosition() == 0){
                Toast.makeText(LithiumEdit.this, "Please Select Warning", Toast.LENGTH_SHORT).show();
                return false;
            }
        }






        if (warr_st.getText().toString().isEmpty()) {
            showResponse("Warranty Status Couldn't be Blank");
            return false;
        }

        if ("OUT".equalsIgnoreCase(warr_st.getText().toString())) {

            if (dopTextView.getText().toString().trim().isEmpty()
                    || dopTextView.getText().toString().equals("0000-00-00")) {

                dopTextView.setError("Can not be blank");
                dopTextView.requestFocus();
                return false;

            } else {
                dopTextView.setError(null);
            }

        }
        else {
            dopTextView.setError(null);
        }

        if (binding.ltyVisualInsp.getRoot().getVisibility() == View.VISIBLE){

            if (binding.ltyVisualInsp.ltyVisualLeadSpinner.getVisibility() == View.VISIBLE
                    && binding.ltyVisualInsp.spinnerWaterlevel.getSelectedItemPosition() == 0){
                Toast.makeText(this, "Please Select Water level", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.ltyVisualInsp.ltyVisualLeadSpinner.getVisibility() == View.VISIBLE
                    && binding.ltyVisualInsp.spinnerTopLidPending.getSelectedItemPosition() == 0){
                Toast.makeText(this, "Please Select Top Lid", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.ltyVisualInsp.ltyVisualLeadSpinner.getVisibility() == View.VISIBLE
                    && binding.ltyVisualInsp.spinnerContainer.getSelectedItemPosition() == 0){
                Toast.makeText(this, "Please Select Container", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.ltyVisualInsp.ltyVisualLeadSpinner.getVisibility() == View.VISIBLE
                    && binding.ltyVisualInsp.spinnerPendingTerminal.getSelectedItemPosition() == 0){
                Toast.makeText(this, "Please Select Terminal", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.ltyVisualInsp.ltyVisualESSSpinner.getVisibility() == View.VISIBLE
                    && binding.ltyVisualInsp.spinnerInternalCondition.getSelectedItemPosition() == 0){
                Toast.makeText(this, "Please Select Internal Condition", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.ltyVisualInsp.ltyVisualESSSpinner.getVisibility() == View.VISIBLE
                    && binding.ltyVisualInsp.spinnerCellCondition.getSelectedItemPosition() == 0){
                Toast.makeText(this, "Please Select Cell Condition", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.ltyVisualInsp.ltyVisualESSSpinner.getVisibility() == View.VISIBLE
                    && binding.ltyVisualInsp.spinnerConditionBMS.getSelectedItemPosition() == 0){
                Toast.makeText(this, "Please Select Condition of BMS", Toast.LENGTH_SHORT).show();
                return false;
            }

        }

        int backinmin =binding.ltyChargerMet.backupInMinEd.getText().toString().isEmpty()?0:Integer.parseInt(binding.ltyChargerMet.backupInMinEd.getText().toString());

        if (binding.ltyChargerMet.getRoot().getVisibility() == View.VISIBLE){

            if (binding.ltyChargerMet.ltyMETESSInstalled.getVisibility() == View.VISIBLE
                    && binding.ltyChargerMet.spinnerMETESSInstalled.getSelectedItemPosition() == 0){
                Toast.makeText(this, "Please Select Test Method", Toast.LENGTH_SHORT).show();
                return false;
            }

            if(!complaintMasterModel.getInitial_btr().equalsIgnoreCase("D")
                    && binding.ltyChargerMet.btnBeforeCharging.getVisibility()==VISIBLE) {
                Toast.makeText(this, "Please fill \"Report Before Test\" readings first", Toast.LENGTH_SHORT).show();
                return false;
            }
            if(!complaintMasterModel.getFinal_btr().equalsIgnoreCase("D")
                    && binding.ltyChargerMet.btnAfterCharging.getVisibility()==VISIBLE) {
                Toast.makeText(this, "Please fill \"Report After Test\"   readings first", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.ltyChargerMet.ltyChargerInstalled.getVisibility() == View.VISIBLE
                    && binding.ltyChargerMet.spinnerChargerInstalled.getSelectedItemPosition() == 0){
                Toast.makeText(this, "Please Select Charger Installed", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (binding.ltyChargerMet.ltyChargerRemove.getVisibility() == View.VISIBLE
                    && binding.ltyChargerMet.spinnerChargerRemoved.getSelectedItemPosition() == 0){
                Toast.makeText(this, "Please Select Charger Remove", Toast.LENGTH_SHORT).show();
                return false;
            }
            if(binding.ltyChargerMet.ltyTemp.getVisibility() ==VISIBLE  && (binding.ltyChargerMet.tvLTemp.getText().toString() !=null && binding.ltyChargerMet.tvLTemp.getText().toString().isEmpty())) {
                Toast.makeText(this, "Please Enter Temperature", Toast.LENGTH_SHORT).show();
                return false;
            }
            if(binding.ltyChargerMet.ltyTemp.getVisibility() ==VISIBLE && invalideTemp(binding.ltyChargerMet.tvLTemp.getText())){
                Toast.makeText(this, "invalide Temperature", Toast.LENGTH_SHORT).show();
                return false;
            }
            if(binding.ltyChargerMet.backupInMinEd.getText().toString().isEmpty() && binding.ltyChargerMet.lyBackinMin.getVisibility()==VISIBLE){
                Toast.makeText(this, "Enter Backup In Min ", Toast.LENGTH_SHORT).show();
                return false;
            }
            if(backinmin > 59 && binding.ltyChargerMet.lyBackinMin.getVisibility()==VISIBLE ){
                Toast.makeText(this, "Invalid Backup In Min, should be less than 59 min ", Toast.LENGTH_SHORT).show();
                return false;
            }
            if(binding.ltyChargerMet.backupInHrsEd.getText().toString().isEmpty() && binding.ltyChargerMet.lyBackinHrs.getVisibility()==VISIBLE){
                Toast.makeText(this, "Enter Backup In Hrs", Toast.LENGTH_SHORT).show();
                return false;
            }

           /* if (binding.ltyChargerMet.ltyCellWelding.getVisibility() == View.VISIBLE
                    && binding.ltyChargerMet.spinnerCellWelding.getSelectedItemPosition() == 0){
                Toast.makeText(this, "Please Select Cell Welding", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.ltyChargerMet.ltyTempSensor.getVisibility() == View.VISIBLE
                    && binding.ltyChargerMet.spinnerTempSensor.getSelectedItemPosition() == 0){
                Toast.makeText(this, "Please Select Temperature Sensor", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.ltyChargerMet.ltyVoltageSensor.getVisibility() == View.VISIBLE
                    && binding.ltyChargerMet.spinnerVoltageSensor.getSelectedItemPosition() == 0){
                Toast.makeText(this, "Please Select Cell Voltage Sensor", Toast.LENGTH_SHORT).show();
                return false;
            }*/
            if (binding.ltyChargerMet.ltyChargerInstalled.getVisibility() == VISIBLE && binding.ltyChargerMet.ltyChargerRemove.getVisibility() == VISIBLE ){
                if(binding.ltyChargerMet.spinnerChargerInstalled.getSelectedItem().toString().equalsIgnoreCase("YES")
                        && binding.ltyChargerMet.spinnerChargerRemoved.getSelectedItem().toString().equalsIgnoreCase("No")){
                    showResponse("Due to Charger Not Removed Yet. You are not allowed to create Request For Replacement Approval");
                    return false;
                }
            }

        }

        return true;
    }

    private void saveComplaintProductApi() {

        try {

            JSONObject productObj = new JSONObject();

            productObj.put("job_no", job1);
            productObj.put("eid", sharedPrefs.getEngId());
            productObj.put("date_time",
                    realTime.getText() != null
                            ? realTime.getText().toString().trim()
                            : "");
            productObj.put("warranty_status", warr_st.getText().toString());
            productObj.put("app_version", VERSION_NAME);
            productObj.put("dop", dopTextView.getText().toString());
            productObj.put("serial_no", srNo.getText().toString());
            productObj.put("path_img_serial", complaintMasterModel.getSr_img_path().isEmpty()? serialFileName:complaintMasterModel.getSr_img_path());
            productObj.put("model_id", model_id);
            productObj.put("model", model.getText().toString());
            productObj.put("remark", "");
            productObj.put("c_type", "Repair");
            productObj.put("comp_attend", binding.complaintAttentSpinner.getSelectedItem());
            productObj.put("comp_attend_detail", "");
            productObj.put("physical_condition", physicalConditionList.get(binding.physicalConditionSpinner.getSelectedItemPosition()).getId());

            String charger_installed = binding.ltyChargerMet.spinnerChargerInstalled.getSelectedItemPosition() == 0?"":binding.ltyChargerMet.spinnerChargerInstalled.getSelectedItem().toString();
            String charger_removed = binding.ltyChargerMet.spinnerChargerRemoved.getSelectedItemPosition() == 0?"":binding.ltyChargerMet.spinnerChargerRemoved.getSelectedItem().toString();
            String test_met = binding.ltyChargerMet.spinnerMETESSInstalled.getSelectedItemPosition() == 0?"":binding.ltyChargerMet.spinnerMETESSInstalled.getSelectedItem().toString();
            String top_lid = binding.ltyVisualInsp.spinnerTopLidPending.getSelectedItemPosition() == 0?"":binding.ltyVisualInsp.spinnerTopLidPending.getSelectedItem().toString();
            String terminal = binding.ltyVisualInsp.spinnerPendingTerminal.getSelectedItemPosition() == 0?"":binding.ltyVisualInsp.spinnerPendingTerminal.getSelectedItem().toString();
            String containter = binding.ltyVisualInsp.spinnerContainer.getSelectedItemPosition() == 0?"":binding.ltyVisualInsp.spinnerContainer.getSelectedItem().toString();
            String water_level = binding.ltyVisualInsp.spinnerWaterlevel.getSelectedItemPosition() == 0?"":binding.ltyVisualInsp.spinnerWaterlevel.getSelectedItem().toString();

            productObj.put("test_met",test_met);
            productObj.put("top_lid",top_lid);
            productObj.put("terminal",terminal);
            productObj.put("containter",containter);
            productObj.put("water_level",water_level);
            productObj.put("charger_installed",charger_installed);
            productObj.put("charger_removed",charger_removed);
            productObj.put("load_in_wtt",binding.ltyChargerMet.tvLoadInWtt.getText().toString());
            productObj.put("temp",binding.ltyChargerMet.tvLTemp.getText().toString());


            JSONArray lithiumDetailList = new JSONArray();
            JSONObject lithiumObj = new JSONObject();

            lithiumObj.put("motor_make", binding.lyLithiumDetails.motorMakeTv.getText().toString());
            lithiumObj.put("motor_capacity",binding.lyLithiumDetails.motorCapaTv.getSelectedItem().toString());
            lithiumObj.put("controller_make", binding.lyLithiumDetails.controllerMakeTv.getText().toString());
            lithiumObj.put("controller_capacity",binding.lyLithiumDetails.contCapacityTv.getSelectedItem().toString() );
            lithiumObj.put("charger_make",binding.lyLithiumDetails.chargerMakeTv.getText().toString() );
            lithiumObj.put("charger_capacity",binding.lyLithiumDetails.chargerCapaTv.getSelectedItem().toString() );
            lithiumObj.put("oem_name",binding.lyLithiumDetails.oemNameTv.getText().toString() );
            lithiumObj.put("oem_code",binding.lyLithiumDetails.oemCodeTv.getText().toString() );
            lithiumObj.put("service_hub_name", binding.lyLithiumDetails.serviceNameTv.getText().toString());
            lithiumObj.put("service_hub_code", binding.lyLithiumDetails.serviceCodeTv.getText().toString());
            lithiumObj.put("service_hub_city", binding.lyLithiumDetails.serviceCityTv.getText().toString());

            String cabinet = binding.phyconditionLithium.spinnerCabinet.getSelectedItemPosition() == 0?"":binding.phyconditionLithium.spinnerCabinet.getSelectedItem().toString();
            String bezel = binding.phyconditionLithium.spinnerBezel.getSelectedItemPosition() == 0?"":binding.phyconditionLithium.spinnerBezel.getSelectedItem().toString();
            String terminals = binding.phyconditionLithium.spinnerTerminals.getSelectedItemPosition() == 0?"":binding.phyconditionLithium.spinnerTerminals.getSelectedItem().toString();
            String on_off_switch = binding.phyconditionLithium.spinnerOnoffSwitch.getSelectedItemPosition() == 0?"":binding.phyconditionLithium.spinnerOnoffSwitch.getSelectedItem().toString();
            String display = binding.phyconditionLithium.spinnerDisplay.getSelectedItemPosition() == 0?"":binding.phyconditionLithium.spinnerDisplay.getSelectedItem().toString();
            String mcb = binding.phyconditionLithium.spinnerMCB.getSelectedItemPosition() == 0?"":binding.phyconditionLithium.spinnerMCB.getSelectedItem().toString();
            String connectors = binding.phyconditionLithium.spinnerConnectors.getSelectedItemPosition() == 0?"":binding.phyconditionLithium.spinnerConnectors.getSelectedItem().toString();
            String commu_frc_cable = binding.phyconditionLithium.spinnerCommunication.getSelectedItemPosition() == 0?"":binding.phyconditionLithium.spinnerCommunication.getSelectedItem().toString();
            String product_serial_no = binding.phyconditionLithium.spinnerProductSerial.getSelectedItemPosition() == 0?"":binding.phyconditionLithium.spinnerProductSerial.getSelectedItem().toString();
            String internal_condition = binding.ltyVisualInsp.spinnerInternalCondition.getSelectedItemPosition() == 0?"":binding.ltyVisualInsp.spinnerInternalCondition.getSelectedItem().toString();
            String cell_condition = binding.ltyVisualInsp.spinnerCellCondition.getSelectedItemPosition() == 0?"":binding.ltyVisualInsp.spinnerCellCondition.getSelectedItem().toString();
            String condition_bms = binding.ltyVisualInsp.spinnerConditionBMS.getSelectedItemPosition() == 0?"":binding.ltyVisualInsp.spinnerConditionBMS.getSelectedItem().toString();
            String warning = binding.ltyVisualInsp.spinnerWarning.getSelectedItemPosition() == 0?"":binding.ltyVisualInsp.spinnerWarning.getSelectedItem().toString();
            String cell_welding = binding.spinnerCellWelding.getSelectedItemPosition() == 0?"":binding.spinnerCellWelding.getSelectedItem().toString();
            String temp_sensor = binding.spinnerTempSensor.getSelectedItemPosition() == 0?"":binding.spinnerTempSensor.getSelectedItem().toString();
            String voltage_sensor = binding.spinnerVoltageSensor.getSelectedItemPosition() == 0?"":binding.spinnerVoltageSensor.getSelectedItem().toString();

            /*  String cell_welding = binding.ltyChargerMet.spinnerCellWelding.getSelectedItemPosition() == 0?"":binding.ltyChargerMet.spinnerCellWelding.getSelectedItem().toString();
            String temp_sensor = binding.ltyChargerMet.spinnerTempSensor.getSelectedItemPosition() == 0?"":binding.ltyChargerMet.spinnerTempSensor.getSelectedItem().toString();
            String voltage_sensor = binding.ltyChargerMet.spinnerVoltageSensor.getSelectedItemPosition() == 0?"":binding.ltyChargerMet.spinnerVoltageSensor.getSelectedItem().toString();*/


            lithiumObj.put("cabinet",cabinet);
            lithiumObj.put("bezel",bezel);
            lithiumObj.put("terminals",terminals);
            lithiumObj.put("on_off_switch", on_off_switch);
            lithiumObj.put("display",display);
            lithiumObj.put("mcb", mcb);
            lithiumObj.put("connectors", connectors);
            lithiumObj.put("commu_frc_cable",commu_frc_cable);
            lithiumObj.put("product_serial_no", product_serial_no);
            lithiumObj.put("internal_condition",internal_condition);
            lithiumObj.put("cell_condition", cell_condition);
            lithiumObj.put("condition_bms",condition_bms);
            lithiumObj.put("led_indication", "");
            lithiumObj.put("soc_status", binding.ltyVisualInsp.spinnerSOCStatus.getText().toString());
            lithiumObj.put("warning", warning);
            lithiumObj.put("input_voltage",binding.inputVoltage.getText().toString());
            lithiumObj.put("output_voltage",binding.outputVoltage.getText().toString());
            /*lithiumObj.put("input_voltage",binding.ltyChargerMet.inputVoltage.getText().toString());
            lithiumObj.put("output_voltage",binding.ltyChargerMet.outputVoltage.getText().toString());*/
            lithiumObj.put("cell_welding",cell_welding);
            lithiumObj.put("temp_sensor",temp_sensor);
            lithiumObj.put("voltage_sensor",voltage_sensor);

            lithiumDetailList.put(lithiumObj);
            productObj.put("lithiumDetailList", lithiumDetailList);


            productObj.put("partner_met_name", "");
            if(binding.lySoldUnsold.getVisibility()==VISIBLE){
                if(binding.soldUnsoldSpinnner.getVisibility()==VISIBLE){
                    productObj.put("sold_unsold",
                            binding.soldUnsoldSpinnner.getSelectedItem() != null
                                    ? binding.soldUnsoldSpinnner.getSelectedItem().toString().trim()
                                    : "");
                }else{
                    productObj.put("sold_unsold","");
                }
            }
            else{
                productObj.put("sold_unsold","");
            }

            productObj.put("product_used_in", "");
            productObj.put("non_recommended", "");
            if (electricFailureInHrsSpinner.getSelectedItem().toString().equals("Please Select")) {
                productObj.put("electric_fail_hrs", "");
            }
            else {
                productObj.put("electric_fail_hrs", electricFailureInHrsSpinner.getSelectedItem().toString());
            }

            String warrantyVoid = "";
            String warrantyReason = "";

            boolean isIN = complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN");

            boolean isVoidLayoutVisible =
                    binding.warrantyVoidLayout.getVisibility() == View.VISIBLE &&
                            binding.warrantyVoidSpinner.getVisibility() == View.VISIBLE;

            if (isIN && isVoidLayoutVisible) {

                if (warranty_void_Spinner.getSelectedItemPosition() == 0) {
                    Toast.makeText(this, "Please select Warranty Void", Toast.LENGTH_SHORT).show();
                    return;
                }

                warrantyVoid = (warranty_void_Spinner.getSelectedItemPosition() == 1) ? "Y" : "N";

                if ("Y".equals(warrantyVoid)) {

                    if (getWtyVoidReasonTVValid()) {
                        warrantyReason = binding.warrantyVoidReasonTV.getText().toString();

                    } else if (binding.warrantyVoidReasonSpinner.getSelectedItemPosition() == 0) {
                        Toast.makeText(this, "Please select Warranty Void Reason", Toast.LENGTH_SHORT).show();
                        return;

                    } else {
                        warrantyReason = binding.warrantyVoidReasonSpinner.getSelectedItem().toString();
                    }
                }

            } else {
                warrantyVoid = "";
                warrantyReason = "";
            }

            productObj.put("warranty_void", warrantyVoid);
            productObj.put("warranty_void_reason", warrantyReason);
            productObj.put("repair_status",
                    complaintMasterModel != null
                            ? complaintMasterModel.getStatus().toString()
                            : "");

            JSONArray jsonArray = new JSONArray();
            jsonArray.put(productObj);

            JSONObject jsonObject = new JSONObject();

            jsonObject.put("job_no", job1);
            jsonObject.put("fileName", "");
            jsonObject.put("encodedString", "");
            jsonObject.put("encodedString1", "");
            jsonObject.put("fileName1","");
            jsonObject.put("encodedString2","");
            jsonObject.put("fileName2","");
            jsonObject.put("encodedString3", encodedStrSerial);
            jsonObject.put("fileName3",complaintMasterModel.getSr_img_path().isEmpty()? serialFileName:complaintMasterModel.getSr_img_path());
            jsonObject.put("encodedString4","");
            jsonObject.put("fileName4","");
            jsonObject.put("fileName5","");
            jsonObject.put("encodedString5","");
            JSONArray compImgJsonArray = new JSONArray().put(jsonObject);

            postClosedImagesData(compImgJsonArray,jsonArray,"product");


            Log.e("JSON_REQUEST_PRODUCT", jsonArray.toString());
            Log.e("JSON_REQUEST_PRODUCT_image", compImgJsonArray.toString());


        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    private boolean validateRepairDetails(){

        if(viewModel.isPaymentBuild() && isPaymentIsValid(binding.warSt.getText().toString().equalsIgnoreCase("OUT"),"10".equalsIgnoreCase(repairStatusId))){
            viewModel.getPaymentStatus(complaintMasterModel.getJob_no());
        }

        if (repairStatusSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(LithiumEdit.this, "Please Select Repair Status", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (cancel_reason.getSelectedItemPosition() == 0 && repairStatusId.equals("12")) {
            showResponse("Please Select Cancel Reason");
            return false;
        }


        if(repairStatusId.equals("10")){
            if (binding.ltyCellWelding.getVisibility() == View.VISIBLE
                    && binding.spinnerCellWelding.getSelectedItemPosition() == 0){
                Toast.makeText(this, "Please Select Cell Welding", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.ltyTempSensor.getVisibility() == View.VISIBLE
                    && binding.spinnerTempSensor.getSelectedItemPosition() == 0){
                Toast.makeText(this, "Please Select Temperature Sensor", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (binding.ltyVoltageSensor.getVisibility() == View.VISIBLE
                    && binding.spinnerVoltageSensor.getSelectedItemPosition() == 0){
                Toast.makeText(this, "Please Select Cell Voltage Sensor", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        if (repairStatusId.equals("10") && complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y")) {
            for(Map.Entry<String,Integer> currMap:currtPartQtyMap.entrySet()){
                if(!viewModel.partCodeEngInventory.contains(currMap.getKey())){
                    showResponse("This partcode("+currMap.getKey()+") is not available in the inventory ");
                    return false;
                }
                else if(viewModel.partCache.containsKey(currMap.getKey())){
                    String partCode = currMap.getKey();
                    Integer currQty = currMap.getValue();
                    int reqQty = Integer.parseInt(viewModel.partCache.get(partCode));
                    if(currQty > reqQty){
                        String partName = partFromPartCode(partCode);
                        showResponse(partName,"Part Code "+partName+" Qty ="+currMap.getValue()+" and Expected="+viewModel.partCache.get(currMap.getKey()));
                        return false;
                    }
                }
            }
        }
        else if (repairStatusId.equals("10")){
            for(Map.Entry<String,Integer> currMap:currtPartQtyMap.entrySet()){
                if(!viewModel.partCodeEngInventory.contains(currMap.getKey())){
                    showResponse("This partcode("+currMap.getKey()+") is not available in the inventory ");
                    return false;
                }else if(requireQtryMap.containsKey(currMap.getKey())){
                    String partCode = currMap.getKey();
                    Integer currQty = currMap.getValue();
                    Integer reqQty = requireQtryMap.get(partCode);
                    if(currQty > reqQty /*|| currQty < reqQty*/){
                        String partName = partFromPartCode(partCode);
                        showResponse(partName,"Part Code Qty ="+currMap.getValue()+" and Expected="+requireQtryMap.get(currMap.getKey()));
                        return false;
                    }
                }
            }
        }

        if (repairStatusId.equals("3")) {
            for(Map.Entry<String,String> currMap:inventoryStockMap.entrySet()){
                String partCode = currMap.getKey();
                if(pnaQtryMap.containsKey(partCode)){
                    int currQty = Integer.parseInt(currMap.getValue());
                    int reqQty = pnaQtryMap.get(partCode);
                    if(reqQty<=currQty){
                        String partName = partNameFromPartCodePNA(partCode);
                        showResponse(partName,"Part code :"+partName+getResources().getString(R.string.INVT_AVAILABLE));
                        return false;
                    }
                }
            }
        }

        if(repairStatusId.equals("10") && binding.paylay.getVisibility()==VISIBLE){

            if(viewModel.isPaymentBuild() && paymentRadioBtns() && isTotalAmountNotEmptyAndNullAndZero() && binding.dopayment.getVisibility()==VISIBLE && !ispaymentStatusSuccessful) {
                Toast.makeText(this, "Do Payment First...", Toast.LENGTH_SHORT).show();
                return false;
            }
            else if(paymentRadioBtns()) {

                if(binding.transactionId.getVisibility()==VISIBLE && binding.transactionId.getText().toString().isEmpty()){
                    Toast.makeText(this, "Please Enter Transaction Id", Toast.LENGTH_SHORT).show();
                    return false;
                }
                if(binding.transactionId.getVisibility() ==VISIBLE && binding.transactionId.getText().length()<12) {
                    Toast.makeText(this, "Enter 12 or greater Transaction Id", Toast.LENGTH_SHORT).show();
                    return false;
                }
                if(binding.transactionImageLayout.getVisibility()==VISIBLE && binding.tansactionImageView.getDrawable()==null){
                    Toast.makeText(this, "Please select transaction Image", Toast.LENGTH_SHORT).show();
                    return false;
                }
            }
            else if((binding.radioCheque.getVisibility()==VISIBLE && binding.radioCheque.isChecked()) || (binding.radioNetBanking.getVisibility()==VISIBLE && binding.radioNetBanking.isChecked())) {
                if(binding.radioNetBanking.isChecked()){

                    if(binding.transactionId.getVisibility()==VISIBLE && binding.transactionId.getText().toString().isEmpty()){
                        Toast.makeText(this, "Please Enter Transaction Id", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    if(binding.transactionId.getVisibility() ==VISIBLE && binding.transactionId.getText().length()<12) {
                        Toast.makeText(this, "Enter 12 or greater Transaction Id", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    if(binding.transactionImageLayout.getVisibility()==VISIBLE && binding.tansactionImageView.getDrawable()==null){
                        Toast.makeText(this, "Please select transaction Image", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                }
                else{

                    boolean containsDigit = binding.transactionId.getText().toString().chars().allMatch(Character::isDigit);

                    if(binding.chequeNoEd.getVisibility()==VISIBLE && binding.chequeNoEd.getText().toString().isEmpty()){
                        Toast.makeText(this, "Please Enter Cheque Number", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    if(binding.chequeNoEd.getVisibility() ==VISIBLE && !containsDigit) {
                        Toast.makeText(this, "Enter digits only...", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    if(binding.chequeNoEd.getVisibility() ==VISIBLE && binding.chequeNoEd.getText().length()!=6) {
                        Toast.makeText(this, "Enter 6 digit Cheque No.", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    if(binding.bankNameEd.getVisibility()==VISIBLE && isOther(binding.bankNameSpinner.getSelectedItem().toString()) && binding.bankNameEd.getText().toString().isEmpty()){
                        Toast.makeText(this, "Please Enter Bank Name", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    if(binding.bankIFSCCode.getText().length()!=11){
                        Toast.makeText(this, "IFSC Code length should be 11 ", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    if(binding.bankbranchName.length()==0){
                        Toast.makeText(this, "Please Enter Branch Name", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    if(binding.chequeImageView.getVisibility()==VISIBLE && binding.chequeImageView.getDrawable()==null){
                        Toast.makeText(this, "Please select Cheque Image", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                }
            }
            if(binding.transactionRemark.getVisibility()==VISIBLE && binding.transactionRemark.getText().toString().isEmpty()){
                Toast.makeText(this, "Please select transaction Remark", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        if(repairStatusId.equals("10") && isTransactionValid()){

            if(transaction_id.getText().toString().isEmpty()) {
                showResponse("Please Enter Transaction Id");
                return false;
            }
            if(!viewModel.validateData(validateUpiTransactionId(binding.transactionId.getText().toString()))) {
                showResponse("Enter 12 or greater Transaction Id");
                return false;
            }
            if(binding.transactionImageLayout.getVisibility()==VISIBLE && binding.tansactionImageView.getDrawable()==null){
                showResponse("Transaction Image Mandatory");
                return false;
            }
        }
        /* if (repairStatusId.equals("3") && complaintMasterModel.getAllow_serial_change() && complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN")) {
            Toast.makeText(PendingEdit.this, "You can't request Complaint In Waranty and not serialized", Toast.LENGTH_SHORT).show();
            return false;
        }*/


        if (binding.billToLayout.getVisibility()==VISIBLE && binding.billToSpinner.getSelectedItemPosition()==0){
            Toast.makeText(this, "Please select Bill To", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (binding.gstSpinnerLayout.getVisibility()==VISIBLE && binding.gstSpinner.getSelectedItemPosition()==0){
            Toast.makeText(this, "Please select Partner wants GST Bill", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(binding.gstLayout.getVisibility()==VISIBLE && !billGstDetailsFlag){
            Toast.makeText(this, "Invalid GST No...", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(binding.ltyPartnerName.getVisibility()==VISIBLE && binding.spinnerPartnerName.getSelectedItemPosition()==0) {
            Toast.makeText(this, "Select Partner Name", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (binding.gstltyPartnerName.getVisibility() == VISIBLE && binding.gstSpinnerPartnerName.getText().toString().isEmpty()){
            showResponse("name is required.");
            return false;
        }

        if (binding.partnerPhnLayout.getVisibility()==VISIBLE && binding.partnerPhnText.getVisibility()==VISIBLE  && !billPhoneFlag){
            showResponse("Phone is required.");
            return false;
        }
        if (binding.partnerPhnLayout.getVisibility()==VISIBLE && binding.phnSetText.getVisibility()== VISIBLE && binding.phnSetText.getText().toString().isEmpty()){
            showResponse("Partner Phone is required.");
            return false;
        }

        if (binding.billgstAddressLty.getVisibility() == VISIBLE && binding.billgstAddressSpinner.getSelectedItemPosition()==0){
            showResponse("Address is required.");
            return false;
        }

        if (binding.partnerAddressLayout.getVisibility()==VISIBLE && binding.partnerAddressText.getText().toString().isEmpty()){
            showResponse("Partner address is required.");
            return false;
        }

        if (binding.partnerStateLayout.getVisibility()==VISIBLE && binding.partnerStateText.getText().toString().isEmpty()){
            showResponse("State is required.");
            return false;
        }

        if (binding.partnerCityLayout.getVisibility()==VISIBLE && binding.partnerCityText.getText().toString().isEmpty()){
            showResponse("City is required.");
            return false;
        }

        if (binding.partnerPinLayout.getVisibility()==VISIBLE && binding.partnerPinText.getText().toString().isEmpty()){
            showResponse("Pincode is required.");
            return false;
        }

        if (warr_st.getText().toString().isEmpty()) {
            showResponse("Warranty Status Couldn't be Blank");
            return false;
        }

        /*if ((editSCMcode.getText().length() == 0 || !editSCMcode.getText().toString().equals(complaintMasterModel.getScm())) &&
                (repairStatusId.equalsIgnoreCase("10")|| repairStatusId.equalsIgnoreCase("12") )) {
            showResponse("Please Enter Correct SCM Code");
            return false;
        }*/

        if((editSCMcode.getText().toString().isEmpty() || !editSCMcode.getText().toString().equals(complaintMasterModel.getScm())) &&
                repairStatusId.equalsIgnoreCase("10"))
        {
            showResponse("Please Enter Correct SCM Code");
            return false;
        }
        if (complainRemarks.getText().toString().isEmpty() && !repairStatusId.equals("12")) {
            showResponse("Please Enter Remark");
            return false;
        }

        if (!Validate.remarkValidation(complainRemarks.getText().toString()) && !repairStatusId.equals("12")) {
            showResponse(Validate.msg);
            return false;
        }

        if (jobLocation.getText().toString().trim().isEmpty()) {
            showResponse("Please Mark location");
            return false;
        }
        else if(isStartWithZNonValidate() && (repairStatusId.equalsIgnoreCase("81")||
                repairStatusId.equalsIgnoreCase("10"))) {
            NotifyUserUtils.showResponse(Constant.INVALIDE_DOP_CLOSE, LithiumEdit.this);
            return false;
        }if((complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN") &&
                (complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("")||
                        complaintMasterModel.getSr_appr_jobwise().equalsIgnoreCase("NO"))) &&
                (repairStatusId.equalsIgnoreCase("81")||
                        repairStatusId.equalsIgnoreCase("10"))) {

            if(repairStatusId.equalsIgnoreCase("81")){
                NotifyUserUtils.showResponse(Constant.INVALIDE_DOP_REPL, LithiumEdit.this);
            }
            else{
                NotifyUserUtils.showResponse(Constant.INVALIDE_DOP_CLOSE, LithiumEdit.this);
            }

            return false;
        }

        if( (complaintMasterModel.getWarranty_status().equalsIgnoreCase("Out") || (
                complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN") &&
                        warranty_void_Spinner.getSelectedItem().toString().equalsIgnoreCase("YES"))
        ) && repairStatusId.equalsIgnoreCase("81")) {

            NotifyUserUtils.showResponse(Constant.REPLACEMENT_INVALID, this);

            return false;
        }

        if(viewModel.isPaymentBuild() && isTotalAmountNotEmptyAndNullAndZero() && isPaymentIsValid(binding.warSt.getText().toString().equalsIgnoreCase("OUT"), repairStatusId.equalsIgnoreCase("10")) && !viewModel.getOnlinePaymentDone()){
            showPaymentGatewayBtn(true);
            showResponse("Make Payment",getResources().getString(R.string.transaction_missing_on_closer_msg));
            return false;
        }



        return true;
    }

    private void saveRepairProductApi(){

        JSONObject pendingObj = new JSONObject();

        try {

            pendingObj.put("battery_option", "");
            pendingObj.put("other_battery_option", "");
            pendingObj.put("job_no", job1);
            pendingObj.put("eid", sharedPrefs.getEngId());
            pendingObj.put("latitude", String.valueOf(lat));
            pendingObj.put("longitude", String.valueOf(lon));
            pendingObj.put("date_time", realTime.getText().toString());
            pendingObj.put("location_address", jobLocation.getText().toString());
            pendingObj.put("warranty_status", warr_st.getText().toString());
            pendingObj.put("app_version", VERSION_NAME);
            pendingObj.put("dop", dopTextView.getText().toString());
            pendingObj.put("serial_no", srNo.getText().toString());
            pendingObj.put("model_id", model_id);
            pendingObj.put("path_img", fileName1);
            pendingObj.put("path_img1", fileName2);
            pendingObj.put("path_img2", fileName3);
            pendingObj.put("fileName5", fileName6);
            pendingObj.put("path_img_sign", signFileName);
            pendingObj.put("c_type", "Repair");
            pendingObj.put("sold_unsold", binding.soldUnsoldSpinnner.getSelectedItem().toString());
            pendingObj.put("partner_name", "");
            pendingObj.put("partner_mobile", "");
            pendingObj.put("partner_location", "");
            pendingObj.put("repl_req_flag", "");
            pendingObj.put("manufacturing_date", manufacturing_date);
            pendingObj.put("primary_sale_date", primary_sale_date);
            pendingObj.put("physical_condition", "");
            pendingObj.put("secondary_sale_date", secondary_sale_date);
            pendingObj.put("tertiary_sale_date", tertiary_sale_date);
            pendingObj.put("calulation_source", calulation_source);
            pendingObj.put("product_used_in", "");
            pendingObj.put("non_recommended", "");
            pendingObj.put("close_reason", "");
            pendingObj.put("service_charge", "");
            pendingObj.put("pending_reason", "");
            pendingObj.put("quotation_no", complaintMasterModel.getQuot_no());
            pendingObj.put("origin", origin != null ? origin : "");

            pendingObj.put("ifsc_code", "");
            pendingObj.put("branch_name", "");
            pendingObj.put("bank_name", "");
            pendingObj.put("txn_date", "");
            pendingObj.put("cash_handle_charg", "");
            pendingObj.put("payment_path", "");
            pendingObj.put("fileName_payment", "");
            pendingObj.put("trn_no", "");
            pendingObj.put("other_trn_remark", "");
            pendingObj.put("payment_receive", "");
            pendingObj.put("cr_book_no", "");
            pendingObj.put("cr_no", "");
            pendingObj.put("input_voltage",binding.inputVoltage.getText().toString());
            pendingObj.put("output_voltage",binding.outputVoltage.getText().toString());

            String cell_welding = binding.spinnerCellWelding.getSelectedItemPosition() == 0?"":binding.spinnerCellWelding.getSelectedItem().toString();
            String temp_sensor = binding.spinnerTempSensor.getSelectedItemPosition() == 0?"":binding.spinnerTempSensor.getSelectedItem().toString();
            String voltage_sensor = binding.spinnerVoltageSensor.getSelectedItemPosition() == 0?"":binding.spinnerVoltageSensor.getSelectedItem().toString();

            pendingObj.put("cell_welding",cell_welding);
            pendingObj.put("temp_sensor",temp_sensor);
            pendingObj.put("voltage_sensor",voltage_sensor);

           /* if (repairStatusId.equalsIgnoreCase("10") && viewModel.isPaymentBuild() && isPaymentDoneCheck()) {

                //part will autofill and new and old serial as well do not check validation // @kajal10Mar2026

            }
            else if (repairStatusId.equalsIgnoreCase("10") && !complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y")) {

                for (int i = 0; i < child_layout_fault.getChildCount(); i++) {

                    View viewX = child_layout_fault.getChildAt(i);
                    ChildFaultRepairLayoutBinding childBinding = ChildFaultRepairLayoutBinding.bind(viewX);

                    if (!validatePartSerialsOnCloser(childBinding, i)) {
                        repairSaveBtnVisibility(true);
                        return ;
                    }

                    if (!faultyConsumeValidationBeforeSave(childBinding, i)) {
                        repairSaveBtnVisibility(true);
                        return ;
                    }

                }

            }
            else if (repairStatusId.equalsIgnoreCase("10") && complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y")) {
                for (int i = 0; i < binding.partQuotationParent.getChildCount(); i++) {

                    View view = binding.partQuotationParent.getChildAt(i);
                    PartQuotationViewBinding childBinding = PartQuotationViewBinding.bind(view);

                    if (!validatePartSerialsOnCloser(childBinding, i)) {
                        repairSaveBtnVisibility(true);
                        return ;
                    }
                    if (!faultyConsumeValidationBeforeSaveForQuotation(childBinding, i)) {
                        repairSaveBtnVisibility(true);
                        return ;
                    }

                }
            }*/


            if(!partConsaptionAllValidation(true)){
                repairSaveBtnVisibility(true);
                return ;
            }

            if ((binding.warSt.getText().toString().equalsIgnoreCase("OUT") || binding.paylay.getVisibility() == VISIBLE)
                    && repairStatusId.equalsIgnoreCase("10")) {


                pendingObj.put("cr_book_no", cr_book_no.getText().toString());
                pendingObj.put("cr_no", cr_no.getText().toString());

                pendingObj.put("payment_receive", binding.totalAmtText.getText());

                pendingObj.put("other_trn_remark", binding.transactionRemark.getText());

                if (binding.radioCash.isChecked()) {
                    pendingObj.put("cash_handle_charg", binding.chargesCashHand.getText());
                }

                if (paymentRadioBtns()) {

                    pendingObj.put("trn_no", binding.transactionId.getText().toString());


                    if (viewModel.isPaymentBuild()) {
                        pendingObj.put("txn_date", transactionDate);
                        pendingObj.put("payment_path", "");
                        pendingObj.put("fileName_payment", "");
                        pendingObj.put("encodedString_payment", "");
                    } else {
                        pendingObj.put("txn_date", binding.realTime.getText());
                        pendingObj.put("encodedString_payment", "");

                        pendingObj.put("fileName_payment", DataSingleton.getInstance().filePathMap.getOrDefault(CGName.TRANSACTION, ""));
                        pendingObj.put("payment_path", DataSingleton.getInstance().filePathMap.getOrDefault(CGName.TRANSACTION, ""));
                    }

                    pendingObj.put("bank_name", "");
                    pendingObj.put("ifsc_code", "");
                    pendingObj.put("branch_name", "");

                } else if (binding.radioCash.isChecked()) {

                    pendingObj.put("trn_no", "");
                    pendingObj.put("txn_date", binding.realTime.getText());

                    pendingObj.put("payment_path", "");
                    pendingObj.put("fileName_payment", "");
                    pendingObj.put("encodedString_payment", "");

                    pendingObj.put("bank_name", "");
                    pendingObj.put("ifsc_code", "");
                    pendingObj.put("branch_name", "");

                } else if (binding.radioNetBanking.isChecked()) {

                    pendingObj.put("trn_no", binding.transactionId.getText().toString());
                    pendingObj.put("txn_date", binding.realTime.getText());

                    pendingObj.put("encodedString_payment", "");

                    pendingObj.put("fileName_payment", DataSingleton.getInstance().filePathMap.getOrDefault(CGName.TRANSACTION, ""));
                    pendingObj.put("payment_path", DataSingleton.getInstance().filePathMap.getOrDefault(CGName.TRANSACTION, ""));

                    pendingObj.put("bank_name", "");
                    pendingObj.put("ifsc_code", "");
                    pendingObj.put("branch_name", "");

                } else if (binding.radioCheque.isChecked()) {

                    pendingObj.put("trn_no", binding.chequeNoEd.getText().toString());
                    pendingObj.put("txn_date", binding.realTime.getText());

                    pendingObj.put("encodedString_payment", "");
                    pendingObj.put("fileName_payment", CGUtils.Companion.getPath(CGName.CHEQUE, job1));
                    pendingObj.put("payment_path", CGUtils.Companion.getPath(CGName.CHEQUE, job1));

                    if (binding.bankNameSpinner != null && binding.bankNameSpinner.getVisibility() == VISIBLE && !isOther(binding.bankNameSpinner.getSelectedItem().toString())) {
                        pendingObj.put("bank_name", binding.bankNameSpinner.getSelectedItem());
                    } else if (binding.bankNameEd.getVisibility() == VISIBLE && isOther(binding.bankNameSpinner.getSelectedItem().toString())) {
                        pendingObj.put("bank_name", binding.bankNameEd.getText());
                    }

                    pendingObj.put("ifsc_code", binding.bankIFSCCode.getText());
                    pendingObj.put("branch_name", binding.bankbranchName.getText());
                } else {
                    pendingObj.put("trn_no", "");
                    pendingObj.put("txn_date", "");

                    pendingObj.put("payment_path", "");
                    pendingObj.put("fileName_payment", "");
                    pendingObj.put("encodedString_payment", "");

                    pendingObj.put("bank_name", "");
                    pendingObj.put("ifsc_code", "");
                    pendingObj.put("branch_name", "");
                }
            }
            String partnerid = "", partnerType = "";
            if (binding.ltyPartnerType.getVisibility() == VISIBLE) {
                if (binding.spinnerPartnerType.getVisibility() == VISIBLE && !partnerTypeList.isEmpty() && binding.spinnerPartnerType.getSelectedItemPosition() != 0) {
                    partnerid = partnerTypeList.get(binding.spinnerPartnerType.getSelectedItemPosition()).getSapId();
                    partnerType = partnerTypeList.get(binding.spinnerPartnerType.getSelectedItemPosition()).getType();
                    pendingObj.put("partnerId", partnerid);
                    pendingObj.put("partnerType", partnerType);
                }
                if (binding.spinnerPartnerTv.getVisibility() == VISIBLE && !paymentDonePartList.isEmpty()) {
                    pendingObj.put("partnerId", paymentDonePartList.get(0).getPartnerType());
                    pendingObj.put("partnerType", paymentDonePartList.get(0).getPartnerTypeName());
                } else {
                    pendingObj.put("partnerId", partnerid);
                    pendingObj.put("partnerType", partnerType);
                }
            } else {
                pendingObj.put("partnerId", partnerid);
                pendingObj.put("partnerType", partnerType);
            }
            if ((repairStatusList.get(repairStatusSpinner.getSelectedItemPosition()).getStatus_id()).equals("81")) {

                String enteredCode = editSCMcode.getText().toString().trim();

                if (!enteredCode.equals(scmCode)
                        && !enteredCode.equals(unHappyCode)
                        && !enteredCode.equals(scmCode2)
                        && !enteredCode.equals(scmCode3)) {

                    showResponse("Please Enter valid scm code.");
                    repairSaveBtnVisibility(true);
                    return ;
                }

                JSONArray faultArr = new JSONArray();

                for (int i = 0; i < child_layout_fault.getChildCount(); i++) {

                    View viewX = child_layout_fault.getChildAt(i);
                    LinearLayout ll_autocompleate = viewX.findViewById(R.id.ll_autocompleate);
                    Spinner probObserSpinner = viewX.findViewById(R.id.probObserSpinner);
                    Spinner solGivenSpinner = viewX.findViewById(R.id.solGivenSpinner);
                    LinearLayout solGivenSpinnerLty = viewX.findViewById(R.id.solutionGivenLty);

                    JSONObject replaceSaveJson = new JSONObject();

                    if (probObserSpinner.getSelectedItemPosition() == 0) {
                        Toast.makeText(LithiumEdit.this, "Please select Problem Observed", Toast.LENGTH_SHORT).show();
                        repairSaveBtnVisibility(true);
                        return ;
                    }

                    if (solGivenSpinnerLty.getVisibility() == VISIBLE && solGivenSpinner.getSelectedItemPosition() == 0) {
                        Toast.makeText(LithiumEdit.this, "Please select solution given", Toast.LENGTH_SHORT).show();
                        repairSaveBtnVisibility(true);
                        return ;
                    }

                    replaceSaveJson.put("voc_code", probObserSpinner.getSelectedItem());
                    replaceSaveJson.put("solution_code", solGivenSpinner.getSelectedItem());

                    faultArr.put(replaceSaveJson);
                }
                pendingObj.put("repair_status", "81");
                pendingObj.put("faultRepairList", faultArr);
                pendingObj.put("s_c_m", editSCMcode.getText().toString() == null ? "" : editSCMcode.getText().toString());

                JSONArray pnaList = new JSONArray();
                pendingObj.put("pnaList", pnaList);

                JSONArray ep = new JSONArray();
                pendingObj.put("epList", ep);

                JSONArray paymentArray = new JSONArray();
                pendingObj.put("paymentList", paymentArray);
            }
            else if (viewModel.isPaymentBuild() && (repairStatusList.get(repairStatusSpinner.getSelectedItemPosition()).getStatus_id()).equals("10") && isPaymentDoneCheck()){

                if(isAmountDiscrepancyFound()){
                    showResponse("Invoice amount discrepancy","Pls contact Admin to close the call");
                    repairSaveBtnVisibility(true);
                    return ;
                }

                if (binding.billToLayout.getVisibility()==VISIBLE && binding.billToSpinner.getSelectedItemPosition()!=0){
                    pendingObj.put("bill_to",binding.billToSpinner.getSelectedItem().toString());
                }else {
                    pendingObj.put("bill_to","");
                }

                if (binding.gstSpinnerLayout.getVisibility()==VISIBLE && binding.gstSpinner.getSelectedItemPosition()!=0){
                    pendingObj.put("bill_want_gst",binding.gstSpinner.getSelectedItem().toString());
                }else {
                    pendingObj.put("bill_want_gst","");

                }

                if (binding.gstLayout.getVisibility()==VISIBLE && billGstDetailsFlag){
                    pendingObj.put("bill_to_gst_no",binding.gstEdTo.getText().toString());
                }else {
                    pendingObj.put("bill_to_gst_no","");
                }

                String billPartnerName = "";
                String billToPartnerId = "";

                if (binding.gstltyPartnerName.getVisibility() == View.VISIBLE
                        && !binding.gstSpinnerPartnerName.getText().toString().trim().isEmpty()) {

                    billPartnerName = binding.gstSpinnerPartnerName.getText().toString().trim();
                }

                else if (binding.ltyPartnerName.getVisibility() == View.VISIBLE
                        && !billpartnerTypeList.isEmpty()
                        && binding.spinnerPartnerName.getSelectedItemPosition() != 0) {

                    billToPartnerId = billpartnerTypeList
                            .get(binding.spinnerPartnerName.getSelectedItemPosition())
                            .getSapId();

                    billPartnerName = billpartnerTypeList
                            .get(binding.spinnerPartnerName.getSelectedItemPosition())
                            .getName();
                }

                pendingObj.put("bill_partner_name", billPartnerName);
                pendingObj.put("bill_to_partner_id", billToPartnerId);

                String billPartnerPhone = "";

                if (binding.partnerPhnLayout.getVisibility() == View.VISIBLE) {

                    if (!binding.partnerPhnText.getText().toString().trim().isEmpty() && billPhoneFlag) {
                        billPartnerPhone = binding.partnerPhnText.getText().toString().trim();
                    } else if (!binding.phnSetText.getText().toString().trim().isEmpty()) {
                        billPartnerPhone = binding.phnSetText.getText().toString().trim();
                    }
                }

                pendingObj.put("bill_partner_phone", billPartnerPhone);



                String billPartnerAddress = "";

                if (binding.billgstAddressLty.getVisibility() == VISIBLE
                        && binding.billgstAddressSpinner.getSelectedItemPosition() != 0) {

                    GstDTO.AddressList address =
                            (GstDTO.AddressList) binding.billgstAddressSpinner.getSelectedItem();
                    billPartnerAddress = address.getAddress();

                } else if (binding.partnerAddressLayout.getVisibility() == VISIBLE
                        && !binding.partnerAddressText.getText().toString().trim().isEmpty()) {

                    billPartnerAddress = binding.partnerAddressText.getText().toString().trim();
                }

                pendingObj.put("bill_partner_address", billPartnerAddress);

                if (binding.partnerStateLayout.getVisibility()==VISIBLE && !binding.partnerStateText.getText().toString().isEmpty()){
                    pendingObj.put("bill_partner_state",binding.partnerStateText.getText().toString());
                }else {
                    pendingObj.put("bill_partner_state","");
                }

                if (binding.partnerCityLayout.getVisibility()==VISIBLE && !binding.partnerCityText.getText().toString().isEmpty()){
                    pendingObj.put("bill_partner_city",binding.partnerCityText.getText().toString());
                }else {
                    pendingObj.put("bill_partner_city","");
                }


                if (binding.partnerPinLayout.getVisibility()==VISIBLE && !binding.partnerPinText.getText().toString().isEmpty()){
                    pendingObj.put("bill_partner_pincode",binding.partnerPinText.getText().toString());
                }else {
                    pendingObj.put("bill_partner_pincode","");
                }

                if (encodedStr1.isEmpty() || encodedStr2.isEmpty()) {
                    Toast.makeText(LithiumEdit.this, "All Images Mandatory", Toast.LENGTH_SHORT).show();
                    repairSaveBtnVisibility(true);
                    return ;
                }
                String enteredCode = editSCMcode.getText().toString().trim();

                if (!enteredCode.equals(scmCode)
                        && !enteredCode.equals(unHappyCode)
                        && !enteredCode.equals(scmCode2)
                        && !enteredCode.equals(scmCode3)) {

                    showResponse("Please Enter valid scm code.");
                    repairSaveBtnVisibility(true);
                    return ;
                }
                pendingObj.put("repair_status", "10");

                if (binding.batteryLinLay.getVisibility() == VISIBLE && binding.batteryMakeTv.getVisibility() == GONE) {
                    pendingObj.put("battery_option", getSpinnerSelectedItem(battery_makeSpinner));
                } else if (binding.batteryMakeTv.getVisibility() == VISIBLE) {
                    pendingObj.put("battery_option", binding.batteryMakeTv.getText().toString());
                } else {
                    pendingObj.put("battery_option", "");
                }

                if (binding.closeReasonTV.getVisibility() == GONE) {
                    pendingObj.put("close_reason", closeReasonSpinner.getSelectedItem().toString());
                } else if (binding.closeReasonTV.getVisibility() == VISIBLE) {
                    pendingObj.put("close_reason", binding.closeReasonTV.getText().toString());
                } else {
                    pendingObj.put("close_reason", "");
                }
                if (binding.amcCollectedTv.getVisibility()==GONE) {
                    pendingObj.put("amc_collected", amcCollectedSpinner.getSelectedItem());
                }
                else if (binding.amcCollectedTv.getVisibility()==VISIBLE) {
                    pendingObj.put("amc_collected",binding.amcCollectedTv.getText().toString());
                }
                else {
                    pendingObj.put("amc_collected", "");
                }

                if (battery_otherLay.getVisibility() == VISIBLE) {
                    pendingObj.put("other_battery_option", editother_battery.getText().toString());
                }
                else {
                    pendingObj.put("other_battery_option", "");
                }

                totalPartObject = new JSONObject();
                double serviceCharge = stringToDouble(serviceChargeEdt.getText().toString());
                totalEpPartAmt = totalEpPartAmt + serviceCharge;

                pendingObj.put("s_c_m", editSCMcode.getText().toString());

                // pendingObj.put("service_charge",paymentDonePartList.get(0).serviceCharge);
                JSONArray saveSelectedPartListJson = getFaultConsumed();

                if (saveSelectedPartListJson == null) {
                    showResponse("Invalid Details Of Faulty", "If you have select parts, Data is not valid,try with another data \n\nContact to Admin");
                    repairSaveBtnVisibility(true);
                    return ;
                } else {
                    pendingObj.put("faultRepairList", saveSelectedPartListJson);
                }

                pendingObj.put("paymentList", getPaymentArray());
                pendingObj.put("service_charge", serviceChargeEdt.getText().toString());
                pendingObj.put("totalPartAmt", binding.totalAmtText.getText().toString());

                pendingObj.put("call_processing_charges", "");
                pendingObj.put("processing_partcode", "");
                pendingObj.put("requestForReson", "");
                pendingObj.put("pending_reason", "");
                pendingObj.put("cancel_reason", "");
                pendingObj.put("pnaList", new JSONArray());
                pendingObj.put("epList", new JSONArray());
            }
            else if ((repairStatusList.get(repairStatusSpinner.getSelectedItemPosition()).getStatus_id()).equals("10")
                    && complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y")) {

                if (dopTextView.getText().toString().isEmpty() || dopTextView.getText().length() == 0 || dopTextView.getText().toString().equals("0000-00-00")) {
                    dopTextView.setError("Can not be blank");
                    dopTextView.requestFocus();
                    repairSaveBtnVisibility(true);
                    return ;
                } else {
                    dopTextView.setError(null);
                }

                if (binding.billToLayout.getVisibility()==VISIBLE && binding.billToSpinner.getSelectedItemPosition()!=0){
                    pendingObj.put("bill_to",binding.billToSpinner.getSelectedItem().toString());
                }else {
                    pendingObj.put("bill_to","");
                }

                if (binding.gstSpinnerLayout.getVisibility()==VISIBLE && binding.gstSpinner.getSelectedItemPosition()!=0){
                    pendingObj.put("bill_want_gst",binding.gstSpinner.getSelectedItem().toString());
                }else {
                    pendingObj.put("bill_want_gst","");

                }

                if (binding.gstLayout.getVisibility()==VISIBLE && billGstDetailsFlag){
                    pendingObj.put("bill_to_gst_no",binding.gstEdTo.getText().toString());
                }else {
                    pendingObj.put("bill_to_gst_no","");
                }

                String billPartnerName = "";
                String billToPartnerId = "";

                if (binding.gstltyPartnerName.getVisibility() == View.VISIBLE
                        && !binding.gstSpinnerPartnerName.getText().toString().trim().isEmpty()) {

                    billPartnerName = binding.gstSpinnerPartnerName.getText().toString().trim();
                }

                else if (binding.ltyPartnerName.getVisibility() == View.VISIBLE
                        && !billpartnerTypeList.isEmpty()
                        && binding.spinnerPartnerName.getSelectedItemPosition() != 0) {

                    billToPartnerId = billpartnerTypeList
                            .get(binding.spinnerPartnerName.getSelectedItemPosition())
                            .getSapId();

                    billPartnerName = billpartnerTypeList
                            .get(binding.spinnerPartnerName.getSelectedItemPosition())
                            .getName();
                }

                pendingObj.put("bill_partner_name", billPartnerName);
                pendingObj.put("bill_to_partner_id", billToPartnerId);

                String billPartnerPhone = "";

                if (binding.partnerPhnLayout.getVisibility() == View.VISIBLE) {

                    if (!binding.partnerPhnText.getText().toString().trim().isEmpty() && billPhoneFlag) {
                        billPartnerPhone = binding.partnerPhnText.getText().toString().trim();
                    } else if (!binding.phnSetText.getText().toString().trim().isEmpty()) {
                        billPartnerPhone = binding.phnSetText.getText().toString().trim();
                    }
                }

                pendingObj.put("bill_partner_phone", billPartnerPhone);



                String billPartnerAddress = "";

                if (binding.billgstAddressLty.getVisibility() == VISIBLE
                        && binding.billgstAddressSpinner.getSelectedItemPosition() != 0) {

                    GstDTO.AddressList address =
                            (GstDTO.AddressList) binding.billgstAddressSpinner.getSelectedItem();
                    billPartnerAddress = address.getAddress();

                } else if (binding.partnerAddressLayout.getVisibility() == VISIBLE
                        && !binding.partnerAddressText.getText().toString().trim().isEmpty()) {

                    billPartnerAddress = binding.partnerAddressText.getText().toString().trim();
                }

                pendingObj.put("bill_partner_address", billPartnerAddress);

                if (binding.partnerStateLayout.getVisibility()==VISIBLE && !binding.partnerStateText.getText().toString().isEmpty()){
                    pendingObj.put("bill_partner_state",binding.partnerStateText.getText().toString());
                }else {
                    pendingObj.put("bill_partner_state","");
                }

                if (binding.partnerCityLayout.getVisibility()==VISIBLE && !binding.partnerCityText.getText().toString().isEmpty()){
                    pendingObj.put("bill_partner_city",binding.partnerCityText.getText().toString());
                }else {
                    pendingObj.put("bill_partner_city","");
                }


                if (binding.partnerPinLayout.getVisibility()==VISIBLE && !binding.partnerPinText.getText().toString().isEmpty()){
                    pendingObj.put("bill_partner_pincode",binding.partnerPinText.getText().toString());
                }else {
                    pendingObj.put("bill_partner_pincode","");
                }

                if (encodedStr1.isEmpty() || encodedStr2.isEmpty()) {
                    Toast.makeText(LithiumEdit.this, "All Images Mandatory", Toast.LENGTH_SHORT).show();
                    repairSaveBtnVisibility(true);
                    return ;
                }

                String enteredCode = editSCMcode.getText().toString().trim();

                if (!enteredCode.equals(scmCode)
                        && !enteredCode.equals(unHappyCode)
                        && !enteredCode.equals(scmCode2)
                        && !enteredCode.equals(scmCode3)) {

                    showResponse("Please Enter valid scm code.");
                    repairSaveBtnVisibility(true);
                    return ;
                }
                if (closeReasonSpinner.getSelectedItemPosition() == 0) {
                    Toast.makeText(LithiumEdit.this, "Please Select Close Reason", Toast.LENGTH_SHORT).show();
                    repairSaveBtnVisibility(true);
                    return ;
                }
                if (battery_makeSpinner.getSelectedItemPosition() == 0) {
                    Toast.makeText(LithiumEdit.this, "Please Select Battery Make Option", Toast.LENGTH_SHORT).show();
                    repairSaveBtnVisibility(true);
                    return ;
                }
                if (getSpinnerSelectedItem(battery_makeSpinner).equalsIgnoreCase("Others") && editother_battery.getText().toString().isEmpty()) {
                    Toast.makeText(LithiumEdit.this, "Please Enter Others Battery Name", Toast.LENGTH_SHORT).show();
                    repairSaveBtnVisibility(true);
                    return ;
                }
                if (checkPaymentRadioBtn.equalsIgnoreCase("")) {
                    Toast.makeText(LithiumEdit.this, "Select Payment mode", Toast.LENGTH_SHORT).show();
                    repairSaveBtnVisibility(true);
                    return ;
                }

                if (checkPaymentRadioBtn.equalsIgnoreCase(getString(R.string.ByCheque))) {
                    if (binding.chequeNoEd.getText().length() == 0) {
                        Toast.makeText(LithiumEdit.this, "Please Enter Cheque Transaction Remark", Toast.LENGTH_SHORT).show();
                        repairSaveBtnVisibility(true);
                        return ;
                    }
                }

                pendingObj.put("repair_status", "10");
                pendingObj.put("quotation_no", binding.quotatioNo.getText().toString());

                JSONArray saveSelectedPartListJson = getFaultConsumed();

                if (saveSelectedPartListJson == null) {
                    showResponse("Invalid Details Of Faulty", "If you have select parts, Data is not valid,try with another data \n\nContact to Admin");
                    repairSaveBtnVisibility(true);
                    return ;
                } else {
                    pendingObj.put("faultRepairList", saveSelectedPartListJson);
                }

                //  pendingObj.put("faultRepairList", getFaultConsumed());


                pendingObj.put("s_c_m", editSCMcode.getText().toString());

                String reason = closeReasonSpinner.getSelectedItem().toString();
                pendingObj.put("close_reason", reason == null ? "" : closeReasonSpinner.getSelectedItem().toString());


                pendingObj.put("pnaList", new JSONArray());
                pendingObj.put("epList", new JSONArray());

                pendingObj.put("requestForReson", "");
                pendingObj.put("pending_reason", "");
                pendingObj.put("cancel_reason", "");

                totalPartObject = new JSONObject();

                double serviceCharge = stringToDouble(serviceChargeEdt.getText().toString());/*Double.parseDouble(serviceChargeEdt.getText().toString());*/
                totalEpPartAmt = totalEpPartAmt + serviceCharge;

                if (checkPaymentRadioBtn.equalsIgnoreCase(getString(R.string.ByCASH)) || binding.radioCash.isChecked()) {
                    pendingObj.put("cash_handle_charg", binding.chargesCashHand.getText().toString());
                } else {
                    pendingObj.put("cash_handle_charg", "");
                }

                pendingObj.put("service_charge", serviceChargeEdt.getText().toString());

                pendingObj.put("call_processing_charges", "");

                pendingObj.put("processing_partcode", "");

                pendingObj.put("paymentList", getPaymentArray());

                pendingObj.put("battery_option", getSpinnerSelectedItem(battery_makeSpinner));

                if (battery_otherLay.getVisibility() == VISIBLE) {
                    pendingObj.put("other_battery_option", editother_battery.getText().toString());
                } else {
                    pendingObj.put("other_battery_option", "");
                }

                pendingObj.put("other_trn_remark", binding.transactionRemark.getText());

                if (child_layout_fault != null && child_layout_fault.getChildAt(0) != null) {
                    Spinner solGiven = child_layout_fault.getChildAt(0).findViewById(R.id.solGivenSpinner);
                    if (warr_st.getText().toString().startsWith("IN") && otherMake(getSpinnerSelectedItem(solGiven))) {
                        if (viewModel.isPaymentBuild() && isPaymentDoneCheck()) {
                            //  pendingObj.put("totalPartAmt", totalAmt);
                            pendingObj.put("totalPartAmt", "");
                            pendingObj.put("service_charge", "");
                        } else {
                            pendingObj.put("totalPartAmt", binding.totalAmtText.getText().toString());
                            pendingObj.put("service_charge", serviceChargeEdt.getText().toString());
                        }

                    }
                }

                if (warr_st.getText().toString().equalsIgnoreCase("OUT")) {
                    pendingObj.put("other_trn_remark", binding.transactionRemark.getText());

                    if (viewModel.isPaymentBuild() && isPaymentDoneCheck()) {
                        // pendingObj.put("totalPartAmt", totalAmt);
                        pendingObj.put("totalPartAmt", "");
                        pendingObj.put("service_charge", "");
                    } else {
                        pendingObj.put("totalPartAmt", binding.totalAmtText.getText().toString());
                        pendingObj.put("service_charge", serviceChargeEdt.getText().toString());
                    }

                    pendingObj.put("call_processing_charges", "");
                    pendingObj.put("processing_partcode", "");

                }

                if (binding.paylay.getVisibility() == VISIBLE) {
                    pendingObj.put("totalPartAmt", binding.totalAmtText.getText().toString());
                    pendingObj.put("service_charge", serviceChargeEdt.getText().toString());
                }
            }

            else if ((repairStatusList.get(repairStatusSpinner.getSelectedItemPosition()).getStatus_id()).equals("10")) {

                if (binding.billToLayout.getVisibility()==VISIBLE && binding.billToSpinner.getSelectedItemPosition()!=0){
                    pendingObj.put("bill_to",binding.billToSpinner.getSelectedItem().toString());
                }else {
                    pendingObj.put("bill_to","");
                }

                if (binding.gstSpinnerLayout.getVisibility()==VISIBLE && binding.gstSpinner.getSelectedItemPosition()!=0){
                    pendingObj.put("bill_want_gst",binding.gstSpinner.getSelectedItem().toString());
                }else {
                    pendingObj.put("bill_want_gst","");

                }

                if (binding.gstLayout.getVisibility()==VISIBLE && billGstDetailsFlag){
                    pendingObj.put("bill_to_gst_no",binding.gstEdTo.getText().toString());
                }else {
                    pendingObj.put("bill_to_gst_no","");
                }

                String billPartnerName = "";
                String billToPartnerId = "";

                if (binding.gstltyPartnerName.getVisibility() == View.VISIBLE
                        && !binding.gstSpinnerPartnerName.getText().toString().trim().isEmpty()) {

                    billPartnerName = binding.gstSpinnerPartnerName.getText().toString().trim();
                }

                else if (binding.ltyPartnerName.getVisibility() == View.VISIBLE
                        && !billpartnerTypeList.isEmpty()
                        && binding.spinnerPartnerName.getSelectedItemPosition() != 0) {

                    billToPartnerId = billpartnerTypeList
                            .get(binding.spinnerPartnerName.getSelectedItemPosition())
                            .getSapId();

                    billPartnerName = billpartnerTypeList
                            .get(binding.spinnerPartnerName.getSelectedItemPosition())
                            .getName();
                }

                pendingObj.put("bill_partner_name", billPartnerName);
                pendingObj.put("bill_to_partner_id", billToPartnerId);

                String billPartnerPhone = "";

                if (binding.partnerPhnLayout.getVisibility() == View.VISIBLE) {

                    if (!binding.partnerPhnText.getText().toString().trim().isEmpty() && billPhoneFlag) {
                        billPartnerPhone = binding.partnerPhnText.getText().toString().trim();
                    } else if (!binding.phnSetText.getText().toString().trim().isEmpty()) {
                        billPartnerPhone = binding.phnSetText.getText().toString().trim();
                    }
                }

                pendingObj.put("bill_partner_phone", billPartnerPhone);



                String billPartnerAddress = "";

                if (binding.billgstAddressLty.getVisibility() == VISIBLE
                        && binding.billgstAddressSpinner.getSelectedItemPosition() != 0) {

                    GstDTO.AddressList address =
                            (GstDTO.AddressList) binding.billgstAddressSpinner.getSelectedItem();
                    billPartnerAddress = address.getAddress();

                } else if (binding.partnerAddressLayout.getVisibility() == VISIBLE
                        && !binding.partnerAddressText.getText().toString().trim().isEmpty()) {

                    billPartnerAddress = binding.partnerAddressText.getText().toString().trim();
                }

                pendingObj.put("bill_partner_address", billPartnerAddress);

                if (binding.partnerStateLayout.getVisibility()==VISIBLE && !binding.partnerStateText.getText().toString().isEmpty()){
                    pendingObj.put("bill_partner_state",binding.partnerStateText.getText().toString());
                }else {
                    pendingObj.put("bill_partner_state","");
                }

                if (binding.partnerCityLayout.getVisibility()==VISIBLE && !binding.partnerCityText.getText().toString().isEmpty()){
                    pendingObj.put("bill_partner_city",binding.partnerCityText.getText().toString());
                }else {
                    pendingObj.put("bill_partner_city","");
                }


                if (binding.partnerPinLayout.getVisibility()==VISIBLE && !binding.partnerPinText.getText().toString().isEmpty()){
                    pendingObj.put("bill_partner_pincode",binding.partnerPinText.getText().toString());
                }else {
                    pendingObj.put("bill_partner_pincode","");
                }

                if (encodedStr1.isEmpty() || encodedStr2.isEmpty()) {
                    Toast.makeText(LithiumEdit.this, "All Images Mandatory", Toast.LENGTH_SHORT).show();
                    repairSaveBtnVisibility(true);
                    return ;
                }
                String enteredCode = editSCMcode.getText().toString().trim();

                if (!enteredCode.equals(scmCode)
                        && !enteredCode.equals(unHappyCode)
                        && !enteredCode.equals(scmCode2)
                        && !enteredCode.equals(scmCode3)) {

                    showResponse("Please Enter valid scm code.");
                    repairSaveBtnVisibility(true);
                    return ;
                }
                if (closeReasonSpinner.getSelectedItemPosition() == 0) {
                    Toast.makeText(LithiumEdit.this, "Please Select Close Reason", Toast.LENGTH_SHORT).show();
                    repairSaveBtnVisibility(true);
                    return ;
                }

                if (battery_makeSpinner.getSelectedItemPosition() == 0) {
                    Toast.makeText(LithiumEdit.this, "Please Select Battery Make Option", Toast.LENGTH_SHORT).show();
                    repairSaveBtnVisibility(true);
                    return ;
                }
                if (getSpinnerSelectedItem(battery_makeSpinner).equalsIgnoreCase("Others") && editother_battery.getText().toString().isEmpty()) {
                    Toast.makeText(LithiumEdit.this, "Please Enter Others Battery Name", Toast.LENGTH_SHORT).show();
                    repairSaveBtnVisibility(true);
                    return ;
                }
                if (warr_st.getText().toString().equalsIgnoreCase("OUT")) {

                    if (amcCollectedLay.getVisibility() == VISIBLE) {
                        if (amcCollectedSpinner.getSelectedItemId() == 0) {
                            Toast.makeText(LithiumEdit.this, "Select AMC Collected", Toast.LENGTH_SHORT).show();
                            repairSaveBtnVisibility(true);
                            return ;
                        }
                    }

                    if (checkPaymentRadioBtn.equalsIgnoreCase("")) {
                        Toast.makeText(LithiumEdit.this, "Select Payment mode", Toast.LENGTH_SHORT).show();
                        repairSaveBtnVisibility(true);
                        return ;
                    }

                    if (binding.radioCheque.isChecked() && binding.chequeNoEd.getText().toString().isEmpty()) {
                        Toast.makeText(LithiumEdit.this, "Please Enter Cheque Number", Toast.LENGTH_SHORT).show();
                        repairSaveBtnVisibility(true);
                        return ;
                    }

                }
                pendingObj.put("repair_status", "10");

                JSONArray saveSelectedPartListJson = getFaultConsumed();

                if(saveSelectedPartListJson==null){
                    showResponse("Invalid Details Of Faulty","If you have select parts, Data is not valid,try with another data \n\nContact to Admin");
                    repairSaveBtnVisibility(true);
                    return ;
                }else{
                    pendingObj.put("faultRepairList", saveSelectedPartListJson);
                }

                if (warr_st.getText().toString().equalsIgnoreCase("IN")) {
                    // pendingObj.put ("faulty_flag", "Y");
                    pendingObj.put("amc_collected", amcCollectedSpinner.getSelectedItem());
                } else {
                    pendingObj.put("amc_collected", amcCollectedSpinner.getSelectedItem());
                }

                if(binding.amcCollectedLay.getVisibility()==VISIBLE && binding.amcCollectedTv.getVisibility()==VISIBLE){
                    pendingObj.put("amc_collected", binding.amcCollectedTv.getText().toString());
                }if(binding.amcCollectedLay.getVisibility()==GONE){
                    pendingObj.put("amc_collected","");
                }else{
                    pendingObj.put("amc_collected", amcCollectedSpinner.getSelectedItem());
                }

                pendingObj.put("s_c_m", editSCMcode.getText().toString());
                String reason = closeReasonSpinner.getSelectedItem().toString();
                pendingObj.put("close_reason", reason == null ? "" : closeReasonSpinner.getSelectedItem().toString());
                JSONArray pnaList = new JSONArray();
                pendingObj.put("pnaList", pnaList);
                totalPartObject = new JSONObject();

                JSONArray ep = new JSONArray();
                pendingObj.put("epList", ep);

                double serviceCharge = stringToDouble(serviceChargeEdt.getText().toString());
                totalEpPartAmt = totalEpPartAmt + serviceCharge;
                pendingObj.put("requestForReson", "");
                pendingObj.put("pending_reason", "");
                pendingObj.put("cancel_reason", "");

                if (warr_st.getText().toString().equalsIgnoreCase("OUT") && warranty_void_Spinner.getSelectedItem().toString().equalsIgnoreCase("No")) {
                    if (!repeatcount.isEmpty() && !repeatcount.equals("") && !repeatcount.equals("null")) {
                        if (repeatcount.equals("0") && serviceChargeEdt.getText().toString().equals("0.00")) {
                            Toast.makeText(LithiumEdit.this, "Service Charge can't be 0", Toast.LENGTH_SHORT).show();
                            repairSaveBtnVisibility(true);
                            return ;
                        }
                    }
                }

                if(warr_st.getText().toString().equalsIgnoreCase("IN")) {
                    pendingObj.put("call_processing_charges", "");
                    pendingObj.put("processing_partcode", "");
                }

                pendingObj.put("paymentList", getPaymentArray());
                pendingObj.put("battery_option", getSpinnerSelectedItem(battery_makeSpinner));

                if (battery_otherLay.getVisibility() == VISIBLE) {
                    pendingObj.put("other_battery_option", editother_battery.getText().toString());
                }
                else {
                    pendingObj.put("other_battery_option", "");
                }

                if(child_layout_fault!=null && child_layout_fault.getChildAt(0)!=null){
                    Spinner solGiven = child_layout_fault.getChildAt(0).findViewById(R.id.solGivenSpinner);
                    if(warr_st.getText().toString().startsWith("IN") && otherMake(getSpinnerSelectedItem(solGiven))) {
                        if(viewModel.isPaymentBuild() && isPaymentDoneCheck()){
                            //  pendingObj.put("totalPartAmt", totalAmt);
                            pendingObj.put("totalPartAmt", "");
                            pendingObj.put("service_charge","");
                        }
                        else{
                            pendingObj.put("totalPartAmt", binding.totalAmtText.getText().toString());
                            pendingObj.put("service_charge",serviceChargeEdt.getText().toString());
                        }

                    }
                }

                if(warr_st.getText().toString().equalsIgnoreCase("OUT"))
                {
                    pendingObj.put("other_trn_remark",binding.transactionRemark.getText());

                    if(viewModel.isPaymentBuild() && isPaymentDoneCheck()){
                        // pendingObj.put("totalPartAmt", totalAmt);
                        pendingObj.put("totalPartAmt", "");
                        pendingObj.put("service_charge","");
                    }
                    else{
                        pendingObj.put("totalPartAmt", binding.totalAmtText.getText().toString());
                        pendingObj.put("service_charge",serviceChargeEdt.getText().toString());
                    }

                    pendingObj.put("call_processing_charges", "");
                    pendingObj.put("processing_partcode", "");

                }
                if (checkPaymentRadioBtn.equalsIgnoreCase(getString(R.string.ByCASH)) || binding.radioCash.isChecked()) {
                    pendingObj.put("cash_handle_charg", binding.chargesCashHand.getText().toString());
                }else{
                    pendingObj.put("cash_handle_charg","");
                }


                if(binding.serviceChargeLay.getVisibility() == GONE) {
                    pendingObj.put("service_charge", "");
                }
                else{
                    pendingObj.put("service_charge",serviceChargeEdt.getText().toString() );
                }

            }
            else if ((repairStatusList.get(repairStatusSpinner.getSelectedItemPosition()).getStatus_id()).equals("12")) {
                if (cancel_reason.getSelectedItem().toString().equalsIgnoreCase("Please Select")) {
                    showResponse("Cancel Reason is Mandatory");
                    repairSaveBtnVisibility(true);
                    return ;
                }
                pendingObj.put("repair_status", "12");
                JSONArray faultArr = new JSONArray();
                pendingObj.put("faultRepairList", faultArr);
                JSONArray pnaList = new JSONArray();
                pendingObj.put("pnaList", pnaList);
                totalPartObject = new JSONObject();
                totalPartObject.put("totalPartAmt", "");
                JSONArray ep = new JSONArray();
                pendingObj.put("epList", ep);
                pendingObj.put("serviceCharge", "");
                pendingObj.put("requestForReson", "");
                pendingObj.put("s_c_m", "0000");
                pendingObj.put("close_reason", "");
                pendingObj.put("pending_reason", "");
                pendingObj.put("cancel_reason",cancelList.get(cancel_reason.getSelectedItemPosition()).getId());

                pendingObj.put("paymentList", new JSONArray());
            }
            else if ((repairStatusList.get(repairStatusSpinner.getSelectedItemPosition()).getStatus_id()).equals("7")) {

                if (reason_sp.getSelectedItem().toString().equalsIgnoreCase("Please Select")) {
                    showResponse("Pending Reason is Mandatory");
                    repairSaveBtnVisibility(true);
                    return ;
                }

                if (complainRemarks.getText().toString().isEmpty()) {
                    Toast.makeText(LithiumEdit.this, "Enter Remark", Toast.LENGTH_SHORT).show();
                    repairSaveBtnVisibility(true);
                    return ;
                }


                JSONArray faultArr = new JSONArray();
                pendingObj.put("repair_status", "7");
                pendingObj.put("faultRepairList", faultArr);
                JSONArray pnaList = new JSONArray();
                pendingObj.put("pnaList", pnaList);
                totalPartObject = new JSONObject();
                totalPartObject.put("totalPartAmt", "");

                JSONArray ep = new JSONArray();
                pendingObj.put("epList", ep);
                pendingObj.put("serviceCharge", "");
                pendingObj.put("requestForReson", "");
                pendingObj.put("s_c_m", "0000");
                pendingObj.put("close_reason", "");
                pendingObj.put("cancel_reason", "");
                pendingObj.put("pending_reason", reason_sp.getSelectedItem().toString());
                JSONArray paymentArray = new JSONArray();
                pendingObj.put("paymentList", paymentArray);

            }
            else if ((repairStatusList.get(repairStatusSpinner.getSelectedItemPosition()).getStatus_id()).equals("3")) {
                JSONArray pnaList = new JSONArray();

                if (partSpinner_ep.getSelectedItemPosition() == 0) {
                    Toast.makeText(LithiumEdit.this, "Please select atleast one part", Toast.LENGTH_SHORT).show();
                    repairSaveBtnVisibility(true);
                    return ;
                }
                for (int i = 0; i < child_layout_pna.getChildCount(); i++) {

                    View viewX = child_layout_pna.getChildAt(i);

                    Spinner partNameSpinner = viewX.findViewById(R.id.partNameSpinner);
                    EditText price = viewX.findViewById(R.id.price);
                    TextView partCode = viewX.findViewById(R.id.partCode);
                    EditText qty = viewX.findViewById(R.id.qty);

                    jsonObjectPNA = new JSONObject();

                    if (partNameSpinner.getSelectedItemPosition() == 0) {
                        int j = i + 1;
                        Toast.makeText(LithiumEdit.this, "Please select Part " + j, Toast.LENGTH_SHORT).show();
                        repairSaveBtnVisibility(true);
                        return ;
                    }
                    else {

                        String partCodePna =  partCode.getText().toString();
                        String partPrice =  price.getText().toString();

                        if(partModelArrayList!=null && !partModelArrayList.isEmpty() && (partCodePna.isEmpty() || partPrice.isEmpty())){

                            PartModel pm =  partModelArrayList.get(partNameSpinner.getSelectedItemPosition());

                            if(partCodePna.isEmpty()){
                                partCodePna = pm.getPartcode();

                            }

                            if(partPrice.isEmpty()){
                                partPrice = pm.getSaleprice();

                            }

                        }

                        jsonObjectPNA.put("partcode", partCodePna);
                        jsonObjectPNA.put("price",partPrice);
                        jsonObjectPNA.put("qty", qty.getText().toString());

                    }
                    pnaList.put(jsonObjectPNA);

                }

                if (complainRemarks.getText().toString().isEmpty()) {
                    Toast.makeText(LithiumEdit.this, "Enter Remark", Toast.LENGTH_SHORT).show();
                    repairSaveBtnVisibility(true);
                    return ;
                }

                pendingObj.put("repair_status", "3");
                pendingObj.put("pnaList", pnaList);
                JSONArray faultArr = new JSONArray();
                pendingObj.put("faultRepairList", faultArr);
                totalPartObject = new JSONObject();
                totalPartObject.put("totalPartAmt", "");

                JSONArray ep = new JSONArray();

                pendingObj.put("epList", ep);
                pendingObj.put("serviceCharge", "");
                pendingObj.put("requestForReson", "");
                pendingObj.put("s_c_m", "0000");
                pendingObj.put("close_reason", "");
                pendingObj.put("pending_reason", "");
                pendingObj.put("cancel_reason", "");
                JSONArray paymentArray = new JSONArray();
                pendingObj.put("paymentList", paymentArray);
            }
            else if ((repairStatusList.get(repairStatusSpinner.getSelectedItemPosition()).getStatus_id()).equals("5")) {

                JSONArray epList = new JSONArray();

                if (partSpinner_ep.getSelectedItemPosition() == 0) {
                    Toast.makeText(LithiumEdit.this, "Please select atleast one part", Toast.LENGTH_SHORT).show();
                    repairSaveBtnVisibility(true);
                    return ;
                }

                for (int i = 0; i < child_layout_part.getChildCount(); i++) {
                    View viewX = child_layout_part.getChildAt(i);
                    Spinner partNameSpinner = viewX.findViewById(R.id.partNameSpinner);
                    EditText price = viewX.findViewById(R.id.price);
                    TextView partCode = viewX.findViewById(R.id.partCode);
                    EditText qty = viewX.findViewById(R.id.qty);
                    TextView taxtAmtTextView = viewX.findViewById(R.id.taxtAmtTextView);
                    TextView totalPartAmt = viewX.findViewById(R.id.totalPartAmt);
                    TextView alltotalPartAmt = viewX.findViewById(R.id.alltotalPartAmt);
                    totalEpPartAmt = stringToDouble(alltotalPartAmt.getText().toString());

                    jsonObjectEP = new JSONObject();

                    if (partNameSpinner.getSelectedItemPosition() == 0) {
                        int j = i + 1;
                        Toast.makeText(LithiumEdit.this, "Please select Part " + j, Toast.LENGTH_SHORT).show();
                        repairSaveBtnVisibility(true);
                        return ;
                    }
                    else {
                        jsonObjectEP.put("partcode", partCode.getText().toString());
                        jsonObjectEP.put("price", price.getText().toString());
                        jsonObjectEP.put("qty", qty.getText().toString());
                        jsonObjectEP.put("total", totalPartAmt.getText().toString());
                    }
                    epList.put(jsonObjectEP);
                }

                totalEpPartAmt = totalEpPartAmt + serviceChargee /*+ serviceTax*/;

                if (complainRemarks.getText().toString().isEmpty()) {
                    Toast.makeText(LithiumEdit.this, "Enter Remark", Toast.LENGTH_SHORT).show();
                    repairSaveBtnVisibility(true);
                    return ;
                }
                pendingObj.put("repair_status", "5");
                totalPartObject = new JSONObject();
                totalPartObject.put("totalPartAmt", totalEpPartAmt);

                pendingObj.put("epList", epList);
                pendingObj.put("serviceCharge", serviceChargee);
                pendingObj.put("totalPartAmt", totalEpPartAmt);

                JSONArray faultArr = new JSONArray();
                pendingObj.put("faultRepairList", faultArr);

                pendingObj.put("pnaList", new JSONArray());
                pendingObj.put("requestForReson", "");
                pendingObj.put("s_c_m", "0000");
                pendingObj.put("close_reason", "");
                pendingObj.put("pending_reason", "");
                pendingObj.put("cancel_reason", "");

                JSONArray paymentArray = new JSONArray();
                pendingObj.put("paymentList", paymentArray);

            }
            else if ((repairStatusList.get(repairStatusSpinner.getSelectedItemPosition()).getStatus_id()).equals("50")) {

                if (requestForSpinner.getSelectedItem().toString().equalsIgnoreCase("Please Select")) {
                    showResponse("Request For is Mandatory");
                    repairSaveBtnVisibility(true);
                    return ;
                }

                if (encodedStr1.isEmpty() || encodedStr3.isEmpty() || encodedStr2.isEmpty() || other_encodedStr.isEmpty()) {
                    Toast.makeText(LithiumEdit.this, "All Images Mandatory", Toast.LENGTH_SHORT).show();
                    repairSaveBtnVisibility(true);
                    return ;
                }
                if (complainRemarks.getText().toString().isEmpty()) {
                    Toast.makeText(LithiumEdit.this, "Enter Remark", Toast.LENGTH_SHORT).show();
                    repairSaveBtnVisibility(true);
                    return ;
                }
                /*Notepad(detals) -9(12Jan2026)*/
                if(!setWtyVoidStatusAndCheckValidation(pendingObj))  {
                    repairSaveBtnVisibility(true);
                    return ;
                }

                pendingObj.put("repair_status", "50");
                pendingObj.put("requestForReson", (mRequestForReasonList.get(requestForSpinner.getSelectedItemPosition()).getReason()));
                JSONArray faultArr = new JSONArray();
                pendingObj.put("faultRepairList", faultArr);
                pendingObj.put("pnaList", new JSONArray());
                totalPartObject = new JSONObject();
                totalPartObject.put("totalPartAmt", "");

                JSONArray ep = new JSONArray();
                pendingObj.put("epList", ep);
                pendingObj.put("serviceCharge", "");
                pendingObj.put("s_c_m", "0000");
                pendingObj.put("close_reason", "");
                pendingObj.put("pending_reason", "");
                pendingObj.put("cancel_reason", "");
                JSONArray paymentArray = new JSONArray();
                pendingObj.put("paymentList", paymentArray);
            }
            else if ((repairStatusList.get(repairStatusSpinner.getSelectedItemPosition()).getStatus_id()).equals("11")) {
                if (complainRemarks.getText().toString().isEmpty()) {
                    Toast.makeText(LithiumEdit.this, "Enter Remark", Toast.LENGTH_SHORT).show();
                    repairSaveBtnVisibility(true);
                    return ;
                }

                pendingObj.put("repair_status", "11");
                JSONArray faultArr = new JSONArray();
                pendingObj.put("faultRepairList", faultArr);

                pendingObj.put("pnaList", new JSONArray());
                totalPartObject = new JSONObject();
                totalPartObject.put("totalPartAmt", "");

                JSONArray ep = new JSONArray();
                pendingObj.put("epList", ep);
                pendingObj.put("serviceCharge", "");
                pendingObj.put("requestForReson", "");
                pendingObj.put("s_c_m", "0000");
                pendingObj.put("close_reason", "");
                pendingObj.put("pending_reason", "");
                pendingObj.put("cancel_reason", "");

                JSONArray paymentArray = new JSONArray();
                pendingObj.put("paymentList", paymentArray);
            }

            if(isTransactionVisiable()){

                pendingObj.put("payment_file_name",CGUtils.Companion.getPath(CGName.CHEQUE,job1));

            }
            else if(isChequeValid()){
                pendingObj.put("payment_file_name",CGUtils.Companion.getPath(CGName.CHEQUE,job1));
            }
            else{
                pendingObj.put("payment_file_name","");
            }
            JSONArray jsonArrayPayment =new JSONArray();

            if(repairStatusId.equalsIgnoreCase("10")){

                JSONObject jsonObjectPayment = new JSONObject();

                jsonObjectPayment.put("job_no", job1);

                if(isTransactionVisiable()){

                    jsonObjectPayment.put("fileName_payment", DataSingleton.getInstance().filePathMap.getOrDefault(CGName.TRANSACTION,""));
                    jsonObjectPayment.put("encodedString_payment", DataSingleton.getInstance().encodedMap.get(CGName.TRANSACTION));

                }else if(isChequeValid()){

                    jsonObjectPayment.put("fileName_payment", CGUtils.Companion.getPath(CGName.CHEQUE,job1));
                    jsonObjectPayment.put("encodedString_payment", DataSingleton.getInstance().encodedMap.get(CGName.CHEQUE));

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

                jsonArrayPayment.put(jsonObjectPayment);

            }

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("job_no", job1);
            jsonObject.put("fileName", fileName1);
            jsonObject.put("encodedString", encodedStr1);
            jsonObject.put("encodedString1", encodedStr2);
            jsonObject.put("fileName1",fileName2);
            jsonObject.put("encodedString2",encodedStr3);
            jsonObject.put("fileName2",fileName3);
            jsonObject.put("encodedString3", "");
            jsonObject.put("fileName3","");
            jsonObject.put("encodedString4",encodedStrSign);
            jsonObject.put("fileName4",signFileName);
            jsonObject.put("fileName5",fileName6);
            jsonObject.put("encodedString5",other_encodedStr);

            JSONArray jsonArray = new JSONArray();
            jsonArray.put(pendingObj);
            JSONArray compImgJsonArray = new JSONArray().put(jsonObject);

            postClosedImagesData(compImgJsonArray,jsonArray,"repair");

            Log.e("JSON_REQUEST_REPAIR", pendingObj.toString());

        }
        catch(JSONException e){
            repairSaveBtnVisibility(true);
            e.printStackTrace();
        }

    }

    private boolean faultyConsumeValidationBeforeSaveForQuotation(PartQuotationViewBinding quotationVBinding, int i) {

        if (quotationVBinding.probObserSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(LithiumEdit.this, "Select Problem Observer - "+partCode, Toast.LENGTH_SHORT).show();
            return false;
        }

        else if (quotationVBinding.customerFaultySpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(LithiumEdit.this, "Please enter customer faulty - "+partCode, Toast.LENGTH_SHORT).show();
            return false;
        }
        if(partQuotationList.get(i).getPart_searilized().equalsIgnoreCase("Y")) {

            if(quotationVBinding.newSerialEd.getText().toString().isEmpty()) {
                Toast.makeText(LithiumEdit.this, "Enter New Serial No.- "+partCode, Toast.LENGTH_SHORT).show();
                return false;
            }
            if (quotationVBinding.newSerialEd.getText().length() < 10) {
                Toast.makeText(LithiumEdit.this, "Invalid New Serial No. should be greater than 9", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (quotationVBinding.newSerialImgView.getDrawable()==null) {
                Toast.makeText(LithiumEdit.this, "upload new Serial No. Image- "+partCode, Toast.LENGTH_SHORT).show();
                return false;
            }

            if (quotationVBinding.oldSerialTxt.getText().toString().isEmpty()) {
                Toast.makeText(LithiumEdit.this, "Enter Old Serial No.- "+partCode, Toast.LENGTH_SHORT).show();
                return false;
            }
            if (quotationVBinding.oldSerialTxt.getText().length() < 10) {
                Toast.makeText(LithiumEdit.this, "Invalid Old Serial No. should be greater than 9", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (quotationVBinding.oldSerialNumberView.getDrawable()==null) {
                Toast.makeText(LithiumEdit.this, "upload old Serial No. Image - "+partCode, Toast.LENGTH_SHORT).show();
                return false;
            }


            if (!quotationVBinding.oldSerialTxt.getText().toString().isEmpty() && !quotationVBinding.newSerialEd.getText().toString().isEmpty()) {
                if (quotationVBinding.oldSerialTxt.getText().toString().equals(quotationVBinding.newSerialEd.getText().toString())) {
                    Toast.makeText(LithiumEdit.this, "Old & New Serial Number can't be same.- "+partCode, Toast.LENGTH_SHORT).show();
                    return false;
                }
            }

        }
        else{
            if (quotationVBinding.newSerialEd.getText().toString().isEmpty()) {
                Toast.makeText(LithiumEdit.this, "Enter New Serial No.- "+partCode, Toast.LENGTH_SHORT).show();
                return false;
            }
            if (quotationVBinding.newSerialEd.getText().length() < 10) {
                Toast.makeText(LithiumEdit.this, "Invalid New Serial No. should be greater than 9", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        return true;
    }

    void validTemp(Editable s){
        try {
            int value = Integer.parseInt(s.toString());
            if (!invalideTemp(s)) {
                binding.ltyChargerMet.tvLTemp.setError(null); // valid
            } else {
                binding.ltyChargerMet.tvLTemp.setError(getResources().getString(R.string.enter_number_between_30_and_60));
                binding.ltyChargerMet.tvLTemp.setText("");
            }
        } catch (NumberFormatException e) {
            if (!s.toString().isEmpty()) {
                binding.ltyChargerMet.tvLTemp.setError("Invalid number");
            }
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
    private boolean validatePartInventory() {
        if (repairStatusId.equals("10") && complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y")) {
            for(Map.Entry<String,Integer> currMap:currtPartQtyMap.entrySet()){
                if(!viewModel.partCodeEngInventory.contains(currMap.getKey())){
                    showResponse("This partcode("+currMap.getKey()+") is not available in the inventory ");
                    return false;
                }
                else if(viewModel.partCache.containsKey(currMap.getKey())){
                    String partCode = currMap.getKey();
                    Integer currQty = currMap.getValue();
                    int reqQty = Integer.parseInt(viewModel.partCache.get(partCode));
                    if(currQty > reqQty){
                        String partName = partFromPartCode(partCode);
                        showResponse(partName,"Part Code "+partName+" Qty ="+currMap.getValue()+" and Expected="+viewModel.partCache.get(currMap.getKey()));
                        return false;
                    }
                }
            }
        }
        else if (repairStatusId.equals("10")){
            for(Map.Entry<String,Integer> currMap:currtPartQtyMap.entrySet()){
                if(!viewModel.partCodeEngInventory.contains(currMap.getKey())){
                    showResponse("This partcode("+currMap.getKey()+") is not available in the inventory ");
                    return false;
                }else if(requireQtryMap.containsKey(currMap.getKey())){
                    String partCode = currMap.getKey();
                    Integer currQty = currMap.getValue();
                    Integer reqQty = requireQtryMap.get(partCode);
                    if(currQty > reqQty /*|| currQty < reqQty*/){
                        String partName = partFromPartCode(partCode);
                        showResponse(partName,"Part Code Qty ="+currMap.getValue()+" and Expected="+requireQtryMap.get(currMap.getKey()));
                        return false;
                    }
                }
            }
        }
        return true;
    }



    private JSONArray getFaultConsumed() {

        JSONArray faultyConsumeSaveArray = new JSONArray();
        String trioSerialPartCode ="";

        try{

            int count = 0, count1 = 0;

            if(viewModel.isPaymentBuild() && (repairStatusList.get(repairStatusSpinner.getSelectedItemPosition()).getStatus_id()).equals("10") && isPaymentDoneCheck()){

                if(paymentDonePartList.isEmpty() || binding.paymentDoneContainer.getChildCount()==0){

                    JSONObject  currFaultyJson = new JSONObject();

                    currFaultyJson.put("part_filename", "");
                    currFaultyJson.put("type", "");
                    currFaultyJson.put("new_serial", "");
                    currFaultyJson.put("part_filename", "");
                    currFaultyJson.put("old_serial_fileName","");
                    currFaultyJson.put("old_serial","");
                    if(viewModel.isWMSBuild()){currFaultyJson.put("old_part","");}
                    currFaultyJson.put("old_type","");
                    currFaultyJson.put("qty","1");
                    currFaultyJson.put("part_code", "");
                    currFaultyJson.put("part_price", "");
                    currFaultyJson.put("pcb_repairable", "");
                    currFaultyJson.put("voc_code","");
                    currFaultyJson.put("solution_code","");
                    currFaultyJson.put("location_on_pcb","");
                    currFaultyJson.put("part_code","");
                    currFaultyJson.put("customer_faulty","");
                    currFaultyJson.put("receving_cus_faulty","");
                    currFaultyJson.put("scan_flag","");
                    faultyConsumeSaveArray.put(currFaultyJson);
                }
                else{

                    for (int i = 0; i < binding.paymentDoneContainer.getChildCount(); i++) {


                        JSONObject  currFaultyPayJson = new JSONObject();

                        PaymentItem model = paymentDonePartList.get(i);

                        //  String oldSerialOnSaveOfQuotation = quotationVBinding.oldSerialTxt.getText().toString();
                        // trioSerialPartCode = viewModel.oldSerialTrioPartCodeMap.getOrDefault(oldSerialOnSaveOfQuotation,"");

                        currFaultyPayJson.put("part_filename", "");
                        currFaultyPayJson.put("type", "");
                        currFaultyPayJson.put("new_serial", model.getNewSerial());
                        currFaultyPayJson.put("part_filename", "");
                        currFaultyPayJson.put("old_serial_fileName","");
                        currFaultyPayJson.put("old_serial",model.getOldSerial());
                        if(viewModel.isWMSBuild()){ currFaultyPayJson.put("old_part","");}
                        currFaultyPayJson.put("old_type","");
                        currFaultyPayJson.put("qty","1");
                        currFaultyPayJson.put("part_code", model.getPartCode());
                        currFaultyPayJson.put("part_price", model.getPartPrice());
                        currFaultyPayJson.put("pcb_repairable", model.getPcbRepairable());
                        currFaultyPayJson.put("voc_code",model.getVocCode());
                        currFaultyPayJson.put("solution_code",model.getSolutionCode());
                        currFaultyPayJson.put("location_on_pcb",model.getLocationOnPcb());
                        currFaultyPayJson.put("customer_faulty",model.getCustomerFaulty());
                        currFaultyPayJson.put("receving_cus_faulty",model.getRecevingCusFaulty());
                        currFaultyPayJson.put("faulty_flag", model.getFaultyFlag());
                        currFaultyPayJson.put("scan_flag", model.getScan_flag());

                        faultyConsumeSaveArray.put(currFaultyPayJson);
                    }

                }

            }
            else if(repairStatusId.equalsIgnoreCase("10") && complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y")){

                for (int i = 0; i < binding.partQuotationParent.getChildCount(); i++) {

                    JSONObject  currFaultyQuoJson = new JSONObject();

                    View view = binding.partQuotationParent.getChildAt(i);
                    PartQuotationViewBinding quotationVBinding = PartQuotationViewBinding.bind(view);

                    String oldSerialOnSaveOfQuotation = quotationVBinding.oldSerialTxt.getText().toString();
                    if(viewModel.oldSerialTrioPartCodeMap!=null) {
                        trioSerialPartCode = viewModel.oldSerialTrioPartCodeMap.getOrDefault(oldSerialOnSaveOfQuotation, "");
                    }

                    currFaultyQuoJson.put("voc_code",quotationVBinding.probObserSpinner.getSelectedItem());
                    currFaultyQuoJson.put("solution_code", "T1418");


                    Double partAMount = Double.parseDouble(quotationVBinding.partPrice.getText().toString()) * 1;

                    currFaultyQuoJson.put("part_code", partQuotationList.get(i).getPartcode());
                    currFaultyQuoJson.put("part_price", partAMount);
                    currFaultyQuoJson.put("qty", "1");

                    totalEpPartAmt = totalEpPartAmt + Double.parseDouble(quotationVBinding.partPrice.getText().toString());

                    currFaultyQuoJson.put("location_on_pcb", "");
                    currFaultyQuoJson.put("pcb_repairable", "");
                    currFaultyQuoJson.put("part_filename", "");
                    currFaultyQuoJson.put("type", "");
                    currFaultyQuoJson.put("new_serial", quotationVBinding.newSerialEd.getText().toString());
                    currFaultyQuoJson.put("old_serial",oldSerialOnSaveOfQuotation);

                    currFaultyQuoJson.put("scan_flag", dummySerialMap.getOrDefault(oldSerialOnSaveOfQuotation, "N"));

                    if(viewModel.isWMSBuild()){   currFaultyQuoJson.put("old_part",trioSerialPartCode);}
                    currFaultyQuoJson.put("old_type", "");
                    currFaultyQuoJson.put("old_serial_fileName", "");
                    currFaultyQuoJson.put("customer_faulty", quotationVBinding.customerFaultySpinner.getSelectedItem());
//                    if(quotationVBinding.receiveCusFaultySpinner.getSelectedItem()!=null){
//                        currFaultyQuoJson.put("receving_cus_faulty", quotationVBinding.receiveCusFaultySpinner.getSelectedItem());
//                    }else{
//                        currFaultyQuoJson.put("receving_cus_faulty","");
//                    }
                    if (quotationVBinding.customerFaultySpinner.getSelectedItemPosition() == 1) {

                        currFaultyQuoJson.put("receving_cus_faulty", partQuotationList.get(i).getPartcode());

                    } else if (quotationVBinding.customerFaultySpinner.getSelectedItemPosition() == 2) {

                        if (quotationVBinding.receiveCusFaultySpinner.getSelectedItem() != null) {

                            ReceiveCustomerFaultyModel selected =
                                    (ReceiveCustomerFaultyModel)
                                            quotationVBinding.receiveCusFaultySpinner.getSelectedItem();

                            currFaultyQuoJson.put("receving_cus_faulty", selected.getPartCode());

                        } else {
                            currFaultyQuoJson.put("receving_cus_faulty", "");
                        }

                    } else {
                        currFaultyQuoJson.put("receving_cus_faulty", "");
                    }

                    if ("Normal".equalsIgnoreCase(partQuotationList.get(i).getPart_status())){
                        currFaultyQuoJson.put("faulty_flag", "Y");
                        currFaultyQuoJson.put("pcb_repairable", "Yes");
                    }
                    else if ("Faulty Not Return".equalsIgnoreCase(partQuotationList.get(i).getPart_status())){
                        currFaultyQuoJson.put("faulty_flag", "N");
                        currFaultyQuoJson.put("pcb_repairable", "");
                    }

                    else if ("PCB Not Repairable".equalsIgnoreCase(partQuotationList.get(i).getPart_status())){
                        currFaultyQuoJson.put("pcb_repairable", "No");
                        currFaultyQuoJson.put("faulty_flag", "Y");
                    }else {
                        currFaultyQuoJson.put("pcb_repairable", "");
                        currFaultyQuoJson.put("faulty_flag", "");
                    }


                    faultyConsumeSaveArray.put(currFaultyQuoJson);

                }

                if(binding.partQuotationParent.getChildCount() == 0) {

                    JSONObject  currFaultyQuo2Json = new JSONObject();

                    currFaultyQuo2Json.put("part_code", "");
                    currFaultyQuo2Json.put("voc_code", "");
                    currFaultyQuo2Json.put("solution_code", "");
                    currFaultyQuo2Json.put("part_price", "");
                    currFaultyQuo2Json.put("qty", "");
                    currFaultyQuo2Json.put("location_on_pcb", "");
                    currFaultyQuo2Json.put("pcb_repairable", "");
                    currFaultyQuo2Json.put("part_filename", "");
                    currFaultyQuo2Json.put("type", "");
                    currFaultyQuo2Json.put("new_serial", "");
                    currFaultyQuo2Json.put("old_serial","");
                    if(viewModel.isWMSBuild()){currFaultyQuo2Json.put("old_part","");}
                    currFaultyQuo2Json.put("old_type", "");
                    currFaultyQuo2Json.put("old_serial_fileName", "");
                    currFaultyQuo2Json.put("customer_faulty", "");
                    currFaultyQuo2Json.put("receving_cus_faulty", "");
                    currFaultyQuo2Json.put("faulty_flag", "");
                    currFaultyQuo2Json.put("scan_flag", "");

                    faultyConsumeSaveArray.put(currFaultyQuo2Json);
                }

            }
            else{

                for (int i = 0; i < child_layout_fault.getChildCount(); i++) {

                    JSONObject  currFaultyCompJson = new JSONObject();


                    View viewX = child_layout_fault.getChildAt(i);
                    ChildFaultRepairLayoutBinding childBinding = ChildFaultRepairLayoutBinding.bind(viewX);

                    String oldSerialOnSaveOfQuotation =  childBinding.oldSerialTxt.getText().toString();
                    if(viewModel.oldSerialTrioPartCodeMap!=null){
                        trioSerialPartCode = viewModel.oldSerialTrioPartCodeMap.getOrDefault(oldSerialOnSaveOfQuotation,"");
                    }


                    currFaultyCompJson.put("voc_code", childBinding.vocCode.getText().toString());
                    currFaultyCompJson.put("solution_code", childBinding.solCode.getText().toString());
                    currFaultyCompJson.put("location_on_pcb", locOnPcbTxt.getText().toString());

                    if (childBinding.partSpinner.getSelectedItemPosition() > 0) {
                        currFaultyCompJson.put("part_code", childBinding.partCode.getText().toString());

                        Double partAMount = Double.parseDouble(childBinding.priceEditText.getText().toString()) * Integer.parseInt(childBinding.quantityEditText.getText().toString());
                        currFaultyCompJson.put("part_price", partAMount);

                        if (childBinding.pcbRepairableLay.getVisibility() == VISIBLE) {
                            currFaultyCompJson.put("pcb_repairable", childBinding.pcbRepairableVal.getText().toString());
                        } else {
                            currFaultyCompJson.put("pcb_repairable", "");
                        }

                        totalEpPartAmt = Double.parseDouble(childBinding.priceEditText.getText().toString());

                        if (childBinding.newSerialTxt.getText().toString().isEmpty()) {
                            if (childBinding.llAutocompleate.getVisibility() == VISIBLE) {
                                currFaultyCompJson.put("new_serial", partcodename_fault.getText().toString());
                            } else {
                                currFaultyCompJson.put("part_filename", "");
                                currFaultyCompJson.put("type", "");
                                currFaultyCompJson.put("new_serial", "");
                            }

                        }
                        else {

                            currFaultyCompJson.put("part_filename", partConsumeImage.getJSONObject(count).getString("part_fileName"));
                            currFaultyCompJson.put("type", partConsumeImage.getJSONObject(count).getString("type"));
                            currFaultyCompJson.put("new_serial", childBinding.newSerialTxt.getText().toString());
                            count++;
                        }

                        currFaultyCompJson.put("old_serial", oldSerialOnSaveOfQuotation);


                        currFaultyCompJson.put("scan_flag", dummySerialMap.getOrDefault(oldSerialOnSaveOfQuotation, "N"));

                        if(viewModel.isWMSBuild()){ currFaultyCompJson.put("old_part", trioSerialPartCode);}

                        if (childBinding.oldSerialLinLay.getVisibility() == VISIBLE && oldSerailImage.length() != 0) {
                            try {
                                currFaultyCompJson.put("old_serial_fileName", oldSerailImage.getJSONObject(count1).getString("old_serial_fileName"));

                                currFaultyCompJson.put("old_type", oldSerailImage.getJSONObject(count1).getString("type"));
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else {
                            currFaultyCompJson.put("old_serial_fileName", "");
                            currFaultyCompJson.put("old_type", "");
                        }
                        if (childBinding.oldSerialLinLay.getVisibility() == VISIBLE) {
                            count1++;
                        }
                        currFaultyCompJson.put("qty", childBinding.quantityEditText.getText().toString());
                    }
                    else {
                        currFaultyCompJson.put("part_code", "");
                        currFaultyCompJson.put("part_price", "");
                        currFaultyCompJson.put("pcb_repairable", "");
                        currFaultyCompJson.put("part_filename", "");
                        currFaultyCompJson.put("type", "");
                        currFaultyCompJson.put("new_serial", "");
                        currFaultyCompJson.put("old_serial", "");
                        if(viewModel.isWMSBuild()){currFaultyCompJson.put("old_part", "");}

                        currFaultyCompJson.put("old_type", "");
                        currFaultyCompJson.put("old_serial_fileName", "");
                        currFaultyCompJson.put("qty", "");
                        currFaultyCompJson.put("scan_flag", "");

                    }


                    if (childBinding.qtyLinLay.getVisibility() == VISIBLE) {
                        currFaultyCompJson.put("customer_faulty", childBinding.customerFaultySpinner.getSelectedItem().toString());
                        if (childBinding.customerFaultySpinner.getSelectedItemPosition() == 1) {
                            currFaultyCompJson.put("receving_cus_faulty", childBinding.partCode.getText().toString());
                        } else {
                            currFaultyCompJson.put("receving_cus_faulty", childBinding.partCode1.getText().toString());
                        }
                    }
                    else {
                        currFaultyCompJson.put("customer_faulty", "");
                        currFaultyCompJson.put("receving_cus_faulty", "");
                    }


                    if ((childBinding.faultyPartReturnLayout.getVisibility() == VISIBLE) && childBinding.faultyPartReturnSpinner.getSelectedItemPosition() == 0 || childBinding.faultyPartReturnSpinner.getSelectedItemPosition() == 1) {
                        currFaultyCompJson.put("faulty_flag", "Y");
                    }
                    else if (childBinding.faultyPartReturnLayout.getVisibility() == VISIBLE && childBinding.faultyPartReturnSpinner.getSelectedItemPosition() == 2) {
                        currFaultyCompJson.put("faulty_flag", "N");
                    }
                    else {
                        currFaultyCompJson.put("faulty_flag", "Y");
                    }


                    faultyConsumeSaveArray.put(currFaultyCompJson);

                }

            }

            return faultyConsumeSaveArray;
        }
        catch (Exception e) {

            FirebaseCrashlytics fs = FirebaseCrashlytics.getInstance();
            fs.log("FaultConsume Json Failed");
            fs.recordException(e);

            Toast.makeText(this, "faulty Details not Found Exception:"+e.getMessage(), Toast.LENGTH_SHORT).show();

            return null;
        }
    }

    private boolean faultyConsumeValidationBeforeSave(ChildFaultRepairLayoutBinding childBinding, int i) {

        if (solList.get(childBinding.solGivenSpinner.getSelectedItemPosition()).getPart_replace().equalsIgnoreCase("Y") && childBinding.partSpinner.getSelectedItemPosition() == 0) {
            int j = i + 1;
            Toast.makeText(LithiumEdit.this, "Please select Part", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (childBinding.probObserSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(LithiumEdit.this, "Please select Problem Observed", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (childBinding.solutionGivenLty.getVisibility()==VISIBLE && childBinding.solGivenSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(LithiumEdit.this, "Please select solution given", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (childBinding.qtyLinLay.getVisibility() == VISIBLE) {
            if (childBinding.quantityEditText.getText().toString().isEmpty() || childBinding.quantityEditText.getText().toString().equals("0")) {
                Toast.makeText(LithiumEdit.this, "Please enter minimum 1 qty", Toast.LENGTH_SHORT).show();
                return false;
            }
            else if (childBinding.customerFaultySpinner!=null && childBinding.customerFaultySpinner.getSelectedItemPosition() == 0) {
                Toast.makeText(LithiumEdit.this, "Please enter customer faulty", Toast.LENGTH_SHORT).show();
                return false;
            } else if (childBinding.customerFaultySpinner.getSelectedItemPosition() == 2) {
                if (childBinding.customerFaultySpinner!=null && childBinding.customerFaultySpinner.getSelectedItemPosition() == 0) {
                    Toast.makeText(LithiumEdit.this, "Please select receving customer faulty", Toast.LENGTH_SHORT).show();
                    return false;
                }
            }
        }


        if (childBinding.faultyPartReturnLayout.getVisibility() == VISIBLE  && childBinding.faultyPartReturnSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(LithiumEdit.this, "Please select faulty return", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (childBinding.pcbRepairableLay.getVisibility() == VISIBLE) {
            if (childBinding.pcbRepairSpinner.getSelectedItemId() == 0) {
                Toast.makeText(LithiumEdit.this, "Please select faulty  Part Repairable", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        if (stockList1.get(childBinding.partSpinner.getSelectedItemPosition()).getPartSerial().equalsIgnoreCase("Y")) {
            if (childBinding.oldSerialTxt.getText().length() < 10) {
                Toast.makeText(LithiumEdit.this, "Please Enter valid Old Serial No.", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (childBinding.newSerialTxt.getText().length() < 10) {
                Toast.makeText(LithiumEdit.this, "Please Enter valid New Serial No.", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (!childBinding.oldSerialTxt.getText().toString().isEmpty() && !childBinding.newSerialTxt.getText().toString().isEmpty()) {
                if (childBinding.oldSerialTxt.getText().toString().equals(childBinding.newSerialTxt.getText().toString())) {
                    Toast.makeText(LithiumEdit.this, "Old & New Serial Number can't be same.", Toast.LENGTH_SHORT).show();
                    return false;
                }
            }
            if (childBinding.llAutocompleate.getVisibility() == VISIBLE) {
                if (childBinding.partcodenameFault.getText().toString().isEmpty()) {
                    Toast.makeText(LithiumEdit.this, "Please enter part code serial no", Toast.LENGTH_SHORT).show();
                    return false ;
                }
            }
        }


        if (locationOnPCBLin.getVisibility() == VISIBLE) {
            if (locOnPcbTxt.getText().toString().isEmpty()) {
                Toast.makeText(LithiumEdit.this, "Please enter Location On PCB", Toast.LENGTH_SHORT).show();
                return false;
            }
        }


        return true;
    }

    private boolean isPaymentIsValid(boolean isWtyOut, boolean repairStatusClosed) {
        return isWtyOut && repairStatusClosed && paymentRadioBtns() ;
    }

    private boolean isTransactionIdVisibleAndNotEmpty() {
        return binding.transactionId.getVisibility() == VISIBLE && !binding.transactionId.getText().toString().isEmpty();
    }

    private boolean setWtyVoidStatusAndCheckValidation(JSONObject pendingObj) {
        try {

            if(getWtyVoidSpValid()) {
                Toast.makeText(LithiumEdit.this, "Please Select Warranty Void", Toast.LENGTH_SHORT).show();
                return false;
            }
            else {
                pendingObj.put("warranty_void", warranty_void_Spinner.getSelectedItemPosition() == 1 ? "Y" : "N");
            }

            if (getWtyVoidReasonValid()) {
                Toast.makeText(LithiumEdit.this, "Please Select Warranty Void Reason", Toast.LENGTH_SHORT).show();
                return false;
            }
            else{
                if(getWtyVoidReasonTVValid()){
                    pendingObj.put("warranty_void_reason", binding.warrantyVoidReasonTV.getText().toString());
                }
                else{
                    pendingObj.put("warranty_void_reason", warranty_void_reason_Spinner.getSelectedItemPosition() == 0 ? "" : warranty_void_reason_Spinner.getSelectedItem().toString());
                }
            }

            return true;
        }
        catch (Exception e) {
            Toast.makeText(this, "Please check wty void and reason values, catch exception..", Toast.LENGTH_SHORT).show();
            return false;
        }

    }

    private boolean setWtyVoidStatusAndCheckValidation2(JSONObject pendingObj) {
        try {

            if(warr_st.getText().toString().equalsIgnoreCase("IN") &&
                    binding.warrantyVoidLayout.getVisibility()==VISIBLE
                    && binding.warrantyVoidSpinner.getVisibility()==VISIBLE &&
                    warranty_void_Spinner.getSelectedItemPosition() != 0){

                if(warranty_void_Spinner.getSelectedItemPosition() == 1){
                    if(getWtyVoidReasonTVValid()){
                        pendingObj.put("warranty_void_reason", binding.warrantyVoidReasonTV.getText().toString());
                    }
                    else{
                        pendingObj.put("warranty_void_reason", warranty_void_reason_Spinner.getSelectedItemPosition() == 0 ? "" : warranty_void_reason_Spinner.getSelectedItem().toString());
                    }
                }

                pendingObj.put("warranty_void", warranty_void_Spinner.getSelectedItemPosition() == 1 ? "Y" : "N");

                return true;
            }
            else{
                pendingObj.put("warranty_void","");
                pendingObj.put("warranty_void_reason","");
            }

            return false;
        }
        catch (Exception e) {
            Toast.makeText(this, "Please check wty void and reason values, catch exception..", Toast.LENGTH_SHORT).show();
            return false;
        }

    }

    private boolean isChequeValid() {
        return binding.radioCheque.isChecked();
    }

    private boolean isTransactionValid() {
        return binding.radioNetBanking.isChecked() && binding.transactionId.getVisibility()==VISIBLE;
    }
    private boolean isTransactionVisiable() {
        return binding.transactionId.getVisibility()==VISIBLE && binding.transactionImageLayout.getVisibility()==VISIBLE;
    }

    private boolean transactionIdValid() {
        return binding.transactionId.getText().toString().isEmpty() && binding.transactionId.getVisibility()==VISIBLE;
    } private boolean transactionImgValid() {
    return binding.transactionImageLayout.getVisibility()==VISIBLE && tansaction_image_view.getDrawable() == null;
}

    private String getSpinnerSelectedItem(Spinner spinner) {
        if(spinner.getSelectedItem()==null) return "";
        return spinner.getSelectedItem().toString();
    }

    private double stringToDouble(String v) {
        if(v!=null && !v.isEmpty()){
            return Double.parseDouble(v);
        }

        return 0.00;
    }

    private boolean otherMake(String string) {
        if(string==null) return false;
        return string.startsWith(getString(R.string.OtherMake));
    }

    private boolean foundOk(String string) {
        if(string==null) return false;
        return string.startsWith(getString(R.string.FOUNDOK));
    }

    private void scmValidation() {

        if(scmVisibilityValid()){
            binding.scmLay.setVisibility(VISIBLE);
        }else{
            binding.scmLay.setVisibility(GONE);
        }

    }

    private boolean scmVisibilityValid() {
        return !repairStatusList.get(repairStatusSpinner.getSelectedItemPosition()).getStatus_id().equalsIgnoreCase("12");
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

    public void showResponse(String title,String msg) {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(msg)
                .setCancelable(false).setPositiveButton("OK", (dialog, id) -> dialog.cancel());
        AlertDialog alert = builder.create();
        // Setting the title manually
        alert.setTitle(title);
        alert.show();
    }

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
                    binding.gstEd.getText().toString(),
                    gstDetailsList.get(0),
                    //  gstDetailsList.get(1),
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

    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    private void loadPhoto(ImageView imageView) {

        try {
            ImageView tempImageView = imageView;
            LayoutInflater inflater = (LayoutInflater) this.getSystemService(LAYOUT_INFLATER_SERVICE);
            View layout = inflater.inflate(R.layout.image_show, findViewById(R.id.layout_root));
            ImageView image = layout.findViewById(R.id.fullimage);
            image.setImageDrawable(tempImageView.getDrawable());
            image.setRotation(90);
            pwindo = new PopupWindow(layout, 900, 1200, true);
            pwindo.showAtLocation(layout, Gravity.CENTER, 0, 0);
            btnClosePopup = layout.findViewById(R.id.cancel);
            image.setOnClickListener(cancel_button_click_listener);
        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
        }
    }

    @SuppressWarnings("deprecation")
    public void dt(View v) {
        showDialog(99);
    }

    // Camera click
    @SuppressLint("SimpleDateFormat")
    public void cam(View v) {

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
            Log.d("requestCode:", ":" + 0);
        }
        else {
            Toast.makeText(this, "Could not create file", Toast.LENGTH_SHORT).show();
        }
    }

    @SuppressLint("SimpleDateFormat")
    public void cam1(View v) {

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

    @SuppressLint("SimpleDateFormat")
    public void cam2(View v) {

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

    private void comOther() {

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
        mediaFile = new File(mediaStorageDir.getPath() + File.separator + "IMG_" + timeStamp + job1 + fileName + ".jpg");
        return mediaFile;
    }

    private void scanBarcode() {

        IntentIntegrator intentIntegrator = new IntentIntegrator(this);
        intentIntegrator.setPrompt("");
        intentIntegrator.setCameraId(0);
        intentIntegrator.setBeepEnabled(true);
        intentIntegrator.setCaptureActivity(BarcodePortrait.class);
        intentIntegrator.initiateScan(IntentIntegrator.ALL_CODE_TYPES);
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

    private int clickedChildIndex = -1;

    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        IntentResult intentResult = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);


        if (requestCode== Constant.DOPUpdatesCusDetais && resultCode == Constant.DOPUpdatesCusDetais) {

            String name = data.getStringExtra("n");
            String mobile = data.getStringExtra("m");
            String address = data.getStringExtra("a");
            String id = data.getStringExtra("id");

            CusDetailsUpdated cusDetailsUpdated = (CusDetailsUpdated) data.getSerializableExtra("cusDetailsUpdated");

            complaintMasterModel.setName(name);
            complaintMasterModel.setContact_no(mobile);
            complaintMasterModel.setAddress1(address);

            binding.NAME1.setText(name);
            binding.PHONE1.setText(mobile);
            binding.address1.setText(address);

            Constant.customerDetailsUpdated2 = false;

            if(cusDetailsUpdated!=null){

                String pin = cusDetailsUpdated.getPinCode();
                String state = cusDetailsUpdated.getState();
                String city = cusDetailsUpdated.getCity();

                complaintMasterModel.setPincode(pin);
                complaintMasterModel.setState(state);
                complaintMasterModel.setCity(city);

                binding.stateLayout.customerCity.setText(city);

            }
            DataSync.setSyncCallback(this);
            dataSyncService.getMethod(BASE_URL+WebApi.getJobDetailsNew + id, 1212);


        }

        if (requestCode== Constant.PENDING_RETURN) {

            if(resultCode==Constant.PENDING_RETURN){
                Toast.makeText(this, "Payment Successful...", Toast.LENGTH_SHORT).show();
                binding.gstEd.setEnabled(false);
                binding.gstConfirm.setEnabled(false);
                framPaymentScreenSatatus(Constant.PENDING_RETURN);

            }
            else if(resultCode==Constant.PAY_FAILED){
                framPaymentScreenSatatus(Constant.PAY_FAILED);
            }
            else if(resultCode==Constant.PAY_SESSION_EXPIRE){

                framPaymentScreenSatatus(Constant.PAY_SESSION_EXPIRE);
            }
            else{
                framPaymentScreenSatatus(-1);

            }
        }

        try {
            if (requestCode == 2001 )
            {

                if (data != null)
                {
                    String value = data.getStringExtra("serial")==null?"":data.getStringExtra("serial");
                    int pos = data.getIntExtra("pos",0);
                    Button scanBtnView = null;

                    if("Y".equalsIgnoreCase(complaintMasterModel.getQuot_flag()) && pos > -1){
                        View childView = binding.partQuotationParent.getChildAt(pos);
                        PartQuotationViewBinding childBinding = PartQuotationViewBinding.bind(childView);

                        scanBtnView =  childBinding.oldSerialScanBtn;

                        childBinding.oldSerialTxt.setText(data.getStringExtra("serial"));
                    }
                    else {

                        oldSerialInput.setText(data.getStringExtra("serial"));

                        View vx1 = child_layout_fault.getChildAt(pos);

                        scanBtnView = vx1.findViewById(R.id.oldSerialScanBtn);
                    }

                    if(viewModel.isWMSBuild()){
                        // sharedPrefs.setNotScanAttempt(0);
                        oldSerialScanned = true;

                        if(scanBtnView!=null){

                            if(value.isEmpty()) {
                                scanBtnView.setVisibility(VISIBLE);
                            }else {
                                scanBtnView.setVisibility(GONE);
                            }
                        }


                    }


                }
                else{

                    if(viewModel.isWMSBuild())
                    {
                        //sharedPrefs.setNotScanAttempt(sharedPrefs.getNotScanAttempt()+1);
                        oldSerialScanned = false;
                    }
                }

            }
        } catch (Exception e) {
            if(viewModel.isWMSBuild()) {
                oldSerialScanned = false;
            }
        }


        try {
            if (requestCode == 2002 && data != null) {
                if(complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y") && clickedChildIndex!=-1){
                    View childView =
                            binding.partQuotationParent.getChildAt(clickedChildIndex);

                    PartQuotationViewBinding childBinding =
                            PartQuotationViewBinding.bind(childView);


                    childBinding.newSerialEd.setText(data.getStringExtra("serial"));
                }


            }
        } catch (Exception e) {}

        try {
            if (resultCode == 10001) {

                complaintMasterModel.setInitial_btr(data.getStringExtra("initial_btr"));
                complaintMasterModel.setInitial_btr_met_status(data.getStringExtra("met_status"));

                if(complaintMasterModel.getInitial_btr().equalsIgnoreCase("D")){
                    binding.ltyChargerMet.btnBeforeCharging.setText(getResources().getString(R.string.view_before_cherging));
                    binding.ltyChargerMet.btnBeforeCharging.setBackgroundColor(getResources().getColor(R.color.light_green));
                    binding.ltyChargerMet.btnBeforeCharging.setTextColor(getResources().getColor(R.color.white));

                }else{
                    binding.ltyChargerMet.btnBeforeCharging.setText("REPORT BEFORE TEST");
                    binding.ltyChargerMet.btnBeforeCharging.setBackgroundColor(getResources().getColor(R.color.white));
                    binding.ltyChargerMet.btnBeforeCharging.setTextColor(getResources().getColor(R.color.black));
                }

                if(!complaintMasterModel.getInitial_btr_met_status().isEmpty()){
                    if(complaintMasterModel.getInitial_btr_met_status().equalsIgnoreCase(getResources().getString(R.string.MET))){
                        binding.ltyChargerMet.spinnerMETESSInstalled.setSelection(2);
                    }else if(complaintMasterModel.getInitial_btr_met_status().equalsIgnoreCase(getResources().getString(R.string.MANUAL))){
                        binding.ltyChargerMet.spinnerMETESSInstalled.setSelection(1);
                    }
                    binding.ltyChargerMet.spinnerMETESSInstalled.setEnabled(false);

                }
            }
            else if (resultCode == 10002) {

                complaintMasterModel.setFinal_btr(data.getStringExtra("final_btr"));

                if(complaintMasterModel.getFinal_btr().equalsIgnoreCase("D")){
                    binding.ltyChargerMet.btnAfterCharging.setText(getResources().getString(R.string.view_after_cherging));
                    binding.ltyChargerMet.btnAfterCharging.setBackgroundColor(getResources().getColor(R.color.light_green));
                    binding.ltyChargerMet.btnAfterCharging.setTextColor(getResources().getColor(R.color.white));
                    binding.ltyChargerMet.metDataBtn.setVisibility(VISIBLE);

                }else{
                    binding.ltyChargerMet.btnAfterCharging.setText("REPORT AFTER TEST");
                    binding.ltyChargerMet.btnAfterCharging.setBackgroundColor(getResources().getColor(R.color.white));
                    binding.ltyChargerMet.btnAfterCharging.setTextColor(getResources().getColor(R.color.black));
                }
            }
        }catch (Exception e){}


        switch (requestCode) {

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
            bitmap555 = Shrinkmethod(fileSignature.getAbsolutePath(),Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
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
            singImg = null;
        }
        if (requestCode != GPSTracker.REQUEST_CHECK_SETTINGS && resultCode != Activity.RESULT_CANCELED) {
            Log.d("requestCode:", "onActivityResult:" + requestCode);
            switch (requestCode) {
                case 0:
                    String path1 = ImagePath1;
                    file = new File(path1);
                    Log.d("TAG", "onActivityResultIP1: " + ImagePath1);
                    Log.d("TAG", "onActivityResultP1: " + path1);

                    scanFile(path1);
                    Bitmap bitmap;
                    BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
                    bitmap = BitmapFactory.decodeFile(file.getAbsolutePath(), bitmapOptions);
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
                    img_as1 = bitmap;
                    BitmapFactory.Options bitmapOptions111 = new BitmapFactory.Options();
                    Bitmap bitmap111;
                    bitmap111 = BitmapFactory.decodeFile(file.getAbsolutePath(), bitmapOptions111);
                    Log.d("TAG", "ResultSignImgPath: +" + file.getAbsolutePath());
                    bitmap111 = Shrinkmethod(file.getAbsolutePath(),Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    bitmap111.compress(Bitmap.CompressFormat.PNG, 90, stream);
                    byte[] byte_arr = stream.toByteArray();
                    // Encode Image to String
                    encodedStr1 = Base64.encodeToString(byte_arr, 0);
                    Log.d("TAG", "onActEncodedStr1 " + encodedStr1);
                    String[] fileNameSegments = file.getAbsolutePath().split("/");
                    Log.d("ImageUplaodInstall", "path:" + file.getAbsolutePath());
                    fileName1 = file.getAbsolutePath().substring(file.getAbsolutePath().lastIndexOf("/") + 1);
                    Log.d("TAG", "onActFileName1: " + fileName1);
                    break;
                case 1:
                    String path2 = ImagePath2;
                    file1 = new File(path2);
                    scanFile(path2);
                    Bitmap bitmap1;
                    BitmapFactory.Options bitmapOptions1 = new BitmapFactory.Options();
                    bitmap1 = BitmapFactory.decodeFile(file1.getAbsolutePath(), bitmapOptions1);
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
                    img_as2 = bitmap1;
                    BitmapFactory.Options bitmapOptions222 = new BitmapFactory.Options();
                    Bitmap bitmap222;
                    bitmap222 = BitmapFactory.decodeFile(file1.getAbsolutePath(), bitmapOptions222);
                    Log.d("TAG", "ResultSignImgPath: +" + file1.getAbsolutePath());
                    bitmap222 = Shrinkmethod(file1.getAbsolutePath(),Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream2 = new ByteArrayOutputStream();
                    bitmap222.compress(Bitmap.CompressFormat.PNG, 90, stream2);
                    byte[] byte_arr2 = stream2.toByteArray();
                    // Encode Image to String
                    encodedStr2 = Base64.encodeToString(byte_arr2, 0);
                    Log.d("TAG", "onActEncodedStr1 " + encodedStr1);
                    String[] fileNameSegments2 = file1.getAbsolutePath().split("/");
                    Log.d("ImageUplaodInstall", "path:" + file1.getAbsolutePath());
                    fileName2 = file1.getAbsolutePath().substring(file1.getAbsolutePath().lastIndexOf("/") + 1);
                    Log.d("TAG", "onActFileName1: " + fileName2);
                    break;
                case 2:
                    String path3 = ImagePath3;
                    file2 = new File(path3);
                    scanFile(path3);
                    Bitmap bitmap2;
                    BitmapFactory.Options bitmapOptions2 = new BitmapFactory.Options();
                    bitmap2 = BitmapFactory.decodeFile(file2.getAbsolutePath(), bitmapOptions2);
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
                    img_as3 = bitmap2;
                    BitmapFactory.Options bitmapOptions333 = new BitmapFactory.Options();
                    Bitmap bitmap333;
                    bitmap333 = BitmapFactory.decodeFile(file2.getAbsolutePath(), bitmapOptions333);
                    Log.d("TAG", "ResultSignImgPath: +" + file2.getAbsolutePath());
                    bitmap333 = Shrinkmethod(file2.getAbsolutePath(),Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream3 = new ByteArrayOutputStream();
                    bitmap333.compress(Bitmap.CompressFormat.PNG, 90, stream3);
                    byte[] byte_arr3 = stream3.toByteArray();
                    // Encode Image to String
                    encodedStr3 = Base64.encodeToString(byte_arr3, 0);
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
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }

                    bitmap3 = ImageHelper.compressImage(bitmap3, bitmapOptions3, path4);
                    bitmap3.compress(Bitmap.CompressFormat.JPEG, 95, out3);

                    serialNumberSRCIV.setImageBitmap(bitmap3);

                    serialimg = bitmap3;
                    BitmapFactory.Options bitmapOptions444 = new BitmapFactory.Options();
                    Bitmap bitmap444;
                    bitmap444 = BitmapFactory.decodeFile(file3.getAbsolutePath(), bitmapOptions444);
                    bitmap444 = Shrinkmethod(file3.getAbsolutePath(),Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream4 = new ByteArrayOutputStream();
                    bitmap444.compress(Bitmap.CompressFormat.PNG, 90, stream4);
                    byte[] byte_arr4 = stream4.toByteArray();


                    encodedStrSerial = Base64.encodeToString(byte_arr4, 0);

                    String[] fileNameSegments4 = file3.getAbsolutePath().split("/");

                    serialFileName = file3.getAbsolutePath().substring(file3.getAbsolutePath().lastIndexOf("/") + 1);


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

                    img_other = bitmap6;
                    BitmapFactory.Options bitmapOptions666 = new BitmapFactory.Options();
                    Bitmap bitmap666;
                    bitmap666 = BitmapFactory.decodeFile(file4.getAbsolutePath(), bitmapOptions666);
                    Log.d("TAG", "ResultSignImgPath: +" + file4.getAbsolutePath());
                    bitmap666 = Shrinkmethod(file4.getAbsolutePath(),Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream6 = new ByteArrayOutputStream();
                    bitmap666.compress(Bitmap.CompressFormat.PNG, 90, stream6);
                    byte[] byte_arr6 = stream6.toByteArray();
                    // Encode Image to String
                    other_encodedStr = Base64.encodeToString(byte_arr6, 0);
                    Log.d("TAG", "onActEncodedStr1 " + other_encodedStr);
                    String[] fileNameSegments6 = file4.getAbsolutePath().split("/");
                    Log.d("ImageUplaodInstall", "path:" + file4.getAbsolutePath());
                    fileName6 = file4.getAbsolutePath().substring(file4.getAbsolutePath().lastIndexOf("/") + 1);
                    Log.d("TAG", "onActFileName1: " + fileName6);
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
                                //    encodedMethodImg1 (filePath);
                                bitmap11 = ImageHelper.compressImageFromURI(filePath, this);
                            } catch (Exception e) {
                                e.printStackTrace();
                                Log.d("error:", "URISyntaxException");
                                bitmap11 = Utils.scaleBitmap(bitmap11, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }
                            bitmap11.compress(Bitmap.CompressFormat.JPEG, 90, out11);
//                            Picasso.get().load(file4).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(other_imageView);
                            System.out.println("Image is browsed from gallary");
                            bp6 = bitmap11;
                            img_other = bitmap11;
                            encodedMethodImg6(ImagePath6);
                        } catch (FileNotFoundException e1) {
                            // TODO Auto-generated catch block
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
                                //    encodedMethodImg1 (filePath);
                                bitmap11 = ImageHelper.compressImageFromURI(filePath, this);
                            } catch (Exception e) {
                                e.printStackTrace();
                                Log.d("error:", "URISyntaxException");
                                bitmap11 = Utils.scaleBitmap(bitmap11, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }
                            bitmap11.compress(Bitmap.CompressFormat.JPEG, 90, out11);
                            Picasso.get().load(file).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(captureImage);
                            System.out.println("Image is browsed from gallary");
                            bp = bitmap11;
                            encodedMethodImg1(ImagePath1);
                        } catch (FileNotFoundException e1) {
                            // TODO Auto-generated catch block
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
                                /*encodedMethodImg2 (filePath);*/
                                bitmap12 = ImageHelper.compressImageFromURI(filePath, this);
                            } catch (Exception e) {
                                e.printStackTrace();
                                Log.d("error:", "URISyntaxException");
                                bitmap12 = Utils.scaleBitmap(bitmap12, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }
                            bitmap12.compress(Bitmap.CompressFormat.JPEG, 90, out12);
                            Picasso.get().load(file1).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(captureImage1);
                            System.out.println("Image is browsed from gallary");
                            bp1 = bitmap12;
                            encodedMethodImg2(ImagePath2);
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
                                //   encodedMethodImg3 (filePath);
                                bitmap13 = ImageHelper.compressImageFromURI(filePath, this);
                            } catch (Exception e) {
                                e.printStackTrace();
                                Log.d("error:", "URISyntaxException");
                                bitmap13 = Utils.scaleBitmap(bitmap13, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }
                            bitmap13.compress(Bitmap.CompressFormat.JPEG, 90, out13);
                            Picasso.get().load(file2).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(captureImage2);
                            System.out.println("Image is browsed from gallary");
                            bp2 = bitmap13;
                            encodedMethodImg3(ImagePath3);
                        } catch (FileNotFoundException e1) {
                            // TODO Auto-generated catch block
                            Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                    }
                    break;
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
                            Picasso.get().load(file3).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(serialNumberSRCIV);
                            System.out.println("Image is browsed from gallary");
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
                        }
                        catch (FileNotFoundException e1) {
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
                    bitmapdigi = Shrinkmethod(fileDigi.getAbsolutePath(),Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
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

                case 400:

                    String path = p_consume_imagePath;
                    p_consume_file = new File(path);
                    scanFile(path);
                    Bitmap bitma5;
                    BitmapFactory.Options bitmapOptions5 = new BitmapFactory.Options();
                    bitma5 = BitmapFactory.decodeFile(p_consume_file.getAbsolutePath(), bitmapOptions5);
                    FileOutputStream out5 = null;
                    try {
                        out5 = new FileOutputStream(path);
                    } catch (FileNotFoundException e) {
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }
                    bitma5 = ImageHelper.compressImage(bitma5, bitmapOptions5, path);
                    bitma5.compress(Bitmap.CompressFormat.JPEG, 95, out5);
                    if(complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y") && clickedChildIndex!=-1){
                        View childView =
                                binding.partQuotationParent.getChildAt(clickedChildIndex);

                        PartQuotationViewBinding childBinding =
                                PartQuotationViewBinding.bind(childView);

                        childBinding.newSerialImgView.setImageBitmap(bitma5);
                    }else{
                        p_consume_sNSRCIV.setImageBitmap(bitma5);
                    }

                    BitmapFactory.Options bitmapOptions1115 = new BitmapFactory.Options();
                    Bitmap bitmap1115;
                    bitmap1115 = BitmapFactory.decodeFile(p_consume_file.getAbsolutePath(), bitmapOptions1115);
                    bitmap1115 = Shrinkmethod(p_consume_file.getAbsolutePath(),Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream stream5 = new ByteArrayOutputStream();
                    bitmap1115.compress(Bitmap.CompressFormat.PNG, 90, stream5);
                    byte[] byte_arr5 = stream5.toByteArray();
                    // Encode Image to String
                    pconsume_encodedStr = Base64.encodeToString(byte_arr5, 0);
                    String[] fileNameSegments5 = p_consume_file.getAbsolutePath().split("/");
                    pconsume_fileName = p_consume_file.getAbsolutePath().substring(p_consume_file.getAbsolutePath().lastIndexOf("/") + 1);
                    addIamgeJson(pconsume_fileName, pconsume_encodedStr, "M");

                    try {
                        JSONObject imgObj = new JSONObject();
                        JSONArray pickListImage = new JSONArray();
                        imgObj.put("job_no", job_no);
                        imgObj.put("part_encodedString", pconsume_encodedStr);
                        imgObj.put("part_fileName", pconsume_fileName);
                        pickListImage.put(imgObj);
                        postPartImagesData(pickListImage);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    break;

                case 300:
                    if (resultCode == Activity.RESULT_OK) {
                        Uri selectImage3 = data.getData();
                        try {
                            File mFile = new File(p_consume_imagePath);
                            p_consume_file = mFile;
                            p_consume_imagePath = p_consume_file.getAbsolutePath();
                            InputStream inputStream = getContentResolver().openInputStream(selectImage3);
                            Bitmap bitmap13 = BitmapFactory.decodeStream(inputStream);
                            FileOutputStream out13 = new FileOutputStream(p_consume_imagePath);
                            try {
                                String filePath = PathUtil.getPath(this, selectImage3);
                                bitmap13 = ImageHelper.compressImageFromURI(filePath, this);
                            } catch (Exception e) {
                                bitmap13 = Utils.scaleBitmap(bitmap13, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }
                            bitmap13.compress(Bitmap.CompressFormat.JPEG, 90, out13);
                            if(complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y") && clickedChildIndex!=-1){
                                View childView =
                                        binding.partQuotationParent.getChildAt(clickedChildIndex);

                                PartQuotationViewBinding childBinding =
                                        PartQuotationViewBinding.bind(childView);

                                Picasso.get().load(p_consume_file).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(childBinding.newSerialImgView);

                            }else{
                                Picasso.get().load(p_consume_file).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(p_consume_sNSRCIV);
                            }
                            encodedMethodImg_pConsume(p_consume_imagePath);
                        }
                        catch(Exception ee) {
                            Toast.makeText(getApplicationContext(), "Please take Pic in landscape mode", Toast.LENGTH_SHORT).show();
                        }
                    }
                    else {
                        Toast.makeText(this, "You have Canceled the image from gallery ", Toast.LENGTH_SHORT).show();
                    }
                    break;

                case 501:
                    old_serial_file = new File(old_serail_imagePath);
                    scanFile(old_serail_imagePath);
                    Bitmap bitma;
                    BitmapFactory.Options bitmapOption = new BitmapFactory.Options();
                    bitma = BitmapFactory.decodeFile(old_serial_file.getAbsolutePath(), bitmapOption);
                    FileOutputStream output = null;
                    try {
                        output = new FileOutputStream(old_serail_imagePath);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "File Not Found Exception", Toast.LENGTH_SHORT).show();
                    }
                    bitma = ImageHelper.compressImage(bitma, bitmapOption, old_serail_imagePath);
                    bitma.compress(Bitmap.CompressFormat.JPEG, 95, output);

                    if(complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y") && clickedChildIndex!=-1){
                        View childView =
                                binding.partQuotationParent.getChildAt(clickedChildIndex);

                        PartQuotationViewBinding childBinding =
                                PartQuotationViewBinding.bind(childView);

                        childBinding.oldSerialNumberView.setImageBitmap(bitma);
                    }else{

                        old_serail_sNSRCIV.setImageBitmap(bitma);
                    }

                    BitmapFactory.Options bitmapop = new BitmapFactory.Options();
                    Bitmap bitmaps;
                    bitmaps = BitmapFactory.decodeFile(old_serial_file.getAbsolutePath(), bitmapop);
                    bitmaps = Shrinkmethod(old_serial_file.getAbsolutePath(),Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                    ByteArrayOutputStream streams = new ByteArrayOutputStream();
                    bitmaps.compress(Bitmap.CompressFormat.PNG, 90, streams);
                    byte[] byteArr = streams.toByteArray();
                    oldSerail_encodedStr = Base64.encodeToString(byteArr, 0);
                    old_serailFilname = old_serial_file.getAbsolutePath().substring(old_serial_file.getAbsolutePath().lastIndexOf("/") + 1);
                    addImageOldSNJson(old_serailFilname, oldSerail_encodedStr, "M");

                    try {
                        JSONObject imgObj = new JSONObject();
                        JSONArray pickListImage = new JSONArray();
                        imgObj.put("job_no", job_no);
                        imgObj.put("old_serial_encodedString", oldSerail_encodedStr);
                        imgObj.put("old_serial_fileName", old_serailFilname);
                        pickListImage.put(imgObj);
                        postImagesData(pickListImage);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    break;

                case 500:
                    if (resultCode == Activity.RESULT_OK) {
                        Uri selectImage3 = data.getData();
                        try {
                            File mFile = new File(old_serail_imagePath);
                            old_serial_file = mFile;
                            old_serail_imagePath = old_serial_file.getAbsolutePath();
                            InputStream inputStream = getContentResolver().openInputStream(selectImage3);
                            Bitmap bitmap13 = BitmapFactory.decodeStream(inputStream);
                            FileOutputStream out13 = new FileOutputStream(old_serail_imagePath);
                            try {
                                String filePath = PathUtil.getPath(this, selectImage3);
                                bitmap13 = ImageHelper.compressImageFromURI(filePath, this);
                            } catch (Exception e) {
                                e.printStackTrace();
                                bitmap13 = Utils.scaleBitmap(bitmap13, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                            }
                            bitmap13.compress(Bitmap.CompressFormat.JPEG, 90, out13);
                            if(complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y")&& clickedChildIndex!=-1){
                                View childView =
                                        binding.partQuotationParent.getChildAt(clickedChildIndex);

                                PartQuotationViewBinding childBinding =
                                        PartQuotationViewBinding.bind(childView);
                                Picasso.get().load(old_serial_file).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(childBinding.oldSerialNumberView);


                            }else{
                                Picasso.get().load(old_serial_file).resize(150, 150).memoryPolicy(MemoryPolicy.NO_CACHE).centerCrop().into(old_serail_sNSRCIV);
                            }
                            encodedMethodImgpConsume(old_serail_imagePath);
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
        else {
            //Toast.makeText(this, "Result is cancelled", Toast.LENGTH_SHORT).show();
        }

        if (resultCode == Constant.TELEPHONIC_RESOLVED) {
            Intent resultIntent = new Intent();
            resultIntent.putExtra("msg", "Telephonic Resolved Saved Successfull");
            setResult(RESULT_OK, resultIntent);
            finish();
        }

        if (resultCode == Constant.RETURN_PENDING_LIST) {
            Intent resultIntent = new Intent();
            setResult(Constant.PENDING_RETURN, resultIntent);
            finish();
        }

    }



    private  boolean isFailedOnActivityResult = false;
    private void framPaymentScreenSatatus(int status) {

        binding.paymentStatusUpdated.setVisibility(VISIBLE);

        if(status != Constant.PENDING_RETURN){
            ispaymentStatusSuccessful = false;
        }

        if(status == Constant.PENDING_RETURN){
            viewModel.getPaymentStatus(complaintMasterModel.getJob_no());

        }
        else if(status ==Constant.PAY_FAILED){

            //  isFailedOnActivityResult = true;
            //viewModel.getPaymentStatus(complaintMasterModel.getJob_no());


            cashVisiblity(true);
            internetBankingVisiblity(true);

            isPaymentDone(false,false);

            if(isTypeEnterpriseOrCorporate()){
                chequeVisiblity(true);
            }
            else{
                chequeVisiblity(false);
            }


            int color = getResources().getColor(R.color.failed_color);
            binding.paymentStatusUpdated.setText(getResources().getString(R.string.failed));
            binding.paymentStatusUpdated.setTextColor(color);

        }
        else if(status==Constant.PAY_SESSION_EXPIRE){

            cashVisiblity(false);

            isPaymentDone(false,false);

            if(isTypeEnterpriseOrCorporate()){
                chequeVisiblity(true);
                internetBankingVisiblity(true);
            }
            else{
                chequeVisiblity(false);
                internetBankingVisiblity(false);
            }

            int color = getResources().getColor(R.color.session_expire_color);
            binding.paymentStatusUpdated.setText(getResources().getString(R.string.session_expire));
            binding.paymentStatusUpdated.setTextColor(color);
        }
        else{

            isPaymentDone(false,false);

            if(isTypeEnterpriseOrCorporate()){
                chequeVisiblity(true);
                internetBankingVisiblity(true);
            }
            else{
                chequeVisiblity(false);
                internetBankingVisiblity(false);
            }

            cashVisiblity(false);

            int color = getResources().getColor(R.color.session_expire_color);
            binding.paymentStatusUpdated.setText(getResources().getString(R.string.session_expire));
            binding.paymentStatusUpdated.setTextColor(color);
        }

    }

    private void paymentSuccessfulStatusTV(boolean b){
        if(b){
            binding.paymentStatusUpdated.setVisibility(VISIBLE);
            int color = getResources().getColor(R.color.successfull_color);
            binding.paymentStatusUpdated.setText(getResources().getString(R.string.success));
            binding.paymentStatusUpdated.setTextColor(color);
        }else{
            binding.paymentStatusUpdated.setVisibility(GONE);
            binding.paymentStatusUpdated.setText("");
        }

    }

    private void encodedMethodImg1(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split("/");
            fileName1 = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path,Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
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

    private void encodedMethodImg6(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split("/");
            fileName6 = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path,Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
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
                Bitmap bitmap = Shrinkmethod(path,Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                // Encode Image to String
                encodedStr2 = Base64.encodeToString(byte_arr, 0);
                Log.d("image_check", "EncodeGal2 :" + encodedStr2);
                Log.d("TAG", "galFileName2 : " + fileName2);
            } else {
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
                Bitmap bitmap = Shrinkmethod(path,Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();

                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                // Encode Image to String
                encodedStr3 = Base64.encodeToString(byte_arr, 0);
                Log.d("image_check", "EncodeGal3 :" + encodedStr3);
                Log.d("TAG", "galFileName3 : " + fileName3);
            } else {
                encodedStr3 = "";
                Log.d("image_check", " null SendImageToencodedProdImg: " + encodedStr3);
            }
        } else {
            fileName3 = "";
            encodedStr3 = "";
        }
    }

    private boolean isTypeEnterpriseOrCorporate() {
        return complaintMasterModel.getCustomer_type().equalsIgnoreCase(Constant.ENTERPRISE_TYPE) || complaintMasterModel.getCustomer_type().equalsIgnoreCase(Constant.Corporate_TYPE);
    }

    private void encodedMethodImg_pConsume(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split("/");
            pconsume_fileName = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path,Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();

                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                // Encode Image to String
                pconsume_encodedStr = Base64.encodeToString(byte_arr, 0);

                addIamgeJson(pconsume_fileName, pconsume_encodedStr, "M");

                try {
                    JSONObject imgObj = new JSONObject();
                    JSONArray pickListImage = new JSONArray();
                    imgObj.put("job_no", job_no);
                    imgObj.put("part_encodedString", pconsume_encodedStr);
                    imgObj.put("part_fileName", pconsume_fileName);
                    pickListImage.put(imgObj);
                    postPartImagesData(pickListImage);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                pconsume_encodedStr = "";
            }
        } else {
            pconsume_fileName = "";
            pconsume_encodedStr = "";
        }
    }

    private void encodedMethodImgpConsume(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split("/");
            old_serailFilname = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path,Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();

                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                // Encode Image to String
                oldSerail_encodedStr = Base64.encodeToString(byte_arr, 0);

                addImageOldSNJson(old_serailFilname, oldSerail_encodedStr, "M");
                try {
                    JSONObject imgObj = new JSONObject();
                    JSONArray pickListImage = new JSONArray();
                    imgObj.put("job_no", job_no);
                    imgObj.put("old_serial_encodedString", oldSerail_encodedStr);
                    imgObj.put("old_serial_fileName", old_serailFilname);
                    pickListImage.put(imgObj);
                    postImagesData(pickListImage);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                oldSerail_encodedStr = "";
            }
        } else {
            old_serailFilname = "";
            oldSerail_encodedStr = "";
        }
    }

    private void encodedMethodDigi(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split("/");
            digiFileName = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path,Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();

                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                // Encode Image to String
                digiEncodedStr = Base64.encodeToString(byte_arr, 0);
                Log.d("image_check", "EncodeGal3 :" + digiEncodedStr);
                Log.d("TAG", "galFileName3 : " + digiFileName);
            } else {
                digiEncodedStr = "";
                Log.d("image_check", " null SendImageToencodedProdImg: " + digiEncodedStr);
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
                Bitmap bitmap = Shrinkmethod(path,Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();

                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                // Encode Image to String
                encodedStrSerial = Base64.encodeToString(byte_arr, 0);
                Log.d("image_check", "EncodeSerialGal :" + encodedStrSerial);
                Log.d("TAG", "SerialGalFileName : " + serialFileName);
            } else {
                encodedStrSerial = "";
                Log.d("image_check", " null SendImageToencodedProdImg: " + encodedStrSerial);
            }
        } else {
            serialFileName = "";
            encodedStrSerial = "";
        }
    }

    // On long Click capture image

    private void encodedMethodSign(String path) {
        if (path != null) {
            String[] fileNameSegments = path.split("/");
            signFileName = fileNameSegments[fileNameSegments.length - 1];

            if (new File(path).exists()) {
                Bitmap bitmap = Shrinkmethod(path,Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();

                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                byte[] byte_arr = stream.toByteArray();
                // Encode Image to String
                encodedStrSign = Base64.encodeToString(byte_arr, 0);
                Log.d("image_check", "SignGal :" + encodedStrSign);
                Log.d("TAG", "signgalFileName : " + signFileName);
            } else {
                encodedStrSign = "";
                Log.d("image_check", " null SendImageToencodedProdImg: " + encodedStrSign);
            }
        } else {
            signFileName = "";
            encodedStrSign = "";
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        try {

            outState.putParcelable("picUri1", picUri1);
            outState.putParcelable("picUri2", picUri2);
            outState.putParcelable("picUri3", picUri3);
            outState.putParcelable("picUri4", picUri4);

            outState.putString("ImagePath1", ImagePath1);
            outState.putString("ImagePath2", ImagePath2);
            outState.putString("ImagePath3", ImagePath3);
            outState.putString("ImagePath4", ImagePath4);

            outState.putInt("RESULT_CODE", RESULT_CODE);

        } catch (Exception e) {
            e.printStackTrace();
        }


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

            if (ImagePath1 != null && RESULT_CODE != 0) {

                try {

                    String path1 = ImagePath1;

                    file = new File(path1);

                    scanFile(path1);

                    Bitmap bitmap;

                    BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();

                    bitmap = BitmapFactory.decodeFile(file.getAbsolutePath(), bitmapOptions);

                    captureImage.setImageBitmap(bitmap);
                    img_as1 = bitmap;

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


                    captureImage1.setImageBitmap(bitmap1);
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

                    captureImage2.setImageBitmap(bitmap2);
                    img_as3 = bitmap2;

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

                    serialNumberSRCIV.setImageBitmap(bitmap3);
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

//                    other_imageView.setImageBitmap(bitmap3);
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

//    @Override
//    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
//
//        try {
//            if (requestCode == 401) {
//
//                ACCESS_COARSE_LOCATION = grantResults[0] == PackageManager.PERMISSION_GRANTED;
//                ACCESS_FINE_LOCATION = grantResults[1] == PackageManager.PERMISSION_GRANTED;
//
//                if (ACCESS_FINE_LOCATION && ACCESS_COARSE_LOCATION) {
//
//                    if (NetUtils.checkConnection(getApplicationContext())) {
//
//                        gpsTracker.checkLocationSettings();
//                        flagCanUpdateLocation = true;
//
//
//                    } else {
//                        Toast.makeText(getApplicationContext(), "Please turn on internet", Toast.LENGTH_LONG).show();
//                    }
//
//                } else {
//                    Log.d("requestPermission:", "Job starts " + "Build.VERSION.SDK_INT >= Build.VERSION_CODES.M" + " Permission not Granted");
//                }
//            }
//
//            if (requestCode == 402) {
//
//                ACCESS_COARSE_LOCATION = grantResults[0] == PackageManager.PERMISSION_GRANTED;
//                ACCESS_FINE_LOCATION = grantResults[1] == PackageManager.PERMISSION_GRANTED;
//
//                if (ACCESS_FINE_LOCATION && ACCESS_COARSE_LOCATION) {
//
//                    if (NetUtils.checkConnection(getApplicationContext())) {
//
//                        pd.show();
//                        gpsTracker.checkLocationSettings();
//                        flagCanUpdatePunchLocation = true;
//
//                        Log.d("TAG", "onRequestPermissionsResult: 2");
//
//                        new Handler().postDelayed(new Runnable() {
//                            @Override
//                            public void run() {
//                                if (pd.isShowing()) {
//                                    pd.dismiss();
//                                }
//                            }
//                        }, TIME_INTERVAL);
//
//                    } else {
//                        Toast.makeText(getApplicationContext(),
//                                "Please turn on internet",
//                                Toast.LENGTH_LONG).show();
//                    }
//
//                } else {
//
//                    boolean dontAskAgain =
//                            !ActivityCompat.shouldShowRequestPermissionRationale(
//                                    this,
//                                    Manifest.permission.ACCESS_FINE_LOCATION);
//
//                    if (dontAskAgain) {
//
//                        new AlertDialog.Builder(this)
//                                .setTitle("Location Permission Required")
//                                .setMessage("Location permission is permanently denied. Please enable it from Settings.")
//                                .setCancelable(false)
//                                .setPositiveButton("Open Settings", (dialog, which) -> {
//
//                                    Intent intent = new Intent(
//                                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
//                                            Uri.fromParts("package",
//                                                    getPackageName(),
//                                                    null)
//                                    );
//                                    startActivity(intent);
//
//                                })
//                                .setNegativeButton("Cancel", null)
//                                .show();
//
//                    } else {
//
//                        // Normal Deny
//                        Toast.makeText(this,
//                                "Location permission denied",
//                                Toast.LENGTH_SHORT).show();
//
//                        // Agar dobara popup dikhana hai:
//                        requestPermissions(
//                                permsLocation,
//                                402
//                        );
//                    }
//
//                    Log.d("requestPermission:",
//                            "Permission not Granted");
//                }
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        try {

            if (grantResults.length < 2) {
                return;
            }

            ACCESS_COARSE_LOCATION =
                    grantResults[0] == PackageManager.PERMISSION_GRANTED;

            ACCESS_FINE_LOCATION =
                    grantResults[1] == PackageManager.PERMISSION_GRANTED;

            if (requestCode == 401) {

                if (ACCESS_FINE_LOCATION && ACCESS_COARSE_LOCATION) {

                    if (NetUtils.checkConnection(getApplicationContext())) {

                        gpsTracker.checkLocationSettings();
                        flagCanUpdateLocation = true;

                    } else {
                        Toast.makeText(getApplicationContext(),
                                "Please turn on internet",
                                Toast.LENGTH_LONG).show();
                    }

                } else {

                    Toast.makeText(this,
                            "Location permission denied",
                            Toast.LENGTH_SHORT).show();
                }
            }

            else if (requestCode == 402) {

                if (ACCESS_FINE_LOCATION && ACCESS_COARSE_LOCATION) {

                    if (NetUtils.checkConnection(getApplicationContext())) {

                        pd.show();
                        gpsTracker.checkLocationSettings();
                        flagCanUpdatePunchLocation = true;

                        Log.d("TAG", "onRequestPermissionsResult: 402");

                        new Handler().postDelayed(() -> {
                            if (pd.isShowing()) {
                                pd.dismiss();
                            }
                        }, TIME_INTERVAL);

                    } else {

                        Toast.makeText(getApplicationContext(),
                                "Please turn on internet",
                                Toast.LENGTH_LONG).show();
                    }

                } else {

                    boolean showRationale =
                            ActivityCompat.shouldShowRequestPermissionRationale(
                                    this,
                                    Manifest.permission.ACCESS_FINE_LOCATION);

                    if (!showRationale) {

                        new AlertDialog.Builder(this)
                                .setTitle("Location Permission Required")
                                .setMessage("Location permission is permanently denied. Please enable it from Settings.")
                                .setCancelable(false)
                                .setPositiveButton("Open Settings", (dialog, which) -> {

                                    Intent intent = new Intent(
                                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                            Uri.fromParts(
                                                    "package",
                                                    getPackageName(),
                                                    null
                                            )
                                    );

                                    startActivity(intent);

                                })
                                .setNegativeButton("Cancel", null)
                                .show();

                    } else {

                        Toast.makeText(this,
                                "Location permission denied",
                                Toast.LENGTH_SHORT).show();

                        // Yaha dobara request mat karo,
                        // user button click kare tab hi request karo.
                    }

                    Log.d("requestPermission",
                            "Permission not granted");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    // Full capture image Show
    public void imageview(View v) {
        Log.d("full image", "check");
        loadPhoto(captureImage);
    }

    public void imageview6(View v) {
        Log.d("full image", "check");
//        loadPhoto(other_imageView);
    }

    public void imageview1(View v) {
        Log.d("full image", "check");
        loadPhoto(captureImage1);
    }

    public void imageview2(View v) {
        Log.d("full image", "check");
        loadPhoto(captureImage2);
    }

    public void imageview3() {
        Log.d("full image", "check");
        loadPhoto(serialNumberSRCIV);
    }

    /*@Override
    public boolean onLongClick(View v) {
        switch (v.getId()) {

            case R.id.imageView2: {

                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setMessage("Do you want to delete this Picture ?").setCancelable(false).setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        bp = null;
                        captureImage.setImageBitmap(bp);
                        img_as1 = bp;
                        Toast.makeText(getApplicationContext(), "PICTURE DELETED", Toast.LENGTH_SHORT).show();
                    }
                }).setNegativeButton("No", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        // Action for 'NO' Button
                        dialog.cancel();
                    }
                });
                AlertDialog alert = builder.create();
                // Setting the title manually
                alert.setTitle(getString(R.string.app_name));
                alert.show();
                return true;
            }

            case R.id.imageView4: {

                AlertDialog.Builder builder = new AlertDialog.Builder(this);

                builder.setMessage("Do you want to delete this Picture ?").setCancelable(false).setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        bp1 = null;
                        captureImage1.setImageBitmap(bp1);
                        img_as2 = null;
                        Toast.makeText(getApplicationContext(), "PICTURE DELETED", Toast.LENGTH_SHORT).show();

                    }
                }).setNegativeButton("No", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        // Action for 'NO' Button
                        dialog.cancel();
                    }
                });

                AlertDialog alert = builder.create();
                // Setting the title manually
                alert.setTitle(getString(R.string.app_name));
                alert.show();
                return true;
            }

            case R.id.imageView6: {

                AlertDialog.Builder builder = new AlertDialog.Builder(this);

                builder.setMessage("Do you want to delete this Picture ?").setCancelable(false).setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        bp2 = null;
                        captureImage2.setImageBitmap(bp2);
                        img_as3 = null;
                        Toast.makeText(getApplicationContext(), "PICTURE DELETED", Toast.LENGTH_SHORT).show();
                    }
                }).setNegativeButton("No", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        // Action for 'NO' Button
                        dialog.cancel();
                    }
                });
                AlertDialog alert = builder.create();
                // Setting the title manually
                alert.setTitle(getString(R.string.app_name));
                alert.show();
                return true;
            }
            case R.id.other_imageView: {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);

                builder.setMessage("Do you want to delete this Picture ?")
                        .setCancelable(false).setPositiveButton("Yes", (dialog, id) -> {
                            bp6 = null;
                            other_imageView.setImageBitmap(bp6);
                            img_other = null;
                            Toast.makeText(getApplicationContext(), "PICTURE DELETED", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("No", (dialog, id) -> {
                            dialog.cancel();
                        });

                AlertDialog alert = builder.create();
                alert.setTitle(getString(R.string.app_name));
                alert.show();

                return true;
            }

        }

        return true;
    }*/

    @Override
    public boolean onLongClick(View v) {
        int id = v.getId();

        if (id == R.id.imageView2) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setMessage("Do you want to delete this Picture ?")
                    .setCancelable(false)
                    .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            bp = null;
                            captureImage.setImageBitmap(bp);
                            img_as1 = bp;
                            Toast.makeText(getApplicationContext(), "PICTURE DELETED", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("No", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.cancel();
                        }
                    });
            AlertDialog alert = builder.create();
            alert.setTitle(getString(R.string.app_name));
            alert.show();
            return true;

        } else if (id == R.id.imageView4) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setMessage("Do you want to delete this Picture ?")
                    .setCancelable(false)
                    .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            bp1 = null;
                            captureImage1.setImageBitmap(bp1);
                            img_as2 = null;
                            Toast.makeText(getApplicationContext(), "PICTURE DELETED", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("No", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.cancel();
                        }
                    });
            AlertDialog alert = builder.create();
            alert.setTitle(getString(R.string.app_name));
            alert.show();
            return true;

        } else if (id == R.id.imageView6) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setMessage("Do you want to delete this Picture ?")
                    .setCancelable(false)
                    .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            bp2 = null;
                            captureImage2.setImageBitmap(bp2);
                            img_as3 = null;
                            Toast.makeText(getApplicationContext(), "PICTURE DELETED", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("No", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.cancel();
                        }
                    });
            AlertDialog alert = builder.create();
            alert.setTitle(getString(R.string.app_name));
            alert.show();
            return true;

        }

        return true;
    }


    @Override
    public void onExecuted(final Location location) {

        if (canGetLocation) {

            canGetLocation = false;

            pd.dismiss();

            lat = location.getLatitude();
            lon = location.getLongitude();


            //reverseGeocode(lat, lon);
            //revGeocode(location);

        }


    }

    public void onFailed(int failCode) {
        if (pd != null && pd.isShowing()) {
            pd.dismiss();
            Toast.makeText(this, "Unable to get location please try later: failCode="+failCode, Toast.LENGTH_SHORT).show();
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

                Geocoder geocoder = new Geocoder(LithiumEdit.this, Locale.getDefault());

                if (Geocoder.isPresent()) {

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
                        Log.d("location:", "error");
                    }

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
                if (finalAdd != null && !"".equalsIgnoreCase(finalAdd.trim())) jobLocationStringPunch = finalAdd;
                getTimePunch();
            }

        }.execute();
    }

    private void reverseGeocodePunch(final double lat, final double longi) {

        RequestQueue queue = Volley.newRequestQueue(this);

        String url = "https://maps.googleapis.com/maps/api/geocode/json?latlng=" + lat + "," + longi + "&key=AIzaSyDLkvmH6Ux8dBGErwDUFFzPDVWz35qo9AI";

        new Handler().post(new Runnable() {
            @Override
            public void run() {
                if (pd.isShowing()) {
                    pd.dismiss();
                }
                pd.show();
            }
        });

        JsonObjectRequest js = new JsonObjectRequest(url, response -> {
            if (pd != null && pd.isShowing()) {
                pd.dismiss();
            }
            try {
                parseJSONPunch(response);
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(LithiumEdit.this, "unable to get location please try later", Toast.LENGTH_SHORT).show();
            }
        }, error -> {

            try {

                if (pd != null && pd.isShowing()) {
                    pd.dismiss();
                }
                Toast.makeText(LithiumEdit.this, "unable to get location please try later", Toast.LENGTH_SHORT).show();

            } catch (Exception e) {
                e.printStackTrace();
            }

        });
        queue.getCache().clear();
        queue.add(js);
    }

    private void parseJSONPunch(JSONObject response) throws JSONException {
        Log.d("TAG", "parseJSONPunch: " + response);
        String status = response.getString("status");

        if (status.equalsIgnoreCase("OK")) {

            JSONArray js = response.getJSONArray("results");
            JSONObject jss = js.getJSONObject(0);
            jobLocationStringPunch = jss.getString("formatted_address");
            getTimePunch();
        } else {
            Toast.makeText(LithiumEdit.this, "unable to get location please try later", Toast.LENGTH_SHORT).show();
        }
    }

    private void getTimePunch() {

        RequestQueue queue = Volley.newRequestQueue(LithiumEdit.this);

        String url = BASE_URL+WebApi.GET_SERVER_DATETIME;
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

                    if(Utils.isTimeBetweenTwoTime("22:45:00", "00:15:00", js1.getString("server_time"))) {

                        AlertDialog.Builder builder;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            builder = new AlertDialog.Builder(LithiumEdit.this, android.R.style.Theme_Material_Dialog_Alert);
                        } else {
                            builder = new AlertDialog.Builder(LithiumEdit.this);
                        }
                        builder.setTitle("Can not edit.").setCancelable(false).setMessage("Current time lies between 10:45 PM to 12:15 AM. Please try after some time.").setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                // continue with delete
                                LithiumEdit.this.finish();
                            }
                        }).setNegativeButton(android.R.string.no, new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                LithiumEdit.this.finish();
                                // do nothing
                            }
                        }).setIcon(android.R.drawable.ic_dialog_alert).show();
                    }
                } catch (ParseException e) {
                    Log.d("TAG", "getTimePunch: " + e.getMessage());
                }

//                if(Utils.checkPunchInAllowed(punchLat,punchLon,customerLat,customerLng)){
//
//                    binding.punchIn.setEnabled(true);
//
//                    JSONArray jsonArray = new JSONArray();
//                    JSONObject jsonObject = new JSONObject();
//
//                    try {
//                        jsonObject.put("job_no", complaintMasterModel.getJob_no());
//                        jsonObject.put("eng_id", sharedPrefs.getEngId());
//                        jsonObject.put("punch_latitude", punchLat);
//                        jsonObject.put("punch_longitude", punchLon);
//                        jsonObject.put("punch_address", jobLocationStringPunch);
//                        jsonObject.put("punch_date", realTimePunchDate);
//                        jsonObject.put("punch_time", realTimePunchTime);
//
//                        jsonArray.put(jsonObject);
//
//                        postDataToSERVER(BASE_URL+WebApi.POST_PUNCH_DETAILS, "punchJSON", jsonArray.toString());
//
//                    }
//                    catch (Exception e) {
//
//                        Toast.makeText(PendingEdit.this, "unable to get location please try later", Toast.LENGTH_SHORT).show();
//                    }
//                }
//                else{
//                    binding.punchIn.setEnabled(false);
//
//                    new AlertDialog.Builder(PendingEdit.this)
//                            .setTitle("Out of Range")
//                            .setMessage("You must be within 2 km of the customer's location to punch in. You are currently "+ Math.round( Utils.distanceInMeters / 1000.0f)+" km away from the customer's location.")
//                            /*.setPositiveButton("Submit", (dialog, which) -> {
//                                // submit
//                            })*/
//                            .setNegativeButton("Ok", null)
//                            .show();
//                }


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

                    postDataToSERVER(BASE_URL+WebApi.POST_PUNCH_DETAILS, "punchJSON", jsonArray.toString());

                }
                catch (Exception e) {
                    Log.d("Responsess", "getTimePunch: " + e.getMessage());
                    Toast.makeText(LithiumEdit.this, "unable to get location please try later", Toast.LENGTH_SHORT).show();
                }


            } catch (JSONException e) {
                Log.d("Responsess", "getTimePunch: " + e.getMessage());
                Toast.makeText(LithiumEdit.this, "unable to get location please try later", Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            if (pd != null && pd.isShowing()) {
                pd.dismiss();
            }
            Log.d("Responsess: ", "Catch Error:"+error.getMessage() );
            Toast.makeText(LithiumEdit.this, "unable to get time please try later", Toast.LENGTH_SHORT).show();
        });
        queue.add(js);
        queue.getCache().clear();
    }

    private boolean getLatLngFromAddress() {

        Geocoder geocoder = new Geocoder(this, Locale.getDefault());

        try {

            List<Address> addresses = geocoder.getFromLocationName(binding.address1.getText().toString(), 1);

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


    public void postDataToSERVER(String API, final String key, final String body) {

        try {
            Log.d("Response: ", "PunchResponse:" + API + "&" + key + "=" + body);
            StringRequest strreq = new StringRequest(Request.Method.POST, API, Response -> {
                try {
                    Log.d("Response: ", "Punch Support Response : " + Response);
                    pDialog.dismiss();
                    JSONArray jsonArray = new JSONArray(Response);
                    dataSyncService.getMethod(BASE_URL+WebApi.getJobDetailsNew + job1, 0);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }, error -> {
                error.printStackTrace();
                pDialog.dismiss();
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
            }) {
                @Override
                public Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<>();
                    params.put(key, body);

                    Log.d("TAG", "getParamsTraining: " + body);
                    Log.d("TAG", "getParamsTraining2: " + params);

                    return params;
                }
            };
            int socketTimeout = 100000;
            RetryPolicy policy = new DefaultRetryPolicy(socketTimeout, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
            strreq.setRetryPolicy(policy);
            requestQueue.add(strreq);
        } catch (Exception e) {
            e.printStackTrace();
            pDialog.dismiss();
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

                Geocoder geocoder = new Geocoder(LithiumEdit.this, Locale.getDefault());

                if (Geocoder.isPresent()) {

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

        String url = "https://maps.googleapis.com/maps/api/geocode/json?latlng=" + lat + "," + longi + "&key=AIzaSyDLkvmH6Ux8dBGErwDUFFzPDVWz35qo9AI";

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
                    Toast.makeText(LithiumEdit.this, "unable to get location please try later", Toast.LENGTH_SHORT).show();
                }
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {

                try {

                    if (pd != null && pd.isShowing()) {
                        pd.dismiss();
                    }
                    Toast.makeText(LithiumEdit.this, "unable to get location please try later", Toast.LENGTH_SHORT).show();

                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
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
            Toast.makeText(LithiumEdit.this, "unable to get location please try later", Toast.LENGTH_SHORT).show();
        }
    }

    private void getTime() {

        RequestQueue queue = Volley.newRequestQueue(this);

        String url =BASE_URL+WebApi.GET_SERVER_DATETIME;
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
                            builder = new AlertDialog.Builder(LithiumEdit.this, android.R.style.Theme_Material_Dialog_Alert);
                        } else {
                            builder = new AlertDialog.Builder(LithiumEdit.this);
                        }
                        builder.setTitle("Can not edit.").setCancelable(false).setMessage("Current time lies between 10:45 PM to 12:15 AM. Please try after some time.").setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                // continue with delete
                                LithiumEdit.this.finish();
                            }
                        }).setNegativeButton(android.R.string.no, new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                LithiumEdit.this.finish();
                                // do nothing
                            }
                        }).setIcon(android.R.drawable.ic_dialog_alert).show();
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                realTime.setText(realTimeStr);
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(LithiumEdit.this, "unable to get location please try later", Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            if (pd != null && pd.isShowing()) {
                pd.dismiss();
            }
            Toast.makeText(LithiumEdit.this, "unable to get time please try later", Toast.LENGTH_SHORT).show();
        });
        queue.add(js);
        queue.getCache().clear();
    }

  /*  @Override
    public void onClickScan() {
        scanBarcode();
    }

    @Override
    public void setSerialNumberImgMandatory(boolean isMandatory) {
        this.flagSerialNumberImageMandatory = isMandatory;
    }

    @Override
    public void onReturnValue(ContentValues contentValues, String serial) {

        mContentValues = contentValues;
        mSerialno = serialno;
        flagCanUpdate = true;

        if (contentValues != null) {
            srNo.setText(contentValues.getAsString("serial_no"));
            model.setText(contentValues.getAsString("model"));
            complaintMasterModel.setSerial_no(contentValues.getAsString("serial_no"));
            complaintMasterModel.setModelid(contentValues.getAsString("model_id"));
            complaintMasterModel.setModel(contentValues.getAsString("model"));
            Log.d("TAG", "onReturnValue: " + model.getText().toString());
            Log.d("TAG", "onReturnValue: " + contentValues.getAsString("model"));
            model_id = contentValues.getAsString("model_id");
            if (contentValues.getAsString("dop").equalsIgnoreCase("0000-00-00") || contentValues.getAsString("dop").equalsIgnoreCase("")) {
                dop = "0000-00-00";
                dopTextView.setText("0000-00-00");
            } else {
                dop = contentValues.getAsString("dop");
                dopTextView.setText(contentValues.getAsString("dop"));
            }
            complaintMasterModel.setDop(dop);
            if (!contentValues.getAsString("warranty_status").equalsIgnoreCase("")) {
                war_st_st = contentValues.getAsString("warranty_status");
                warr_st.setText(contentValues.getAsString("warranty_status"));
                complaintMasterModel.setWarranty_status(contentValues.getAsString("warranty_status"));
            }
            if (contentValues.getAsString("warranty_status").equalsIgnoreCase("IN")) {
                warranty_void_layout.setVisibility(VISIBLE);
                warranty_void_Spinner.setSelection(0);
            } else {
                warranty_void_layout.setVisibility(GONE);
                warranty_void_Spinner.setSelection(0);
            }
            Toast.makeText(this, "SerialUpdate", Toast.LENGTH_SHORT).show();
        }

        getStock(model_id);
        //repairStatusSpinner.setSelection(0);
       // viewModel.getEngWiseInventoryStock(sharedPrefs.getEngId(),model_id, job1,srNo.getText().toString());
        dataSyncService.getMethod(BASE_URL+WebApi.GET_PART + model_id+"&eng_id="+sharedPrefs.getEngId(), 15);

    }*/

    @Override
    public void onPartChargeCalculated(double partCharges) {

        mPartCharges = partCharges;
        partChargeTextView.setText("" + String.format("%.2f", mPartCharges));
        Log.d("TAG", "onPartChargeCalculated: " + mPartCharges);
    }

    public String getCurrentDate() {

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat mdformat = new SimpleDateFormat("yyyy-MM-dd");
        return mdformat.format(calendar.getTime());
    }


    @Override
    public void onAPIResponse(int apiNumber, JSONArray response) {

        if (apiNumber == 0|| apiNumber==1212) {
            parseJobDetail(response);
        }
        if (apiNumber == 15) {
            Log.d("TAG", "onAPIResponsePartMaster: " + response);
            updatePartMAster(response);
        }
        if (apiNumber == 1) {
            updateRequestReason(response);
        }
        if (apiNumber == 2) {
            updateCloseReason(response);
        }
        if (apiNumber == 4) {
            updateModelMaster(response);
        }
        if (apiNumber == 5) {
            Log.d("TAG", "onAPIResponse: Cancel" + response);
            updateCancelMAster(response);
        }
        if (apiNumber == 8) {
            Log.d("TAG", "onAPIResponseReasonMaster: " + response);
            updateReasonMAster(response);
        }
        if (apiNumber == 9) {
            Log.d("TAG", "onAPIResponse: " + apiNumber);
            updateSolutionMAster(response);
        }
        if (apiNumber == 10) {
            Log.d("TAG", "onAPIResponse: " + apiNumber);
            updateVocMAster(response);
        }
        if (apiNumber == 6) {
            //updateStockMaster(response);
        }
        if (apiNumber == 11) {
            Log.d("TAG", "onAPIResponseClosedSave: " + response);
        }
        if (apiNumber == 12) {
            Log.d("TAG", "onAPIResponseImg: " + response);
        }
        if (apiNumber == 16) {
            initRepairStatus(response);
        }
        if (apiNumber == 17) {
            parsePartSerialListResponse(response.toString());
        }
        if (apiNumber == 18) {
            parseWarrantyReasonResponse(response.toString());
        }
        if (apiNumber == 19) {
            parsePayLinkResponse(response);
        }
        if (apiNumber == 20) {
            parseElectricFailResponse(response.toString());
        }
        if (apiNumber == 21) {
            batteryBrandList(response);
        }
        if (apiNumber == 22) {
            updateAlterPart(response);
        }
        if (apiNumber == 35) {
            parsegetServicesCharge(response.toString());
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
            // TODO Auto-generated catch block
            e.printStackTrace();
        }


        ArrayAdapter<String> electricFailureAdapter = new ArrayAdapter<String>(this, R.layout.spinnertext, electricFailureInHrsList);

        electricFailureAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        electricFailureInHrsSpinner.setAdapter(electricFailureAdapter);
        /*if (complaintMaster.getElectric_fail_hrs().length() > 0) {
            electricFailureInHrsSpinner.setSelection(position);
        }*/
    }

    private void parsePayLinkResponse(JSONArray arr) {
        Log.d("TAG", "parsePayLinkResponse: " + arr);
        if (arr.length() > 0) {
            // pd.dismiss();
            try {
                if (arr.length() != 0) {
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = (JSONObject) arr.get(i);
                        String respStatus = obj.has("respStatus") ? obj.get("respStatus").toString() : "";
                        String respCode = obj.has("respCode") ? obj.get("respCode").toString() : "";

                        if (respCode.equals("200") && respStatus.equalsIgnoreCase("SUCCESS")) {
                            timer();
                        }
                    }
                }
            } catch (JSONException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                Toast.makeText(LithiumEdit.this, "Response Json Error" + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void timer() {

        if (countDownTimer == null) {
            //Check validation over edittext
            //On finish change timer text

            int noOfMinutes = 1 * 45 * 1000;//Convert minutes into milliseco
            startTimer(noOfMinutes);//start countdown

        } else {
            //Else stop timer and change text
            stopCountdown();
        }

    }

    private void stopCountdown() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
    }

    private void startTimer(int noOfMinutes) {
        countDownTimer = new CountDownTimer(noOfMinutes, 1000) {
            public void onTick(long millisUntilFinished) {
                long millis = millisUntilFinished;
                //Convert milliseconds into hour,minute and seconds
                String hms = String.format("%02d:%02d:%02d", TimeUnit.MILLISECONDS.toHours(millis), TimeUnit.MILLISECONDS.toMinutes(millis) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(millis)), TimeUnit.MILLISECONDS.toSeconds(millis) - TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(millis)));
                sendPayLinkBtn.setVisibility(GONE);
                // tv_text.setVisibility(View.GONE);
                tv_timer.setVisibility(VISIBLE);
                tv_timer.setText(hms);//set text
            }

            public void onFinish() {

                // sendPayLinkBtn.setVisibility(VISIBLE); @kajal
                sendPayLinkBtn.setVisibility(GONE);
                tv_timer.setVisibility(GONE);
                countDownTimer = null;//set CountDownTimer to null
                // startTimer.setText(getString(R.string.start_timer));//Change button text
            }
        }.start();
    }

    private void updateModelMaster(JSONArray arr) {

        if (arr.length() > 0) {
            mModelMasterArrList.clear();
            try {
                if (arr.length() != 0) {
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = (JSONObject) arr.get(i);
                        ModelMaster paymentModeModel = new ModelMaster();
                        paymentModeModel.setModel(obj.has("model") ? obj.get("model").toString() : "");
                        paymentModeModel.setModelid(obj.has("modelid") ? obj.get("modelid").toString() : "");
                        paymentModeModel.setProductid(obj.has("productid") ? obj.get("productid").toString() : "");
                        paymentModeModel.setServicecost(obj.has("servicecost") ? obj.get("servicecost").toString() : "");
                        mModelMasterArrList.add(paymentModeModel);
                    }
                    for (ModelMaster modelMaster : mModelMasterArrList) {
                        if (modelMaster.getModelid().equals(modelid)) {
                            serviceChargeEditText.setText(modelMaster.getServicecost());
                        }
                    }
                }
            } catch (JSONException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                Toast.makeText(LithiumEdit.this, "Response Json Error" + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }

    }

    private void updateCloseReason(JSONArray response) {

        mCloseReasonList.clear();
        RequestReasonModel requestReasonModel = new RequestReasonModel();
        requestReasonModel.setReason("Please Select");
        mCloseReasonList.add(requestReasonModel);
        if (response.length() > 0) {
            if (response.length() != 0) {
                for (int i = 0; i < response.length(); i++) {
                    try {
                        JSONObject jsonObject = response.getJSONObject(i);
                        RequestReasonModel model = new RequestReasonModel();
                        model.setReason(jsonObject.has("reason") ? jsonObject.getString("reason") : "");
                        model.setId(jsonObject.has("_id") ? jsonObject.getString("_id") : "");
                        mCloseReasonList.add(model);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
                ArrayAdapter<RequestReasonModel> repairCodeSpinnerAdapter = new ArrayAdapter<RequestReasonModel>(this, R.layout.spinnertext1, mCloseReasonList);
                closeReasonSpinner.setAdapter(repairCodeSpinnerAdapter);
                repairCodeSpinnerAdapter.setDropDownViewResource(R.layout.spinnertext);

                requestForSpinner.setOnItemSelectedListener(new OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                        if (i != 0) {
                            RequestReasonModel model1 = (RequestReasonModel) closeReasonSpinner.getSelectedItem();
                            closeReasonSelectedId = model1.getId();
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {

                    }
                });
            }
        }

    }

    private void updateRequestReason(JSONArray response) {

        mRequestForReasonList.clear();
        RequestReasonModel requestReasonModel = new RequestReasonModel();
        requestReasonModel.setReason("Please Select");
        mRequestForReasonList.add(requestReasonModel);
        if (response.length() > 0) {
            if (response.length() != 0) {
                for (int i = 0; i < response.length(); i++) {
                    try {
                        JSONObject jsonObject = response.getJSONObject(i);
                        RequestReasonModel model = new RequestReasonModel();
                        model.setReason(jsonObject.has("reason") ? jsonObject.getString("reason") : "");
                        model.setId(jsonObject.has("id") ? jsonObject.getString("id") : "");
                        mRequestForReasonList.add(model);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }
                ArrayAdapter<RequestReasonModel> repairCodeSpinnerAdapter = new ArrayAdapter<RequestReasonModel>(this, R.layout.spinnertext1, mRequestForReasonList);
                requestForSpinner.setAdapter(repairCodeSpinnerAdapter);
                repairCodeSpinnerAdapter.setDropDownViewResource(R.layout.spinnertext);
                requestForSpinner.setOnItemSelectedListener(new OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                        if (i != 0) {
                            RequestReasonModel model1 = (RequestReasonModel) requestForSpinner.getSelectedItem();
                            requestReasonSelectedId = model1.getId();
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {

                    }
                });
            }
        }
    }
    private void parsePartSerialListResponse(String response) {
        if (!response.isEmpty()) {
            try {
                JSONArray jsonArray = new JSONArray(response);
                partSerailList = new ArrayList<>();
                if (jsonArray.length() != 0) {
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject obj = (JSONObject) jsonArray.get(i);
                        SerialPartModel serialPartModel = new SerialPartModel();
                        serialPartModel.setSerialNo(obj.getString("serial_no"));
                        serialPartModel.setSerialPartCode(obj.getString("partcode"));
                        partSerailList.add(serialPartModel);
                    }
                }
                partSerailList.add(0, new SerialPartModel("Please Select Serial No.", ""));
                ArrayAdapter<SerialPartModel> partSerialAdapter = new ArrayAdapter<>(LithiumEdit.this, R.layout.spinnertext1, partSerailList);
                partSerialAdapter.setDropDownViewResource(R.layout.spinnertext);
                serialSpinner.setAdapter(partSerialAdapter);
                serialSpinner.setOnItemSelectedListener(new OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                        if (i != 0) {
                            serialSpinnerSelectedValue = serialSpinner.getSelectedItem().toString();
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {

                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    public void parsegetServicesCharge(String response) {

        try {
            JSONArray jsonArray = new JSONArray(response);
            if (jsonArray.length() != 0) {
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = (JSONObject) jsonArray.get(i);

                    // service_charge = obj.has("servicecharge") ? obj.getString("servicecharge") : "0.0";

                    /* @kajal_deleted - tesst("");*/
                    serviceChargeValidation();

                }
            }
        } catch (Exception e) {
            Log.d("TAG", "parsegetServicesCharge: "+e.getMessage());
        }
    }

    public void parseWarrantyReasonResponse(String response) {

        try {
            JSONArray jsonArray = new JSONArray(response);
            warrantyReasonList = new ArrayList<>();
            warrantyReasonList.add("Please Select");
            if (jsonArray.length() != 0) {
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = (JSONObject) jsonArray.get(i);
                    warrantyReasonList.add(obj.getString("reason"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        ArrayAdapter warrantyReasonAdapter = new ArrayAdapter(this, R.layout.spinnertext1, warrantyReasonList);
        warrantyReasonAdapter.setDropDownViewResource(R.layout.spinnertext);
        warranty_void_reason_Spinner.setAdapter(warrantyReasonAdapter);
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

        viewModel.getPhysicalCondition();
        viewModel.getCellCondition();
        viewModel.getBMSCondition();
        viewModel.getInternalCondition();

        if (jsonArray.length() > 0) {
            Constant.customerDetailsUpdated2 = false;

            for (int i = 0; i < jsonArray.length(); i++) {
                try {
                    JSONObject obj = (JSONObject) jsonArray.get(i);

                    complaintMasterModel = new ComplaintMasterModelLithium();

                    complaintMasterModel.setName(obj.getString("name"));

                    complaintMasterModel.setAddress1(obj.getString("address1"));

                    complaintMasterModel.setPincode(obj.getString("pincode"));

                    complaintMasterModel.setCity(obj.getString("city"));

                    complaintMasterModel.setState(obj.getString("state"));

                    String hdfcPay = obj.has("hdfc_order_pay_flag")&& !obj.isNull("hdfc_order_pay_flag")?obj.getString("hdfc_order_pay_flag"):"";

                    complaintMasterModel.setHDFCPaymentFlag(hdfcPay.equalsIgnoreCase("True")?true:false);

                    complaintMasterModel.setContact_no(obj.getString("contact_no"));

                    complaintMasterModel.setAlternate_contact(obj.getString("alternate_contact"));

                    complaintMasterModel.setResidence_number(obj.getString("residence_number"));

                    complaintMasterModel.setSerial_validate(obj.has("serial_validate") && !obj.isNull("serial_validate")? obj.getString("serial_validate") : "");

                    complaintMasterModel.setSr_validate_status(obj.has("sr_validate_status") && !obj.isNull("sr_validate_status") ? obj.getString("sr_validate_status") : "");

                    complaintMasterModel.setGst_no(obj.has("gst_no") && !obj.isNull("gst_no")? obj.getString("gst_no") : "");

                    complaintMasterModel.setApp_special_action(obj.has("app_special_action") ? obj.get("app_special_action").toString() :"");

                    GST_No = obj.has("gst_no") && !obj.isNull("gst_no") ? obj.getString("gst_no") : "";

                    complaintMasterModel.setCust_id(obj.getString("cust_id"));

                    complaintMasterModel.setJob_no(obj.getString("job_no"));

                    complaintMasterModel.setSr_img_path(obj.getString("sr_img_path"));

                    complaintMasterModel.setOpen_date(obj.getString("open_date"));

                    complaintMasterModel.setSerial_no(obj.getString("serial_no"));

                    complaintMasterModel.setCust_city(obj.getString("cust_city"));
                    complaintMasterModel.setCust_state(obj.getString("cust_state"));
                    complaintMasterModel.setTop_lid(obj.getString("top_lid"));
                    complaintMasterModel.setWater_level(obj.getString("water_level"));
                    complaintMasterModel.setContainter(obj.getString("containter"));
                    complaintMasterModel.setTerminal(obj.getString("terminal"));

                    complaintMasterModel.setJob_cash_handle_charg(obj.has("job_cash_handle_charg") && !obj.isNull("job_cash_handle_charg") ? obj.getString("job_cash_handle_charg") : "");
                    complaintMasterModel.setCard_charges(obj.has("card_charges") && !obj.isNull("card_charges") ? obj.getString("card_charges") : "");
                    complaintMasterModel.setJob_mode_of_payment(obj.has("job_mode_of_payment") && !obj.isNull("job_mode_of_payment") ? obj.getString("job_mode_of_payment") : "");

                    complaintMasterModel.setAmc_expiry_date(obj.getString("amc_expiry_date"));
                    complaintMasterModel.setScan_flag(obj.has("scan_flag") ? obj.getString("scan_flag") : "");

                    if(viewModel.isWMSBuild()) {
                        oldSerialScanned = viewModel.updateOldSerialScanFlag(complaintMasterModel.getScan_flag());
                    }

                    complaintMasterModel.setAmcid(obj.getString("amcid"));

                    complaintMasterModel.setProblem_detail(obj.getString("problem_detail"));

                    complaintMasterModel.setWarranty_status(obj.getString("warranty_status"));

                    complaintMasterModel.setModel(obj.getString("model"));

                    complaintMasterModel.setFrt_flag(obj.getString("frt_flag"));

                    complaintMasterModel.setUse_alt_no(obj.has("use_alt_no") ? obj.getString("use_alt_no") : "");

                    complaintMasterModel.setProduct(obj.getString("product_name"));

                    complaintMasterModel.setProduct_id(obj.getString("product_id"));

                    complaintMasterModel.setStatus(obj.getString("repair_status"));

                    complaintMasterModel.setServiceCharge(obj.has("service_charge") ?obj.getString("service_charge") : "");

                    complaintMasterModel.setService_charge_ext(obj.has("service_charge_ext") && !obj.isNull("service_charge_ext") ?obj.getString("service_charge_ext") : "");
                    complaintMasterModel.setLoad_in_wtt(obj.has("load_in_wtt") ? obj.getString("load_in_wtt") : "");
                    complaintMasterModel.setProduct_id(obj.getString("product_id"));
                    complaintMasterModel.setDop(obj.getString("dop"));

                    complaintMasterModel.setScm(obj.getString("scm"));

                    complaintMasterModel.setScm2(obj.getString("scm2"));

                    complaintMasterModel.setScm3(obj.getString("scm3"));

                    complaintMasterModel.setQuot_flag(obj.getString("quot_flag"));

                    complaintMasterModel.setQuot_no(obj.getString("quot_no"));

                    complaintMasterModel.setAppr_discount_per(obj.getString("appr_discount_per"));

                    complaintMasterModel.setAllow_serial_change(obj.has("allow_serial_change") && !obj.isNull("allow_serial_change")? obj.getBoolean("allow_serial_change") : false);

                    complaintMasterModel.setUnhapppy_code(obj.getString("unhapppy_code"));

                    complaintMasterModel.setComplaint_remark(obj.getString("complaint_remark"));

                    complaintMasterModel.setModelid(obj.getString("modelid"));

                    complaintMasterModel.setSr_appr_jobwise(obj.has("sr_appr_jobwise") && !obj.isNull("sr_appr_jobwise")? obj.getString("sr_appr_jobwise") : "");

                    complaintMasterModel.setInv_img_path(obj.has("inv_img_path") && !obj.isNull("inv_img_path") ? obj.getString("inv_img_path") : "");

                    complaintMasterModel.setPrd_img_path(obj.has("prd_img_path") && !obj.isNull("prd_img_path")? obj.getString("prd_img_path") : "");

                    complaintMasterModel.setSr_appr_reject(obj.has("sr_appr_reject") && !obj.isNull("sr_appr_reject")? obj.getString("sr_appr_reject") : "");

                    complaintMasterModel.setCharger_installed(obj.has("charger_installed") ? obj.getString("charger_installed") : "");
                    complaintMasterModel.setProduct_used_in(obj.has("product_used_in") ? obj.getString("product_used_in") : "");
                    complaintMasterModel.setNon_recommended(obj.has("non_recommended") ? obj.getString("non_recommended") : "");
                    complaintMasterModel.setCharger_removed(obj.has("charger_removed") ? obj.getString("charger_removed") : "");
                    complaintMasterModel.setLoad_in_wtt(obj.has("load_in_wtt") ? obj.getString("load_in_wtt") : "");
                    complaintMasterModel.setCharger_install_date(obj.has("charger_installed_date") ? obj.getString("charger_installed_date") : "");
                    complaintMasterModel.setCharger_install_time(obj.has("charger_installed_time") ? obj.getString("charger_installed_time") : "");
                    complaintMasterModel.setCust_gst(obj.has("cust_gst") && !obj.isNull("cust_gst")? obj.getString("cust_gst") : "");

                    complaintMasterModel.setAmc_flag(obj.has("amc_flag") && !obj.isNull("amc_flag") ? obj.getString("amc_flag") : "");

                    complaintMasterModel.setSr_prd_reg_type(obj.has("sr_prd_reg_type") && !obj.isNull("sr_prd_reg_type")? obj.getString("sr_prd_reg_type") : "");

                    complaintMasterModel.setProduct_name(obj.has("product_name") && !obj.isNull("product_name") ? obj.getString("product_name") : "");

                    complaintMasterModel.setCustomer_type(obj.has("customer_type") && !obj.isNull("customer_type")  ? obj.getString("customer_type") : "");

                    complaintMasterModel.setEsti_status(obj.has("esti_status") && !obj.isNull("esti_status") ? obj.getString("esti_status") : "");

                    complaintMasterModel.setSold_unsold(obj.has("sold_unsold") && !obj.isNull("sold_unsold") ? obj.getString("sold_unsold") : "");

                    complaintMasterModel.setPro_upd_flag(obj.has("pro_upd_flag") && !obj.isNull("pro_upd_flag") ? obj.getString("pro_upd_flag") : "");

                    complaintMasterModel.setwarr_void(obj.has("warr_void") && !obj.isNull("warr_void") ? obj.getString("warr_void") : "");

                    complaintMasterModel.setvoid_reason(obj.has("void_reason") && !obj.isNull("void_reason") ? obj.getString("void_reason") : "");
                    complaintMasterModel.setInitial_btr(obj.has("initial_btr") ? obj.getString("initial_btr") : "");
                    complaintMasterModel.setInitial_btr_met_status(obj.has("initial_btr_met_status") ? obj.getString("initial_btr_met_status") : "");
                    complaintMasterModel.setTest_met(obj.has("test_met") ? obj.getString("test_met") : "");
                    complaintMasterModel.setFinal_btr(obj.has("final_btr") ? obj.getString("final_btr") : "");
                    complaintMasterModel.setComp_attend(obj.has("comp_attend") ? obj.getString("comp_attend") : "");
                    complaintMasterModel.setTemp(obj.has("temp") ? obj.getString("temp") : "");
                    complaintMasterModel.setPhysical_condition(obj.has("physical_condition") ? obj.getString("physical_condition") : "");

                    complaintMasterModel.setlithium_type(obj.has("lithium_type")? obj.getString("lithium_type"):"");

                    complaintMasterModel.setmode_of_payment(obj.has("mode_of_payment") ? obj.getString("mode_of_payment") : "");

                    complaintMasterModel.settransaction_no1(obj.has("transaction_no1") ? obj.getString("transaction_no1") : "");

                    complaintMasterModel.setRepair_status(obj.has("repair_status") ? obj.get("repair_status").toString() :"");

                    // complaintMasterModel.setTrioSerialDetailsInJsonArray(obj.has("trioserialdetails") ? obj.getJSONArray("trioserialdetails") : new JSONArray());

                    complaintMasterModel.setWhatsapp_no_flag(obj.has("whatsapp_no_flag") && !obj.isNull("whatsapp_no_flag") ? obj.getString("whatsapp_no_flag") : "");
                    complaintMasterModel.setWhatsapp_no(obj.has("whatsapp_no") && !obj.isNull("whatsapp_no") ? obj.getString("whatsapp_no") : "");

                    complaintMasterModel.setMotor_make(
                            obj.has("motor_make") && !obj.isNull("motor_make") ? obj.getString("motor_make") : "");

                    complaintMasterModel.setMotor_capacity(
                            obj.has("motor_capacity") && !obj.isNull("motor_capacity") ? obj.getString("motor_capacity") : "");

                    complaintMasterModel.setController_make(
                            obj.has("controller_make") && !obj.isNull("controller_make") ? obj.getString("controller_make") : "");

                    complaintMasterModel.setController_capacity(
                            obj.has("controller_capacity") && !obj.isNull("controller_capacity") ? obj.getString("controller_capacity") : "");

                    complaintMasterModel.setCharger_make(
                            obj.has("charger_make") && !obj.isNull("charger_make") ? obj.getString("charger_make") : "");

                    complaintMasterModel.setCharger_capacity(
                            obj.has("charger_capacity") && !obj.isNull("charger_capacity") ? obj.getString("charger_capacity") : "");

                    complaintMasterModel.setOem_name(
                            obj.has("oem_name") && !obj.isNull("oem_name") ? obj.getString("oem_name") : "");

                    complaintMasterModel.setOem_code(
                            obj.has("oem_code") && !obj.isNull("oem_code") ? obj.getString("oem_code") : "");

                    complaintMasterModel.setService_hub_name(
                            obj.has("service_hub_name") && !obj.isNull("service_hub_name") ? obj.getString("service_hub_name") : "");

                    complaintMasterModel.setService_hub_code(
                            obj.has("service_hub_code") && !obj.isNull("service_hub_code") ? obj.getString("service_hub_code") : "");

                    complaintMasterModel.setService_hub_city(
                            obj.has("service_hub_city") && !obj.isNull("service_hub_city") ? obj.getString("service_hub_city") : "");

                    complaintMasterModel.setCabinet(
                            obj.has("cabinet") && !obj.isNull("cabinet") ? obj.getString("cabinet") : "");

                    complaintMasterModel.setBezel(
                            obj.has("bezel") && !obj.isNull("bezel") ? obj.getString("bezel") : "");

                    complaintMasterModel.setTerminals(
                            obj.has("terminals") && !obj.isNull("terminals") ? obj.getString("terminals") : "");

                    complaintMasterModel.setOn_off_switch(
                            obj.has("on_off_switch") && !obj.isNull("on_off_switch") ? obj.getString("on_off_switch") : "");

                    complaintMasterModel.setDisplay(
                            obj.has("display") && !obj.isNull("display") ? obj.getString("display") : "");

                    complaintMasterModel.setMcb(
                            obj.has("mcb") && !obj.isNull("mcb") ? obj.getString("mcb") : "");

                    complaintMasterModel.setConnectors(
                            obj.has("connectors") && !obj.isNull("connectors") ? obj.getString("connectors") : "");

                    complaintMasterModel.setCommu_frc_cable(
                            obj.has("commu_frc_cable") && !obj.isNull("commu_frc_cable") ? obj.getString("commu_frc_cable") : "");

                    complaintMasterModel.setProduct_serial_no(
                            obj.has("product_serial_no") && !obj.isNull("product_serial_no") ? obj.getString("product_serial_no") : "");

                    complaintMasterModel.setInternal_condition(
                            obj.has("internal_condition") && !obj.isNull("internal_condition") ? obj.getString("internal_condition") : "");

                    complaintMasterModel.setCell_condition(
                            obj.has("cell_condition") && !obj.isNull("cell_condition") ? obj.getString("cell_condition") : "");

                    complaintMasterModel.setCondition_bms(
                            obj.has("condition_bms") && !obj.isNull("condition_bms") ? obj.getString("condition_bms") : "");

                    complaintMasterModel.setLed_indication(
                            obj.has("led_indication") && !obj.isNull("led_indication") ? obj.getString("led_indication") : "");

                    complaintMasterModel.setSoc_status(
                            obj.has("soc_status") && !obj.isNull("soc_status") ? obj.getString("soc_status") : "");

                    complaintMasterModel.setWarning(
                            obj.has("warning") && !obj.isNull("warning") ? obj.getString("warning") : "");
                    complaintMasterModel.setAllow_serial_start_with_z((!obj.has("allow_serial_start_with_z") || obj.isNull("allow_serial_start_with_z")) //&& !obj.isNull("allow_serial_change")
                            ? ""
                            : obj.getString("allow_serial_start_with_z")
                    );
                    complaintMasterModel.setInput_voltage(
                            obj.has("input_voltage") && !obj.isNull("input_voltage") ? obj.getString("input_voltage") : "");

                    complaintMasterModel.setOutput_voltage(
                            obj.has("output_voltage") && !obj.isNull("output_voltage") ? obj.getString("output_voltage") : "");
                    complaintMasterModel.setCell_welding(
                            obj.has("cell_welding") && !obj.isNull("cell_welding") ? obj.getString("cell_welding") : "");
                    complaintMasterModel.setTemp_sensor(
                            obj.has("temp_sensor") && !obj.isNull("temp_sensor") ? obj.getString("temp_sensor") : "");
                    complaintMasterModel.setVoltage_sensor(
                            obj.has("voltage_sensor") && !obj.isNull("voltage_sensor") ? obj.getString("voltage_sensor") : "");


                    String compAttend = complaintMasterModel.getComp_attend();

                    /*if ("19".equals(complaintMasterModel.getRepair_status())) {

                        binding.btnNextRepair.setText("Payment");
                        upiPayment();

                    } else {
                        binding.btnNextRepair.setText("Save");
                        binding.tabLayout.setOnTouchListener(null);
                    }
*/

                    if (compAttend != null && !compAttend.trim().isEmpty()) {

                        if (compAttend.equalsIgnoreCase("Customer")) {

                            binding.complaintAttentSpinner.setSelection(1);
                            binding.complaintAttentSpinner.setEnabled(false);

                            if (compAttend.equalsIgnoreCase("Customer")
                                    || "Sold".equalsIgnoreCase(complaintMasterModel.getSold_unsold())) {

                                binding.soldUnsoldSpinnner.setEnabled(false);
                                binding.soldUnsoldSpinnner.setSelection(1);
                            } else {
                                binding.soldUnsoldSpinnner.setEnabled(true);
                            }

                        } else if (compAttend.equalsIgnoreCase("Dealer")) {
                            binding.complaintAttentSpinner.setSelection(2);
                            binding.complaintAttentSpinner.setEnabled(false);

                        } else if (compAttend.equalsIgnoreCase("Distributor")) {
                            binding.complaintAttentSpinner.setSelection(3);
                            binding.complaintAttentSpinner.setEnabled(false);

                        } else if (compAttend.equalsIgnoreCase("Service Center")) {
                            binding.complaintAttentSpinner.setSelection(4);
                            binding.complaintAttentSpinner.setEnabled(false);
                        }
                    }

                    if(!complaintMasterModel.getSold_unsold().isEmpty()){

                        binding.soldUnsoldSpinnner.setEnabled(false);

                        if(complaintMasterModel.getSold_unsold().equalsIgnoreCase("Sold")){
                            binding.soldUnsoldSpinnner.setSelection(1);
                        }else{

                            binding.soldUnsoldSpinnner.setSelection(2);
                        }
                    }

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


                    if (complaintMasterModel.getwarr_void().equalsIgnoreCase("Y")) {
                        warranty_void_Spinner.setSelection(1);
                    } else if (complaintMasterModel.getwarr_void().equalsIgnoreCase("N")) {
                        warranty_void_Spinner.setSelection(2);
                    } else {
                        warranty_void_Spinner.setSelection(YNList.indexOf("Please Select"));
                    }

                    binding.NAME1.setText(complaintMasterModel.getName());
                    binding.address1.setText(complaintMasterModel.getAddress1());
                    binding.stateLayout.customerCity.setText(complaintMasterModel.getCust_city());
                    binding.customerCatgry.setText(complaintMasterModel.getCustomer_type());
                    binding.pincodeEd.setText(complaintMasterModel.getPincode());
                    binding.stateLayout.customerState.setText(complaintMasterModel.getCust_state());


                    if(complaintMasterModel.getHDFCPaymentFlag()){
                        binding.gstEd.setEnabled(false);
                        binding.gstConfirm.setEnabled(false);
                    }

                    viewModel.getPartnerType(complaintMasterModel.getPincode());


                    text_approveby.setText(obj.has("sr_appr_by") ? obj.getString("sr_appr_by") : "");
                    String rejection_reason=(obj.has("rejection_reason") ? obj.getString("rejection_reason") : "");
                    String rejection_datetime=(obj.has("rejection_reason_date_time") ? obj.getString("rejection_reason_date_time") : "");

                    binding.amcStatusTv.setText(complaintMasterModel.getAmc_flag().toString());

                    binding.quotationStatus.setText(complaintMasterModel.getEsti_status());
                    if(complaintMasterModel.getQuot_flag().equalsIgnoreCase("Y")){
                        viewModel.getQuotation(complaintMasterModel.getQuot_no());
                    }

                    if(complaintMasterModel.getAppr_discount_per().isEmpty() ){
                        binding.apprDiscountPerLty.setVisibility(GONE);
                    }else{
                        binding.apprDiscountPerLty.setVisibility(VISIBLE);
                        binding.apprDiscountPer.setText(complaintMasterModel.getAppr_discount_per());
                    }

                    findPincodeBtnVisibility();
                    viewModel.getPartnerType(complaintMasterModel.getPincode());

                    dataSyncService.getMethod(BASE_URL+WebApi.getRepairStatus + "repair", 16);
                    viewModel.getBillPartnerType(complaintMasterModel.getState());

                    if(complaintMasterModel.getSr_prd_reg_type().equalsIgnoreCase(getResources().getString(R.string.PapperlessWarrantyApproval))){
                        binding.otherImgEdit.setVisibility(VISIBLE);
                    }else{
                        binding.otherImgEdit.setVisibility(GONE);
                    }


                    frtValidation();

                    editNameVisabile();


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
                        rejection_lay.setVisibility(GONE);
                    }

                    if(!(obj.has("sr_appr_date_time")?obj.getString("sr_appr_date_time") : "").equalsIgnoreCase("")){
                        lytApprovalDataTime.setVisibility(VISIBLE);
                        sr_approval_time.setText(obj.getString("sr_appr_date_time"));
                    }
                    else{
                        lytApprovalDataTime.setVisibility(GONE);
                    }

                    if(!complaintMasterModel.getInv_img_path().isEmpty() || !complaintMasterModel.getPrd_img_path().isEmpty() ){
                        ltyProductInvoiceImages.setVisibility(VISIBLE);
                        Picasso.get()
                                .load("https://microtek.cancrm.in/" + complaintMasterModel.getInv_img_path())
                                .into(invoiceImageView);
                        Picasso.get()
                                .load("https://microtek.cancrm.in/" + complaintMasterModel.getPrd_img_path())
                                .into(productImageView);
                    }
                    else{
                        ltyProductInvoiceImages.setVisibility(GONE);
                    }

                    if(!complaintMasterModel.getSr_img_path().isEmpty()){
                        Picasso.get()
                                .load("https://microtek.cancrm.in/" + complaintMasterModel.getSr_img_path())
                                .into(serialNumberSRCIV);
                        flagSerialNumberImageMandatory=false;
                        serialNumberClickIV.setClickable(false);
                        imageView_serial_GL.setClickable(false);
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

                    if(!complaintMasterModel.getSr_img_path().isEmpty()){
                        Picasso.get()
                                .load("https://microtek.cancrm.in/" + complaintMasterModel.getSr_img_path())
                                .into(serialNumberSRCIV);
                        flagSerialNumberImageMandatory=false;
                        serialNumberClickIV.setClickable(false);
                        imageView_serial_GL.setClickable(false);
                    }
                    else {
                        serialNumberClickIV.setClickable(true);
                        imageView_serial_GL.setClickable(true);
                    }

                    binding.JOB.setText(complaintMasterModel.getJob_no());
                    call_processing_charges = obj.getString("call_processing_charges");
                    processing_partcode = obj.getString("processing_partcode");
                    complaintMasterModel.setPunch_time(obj.has("punch_time") ? obj.getString("punch_time") : "");
                    complaintMasterModel.setRepeatcount(obj.has("repeatcount") ? obj.getString("repeatcount") : "");
                    complaintMasterModel.setCall_type(obj.has("call_type") ? obj.getString("call_type") : "");
                    punchTime = complaintMasterModel.getPunch_time();
                    boolean SerialChange = obj.has("allow_serial_change") ? obj.getBoolean("allow_serial_change") : FALSE;

                    if(SerialChange) {
                        edit.setVisibility(VISIBLE);

                    } else {
                        edit.setVisibility(GONE);

                    }


                    if(isLithiumBuild()){
                        binding.whatsAppSpinnerLty2.setVisibility(VISIBLE);
                        initWhatsappSpinner();
                    }else{
                        binding.whatsAppSpinnerLty2.setVisibility(GONE);
                    }




                    productSaveFlag();
                    telephonicBtnValidation();
                    CustomerPunchFlag();
                    repeatcount = complaintMasterModel.getRepeatcount();

                    if ("".equalsIgnoreCase(complaintMasterModel.getPunch_time()) || "00:00:00".equalsIgnoreCase(complaintMasterModel.getPunch_time())) {

                        punchIn.setVisibility(VISIBLE);
                        punchInLayout.setVisibility(GONE);
//                        punchIn();

                        reject.setVisibility(VISIBLE);

                        SAVE.setVisibility(GONE);

                        preview_btn.setVisibility(GONE);

                        punch_in_layout.setVisibility(GONE);

                    } else {
                        punch_in_layout.setVisibility(VISIBLE);
                        preview_btn.setVisibility(GONE);

                        punchIn.setVisibility(GONE);
                        SAVE.setVisibility(GONE);

                        punchInLayout.setVisibility(GONE);
                        reject.setVisibility(GONE);
                    }

                    try{
                        if(!complaintMasterModel.getResidence_number().isEmpty()){
                            SpannableString content = new SpannableString(complaintMasterModel.getResidence_number());
                            content.setSpan(new UnderlineSpan(), 0, content.length(), 0);
                            binding.Phone2.setText(content);
                        }

                        if(!complaintMasterModel.getContact_no().isEmpty()){
                            SpannableString content1 = new SpannableString(complaintMasterModel.getContact_no());
                            content1.setSpan(new UnderlineSpan(), 0, content1.length(), 0);
                            txtcontact.setText(content1);
                        }
                    } catch (Exception e) {
                        Log.d("TTTTTTTTT",""+e.getMessage());
                    }
                    if(!complaintMasterModel.getLoad_in_wtt().isEmpty()){
                        binding.ltyChargerMet.tvLoadInWtt.setText(complaintMasterModel.getLoad_in_wtt());
                    }
                    else{

                        String productId = complaintMasterModel.getProduct_id();

                        if(!productId.isEmpty()){
                            if(productId.equals("50") || productId.equals("46")){
                                binding.ltyChargerMet.tvLoadInWtt.setText("400");
                            }else{
                                binding.ltyChargerMet.tvLoadInWtt.setText("200");
                            }
                        }
                    }

                    metValidation(CallBY.GET_JOB_DETAILS_CALLER);

                    getChargingBtnDetails();

                    srNo.setText(complaintMasterModel.getSerial_no());
                    prDtl.setText(complaintMasterModel.getProblem_detail());
                    String str = complaintMasterModel.getManufactured_expiry_date();
                    model.setText(complaintMasterModel.getModel());
                    product.setText(complaintMasterModel.getProduct());
                    model_id = complaintMasterModel.getModelid();

                    String engid =sharedPrefs.getEngId();
                    dataSyncService.getMethod(BASE_URL+WebApi.GET_PART+model_id+"&eng_id="+engid, 15);

                    viewModel.getModelValidation(complaintMasterModel.getSerial_no());

                    String warranty_end_date= obj.has("warranty_end_date") ? obj.getString("warranty_end_date") : "";

                    if(complaintMasterModel.getWarranty_status().equalsIgnoreCase("in")){
                        txt_warranty_end_date.setVisibility(VISIBLE);
                        if(!warranty_end_date.isEmpty()){
                            txt_warranty_end_date.setText("("+warranty_end_date+")");
                        }
                    }
                    else {
                        txt_warranty_end_date.setVisibility(View.INVISIBLE);
                    }

                    warr_st.setText(complaintMasterModel.getWarranty_status());
                    if (complaintMasterModel.getWarranty_status().equalsIgnoreCase("IN")) {
                        warranty_void_layout.setVisibility(VISIBLE);
//                        warranty_void_Spinner.setSelection(0);
                    } else {
                        warranty_void_layout.setVisibility(GONE);
                        warranty_void_Spinner.setSelection(0);
                    }

                    binding.originalGstTv.setText(complaintMasterModel.getGst_no());
                    product_id.setText(complaintMasterModel.getProduct_id());
                    dataSyncService.getMethod(BASE_URL+WebApi.GET_SOLUTION_OLD + product_id.getText().toString(), 9);
                    dataSyncService.getMethod(BASE_URL+WebApi.GET_VOC + product_id.getText().toString(), 10);
                    scmCode = complaintMasterModel.getScm();
                    scmCode2 = complaintMasterModel.getScm2();
                    scmCode3 = complaintMasterModel.getScm3();
                    unHappyCode = complaintMasterModel.getUnhapppy_code();
                    dopTextView.setText(complaintMasterModel.getDop());
                    dop = complaintMasterModel.getDop();

                    pnadetailsModelArrayList = new ArrayList<>();
                    pnadetailsModelArrayList.clear();

                    String pnadetails = obj.has("pnadetails") ? obj.getString("pnadetails") : "";

                    try {
                        JSONArray jsonArray1 = new JSONArray(pnadetails);
                        if (jsonArray1.length() != 0) {
                            for (int j = 0; j < jsonArray1.length(); j++) {
                                JSONObject jsonObject = (JSONObject) jsonArray1.getJSONObject(j);
                                PnadetailsModel pnadetailsModel = new PnadetailsModel();
                                pnadetailsModel.setPna_part(jsonObject.has("pna_part") ? jsonObject.getString("pna_part") : "");
                                pnadetailsModel.setPna_part_name(jsonObject.has("pna_part_name") ? jsonObject.getString("pna_part_name") : "");
                                pnadetailsModel.setPna_qty(jsonObject.has("pna_qty") ? jsonObject.getString("pna_qty") : "");
                                pnadetailsModelArrayList.add(pnadetailsModel);

                            }
                            pnaView_layout.setVisibility(VISIBLE);
                            pnaPartShow();
                        } else {
                            pnaLayoutshow.removeAllViews();
                            pnaView_layout.setVisibility(GONE);
                        }


                    } catch (Exception e) {
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
                    }


                    serviceChargeValidation();
                    setTotalAmount();

                    viewModel.getBankNameList();

                    if(binding.warSt.getText().toString().equalsIgnoreCase("OUT")){
                        updatePaymentMode(getString(R.string.ByUPI));
                        checqueValidation();
                    }


                    getStock(model_id);

                    if(viewModel.isWMSBuild()){
                        if (obj.has("trioserialdetails") && !obj.isNull("trioserialdetails")) {

                            JSONArray array = obj.getJSONArray("trioserialdetails");
                            List<ComplaintMasterModelLithium.SerialDetails> list = new ArrayList<>();

                            for (int j = 0; j< array.length(); j++) {
                                JSONObject item = array.getJSONObject(j);

                                ComplaintMasterModelLithium.SerialDetails model =
                                        new ComplaintMasterModelLithium.SerialDetails();

                                model.setImei1(item.optString("imei1"));
                                model.setPart(item.optString("part"));
                                trioSerialUsedInPart.put(model.getImei1(),false);

                                list.add(model);
                            }

                            complaintMasterModel.setTrioserialdetails(list);

                            viewModel.setComplaintSerialDetails(complaintMasterModel.getTrioserialdetails());
                        }
                    }

                    if(viewModel.isPaymentBuild()){
                        viewModel.getPaymentStatus(complaintMasterModel.getJob_no());
                    }

                    if(complaintMasterModel.getGst_no().length() == 15){
                        viewModel.validateGST(binding.gstEd.getText().toString());
                    }

                    if ("ESS".equalsIgnoreCase(complaintMasterModel.getlithium_type())){
                        binding.lithiumSpinnner.setSelection(2);
                        binding.lithiumSpinnner.setEnabled(false);
                    }else if ("ER".equalsIgnoreCase(complaintMasterModel.getlithium_type())){
                        binding.lithiumSpinnner.setSelection(3);
                        binding.lithiumSpinnner.setEnabled(false);
                    }else {
                        binding.lithiumSpinnner.setSelection(1);
                        binding.lithiumSpinnner.setEnabled(false);
                    }

                    METESSERList.clear();
                    METESSERList.add(0, "Please Select");
                    if ("".equalsIgnoreCase(complaintMasterModel.getlithium_type())){
                        METESSERList.add(getResources().getString(R.string.MANUAL));
                        METESSERList.add(getResources().getString(R.string.MET));
                    }else {
                        METESSERList.add(getResources().getString(R.string.MANUAL));
                        METESSERList.add(getResources().getString(R.string.MET));
                        METESSERList.add(getResources().getString(R.string.IOT));
                    }
                    ArrayAdapter<String> metESSERAdapter = new ArrayAdapter<>(this, R.layout.spinnertext1, METESSERList);
                    metESSERAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    binding.ltyChargerMet.spinnerMETESSInstalled.setAdapter(metESSERAdapter);

                    connectionESSList.clear();
                    connectionESSList.add(0, "Please Select");
                    if ("ESS".equalsIgnoreCase(complaintMasterModel.getlithium_type())){
                        connectionESSList.add("RS 485 Okay");
                        connectionESSList.add("RS 485 Damaged");
                        connectionESSList.add("Anderson Connectors Damaged");
                        connectionESSList.add("Anderson Connectors Okay");
                    }else if ("ER".equalsIgnoreCase(complaintMasterModel.getlithium_type())){
                        connectionESSList.add("Anderson Connectors Damaged");
                        connectionESSList.add("Anderson Connectors Okay");
                    }
                    ArrayAdapter<String> connectionESSAdaptor = new ArrayAdapter<>(this, R.layout.spinnertext1, connectionESSList);
                    connectionESSAdaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    binding.phyconditionLithium.spinnerConnectors.setAdapter(connectionESSAdaptor);

                    if(!"00:00:00".equalsIgnoreCase(complaintMasterModel.getCharger_install_time())){
                        viewModel.getServerDateAndTime(CHARGER_INSTALLED_CALLER);
                    }

                    setLithiumSavedValues();

                    //lithumProcessSelection(complaintMasterModel.getlithium_type());

                } catch (JSONException e) {
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        }
        else{
            Toast.makeText(this, "Customer Details not found..", Toast.LENGTH_SHORT).show();
        }
    }

    private void setLithiumSavedValues() {

        if (complaintMasterModel == null) {
            return;
        }

        setSpinnerValue(binding.phyconditionLithium.spinnerCabinet,
                cabinetList, complaintMasterModel.getCabinet());

        setSpinnerValue(binding.phyconditionLithium.spinnerBezel,
                bezelList, complaintMasterModel.getBezel());

        setSpinnerValue(binding.phyconditionLithium.spinnerTerminals,
                terminalList, complaintMasterModel.getTerminals());

        setSpinnerValue(binding.phyconditionLithium.spinnerOnoffSwitch,
                offSwitchList, complaintMasterModel.getOn_off_switch());

        setSpinnerValue(binding.phyconditionLithium.spinnerDisplay,
                displaylList, complaintMasterModel.getDisplay());

        setSpinnerValue(binding.phyconditionLithium.spinnerMCB,
                mcbList, complaintMasterModel.getMcb());

        setSpinnerValue(binding.phyconditionLithium.spinnerConnectors,
                connectionESSList, complaintMasterModel.getConnectors());

        setSpinnerValue(binding.phyconditionLithium.spinnerCommunication,
                communciationList, complaintMasterModel.getCommu_frc_cable());

        setSpinnerValue(binding.phyconditionLithium.spinnerProductSerial,
                productSerialList, complaintMasterModel.getProduct_serial_no());

        setSpinnerValue(binding.ltyVisualInsp.spinnerWarning,
                warningList, complaintMasterModel.getWarning());

        setSpinnerValue(binding.ltyVisualInsp.spinnerPendingTerminal,
                pendingTerminalList, complaintMasterModel.getTerminal());

        setSpinnerValue(binding.ltyVisualInsp.spinnerContainer,
                pendingContainerList, complaintMasterModel.getContainter());

        setSpinnerValue(binding.ltyVisualInsp.spinnerTopLidPending,
                topLidList, complaintMasterModel.getTop_lid());

        setSpinnerValue(binding.ltyVisualInsp.spinnerWaterlevel,
                waterlevelList, complaintMasterModel.getWater_level());

        setSpinnerValue(binding.ltyChargerMet.spinnerMETESSInstalled,
                METESSERList, complaintMasterModel.getTest_met());

        setSpinnerValue(binding.spinnerCellWelding,
                cellWelding, complaintMasterModel.getCell_welding());

        setSpinnerValue(binding.spinnerTempSensor,
                tempSensorList, complaintMasterModel.getTemp_sensor());

        setSpinnerValue(binding.spinnerVoltageSensor,
                cellSensorList, complaintMasterModel.getVoltage_sensor());

        /*     setSpinnerValue(binding.ltyChargerMet.spinnerCellWelding,
                cellWelding, complaintMasterModel.getCell_welding());

        setSpinnerValue(binding.ltyChargerMet.spinnerTempSensor,
                tempSensorList, complaintMasterModel.getTemp_sensor());

        setSpinnerValue(binding.ltyChargerMet.spinnerVoltageSensor,
                cellSensorList, complaintMasterModel.getVoltage_sensor());*/

        setSpinnerValue(binding.ltyChargerMet.spinnerChargerRemoved,
                chargerRemovedList, complaintMasterModel.getCharger_removed());

        setSpinnerListValue(binding.ltyChargerMet.spinnerChargerInstalled,
                fullList, complaintMasterModel.getCharger_installed());

        setSpinnerListValue(binding.ltyChargerMet.spinnerChargerInstalled,
                filteredListYes, complaintMasterModel.getCharger_installed());


        setTextValue(
                binding.ltyChargerMet.tvLTemp,
                complaintMasterModel.getTemp()
        );

        setTvValue(
                binding.ltyChargerMet.tvLoadInWtt,
                complaintMasterModel.getLoad_in_wtt()
        );

        setTextValue(
                binding.inputVoltage,
                complaintMasterModel.getInput_voltage()
        );

        setTextValue(
                binding.outputVoltage,
                complaintMasterModel.getOutput_voltage()
        );

        /*setTextValue(
                binding.ltyChargerMet.inputVoltage,
                complaintMasterModel.getInput_voltage()
        );

        setTextValue(
                binding.ltyChargerMet.outputVoltage,
                complaintMasterModel.getOutput_voltage()
        );*/

        setTextValue(
                binding.ltyVisualInsp.spinnerSOCStatus,
                complaintMasterModel.getSoc_status()
        );

        setTextValue(
                binding.lyLithiumDetails.motorMakeTv,
                complaintMasterModel.getMotor_make()
        );

      /*  setTextValue(
                binding.lyLithiumDetails.motorCapaTv,
                complaintMasterModel.getMotor_capacity()
        );*/

        setTextValue(
                binding.lyLithiumDetails.controllerMakeTv,
                complaintMasterModel.getController_make()
        );

      /*  setTextValue(
                binding.lyLithiumDetails.contCapacityTv,
                complaintMasterModel.getController_capacity()
        );*/

        setTextValue(
                binding.lyLithiumDetails.chargerMakeTv,
                complaintMasterModel.getCharger_make()
        );

        /*setTextValue(
                binding.lyLithiumDetails.chargerCapaTv,
                complaintMasterModel.getCharger_capacity()
        );*/

        setTextValue(
                binding.lyLithiumDetails.oemNameTv,
                complaintMasterModel.getOem_name()
        );

        setTextValue(
                binding.lyLithiumDetails.oemCodeTv,
                complaintMasterModel.getOem_code()
        );

        setTextValue(
                binding.lyLithiumDetails.serviceNameTv,
                complaintMasterModel.getService_hub_name()
        );

        setTextValue(
                binding.lyLithiumDetails.serviceCodeTv,
                complaintMasterModel.getService_hub_code()
        );

        setTextValue(
                binding.lyLithiumDetails.serviceCityTv,
                complaintMasterModel.getService_hub_city()
        );

    }

    private void setTextValue(EditText text,String value) {
        if (value == null || value.trim().isEmpty()) {
            return;
        }
        text.setText(value);
        text.setEnabled(false);

    }



    private void setTvValue(TextView text,String value) {
        if (value == null || value.trim().isEmpty()) {
            return;
        }
        text.setText(value);
        text.setEnabled(false);


    }
    private void setSpinnerValue(Spinner spinner, ArrayList<String> list, String value) {

        if (value == null || value.trim().isEmpty() || list == null || list.isEmpty()) {
            return;
        }

        for (int i = 0; i < list.size(); i++) {

            if (value.trim().equalsIgnoreCase(list.get(i).trim())) {
                spinner.setSelection(i);
                spinner.setEnabled(false);
                break;
            }
        }
    }

    private void setSpinnerListValue(Spinner spinner, List<String> list, String value) {

        if (value == null || value.trim().isEmpty() || list == null || list.isEmpty()) {
            return;
        }

        for (int i = 0; i < list.size(); i++) {

            if (value.trim().equalsIgnoreCase(list.get(i).trim())) {
                spinner.setSelection(i);
                spinner.setEnabled(false);
                break;
            }
        }
    }
    private void CustomerPunchFlag() {
        if (punchTime == null ||
                punchTime.isEmpty() ||
                "00:00:00".equals(punchTime)) {
            binding.btnNext.setText("Punch In");
        }else {
            binding.btnNext.setText("Next");
        }
    }


    public int getIdByName(List<RepairStatusModel> list,String name) {
        return IntStream.range(0, list.size())
                .filter(i -> name.equals(list.get(i).getStatus_id()))
                .findFirst()
                .orElse(-1);
    }
    private void setUserDetails(boolean b) {

        if(b){
            binding.gstEd.setText(complaintMasterModel.getCust_gst());
        }

        binding.NAME1.setText(complaintMasterModel.getName());
        binding.address1.setText(complaintMasterModel.getAddress1());
        binding.stateLayout.customerCity.setText(complaintMasterModel.getCust_city());
        binding.customerCatgry.setText(complaintMasterModel.getCustomer_type());
        binding.pincodeEd.setText(complaintMasterModel.getPincode());
        binding.stateLayout.customerState.setText(complaintMasterModel.getCust_state());

        if(complaintMasterModel.getHDFCPaymentFlag()){
            binding.gstEd.setEnabled(false);
            binding.gstConfirm.setEnabled(false);
        }

        binding.customerCatgry.setText(complaintMasterModel.getCustomer_type());
        checqueValidation();

        if(binding.repairStatusSpinner.getSelectedItemPosition()!=0){
            repairStatusSpinner.setSelection(0);
        }



    }

    private void checqueValidation() {

        if(viewModel.isPaymentBuild()){

            cashVisiblity(false);
            upiVisiblity(true);

            if(isTypeEnterpriseOrCorporate()){
                chequeVisiblity(true);
                internetBankingVisiblity(true);
            }
            else{
                chequeVisiblity(false);
                internetBankingVisiblity(false);
            }

        }
        else{

            cashVisiblity(true);
            upiVisiblity(true);

            if(isTypeEnterpriseOrCorporate()){

                chequeVisiblity(true);
                internetBankingVisiblity(true);

            }
            else{
                chequeVisiblity(false);
                internetBankingVisiblity(false);
            }
        }

    }

    private void chequeVisiblity(boolean visiable){
        if(visiable){

            binding.radioCheque.setVisibility(VISIBLE);
        }
        else{

            binding.radioCheque.setVisibility(GONE);
        }
    }

    private void internetBankingVisiblity(boolean visiable){
        if(visiable){

            binding.radioNetBanking.setVisibility(VISIBLE);
        }
        else{

            binding.radioNetBanking.setVisibility(GONE);
        }
    }

    private void cashVisiblity(boolean visiable){
        if(visiable){

            binding.radioCash.setVisibility(VISIBLE);
        }
        else{

            binding.radioCash.setVisibility(GONE);
        }
    }

    private void upiVisiblity(boolean visiable){
        if(visiable){

            binding.radioUpi.setVisibility(VISIBLE);
        }
        else{

            binding.radioUpi.setVisibility(GONE);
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

        if(binding.complaintAttentSpinner.getSelectedItem()!=null && binding.soldUnsoldSpinnner.getSelectedItem()!=null){
            if((binding.complaintAttentSpinner.getSelectedItem().toString().equalsIgnoreCase(getResources().getString(R.string.dealer)) ||
                    binding.complaintAttentSpinner.getSelectedItem().toString().equalsIgnoreCase(getResources().getString(R.string.distributor)) )
                    && binding.soldUnsoldSpinnner.getSelectedItem().toString().equalsIgnoreCase(getResources().getString(R.string.sold))){
                return true;
            }
        }

        if(binding.NAME1.getText().toString().equalsIgnoreCase(Constant.FRT_EDITABLE) || registerCustomerValid()){
            return true;
        }

        return false;
    }
    private boolean registerCustomerValid() {

        if(binding.NAME1.getText().toString().isEmpty() ||
                binding.NAME1.getText().toString().equalsIgnoreCase(Constant.REGISTER_CUSTOMER) ||
                binding.NAME1.getText().toString().equalsIgnoreCase(Constant.REGISTER_CUSTOMER2)

        ){
            return true;
        }
       /* return complaintMasterModel.getName().equalsIgnoreCase(Constant.REGISTER_CUSTOMER) ||
                complaintMasterModel.getName().equalsIgnoreCase(Constant.REGISTER_CUSTOMER2);*/

        return false;
    }



    private void frtValidation() {

        if(complaintMasterModel.getFrt_flag().equalsIgnoreCase("Y")){
            binding.callDoneBtn.setVisibility(GONE);
        }else{
            binding.callDoneBtn.setVisibility(VISIBLE);
        }

        if(!complaintMasterModel.getAlternate_contact().isEmpty()){
            binding.alternativeNoLty.setVisibility(VISIBLE);
            binding.alternativeNoTv.setText(complaintMasterModel.getAlternate_contact());
        }

    }

    private void telephonicBtnValidation() {
        if(complaintMasterModel.getWarranty_status().equalsIgnoreCase("OUT") || complaintMasterModel.getAllow_serial_change()){
            findViewById(R.id.lyt_telephonice_resolved).setVisibility(GONE);
        }else{
            findViewById(R.id.lyt_telephonice_resolved).setVisibility(VISIBLE);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return super.onSupportNavigateUp();
    }

    Map<String,String> inventoryStockMap = new HashMap<>();
    Map<String,Integer> pnaQtryMap = new HashMap<>();
    boolean repairUnderDaysSr;
    private void updateStockMaster(JSONArray jsonArray) {

        stockList1.clear();
        Stock stock1 = new Stock();
        stock1.setPartname("Please Select");
        stock1.setPartSerial("");
        stockList1.add(stock1);

        if (jsonArray.length() != 0) {

            try {

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonStock = jsonArray.getJSONObject(i);
                    String partcode = jsonStock.getString("partcode");
                    String partname = jsonStock.getString("partname");
                    String price = jsonStock.getString("sale_price");
                    String FreshQty = jsonStock.getString("Fresh Qty");
                    String FaultyQty = jsonStock.getString("Faulty Qty");
                    String stock_report_link = jsonStock.has("stock_report_link") ? jsonStock.getString("stock_report_link") : "";
                    String part_searilized = jsonStock.has("part_searilized") ? jsonStock.getString("part_searilized") : "";
                    String part_group = jsonStock.has("part_group") ? jsonStock.getString("part_group") : "";
                    String uom = jsonStock.has("uom") ? jsonStock.getString("uom") : "";
                    String eng_ok_stock = jsonStock.has("eng_ok_stock") ? jsonStock.getString("eng_ok_stock") : "";
                    String repair_under_days = jsonStock.has("repair_under_days") ? jsonStock.getString("repair_under_days") : "";
                    String repair_under_days_sr = jsonStock.has("repair_under_days_sr") ? jsonStock.getString("repair_under_days_sr") : "";
                    String additional_price = jsonStock.has("additional_price") ? jsonStock.getString("additional_price") : "0.0";
                    String sale_price_ext = jsonStock.has("sale_price_ext") ? jsonStock.getString("sale_price_ext") : "0.0";
                    Stock stock = new Stock();
                    stock.setPartcode(partcode);
                    stock.setPartname(partname);
                    stock.setPrice(price);
                    stock.setFreshQty(FreshQty);
                    stock.setFaultyQty(FaultyQty);
                    stock.setStock_report_link(stock_report_link);
                    stock.setPartSerial(part_searilized);
                    stock.setHoldQty("0");
                    stock.setUom(uom);
                    stock.setAdditional_price(additional_price);
                    stock.setPart_group(part_group);
                    stock.setSale_price_ext(sale_price_ext);


                    if(repair_under_days.equalsIgnoreCase("Y") || repair_under_days.equalsIgnoreCase("30")){
                        stock.setUnderDays(true);
                    }
                    else{
                        stock.setUnderDays(false);

                    }

                    if(repair_under_days_sr.equalsIgnoreCase("Y") || repair_under_days_sr.equalsIgnoreCase("30")){
                        stock.setRepairUnderDaysSr(true);
                        repairUnderDaysSr = true;
                    }else{
                        stock.setRepairUnderDaysSr(false);

                    }

                    if(Integer.parseInt(FreshQty) > 0){
                        stockList1.add(stock);
                    }

                }

            }
            catch(JSONException e) {
                Toast.makeText(LithiumEdit.this, "Response Json Error" + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }


    }

    private void modelWistPartListObserver(List<InventorStockModel> modelWistPartListObserver) {

        stockList1.clear();

        Stock stock1 = new Stock();
        stock1.setPartname("Please Select");
        stock1.setPartSerial("");

        stockList1.add(stock1);

        if (!modelWistPartListObserver.isEmpty()) {

            modelWistPartListObserver.stream().forEach(it->{

                Stock stock = new Stock();
                stock.setPartcode(it.getPartcode());
                stock.setPartname(it.getPartname());
                stock.setPrice(it.getSalePrice());
                stock.setFreshQty(it.getFreshQty());
                stock.setFaultyQty(it.getFaultyQty());
                // stock.setStock_report_link(stock_report_link);
                stock.setPartSerial(it.getPartSearilized());
                stock.setHoldQty("0");
                stock.setUom(it.getUom());
                stock.setAdditional_price(it.getAdditionalPrice());
                stock.setPart_group(it.getPartGroup());
                stock.setSale_price_ext(it.getSalePriceExt());
                stock.setUnderDays(false);
                stock.setRepairUnderDaysSr(false);

                if(it.getRepairUnderDays().equalsIgnoreCase("Y") || it.getRepairUnderDays().equalsIgnoreCase("30")){
                    stock.setUnderDays(true);
                }

                if(it.getRepairUnderDaysSr().equalsIgnoreCase("Y") || it.getRepairUnderDaysSr().equalsIgnoreCase("30")){
                    stock.setRepairUnderDaysSr(true);
                    repairUnderDaysSr = true;
                }

                if(Integer.parseInt(it.getFreshQty()) > 0){
                    stockList1.add(stock);
                }

            });
        }
    }

    public void updatePartMAster(JSONArray arr) {

        partModelArrayList.clear();
        PartModel partModel1 = new PartModel();
        partModel1.setPartname("Please Select");
        partModelArrayList.add(partModel1);
        if (arr.length() > 0) {
            try {
                out.println(arr.length());
                if (arr.length() != 0) {
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = (JSONObject) arr.get(i);
                        PartModel partModel = new PartModel();
                        partModel.setPartid(obj.get("partid").toString());
                        partModel.setPartname(obj.get("partname").toString());
                        partModel.setProductid(obj.get("productid").toString());
                        partModel.setPartcode(obj.get("partcode").toString());
                        partModel.setSaleprice(obj.get("saleprice").toString());
                        partModel.setStatus(obj.get("status").toString());
                        partModel.setModelid(obj.getString("modelid"));
                        partModel.setServicecost(obj.getString("servicecost"));
                        partModel.setAlternate_partcode(obj.getString("alternate_partcode"));
                        partModel.setEng_ok_stock(obj.getString("eng_ok_stock"));
                        if (partModel.getModelid().equals(model_id)) {
                            partModelArrayList.add(partModel);
                        }

                        int stock = Integer.parseInt(partModel.getEng_ok_stock());
                        if(!partModel.getEng_ok_stock().isEmpty() && stock>0){
                            inventoryStockMap.put(partModel.getPartcode(),partModel.getEng_ok_stock());
                        }
                    }

                }
            } catch (JSONException e) {
                Toast.makeText(LithiumEdit.this, "Response Json Error" + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }

    }

    private final Map<String,Integer> currtPartQtyMap = new HashMap<>();
    private final Map<Integer,String> layoutPartCodeMap = new HashMap<>();
    private final Map<String,Integer> requireQtryMap = new HashMap<>();

    public void updateBomQty(BomPartQtyModel model) {
        requireQtryMap.clear();
        if(model!=null && model.getPartcode()!=null && !model.getPartcode().isEmpty()){
            String partCode = model.getPartcode();
            Integer partExpectedQty = Integer.parseInt(model.getReqQty());
            requireQtryMap.put(partCode,partExpectedQty);
            requiredQty = partExpectedQty;
        }
    }
    private final ArrayList<PhysicalConditionModel> physicalConditionList =new ArrayList<PhysicalConditionModel>();
    private void physicalConditionResponse(List<PhysicalConditionModel> physicalConditionList1) {

        physicalConditionList.clear();

        PhysicalConditionModel model1=new PhysicalConditionModel();
        model1.setId("");
        model1.setName("Please Select");

        physicalConditionList.add(0,model1);
        physicalConditionList.addAll(physicalConditionList1);

        ArrayAdapter<PhysicalConditionModel> stockEngArrayAdapter = new ArrayAdapter<>(this, R.layout.spinnertext, physicalConditionList);
        stockEngArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.physicalConditionSpinner.setAdapter(stockEngArrayAdapter);

        // int count;
        for(int i=1;i<physicalConditionList.size();i++){

            //count=i+1;
            if(complaintMasterModel!=null && complaintMasterModel.getPhysical_condition()!=null){

                if(!complaintMasterModel.getPhysical_condition().isEmpty() && complaintMasterModel.getPhysical_condition().equalsIgnoreCase(physicalConditionList.get(i).getId())){
                    binding.physicalConditionSpinner.setSelection(i);
                    binding.physicalConditionSpinner.setEnabled(false);
                    break;
                }
            }

        }

       /* for(int i=1;i<physicalConditionList.size();i++){

            if(complaintMasterModel!=null && complaintMasterModel.getPhysical_condition()!=null){

                if(!complaintMasterModel.getPhysical_condition().isEmpty() && complaintMasterModel.getPhysical_condition().equalsIgnoreCase(physicalConditionList.get(i).getId())){
                    physicalConditionSpinner.setSelection(i);
                    break;
                }
            }


        }*/



    }

    public void updateReasonMAster(JSONArray arr) {

        try {
            out.println(arr.length());
            if (arr.length() != 0) {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = (JSONObject) arr.get(i);
                    String reason = obj.has("reason") ? obj.getString("reason") : "";
                    reasonList.add(reason);
                }
            }
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            Toast.makeText(LithiumEdit.this, "Response Json Error" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    public void batteryBrandList(JSONArray arr) {

        try {
            out.println(arr.length());
            if (arr.length() != 0) {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = (JSONObject) arr.get(i);
                    String reason = obj.has("name") ? obj.getString("name") : "";
                    batteryBrandList.add(reason);
                }
            }
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            Toast.makeText(LithiumEdit.this, "Response Json Error" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    public void updateCancelMAster(JSONArray arr) {
        cancelList.clear();
        CancelReasonModel cancelReasonModel =new CancelReasonModel();
        cancelReasonModel.setName("Please Select");
        cancelReasonModel.setId("");
        cancelList.add(0,cancelReasonModel);
        try {
            out.println(arr.length());
            if (arr.length() != 0) {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = (JSONObject) arr.get(i);
                    String reason = obj.has("name") ? obj.getString("name") : "";
                    String id = obj.has("id") ? obj.getString("id") : "";
                    CancelReasonModel model =new CancelReasonModel();
                    model.setName(reason);
                    model.setId(id);
                    cancelList.add(model);
                }

                ArrayAdapter<CancelReasonModel> cancelAdapter = new ArrayAdapter<>(this, R.layout.spinnertext, cancelList);
                cancelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                cancel_reason.setAdapter(cancelAdapter);
            }
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            Toast.makeText(LithiumEdit.this, "Response Json Error" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    public void updateSolutionMAster(JSONArray arr) {

        if (arr.length() > 0) {
            Log.d("TAG", "updateSolutionMAster: " + arr);
            try {
                out.println(arr.length());
                if (arr.length() != 0) {
                    for (int i = 0; i < arr.length(); i++) {
                        SolutionModel solutionModel = new SolutionModel();
                        JSONObject obj = (JSONObject) arr.get(i);
                        solutionModel.set_id(obj.has("_id") ? obj.getString("_id") : "");
                        solutionModel.setSolution(obj.has("solution") ? obj.getString("solution") : "");
                        solutionModel.setSolutioncode(obj.has("solutioncode") ? obj.getString("solutioncode") : "");
                        solutionModel.setPart_replace(obj.has("part_replace") ? obj.getString("part_replace") : "");
                        solutionModel.setProduct_cat(obj.has("product_cat") ? obj.getString("product_cat") : "");
                        solutionModel.setProduct_id(obj.has("product_id") ? obj.getString("product_id") : "");
                        solList.add(solutionModel);
                    }
                    Log.d("TAG", "updateSolutionMAster: " + solList.size());
                }
            } catch (JSONException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                Toast.makeText(LithiumEdit.this, "Response Json Error" + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }

    }

    public void updateVocMAster(JSONArray arr) {
        if (arr.length() > 0) {
            try {
                out.println(arr.length());
                if (arr.length() != 0) {
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = (JSONObject) arr.get(i);
                        String _id = obj.has("id") ? obj.getString("id") : "";
                        String voc_code = obj.has("symp_code") ? obj.getString("symp_code") : "";
                        String details = obj.has("details") ? obj.getString("details") : "";
                        VocModel vocModel = new VocModel();
                        vocModel.setId(_id);
                        vocModel.setVoc_code(voc_code);
                        vocModel.setDetails(details);
                        pro_LIst.add(vocModel);
                    }
                }
            } catch (JSONException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                Toast.makeText(LithiumEdit.this, "Response Json Error" + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    public void updateAlterPart(JSONArray arr) {
        if (arr.length() > 0) {
            try {
                alterPart_List = new ArrayList<>();
                Stock stock1 = new Stock();
                stock1.setPartname("Please Select");
                alterPart_List.add(0, stock1);
                if (arr.length() != 0) {
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = (JSONObject) arr.get(i);
                        String partcode = obj.has("partcode") ? obj.getString("partcode") : "";
                        String partname = obj.has("partname") ? obj.getString("partname") : "";
                        Stock stock = new Stock();
                        stock.setPartcode(partcode);
                        stock.setPartname(partname);
                        alterPart_List.add(stock);
                    }
                }
            } catch (JSONException e) {
                Toast.makeText(LithiumEdit.this, "Response Json Error" + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    public void updateReceiveCusFaulty(JSONArray arr) {
        if (arr.length() > 0) {
            try {
                alterPart_List = new ArrayList<>();
                Stock stock1 = new Stock();
                stock1.setPartname("Please Select");
                alterPart_List.add(0, stock1);
                if (arr.length() != 0) {
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = (JSONObject) arr.get(i);
                        String partcode = obj.has("partcode") ? obj.getString("partcode") : "";
                        String partname = obj.has("partname") ? obj.getString("partname") : "";
                        Stock stock = new Stock();
                        stock.setPartcode(partcode);
                        stock.setPartname(partname);
                        alterPart_List.add(stock);
                    }
                }
            } catch (JSONException e) {
                Toast.makeText(LithiumEdit.this, "Response Json Error" + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onAPIError(int apiNumber, VolleyError error) {
        if(apiNumber==0){
            Toast.makeText(LithiumEdit.this, "Response Json Error" + error.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {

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

    public void LastCall(View view) {
        binding.callDoneBtn.setText("Done");
        binding.callDoneBtn.setBackground(getResources().getDrawable(R.drawable.button_color_bg));

        pd = new ProgressDialog(this);
        pd.setMessage("Please wait...");
        pd.setCancelable(false);
        pd.setIndeterminate(false);
        pd.show();
        try {
            StringBuffer sb = new StringBuffer();
            Cursor cur = LithiumEdit.this.getContentResolver().query(CallLog.Calls.CONTENT_URI, null, null, null, CallLog.Calls.DATE + " DESC");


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
                        num = txtcontact.getText().toString();
                    }

                    if (num.length() == 13) {
                        num = num.substring(3);
                    }
                    if (Type.equals("2") && phNumber.equals(num) && date.equals(curentDate)) {
                        String callDuration = secondsToTimeString(Long.parseLong(cur.getString(duration)));
                        sb.append(phNumber).append(",").append(Type).append(",").append(dateString).append(",").append(callDuration);
                        JSONObject jsonObject = new JSONObject();
                        if (!callDuration.equals("00:00:00")) {
                            jsonObject.put("call_duration", callDuration);
                            jsonObject.put("start_time", CallDurationReceiver.start_time);
                            jsonObject.put("end_time", CallDurationReceiver.end_time);
                            jsonObject.put("job_no",job1);
                            jsonObject.put("eng_id", sharedPrefs.getEngId());
                            jsonObject.put("call_time", time);
                            jsonObject.put("call_date", date);
                            postCallData(LithiumEdit.this, jsonObject);
                            calldone=true;


                        }
                        break;
                    } else {
                        String callDuration = secondsToTimeString(Long.parseLong(cur.getString(duration)));
                        sb.append(phNumber).append(",").append(Type).append(",").append(dateString).append(",").append(callDuration);

                    }

                } catch (Exception e) {
                    Log.d("TAG","Catch Exception: "+e.getMessage());
                }

            }
            if (pd.isShowing()) {
                pd.dismiss();
            }
            cur.close();
        } catch (Exception e) {
            Log.d("TAG","Catch Exception: "+e.getMessage());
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
        pd.show();
        binding.callDoneBtn.setBackground(getResources().getDrawable(R.drawable.button_color_bg));
        requestQueue = Volley.newRequestQueue(context);
        if (NetUtils.checkConnection(context)) {
            JSONArray jsonArray = new JSONArray();
            jsonArray.put(map);
            StringRequest request = new StringRequest(Request.Method.POST,BASE_URL+WebApi.calllog, response -> {
                Log.d("TAG", "onResponseUpdateR: " + response);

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
                                    Toast.makeText(context, ""+msg, Toast.LENGTH_SHORT).show();
                                    binding.callDoneBtn.setBackground(getResources().getDrawable(R.drawable.cardview_bg));
                                } else {
                                    Toast.makeText(context, ""+msg, Toast.LENGTH_SHORT).show();
                                    binding.callDoneBtn.setBackground(getResources().getDrawable(R.drawable.cardview_bg));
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

    public void gallarypartConsume(View v) {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        p_consume_file = new File(PATH + "_GL_3.jpg");
        p_consume_imagePath = p_consume_file.getAbsolutePath();
        RESULT_CODE = 300;
        startActivityForResult(photoPickerIntent, 300);
    }

    public void gallarypartoldSerail(View v) {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);
        old_serial_file = new File(PATH + "_GL_3.jpg");
        old_serail_imagePath = old_serial_file.getAbsolutePath();
        RESULT_CODE = 500;
        startActivityForResult(photoPickerIntent, 500);
    }

    public void p_consume_cam(View v) {

        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        File file = getOutputMediaFile("_1");
        if (file != null) {
            p_consume_imagePath = file.getAbsolutePath();
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                p_consume_uri = Uri.fromFile(file); // create
            } else {
                p_consume_uri = FileProvider.getUriForFile(getApplicationContext(), getApplicationContext().getPackageName() + ".provider", file);
            }
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            i.putExtra(MediaStore.EXTRA_OUTPUT, p_consume_uri); // set the image file
            startActivityForResult(i, 400);
            RESULT_CODE = 400;
            Log.d("requestCode:", ":" + 0);
        } else {
            Toast.makeText(this, "Could not create file", Toast.LENGTH_SHORT).show();
        }
    }

    public void old_serail_cam(View v) {

        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        File file = getOutputMediaFile("_1");
        if (file != null) {
            old_serail_imagePath = file.getAbsolutePath();
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                old_serial_uri = Uri.fromFile(file); // create
            } else {
                old_serial_uri = FileProvider.getUriForFile(getApplicationContext(), getApplicationContext().getPackageName() + ".provider", file);
            }
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            i.putExtra(MediaStore.EXTRA_OUTPUT, old_serial_uri); // set the image file
            startActivityForResult(i, 501);
            RESULT_CODE = 501;
            Log.d("requestCode:", ":" + 0);
        } else {
            Toast.makeText(this, "Could not create file", Toast.LENGTH_SHORT).show();
        }
    }
    private void addIamgeJson(String fileName, String encoded, String type) {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("part_fileName", fileName);
            jsonObject.put("part_encodedString", encoded);
            jsonObject.put("type", type);
            clickImage = false;
            p_ConsumeImage = false;

            if (partConsumeImage.length() < child_layout_fault.getChildCount()) {
                partConsumeImage.put(jsonObject);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

    }

    private void addImageOldSNJson(String fileName, String encoded, String type) {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("old_serial_fileName", fileName);
            jsonObject.put("old_serial_encodedString", encoded);
            jsonObject.put("type", type);
            clickImage1 = false;
            oldSerailQrcode = false;

            if (oldSerailImage.length() < child_layout_fault.getChildCount()) {
                oldSerailImage.put(jsonObject);
            }
        } catch (JSONException e) {
            Log.e(Constant.MICROTEK_ERROR, "Catch Exception AddImgeOldSrNoJson: "+e.getMessage());
        }

    }

    public void postPartImagesData(JSONArray map) {
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        if (NetUtils.checkConnection(this)) {

            StringRequest request = new StringRequest(Request.Method.POST,BASE_URL+WebApi.IMAGE_UPLOAD_part, response -> {
                Log.d("TAG", "onResponseClosedImg: " + response);
            }, error -> {
                //  StockReceiveDetailAdapter.showList ();
              /*  Toast.makeText (this,
                        "Unable to upload image", Toast.LENGTH_LONG).show ();*/
            }) {
                @Override
                protected Map<String, String> getParams() {
                    HashMap<String, String> map1 = new HashMap<>();
                    map1.put("ImageUpload", map.toString());
                    return map1;
                }
            };
            request.setRetryPolicy(new DefaultRetryPolicy((1000 * 60) * 5, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(request);
            requestQueue.getCache().clear();
        } else {
            Toast.makeText(this, "Please Connect to internet", Toast.LENGTH_SHORT).show();
        }
    }

    public void postImagesData(JSONArray map) {
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        if (NetUtils.checkConnection(this)) {

            StringRequest request = new StringRequest(Request.Method.POST,BASE_URL+WebApi.IMAGE_UPLOAD_LOD_SERIAL, response -> {
                Log.d("TAG", "onResponseClosedImg: " + response);
            }, error -> {
                //  StockReceiveDetailAdapter.showList ();
              /*  Toast.makeText (this,
                        "Unable to upload image", Toast.LENGTH_LONG).show ();*/
            }) {
                @Override
                protected Map<String, String> getParams() {
                    HashMap<String, String> map1 = new HashMap<>();
                    map1.put("ImageUpload", map.toString());
                    return map1;
                }
            };
            request.setRetryPolicy(new DefaultRetryPolicy((1000 * 60) * 5, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(request);
            requestQueue.getCache().clear();
        } else {
            Toast.makeText(this, "Please Connect to internet", Toast.LENGTH_SHORT).show();
        }
    }

    private void showExitDialog() {

        LayoutInflater inflater = (LayoutInflater) getSystemService(LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.exit_logout, null);

        final Dialog dialog = new Dialog(LithiumEdit.this);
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
            clearBackStack();
        });
        dialog.show();
    }

    public void pnaPartShow() {
        part_show.setOnClickListener(v -> {
            if (partShow == 0) {
                pnaLayoutshow.setVisibility(VISIBLE);
                header_pnaView.setVisibility(VISIBLE);
                pnaLayoutshow.setVisibility(VISIBLE);
                part_show.setText("Hide");
                partShow = 1;
            } else {
                header_pnaView.setVisibility(GONE);
                pnaLayoutshow.setVisibility(GONE);
                pnaLayoutshow.setVisibility(GONE);
                part_show.setText("View");
                partShow = 0;
            }
        });

        for (int i = 0; i < pnadetailsModelArrayList.size(); i++) {
            LinearLayout linearLayout = (LinearLayout) getLayoutInflater().inflate(R.layout.pna_show_layout, null);
            TextView partSpinner_ep = linearLayout.findViewById(R.id.partNameSpinner);
            TextView price_ep = linearLayout.findViewById(R.id.partCode);
            TextView qty_ep = linearLayout.findViewById(R.id.totalPartAmt);
            partSpinner_ep.setText(pnadetailsModelArrayList.get(i).getPna_part_name());
            price_ep.setText(pnadetailsModelArrayList.get(i).getPna_part());
            qty_ep.setText(pnadetailsModelArrayList.get(i).getPna_qty());
            pnaLayoutshow.addView(linearLayout);
        }
    }
    void showAlertBox(String titleStr, String messageStr, String rightButtonName){

        LayoutInflater inflaterLayout = (LayoutInflater) getSystemService(LAYOUT_INFLATER_SERVICE);
        View view = inflaterLayout.inflate(R.layout.alter_box_view, null);

        Dialog alterDialog = new Dialog(LithiumEdit.this);

        alterDialog.setContentView(view);
        alterDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        ((TextView)  view.findViewById(R.id.title)).setText(titleStr);
        ((TextView)  view.findViewById(R.id.msg)).setText(messageStr);
        ((Button)  view.findViewById(R.id.rightButton)).setText(rightButtonName);

        alterDialog.setCancelable(true);
        alterDialog.setCanceledOnTouchOutside(true);

        view.findViewById(R.id.rightButton).setOnClickListener(view12 -> alterDialog.dismiss());

        alterDialog.show();
    }



    private void postClosedImagesData(JSONArray map, JSONArray jsonArray,String type) {

        if (NetUtils.checkConnection(this)) {

            pDialog.show();

            StringRequest request = new StringRequest(Request.Method.POST,SharedPere.Companion.getBaseUrl()+WebApi.IMAGE_UPLOAD, response -> {
                //saveRequest();
                if(jsonArray!=null){

                    if (type.equals("product")) {
                        viewModel.saveComplaintProduct(jsonArray.toString());

                    } else if (type.equals("repair")) {
                        viewModel.saveComplaintRepair(jsonArray.toString());
                    }

                    pDialog.dismiss();
                    Toast.makeText(this, "Img Saved", Toast.LENGTH_SHORT).show();
                }
                else{
                    Toast.makeText(this, "Unable to request with this data", Toast.LENGTH_LONG).show();
                    repairSaveBtnVisibility(true);
                }


            }, error -> {

                Toast.makeText(this, "Unable to upload image", Toast.LENGTH_LONG).show();

                if (pDialog.isShowing()) {
                    pDialog.dismiss();
                }
                repairSaveBtnVisibility(true);


            }) {
                @Override
                protected Map<String, String> getParams() {
                    HashMap<String, String> map1 = new HashMap<>();
                    map1.put("ImageUpload", map.toString());
                    return map1;
                }
            };
            request.setRetryPolicy(new DefaultRetryPolicy(
                    0,
                    -1,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(request);
            requestQueue.getCache().clear();
        }
        else {
            repairSaveBtnVisibility(true);
            Toast.makeText(this, "Please Connect to internet", Toast.LENGTH_SHORT).show();

        }
    }


    @Override
    public void updated(String newValue, EditCustomer type) {
        if(newValue!=null && !newValue.isEmpty()){
            if(type.equals(EditCustomer.ADDRESS)){
                address_txt.setText(newValue);
            }else if(type.equals(EditCustomer.NAME)){
                binding.NAME1.setText(newValue);
            }

        }
    }

    @Override
    public void updates() {
        finish();
    }

    @Override
    @NotNull
    public LithiumEditViewModel getViewModel() {
        GenericViewModelFactory<LithiumEditViewModel> factory = new GenericViewModelFactory<>(LithiumEditViewModel.class, () -> {
            return  new LithiumEditViewModel(new PendingInvtUseCase(new CommonRepositoryImp()));
        });
        return new ViewModelProvider(this,factory).get(LithiumEditViewModel.class);
    }

    @Override
    @NotNull
    public ActivityLithiumEditBinding getViewBinding() {
        return ActivityLithiumEditBinding.inflate(getLayoutInflater());
    }

    enum CallBY {
        GET_JOB_DETAILS_CALLER, SPINNER_CALLER
    }

}