package com.csplmrepair.microtek.ui.utils;


import android.Manifest;
import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.work.Data;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


public class NotificationWorker extends Worker {
    private static final String WORK_RESULT = "work_result";
    private Context context;
    String latitude, longitude;
    LocationManager locationManager;
    //   DatabaseHandler db;
    String taskDataString = "";

    public NotificationWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        this.context = context;
        //     db = new DatabaseHandler(context);
    }

    @NonNull
    @Override
    public Result doWork() {

        Data taskData = getInputData();
        taskDataString = taskData.getString(ForegroundService.MESSAGE_STATUS);

        Data outputData = new Data.Builder().putString(WORK_RESULT, "Jobs Finished").build();
        locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        try {
            if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                OnGPS(context);
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    getLocation(context);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.success(outputData);
    }

    private void OnGPS(Context context) {
        final AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setMessage("Enable GPS").setCancelable(false).setPositiveButton("Yes", (dialog, which) -> context.startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))).setNegativeButton("No", (dialog, which) -> dialog.cancel());
        final AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void getLocation(Context context) {
        try {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                // TODO: Consider calling
                //    ActivityCompat#requestPermissions
                // here to request the missing permissions, and then overriding
                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                //                                          int[] grantResults)
                // to handle the case where the user grants the permission. See the documentation
                // for ActivityCompat#requestPermissions for more details.
                return;
            }
            Location locationGPS = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (locationGPS != null) {
                SharedPrefs sharedPrefs = new SharedPrefs(context);
                double lat = locationGPS.getLatitude();
                double longi = locationGPS.getLongitude();
                latitude = String.valueOf(lat);
                longitude = String.valueOf(longi);
                try {
                    String oldTime = "20";
                    String newDate1 = DateTimeFormatter.ofPattern("HH:mm").format(LocalTime.now());
                    String[] arrOfStr = newDate1.split(":", 2);
                    String newTime = arrOfStr[0].toString();
                    if (Integer.parseInt(oldTime) < Integer.parseInt(newTime)) {
                        context.stopService(new Intent(context, ForegroundService.class));
                        WorkManager.getInstance(context).cancelUniqueWork("LocationData");
                    }
                    Geocoder geocoder = new Geocoder(context, Locale.getDefault());
                    if (!latitude.isEmpty() && !longitude.isEmpty()) {
                        List<Address> addresses = geocoder.getFromLocation(Double.valueOf(latitude), Double.valueOf(longitude), 1);
                        if (addresses.size() > 0) {
                            Address address = addresses.get(0);
                            JSONObject jsonObject = new JSONObject();
                            try {

                                jsonObject.put("eng_id", sharedPrefs.getEngId());
                                jsonObject.put("lat", latitude);
                                jsonObject.put("long", longitude);
                                jsonObject.put("address", address.getAddressLine(0).toString());
                                jsonObject.put("time", newDate1);
                                postLocationData(jsonObject, context);
                                showNotification("GPS Location Tracking", taskDataString != null ? taskDataString : "Message has been Sent");

                            } catch (JSONException e) {
                                e.printStackTrace();
                            }

                        }
                    }
                } catch (IOException e) {
                    //Log.e("tag", e.getMessage());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void postLocationData(JSONObject jsonObject, Context context) {

        RequestQueue requestQueue = Volley.newRequestQueue(context);
        if (NetUtils.checkConnection(context)) {

            StringRequest request = new StringRequest(Request.Method.POST, SharedPere.Companion.getBaseUrl()+WebApi.englocation, response -> {
                Log.d("TAG", "onResponseClosedImg: " + response);
            }, error -> {
                Log.d("TAG", "onResponseClosedImg: " + error.toString());
            }) {
                @Override
                protected Map<String, String> getParams() {
                    HashMap<String, String> map1 = new HashMap<>();
                    map1.put("usersJSON", jsonObject.toString());
                    return map1;
                }
            };
            request.setRetryPolicy(new DefaultRetryPolicy((1000 * 60) * 5, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(request);
            requestQueue.getCache().clear();
        } else {

        }
    }

    private void showNotification(String task, String desc) {

        NotificationManager manager = (NotificationManager) getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = "task_channel";
        String channelName = "task_name";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, channelName, NotificationManager.IMPORTANCE_DEFAULT);
            manager.createNotificationChannel(channel);
        }
        NotificationCompat.Builder builder = new NotificationCompat.Builder(getApplicationContext(), channelId).setContentTitle(task).setContentText(desc).setSmallIcon(R.drawable.microtek_eng_app_logo);
        manager.notify(1, builder.build());

    }
}

