package com.csplmrepair.microtek.ui;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static com.csplmrepair.microtek.ui.server.ServerNameKt.getToolbarHeading;
import static com.csplmrepair.microtek.ui.utils.Utils.getCurrentDate;
import static com.csplmrepair.microtek.ui.utils.common.AppVersionControlKt.isPaymentVersion;

import android.annotation.TargetApi;
import android.app.ActivityManager;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.location.Location;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import androidx.work.WorkManager;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.csplmrepair.microtek.BuildConfig;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.databinding.ActivityMainBinding;
import com.csplmrepair.microtek.ui.attendance.AttendanceMarkSave;
import com.csplmrepair.microtek.ui.auth.forgetpasseord.ChangePasswordFragment;
import com.csplmrepair.microtek.ui.auth.profile.Profile;
import com.csplmrepair.microtek.ui.navdrawer.InvoiceList;
import com.csplmrepair.microtek.ui.navdrawer.Leave_Application.LeaveApply;
import com.csplmrepair.microtek.ui.navdrawer.deposite.DepositPaymentActivity;
import com.csplmrepair.microtek.ui.navdrawer.support.CustomerSupport;
import com.csplmrepair.microtek.ui.navdrawer.tada.TaDaActivity;
import com.csplmrepair.microtek.ui.navdrawer.training.TrainingActivity;
import com.csplmrepair.microtek.ui.notice.NoticeBoardFragment;
import com.csplmrepair.microtek.ui.performance.PerformanceFragment;
import com.csplmrepair.microtek.ui.service.ServicesFragment;
import com.csplmrepair.microtek.ui.stock.StockFragment;
import com.csplmrepair.microtek.ui.utils.ForegroundService;
import com.csplmrepair.microtek.ui.utils.GlideUtils;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.NetworkCheck;
import com.csplmrepair.microtek.ui.utils.PermissionUtils;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;
import com.csplmrepair.microtek.ui.utils.service.CheckLatestVersionService;
import com.csplmrepair.microtek.ui.utils.service.GPSTracker;
import com.csplmrepair.microtek.ui.utils.validation.ValidationManagerKt;
import com.gauravk.bubblenavigation.BubbleNavigationConstraintView;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;




