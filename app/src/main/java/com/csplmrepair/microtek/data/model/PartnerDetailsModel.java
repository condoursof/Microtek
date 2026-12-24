package com.csplmrepair.microtek.data.model;

import com.google.gson.annotations.SerializedName;

public class PartnerDetailsModel {

    @SerializedName("sap_id")
    private String sapId;

    @SerializedName("name")
    private String name;

    @SerializedName("address")
    private String address;

    @SerializedName("pincode")
    private String pincode;

    @SerializedName("mobile")
    private String mobile;

    public PartnerDetailsModel(String sapId, String name, String address, String pincode, String mobile) {
        this.sapId = sapId;
        this.name = name;
        this.address = address;
        this.pincode = pincode;
        this.mobile = mobile;
    }

    public String getSapId() {
        return sapId;
    }

    public void setSapId(String sapId) {
        this.sapId = sapId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
}