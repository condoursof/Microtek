package com.csplmrepair.microtek.ui.auth.forgetpasseord;


import android.app.ProgressDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import org.json.JSONObject;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * A simple {@link Fragment} subclass.
 */
public class ChangePasswordFragment extends BottomSheetDialogFragment {

    String mString, id;
    Button btn_changePassword;
    EditText oldPassword, newPassword, reEnterNewPassword;
    String newPass, reEnterNewPass, oldPass, oldpassword;
    ProgressDialog progressDialog;
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    BottomSheetBehavior bottomSheetBehavior;
    LinearLayout bottomSheetLayout;
    SharedPrefs sharedPrefs;

    public static ChangePasswordFragment newInstance(String string) {
        ChangePasswordFragment f = new ChangePasswordFragment ();
        Bundle args = new Bundle ();
        args.putString ("string", string);
        f.setArguments (args);
        return f;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate (savedInstanceState);
        mString = getArguments ().getString ("string");

    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate (R.layout.fragment_change_password, container, false);
        sharedPrefs = new SharedPrefs (getContext ());

        sharedPreferences = getActivity ().getSharedPreferences ("users", 0);
        editor = sharedPreferences.edit ();

        progressDialog = new ProgressDialog (getActivity ());
        progressDialog.setMessage ("Please wait..");
        progressDialog.setCancelable (false);
        oldPassword = v.findViewById (R.id.oldPassword);
        newPassword = v.findViewById (R.id.newPassword);
        reEnterNewPassword = v.findViewById (R.id.reEnterNewPassword);
        btn_changePassword = v.findViewById (R.id.btn_changePassword);

        btn_changePassword.setOnClickListener (v1 -> {
            if (NetUtils.checkConnection (getActivity ())) {
                oldpassword = oldPassword.getText ().toString ();
                reEnterNewPass = reEnterNewPassword.getText ().toString ();
                newPass = newPassword.getText ().toString ();
                if (newPass.equals (reEnterNewPass)) {
                    if (oldpassword.equals (newPass)) {
                        Toast.makeText (getActivity (), "Old Password and New Password should not be same", Toast.LENGTH_SHORT).show ();
                    } else {
                        changePassword ();
                    }
                }
                else {
                    Toast.makeText (getActivity (), "New Password and Re-Enter New Password should be same", Toast.LENGTH_SHORT).show ();
                }
            }
        });

        return v;
    }

    private void changePassword() {

        Utils.hideKeyboard (getActivity ());

        if (NetUtils.checkConnection(requireActivity())) {
            try {
                if (oldpassword.isEmpty ()) {
                    oldPassword.setError ("Invalid Old Password");
                } else if (!isValid (newPassword.getText ().toString ().trim (), reEnterNewPassword.getText ().toString ())) {
                     Utils.requestInputFocus (requireActivity(), newPassword);
                }else if (newPassword.getText().toString().matches(".*[\\$&#+].*")) {
                    Toast.makeText(getActivity(), " Invalid characters: Please remove the characters ($, &, #, +) from the password", Toast.LENGTH_SHORT).show();
                } else {
                    postMethodChangePass (SharedPere.Companion.getBaseUrl()+WebApi.CHANGE_PASSWORD + sharedPrefs.getEngId () + "&oldpassword=" + oldPassword.getText ().toString () + "&newpassword=" + newPassword.getText ().toString (), 1);
                }
            } catch (Exception e) {
               Log.e("Exception", Objects.requireNonNull(e.getMessage()));
            }
        }

    }

    public boolean isValid(String passwordhere, String confirmhere) {

        Pattern specailCharPatten = Pattern.compile ("[^a-z0-9 ]", Pattern.CASE_INSENSITIVE);
        Pattern UpperCasePatten = Pattern.compile ("[A-Z ]");
        Pattern lowerCasePatten = Pattern.compile ("[a-z ]");
        Pattern digitCasePatten = Pattern.compile ("[0-9 ]");

        boolean flag = true;

        if (!passwordhere.equals (confirmhere)) {
            newPassword.setError ("password and confirm password does not match");
            flag = false;
        }
        if (passwordhere.length () < 5) {
            newPassword.setError ("Password lenght must have alleast 6 character !!");
            flag = false;
        }
        if (!specailCharPatten.matcher (passwordhere).find ()) {
            newPassword.setError ("Password must have atleast one specail character !!");
            flag = false;
        }
        if (!UpperCasePatten.matcher (passwordhere).find ()) {
            newPassword.setError ("Password must have atleast one uppercase character !!");
            flag = false;
        }
        if (!lowerCasePatten.matcher (passwordhere).find ()) {
            newPassword.setError ("Password must have atleast one lowercase character !!");
            flag = false;
        }
        if (!digitCasePatten.matcher (passwordhere).find ()) {
            newPassword.setError ("Password must have atleast one digit character !!");
            flag = false;
        }

        return flag;

    }

    String msg = "", status = "", change_flag = "";

    public void postMethodChangePass(final String reqURL, final int reqtype) {

        try {
            StringRequest postRequest = new StringRequest (Request.Method.GET, reqURL,
                    response -> {

                        try {
                            JSONObject jsonObject = new JSONObject (response);
                            msg = jsonObject.getString ("msg");
                            status = jsonObject.getString ("status");
                            change_flag = jsonObject.getString ("change_flag");
                            if (status.equals ("1")) {
                                sharedPrefs = new SharedPrefs(requireActivity());
                                sharedPrefs.setPwd ("");
                                Toast.makeText (getContext (), "Password changed successfully.", Toast.LENGTH_SHORT).show ();
                                dismiss();

                            } else {
                                Toast.makeText (getContext (), msg, Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            Log.e ("Exception", Objects.requireNonNull(e.getMessage()));
                        }
                    },
                    error -> {
                        Log.e ("Exception", Objects.requireNonNull(error.getMessage()));
                    }
            );
            postRequest.setRetryPolicy (new DefaultRetryPolicy (
                    (1000 * 60) * 1,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            RequestQueue requestQueue = Volley.newRequestQueue (getActivity ());
            requestQueue.add (postRequest);
            requestQueue.getCache ().clear ();
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }
}