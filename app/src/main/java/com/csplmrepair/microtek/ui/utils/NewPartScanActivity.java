package com.csplmrepair.microtek.ui.utils;


import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.budiyev.android.codescanner.CodeScanner;
import com.budiyev.android.codescanner.CodeScannerView;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.stock.receive.ReceveStockWithImageActivity;


public class NewPartScanActivity extends AppCompatActivity {
     private CodeScanner mCodeScanner;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_scan);

        CodeScannerView scannerView = findViewById (R.id.scanner_view);

        mCodeScanner = new CodeScanner(this, scannerView);

        String challan = getIntent().getStringExtra("challan");

        mCodeScanner.setDecodeCallback(result -> runOnUiThread(() -> {
           // Toast.makeText(getApplicationContext(), result.getText(), Toast.LENGTH_LONG).show();
            Intent intent = new Intent(NewPartScanActivity.this, ReceveStockWithImageActivity.class);
            intent.putExtra("result", result.getText());
            intent.putExtra("challan", challan);
            setResult(5, intent);
            finish();
        }));

        scannerView.setOnClickListener (new View.OnClickListener () {
            @Override
            public void onClick(View view) {
                mCodeScanner.startPreview ();
            }
        });

    }


    @Override
    public void onResume() {
        super.onResume();
        if (mCodeScanner != null) {
            mCodeScanner.startPreview ();
        }

    }

    @Override
    public void onPause() {
        if (mCodeScanner != null) {
            mCodeScanner.releaseResources ();
        }
        super.onPause();
    }


}
