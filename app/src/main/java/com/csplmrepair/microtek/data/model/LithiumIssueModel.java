package com.csplmrepair.microtek.data.model;

import com.google.gson.annotations.SerializedName;

public class LithiumIssueModel {

    @SerializedName("name")
    private String name;

    @SerializedName("disc")
    private String disc;

    public LithiumIssueModel() {
    }

    public LithiumIssueModel(String name, String disc) {
        this.name = name;
        this.disc = disc;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDisc() {
        return disc;
    }

    public void setDisc(String disc) {
        this.disc = disc;
    }

    @Override
    public String toString() {
        return disc;
    }
}