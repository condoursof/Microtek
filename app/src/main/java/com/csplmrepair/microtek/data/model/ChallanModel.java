package com.csplmrepair.microtek.data.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ChallanModel implements Serializable {

    private String challanNo = "";
    private String challanDate = "";
    private boolean checked = false;
    private String status = "";
    private List<DispatchStockModel.ReceivedSerial> serial_details;
    private List<DispatchStockModel> challandetails;

    public List<DispatchStockModel> getChallandetails() {
        return challandetails;
    }

    public void setChallandetails(List<DispatchStockModel> challandetails) {
        this.challandetails = challandetails;
    }

    public List<DispatchStockModel.ReceivedSerial> getSerial_details() {
        return serial_details;
    }

    public void setSerial_details(List<DispatchStockModel.ReceivedSerial> serial_details) {
        this.serial_details = serial_details;
    }

    public void setChallanNo(String challanNo){
        this.challanNo = challanNo;
    }

    public String getChallanNo(){
        return challanNo;
    }

    public void setChallanDate(String challanDate){
        this.challanDate = challanDate;
    }

    public String getChallanDate(){
        return challanDate;
    }

    public boolean isChecked() {
        return checked;
    }

    public void setChecked(boolean checked) {
        this.checked = checked;
    }

    public void setChallanStatus(String status) { this.status = status;}

    public String getStatus(){return status;}
}
