package com.csplmrepair.microtek.ui.utils.web;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModel;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.databinding.ActivityNewAmcBinding;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;

import java.util.Arrays;


/*I have WebViewActivity it is */
public class WebViewActivity extends BaseActivity<ActivityNewAmcBinding, ViewModel> {


    private static final int CAMERA_PERMISSION_REQUEST = 101;

    private SharedPrefs sharedPrefs;

    private ActivityNewAmcBinding binding;

    private PermissionRequest pendingPermissionRequest;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setStatusAndNavigation(getBind().main);

        binding = getBind();

        sharedPrefs = new SharedPrefs(this);

        TextView toolbarTitle = findViewById(R.id.toolbar_title);

        ImageView toolbarBack = findViewById(R.id.toolbar_back);

        toolbarBack.setOnClickListener(view -> onBackPressed());

        String url = getIntent().getStringExtra("url");

        if (url == null) {
            url = "";
        }

        String title = getIntent().getStringExtra("title");

        if (title != null) {
            toolbarTitle.setText(title);
        }
        
        // Existing JavaScript interface
        binding.webView.addJavascriptInterface(
                new WebAppInterface(WebViewActivity.this),
                "Android"
        );

        // Existing WebView configuration
        binding.webView.getSettings().setLoadsImagesAutomatically(true);

        binding.webView.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);

        // Configure JavaScript and camera permission
        configureWebView();

        // Load website
        binding.webView.loadUrl(url);
    }

    private void grantWebViewCameraPermission(
            PermissionRequest request) {

        if (request == null) {
            return;
        }

        try {

            request.grant(new String[]{
                    PermissionRequest.RESOURCE_VIDEO_CAPTURE
            });

        } catch (Exception e) {

            e.printStackTrace();

            try {
                request.deny();
            } catch (Exception ignored) {
            }
        }
    }

    private void configureWebView() {

        binding.webView.getSettings().setJavaScriptEnabled(true);
        binding.webView.getSettings().setMediaPlaybackRequiresUserGesture(false);
        binding.webView.getSettings().setDomStorageEnabled(true);

        binding.webView.setWebChromeClient(new WebChromeClient() {

            @Override
            public void onPermissionRequest(PermissionRequest request) {

                runOnUiThread(() -> {

                    // Validate website origin
                    Uri origin = request.getOrigin();

                    String host = origin.getHost();

                    boolean isTrustedDomain =
                            "microtek.cancrm.in".equalsIgnoreCase(host)
                                    || "betamicrotek.cancrm.in".equalsIgnoreCase(host);

                    if (!"https".equalsIgnoreCase(origin.getScheme())
                            || !isTrustedDomain) {

                        request.deny();
                        return;
                    }

                    // Check whether camera resource is requested
                    boolean requiresCamera = Arrays.asList(
                            request.getResources()
                    ).contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE);

                    if (!requiresCamera) {
                        request.deny();
                        return;
                    }

                    // Check Android runtime camera permission
                    if (ContextCompat.checkSelfPermission(
                            WebViewActivity.this,
                            Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED) {

                        grantWebViewCameraPermission(request);

                    } else {

                        // Store pending WebView request
                        pendingPermissionRequest = request;

                        ActivityCompat.requestPermissions(
                                WebViewActivity.this,
                                new String[]{
                                        Manifest.permission.CAMERA
                                },
                                CAMERA_PERMISSION_REQUEST
                        );
                    }
                });
            }

            @Override
            public void onPermissionRequestCanceled(
                    PermissionRequest request) {

                if (pendingPermissionRequest == request) {
                    pendingPermissionRequest = null;
                }
            }
        });
    }



    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == CAMERA_PERMISSION_REQUEST) {

            if (pendingPermissionRequest == null) {
                return;
            }

            PermissionRequest request = pendingPermissionRequest;

            pendingPermissionRequest = null;

            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                // Android permission granted
                // Now grant camera access to WebView

                grantWebViewCameraPermission(request);

            } else {

                // Android permission denied

                request.deny();
            }
        }
    }

    public class WebAppInterface {

        Context context;

        WebAppInterface(Context context) {
            this.context = context;
        }

        @JavascriptInterface
        public void scanQRCode() {

            ((Activity) context).runOnUiThread(() -> {

                Toast.makeText(
                        context,
                        "Scan button clicked",
                        Toast.LENGTH_SHORT
                ).show();

            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        Utils.checkSimValidation(this, sharedPrefs);
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    protected void onDestroy() {

        if (pendingPermissionRequest != null) {

            try {
                pendingPermissionRequest.deny();
            } catch (Exception ignored) {
            }

            pendingPermissionRequest = null;
        }

        binding.webView.stopLoading();

        binding.webView.destroy();

        super.onDestroy();
    }

    @NonNull
    @Override
    public ViewModel getViewModel() {
        return null;
    }

    @NonNull
    @Override
    public ActivityNewAmcBinding getViewBinding() {
        return ActivityNewAmcBinding.inflate(getLayoutInflater());
    }


}



