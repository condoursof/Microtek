package com.csplmrepair.microtek.ui.auth.profile.login;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import static com.csplmrepair.microtek.ui.server.ServerNameKt.getToolbarHeading;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputType;
import android.util.Log;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.LoginModel;
import com.csplmrepair.microtek.ui.MainActivity;
import com.csplmrepair.microtek.ui.auth.forgetpasseord.SendOtp;
import com.csplmrepair.microtek.ui.utils.GlideUtils;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;
import com.csplmrepair.microtek.ui.utils.service.CheckLatestVersionService;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.messaging.FirebaseMessaging;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;

public class Login extends AppCompatActivity implements View.OnClickListener, CheckLatestVersionService.VersionUpdateListener {

    String[] permissionArrays = new String[]{Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE};
    SharedPrefs sharedPrefs;
    private ProgressDialog alertDialog;
    private ImageView imageView, hidePassword,loginUser,loginPass;
    private EditText login, password;
    private Button log;
    private HashMap<String, String> queryValues;
    private String lg, pass;
    private String username;
    TextView change,app_version;
    String Token = "";
    private RequestQueue requestQueue;
    String termsFlag = "";
    final Handler handler = new Handler();
    ProgressDialog pd;
    private LoginViewModel viewModel;

    private String VERSION_NAME="";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        setContentView(R.layout.login);

        View rootView = findViewById(android.R.id.content);

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            int imeHeight = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
            v.setPadding(0, 0, 0, imeHeight);
            return insets;
        });


        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
