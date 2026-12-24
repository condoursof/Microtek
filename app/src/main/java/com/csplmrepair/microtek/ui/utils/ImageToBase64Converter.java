package com.csplmrepair.microtek.ui.utils;

import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URL;

public class ImageToBase64Converter {
    public static String imageToBase64(String imageUrl) {
        try {
            // Open a connection to the URL
            URL url = new URL(imageUrl);
            InputStream inputStream = url.openStream();

            // Read the image data as bytes
            byte[] bytes;
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                bytes = inputStream.readAllBytes();
            }else{
                bytes = stream.toByteArray();
            }

            inputStream.close();

            // Convert bytes to Base64
            return Base64.encodeToString(bytes, Base64.DEFAULT)==null?"":Base64.encodeToString(bytes, Base64.DEFAULT);
        } catch (Exception e) {
            e.printStackTrace();
            return null; // Return null if an error occurs
        }
    }
}