public class MainActivity extends BaseActivity<ActivityMainBinding, MainAcViewModel> implements GPSTracker.GPSTrackerListener, CheckLatestVersionService.VersionUpdateListener,
        NavigationView.OnNavigationItemSelectedListener {

    SharedPrefs sharedPrefs;
    TextView contactNo, engId, userName;
    TextView nav_app_version,nav_user_number, nav_userName,nav_user_name;
    LinearLayout userInfoLay,tv_nav_logout,home,tv_nav_services,tv_nav_stock, tv_nav_performance, tv_nav_noticeboard, tv_nav_attendance, tv_nav_profile,tv_nav_invoice,
            tv_nav_changePassword,tv_nav_applyLeave, tv_nav_taDa, tv_nav_training, tv_nav_techSupport, tv_nav_depositPayment;
    ImageView navHomeImg,navServiceImg,navStockImg,navPerfoemImg,navNoticeImg,navTrainingImg,navAttendImg,navleaveImg,navExpenseImg,
            navProfileImg,navInvoiceImg,navPasswordImg,navSupportImg,navLogoutImg;

    private RequestQueue requestQueue;

    //MyTermsAlert myTermsAlert;

    public static String termsFlag = "";
    ProgressDialog pd;
    final Handler handler = new Handler();
    private Dialog dialog;
    TextView showingText, cusName;
    CheckBox agreeCheckBox;
    Handler locHandler;
    GPSTracker gpsTracker;
    private static boolean locCallback = true;
    boolean flagCanUpdateLocation = true;
    public static String latitude = "", Longitude = "";
    private Handler mHandler = new Handler();   //run on another Thread to avoid crash
    private Timer mTimer = null;
    private static final String TAG = "error";
    private String VERSION_NAME="";
    private ImageView bottom_service,bottom_stock,bottom_perform,bottom_notice,bottom_attan;
    private LinearLayout navService, navStock, navPerformance, navNotice, navAttendance;
    private TextView txtService, txtStock, txtPerformance, txtNotice, txtAttendance;

    //new code
    @TargetApi(Build.VERSION_CODES.ICE_CREAM_SANDWICH)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setStatusAndNavigation(getBind().main);
//        setStatusBarColor(Color.parseColor("#4CAF50"));

        pd = new ProgressDialog(MainActivity.this);
        pd.setCancelable(false);
        pd.setIndeterminate(false);
        pd.setMessage("Please Wait...");
        gpsTracker = new GPSTracker();
        gpsTracker.setListener(this);
        gpsTracker.init(MainActivity.this);

        sharedPrefs = new SharedPrefs(this);
        SharedPere.Companion.getInstance(this);

        if(mTimer != null) // Cancel if already existed
            mTimer.cancel();
        else
            mTimer = new Timer();   //recreate new

        mTimer.scheduleAtFixedRate(new TimeDisplay(), 0, ForegroundService.notify);

//        try {
//            VERSION_NAME = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
//        } catch (PackageManager.NameNotFoundException e) {
//            e.printStackTrace();
//        }



        try {
            mHandler.post(() -> {
                gpsTracker.onStart();
                if(NetworkCheck.isConnected(MainActivity.this)) {
                    if (getPackageManager().hasSystemFeature(PackageManager.FEATURE_LOCATION_GPS)) {
                        locCallback = true;
                        locMan();
                    }
                    else if (getPackageManager().hasSystemFeature(PackageManager.FEATURE_LOCATION_NETWORK)) {
                        locCallback = true;
                        locMan();
                    }
                    else {
                        //Toast.makeText (MainActivity.this, "Location service is not found in your device", Toast.LENGTH_SHORT).show ();
                    }
                }
                else {
                    // Toast.makeText (MainActivity.this, "Please check your internet connection !", Toast.LENGTH_SHORT).show ();
                }
            });
        } catch (Exception E) {
            E.printStackTrace();
        }


        attendence_status();

        Window window = getWindow();
//        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
//        window.setStatusBarColor(Color.parseColor("#4CAF50"));

        ///new Code
        TextView toolbar_version = findViewById(R.id.toolbar_version);
        TextView toolbar_title = findViewById(R.id.toolbar_title);
        setVersionOnToolbar(toolbar_title,getString(R.string.app_name)); /*live*/ //@kajal_27Jan2026_uncoment
         // setVersionOnToolbar(toolbar_title,true,""); /*Beta*/   //@kajal_27Jan2026_coment

        ImageView stock_download = findViewById(R.id.stock_download);
        ImageView toolbar_home = findViewById(R.id.toolbar_home);
        ImageView image_app = findViewById(R.id.image_app);

        try {
            termsFlag = getIntent().getStringExtra("flag");
        } catch (Exception e) {
            e.printStackTrace();
        }
        bottom_service = findViewById(R.id.bottom_service);
        bottom_stock = findViewById(R.id.bottom_stock);
        bottom_perform = findViewById(R.id.bottom_perform);
        bottom_notice = findViewById(R.id.bottom_notice);
        bottom_attan = findViewById(R.id.bottom_attan);

        GlideUtils.loadGif(this,bottom_service, R.drawable.service_gif);
        GlideUtils.loadGif(this,bottom_stock, R.drawable.stock_gif);
        GlideUtils.loadGif(this,bottom_perform, R.drawable.performance_gif);
        GlideUtils.loadGif(this,bottom_notice, R.drawable.notice_gif);
        GlideUtils.loadGif(this,bottom_attan, R.drawable.attendance_gif);

        navService = findViewById(R.id.navService);
        navStock = findViewById(R.id.navStock);
        navPerformance = findViewById(R.id.navPerformance);
        navNotice = findViewById(R.id.navNotice);
        navAttendance = findViewById(R.id.navAttendance);

        txtService = findViewById(R.id.txtService);
        txtStock = findViewById(R.id.txtStock);
        txtPerformance = findViewById(R.id.txtPerformance);
        txtNotice = findViewById(R.id.txtNotice);
        txtAttendance = findViewById(R.id.txtAttendance);
        userInfoLay = findViewById(R.id.userInfoLay);
        contactNo = findViewById(R.id.contactNo);
        userName = findViewById(R.id.userName);
        engId = findViewById(R.id.engId);


        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        String title = getToolbarHeading("Eng."+sharedPrefs.getUserName(),sharedPrefs.getEngId());
        userName.setText(title);
        toolbar_version.setText(title);

        contactNo.setText(sharedPrefs.getContactNo());
        engId.setText(sharedPrefs.getEngId());

        final NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
        requestQueue = Volley.newRequestQueue(MainActivity.this);

        navigationView.setNavigationItemSelectedListener(this);
        View header = navigationView.getHeaderView(0);
        final DrawerLayout drawer = findViewById(R.id.drawer_layout);
        androidx.appcompat.app.ActionBarDrawerToggle toggle = new androidx.appcompat.app.ActionBarDrawerToggle(this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.setDrawerListener(toggle);
        toggle.syncState();

        final BubbleNavigationConstraintView bubbleNavigationLinearView = findViewById(R.id.top_navigation_constraint);
        setFragment(new ServicesFragment());
        txtService.setTextColor(Color.parseColor("#2196F3"));
        txtService.setTypeface(null, Typeface.BOLD);
        navService.setBackgroundResource(R.drawable.bg_blue_box);

        bubbleNavigationLinearView.setNavigationChangeListener((view, position) -> {

            Window window2 = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);

            switch(position) {
                case 0:
                    window2.setStatusBarColor(Color.parseColor("#4CAF50"));
                    setStatusBarColor(Color.parseColor("#4CAF50"));

                   // setVersionOnToolbar(toolbar_title,true,"Services"); /*beta*/
                    setVersionOnToolbar(toolbar_title,"Services");/*Live*/

                    toolbar_home.setVisibility(View.GONE);
                    userInfoLay.setVisibility(View.VISIBLE);
                    stock_download.setVisibility(View.GONE);
                    setFragment(new ServicesFragment());

                    break;

                case 1:

                    window2. setStatusBarColor(Color.parseColor("#FAA04C"));
                    setStatusBarColor(Color.parseColor("#FAA04C"));

                   // setVersionOnToolbar(toolbar_title,true,"Stock"); /*Beta*/
                    setVersionOnToolbar(toolbar_title,"Stock"); /*live*/

                    userInfoLay.setVisibility(View.GONE);
                    toolbar_home.setVisibility(View.GONE);
                    stock_download.setVisibility(View.VISIBLE);
                    setFragment(new StockFragment());

                    break;

                case 2:
                    window2.setStatusBarColor(Color.parseColor("#173584"));
                    setStatusBarColor(Color.parseColor("#173584"));

                    //setVersionOnToolbar(toolbar_title,true,"Performance"); /*Beta*/
                    setVersionOnToolbar(toolbar_title,"Performance");/*live*/

                    userInfoLay.setVisibility(View.GONE);
                    toolbar_home.setVisibility(View.GONE);
                    stock_download.setVisibility(View.GONE);
                    setFragment(new PerformanceFragment());

                    break;

                case 3:
                    window2.setStatusBarColor(Color.parseColor("#42a5f5"));
                    setStatusBarColor(Color.parseColor("#42a5f5"));

                   // setVersionOnToolbar(toolbar_title,true,"Notice Board");/*beta*/
                    setVersionOnToolbar(toolbar_title,"Notice Board"); /*live*/


                    userInfoLay.setVisibility(View.GONE);
                    toolbar_home.setVisibility(View.GONE);
                    stock_download.setVisibility(View.GONE);
                    setFragment(new NoticeBoardFragment());

                    break;

                case 4:
                    window2.setStatusBarColor(Color.parseColor("#A72121"));
                    setStatusBarColor(Color.parseColor("#A72121"));

                   // setVersionOnToolbar(toolbar_title,true,"Attendance");/*beta*/
                    setVersionOnToolbar(toolbar_title,"Attendance");/*live*/

                    toolbar_home.setVisibility(View.VISIBLE);
                    userInfoLay.setVisibility(View.GONE);
                    stock_download.setVisibility(View.GONE);
                    setFragment(new AttendanceMarkSave());

                    break;
            }
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);

        bottomNav.setOnItemSelectedListener(item -> {

            // Animation
            View iconView = bottomNav.findViewById(item.getItemId());

            if (iconView != null) {

                iconView.animate()
                        .alpha(0.5f)
                        .scaleX(0.8f)
                        .scaleY(0.8f)
                        .setDuration(150)
                        .withEndAction(() ->
                                iconView.animate()
                                        .alpha(1f)
                                        .scaleX(1f)
                                        .scaleY(1f)
                                        .setDuration(150)
                                        .start())
                        .start();
            }

            int id = item.getItemId();

            if (id == R.id.nav_service) {

                setVersionOnToolbar(toolbar_title,"Services");

                toolbar_home.setVisibility(GONE);
                userInfoLay.setVisibility(GONE);
                stock_download.setVisibility(GONE);
                image_app.setVisibility(VISIBLE);

                setFragment(new ServicesFragment());

            }
            else if (id == R.id.nav_stock) {

                setVersionOnToolbar(toolbar_title,"Stock");

                userInfoLay.setVisibility(GONE);
                toolbar_home.setVisibility(GONE);
                stock_download.setVisibility(VISIBLE);
                image_app.setVisibility(GONE);

                setFragment(new StockFragment());

            }
            else if (id == R.id.nav_performance) {

                setVersionOnToolbar(toolbar_title,"Performance");

                userInfoLay.setVisibility(GONE);
                toolbar_home.setVisibility(GONE);
                stock_download.setVisibility(GONE);
                image_app.setVisibility(GONE);

                setFragment(new PerformanceFragment());

            }
            else if (id == R.id.nav_notice) {

                setVersionOnToolbar(toolbar_title,"Notice Board");

                userInfoLay.setVisibility(GONE);
                toolbar_home.setVisibility(GONE);
                stock_download.setVisibility(GONE);
                image_app.setVisibility(GONE);

                setFragment(new NoticeBoardFragment());

            }
            else if (id == R.id.attendance) {

                setVersionOnToolbar(toolbar_title,"Attendance");

                toolbar_home.setVisibility(VISIBLE);
                userInfoLay.setVisibility(GONE);
                stock_download.setVisibility(GONE);
                image_app.setVisibility(GONE);

                setFragment(new AttendanceMarkSave());
            }

            return true;
        });



        navService.setOnClickListener(v -> {
            selectTab(1,toolbar_title,stock_download,toolbar_home,image_app);
        });

        navStock.setOnClickListener(v -> {
            selectTab(2,toolbar_title,stock_download,toolbar_home,image_app);
        });

        navPerformance.setOnClickListener(v -> {
            selectTab(3,toolbar_title,stock_download,toolbar_home,image_app);
        });

        navNotice.setOnClickListener(v -> {
            selectTab(4,toolbar_title,stock_download,toolbar_home,image_app);
        });

        navAttendance.setOnClickListener(v -> {
            selectTab(5,toolbar_title, stock_download, toolbar_home,image_app);
        });

        navHomeImg = header.findViewById(R.id.nav_home_img);
        GlideUtils.loadGif(this,navHomeImg, R.drawable.home_gif);
        home = header.findViewById(R.id.home);
        home.setOnClickListener(view -> {
            if (NetUtils.checkConnection(getApplicationContext())) {

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }
//                bubbleNavigationLinearView.setCurrentActiveItem(0);
                bottomNav.setSelectedItemId(R.id.nav_service);
                selectTab(1,toolbar_title,stock_download,toolbar_home,image_app);
            } else {
                Snackbar.make(drawer, R.string.no_internet_connection, Snackbar.LENGTH_LONG).show();
            }
        });

        navServiceImg = header.findViewById(R.id.nav_service_img);
        GlideUtils.loadGif(this,navServiceImg, R.drawable.service_gif);
        tv_nav_services = header.findViewById(R.id.tv_nav_services);
        tv_nav_services.setOnClickListener(view -> {
            if (NetUtils.checkConnection(getApplicationContext())) {

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }

//                bubbleNavigationLinearView.setCurrentActiveItem(0);
                bottomNav.setSelectedItemId(R.id.nav_service);
                selectTab(1,toolbar_title,stock_download,toolbar_home,image_app);
            } else {
                Snackbar.make(drawer, R.string.no_internet_connection, Snackbar.LENGTH_LONG).show();
            }
        });

        navPerfoemImg = header.findViewById(R.id.nav_perf_img);
        GlideUtils.loadGif(this,navPerfoemImg, R.drawable.performance_gif);
        tv_nav_performance = header.findViewById(R.id.tv_nav_performance);
        tv_nav_performance.setOnClickListener(view -> {
            if (NetUtils.checkConnection(getApplicationContext())) {

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }
//                bubbleNavigationLinearView.setCurrentActiveItem(2);
                bottomNav.setSelectedItemId(R.id.nav_performance);
                selectTab(3,toolbar_title,stock_download,toolbar_home,image_app);
            } else {
                Snackbar.make(drawer, R.string.no_internet_connection, Snackbar.LENGTH_LONG).show();
            }
        });

        navNoticeImg = header.findViewById(R.id.nav_notice_img);
        GlideUtils.loadGif(this,navNoticeImg,R.drawable.notice_gif);
        tv_nav_noticeboard = header.findViewById(R.id.tv_nav_noticeboard);
        tv_nav_noticeboard.setOnClickListener(view -> {
            if (NetUtils.checkConnection(getApplicationContext())) {

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }
//                bubbleNavigationLinearView.setCurrentActiveItem(3);
                bottomNav.setSelectedItemId(R.id.nav_notice);
                selectTab(4,toolbar_title,stock_download,toolbar_home,image_app);
            } else {
                Snackbar.make(drawer, R.string.no_internet_connection, Snackbar.LENGTH_LONG).show();
            }
        });

        navAttendImg = header.findViewById(R.id.nav_attend_img);
        GlideUtils.loadGif(this,navAttendImg,R.drawable.attendance_gif);
        tv_nav_attendance = header.findViewById(R.id.tv_nav_attendance);
        tv_nav_attendance.setOnClickListener(view -> {
            if (NetUtils.checkConnection(getApplicationContext())) {

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }
//                bubbleNavigationLinearView.setCurrentActiveItem(4);
                bottomNav.setSelectedItemId(R.id.attendance);
                selectTab(5,toolbar_title,stock_download,toolbar_home,image_app);

            } else {
                Snackbar.make(drawer, R.string.no_internet_connection, Snackbar.LENGTH_LONG).show();
            }
        });

        navLogoutImg = header.findViewById(R.id.nav_logout_img);
        GlideUtils.loadGif(this,navLogoutImg,R.drawable.logout_gif);
        tv_nav_logout = header.findViewById(R.id.tv_nav_logout);
        tv_nav_logout.setOnClickListener(view -> {
            if (NetUtils.checkConnection(getApplicationContext())) {

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }

                showLogoutDialog();

            } else {
                Snackbar.make(drawer, R.string.no_internet_connection, Snackbar.LENGTH_LONG).show();
            }
        });

        nav_app_version = header.findViewById(R.id.nav_app_version);
