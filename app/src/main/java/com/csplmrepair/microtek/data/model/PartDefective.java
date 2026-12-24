package com.csplmrepair.microtek.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class PartDefective {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private List<PartModelDefective> data;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<PartModelDefective> getData() {
        return data;
    }

    public void setData(List<PartModelDefective> data) {
        this.data = data;
    }




}
