package com.csplmrepair.microtek.ui.service.shared;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import com.csplmrepair.microtek.ui.utils.SignatureMainLayout;

public class CustomerSignatureActivity extends AppCompatActivity {

    String signatureImagePath;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        getWindow().setStatusBarColor(Color.parseColor("#173584"));

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        signatureImagePath =  getIntent().getStringExtra("signatureImagePath");
        LinearLayout view = new SignatureMainLayout(this,signatureImagePath);

        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sysBars.left, sysBars.top, sysBars.right, sysBars.bottom);
            return insets;
        });

        view.setBackgroundColor(Color.parseColor("#173584"));
        view.setFitsSystemWindows(true);

        setContentView(view);
    }



    @Override
    public void onBackPressed() {

        Intent intent = getIntent();
        intent.putExtra("signatureImagePath","");
        setResult(Activity.RESULT_CANCELED,intent);
       // super.onBackPressed();


    }


}
