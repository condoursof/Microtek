package com.csplmrepair.microtek.ui.utils;

import android.app.Dialog;
import android.app.DialogFragment;
import android.content.ContentValues;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.Spanned;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MyAlert extends DialogFragment implements View.OnClickListener {

    private static ContentValues contentValues;
    String srNo = "";
    MyAlertListener mListener;
    private Dialog dialog;
    static public EditText editText;
    private TextView modelNameText, wrranty_status_value, dopText;
    private TextView scanTextView;
    private Button save;
    private ImageView validateButton;
    private RequestQueue requestQueue;
    private LinearLayout searchLayout;
    private ProgressBar progressBar;
    ImageView barcode;

    public MyAlert() {
        super ();
    }

    public void setListener(MyAlertListener listener) {
        mListener = listener;
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        dialog = new Dialog (getActivity ());
        dialog.getWindow ().requestFeature (Window.FEATURE_NO_TITLE);
        dialog.getWindow ().setFlags (WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        dialog.getWindow ().setSoftInputMode (WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.setContentView (R.layout.alert);
        dialog.show ();

        srNo = getArguments ().getString ("serial_no");

        editText = dialog.findViewById (R.id.editx);

        scanTextView = dialog.findViewById (R.id.scanTextView);

        scanTextView.setOnClickListener (v -> {

            if (mListener != null) {
                mListener.onClickScan ();
            }
        });

        barcode = dialog.findViewById (R.id.barcode);
        barcode.setOnClickListener (v -> {
            Intent intent = new Intent (getActivity (), NewScanActivity.class);
            intent.putExtra ("activity", "myalert");
            startActivity (intent);
        });

        editText.setText ("" + srNo);
        modelNameText = dialog.findViewById (R.id.model_name);
        save = dialog.findViewById (R.id.saveButton);
        validateButton = dialog.findViewById (R.id.im_validate);

        wrranty_status_value = dialog.findViewById (R.id.wrranty_status_value);
        dopText = dialog.findViewById (R.id.dop_val);
        searchLayout = dialog.findViewById (R.id.edtx_layout);
        progressBar = dialog.findViewById (R.id.loader);

        save.setOnClickListener (this);
        validateButton.setOnClickListener (this);
        requestQueue = Volley.newRequestQueue (getActivity ());

        InputFilter filter = new InputFilter () {
            public CharSequence filter(CharSequence source, int start, int end,
                                       Spanned dest, int dstart, int dend) {
                for (int i = start; i < end; i++) {
                    if (Character.isWhitespace (source.charAt (i))) {
                        return "";
                    }
                }
                return null;
            }
        };
        editText.setFilters (new InputFilter[]{filter});
        return dialog;
    }

    public void setScannedSerialNumber(String sr) {

        Log.d ("TAG", "setScannedSerialNumber: " + sr);
    /*    try {
            if (sr != null && sr.length() > 0) {
                editText.setText("" + sr);
                editText.setFocusable(false);
                if (mListener != null) {
                    mListener.setSerialNumberImgMandatory(false);
                }
            } else {
                if (mListener != null) {
                    mListener.setSerialNumberImgMandatory(true);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }*/
    }

    @Override
    public void onClick(View view) {

        try {
            String serialNo = editText.getText ().toString ().trim ();
            if (view.getId () == R.id.saveButton) {
                if (serialNo.length () > 0 && serialNo.length () > 9 && serialNo.length () < 19) {
                    if (modelNameText.getText ().toString () != null && !"".equalsIgnoreCase (modelNameText.getText ().toString ()) && !"null".equalsIgnoreCase (modelNameText.getText ().toString ())) {
                        if (mListener != null)
                            mListener.onReturnValue (contentValues, serialNo);
                    } else {
                        Toast.makeText (getActivity (), "Invalid model number", Toast.LENGTH_SHORT).show ();
                    }
                } else {
                    Toast.makeText (getActivity (), "Please enter serial number to save", Toast.LENGTH_SHORT).show ();
                }
                dismiss ();
            } else if (view.getId () == R.id.im_validate) {
                if (InternetConnection.isInternetConnected (getActivity ())) {
                    if (serialNo.length () > 0) {
                        progressBar.setVisibility (View.VISIBLE);
                        searchLayout.setVisibility (View.INVISIBLE);
                        validateFromServer (editText.getText ().toString ());
                    } else {
                        Toast.makeText (getActivity (), "Please enter serial number to validate", Toast.LENGTH_SHORT).show ();
                    }
                } else {
                    Toast.makeText (getActivity (), "Internet connection is required for this feature",
                            Toast.LENGTH_SHORT).show ();
                }
            }
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    private void validateFromServer(String serial) {

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest (Request.Method.GET, SharedPere.Companion.getBaseUrl()+WebApi.GET_SERIAL_VALIDATE + "serial_no=" + serial,
                response -> {
                    changeVisibility ();
                    Log.d ("TAG", "onResponseValidateSerial: " + response);
                    parseResponse (response);
                }, error -> {
            changeVisibility ();
           /* Toast.makeText (getActivity (), "Failed to get data!please check your internet connection and try again",
                    Toast.LENGTH_SHORT).show ();*/
        });
        requestQueue.getCache ().clear ();
        requestQueue.add (jsonArrayRequest);
    }

    private void parseResponse(JSONArray res) {

        Log.d ("TAG", "parseResponseSerial: " + res);
        try {
            if (res.length () > 0) {
                JSONObject js = res.getJSONObject (0);
                String serialNo = js.getString ("serial_no");
                String modelId = js.getString ("model_id");
                String modelName = js.getString ("model_name");
                String warranty_status = js.has ("warranty_status") ? js.getString ("warranty_status") : "";
                String mfd = js.has ("mfd") ? js.getString ("mfd") : "";
                String mfd_ex = js.has ("mfd_ex") ? js.getString ("mfd_ex") : "";
                String primary_sale_date = js.has ("primary_sale_date") ? js.getString ("primary_sale_date") : "";
                String amc_expiry_date = js.has ("amc_expiry_date") ? js.getString ("amc_expiry_date") : "";
                String dop = js.getString ("dop");
                if (serialNo.length () > 0 && modelId.length () > 0 && modelName.length () > 0) {
                    modelNameText.setText (modelName);
                    wrranty_status_value.setText ("" + warranty_status);
                    dopText.setText (dop);
                    contentValues = new ContentValues ();
                    contentValues.put ("serial_no", serialNo);
                    contentValues.put ("model_id", modelId);
                    contentValues.put ("model", modelName);
                    contentValues.put ("warranty_status", warranty_status);
                    contentValues.put ("mfd", mfd);
                    contentValues.put ("primary_sale_date", primary_sale_date);
                    contentValues.put ("mfd_ex", mfd_ex);
                    contentValues.put ("amc_expiry_date", amc_expiry_date);
                    contentValues.put ("dop", dop);
                }
            } else {
                Toast.makeText (getActivity (), "This serial number does not exist ! please recheck and try again",
                        Toast.LENGTH_SHORT).show ();
            }
        } catch (JSONException e) {
            e.printStackTrace ();
            Toast.makeText (getActivity (), "Invalid response obtained from server", Toast.LENGTH_SHORT).show ();
        }
    }

    private void changeVisibility() {

        searchLayout.setVisibility (View.VISIBLE);
        progressBar.setVisibility (View.INVISIBLE);
    }

    public interface MyAlertListener {

        void onClickScan();

        void setSerialNumberImgMandatory(boolean isMandatory);

        void onReturnValue(ContentValues contentValues, String serial);
    }
}