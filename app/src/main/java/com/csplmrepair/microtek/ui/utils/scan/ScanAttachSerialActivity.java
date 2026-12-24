package com.csplmrepair.microtek.ui.utils.scan;


import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.lifecycle.ViewModel;

import com.budiyev.android.codescanner.CodeScanner;
import com.budiyev.android.codescanner.CodeScannerView;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.databinding.ActivityNewScanBinding;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.ui.service.complaints.pending.inverter.PendingEdit;
import com.csplmrepair.microtek.ui.service.trc.TrcWebActivity;
import com.csplmrepair.microtek.ui.utils.MyAlert;
import com.csplmrepair.microtek.ui.utils.MyAlert2;
import com.csplmrepair.microtek.ui.utils.web.WebViewAttachSerialActivity;

import org.jetbrains.annotations.NotNull;


public class ScanAttachSerialActivity extends BaseActivity<ActivityNewScanBinding, ViewModel> {

    private CodeScanner mCodeScanner;
    private String stractivity ="";
    private String partCode = "", partType = "", engId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setStatusAndNavigation(getBind().main);
        ActivityNewScanBinding binding = getBind();

        partCode = getIntent().getStringExtra("part_code");
        partType = getIntent().getStringExtra("part_type");
        engId = getIntent().getStringExtra("eng_id");


        mCodeScanner = new CodeScanner(this, binding.scannerView);


        mCodeScanner.setDecodeCallback(result -> runOnUiThread(() -> {
            Toast.makeText(getApplicationContext(), result.getText(), Toast.LENGTH_LONG).show();
            Intent intent = new Intent(ScanAttachSerialActivity.this, WebViewAttachSerialActivity.class);
            intent.putExtra("serial", result.getText());
            intent.putExtra("part_code", partCode);
            intent.putExtra("part_type", partType);
            intent.putExtra("eng_id", engId);
            setResult(2002, intent);
            finish();
            onBackPressed();
        }));

        binding.scannerView.setOnClickListener(view -> mCodeScanner.startPreview());

    }



    @Override
    public void onResume() {
        super.onResume();
        if (mCodeScanner != null) {
            mCodeScanner.startPreview();
        }

    }

    @Override
    public void onPause() {
        if (mCodeScanner != null) {
            mCodeScanner.releaseResources();
        }
        super.onPause();
    }


    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    public ActivityNewScanBinding getViewBinding() {
        return ActivityNewScanBinding.inflate(getLayoutInflater());
    }
}
