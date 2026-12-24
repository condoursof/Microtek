package com.csplmrepair.microtek.ui.utils;

import android.content.Context;
import android.database.sqlite.SQLiteDiskIOException;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.util.Log;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class DataSync {

    Context context;
    private RequestQueue requestQueue;
    public static NewSyncCallback mSyncCallback;

    public DataSync(Context context) {
        this.context = context;
        requestQueue = Volley.newRequestQueue (context);
    }

    public static void setSyncCallback(NewSyncCallback syncCallback) {
        mSyncCallback = syncCallback;
    }

    public void postMethod(final String reqURL, final int reqtype, final String key, final String body) {

        if (body.equals ("[]")) {
            // parseResponse(reqtype, body);
        } else {
            try {
                Log.d ("DEMO20:", "postMethod: requestType:" + reqtype + " ,URL =>" + reqURL + " body:" + body);
                StringRequest stringRequest = new StringRequest (Request.Method.POST, reqURL, response -> {
                    //Log.d("TAG", response);
                    Log.d ("DEMO20:", "postMethod: requestType:" + reqtype + " ,URL =>" + reqURL + " REsponse:" + response);
                    //  parseResponse(reqtype, response);
                }, error -> {
                    Log.d ("DEMO20:", "EROOR: requestType:" + reqtype + " ,Tesponse =>ERROR----" + error);
                    error.printStackTrace ();
                    Toast.makeText (context, "Timeout; Please try Again... " + error.networkResponse, Toast.LENGTH_SHORT).show ();
                    //   mSyncListener.onGetCompleteData();
                }) {
                    @Override
                    protected Response<String> parseNetworkResponse(NetworkResponse response) {
                        if (response.headers == null) {
                            // cant just set a new empty map because the member is final.
                            response = new NetworkResponse (
                                    response.statusCode,
                                    response.data,
                                    Collections.<String, String>emptyMap (), // this is the important line, set an empty but non-null map.
                                    response.notModified,
                                    response.networkTimeMs);
                        }
                        return super.parseNetworkResponse (response);
                    }

                    @Override
                    protected Map<String, String> getParams() {
                        HashMap<String, String> map = new HashMap<> ();
                        map.put (key, body);

                        return map;
                    }
                };

                stringRequest.setRetryPolicy (new DefaultRetryPolicy (
                        (1000 * 15) * 1,
                        DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
                requestQueue.add (stringRequest);
                requestQueue.getCache ().clear ();
            } catch (Exception e) {
                e.printStackTrace ();
            }
        }
    }

    public void getMethod(final String reqURL, final int reqtype) {

        try {
            JsonArrayRequest jsonArrayRequest = new JsonArrayRequest (reqURL, response -> {
                Log.d("ALL_API_CALLS", "URL = " + reqURL);
                try {
                    if (mSyncCallback != null) {
                        mSyncCallback.onAPIResponse(reqtype, response);
                        Log.d("CALLBACK", "mSyncCallback NOT NULL");
                    }else {
                        Log.e("CALLBACK", "mSyncCallback IS NULL");

                    }
                    //parseJSON(reqtype, response);
                } catch (SQLiteDiskIOException x) {
                    x.printStackTrace ();
                } catch (Exception e) {
                    e.printStackTrace ();
                }
            }, error -> {
                Log.e("API_ERROR", "URL = " + reqURL);
                Toast.makeText (context, "Timeout; Please try Again...", Toast.LENGTH_SHORT).show ();
                //   mSyncListener.onGetCompleteData();
                mSyncCallback.onAPIError(reqtype,error);
            }) {
                @Override
                protected Response<JSONArray> parseNetworkResponse(NetworkResponse response) {
                    if (response.headers == null) {
                        // cant just set a new empty map because the member is final.
                        response = new NetworkResponse (
                                response.statusCode,
                                response.data,
                                Collections.<String, String>emptyMap (), // this is the important line, set an empty but non-null map.
                                response.notModified,
                                response.networkTimeMs);
                    }
                    return super.parseNetworkResponse (response);
                }
            };
            jsonArrayRequest.setRetryPolicy (new DefaultRetryPolicy (
                    (1000 * 15) * 5,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add (jsonArrayRequest);
            Log.d("API_QUEUE", "Request Added To Queue");
            requestQueue.getCache ().clear ();
        } catch (Exception e) {
            e.printStackTrace ();
            Log.e("API_EXCEPTION", e.getMessage(), e);
        }
    }

    public static JSONObject encodedMethod3(String path) {
        String encodedString3 = "", fileName3 = "";
        if (path != null) {
            String[] fileNameSegments = path.split ("/");
            fileName3 = fileNameSegments[fileNameSegments.length - 1];

            if (new File (path).exists ()) {
                Bitmap bitmap = Shrinkmethod (path, Utils.IMAGE_WIDTH, Utils.IMAGE_HEIGHT);
                ByteArrayOutputStream stream = new ByteArrayOutputStream ();

                bitmap.compress (Bitmap.CompressFormat.PNG, 90, stream);
                byte[] byte_arr = stream.toByteArray ();
                // Encode Image to String
                encodedString3 = Base64.encodeToString (byte_arr, 0);
                Log.d ("image_check", "SignGal :" + encodedString3);
                Log.d ("TAG", "signgalFileName : " + fileName3);
            } else {
                encodedString3 = "";
                Log.d ("image_check", " null SendImageToencodedProdImg: " + encodedString3);
            }


        } else {
            fileName3 = "";
            encodedString3 = "";
        }
        JSONObject jsonObject = new JSONObject ();
        try {
            jsonObject.put ("filename", fileName3);
            jsonObject.put ("encodedString", encodedString3);
        } catch (Exception e) {
            e.printStackTrace ();
        }
        return jsonObject;
    }

    public static Bitmap Shrinkmethod(String file, int width, int height) {
        BitmapFactory.Options bitopt = new BitmapFactory.Options ();
        bitopt.inJustDecodeBounds = true;
        Bitmap bit = BitmapFactory.decodeFile (file, bitopt);
        int h = (int) Math.ceil (bitopt.outHeight / (float) height);
        int w = (int) Math.ceil (bitopt.outWidth / (float) width);
        if (h > 1 || w > 1) {
            if (h > w) {
                bitopt.inSampleSize = h;
            } else {
                bitopt.inSampleSize = w;
            }
        }
        bitopt.inJustDecodeBounds = false;
        bit = BitmapFactory.decodeFile (file, bitopt);
        return bit;
    }


}
