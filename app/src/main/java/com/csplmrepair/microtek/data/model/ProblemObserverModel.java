package com.csplmrepair.microtek.data.model;

import androidx.annotation.NonNull;

public class ProblemObserverModel {
    private String id;
    private String symp_code;
    private String product_id;
    private String details;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSymp_code() {
        return symp_code;
    }

    public void setSymp_code(String symp_code) {
        this.symp_code = symp_code;
    }

    public String getProduct_id() {
        return product_id;
    }

    public void setProduct_id(String product_id) {
        this.product_id = product_id;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }



    @NonNull
    @Override
    public String toString() {
        return details;
    }
}
