package com.csplmrepair.microtek.ui.utils.service;

import android.app.IntentService;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.util.Log;

import androidx.annotation.Nullable;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.json.JSONArray;
import org.json.JSONObject;


public class CheckLatestVersionService extends IntentService {

    SharedPreferences sp;

    String userid;

    public CheckLatestVersionService() {
        super("CheckLatestVersionService");
    }

    @Override
    protected void onHandleIntent(@Nullable Intent intent) {

        requestQueue=requestQueue= Volley.newRequestQueue(this);

        sp = getSharedPreferences("Login_detail",MODE_PRIVATE);

        userid = sp.getString("eng_id", "");

        getLatestVersion(SharedPere.Companion.getBaseUrl()+WebApi.GET_LATEST_APP_VERSION);

    }

    static VersionUpdateListener mlistener;

    public static void setVersionUpdateListener(VersionUpdateListener listener){
        mlistener=listener;
    }


    RequestQueue requestQueue;

    public void getLatestVersion(String API){
        try{

            StringRequest strreq = new StringRequest(Request.Method.POST,
                    API, new Response.Listener<String>() {
                @Override
                public void onResponse(String Response) {

                    try{

                        JSONArray jsonArray=new JSONArray(Response);

                        JSONObject jsonObject=jsonArray.getJSONObject(0);

                        int versionCode=jsonObject.getInt("ver_code");
                        String versionName=jsonObject.getString("ver_name");

                        PackageInfo packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
                        int currentVersionCode =packageInfo.versionCode;
                        String currentVersionName =  packageInfo.versionName;

                        if(versionCode > currentVersionCode){
                            if(mlistener!=null){
                                mlistener.onVersionUpdate(currentVersionName,versionName);
                                Log.d("response:","-ok"+Response);
                            }
                        }else {
                            Log.d("response:","Ok"+Response);
                        }
                    }catch (Exception e){e.printStackTrace();}

                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    error.printStackTrace();


                    if (error instanceof TimeoutError)
                    {
                        Log.d("VOLLEY","error  TimeoutError=>"+error.toString());
                    }
                    else if (error instanceof ServerError) {
                        Log.d("VOLLEY","error ServerError =>"+error.toString());
                    }
                    else if (error instanceof AuthFailureError) {
                        Log.d("VOLLEY","error AuthFailureError =>"+error.toString());
                    }
                    else if (error instanceof NetworkError) {
                        Log.d("VOLLEY","error  NetworkError=>"+error.toString());
                    } else if (error instanceof ParseError) {
                        Log.d("VOLLEY","error ParseError =>"+error.toString());
                    } else {
                        Log.d("VOLLEY","error nothingg =>"+error.toString());
                    }

                }

            });

            int socketTimeout = 100000;

            RetryPolicy policy = new DefaultRetryPolicy(socketTimeout, DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
            strreq.setRetryPolicy(policy);

            requestQueue.add(strreq);

        }catch (Exception e){{e.printStackTrace();}}
    }


    public interface VersionUpdateListener{
        public void onVersionUpdate(String currentVersionName, String versionName);
    }

}
