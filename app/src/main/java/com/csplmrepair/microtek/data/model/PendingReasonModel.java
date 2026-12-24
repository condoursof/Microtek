package com.csplmrepair.microtek.data.model;


import androidx.annotation.NonNull;

public class PendingReasonModel {
    String id = "", reason = "",status="";

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getReason() {
        return reason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }


    @NonNull
    @Override
    public String toString() {
        if(reason.equalsIgnoreCase("Please Select")){
            return reason;
        }
        return reason;
    }
}
