package com.csplmrepair.microtek.data.model;

import com.google.gson.annotations.SerializedName;

public class BillToMobileResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("msgg")
    private String msgg;

    @SerializedName("mobile")
    private String mobile;


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMsgg() {
        return msgg;
    }

    public void setMsgg(String msgg) {
        this.msgg = msgg;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
}