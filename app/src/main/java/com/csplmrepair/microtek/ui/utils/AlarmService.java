package com.csplmrepair.microtek.ui.utils;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Service;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.ui.MainActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AlarmService extends Service {
    LocationManager locationManager;
    String latitude, longitude;
    DatabaseHandler db;

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // display the current time
        db = new DatabaseHandler(this);
        // Toast.makeText(this, formatter.format(now.getTime()), Toast.LENGTH_SHORT).show();
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            OnGPS();
        } else {
            getLocation();
        }

        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void postLocationData(JSONObject jsonObject) {

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        if (NetUtils.checkConnection(this)) {
            Log.d("TAG", "englocation: " + jsonObject.toString());
            StringRequest request = new StringRequest(Request.Method.POST, SharedPere.Companion.getBaseUrl()+WebApi.englocation, response -> {
                Log.d("TAG", "onResponseClosedImg: " + response);
                // pDialog.dismiss ();
                Toast.makeText(this, "Saved successfully location", Toast.LENGTH_SHORT).show();
            }, error -> {
                Log.d("TAG", "onResponseClosedImg: " + error.toString());
                Toast.makeText(this, error.toString(), Toast.LENGTH_SHORT).show();
            }) {
                @Override
                protected Map<String, String> getParams() {
                    HashMap<String, String> map1 = new HashMap<>();
                    map1.put("usersJSON", jsonObject.toString());
                    return map1;
                }
            };
            request.setRetryPolicy(new DefaultRetryPolicy(
                    (1000 * 60) * 5,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(request);
            requestQueue.getCache().clear();
        } else {
            Toast.makeText(this, "Please Connect to internet", Toast.LENGTH_SHORT).show();
        }
    }

    private void OnGPS() {
        final AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Enable GPS").setCancelable(false).setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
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

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void getLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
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
            SharedPrefs sharedPrefs = new SharedPrefs(this);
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
                    stopService(new Intent(this, ForegroundService.class));
                    stopSelf();
                }
                Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                if (!MainActivity.latitude.isEmpty() && !MainActivity.Longitude.isEmpty()) {
                    List<Address> addresses = geocoder.getFromLocation(Double.valueOf(MainActivity.latitude), Double.valueOf(MainActivity.Longitude), 1);
                    if (addresses.size() > 0) {
                        Address address = addresses.get(0);

                        Toast.makeText(this, "Service is running" + MainActivity.latitude + "  " + MainActivity.Longitude + "  " + sharedPrefs.getEngId() + "  " + address.getAddressLine(0), Toast.LENGTH_SHORT).show();
                        JSONObject jsonObject = new JSONObject();
                        try {
                            jsonObject.put("eng_id", sharedPrefs.getEngId());
                            jsonObject.put("lat", MainActivity.latitude);
                            jsonObject.put("long", MainActivity.Longitude);
                            jsonObject.put("address", address.getAddressLine(0).toString());
                            jsonObject.put("time", newDate1);


                            //  postLocationData(jsonObject);

                            LocationData location = new LocationData();
                            location.setEng_id(sharedPrefs.getEngId());
                            location.setLat(latitude);
                            location.setLongitude(longitude);
                            location.setAddress(address.getAddressLine(0).toString());
                            location.setTime(newDate1);
                            db.addContact(location);

                            //   postLocationData(jsonObject1);
                            //  Log.d("data", jsonObject1.toString());

                            List<LocationData> contacts = db.getAllContacts();

                            for (LocationData cn : contacts) {
                                String log = "Id: " + cn.getEng_id() + " ,lat: " + cn.getLat() + " ,long: " +
                                        cn.getLongitude() + " ,Address: " + " ,long: " + cn.time;
                                // Writing Contacts to log
                                Log.d("Name: ", log);
                            }

                            Toast.makeText(this, "Saved successfully location", Toast.LENGTH_SHORT).show();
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
}
