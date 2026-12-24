package com.csplmrepair.microtek.ui.auth.profile;

import static com.csplmrepair.microtek.ui.server.ServerNameKt.getToolbarHeading;
import static com.csplmrepair.microtek.ui.utils.common.AppVersionControlKt.isPaymentVersion;

import android.annotation.TargetApi;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.lifecycle.ViewModel;

import com.csplmrepair.microtek.BuildConfig;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.databinding.ProfileBinding;
import com.csplmrepair.microtek.ui.MainActivity;
import com.csplmrepair.microtek.ui.Splash;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.ui.utils.GlideUtils;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.google.android.material.snackbar.Snackbar;

import java.util.Objects;

@TargetApi(Build.VERSION_CODES.HONEYCOMB)
public class Profile extends BaseActivity<ProfileBinding, ViewModel> {

    ProgressDialog pDialog;
    TextView txtname, txtnumber, engid, engloc, engcity;
    ProgressDialog prgDialog;
    TextView appVersionTextView, change_Password;
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    SharedPrefs sharedPrefs;
    private String VERSION_NAME="";

    private Button profile_logout;

    private ProfileBinding binding;

    private void dismissProgressDialog() {

        if (pDialog != null && pDialog.isShowing()) {
            pDialog.dismiss();
        }
        if (prgDialog != null && prgDialog.isShowing()) {
            prgDialog.dismiss();
        }
    }

    @Override
    public void onDestroy() {

        dismissProgressDialog();
        super.onDestroy();
    }

    @Override
    public void onResume() {

        super.onResume();
        editor.putString("activity", "Profile");
        editor.commit();
        Utils.checkSimValidation(this,sharedPrefs);
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStatusAndNavigation(getBind().main);
        binding = getBind();
        prgDialog = new ProgressDialog(Profile.this);

        try {
            VERSION_NAME = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        prgDialog.setCancelable(false);
        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(view -> onBackPressed());
        sharedPrefs = new SharedPrefs(Profile.this);
        txtname = findViewById(R.id.er_name);
        txtnumber = findViewById(R.id.contact_number);
        engid = findViewById(R.id.eng_id);
        engloc = findViewById(R.id.eng_loc);
        //empId = rootView.findViewById(R.id.emp_id);
        engcity = findViewById(R.id.eng_city);
        appVersionTextView = findViewById(R.id.appVersionTextView);
        change_Password = findViewById(R.id.change_Password);
        profile_logout = findViewById(R.id.profile_logout);
        sharedPreferences = getApplicationContext().getSharedPreferences("users", Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
        txtname.setText(sharedPrefs.getUserName());
        txtnumber.setText(": " +sharedPrefs.getContactNo());
        engid.setText("Engineer ID : " + sharedPrefs.getEngId());
        engloc.setText(": " +sharedPrefs.getBranch());
        engcity.setText(": " +sharedPrefs.getCity());

        appVersionTextView.setText(getToolbarHeading("",""));

        profile_logout.setOnClickListener(view -> {
            if (NetUtils.checkConnection(getApplicationContext())) {

                showLogoutDialog();

            } else {
                Toast.makeText(Profile.this, R.string.no_internet_connection,Toast.LENGTH_SHORT).show();
            }
        });

    }

    private void showLogoutDialog() {

        LayoutInflater inflater = (LayoutInflater) getSystemService(LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.dialog_logout, null);
        final Dialog dialog = new Dialog(Profile.this);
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
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });
        dialog.show();
    }

    @NonNull
    @Override
    public ViewModel getViewModel() {
        return null;
    }

    @NonNull
    @Override
    public ProfileBinding getViewBinding() {
        return ProfileBinding.inflate(getLayoutInflater());
    }
}
