package com.csplmrepair.microtek.ui.utils;

import com.android.volley.VolleyError;

import org.json.JSONArray;

public interface NewSyncCallback {
     void onAPIResponse(int apiNumber, JSONArray response);

     void onAPIError(int apiNumber, VolleyError error);
}