//        setVersionOnDrawer(nav_app_version);
        nav_app_version.setText(getToolbarHeading("",""));

        navProfileImg = header.findViewById(R.id.nav_profile_img);
        GlideUtils.loadGif(this,navProfileImg,R.drawable.user_gif);
        tv_nav_profile = header.findViewById(R.id.tv_nav_profile);
        tv_nav_profile.setOnClickListener(view -> {

            if (NetUtils.checkConnection(getApplicationContext())) {

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }
                startActivity(new Intent(MainActivity.this, Profile.class));
            } else {
                Snackbar.make(drawer, R.string.no_internet_connection, Snackbar.LENGTH_LONG).show();
            }
        });

        navInvoiceImg = header.findViewById(R.id.nav_invoice_img);
        GlideUtils.loadGif(this,navInvoiceImg,R.drawable.invoice);
        tv_nav_invoice = header.findViewById(R.id.tv_nav_invoice);
        tv_nav_invoice.setOnClickListener(view -> {

            if (NetUtils.checkConnection(getApplicationContext())) {

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }
                String invoiceUrl = "https://microtek.cancrm.in/wh/invoice_list_eapp.php?eid="
                        + sharedPrefs.getEngId();

                Intent intent = new Intent(MainActivity.this, InvoiceList.class);
                intent.putExtra("urlInvoice", invoiceUrl);
                startActivity(intent);
            } else {
                Snackbar.make(drawer, R.string.no_internet_connection, Snackbar.LENGTH_LONG).show();
            }
        });

        navPasswordImg = header.findViewById(R.id.nav_password_img);
        GlideUtils.loadGif(this,navPasswordImg,R.drawable.pass_gif);
        tv_nav_changePassword = header.findViewById(R.id.tv_nav_changePassword);
        tv_nav_changePassword.setOnClickListener(view -> {
            if (!Utils.checkSimValidation(this, sharedPrefs)) {
                return ;
            }
            if (NetUtils.checkConnection(getApplicationContext())) {

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }
                final BottomSheetDialogFragment myBottomSheetContact = ChangePasswordFragment.newInstance("Modal Bottom Sheet");
                myBottomSheetContact.show(getSupportFragmentManager(), myBottomSheetContact.getTag());
            } else {
                Snackbar.make(drawer, R.string.no_internet_connection, Snackbar.LENGTH_LONG).show();
            }
        });

        navStockImg = header.findViewById(R.id.nav_stock_img);
        GlideUtils.loadGif(this,navStockImg,R.drawable.stock_gif);
        tv_nav_stock = header.findViewById(R.id.tv_nav_stock);
        tv_nav_stock.setOnClickListener(view -> {
            if (NetUtils.checkConnection(getApplicationContext())) {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }
//                bubbleNavigationLinearView.setCurrentActiveItem(1);
                bottomNav.setSelectedItemId(R.id.nav_stock);
                selectTab(2,toolbar_title,stock_download,toolbar_home,image_app);
            } else {
                Snackbar.make(drawer, R.string.no_internet_connection, Snackbar.LENGTH_LONG).show();
            }
        });

        navleaveImg = header.findViewById(R.id.nav_leave_img);
        GlideUtils.loadGif(this,navleaveImg,R.drawable.leave_gif);
        tv_nav_applyLeave = header.findViewById(R.id.tv_nav_applyLeave);
        tv_nav_applyLeave.setOnClickListener(view -> {
            if (NetUtils.checkConnection(getApplicationContext())) {

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }
                startActivity(new Intent(MainActivity.this, LeaveApply.class));

            } else {
                Snackbar.make(drawer, R.string.no_internet_connection, Snackbar.LENGTH_LONG).show();
            }
        });

        navExpenseImg = header.findViewById(R.id.nav_expence_img);
        GlideUtils.loadGif(this,navExpenseImg,R.drawable.expence_gif);
        tv_nav_taDa = header.findViewById(R.id.tv_nav_taDa);
        tv_nav_taDa.setOnClickListener(v -> {
            if (NetUtils.checkConnection(getApplicationContext())) {

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }
                startActivity(new Intent(MainActivity.this, TaDaActivity.class));

            } else {
                Snackbar.make(drawer, R.string.no_internet_connection, Snackbar.LENGTH_LONG).show();
            }
        });

        navTrainingImg = header.findViewById(R.id.nav_training_img);
        GlideUtils.loadGif(this,navTrainingImg,R.drawable.training_gif);
        tv_nav_training = header.findViewById(R.id.tv_nav_training);
        tv_nav_training.setOnClickListener(v -> {
            if (NetUtils.checkConnection(getApplicationContext())) {

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }
                startActivity(new Intent(MainActivity.this, TrainingActivity.class));

            } else {
                Snackbar.make(drawer, R.string.no_internet_connection, Snackbar.LENGTH_LONG).show();
            }
        });

        navSupportImg = header.findViewById(R.id.nav_support_img);
        GlideUtils.loadGif(this,navSupportImg,R.drawable.engineer_gif);
        tv_nav_techSupport = header.findViewById(R.id.tv_nav_techSupport);
        tv_nav_techSupport.setOnClickListener(v -> {
            if (NetUtils.checkConnection(getApplicationContext())) {

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }
                startActivity(new Intent(MainActivity.this, CustomerSupport.class));

            } else {
                Snackbar.make(drawer, R.string.no_internet_connection, Snackbar.LENGTH_LONG).show();
            }
        });
        tv_nav_depositPayment = header.findViewById(R.id.tv_nav_depositPayment);
        tv_nav_depositPayment.setOnClickListener(v -> {
            if (NetUtils.checkConnection(getApplicationContext())) {

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }
                startActivity(new Intent(MainActivity.this, DepositPaymentActivity.class));

            } else {
                Snackbar.make(drawer, R.string.no_internet_connection, Snackbar.LENGTH_LONG).show();
            }
        });

        nav_user_name = header.findViewById(R.id.nav_user_name);
        nav_user_name.setText(sharedPrefs.getUserCode());
        nav_userName = header.findViewById(R.id.nav_userName);
        nav_userName.setText(sharedPrefs.getUserName());
        nav_user_number = header.findViewById(R.id.nav_user_number);
        nav_user_number.setText(sharedPrefs.getContactNo());

        try {
            CheckLatestVersionService.setVersionUpdateListener(this);
            if (!Utils.isMyServiceRunning(CheckLatestVersionService.class, this)) {
                Intent bindIntent = new Intent(this, CheckLatestVersionService.class);
                startService(bindIntent);

            } else {
                Log.d("response:", "CheckLatestVersionService service isn not running");
            }
        }
        catch (Exception e) {Log.d("response:", "CheckLatestVersionService service isn not running");}


    }

    private void selectTab(int tab, TextView toolbar_title,  ImageView stock_download, ImageView toolbar_home,ImageView image_app){

        int normal = Color.parseColor("#777777");

        int selected = Color.parseColor("#2196F3");

        txtService.setTextColor(normal);
        txtService.setTypeface(null, Typeface.NORMAL);
        txtStock.setTextColor(normal);
        txtStock.setTypeface(null, Typeface.NORMAL);
        txtPerformance.setTextColor(normal);
        txtPerformance.setTypeface(null, Typeface.NORMAL);
        txtNotice.setTextColor(normal);
        txtNotice.setTypeface(null, Typeface.NORMAL);
        txtAttendance.setTextColor(normal);
        txtAttendance.setTypeface(null, Typeface.NORMAL);
        navService.setBackgroundColor(Color.parseColor("#ffffff"));
        navStock.setBackgroundColor(Color.parseColor("#ffffff"));
        navPerformance.setBackgroundColor(Color.parseColor("#ffffff"));
        navNotice.setBackgroundColor(Color.parseColor("#ffffff"));
        navAttendance.setBackgroundColor(Color.parseColor("#ffffff"));

        switch (tab){

            case 1:
                txtService.setTextColor(selected);
                txtService.setTypeface(null, Typeface.BOLD);
                setVersionOnToolbar(toolbar_title,"Services");
                navService.setBackgroundResource(R.drawable.bg_blue_box);

                toolbar_home.setVisibility(GONE);
                userInfoLay.setVisibility(GONE);
                stock_download.setVisibility(GONE);
                image_app.setVisibility(VISIBLE);

                setFragment(new ServicesFragment());
                break;

            case 2:
                txtStock.setTextColor(selected);
                txtStock.setTypeface(null, Typeface.BOLD);
                setVersionOnToolbar(toolbar_title,"Stock");
                navStock.setBackgroundResource(R.drawable.bg_blue_box);

                userInfoLay.setVisibility(GONE);
                toolbar_home.setVisibility(GONE);
                stock_download.setVisibility(VISIBLE);
                image_app.setVisibility(GONE);

                setFragment(new StockFragment());

                break;

            case 3:
                txtPerformance.setTextColor(selected);
                txtPerformance.setTypeface(null, Typeface.BOLD);
                setVersionOnToolbar(toolbar_title,"Performance");
                navPerformance.setBackgroundResource(R.drawable.bg_blue_box);

                userInfoLay.setVisibility(GONE);
                toolbar_home.setVisibility(GONE);
                stock_download.setVisibility(GONE);
                image_app.setVisibility(VISIBLE);

                setFragment(new PerformanceFragment());

                break;

            case 4:

                txtNotice.setTextColor(selected);
                txtNotice.setTypeface(null, Typeface.BOLD);
                setVersionOnToolbar(toolbar_title,"Notice Board");
                navNotice.setBackgroundResource(R.drawable.bg_blue_box);

                userInfoLay.setVisibility(GONE);
                toolbar_home.setVisibility(GONE);
                stock_download.setVisibility(GONE);
                image_app.setVisibility(VISIBLE);

                setFragment(new NoticeBoardFragment());
                break;

            case 5:

                txtAttendance.setTextColor(selected);
                txtAttendance.setTypeface(null, Typeface.BOLD);
                setVersionOnToolbar(toolbar_title,"Attendance");
                navAttendance.setBackgroundResource(R.drawable.bg_blue_box);

                toolbar_home.setVisibility(VISIBLE);
                userInfoLay.setVisibility(GONE);
                stock_download.setVisibility(GONE);
                image_app.setVisibility(GONE);

                setFragment(new AttendanceMarkSave());
                break;
        }
    }

    public void setVersionOnDrawer(TextView nav_app_version){
        String version = "12_" + BuildConfig.VERSION_NAME;

        if (BuildConfig.FLAVOR.equalsIgnoreCase(getResources().getString(R.string.microtek))) {

            if (isPaymentVersion()) {
                nav_app_version.setText(new StringBuilder()
                        .append("(PG_")
                        .append(version)
                        .append(")"));
            } else {
                nav_app_version.setText(new StringBuilder()
                        .append("(Live_")
                        .append(version)
                        .append(")"));
            }

        } else if (BuildConfig.FLAVOR.equalsIgnoreCase(
                getResources().getString(R.string.betamicrotek))) {

            nav_app_version.setText(new StringBuilder()
                    .append("(Beta_")
                    .append(version)
                    .append(" )"));

        } else {

            nav_app_version.setText(new StringBuilder()
                    .append("( ")
                    .append(version)
                    .append(" )"));
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PermissionUtils.checkAndRequestPermissions(this);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
//        Utils.checkSimValidation(this,sharedPrefs);

    }

    @Override
    public void onVersionUpdate(String currentVersionName, String versionName) {

        android.app.AlertDialog.Builder alertDialogBuilder = new android.app.AlertDialog.Builder(new ContextThemeWrapper(this,
               androidx.appcompat.R.style.Theme_AppCompat_Light_Dialog));
        alertDialogBuilder.setTitle("Update Available");
        alertDialogBuilder.setMessage("A new version of " + getString(R.string.app_name) + " is available. Please update to version" + " " + " now.");
        alertDialogBuilder.setCancelable(false);
        alertDialogBuilder.setPositiveButton("Update", (dialog, id) -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + getPackageName()));
            startActivity(intent);
            dialog.cancel();
            MainActivity.this.finish();
        });
        alertDialogBuilder.setCancelable(false);
        alertDialogBuilder.show();
        Utils.hideKeyboard(this);
    }



    private void callDialog(String msg, String id) {

        dialog = new Dialog(MainActivity.this);
        Objects.requireNonNull(dialog.getWindow()).requestFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setContentView(R.layout.my_terms_alert);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();

        showingText = dialog.findViewById(R.id.showingText);
        cusName = dialog.findViewById(R.id.cusName);
        agreeCheckBox = dialog.findViewById(R.id.agreeCheckBox);

        TextView linkText = dialog.findViewById(R.id.linkText);
        linkText.setPaintFlags(linkText.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        linkText.setTextColor(Color.parseColor("#42a5f5"));
        linkText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                linkText.setTextColor(Color.parseColor("#660099"));
                Intent viewIntent =
                        new Intent("android.intent.action.VIEW",
                                Uri.parse("http://microtek.cancrm.in/technician_declaration_terms.html"));
                startActivity(viewIntent);

            }
        });


        showingText.setText(msg);
        cusName.setText("I, " + sharedPrefs.getUserName() + "  hereby agree");


        agreeCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {


                String url = SharedPere.Companion.getBaseUrl()+WebApi.POST_TERMS_CON + sharedPrefs.getEngId() + "&engName=" + sharedPrefs.getUserName() + "&agreeFlag=Y" + "&msg_id=" + id;
                postData(url);


            }
        });

    }


    private void postData(String url) {
        pd.show();
        JsonArrayRequest jsonObjectRequest = new JsonArrayRequest(Request.Method.POST, url,
                response -> {
                    pd.dismiss();
                    try {

                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = (JSONObject) response.get(i);
                            String status = obj.has("status") ? obj.getString("status") : "";
                            if (status.equals("1") || status.equals("2")) {
                                dialog.dismiss();
                                Toast.makeText(MainActivity.this, sharedPrefs.getUserName() + ", You Agreed to Microtek Poilicy", Toast.LENGTH_SHORT).show();
                            }else{
                                Toast.makeText(MainActivity.this, "You should agree to the terms and conditions", Toast.LENGTH_SHORT).show();
                            }
                        }


                    } catch (Exception es) {
                        Log.d("error", es.toString());
                    }

                }, error -> Log.d("error", error.toString())
        );

        requestQueue.add(jsonObjectRequest);
    }

    public static boolean alertFlag = false;

    ///new code
    @Override
    public void onBackPressed() {

        if (dialog != null) {
            if (dialog.isShowing()) {
                dialog.setCancelable(false);
            }
        }


        showExitDialog();

    }

    private void showExitDialog() {

        LayoutInflater inflater = (LayoutInflater) getSystemService(LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.exit_logout, null);
        final Dialog dialog = new Dialog(MainActivity.this);
        dialog.setContentView(view);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        view.findViewById(R.id.cancel).setOnClickListener(view12 -> dialog.dismiss());
        view.findViewById(R.id.logoutFinal).setOnClickListener(view1 -> {
            dialog.dismiss();
            finish();
        });
        dialog.show();
    }

    private void showLogoutDialog() {

        LayoutInflater inflater = (LayoutInflater) getSystemService(LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.dialog_logout, null);
        final Dialog dialog = new Dialog(MainActivity.this);
        dialog.setContentView(view);
        Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        view.findViewById(R.id.cancel).setOnClickListener(view12 -> dialog.dismiss());
        ImageView image = view.findViewById(R.id.logout_img);
        GlideUtils.loadGif(this,image,R.drawable.logout_gif);
        view.findViewById(R.id.logoutFinal).setOnClickListener(view1 -> {
            Toast.makeText(this, "You have successfully log out", Toast.LENGTH_SHORT).show();
            sharedPrefs.setPwd("");
            Intent i = new Intent(this, Splash.class);
            i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            this.finish();
        });
        dialog.show();
    }

    private void setFragment(Fragment Fragment) {

        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.content_main, Fragment);
        fragmentTransaction.commit();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        return false;
    }
    ///new code


    @Override
    public void onLocationChanged(Location location) {
        Log.d(TAG, "onLocationChanged:LOC=" + location.toString());

        if (location != null) {

            latitude = String.valueOf(location.getLatitude());

            Longitude = String.valueOf(location.getLongitude());
            StringBuilder result = new StringBuilder();

            if (flagCanUpdateLocation) {
                flagCanUpdateLocation = false;
                if (locCallback) {

                    locCallback = false;

                    locHandler.removeCallbacksAndMessages(null);

                }

            }

        } else {
            if (dialog.isShowing()) {

                dialog.dismiss();
            }
            Toast.makeText(MainActivity.this, "Could not get Location .Please try Again", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onConnectionSuspended(int cause) {
        // Toast.makeText (context, "onConnectionSuspended..", Toast.LENGTH_SHORT).show ();
    }

    @Override
    public void onConnectionFailed(ConnectionResult result) {
        // Toast.makeText (context, "onConnectionFailed..", Toast.LENGTH_SHORT).show ();
    }

    @Override
    public void onConnected(Bundle connectionHint) {
        // Toast.makeText (MainActivity.this, "onConnected..", Toast.LENGTH_SHORT).show ();
    }

    @Override
    @NotNull
    public MainAcViewModel getViewModel() {
        return new ViewModelProvider(this).get(MainAcViewModel.class);
    }

    @Override
    @NotNull
    public ActivityMainBinding getViewBinding() {
        return ActivityMainBinding.inflate(getLayoutInflater());
    }

    public class TimeDisplay extends TimerTask {
        @Override
        public void run() {
            // run on another thread
            mHandler.post(() -> {
                gpsTracker.onStart();
                if (NetworkCheck.isConnected(MainActivity.this)) {


                    if (getPackageManager().hasSystemFeature(PackageManager.FEATURE_LOCATION_GPS)) {

                        Log.d(TAG, "validateRequest:" + "GPS");


                        locCallback = true;


                        locMan();

                    } else if (getPackageManager().hasSystemFeature(PackageManager.FEATURE_LOCATION_NETWORK)) {

                        Log.d(TAG, "validateRequest:" + "NETWORK");


                        locCallback = true;

                        // dialog.show ();

                        locMan();

                    }

                }
            });
        }
    }

    private void locMan() {

        try {

            locHandler = new Handler();


            gpsTracker.checkLocationSettings();

            flagCanUpdateLocation = true;

        } catch (Exception e) {

            e.printStackTrace();

            Toast.makeText(MainActivity.this, "Unable to get location ! Please retry", Toast.LENGTH_SHORT).show();
        }
    }


    public void attendence_status() {
        requestQueue = Volley.newRequestQueue(MainActivity.this);
        sharedPrefs = new SharedPrefs(this);
        String id = sharedPrefs.getEngId();
        String URL = SharedPere.Companion.getBaseUrl()+WebApi.GET_ATTENDANCE_REPORT + getCurrentDate() + "&to=" + getCurrentDate() + "&eng_id=" + id;
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(URL, response -> {
            String resp = response.toString();
            System.out.println("resopnse --- >" + resp);
            parseData(response);
        }, error -> {

        });
        requestQueue.getCache().clear();
        requestQueue.add(jsonArrayRequest);
    }

    private void parseData(JSONArray jsonArray) {

        Log.d("response", "attendance response:" + jsonArray);

        try {
            if (jsonArray.length() > 0) {
                String inTimeStamp = "", outTimeStamp = "", status_in = "", status_out = "", address_in = "", address_out = "";
                for (int i = 0; i < jsonArray.length(); i++) {

                    JSONObject jsonObject = (JSONObject) jsonArray.get(i);
                    inTimeStamp = jsonObject.getString("in_datetime");
                    outTimeStamp = jsonObject.getString("out_datetime");
                    status_in = jsonObject.getString("status_in");
                    status_out = jsonObject.getString("status_out");
                    address_in = jsonObject.getString("address_in");
                    address_out = jsonObject.getString("address_out");

                }
                if (!status_in.isEmpty() && status_out.isEmpty()) {

                    sharedPrefs.setIsAttendanceMarked(true);

                    if (!isMyServiceRunning(ForegroundService.class)) {
                        startService();
                    }

                    Log.d(TAG, "parseData: 1");

                }
                if (!status_out.isEmpty()) {
                    sharedPrefs.setIsAttendanceMarked(false);
                    stopService(new Intent(this, ForegroundService.class));
                    WorkManager.getInstance(this).cancelUniqueWork("LocationData");
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private boolean isMyServiceRunning(Class<?> serviceClass) {
        ActivityManager manager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (serviceClass.getName().equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
    }

    public void startService() {
        Intent serviceIntent = new Intent(this, ForegroundService.class);
        serviceIntent.putExtra("inputExtra", "Foreground Service For Location Tracking");
        ContextCompat.startForegroundService(this, serviceIntent);

    }

}