package com.csplmrepair.microtek.ui.utils;


import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.lifecycle.ViewModel;

import com.budiyev.android.codescanner.CodeScanner;
import com.budiyev.android.codescanner.CodeScannerView;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.base.BaseActivity;
import com.csplmrepair.microtek.databinding.ActivityNewScanBinding;
import com.csplmrepair.microtek.ui.service.complaints.pending.inverter.PendingEdit;
import com.csplmrepair.microtek.ui.service.complaints.pending.lithium.LithiumEdit;
import com.csplmrepair.microtek.ui.service.trc.TrcWebActivity;
import com.csplmrepair.microtek.ui.stock.dispatched.DispatchStockActivity;
import com.csplmrepair.microtek.ui.stock.returns.FreshReturnSerialActivity;

import org.jetbrains.annotations.NotNull;


public class NewScanActivity extends BaseActivity<ActivityNewScanBinding, ViewModel> {
    private String stractivity = "";
    private int childPos ;
    private CodeScanner mCodeScanner;

    private ActivityNewScanBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
      //  setContentView(R.layout.activity_new_scan);
        setStatusAndNavigation(getBind().main);
        binding = getBind();

        if (getIntent() != null) {
            stractivity = getIntent().getStringExtra("activity");
            if(stractivity.equalsIgnoreCase("chid_fault_reapir_old")){
                childPos = getIntent().getIntExtra("pos",0);
            }

        }

        CodeScannerView scannerView = findViewById(R.id.scanner_view);

        mCodeScanner = new CodeScanner(this, scannerView);

        mCodeScanner.setDecodeCallback(result -> runOnUiThread(() -> {
            Toast.makeText(getApplicationContext(), result.getText(), Toast.LENGTH_LONG).show();
             if (stractivity.equals("chid_part_layout")) {
                PendingEdit.partcodename.setText(result.getText());
            }else if (stractivity.equals("chid_part_layout_li")) {
                LithiumEdit.partcodename.setText(result.getText());
            }else if (stractivity.equals("chid_fault_reapir")) {

                 PendingEdit.partcodename_fault.setText(result.getText());


            }else if (stractivity.equals("chid_fault_reapir_li")) {

                 LithiumEdit.partcodename_fault.setText(result.getText());

            } else if (stractivity.equals("chid_part_pna")) {
                PendingEdit.partcodename_pna.setText(result.getText());
            }else if (stractivity.equals("chid_part_pna_li")) {
                LithiumEdit.partcodename_pna.setText(result.getText());
            } else if (stractivity.equals("myalert2")) {
                MyAlert2.type = "S";
                MyAlert2.editText.setText(result.getText());

            } else if (stractivity.equals("TrcWebActivity")) {
                Intent intent = new Intent(NewScanActivity.this, TrcWebActivity.class);
                intent.putExtra("serial", result.getText());
                setResult(10, intent);
                finish();
            }
            else if(stractivity.equalsIgnoreCase("chid_fault_reapir_old")) {
                 Intent intent = new Intent(NewScanActivity.this, PendingEdit.class);
                 intent.putExtra("serial", result.getText());
                 intent.putExtra("pos", childPos);
                 setResult(2001, intent);
                 finish();
             }
            else if(stractivity.equalsIgnoreCase("chid_fault_reapir_old_li")) {
                 Intent intent = new Intent(NewScanActivity.this, LithiumEdit.class);
                 intent.putExtra("serial", result.getText());
                 intent.putExtra("pos", childPos);
                 setResult(2001, intent);
                 finish();
             }
            else if (stractivity.equals("CommissioningEdit")) {

                 Intent intent = new Intent();
                 intent.putExtra("serial", result.getText());
                 setResult(3001, intent);
                 finish();
             }
            else if(stractivity.equalsIgnoreCase("dispatched")) {
                 Intent intent = new Intent(NewScanActivity.this, DispatchStockActivity.class);
                 intent.putExtra("serial", result.getText());
                 setResult(2001, intent);
                 finish();
             }
            else if(stractivity.equalsIgnoreCase("Return")) {
                 Intent intent = new Intent(NewScanActivity.this, FreshReturnSerialActivity.class);
                 intent.putExtra("serial", result.getText());
                 setResult(2001, intent);
                 finish();
             }else if (stractivity.equals("chid_fault_reapir_new")) {
                 Intent intent = new Intent(NewScanActivity.this, PendingEdit.class);
                 intent.putExtra("serial", result.getText());
                 setResult(2002, intent);
                 finish();
             }else if (stractivity.equals("chid_fault_reapir_new_li")) {
                 Intent intent = new Intent(NewScanActivity.this, LithiumEdit.class);
                 intent.putExtra("serial", result.getText());
                 setResult(2002, intent);
                 finish();
             }
            else {
                MyAlert.editText.setText(result.getText());
            }
            onBackPressed();
        }));

        scannerView.setOnClickListener(view -> mCodeScanner.startPreview());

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
