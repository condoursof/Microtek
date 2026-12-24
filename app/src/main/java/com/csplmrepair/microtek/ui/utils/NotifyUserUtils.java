package com.csplmrepair.microtek.ui.utils;

import android.app.AlertDialog;
import android.content.Context;

public class NotifyUserUtils {
    public static void showResponse(String res, Context context) {

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setMessage(res).setCancelable(false).setPositiveButton("OK", (dialog, id) -> dialog.cancel());
        AlertDialog alert = builder.create();
        // Setting the title manually
        /*alert.setTitle("Microtek Care");*/
        alert.setTitle("Microtek ");
        alert.show();
    }
    public static void showResponse(Context context,String res,String title) {

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setMessage(res).setCancelable(false).setPositiveButton("OK", (dialog, id) -> dialog.cancel());
        AlertDialog alert = builder.create();
        // Setting the title manually
        alert.setTitle(title);
        alert.show();
    }
}
