package com.csplmrepair.microtek.data.model;

public class RequestReasonModel {
    String id = "", reason = "";

    public RequestReasonModel(){}
    public RequestReasonModel(String id, String reason){
        this.id = id;
        this.reason = reason;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    @Override
    public String toString() {
        return reason;
    }
}
