package com.csplmrepair.microtek.ui.utils;

import android.os.PersistableBundle;
import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;

import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.databinding.ActivityBarcodePortraitBinding;
import com.journeyapps.barcodescanner.CaptureManager;
import com.journeyapps.barcodescanner.CompoundBarcodeView;

import org.jetbrains.annotations.NotNull;

public class BarcodePortrait extends BaseActivity<ActivityBarcodePortraitBinding, ViewModel> {

    private CaptureManager capture;
    private CompoundBarcodeView barcodeScannerView;

    private ActivityBarcodePortraitBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setStatusAndNavigation(findViewById(R.id.barcode_portrait));
        binding = getBind();

        capture = new CaptureManager(this, findViewById(R.id.scanner));

        capture.initializeFromIntent(getIntent(), savedInstanceState);

        capture.decode();


    }



    @Override
    protected void onResume() {
        super.onResume();
        capture.onResume();
    }



    @Override
    protected void onPause() {
        super.onPause();
        capture.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        capture.onDestroy();
    }

    @Override
    public void onSaveInstanceState(Bundle outState, PersistableBundle outPersistentState) {
        super.onSaveInstanceState(outState);
        capture.onSaveInstanceState(outState);
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        capture.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {

        Log.d("TAG", "onKeyDownCapture: "+capture);

        Log.d("TAG", "onKeyDown: "+findViewById(R.id.scanner).onKeyDown(keyCode, event));

        return findViewById(R.id.scanner).onKeyDown(keyCode, event) || super.onKeyDown(keyCode, event);
    }

    @Override
    @NotNull
    public ViewModel getViewModel() {
        return null;
    }

    @Override
    @NotNull
    public ActivityBarcodePortraitBinding getViewBinding() {
        return ActivityBarcodePortraitBinding.inflate(getLayoutInflater());
    }
}