//        window.setStatusBarColor(Color.parseColor("#173584"));


        try {
            VERSION_NAME = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }

        initView();
        initCompoment();

        initListener();
        initObserver();

        updateBaseUrl();
        app_version.setText(getToolbarHeading("",""));

    }

    private void updateBaseUrl() {
       //betaTesting(true); /*beta*/
       betaTesting(false); /*live*/
    }

    private void checkVersionUpdated() {
        try {
            if (!Utils.isMyServiceRunning(CheckLatestVersionService.class, this)) {
                Intent bindIntent = new Intent(this, CheckLatestVersionService.class);
                startService(bindIntent);
            } else {
                Log.d("response:", "CheckLatestVersionService service isn not running");
            }
        } catch (Exception e) {
            Log.d("response:", "CheckLatestVersionService service isn not running");
        }
    }

    private void initObserver() {

        viewModel.baseUrlModel.observe(this, baseUrlModel -> {
            if(baseUrlModel!=null){
                if(baseUrlModel.getDomain()!=null && !baseUrlModel.getDomain().isEmpty()){

                    SharedPere.Companion.setBaseUrl(baseUrlModel.getDomain());
                    autoLoginUser();
                    checkVersionUpdated();

                    app_version.setText(getToolbarHeading("",""));

                }else{
                   Toast.makeText(Login.this, "Base Url is not Found", Toast.LENGTH_SHORT).show();
                }
            }
        });

        viewModel.loginUserLiveData.observe(this, loginModel -> {
            if(loginModel!=null){

                if(Utils.allowSIMValidation()){
                    String msg = viewModel.phoneNumberVerification(Login.this,loginModel.getContactNo());
                    if(msg!=null){
                        if(msg.startsWith("SIM")){
                            showExitDialog("Please log in using your registered mobile number "+loginModel.getContactNo().substring(0,2)+"*****"+loginModel.getContactNo().substring(7,10),
                                    "To update new number or any other  queries  please contact the CRM Team.");
                        }
                        else{
                            Toast.makeText(Login.this, msg, Toast.LENGTH_SHORT).show();
                        }


                    }
                    else{
                        updateComplaint(loginModel);
                        sucessfulLogin();
                        Toast.makeText(Login.this, "Login Successful", Toast.LENGTH_SHORT).show();
                    }
                }
                else{
                    updateComplaint(loginModel);
                    sucessfulLogin();
                    Toast.makeText(Login.this, "Login Successful", Toast.LENGTH_SHORT).show();
                }


            }
        });

        viewModel.termConditionModel.observe(this, termConditionModel -> {
            if (termConditionModel != null) {
                termsFlag = termConditionModel.getAgrementFlag();
                if (termConditionModel.getAgrementFlag().equalsIgnoreCase("Y")) {
                    sharedPrefs.setTermFlag(true);
                }
            }
        });

        viewModel.getLoaderLiveData().observe(this, aBoolean -> {
            if(aBoolean){
                pd.show();
            }else{
                pd.dismiss();
            }
        });

        viewModel.getErrorLiveData().observe(this, s -> Toast.makeText(Login.this, s, Toast.LENGTH_SHORT).show());
        viewModel.getMessageLiveData().observe(this, s -> Toast.makeText(Login.this, s, Toast.LENGTH_SHORT).show());

    }

    private void showExitDialog(String title,String msg) {

        LayoutInflater inflater = (LayoutInflater) getSystemService(LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.exit_logout, null);

        final Dialog dialog = new Dialog(this);
        dialog.setContentView(view);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        ((TextView)  view.findViewById(R.id.title)).setText(title);
        ((TextView)  view.findViewById(R.id.msg)).setText(msg);
        ((Button)  view.findViewById(R.id.logoutFinal)).setVisibility(VISIBLE);
        ((Button)  view.findViewById(R.id.cancel)).setVisibility(GONE);
        ((Button)  view.findViewById(R.id.logoutFinal)).setText("OK");

        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        view.findViewById(R.id.logoutFinal).setOnClickListener(view12 -> dialog.dismiss());


        dialog.show();
    }

    private boolean isbtnClicked = false;
    private void autoLoginUser() {

        if(!sharedPrefs.getPwd().isEmpty()) {
            password.setText(sharedPrefs.getPwd());
            login.setText(sharedPrefs.getLoginId());
            getUser();
        }

        if(isbtnClicked){
            getUser();
            isbtnClicked = false;
        }

    }

    private void initListener() {
        log.setOnClickListener(this);
        change.setOnClickListener(this);
        imageView.setOnClickListener(this);
        hidePassword.setOnClickListener(this);
    }

    private void initView() {
        login = (EditText) findViewById(R.id.login);
        imageView = (ImageView) findViewById(R.id.showPassword);
        hidePassword = (ImageView) findViewById(R.id.hidePassword);
        password = (EditText) findViewById(R.id.password);
        log = (Button) findViewById(R.id.log);
        change = (TextView) findViewById(R.id.register);
        app_version = (TextView) findViewById(R.id.app_version);
        loginUser = (ImageView) findViewById(R.id.login_user);
        loginPass = (ImageView)findViewById(R.id.login_pass);
    }

    private void initCompoment() {

        CheckLatestVersionService.setVersionUpdateListener(this);

        requestQueue = Volley.newRequestQueue(Login.this);

        sharedPrefs = new SharedPrefs(this);

        pd = new ProgressDialog(this);
        pd.setMessage("Loading...");
        pd.setIndeterminate(false);
        pd.setCancelable(false);

        alertDialog = new ProgressDialog(this);
        alertDialog.setMessage("Please wait...");

        FirebaseInstanceId.getInstance().getInstanceId().addOnSuccessListener(Login.this, instanceIdResult -> {
            Token = instanceIdResult.getToken();
            FirebaseMessaging.getInstance().subscribeToTopic("global");
        });

        GlideUtils.loadGif(this,loginUser,R.drawable.user_gif);
        GlideUtils.loadGif(this,loginPass,R.drawable.pass_gif);

        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);


        SharedPere.Companion.getInstance(this);
    }

    private void checkRunTimePermission() {

        requestPermissions(permissionArrays, 100);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 100) {

            for (int i = 0; i < grantResults.length; i++) {

                String permission = permissions[i];

                if (grantResults[i] == PackageManager.PERMISSION_DENIED) {

                    boolean showRationale = ActivityCompat.shouldShowRequestPermissionRationale(Login.this, permission);

                    if(showRationale) {
                        alertView();
                    }
                }
            }

        }
    }

    private void alertView() {

        AlertDialog.Builder dialog = new AlertDialog.Builder(Login.this, android.R.style.Theme_DeviceDefault_Dialog);

        dialog.setTitle("Permission Denied").setInverseBackgroundForced(true)
                .setMessage(getResources().getString(R.string.permission_denied))
                .setNegativeButton("I'M SURE", (dialoginterface, i) -> dialoginterface.dismiss()).setPositiveButton("RE-TRY", (dialoginterface, i) -> {
                    dialoginterface.dismiss();
                    checkRunTimePermission();
                }).show();

    }

    @Override
    public void onClick(View v) {

        if (v == log) {
            if(validateUser()){
               isbtnClicked = true;
               // getUser();
                updateBaseUrl();
            }
        }

        else if (v == change) {
            login.setText("");
            password.setText("");
            Intent intent = new Intent(Login.this, SendOtp.class);
            startActivity(intent);
        }
        else if (v == imageView) {
            password.setInputType(InputType.TYPE_TEXT_VARIATION_PASSWORD);
            imageView.setVisibility(View.GONE);
            hidePassword.setVisibility(View.VISIBLE);
            imageView.setEnabled(false);
            hidePassword.setEnabled(true);
        }
        else if (v == hidePassword) {
            password.setInputType(129);
            imageView.setVisibility(View.VISIBLE);
            hidePassword.setVisibility(View.GONE);
            imageView.setEnabled(true);
            hidePassword.setEnabled(false);
        }
    }

    private boolean validateUser() {

        if(login.getText()==null && password.getText()==null){
            Toast.makeText(this, "User Id  & Password Can't be Empty", Toast.LENGTH_SHORT).show();
            return false;
        }
        if(login.getText().toString().isEmpty()){
            Toast.makeText(this, "Please Enter User Id", Toast.LENGTH_SHORT).show();
            return false;
        }

        if(password.getText().toString().isEmpty()){
            Toast.makeText(this, "Please Enter Password", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    public void getUser() {

        lg = login.getText().toString().trim();
        username = lg;

        if (lg.contains(" ")) {
            username = lg.replaceAll("\\s+", "");
        }

        pass = password.getText().toString().trim();

        String versionName ="";

        try {
            versionName = getPackageManager().getPackageInfo(getPackageName(), 0).versionName==null?"":getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            Log.d("TAG", "getUser: "+e.getMessage());
        }

        viewModel.UserLogin(lg,pass,versionName,Token);

    }

    public void updateComplaint(LoginModel loginModel) {

        if(!sharedPrefs.getTermFlag()){
            viewModel.termCondition(sharedPrefs.getEngId());
        }

        if (loginModel != null) {

            queryValues = new HashMap<>();
            queryValues.put("name", loginModel.getUsername());
            queryValues.put("contact_no",loginModel.getContactNo());
            queryValues.put("eng_id",loginModel.getUsercode());
            queryValues.put("branch",loginModel.getBranchName());
            queryValues.put("city",loginModel.getCity());

            sharedPrefs.removeType();
            sharedPrefs.setEngId(loginModel.getUsercode());
            sharedPrefs.setUserCode(loginModel.getUsercode());
            sharedPrefs.setBranch(loginModel.getBranchName());
            sharedPrefs.setContactNo(loginModel.getContactNo());
            sharedPrefs.setAppToken(loginModel.getAppToken());
            sharedPrefs.setCity(loginModel.getCity());
            sharedPrefs.setPwd(password.getText().toString().trim());
            sharedPrefs.setLoginId(login.getText().toString());
            sharedPrefs.setUserName(loginModel.getUsername());
            sharedPrefs.setType(loginModel.getTrcFlag());

        }

    }
    private void sucessfulLogin() {
        Intent intent = new Intent(Login.this, MainActivity.class);
        intent.putExtra("flag", termsFlag);
        startActivity(intent);
        finish();

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    @Override
    public void onVersionUpdate(String currentVersionName, String versionName) {

        Log.d("versionUpdate", currentVersionName + "versionName" + versionName);
        android.app.AlertDialog.Builder alertDialogBuilder = new android.app.AlertDialog.Builder(new ContextThemeWrapper(this,
                androidx.appcompat.R.style.Theme_AppCompat_Light_Dialog));
        alertDialogBuilder.setTitle("Update Available");
        alertDialogBuilder.setMessage("A new version of " + getString(R.string.app_name) + " is available. Please update to version " + versionName + " now.");
        alertDialogBuilder.setCancelable(false);
        alertDialogBuilder.setPositiveButton("Update", (dialog, id) -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + getPackageName()));
            startActivity(intent);
            dialog.cancel();
            Login.this.finish();
        });
        alertDialogBuilder.setCancelable(false);
        alertDialogBuilder.show();
        Utils.hideKeyboard(this);
    }




    private void betaTesting(boolean isBeta){
        if(isBeta){
            viewModel.requestBaseUrl(true); /*Beta*/ //@kajal_27Jan2026_uncoment
            SharedPere.Companion.setBaseUrl("https://beta.microtek.cancrm.in/API/");
        }else{
            SharedPere.Companion.setBaseUrl("https://microtek.cancrm.in/API/");
            viewModel.requestBaseUrl(false); /*live*/ //@kajal_27Jan2026_coment
        }

    }

}
