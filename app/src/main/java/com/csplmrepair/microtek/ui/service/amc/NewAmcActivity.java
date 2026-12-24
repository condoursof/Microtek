package com.csplmrepair.microtek.ui.service.amc;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModel;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.databinding.ActivityNewAmcBinding;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;

public class NewAmcActivity extends BaseActivity<ActivityNewAmcBinding, ViewModel> {

    WebView webView;
    SharedPrefs sharedPrefs;

    private ActivityNewAmcBinding binding;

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
        setStatusAndNavigation(getBind().main);
        binding = getBind();

        sharedPrefs = new SharedPrefs(this);

        TextView toolbar_title = findViewById(R.id.toolbar_title);
        toolbar_title.setText("New AMC");

        ImageView toolbar_back = findViewById(R.id.toolbar_back);
        toolbar_back.setOnClickListener(view -> onBackPressed());

        String url = getIntent().getExtras().getString("url","");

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
    public ActivityNewAmcBinding getViewBinding() {
        return ActivityNewAmcBinding.inflate(getLayoutInflater());
    }
}
