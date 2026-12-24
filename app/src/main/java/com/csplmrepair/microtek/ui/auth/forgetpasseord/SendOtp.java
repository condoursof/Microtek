package com.csplmrepair.microtek.ui.auth.forgetpasseord;

import android.app.Activity;
import android.app.ProgressDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.databinding.LayoutSendOtpBinding;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.json.JSONException;
import org.json.JSONObject;

public class SendOtp extends Activity {
    SharedPrefs sharedPrefs;
    private ProgressDialog alertDialog;
    private RequestQueue requestQueue;
    ProgressDialog pd;
    LayoutSendOtpBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate (savedInstanceState);
        binding = DataBindingUtil.setContentView (this, R.layout.layout_send_otp);
        binding.getRoot ();

        Window window = getWindow ();
        window.addFlags (WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor (Color.parseColor ("#173584"));
        sharedPrefs = new SharedPrefs (this);
        pd = new ProgressDialog (this);
        pd.setMessage ("Loading...");
        pd.setIndeterminate (false);
        pd.setCancelable (false);
        alertDialog = new ProgressDialog (this);
        alertDialog.setMessage ("Please wait...");

        requestQueue = Volley.newRequestQueue (SendOtp.this);
        binding.sendOtpLay.sendOtp.setOnClickListener (new View.OnClickListener () {
            @Override
            public void onClick(View view) {
                if (!binding.sendOtpLay.login.getText ().toString ().isEmpty () || binding.sendOtpLay.login.getText ().toString ().length () != 0) {
                    sendOtp ();
                } else {
                    Toast.makeText (SendOtp.this, "Please enter user id", Toast.LENGTH_SHORT).show ();
                }
            }
        });
    }


    @Override
    protected void onStop() {
        super.onStop ();
        if (alertDialog != null) {
            alertDialog = null;
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed ();
      /*  if (binding.validateOtpLay.layValidateOtp.getVisibility () == View.VISIBLE) {
            binding.validateOtpLay.layValidateOtp.setVisibility (View.GONE);
            binding.sendOtpLay.layOtp.setVisibility (View.VISIBLE);

        } else if (binding.sendOtpLay.layOtp.getVisibility () == View.VISIBLE) {
            Intent intent = new Intent (SendOtp.this, Login.class);
            startActivity (intent);
            finish ();
        }*/
    }

    private void sendOtp() {
        if (NetUtils.checkConnection (this)) {
            pd.show ();
            StringRequest request = new StringRequest (Request.Method.POST, SharedPere.Companion.getBaseUrl()+WebApi.ForgatePassword + binding.sendOtpLay.login.getText ().toString (), response -> {
                Log.d ("TAG", "onResponseUpdateR: " + response);

                if (response != null) {
                    try {
                        if (pd.isShowing ()) {
                            pd.dismiss ();
                        }
                        JSONObject jsonObject = new JSONObject (response);
                        if (jsonObject.has ("status")) {
                            String status = jsonObject.getString ("status");
                            String user_type = jsonObject.getString ("user_type");
                            if (status.equals ("1")) {
                                //Toast.makeText (SendOtp.this, "Send Successfully", Toast.LENGTH_SHORT).show ();
                                sendLink (user_type);

                            } else {
                                Toast.makeText (SendOtp.this, jsonObject.has ("msg") ? jsonObject.getString ("msg") : "", Toast.LENGTH_SHORT).show ();
                            }
                        }

                    } catch (JSONException e) {
                        e.printStackTrace ();
                    }
                }
            }, error -> {
                if (pd.isShowing ()) {
                    pd.dismiss ();
                }
                Toast.makeText (SendOtp.this, "errror ", Toast.LENGTH_LONG).show ();
            });
            request.setRetryPolicy (new DefaultRetryPolicy (
                    (1000 * 60) * 5,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add (request);
            requestQueue.getCache ().clear ();

        } else {
            Toast.makeText (SendOtp.this, "Please Connect to internet", Toast.LENGTH_SHORT).show ();
        }

    }

    private void sendLink(String user_type) {
        if (NetUtils.checkConnection (this)) {
            pd.show ();
            StringRequest request = new StringRequest (Request.Method.POST, SharedPere.Companion.getBaseUrl()+WebApi.ForgatePasswordLink + binding.sendOtpLay.login.getText ().toString () + "&typ=" + user_type, response -> {
                Log.d ("TAG", "onResponseUpdateR: " + response);
                if (response != null) {
                    try {
                        if (pd.isShowing ()) {
                            pd.dismiss ();
                        }
                        JSONObject jsonObject = new JSONObject (response);
                        if (jsonObject.has ("status")) {
                            String status = jsonObject.getString ("status");
                            if (status.equals ("1")) {
                                Toast.makeText (SendOtp.this, jsonObject.has ("msg") ? jsonObject.getString ("msg") : "", Toast.LENGTH_SHORT).show ();
                                onBackPressed ();
                            } else {
                                Toast.makeText (SendOtp.this, jsonObject.has ("msg") ? jsonObject.getString ("msg") : "", Toast.LENGTH_SHORT).show ();
                            }
                        }

                    } catch (JSONException e) {
                        e.printStackTrace ();
                    }
                }
            }, error -> {
                if (pd.isShowing ()) {
                    pd.dismiss ();
                }
                Toast.makeText (SendOtp.this, "errror ", Toast.LENGTH_LONG).show ();
            });
            request.setRetryPolicy (new DefaultRetryPolicy (
                    (1000 * 60) * 5,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add (request);
            requestQueue.getCache ().clear ();

        } else {
            Toast.makeText (SendOtp.this, "Please Connect to internet", Toast.LENGTH_SHORT).show ();
        }

    }

    private void validateOpt() {
        binding.validateOtpLay.layValidateOtp.setVisibility (View.VISIBLE);
        binding.sendOtpLay.layOtp.setVisibility (View.GONE);
        binding.validateOtpLay.optText.setText ("Send Otp this number");

        binding.validateOtpLay.validateOtp.setOnClickListener (new View.OnClickListener () {
            @Override
            public void onClick(View view) {
                if (binding.validateOtpLay.pinView.getText ().toString ().equals ("")) {
                    ///Toast.makeText (SendOtp.this, "Enter otp sucessfully matched", Toast.LENGTH_SHORT).show ();
                    forgetpassword ();

                } else {
                    Toast.makeText (SendOtp.this, "Please enter valid opt", Toast.LENGTH_SHORT).show ();
                }
            }
        });
    }

    private void forgetpassword() {
        binding.validateOtpLay.layValidateOtp.setVisibility (View.GONE);
        binding.sendOtpLay.layOtp.setVisibility (View.GONE);
        binding.validateOtpLay.layPassword.setVisibility (View.VISIBLE);
        binding.validateOtpLay.changePassword.setOnClickListener (new View.OnClickListener () {
            @Override
            public void onClick(View view) {
                if (binding.validateOtpLay.newPassword.getText ().toString ().trim ().equals (binding.validateOtpLay.reEnterNewPassword.getText ().toString ().trim ())) {

                } else {
                    Toast.makeText (SendOtp.this, "Enter new password not match to Re enter new password", Toast.LENGTH_SHORT).show ();
                }
            }
        });
    }

}
