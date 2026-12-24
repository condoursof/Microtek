package com.csplmrepair.microtek.data.model;

import android.widget.Toast;

import com.csplmrepair.microtek.ui.MainActivity;

public class VocModel {
    String id;
    String voc_code;
    String details;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getVoc_code() {
        return voc_code;
    }

    public void setVoc_code(String voc_code) {
        this.voc_code = voc_code;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    @Override
    public String toString() {
        return  details ;
    }
}



