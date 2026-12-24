package com.csplmrepair.microtek.ui.navdrawer.feedback;

import android.app.ApplicationErrorReport;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.csplmrepair.microtek.R;


public class FeedbackActivity extends AppCompatActivity {

    TextView feedbackTextView;
    Button sendFeedbackButton,cancelButton;
    String deviceInfo;

    final String APPLICATION_IDENTIFIER="003";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_feedback);


        deviceInfo= "MODEL: " + Build.MODEL + "\n" +
                "Manufacture: " + Build.MANUFACTURER + "\n" +
                "Brand: " + Build.BRAND + "\n" +
                "SDK:  " + Build.VERSION.SDK + "\n" +
                "BRAND: " + Build.BRAND + "\n" +
                "Version Code: " + Build.VERSION.RELEASE+"\n"+
                "APPLICATION IDENTIFIER: " + APPLICATION_IDENTIFIER +"\n\n";

        Toolbar toolbar =findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Send Feedback");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }


        ApplicationErrorReport bugReport=getIntent().getParcelableExtra(Intent.EXTRA_BUG_REPORT);



        feedbackTextView=findViewById(R.id.feedbackTextView);

        sendFeedbackButton=findViewById(R.id.sendFeedbackButton);

        cancelButton=findViewById(R.id.cancelButton);

        feedbackTextView.setText("Unfortunately,"+getString(R.string.app_name)+" has crashed.\nDo you want to send feedback.");


        sendFeedbackButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                try{


                    final Intent emailIntent = new Intent(Intent.ACTION_SEND);
                    emailIntent.setType("text/plain");
                    emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{ "android.support@candoursoft.com" } );
                    emailIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name)+" Crash Feedback");
                    emailIntent.putExtra(Intent.EXTRA_TEXT, deviceInfo +"\n"+bugReport.crashInfo.exceptionClassName+"\n"+bugReport.crashInfo.throwClassName+"\n"+bugReport.crashInfo.exceptionClassName+"\n"+bugReport.crashInfo.stackTrace);

                    emailIntent.setType("message/rfc822");

                    try {
                        startActivity(Intent.createChooser(emailIntent,
                                "Send email using..."));

                        finish();
                    } catch (android.content.ActivityNotFoundException ex) {
                        Toast.makeText(FeedbackActivity.this,
                                "No email clients installed.",
                                Toast.LENGTH_SHORT).show();
                    }


                }catch (Exception e){e.printStackTrace();}

            }
        });
        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                finish();

            }
        });
    }

}
