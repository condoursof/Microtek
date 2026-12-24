package com.csplmrepair.microtek.ui.navdrawer;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModel;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.databinding.ActivityInvoiceListBinding;
import com.csplmrepair.microtek.databinding.ActivityNewAmcBinding;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;

public class InvoiceList extends BaseActivity<ActivityInvoiceListBinding, ViewModel> {

    private WebView webView;
    private SharedPrefs sharedPrefs;

    private ActivityInvoiceListBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setStatusAndNavigation(getBind().main);
        binding = getBind();

        sharedPrefs = new SharedPrefs(this);

        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText("Invoice");

        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(view -> onBackPressed());

        String url = getIntent().getExtras().getString("urlInvoice","");


        Log.d("InvoiceURL", "Received URL: " + url);

        if (url == null || url.trim().isEmpty()) {
            Log.e("InvoiceURL", "URL is null or empty");
            return;
        }

        webView = findViewById(R.id.webView);

        webView.clearCache(true);
        webView.clearHistory();
        webView.getSettings().setLoadsImagesAutomatically(true);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);

        webView.loadUrl(url);

    }

    @NonNull
    @Override
    public ViewModel getViewModel() {
        return null;
    }

    @NonNull
    @Override
    public ActivityInvoiceListBinding getViewBinding() {
        return ActivityInvoiceListBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.checkSimValidation(this,sharedPrefs);
    }
}