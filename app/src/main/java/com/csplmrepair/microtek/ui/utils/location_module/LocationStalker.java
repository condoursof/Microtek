package com.csplmrepair.microtek.ui.utils.location_module;

/*Created by cs07 on 21/12/17.*/

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import androidx.core.app.ActivityCompat;
import android.util.Log;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;

import static android.content.Context.LOCATION_SERVICE;

public class LocationStalker {

    private Context stalkerContext;
    private StalkerCallback stalkerCallback;

    private boolean isRetryEnable = false;
    private boolean locCallBack = false;
    public int priority =LocationRequest.PRIORITY_HIGH_ACCURACY;

    private int retryInterval = 0;
    private int maxRetry= 3;

    private  int currentRetryCount = 0;
    public  int currentRetryTimeOut = 90 * 1000;//20 second time frame
    //private int locationTimeOut = 20 * 1000 ;  //20 second time frame
    private FusedLocationProviderClient fusedClient;

    public LocationStalker(Context context){
        Log.d("check", "run:1 ");
        stalkerContext=context;

        stalkerCallback=(StalkerCallback)context;
    }

    public void stalkLocation(){

        Log.d("check", "run:2 ");
        HandlerThread handlerThread = new HandlerThread("MyHandlerThread");
        handlerThread.start();
        Looper looper = handlerThread.getLooper();
        Handler handler = new Handler(looper);
        handler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Log.d("check", "run:3 ");
                    checkRequirementForLocation();
                } catch (Exception e) {
                    stalkerCallback.onFailed(StalkerCallback.FATAL_ERROR);
                }
            }
        });

    }

    private void checkRequirementForLocation() {
        Log.d("check", "run: 4");
        if (stalkerContext.getPackageManager().hasSystemFeature(PackageManager.FEATURE_LOCATION_GPS)) {

            Log.d("check", "run: 5");
            if (ActivityCompat.checkSelfPermission(stalkerContext,
                    Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {

                Log.d("check", "run: 6");
                if (isProviderActive(LocationManager.GPS_PROVIDER) || isProviderActive(LocationManager.NETWORK_PROVIDER)) {
                    if (checkPlayServices()) {
                        //use loc service api

                        Log.d("check", "run: 7");
                        logCat("Using LocationApi");
                          stalkLocationUsingLocationAPI();
                    } else {
                        //use loc manager
                        Log.d("check", "run: 8");
                        logCat("Using LocationMAnager");
                        stalkLocationUsingLocationManager();
                    }
                } else {
                    Log.d("check", "run: 9");
                    stalkerCallback.onFailed(StalkerCallback.LOCATION_SERVICE_TURNED_OFF_ERROR);
                    //turn on service
                }
            } else {
                Log.d("check", "run: 10");
                stalkerCallback.onFailed(StalkerCallback.LOCATION_PERMISSION_NOT_GRANTED_ERROR);
            }
        } else {
            Log.d("check", "run: 11");
            stalkerCallback.onFailed(StalkerCallback.LOCATION_SERVICE_NOT_AVAILABLE_ERROR);
        }
    }

    @SuppressLint("MissingPermission")
    private void stalkLocationUsingLocationAPI() {

        Log.d("check", "run: 12");

        logCat("Using CurrentRetryTimeout Value=>"+currentRetryTimeOut);
        fusedClient = LocationServices.getFusedLocationProviderClient(stalkerContext);
        locCallBack = true;
        final Handler locHandler =new Handler();

        final LocationCallback lc=new LocationCallback(){
            @Override
            public void onLocationResult(LocationResult locationResult) {
                super.onLocationResult(locationResult);
                if (locationResult!=null) {

                    Log.d("check", "run: 13");
                    locCallBack = false;
                    locHandler.removeCallbacksAndMessages(null);
                    Location location=locationResult.getLastLocation();
                    logCat("CurrentRetryTimeout loc_api"+location.getLongitude());
                    stalkerCallback.onExecuted(location);
                    Log.d("check", "run: 14");

                }else{
                    Log.d("check", "run: 15");
                    //set fallback using Location manager
                    stalkLocationUsingLocationManager();
                }
            }
        };


        LocationRequest lr=LocationRequest.create();

        lr.setNumUpdates(3);
        lr.setPriority(priority);
        fusedClient.requestLocationUpdates(lr,lc,null);
        locHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if(locCallBack){
                    fusedClient.removeLocationUpdates(lc);
                    stalkLocationUsingLocationManager();
                }
            }
        }, (long) currentRetryTimeOut);


    }

    @SuppressLint("MissingPermission")
    private  void stalkLocationUsingLocationManager() {
        Log.d("check", "run: 16");
        locCallBack = true;
        logCat("stalkLocation");
        final Handler locHandler = new Handler();

        final LocationListener locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                logCat("stalkLocation onLocationChanged");
                Log.d("check", "run: 17");
                if (location != null) {
                    if (locCallBack) {
                        Log.d("check", "run: 18");
                        locCallBack = false;
                        locHandler.removeCallbacksAndMessages(null);
                        stalkerCallback.onExecuted(location);
                        Log.d("check", "run: 19");
                    }
                } else {
                    Log.d("check", "run: 20");
                    stalkerCallback.onFailed(StalkerCallback.FATAL_ERROR);
                    useRetryPolicyIfEnable();

                }
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {
                logCat("stalkLocation Changed "+provider);
            }

            @Override
            public void onProviderEnabled(String provider) {
                logCat("stalkLocation Enabled "+provider);
            }

            @Override
            public void onProviderDisabled(String provider) {
                logCat("stalkLocation Disabled "+provider);
            }
        };

        final LocationManager l=(LocationManager)stalkerContext.
                getSystemService(LOCATION_SERVICE);

        if (isProviderActive(LocationManager.GPS_PROVIDER)) {
            l.requestSingleUpdate(LocationManager.GPS_PROVIDER, locationListener, null);
            logCat("GPS LAUNCH");
        }

        if (isProviderActive(LocationManager.NETWORK_PROVIDER)) {
            l.requestSingleUpdate(LocationManager.NETWORK_PROVIDER, locationListener, null);
            logCat("NET LAUNCH");
        }

        /*if (isProviderActive(LocationManager.PASSIVE_PROVIDER)) {
            l.requestSingleUpdate(LocationManager.PASSIVE_PROVIDER, locationListener, null);
            logCat("PASSIVE LAUNCH");
        }*/

      //


        Runnable mRunnable= new Runnable() {
            @Override
            public void run() {
                if (locCallBack) {
                    l.removeUpdates(locationListener);
                    stalkerCallback.onFailed(StalkerCallback.TIME_OUT_ERROR);
                    useRetryPolicyIfEnable();
                }
            }
        };

        locHandler.postDelayed(mRunnable,Long.valueOf(currentRetryTimeOut));
    }
    private boolean isProviderActive(String providerType){
        LocationManager manager = (LocationManager)stalkerContext.
                getSystemService(LOCATION_SERVICE);
        assert manager != null;
        return (manager.isProviderEnabled(providerType));
    }

    private boolean checkPlayServices() {
        GoogleApiAvailability googleAPI = GoogleApiAvailability.getInstance();
        int result = googleAPI.isGooglePlayServicesAvailable(stalkerContext);
        logCat(result);
        return result == ConnectionResult.SUCCESS;
    }

    public void useRetryPolicyIfEnable() {
        Log.d("check", "run: 21");
        if ( currentRetryCount < maxRetry) {
            Log.d("check", "run: 22");
            logCat("Current retry time out=>"+currentRetryTimeOut+"CurrentRetryCount=>"+currentRetryCount);
            currentRetryCount++;
           // currentRetryTimeOut = currentRetryTimeOut + retryInterval;
            Runnable mRunnable= new Runnable() {
                @Override
                public void run() {
                    Log.d("check", "run: 23");
                    stalkLocationUsingLocationManager();
                }
            };
            Handler mHandler = new Handler();
            mHandler.postDelayed(mRunnable, (long) currentRetryTimeOut);
        }
    }

    public void setPriority(int priority) {
        this.priority = priority;

    }

    //set whether retry is enable or not def-not enable
    void setRetryPolicy(int maxRetry,int retryInterval) {
        this.isRetryEnable = true;
        this.retryInterval = retryInterval;
        this.maxRetry = maxRetry;
    }

    private void logCat(Object obj){
        Log.d("DEMO", String.valueOf(obj));
    }

}