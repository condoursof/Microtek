package com.csplmrepair.microtek.ui.utils;

import android.app.Dialog;
import android.app.DialogFragment;
import android.app.ProgressDialog;
import android.content.ContentValues;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;

import org.json.JSONObject;


public class MyTermsAlert extends DialogFragment {

    private static ContentValues contentValues;
    private Dialog dialog;

    private RequestQueue requestQueue;

    TextView showingText,cusName;


    public MyTermsAlert() {
        super();
    }

    SharedPrefs sharedPrefs;
    CheckBox agreeCheckBox;
    ProgressDialog pd;




    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        dialog = new Dialog(getActivity());
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.setContentView(R.layout.my_terms_alert);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();

        pd = new ProgressDialog(getActivity());
        pd.setMessage("Please Wait...");
        pd.setIndeterminate(false);
        pd.setCancelable(false);


        sharedPrefs = new SharedPrefs(getActivity());

        showingText = dialog.findViewById(R.id.showingText);
        cusName = dialog.findViewById(R.id.cusName);
        agreeCheckBox = dialog.findViewById(R.id.agreeCheckBox);

        String msg = getArguments().getString("msg");
        String id = getArguments().getString("id");

        Log.d("TAG", "onCreateDialog: "+msg);

        showingText.setText(msg);
        cusName.setText("I, "+sharedPrefs.getUserName() +"  hereby agree");

        requestQueue = Volley.newRequestQueue(getActivity());


        agreeCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if(isChecked){
                pd.show();
                String url = SharedPere.Companion.getBaseUrl()+WebApi.POST_TERMS_CON+sharedPrefs.getEngId()+"&engName="+sharedPrefs.getUserName()+"&agreeFlag=Y"+"&msg_id="+id;
                postData(url);
            }
        });

        return dialog;
    }

    private void postData(String url) {
        JsonArrayRequest jsonObjectRequest = new JsonArrayRequest(Request.Method.POST, url,
                response -> {
                    try {
                        pd.dismiss();

                        Log.d("TAG", "onResponseTerms: "+response);

                        for(int i=0; i<response.length(); i++){
                            JSONObject obj = (JSONObject) response.get(i);
                            String status = obj.has("status") ? obj.getString("status") : "";
                            if(status.equals("1") || status.equals("2")){
                                dialog.dismiss();
                                Toast.makeText(getActivity(), sharedPrefs.getUserName()+", You Agreed to Microtek Poilicy", Toast.LENGTH_SHORT).show();
                            }
                        }


                    } catch (Exception es) {

                    }

                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

            }
        }
        );

        requestQueue.add(jsonObjectRequest);
    }

}