package com.csplmrepair.microtek.data.model;

import com.google.gson.annotations.SerializedName;

public class SaveComplaintResponse {

    @SerializedName("id")
    private String id;

    @SerializedName("status")
    private String status;

    @SerializedName("redirect_flag")
    private String redirectFlag;

    @SerializedName("status_code")
    private int statusCode;

    public String getId() {
        return id == null ? "" : id;
    }

    public String getStatus() {
        return status==null?"":status;
    }

    public String getRedirectFlag() {
        return redirectFlag==null?"":redirectFlag;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public boolean isSuccess() {
        return statusCode == 200;
    }

    public String getMessage() {
        return getStatus();
    }
}