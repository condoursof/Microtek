package com.csplmrepair.microtek.data.model;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

import java.util.List;


public class PartModelDefective {

    @SerializedName("partcode")
    private String partcode;

    @SerializedName("part_name")
    private String partName;

    @SerializedName("FreshQty")
    private String FreshQty;

    @SerializedName("partSerializ")
    private String partSerializ;

    @SerializedName("serialdetails")
    private List<ComplaintMasterModel.SerialDetails> serialDetails;

    public List<ComplaintMasterModel.SerialDetails> getSerialDetails() {
        return serialDetails;
    }

    public void setSerialDetails(List<ComplaintMasterModel.SerialDetails> serialDetails) {
        this.serialDetails = serialDetails;
    }

    public String getPartSerial() {
        return partSerializ==null?"":partSerializ;
    }

    public void setPartSerial(String partSerializ) {
        this.partSerializ = partSerializ;
    }

    public String getFreshQty() {
        return FreshQty==null?"":FreshQty;
    }

    public void setFreshQty(String freshQty) {
        FreshQty = freshQty;
    }

    public String getPartcode() {
        return partcode == null? "" : partcode;
    }

    public String getPartName() {
        return partName == null? "" : partName;
    }

    public void setPartcode(String partcode) {
        this.partcode = partcode;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }


    @NonNull
    @Override
    public String toString() {
        if (partName != null && partName.equalsIgnoreCase("Please Select"))  {
            return partName;
        }

        return partName == null? "" : partName+" | "+ partcode;
    }
}
