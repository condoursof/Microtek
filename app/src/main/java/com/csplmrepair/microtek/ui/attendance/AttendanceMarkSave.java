package com.csplmrepair.microtek.ui.attendance;

import static android.content.Context.LAYOUT_INFLATER_SERVICE;
import static android.content.Context.MODE_PRIVATE;
import static java.text.DateFormat.getDateTimeInstance;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.drawable.ColorDrawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.work.WorkManager;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.ui.MainActivity;
import com.csplmrepair.microtek.ui.utils.AlarmService;
import com.csplmrepair.microtek.ui.utils.ForegroundService;
import com.csplmrepair.microtek.ui.utils.InternetConnection;
import com.csplmrepair.microtek.ui.utils.NetUtils;
import com.csplmrepair.microtek.ui.utils.ProgressDialogHandler;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;
import com.csplmrepair.microtek.ui.utils.service.GPSTracker;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AttendanceMarkSave extends Fragment implements GPSTracker.GPSTrackerListener {
    View rootView;
    private static final float LOCATION_DISTANCE = 0;
    private static final int REQUEST_IN = 1;
    private static final int REQUEST_OUT = 2;
    private static final String APP_FOLDER_NAME = "Microtek";
    private static final String ATTENDANCE_FOLDER = "Attendance";
    private static final long TIME_OUT_LOC = 1000 * 30;
    private static String addIn, addOut;
    private static int cameraReq;
    private static String imageInPath, imageOutPath;
    private static boolean locCallback = true;
    String TAG = "Attendance";
    Location mLastLocation = null;
    Location curLocation;
    AlertDialog dialog, dialog2;
    GPSTracker gpsTracker;
    boolean flagCanUpdateLocation = true;
    LinearLayout leaveLayout;
    SharedPrefs sharedPrefs;
    int mStatus;
    Handler locHandler;
    private LinearLayout in, out;
    private ImageView inStatusGetter, outStatusGetter;
    private LocationManager locManagerIn = null;

    //  private static ContentValues cv;
    private LocationManager locManagerOut = null;
    private SharedPreferences sp, tempPref;
    private TextView locIn, locOut, timestampIn, timestampOut;
    private RequestQueue volleyQueue;
    private BroadcastReceiver reciever = null;
    private ImageView imageIn, imageOut;
    private LinearLayout inLayout, outLayout;
    private FusedLocationProviderClient mFusedLocationClient;
    private boolean canGetLocation = true;
    private int TIME_INTERVAL = 25000;

    private Animation blinkAnimation;

    public AttendanceMarkSave() {

    }

    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             final Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_attendance, container, false);

        gpsTracker = new GPSTracker();
        gpsTracker.setListener(this);
        gpsTracker.init(getContext());

        sharedPrefs = new SharedPrefs(getContext());

        ImageView attenanceView = getActivity().findViewById(R.id.toolbar_home);

        attenanceView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getContext(), AttendanceView.class));
            }
        });

        blinkAnimation = AnimationUtils.loadAnimation(
                requireContext(),
                R.anim.blink_animation
        );

        inLayout = (LinearLayout) rootView.findViewById(R.id.in_layout);
        outLayout = (LinearLayout) rootView.findViewById(R.id.out_layout);

        in = (LinearLayout) rootView.findViewById(R.id.in_button);
        out = (LinearLayout) rootView.findViewById(R.id.out_button);

        inStatusGetter = (ImageView) rootView.findViewById(R.id.in_status_getter);
        outStatusGetter = (ImageView) rootView.findViewById(R.id.out_status_getter);

        locIn = (TextView) rootView.findViewById(R.id.location_in);
        locOut = (TextView) rootView.findViewById(R.id.location_out);

        timestampIn = (TextView) rootView.findViewById(R.id.timestamp_in);
        timestampOut = (TextView) rootView.findViewById(R.id.timestamp_out);

        sp = getActivity().getSharedPreferences("attendance_state", MODE_PRIVATE);
        tempPref = getActivity().getSharedPreferences("temp_attendance", MODE_PRIVATE);

        volleyQueue = Volley.newRequestQueue(getContext());

        //  cv=new ContentValues();

        dialog = new ProgressDialog(getContext());
        dialog.setCancelable(false);
        dialog.setMessage("Getting Location...");

        dialog2 = new ProgressDialog(getContext());
        dialog2.setCancelable(false);
        dialog2.setMessage("Marking Attendance...");

        inStatusGetter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                getTimeAndLocation(REQUEST_IN);
            }
        });

        outStatusGetter.setOnClickListener(v -> getTimeAndLocation(REQUEST_OUT));

        in.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isMyServiceRunning(ForegroundService.class)) {
                    startService();
                }
                if (!(tempPref.getString("in_timestamp", "").isEmpty()) &&
                        !isElapsedTimeOk(REQUEST_IN) && !locIn.getText().toString().trim().isEmpty()) {
                    if (InternetConnection.isInternetConnected(getContext())) {

                        markAttendanceOnServer(REQUEST_IN);

                    } else {
                        Toast.makeText(getContext(),
                                "Please connect to internet to start your job!", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getContext(),
                            "Please get recent location and time first", Toast.LENGTH_SHORT).show();
//                    inStatusGetter.setBackgroundColor(getResources().getColor(R.color.colorApp));
                    inStatusGetter.startAnimation(blinkAnimation);
                }

            }
        });

        out.setOnClickListener(v -> {
            if (!(tempPref.getString("out_timestamp", "").isEmpty()) &&
                    !isElapsedTimeOk(REQUEST_OUT) && !locOut.getText().toString().trim().isEmpty()) {
                if (InternetConnection.isInternetConnected(getContext())) {
                    showExitDialog();
                    try {
                        requireActivity().stopService(new Intent(getActivity(), ForegroundService.class));
                        WorkManager.getInstance(getActivity()).cancelUniqueWork("LocationData");

                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                } else {
                    Toast.makeText(getContext(),
                            "Please connect to internet to end your job!", Toast.LENGTH_SHORT).show();
                }
            } else {

                Toast.makeText(getContext(), "Please get recent location and time first", Toast.LENGTH_SHORT).show();
//                outStatusGetter.setBackgroundColor(getResources().getColor(R.color.colorApp));
                outStatusGetter.startAnimation(blinkAnimation);

            }

        });
        deleteImageFile(); // remove existing
        return rootView;
    }

    private void showExitDialog() {

        LayoutInflater inflater = (LayoutInflater) requireActivity().getSystemService(LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.exit_logout, null);
        final Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(view);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        TextView title = view.findViewById(R.id.title);
        TextView message = view.findViewById(R.id.msg);
        message.setText(requireContext().getResources().getString(R.string.end_day_msg));
        title.setText(R.string.end_day);

        view.findViewById(R.id.cancel).setOnClickListener(view12 -> dialog.dismiss());
        view.findViewById(R.id.logoutFinal).setOnClickListener(view1 -> {
            markAttendanceOnServer(REQUEST_OUT);
            dialog.dismiss();
        });

        dialog.show();
    }

    public void startService() {

        if (!isAdded() || getContext() == null) {
            return;
        }

        Context context = getContext().getApplicationContext();

        Intent serviceIntent = new Intent(context, ForegroundService.class);
        serviceIntent.putExtra("inputExtra", "Foreground Service For Location Tracking");

        ContextCompat.startForegroundService(context, serviceIntent);
    }


    private void getTimeAndLocation(final int reqType) {

        final String prefKey = reqType == REQUEST_IN ? "in_timestamp" : "out_timestamp";

        JsonArrayRequest req = new JsonArrayRequest(SharedPere.Companion.getBaseUrl()+WebApi.GET_SERVER_DATETIME, new Response.Listener<JSONArray>() {

            @Override
            public void onResponse(JSONArray response) {

                try {
                    if (response.length() > 0) {

                        JSONObject obj = response.getJSONObject(0);
                        String date = obj.getString("server_date");
                        String time = obj.getString("server_time");
                        String timeStamp = date + " " + time;

                        if (reqType == REQUEST_IN) {

                            timestampIn.setText(timeStamp);
                            tempPref.edit().putString("in_date", date).apply();
                            tempPref.edit().putString("in_time", time).apply();
                            tempPref.edit().putString("in_timestamp", timeStamp).apply();

                        } else if (reqType == REQUEST_OUT) {

                            timestampOut.setText(timeStamp);
                            tempPref.edit().putString("out_date", date).apply();
                            tempPref.edit().putString("out_time", time).apply();
                            tempPref.edit().putString("out_timestamp", timeStamp).apply();

                        }

                    } else {
                        tempPref.edit().remove(prefKey).apply();
                        Toast.makeText(getContext(), "TIME API Response is invalid",
                                Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) {
                    tempPref.edit().remove(prefKey).apply();
                    e.printStackTrace();
                    Toast.makeText(getContext(), "TIME API Response error",
                            Toast.LENGTH_SHORT).show();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                tempPref.edit().remove(prefKey).apply();
                Toast.makeText(getContext(), "Unable to get time please try again later!",
                        Toast.LENGTH_SHORT).show();
            }
        });

        if (InternetConnection.isInternetConnected(getContext())) {

            final LocationManager manager = (LocationManager) getActivity().getSystemService(Context.LOCATION_SERVICE);

            if (getActivity().getPackageManager().hasSystemFeature(PackageManager.FEATURE_LOCATION_GPS)) {

                volleyQueue.add(req);
                locCallback = true;
                dialog.show();
                locMan(reqType);

            } else if (getActivity().getPackageManager().hasSystemFeature(PackageManager.FEATURE_LOCATION_NETWORK)) {
                Log.d(TAG, "validateRequest:" + "NETWORK");

                volleyQueue.add(req);
                locCallback = true;
                dialog.show();
                locMan(reqType);

            } else {

                Toast.makeText(getContext(), "Location service is not found in your device", Toast.LENGTH_SHORT).show();

            }

        } else {

            Toast.makeText(getContext(), "Please check internet connection !", Toast.LENGTH_SHORT).show();

        }

    }

    private boolean isElapsedTimeOk(int requestType) {
        //  long thresholdMilis=30*1000;
        boolean returnValue = false;
        if (requestType == REQUEST_IN) {
            long oldMilis = tempPref.getLong("in_time_cap", 0);
            //  Toast.makeText(this, "MILIS="+oldMilis, Toast.LENGTH_SHORT).show();
            if ((oldMilis != 0) && ((oldMilis + 25000) <= getTimeMilis())) {
                returnValue = true;
            }
        } else if (requestType == REQUEST_OUT) {
            long oldMilis = tempPref.getLong("out_time_cap", 0);
            //   Toast.makeText(this, "MILIS="+oldMilis, Toast.LENGTH_SHORT).show();
            if ((oldMilis != 0) && ((oldMilis + 25000) <= getTimeMilis())) {
                returnValue = true;
            }
        }
        return returnValue;
    }


    private void deleteImageFile() {

        try {
            File folder = new File(Environment.getExternalStoragePublicDirectory(APP_FOLDER_NAME) + File.separator + ATTENDANCE_FOLDER);
            if (folder.exists()) {
                File[] files = folder.listFiles();
                if (files != null) {
                    if (files.length != 0) {
                        for (File fx : files) {
                            fx.delete();
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @SuppressLint("MissingPermission")
    private void locMan(final int status) {

        try {

            mStatus = status;

            locHandler = new Handler();
            dialog.show();
            gpsTracker.checkLocationSettings();

            flagCanUpdateLocation = true;

            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (dialog.isShowing()) {
                        dialog.dismiss();
                    }
                }

            }, TIME_INTERVAL);

        } catch (Exception e) {
            e.printStackTrace();
            dismissDialog();
            Toast.makeText(getContext(), "Unable to get location ! Please retry", Toast.LENGTH_SHORT).show();
        }

    }

    public String getCurrentDate() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat mdformat = new SimpleDateFormat("yyyy-MM-dd");
        return mdformat.format(calendar.getTime());
    }

    ProgressDialogHandler pdm;
    RequestQueue requestQueue;

    private void getAttendanceStatus() {
        requestQueue = Volley.newRequestQueue(getContext());
        try {
            // user = getSharedPreferences("Login_detail", MODE_PRIVATE);
            if (NetUtils.checkConnection(getContext())) {
                pdm = new ProgressDialogHandler(getContext());
                pdm.show();
                attendence_status();
            } else {
                Toast.makeText(getContext(), "Connect to internet ...!!!", Toast.LENGTH_SHORT).show();
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        getActivity().finish();
                    }
                }, 1000);

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void attendence_status() {

        String id = sharedPrefs.getEngId();
        String URL = SharedPere.Companion.getBaseUrl()+WebApi.GET_ATTENDANCE_REPORT + getCurrentDate() + "&to=" + getCurrentDate() + "&eng_id=" + id;

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(URL, response -> {
            pdm.hide();
            parseData(response);
        }, error -> {
            pdm.hide();
            Toast.makeText(getContext(), "Timeout; Please try Again...", Toast.LENGTH_SHORT).show();
            new Handler(Looper.getMainLooper()).postDelayed(() -> getActivity().finish(), 1000);
        });
        requestQueue.getCache().clear();
        requestQueue.add(jsonArrayRequest);
    }

    private void parseData(JSONArray jsonArray) {

        try {
            if (jsonArray.length() > 0) {
                //    attendanceStatus = sharedPrefs.loadMode();
                //  if (attendanceStatus.equals("Checked")) {
                String inTimeStamp = "", outTimeStamp = "", status_in = "", status_out = "", address_in = "", address_out = "";
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = (JSONObject) jsonArray.get(i);
                    inTimeStamp = jsonObject.getString("in_datetime");
                    outTimeStamp = jsonObject.getString("out_datetime");
                    status_in = jsonObject.getString("status_in");
                    status_out = jsonObject.getString("status_out");
                    address_in = jsonObject.getString("address_in");
                    address_out = jsonObject.getString("address_out");

                }

                if (!status_in.isEmpty() && status_out.isEmpty()) {
                    if (!isMyServiceRunning(ForegroundService.class)) {
                        startService();
                    }
                    in.setEnabled(false);
//                    in.setBackgroundResource(R.drawable.button_color_disable);
                    out.setEnabled(true);
                    //   out.setBackgroundResource(R.drawable.btn_back);

                    inLayout.setAlpha(.45f);
                    inStatusGetter.setEnabled(false);

                    outLayout.setAlpha(1f);
                    outStatusGetter.setEnabled(true);


                    locIn.setText(address_in);

                    timestampIn.setText(inTimeStamp);

                    Log.d(TAG, "parseData: 1");


                } else {
                    in.setEnabled(true);
                    //   in.setBackgroundResource(R.drawable.btn_back);
                    out.setEnabled(false);
//                    out.setBackgroundResource(R.drawable.button_color_disable);
                    Log.d(TAG, "parseData: 2");
                    outLayout.setAlpha(.45f);
                    outStatusGetter.setEnabled(false);

                    inLayout.setAlpha(1f);
                    inStatusGetter.setEnabled(true);
                }

                if (!status_out.isEmpty()) {
                    getActivity().stopService(new Intent(getActivity(), ForegroundService.class));
                    getActivity().stopService(new Intent(getActivity(), AlarmService.class));
                    locOut.setText(address_out);
                    timestampOut.setText(outTimeStamp);

                    Log.d(TAG, "parseData: 3");
                    out.setEnabled(false);
//                    out.setBackgroundResource(R.drawable.button_color_disable);
                    in.setEnabled(false);
//                    in.setBackgroundResource(R.drawable.button_color_disable);

                    inLayout.setAlpha(.45f);
                    inStatusGetter.setEnabled(false);

                    outLayout.setAlpha(.45f);
                    outStatusGetter.setEnabled(false);
                } else if (status_out.isEmpty() && status_in.isEmpty()) {
                    Log.d(TAG, "parseData: 4");
                    out.setEnabled(true);
                    //     out.setBackgroundResource(R.drawable.btn_back);
                    // in.setEnabled(false);
                    // in.setBackgroundResource(R.drawable.button_color_disable);

                    // inLayout.setAlpha(.45f);
                    // inStatusGetter.setEnabled(false);

                    outLayout.setAlpha(.45f);
                    outStatusGetter.setEnabled(false);
                }
            }
            else {
                in.setEnabled(true);
//                out.setBackgroundResource(R.drawable.button_color_disable);
                out.setEnabled(false);
                in.setBackgroundResource(R.drawable.button_color_bg);
                Log.d(TAG, "parseData: 2");
                outLayout.setAlpha(.45f);
                outStatusGetter.setEnabled(false);
                locIn.setText("");
                locOut.setText("");
                timestampOut.setText("");
                timestampIn.setText("");
                inLayout.setAlpha(1f);
                inStatusGetter.setEnabled(true);
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Invalid response obtained from server!", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isMyServiceRunning(Class<?> serviceClass) {


        if (!isAdded() || getActivity() == null) {
            return false;
        }

        ActivityManager manager =
                (ActivityManager) getActivity().getSystemService(Context.ACTIVITY_SERVICE);

        if (manager == null) {
            return false;
        }

        try {
            for (ActivityManager.RunningServiceInfo service :
                    manager.getRunningServices(Integer.MAX_VALUE)) {

                if (serviceClass.getName().equals(service.service.getClassName())) {
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    private void markAttendanceOnServer(final int jobType) {

        dialog2.show();

        String jsonData = "";
        if (jobType == REQUEST_IN) {
            jsonData = getJSONAttendanceIn();
        } else if (jobType == REQUEST_OUT) {
            jsonData = getJSONAttendanceOut();
        }

        final String finalJsonData = jsonData;

        StringRequest stringRequest = new StringRequest(Request.Method.POST,SharedPere.Companion.getBaseUrl()+WebApi.ATTENDANCE,
                response -> {

                    parseAttendanceResponse(jobType, response);
                    System.out.println("responce  " + response);
                    pdm = new ProgressDialogHandler(getContext());
                    pdm.show();
                    attendence_status();
                    dismissDialog2();

                },
                error -> {
                    dismissDialog2();
                    Toast.makeText(getContext(),
                            "Failed to mark attendence !please try again", Toast.LENGTH_SHORT).show();
                }
        ) {

            @Override
            protected Map<String, String> getParams() {
                HashMap<String, String> map = new HashMap<>();
                map.put("usersJSON", finalJsonData);
                Log.d(TAG, "getParams: " + finalJsonData);
                Log.d(TAG, "getParams: " + map);
                return map;
            }
        };

        volleyQueue.add(stringRequest);
    }

    private void dismissDialog2() {

        if (dialog2 != null && dialog2.isShowing()) {
            dialog2.dismiss();
        }
    }

    public String getJSONAttendanceIn() {
        String PhoneModel = Build.MODEL;
        String AndroidVersion = Build.VERSION.RELEASE;
        String lats = tempPref.getString("lats_in", "");
        String longi = tempPref.getString("longi_in", "");
        String inDateTime = tempPref.getString("in_timestamp", "");
        String statusIn = "Job In";
        //String userID = db.getId();
        String userID = sharedPrefs.getEngId();
        String inDate = tempPref.getString("in_date", "");
        String inAddress = tempPref.getString("in_add", "");

        LinkedHashMap<String, String> jsonMap = new LinkedHashMap<>();

        jsonMap.put("longitu_in",longi);
        jsonMap.put("latitu_in",lats );
        jsonMap.put("in_datetime", inDateTime);
        jsonMap.put("status_in", statusIn);
        jsonMap.put("user_id", userID);
        jsonMap.put("insert_date", inDate);
        jsonMap.put("address_in", inAddress);
        jsonMap.put("phone_model", PhoneModel);
        jsonMap.put("android_version", AndroidVersion);

        ArrayList<LinkedHashMap<String, String>> al = new ArrayList<>();
        al.add(jsonMap);
        Gson gson = new GsonBuilder().create();

        Log.d(TAG, "getJSONAttendanceIn: " + gson.toJson(al));

        return gson.toJson(al);
    }

    public String getJSONAttendanceOut() {
        String PhoneModel = Build.MODEL;
        String AndroidVersion = Build.VERSION.RELEASE;
        String lats = tempPref.getString("lats_out", "");
        String longi = tempPref.getString("longi_out", "");
        String outDateTime = tempPref.getString("out_timestamp", "");
        String statusOut = "Job Out";
        // String userID = db.getId();
        String userID = sharedPrefs.getEngId();
        String date = tempPref.getString("out_date", "");
        String outAddress = tempPref.getString("out_add", "");

        LinkedHashMap<String, String> jsonMap = new LinkedHashMap<>();

        jsonMap.put("longitu_out",longi );
        jsonMap.put("latitu_out",lats);
        jsonMap.put("user_id", userID);
        jsonMap.put("status_out", statusOut);
        jsonMap.put("out_datetime", outDateTime);
        jsonMap.put("address_out", outAddress);
        jsonMap.put("insert_date", date);
        jsonMap.put("phone_model", PhoneModel);
        jsonMap.put("android_version", AndroidVersion);

        ArrayList<LinkedHashMap<String, String>> al = new ArrayList<>();
        al.add(jsonMap);
        Gson gson = new GsonBuilder().create();
        return gson.toJson(al);
    }

    private void parseAttendanceResponse(int req, String response) {

        String status = "";
        String msg = "";
        try {
            JSONArray jsonArray = new JSONArray(response);

            if (jsonArray.length() != 0) {

                JSONObject jsonObject = (JSONObject) jsonArray.get(0);
                status = jsonObject.get("status").toString();
                msg = jsonObject.get("msg").toString();
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }
        if (status.equalsIgnoreCase("yes")) {

            if (req == 1) {

                String timeStamp = tempPref.getString("in_timestamp", "");
                String date = tempPref.getString("in_date", "");


                if (addIn != null) {
                    sp.edit().putString("in_address", addIn.replaceAll("\n", " ")).apply();
                } else {
                    sp.edit().putString("in_address", locIn.getText().toString()).apply();
                }

                sp.edit().putString("in_timestamp", timeStamp).apply();
                sp.edit().putBoolean("attendance_state", true).apply();
                sp.edit().putString("last_login", date).apply();

                locIn.setText(addIn);
                timestampIn.setText(timeStamp);
                sharedPrefs.setMode("Checked");

                in.setEnabled(false);
//                in.setBackgroundResource(R.drawable.button_color_disable);
                out.setEnabled(true);
                //out.setBackgroundResource(R.drawable.btn_back);

                inLayout.setAlpha(.45f);
                inStatusGetter.setEnabled(false);

                outLayout.setAlpha(1f);
                outStatusGetter.setEnabled(true);

                Toast.makeText(getContext(), "Attendence marked successfully", Toast.LENGTH_SHORT).show();

            } else if (req == 2) {

                String timeStamp = tempPref.getString("out_timestamp", "");

                if (addOut != null) {
                    sp.edit().putString("out_address", addOut.replaceAll("\n", " ")).apply();
                } else {
                    sp.edit().putString("out_address", locOut.getText().toString()).apply();
                }
                sp.edit().putString("out_timestamp", timeStamp).apply();
                sp.edit().putBoolean("attendance_state", false).apply();

                locOut.setText(addOut);
                timestampOut.setText(timeStamp);

                in.setEnabled(true);
                //    in.setBackgroundResource(R.drawable.btn_back);
                out.setEnabled(false);
//                out.setBackgroundResource(R.drawable.button_color_disable);

                outLayout.setAlpha(.45f);
                outStatusGetter.setEnabled(false);

                inLayout.setAlpha(1f);
                inStatusGetter.setEnabled(true);

                Toast.makeText(getContext(), "Attendence marked successfully", Toast.LENGTH_SHORT).show();

            }


        } else if (status.equalsIgnoreCase("no") && msg.equalsIgnoreCase("Plese Log In First!") &&
                req == 2) {
            Toast.makeText(getContext(), "You can not start job without ending it first", Toast.LENGTH_SHORT).show();


        } else if (status.equalsIgnoreCase("no") && msg.equalsIgnoreCase("Data Already Exist!")) {
            Toast.makeText(getContext(), "You have already marked your attendance", Toast.LENGTH_SHORT).show();


        } else {
            Toast.makeText(getContext(), "Failed to mark attendence !please try again", Toast.LENGTH_SHORT).show();

        }
    }

    public long getTimeMilis() {
        return new Date().getTime();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Within {@code onPause()}, we pause location updates, but leave the
        // connection to GoogleApiClient intact.  Here, we resume receiving
        // location updates if the user has requested them.
        gpsTracker.onResume();
        Utils.checkSimValidation(getContext(),sharedPrefs);
        //getAttendanceStatus();
    }

    @Override
    public void onStart() {
        super.onStart();

        gpsTracker.onStart();

        tempPref.edit().clear().apply();

        IntentFilter filter = new IntentFilter();
        filter.addAction("android.attendance.status");

        getAttendanceStatus();
        sharedPrefs.removeInAttendancedetails();
        sharedPrefs.removeOutAttendancedetails();

    }

    @Override
    public void onPause() {
        super.onPause();

        // Stop location updates to save battery, but don't disconnect the GoogleApiClient object.
        gpsTracker.onPause();
    }

    private String getDateTime() {
        Date date = new Date(new Date().getTime());
        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT);
        return formatter.format(date);
    }

    private String getDateOnly() {
        long millis = System.currentTimeMillis();
        java.sql.Date date = new java.sql.Date(millis);
        return date.toString();
    }

    @Override
    public void onLocationChanged(Location location) {

        Log.d(TAG, "onLocationChanged:LOC=" + location.toString());

        if (location != null) {

            String lat = String.valueOf(location.getLatitude());
            String longi = String.valueOf(location.getLongitude());
            MainActivity.latitude = lat;
            MainActivity.Longitude = longi;

            if (flagCanUpdateLocation) {

                if (mStatus == REQUEST_IN) {

                    locIn.setText("Latitude:" + location.getLatitude() + "\nLongitude:" + location.getLongitude());

                    tempPref.edit().putString("in_add", "").apply();

                } else if (mStatus == REQUEST_OUT) {

                    locOut.setText("Latitude:" + location.getLatitude() + "\nLongitude:" + location.getLongitude());

                    tempPref.edit().putString("out_add", "").apply();
                }

                flagCanUpdateLocation = false;

                if (mStatus == REQUEST_IN) {

                    tempPref.edit().putString("lats_in", lat).apply();
                    tempPref.edit().putString("longi_in", longi).apply();

                } else if (mStatus == REQUEST_OUT) {

                    tempPref.edit().putString("lats_out", lat).apply();
                    tempPref.edit().putString("longi_out", longi).apply();

                }

                if (locCallback) {

                    locCallback = false;
                    locHandler.removeCallbacksAndMessages(null);

                    revGeocode(location, lat, longi, mStatus);

                }

                Toast.makeText(getContext(), "Longitude:" + Double.toString(location.getLatitude()) + "\nLatitude:" + Double.toString(location.getLongitude()), Toast.LENGTH_SHORT).show();
            }

        } else {

            if (dialog.isShowing()) {
                dialog.dismiss();
            }

            Toast.makeText(getContext(), "Could not get Location .Please try Again", Toast.LENGTH_SHORT).show();
        }


    }

    private void revGeocode(Location location, final String lat, final String longi, final int id) {

        Geocoder geocoder = new Geocoder(getContext(), Locale.getDefault());

        dialog.show();

        if (geocoder.isPresent()) {

            //dismissDialog();

            String add = "";

            Log.d("location:", "present");

            try {


                List<Address> address = geocoder.getFromLocation(
                        location.getLatitude(),
                        location.getLongitude(),
                        1);


                Log.d("location", "in location listener " + address.size() + address.toString());


                int i = 0;

                if (address.size() > 0) {

                    add = address.get(0).getAddressLine(0);
                    Log.d("location:", add);

                    //insert_attendance_latLng();

                    final String finalAdd1 = add;
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            dialog.dismiss();
                            if (id == REQUEST_IN) {

                                if (finalAdd1 != null && !"".equalsIgnoreCase(finalAdd1.trim()))
                                    locIn.setText(finalAdd1);

                                tempPref.edit().putString("in_add", finalAdd1).apply();
                                tempPref.edit().putLong("in_time_cap", getTimeMilis()).apply();

                                addIn = finalAdd1;

                            } else if (id == REQUEST_OUT) {

                                if (finalAdd1 != null && !"".equalsIgnoreCase(finalAdd1.trim()))
                                    locOut.setText(finalAdd1);

                                tempPref.edit().putString("out_add", finalAdd1).apply();
                                tempPref.edit().putLong("out_time_cap", getTimeMilis()).apply();

                                addOut = finalAdd1;

                            }
                        }
                    });

                } else {
                    dialog.dismiss();
                }


            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                dialog.dismiss();
            }

        } else {

            reverseGeocode(lat, longi, id);

        }
    }

    private void reverseGeocode(final String lat, final String longi, final int id) {


        String url = "https://maps.googleapis.com/maps/api/geocode/json?latlng=" + lat + "," + longi + "&key=AIzaSyCNS_tM_bzhou8HBybRpNVOJr0vdJDC0-k" + "&sensor=true";

        JsonObjectRequest js = new JsonObjectRequest(url, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                Log.d("onHandleIntent: ", response.toString());
                dismissDialog();
                try {
                    parseJSON(id, response, lat, longi);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d("onHandleIntent: ", error.toString());
                dismissDialog();
                Toast.makeText(getContext(), "Failed to fetch location",
                        Toast.LENGTH_SHORT).show();
            }
        });

        volleyQueue.add(js);
    }

    private void dismissDialog() {

        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }

    private void parseJSON(int id, JSONObject response, String lat, String longi) throws JSONException {

        String status = response.getString("status");

        if (status.equalsIgnoreCase("OK")) {

            JSONArray js = response.getJSONArray("results");
            JSONObject jss = js.getJSONObject(0);
            String add = jss.getString("formatted_address");
            Log.d("LocationAPI: ", add);

            if (id == REQUEST_IN) {
                locIn.setText(add);

                tempPref.edit().putString("in_add", add).apply();
                tempPref.edit().putLong("in_time_cap", getTimeMilis()).apply();
                addIn = add;
            } else if (id == REQUEST_OUT) {
                locOut.setText(add);

                tempPref.edit().putString("out_add", add).apply();
                tempPref.edit().putLong("out_time_cap", getTimeMilis()).apply();
                addOut = add;
            }
        }
    }


    @Override
    public void onConnectionSuspended(int cause) {

        Toast.makeText(getContext(), "onConnectionSuspended..", Toast.LENGTH_SHORT).show();

    }

    @Override
    public void onConnectionFailed(ConnectionResult result) {
        Toast.makeText(getContext(), "onConnectionFailed..", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onConnected(Bundle connectionHint) {
        Toast.makeText(getContext(), "onConnected..", Toast.LENGTH_SHORT).show();
    }

    private String getTimeStamp() {
        return getDateTimeInstance().format(new Date());
    }

    public class AttendanceReciver extends BroadcastReceiver {

        @Override
        public void onReceive(Context context, Intent intent) {

            int reqCode = intent.getIntExtra("req_code", 0);

            imageInPath = null;
            imageOutPath = null;

            if (reqCode == 1) {

                if (addIn != null) {
                    sp.edit().putString("in_address", addIn.replaceAll("\n", " ")).apply();
                } else {
                    sp.edit().putString("in_address", locIn.getText().toString()).apply();
                }
                sp.edit().putString("in_timestamp", getTimeStamp()).apply();
                sp.edit().putBoolean("attendance_state", true).apply();
                sp.edit().putString("last_login", getDateOnly()).apply();

                locIn.setText(addIn);
                timestampIn.setText(getTimeStamp());

                in.setEnabled(false);
//                in.setBackgroundResource(R.drawable.button_color_disable);
                out.setEnabled(true);
                out.setBackgroundResource(R.drawable.button_color_bg);

                Toast.makeText(context, "Attendence marked successfully", Toast.LENGTH_SHORT).show();

            } else if (reqCode == 2) {

                if (addOut != null) {
                    sp.edit().putString("out_address", addOut.replaceAll("\n", " ")).apply();
                } else {

                    sp.edit().putString("out_address", locOut.getText().toString()).apply();
                }
                sp.edit().putString("out_timestamp", getTimeStamp()).apply();
                sp.edit().putBoolean("attendance_state", false).apply();

                locOut.setText(addOut);
                timestampOut.setText(getTimeStamp());

                in.setEnabled(true);
                in.setBackgroundResource(R.drawable.button_color_bg);
                out.setEnabled(false);
//                out.setBackgroundResource(R.drawable.button_color_disable);

                Toast.makeText(context, "Attendence marked successfully", Toast.LENGTH_SHORT).show();
                getActivity().stopService(new Intent(getActivity(), ForegroundService.class));
                getActivity().stopService(new Intent(getActivity(), AlarmService.class));
            } else if (reqCode == 0 || reqCode == 15) {
                Toast.makeText(context, "Failed to mark attendence !please try again", Toast.LENGTH_SHORT).show();
            } else if (reqCode == 5) {
                Toast.makeText(context, "You can not start job without ending it first", Toast.LENGTH_SHORT).show();
            } else if (reqCode == 20) {
                Toast.makeText(context, "You have already marked your attendance", Toast.LENGTH_SHORT).show();
            } else if (reqCode == 567) {
                dialog2.show();
            } else if (reqCode == 589) {
                if (dialog2 != null && dialog2.isShowing()) {
                    dialog2.dismiss();
                }
            }

        }
    }
}
