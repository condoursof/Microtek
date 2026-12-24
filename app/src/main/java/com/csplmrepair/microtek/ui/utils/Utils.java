package com.csplmrepair.microtek.ui.utils;

import static com.csplmrepair.microtek.ui.server.ServerNameKt.isLithiumBuild;
import static com.csplmrepair.microtek.ui.utils.common.AppVersionControlKt.isPaymentVersion;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.location.Location;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.csplmrepair.microtek.BuildConfig;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.auth.profile.login.Login;
import com.csplmrepair.microtek.ui.server.ServerNameKt;
import com.csplmrepair.microtek.ui.utils.validation.ValidationManagerKt;

import org.jetbrains.annotations.NotNull;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.net.URLConnection;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Utils {

   /* public static final int IMAGE_HEIGHT = 458;
    public static final int IMAGE_WIDTH = 442;*/

   /* public static final int IMAGE_HEIGHT = 1580;
    public static final int IMAGE_WIDTH = 1580;*/

  /*   public static final int IMAGE_HEIGHT = 2000;
    public static final int IMAGE_WIDTH = 2000;*/

    public static final int IMAGE_WIDTH = 1440;
    public static final int IMAGE_HEIGHT = 900;

    public static float distanceInMeters = 900;
    private static Dialog simDialog;

    public static boolean checkPunchInAllowed(double punchLat,double punchLon,double customerLat,double customerLng) {

        float[] results = new float[1];

        Location.distanceBetween(
                punchLat,
                punchLon,
                customerLat,
                customerLng,
                results
        );

        distanceInMeters = results[0];

        int allowedRadius = 2000;

        return distanceInMeters <= allowedRadius;

    }


    public static double roundTo2Decimal(double value) {
        String str = String.valueOf(value);
        int index = str.indexOf(".");

        if (index >= 0 && str.length() - index - 1 > 2) {

            return BigDecimal.valueOf(value)
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();
        }

        return value;
    }
    public static String generateUnixTimestamp() {
        return String.valueOf(System.currentTimeMillis());
    }


    public static boolean isValidPassword(String pass) {

        String regex = "^(?=.*[0-9])"
                + "(?=.*[a-z])(?=.*[A-Z])"
                + "(?=.*[@#$%^&+=])"
                + "(?=\\S+$).{6,20}$";

        Pattern pattern = Pattern.compile (regex);
        Matcher m = pattern.matcher (pass);
        if (pass != null && m.matches ()) {

            return true;
        }
        return false;
    }

    public static void requestInputFocus(Context context, EditText editText) {
        editText.requestFocus ();
        InputMethodManager imm = (InputMethodManager) context.getSystemService (Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput (editText, InputMethodManager.SHOW_IMPLICIT);
    }

    public static boolean isMyServiceRunningForground(Class<?> serviceClass, Context context) {
        ActivityManager manager = (ActivityManager) context.getSystemService (Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices (Integer.MAX_VALUE)) {
            if (serviceClass.getName ().equals (service.service.getClassName ())) {
                return true;
            }
        }
        return false;
    }

    public static boolean isTimeBetweenTwoTime(String initialTime, String finalTime, String currentTime) throws ParseException {

        String reg = "^([0-1][0-9]|2[0-3]):([0-5][0-9]):([0-5][0-9])$";

        if (initialTime.matches (reg) && finalTime.matches (reg) && currentTime.matches (reg)) {
            boolean valid = false;
            //Start Time
            java.util.Date inTime = new SimpleDateFormat ("HH:mm:ss").parse (initialTime);
            Calendar calendar1 = Calendar.getInstance ();
            calendar1.setTime (inTime);

            //Current Time
            java.util.Date checkTime = new SimpleDateFormat ("HH:mm:ss").parse (currentTime);
            Calendar calendar3 = Calendar.getInstance ();
            calendar3.setTime (checkTime);

            //End Time
            java.util.Date finTime = new SimpleDateFormat ("HH:mm:ss").parse (finalTime);
            Calendar calendar2 = Calendar.getInstance ();
            calendar2.setTime (finTime);

            if (finalTime.compareTo (initialTime) < 0) {
                calendar2.add (Calendar.DATE, 1);
                calendar3.add (Calendar.DATE, 1);
            }

            java.util.Date actualTime = calendar3.getTime ();
            if ((actualTime.after (calendar1.getTime ()) || actualTime.compareTo (calendar1.getTime ()) == 0) && actualTime.before (calendar2.getTime ())) {
                valid = true;
            }
            return valid;
        } else {
            throw new IllegalArgumentException ("not a valid time, expecting HH:MM:SS format");
        }
    }

    public static Bitmap scaleBitmap(Bitmap bitmap, int wantedWidth, int wantedHeight) {
        Bitmap output = Bitmap.createBitmap (wantedWidth, wantedHeight, Bitmap.Config.ARGB_8888);
        if(bitmap!=null){
            Canvas canvas = new Canvas (output);
            Matrix m = new Matrix ();
            m.setScale ((float) wantedWidth / bitmap.getWidth (), (float) wantedHeight / bitmap.getHeight ());
            canvas.drawBitmap (bitmap, m, new Paint ());
        }


        return output;

    }

    public static boolean isMyServiceRunning(Class<?> serviceClass, Context context) {
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (serviceClass.getName().equals(service.service.getClassName ())) {
                return true;
            }
        }
        return false;
    }

    public static void hideKeyboard(Activity activity) {
        try {

            InputMethodManager imm = (InputMethodManager) activity.getSystemService (Activity.INPUT_METHOD_SERVICE);

            if (activity == null || imm == null) {
                return;
            }
            //Find the currently focused view, so we can grab the correct window token from it.
            View view = activity.getCurrentFocus ();
            //If no view currently has focus, create a new one, just so we can grab a window token from it
            if (view == null) {
                view = new View (activity);
            }

            if (view.getWindowToken() != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }

        } catch (Exception e) {
            e.printStackTrace ();
        }
    }



    public static long getDifferenceDays(String inputString1, String inputString2) {
        SimpleDateFormat myFormat = new SimpleDateFormat ("yyyy-MM-dd");

        long days = 0;

        try {
            Date date1 = myFormat.parse (inputString1);
            Date date2 = myFormat.parse (inputString2);
            long diff = date2.getTime () - date1.getTime ();
            days = (diff / (1000 * 60 * 60 * 24));

        } catch (ParseException e) {
            e.printStackTrace ();
        }

        return days;
    }

    public static Date getDateFromString(String dtStart) {

        SimpleDateFormat format = new SimpleDateFormat ("yyyy-MM-dd");
        Date date = null;
        try {
            date = format.parse (dtStart);
            System.out.println (date);
            return date;
        } catch (ParseException e) {
            e.printStackTrace ();
        }
        return date;
    }

    public static String getCurrentDate() {
        SimpleDateFormat sdfDate = new SimpleDateFormat ("yyyy-MM-dd");
        Date now = new Date ();
        String strDate = sdfDate.format (now);
        return strDate;
    }
    public static String getCurrentDateCalendar() {

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat mdformat = new SimpleDateFormat("yyyy-MM-dd");
        return mdformat.format(calendar.getTime());
    }

    public static Bitmap loadBitmap(String url) {
        Bitmap bm = null;
        InputStream is = null;
        BufferedInputStream bis = null;
        try {
            URLConnection conn = new URL (url).openConnection ();
            conn.connect ();
            is = conn.getInputStream ();
            bis = new BufferedInputStream (is, 8192);
            bm = BitmapFactory.decodeStream (bis);
        } catch (Exception e) {
            e.printStackTrace ();
        } finally {
            if (bis != null) {
                try {
                    bis.close ();
                } catch (IOException e) {
                    e.printStackTrace ();
                }
            }
            if (is != null) {
                try {
                    is.close ();
                } catch (IOException e) {
                    e.printStackTrace ();
                }
            }
        }
        return bm;
    }

    @NotNull
    public static String getVersionName(Context context) {
        try {
            PackageInfo packageInfo= context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            return packageInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
          return "";
        }
    }

    public static void showExitDialog(Context context, String title, String msg) {

        if (simDialog != null && simDialog.isShowing()) {
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(context);

        View view = inflater.inflate(R.layout.exit_logout, null);

        Dialog dialog = new Dialog(context);
        simDialog = dialog;

        dialog.setContentView(view);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(
                    new ColorDrawable(Color.TRANSPARENT)
            );
        }

        ((TextView) view.findViewById(R.id.title)).setText(title);
        ((TextView) view.findViewById(R.id.msg)).setText(msg);

        Button logoutFinal = view.findViewById(R.id.logoutFinal);
        Button cancel = view.findViewById(R.id.cancel);

        logoutFinal.setVisibility(View.VISIBLE);
        cancel.setVisibility(View.GONE);
        logoutFinal.setText("OK");

        logoutFinal.setOnClickListener(v -> {
            dialog.dismiss();
            simDialog = null;

            SharedPrefs sharedPrefs = new SharedPrefs(context);
            sharedPrefs.setPwd("");

            Intent i = new Intent(context, Login.class);
            i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK |
                    Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(i);
        });

        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        dialog.setOnDismissListener(d -> simDialog = null);

        dialog.show();
    }

    public static void showExitDialog2(Context context, String title, String msg) {

        if (simDialog != null && simDialog.isShowing()) {
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.exit_logout, null);

        Dialog dialog = new Dialog(context);
        simDialog = dialog;

        dialog.setContentView(view);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(
                    new ColorDrawable(Color.TRANSPARENT)
            );
        }

        ((TextView) view.findViewById(R.id.title)).setText(title);
        ((TextView) view.findViewById(R.id.msg)).setText(msg);

        Button logoutFinal = view.findViewById(R.id.logoutFinal);
        Button cancel = view.findViewById(R.id.cancel);

        logoutFinal.setVisibility(View.VISIBLE);
        cancel.setVisibility(View.GONE);
        logoutFinal.setText("OK");

        logoutFinal.setOnClickListener(v -> {
            dialog.dismiss();
        });

        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        dialog.setOnDismissListener(d -> simDialog = null);

        dialog.show();
    }
    public static boolean allowSIMValidation() {

        if(isLithiumBuild()){
            return !BuildConfig.DEBUG ;
        }

        return false ;
    }

    public static boolean checkSimValidation(Context context, SharedPrefs sharedPrefs) {

        if (!allowSIMValidation()) {
            return true;
        }

        String contactNo = sharedPrefs.getContactNo();

        if (contactNo == null || contactNo.length() < 10) {
            return false;
        }

        if (!ValidationManagerKt.isLineNumber(context, contactNo)) {

            String maskedNumber =
                    contactNo.substring(0, 2)
                            + "*****"
                            + contactNo.substring(7, 10);

            showExitDialog(
                    context,
                    "Please log in using your registered mobile number " + maskedNumber,
                    "To update your number or for any other queries, please contact the CRM Team."
            );

            return false;
        }

        return true;
    }
}
