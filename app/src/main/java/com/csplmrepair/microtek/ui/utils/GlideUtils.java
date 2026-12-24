package com.csplmrepair.microtek.ui.utils;

import android.content.Context;
import android.widget.ImageView;

import com.bumptech.glide.Glide;

public class GlideUtils {
    public static void loadGif(Context context, ImageView imageView, int resId) {
        Glide.with(context)
                .asGif()
                .load(resId)
                .into(imageView);
    }
}