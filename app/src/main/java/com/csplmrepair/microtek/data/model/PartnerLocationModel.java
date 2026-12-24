package com.csplmrepair.microtek.data.model;

import androidx.annotation.NonNull;

public class PartnerLocationModel {
    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCity_code() {
        return city_code;
    }

    public void setCity_code(String city_code) {
        this.city_code = city_code;
    }

    private String city;
    private String city_code;

    @NonNull
    @Override
    public String toString() {
        return city;
    }
}
