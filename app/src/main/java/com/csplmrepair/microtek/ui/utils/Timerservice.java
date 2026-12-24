package com.csplmrepair.microtek.ui.utils;

import android.Manifest;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;

import com.csplmrepair.microtek.ui.utils.service.GPSTracker;
import com.google.android.gms.common.ConnectionResult;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class Timerservice extends BroadcastReceiver implements GPSTracker.GPSTrackerListener {
    public static final int REQUEST_CODE = 12345;
    Context mContext;
    String latitude, longitude;
    // DatabaseHandler db;
    LocationManager locationManager;
    private Handler mHandler = new Handler();
    GPSTracker gpsTracker;

    // Triggered by the Alarm periodically (starts the service to run task)
    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onReceive(Context context, Intent intent) {

//        Intent serviceIntent = new Intent(context, ForegroundService.class);
//        serviceIntent.putExtra("inputExtra", "Foreground Service For Location Tracking");
//        ContextCompat.startForegroundService(context, serviceIntent);

        gpsTracker = new GPSTracker();
        gpsTracker.setListener(this);
        gpsTracker.init(context);
        gpsTracker.onStart();
        //  db = new DatabaseHandler(context);
        locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            OnGPS(context);
        } else {
            getLocation(context);
        }
    }

    @Override
    public void onLocationChanged(Location location) {

        if (location != null) {

            latitude = String.valueOf(location.getLatitude());

            longitude = String.valueOf(location.getLongitude());

        }
    }

    @Override
    public void onConnectionSuspended(int cause) {
        // Toast.makeText (context, "onConnectionSuspended..", Toast.LENGTH_SHORT).show ();
    }

    @Override
    public void onConnectionFailed(ConnectionResult result) {
        // Toast.makeText (context, "onConnectionFailed..", Toast.LENGTH_SHORT).show ();
    }

    @Override
    public void onConnected(Bundle connectionHint) {
        // Toast.makeText (MainActivity.this, "onConnected..", Toast.LENGTH_SHORT).show ();
    }

    private void locMan() {

        try {


            gpsTracker.checkLocationSettings();


        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    private void OnGPS(Context context) {
        final AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setMessage("Enable GPS").setCancelable(false).setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                context.startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        final AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    private void getLocation(Context context) {
        try {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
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
                    String newDate1 = null;
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                        newDate1 = DateTimeFormatter.ofPattern("HH:mm").format(LocalTime.now());
                    }
                    String[] arrOfStr = newDate1.split(":", 2);
                    String newTime = arrOfStr[0].toString();
                    if (Integer.parseInt(oldTime) < Integer.parseInt(newTime)) {
                        context.stopService(new Intent(context, ForegroundService.class));
                    }
                    Geocoder geocoder = new Geocoder(context, Locale.getDefault());
                    if (!latitude.isEmpty() && !longitude.isEmpty()) {
                        List<Address> addresses = geocoder.getFromLocation(Double.valueOf(latitude), Double.valueOf(longitude), 1);
                        if (addresses.size() > 0) {
                            Address address = addresses.get(0);

                            //  Toast.makeText(context, "Service is running" + MainActivity.latitude + "  " + MainActivity.Longitude + "  " + sharedPrefs.getEngId() + "  " + address.getAddressLine(0), Toast.LENGTH_SHORT).show();
                            JSONObject jsonObject = new JSONObject();
                            try {
                                jsonObject.put("eng_id", sharedPrefs.getEngId());
                                jsonObject.put("lat", latitude);
                                jsonObject.put("long", longitude);
                                jsonObject.put("address", address.getAddressLine(0).toString());
                                jsonObject.put("time", newDate1);


                                //  postLocationData(jsonObject);

//                            LocationData location = new LocationData();
//                            location.setEng_id(sharedPrefs.getEngId());
//                            location.setLat(latitude);
//                            location.setLongitude(longitude);
//                            location.setAddress(address.getAddressLine(0).toString());
//                            location.setTime(newDate1);
//                            db.addContact(location);

                                //   postLocationData(jsonObject1);
                                //  Log.d("data", jsonObject1.toString());

//                            List<LocationData> contacts = db.getAllContacts();
//
//                            for (LocationData cn : contacts) {
//                                String log = "Id: " + cn.getEng_id() + " ,lat: " + cn.getLat() + " ,long: " +
//                                        cn.getLongitude() + " ,Address: " + " ,long: " + cn.time;
//                                // Writing Contacts to log
//                                Log.d("Name: ", log);
//                            }

                                Toast.makeText(context, "Saved successfully location", Toast.LENGTH_SHORT).show();
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }

                        }
                    }
                } catch (IOException e) {
                    Log.e("tag", e.getMessage());
                }
            } else {
                Location locationNetwork = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                if (locationNetwork != null) {
                    SharedPrefs sharedPrefs = new SharedPrefs(context);
                    double lat = locationNetwork.getLatitude();
                    double longi = locationNetwork.getLongitude();
                    latitude = String.valueOf(lat);
                    longitude = String.valueOf(longi);
                    try {
                        String oldTime = "20";
                        String newDate1 = null;
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                            newDate1 = DateTimeFormatter.ofPattern("HH:mm").format(LocalTime.now());
                        }
                        String[] arrOfStr = newDate1.split(":", 2);
                        String newTime = arrOfStr[0].toString();
                        if (Integer.parseInt(oldTime) < Integer.parseInt(newTime)) {
                            context.stopService(new Intent(context, ForegroundService.class));
                        }
                        Geocoder geocoder = new Geocoder(context, Locale.getDefault());
                        if (!latitude.isEmpty() && !longitude.isEmpty()) {
                            List<Address> addresses = geocoder.getFromLocation(Double.valueOf(latitude), Double.valueOf(longitude), 1);
                            if (addresses.size() > 0) {
                                Address address = addresses.get(0);

                                // Toast.makeText(context, "Service is running" + MainActivity.latitude + "  " + MainActivity.Longitude + "  " + sharedPrefs.getEngId() + "  " + address.getAddressLine(0), Toast.LENGTH_SHORT).show();
                                JSONObject jsonObject = new JSONObject();
                                try {
                                    jsonObject.put("eng_id", sharedPrefs.getEngId());
                                    jsonObject.put("lat", latitude);
                                    jsonObject.put("long", longitude);
                                    jsonObject.put("address", address.getAddressLine(0).toString());
                                    jsonObject.put("time", newDate1);


                                    //  postLocationData(jsonObject);

//                            LocationData location = new LocationData();
//                            location.setEng_id(sharedPrefs.getEngId());
//                            location.setLat(latitude);
//                            location.setLongitude(longitude);
//                            location.setAddress(address.getAddressLine(0).toString());
//                            location.setTime(newDate1);
//                            db.addContact(location);

                                    //   postLocationData(jsonObject1);
                                    //  Log.d("data", jsonObject1.toString());

//                            List<LocationData> contacts = db.getAllContacts();
//
//                            for (LocationData cn : contacts) {
//                                String log = "Id: " + cn.getEng_id() + " ,lat: " + cn.getLat() + " ,long: " +
//                                        cn.getLongitude() + " ,Address: " + " ,long: " + cn.time;
//                                // Writing Contacts to log
//                                Log.d("Name: ", log);
//                            }

                                    Toast.makeText(context, "Saved successfully location", Toast.LENGTH_SHORT).show();
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }

                            }
                        }
                    } catch (IOException e) {
                        Log.e("tag", e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
