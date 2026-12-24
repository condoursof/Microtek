package com.csplmrepair.microtek.ui.utils.web;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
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
import com.csplmrepair.microtek.databinding.ActivityWebviewAttachSerialBinding;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.ui.utils.NewScanActivity;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.scan.ScanAttachSerialActivity;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;





public class WebViewAttachSerialActivity extends BaseActivity<ActivityWebviewAttachSerialBinding, ViewModel> {

    private static final int CAMERA_PERMISSION_REQUEST = 101;
    private SharedPrefs sharedPrefs;
    private ActivityWebviewAttachSerialBinding binding;
    private PermissionRequest pendingPermissionRequest;
    private String url = "", title = "", partCode = "", partType = "", engId = "";



    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setStatusAndNavigation(getBind().main);
        binding = getBind();



        initIntent();
        initComponent();
        initListener();



    }

    private void initListener() {

        binding.toolbarBack.setOnClickListener(view -> onBackPressed());
        binding.barcode.setOnClickListener(view -> {
            Intent intent = new Intent(WebViewAttachSerialActivity.this, ScanAttachSerialActivity.class);
            intent.putExtra("part_code", partCode);
            intent.putExtra("part_type", partType);
            intent.putExtra("eng_id", engId);
            startActivityForResult(intent, 2002);
        });

    }

    private void initComponent() {

        if (title != null) {
            binding.toolbarTitle.setText(title);
        }

        sharedPrefs = new SharedPrefs(this);

        configureWebView();

    }


    private void initIntent() {

       url = getIntent().getStringExtra("url");
       title = getIntent().getStringExtra("title");
       partCode = getIntent().getStringExtra("part_code");
       partType = getIntent().getStringExtra("part_type");
       engId = getIntent().getStringExtra("eng_id");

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

        binding.webView.addJavascriptInterface(new WebAppInterface(WebViewAttachSerialActivity.this), "Android");
        binding.webView.getSettings().setLoadsImagesAutomatically(true);
        binding.webView.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);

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
                            WebViewAttachSerialActivity.this,
                            Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED) {

                        grantWebViewCameraPermission(request);

                    } else {

                        // Store pending WebView request
                        pendingPermissionRequest = request;

                        ActivityCompat.requestPermissions(
                                WebViewAttachSerialActivity.this,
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

        binding.webView.loadUrl(url);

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
    public ActivityWebviewAttachSerialBinding getViewBinding() {
        return ActivityWebviewAttachSerialBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if(resultCode== 2002){

            if(data!=null){

                String serial = data.getStringExtra("serial");
                String part_code = data.getStringExtra("part_code");
                String part_type = data.getStringExtra("part_type");
                String eng_id = data.getStringExtra("eng_id");

                if (serial != null && !serial.trim().isEmpty()) {

                    refreshWebView(serial, part_code, part_type, eng_id);
                }


            }
        }
    }

    private void refreshWebView(String serial2,
                                String partCode,
                                String partType,
                                String engId) {

        String serial = Base64.encodeToString(
                serial2.getBytes(StandardCharsets.UTF_8),
                Base64.DEFAULT
        );


        try {

            Uri uri = Uri.parse(binding.webView.getUrl());

            Uri updatedUri = uri.buildUpon()
                    .appendQueryParameter("serialno", serial)
                    .appendQueryParameter("partcode", partCode)
                    .appendQueryParameter("parttype", partType)
                    .appendQueryParameter("engid", engId)
                    .build();

            binding.webView.loadUrl(updatedUri.toString());

        } catch (Exception e) {
            Toast.makeText(this,"catch: "+e.getMessage(),Toast.LENGTH_LONG).show();
        }
    }
}



