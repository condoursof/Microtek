package com.csplmrepair.microtek.ui.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

public class DialerHelper {


    public static void open(Context context, String number) {

        Intent intent = new Intent (Intent.ACTION_DIAL);
        intent.setData (Uri.parse ("tel:" + number));
        context.startActivity (intent);

    }

}
