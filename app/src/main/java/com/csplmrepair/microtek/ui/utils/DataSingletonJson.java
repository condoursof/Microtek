package com.csplmrepair.microtek.ui.utils;

import org.json.JSONArray;
import org.json.JSONObject;

public class DataSingletonJson {
    private static DataSingletonJson instance;

    private DataSingletonJson() {
    }

    public static synchronized DataSingletonJson getInstance() {
        if (instance == null) {
            instance = new DataSingletonJson();
        }
        return instance;
    }

    private String imageArray,saveArray,other_image;
    private JSONObject paymentJson;

    public JSONObject getPaymentJson() {
        return paymentJson;
    }

    public void setPaymentJson(JSONObject paymentJson) {
        this.paymentJson = paymentJson;
    }

    public String getImageArray() {
        return imageArray;
    }

    public void setImageArray(String imageArray) {
        this.imageArray = imageArray;
    }

    public String getSaveArray() {
        return saveArray;
    }

    public void setSaveArray(String saveArray) {
        this.saveArray = saveArray;
    }

    public static void setInstance(DataSingletonJson instance) {
        DataSingletonJson.instance = instance;
    }

    public String getOther_image() {
        return other_image;
    }

    public void setOther_image(String other_image) {
        this.other_image = other_image;
    }
}
