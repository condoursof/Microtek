package com.csplmrepair.microtek.ui.service.trc;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.csplmrepair.microtek.ui.utils.NewScanActivity;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;


public class TrcWebActivity extends AppCompatActivity {

    WebView webView;
    EditText editx;
    TextView scanTextView;
    ImageView barcode, im_validate;
    LinearLayout edtx_layout;
    SharedPrefs sharedPrefs;

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onResume() {

        super.onResume();
        Utils.checkSimValidation(this, sharedPrefs);
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trc_web);
        sharedPrefs = new SharedPrefs(this);
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#4CAF50"));
        webView = findViewById(R.id.webView);
        edtx_layout = findViewById(R.id.edtx_layout);
        editx = findViewById(R.id.editx);
        barcode = findViewById(R.id.barcode);
        im_validate = findViewById(R.id.im_validate);
        im_validate.setOnClickListener(v -> {
            GetData(editx.getText().toString().trim());
        });
        scanTextView = findViewById(R.id.scanTextView);
        scanTextView.setOnClickListener(v -> {
            editx.setText("");
            GetData("");
        });
        edtx_layout.setVisibility(View.VISIBLE);
        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText("TRC Create");
        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(view -> onBackPressed());

        barcode.setOnClickListener(v -> {
            Intent intent = new Intent(TrcWebActivity.this, NewScanActivity.class);
            intent.putExtra("activity", "TrcWebActivity");
            startActivityForResult(intent, 10);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        try {
            if (requestCode == 10 && data != null) {
                editx.setText(data.getStringExtra("serial"));
                GetData(editx.getText().toString().trim());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void GetData(String serila) {
        //https://microtek.cancrm.in/asp/complaint_make_trc_new_1_eapp.php?usercode=
        String url = "https://microtek.cancrm.in/asp/complaint_make_trc_new_1_eapp_tst.php?usercode=" + sharedPrefs.getUserCode() + "&serial_no=" + serila;
        webView.clearCache(true);
        webView.clearHistory();
        webView.getSettings().setPluginState(WebSettings.PluginState.ON);
        webView.getSettings().setLoadsImagesAutomatically(true);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
        //  Log.d("TAG", "https://microtek.cancrm.in/asp/complaint_make_trc_new_1_eapp.php?usercode=" + sharedPrefs.getUserCode());
        //  webView.loadUrl("https://microtek.cancrm.in/asp/complaint_make_trc_new_1_eapp.php?usercode=" + sharedPrefs.getUserCode() + "&serial_no=" + serila);
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.show();

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
            }

            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                //Toast.makeText(ContestActivity.this, "Error:" + description, Toast.LENGTH_SHORT).show();

            }
        });
        webView.loadUrl(url);

    }
}
