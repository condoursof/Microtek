package com.csplmrepair.microtek.ui.service.trc;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.databinding.ActivityTrcWebBinding;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;

import org.jetbrains.annotations.NotNull;


public class TrcRepairWebActivity extends BaseActivity<ActivityTrcWebBinding, ViewModel> {

    WebView webView;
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

        setStatusAndNavigation(getBind().rel);
/*
        setContentView(R.layout.activity_trc_web);
*/
        sharedPrefs = new SharedPrefs(this);
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#4CAF50"));
        webView = findViewById(R.id.webView);
        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText("TRC Repair");
        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(view -> onBackPressed());
        webView.clearCache(true);
        webView.clearHistory();
        webView.getSettings().setPluginState(WebSettings.PluginState.ON);
        webView.getSettings().setLoadsImagesAutomatically(true);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.setWebViewClient(new WebViewClient());
        webView.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
        Log.d("TAG", "https://microtek.cancrm.in/asp/job_list_trc_1_eapp.php?usercode=" + sharedPrefs.getUserCode());
        webView.loadUrl("https://microtek.cancrm.in/asp/job_list_trc_1_eapp.php?usercode=" + sharedPrefs.getUserCode());
    }

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public ActivityTrcWebBinding getViewBinding() {
        return ActivityTrcWebBinding.inflate(getLayoutInflater());
    }
}
