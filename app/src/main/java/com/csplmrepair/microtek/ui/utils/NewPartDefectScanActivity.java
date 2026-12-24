package com.csplmrepair.microtek.ui.utils;


import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.budiyev.android.codescanner.CodeScanner;
import com.budiyev.android.codescanner.DecodeCallback;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.stock.defective.PartFoundDefectiveActivity;
import com.csplmrepair.microtek.ui.stock.defective.PartFoundDefectiveWMSActivity;
import com.google.zxing.Result;

import  com.budiyev.android.codescanner.CodeScannerView;

public class NewPartDefectScanActivity extends AppCompatActivity {
    private CodeScanner mCodeScanner;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate (savedInstanceState);
        setContentView (R.layout.activity_new_scan);

        CodeScannerView  scannerView = findViewById (R.id.scanner_view);

        mCodeScanner = new CodeScanner (this, scannerView);

        mCodeScanner.setDecodeCallback (result -> runOnUiThread (() -> {
            Toast.makeText (getApplicationContext (), result.getText (), Toast.LENGTH_LONG).show ();
            Intent intent = new Intent (NewPartDefectScanActivity.this, PartFoundDefectiveWMSActivity.class);
            intent.putExtra ("result", result.getText());
            setResult (9, intent);
            finish ();
        }));

        scannerView.setOnClickListener(view -> mCodeScanner.startPreview());

    }

    @Override
    public void onResume() {
        super.onResume ();
        if (mCodeScanner != null) {
            mCodeScanner.startPreview ();
        }

    }

    @Override
    public void onPause() {
        if (mCodeScanner != null) {
            mCodeScanner.releaseResources ();
        }
        super.onPause ();
    }


}
