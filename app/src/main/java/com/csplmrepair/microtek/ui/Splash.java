package com.csplmrepair.microtek.ui;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.csplmrepair.microtek.ui.auth.profile.login.Login;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.utils.ProgressView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Splash extends Activity {

    public static final int REQUEST_ID_MULTIPLE_PERMISSIONS = 0;
    private static int SPLASH_TIME_OUT = 2 * 1000;
    private ProgressView progressView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.splash);

        progressView = findViewById(R.id.progress);
        Animation a = AnimationUtils.loadAnimation(this, R.anim.progress_anim);
        a.setDuration(1000);
        progressView.startAnimation(a);

        List<String> permissionsNeeded = checkAndRequestPermissions(this);

        if (permissionsNeeded.isEmpty()) {
            proceedToLogin();
        }
    }

    public List<String> checkAndRequestPermissions(Activity activity) {

        // Check permissions
        int camera = ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA);
        int storage = ContextCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE);
        int storage1 = ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_EXTERNAL_STORAGE);
        int loc1 = ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION);
        int loc2 = ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_COARSE_LOCATION);
        int wi = ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_WIFI_STATE);
        int network_state = ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_NETWORK_STATE);
        int cal = ContextCompat.checkSelfPermission(activity, Manifest.permission.CALL_PHONE);
        int callog = ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_CALL_LOG);
        int phstate = ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_PHONE_STATE);
        int notification = ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS);
        int phoneNumber = ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_PHONE_NUMBERS);

        // List of permissions that need to be requested
        List<String> listPermissionNeeded = new ArrayList<>();

        if (camera != PackageManager.PERMISSION_GRANTED) {
            listPermissionNeeded.add(Manifest.permission.CAMERA);
        }
        if (phoneNumber != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            listPermissionNeeded.add(Manifest.permission.READ_PHONE_NUMBERS);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (storage != PackageManager.PERMISSION_GRANTED) {
                listPermissionNeeded.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            }
            if (storage1 != PackageManager.PERMISSION_GRANTED) {
                listPermissionNeeded.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            }
        }
        if (loc1 != PackageManager.PERMISSION_GRANTED) {
            listPermissionNeeded.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }
        if (loc2 != PackageManager.PERMISSION_GRANTED) {
            listPermissionNeeded.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        }
        if (wi != PackageManager.PERMISSION_GRANTED) {
            listPermissionNeeded.add(Manifest.permission.ACCESS_WIFI_STATE);
        }
        if (network_state != PackageManager.PERMISSION_GRANTED) {
            listPermissionNeeded.add(Manifest.permission.ACCESS_NETWORK_STATE);
        }
        if (cal != PackageManager.PERMISSION_GRANTED) {
            listPermissionNeeded.add(Manifest.permission.CALL_PHONE);
        }
        if (callog != PackageManager.PERMISSION_GRANTED) {
            listPermissionNeeded.add(Manifest.permission.READ_CALL_LOG);
        }
        if (phstate != PackageManager.PERMISSION_GRANTED) {
            listPermissionNeeded.add(Manifest.permission.READ_PHONE_STATE);
        }
        if (notification != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            listPermissionNeeded.add(Manifest.permission.POST_NOTIFICATIONS);
        }

        // Request permissions if needed
        if (!listPermissionNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(activity, listPermissionNeeded.toArray(new String[0]), REQUEST_ID_MULTIPLE_PERMISSIONS);
        }

        return listPermissionNeeded;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_ID_MULTIPLE_PERMISSIONS) {

            Map<String, Integer> perms = new HashMap<>();

            for (String permission : permissions) {
                perms.put(permission, PackageManager.PERMISSION_GRANTED);
            }

            // Fill with actual results from user
            if (grantResults.length > 0) {
                for (int i = 0; i < permissions.length; i++) {
                    perms.put(permissions[i], grantResults[i]);
                }

                // Check for all permissions
                boolean allGranted = true;
                for (String permission : perms.keySet()) {
                    if (perms.get(permission) != PackageManager.PERMISSION_GRANTED) {
                        allGranted = false;
                        break;
                    }
                }

                if (allGranted) {
                    // All permissions are granted, proceed to login
                    proceedToLogin();
                } else {
                    proceedToLogin();
                    // Some permissions are denied, show a message or close the app
                  //  showPermissionDeniedMessage();
                }
            }
        }
    }

    private void proceedToLogin() {
        new Handler().postDelayed(() -> {
            startActivity(new Intent(Splash.this, Login.class));
            finish();
        }, SPLASH_TIME_OUT);
    }

    private void showPermissionDeniedMessage() {
        // Show a message to the user explaining why the permissions are needed
        Toast.makeText(this, "Some permissions are denied. The app might not function properly.", Toast.LENGTH_LONG).show();
        // Optionally, you can redirect the user to the settings or exit the app
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
