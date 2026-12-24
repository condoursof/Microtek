package com.csplmrepair.microtek.data.model;

import androidx.annotation.NonNull;

import java.io.Serializable;

public class SerialPartModel implements Serializable {

    private String serialNo;
    private String serialPartCode;

    public SerialPartModel(){}

    public SerialPartModel(String serialNo, String serialPartCode) {
        this.serialNo = serialNo;
        this.serialPartCode = serialPartCode;
    }

    public String getSerialNo(){
        return serialNo;
    }

    public void setSerialNo(String serialNo){
        this.serialNo = serialNo;
    }

    public String getSerialPartCode(){
        return serialPartCode;
    }

    public void setSerialPartCode(String serialPartCode){
        this.serialPartCode = serialPartCode;
    }

    @NonNull
    @Override
    public String toString() {
        return serialNo;
    }
}
