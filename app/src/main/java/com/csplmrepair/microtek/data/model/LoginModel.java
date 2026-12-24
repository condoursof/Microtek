package com.csplmrepair.microtek.data.model;

import java.util.List;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class LoginModel
{

    @SerializedName("username")
    @Expose
    private String username;
    @SerializedName("usercode")
    @Expose
    private String usercode;
    @SerializedName("contact_no")
    @Expose
    private String contactNo;
    @SerializedName("password")
    @Expose
    private String password;
    @SerializedName("branch_code")
    @Expose
    private String branchCode;
    @SerializedName("branch_name")
    @Expose
    private String branchName;
    @SerializedName("maplist")
    @Expose
    private List<Object> maplist;
    @SerializedName("state")
    @Expose
    private String state;
    @SerializedName("city")
    @Expose
    private String city;
    @SerializedName("status")
    @Expose
    private String status;
    @SerializedName("trc_flag")
    @Expose
    private String trcFlag;

    @SerializedName("app_token")
    @Expose
    private String appToken;

    public LoginModel() {
    }

    public String getAppToken() {
        return appToken;
    }


    public String getUsername() {
        return username==null?"":username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUsercode() {
        return usercode==null?"":usercode;
    }

    public void setUsercode(String usercode) {
        this.usercode = usercode;
    }

    public String getContactNo() {
        return contactNo==null?"":contactNo;
    }

    public void setContactNo(String contactNo) {
        this.contactNo = contactNo;
    }

    public String getPassword() {
        return password==null?"":password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getBranchCode() {
        return branchCode==null?"":branchCode;
    }

    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }

    public String getBranchName() {
        return branchName==null?"":branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public List<Object> getMaplist() {
        return maplist==null?null:maplist;
    }

    public void setMaplist(List<Object> maplist) {
        this.maplist = maplist;
    }

    public String getState() {
        return state==null?"":state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getCity() {
        return city==null?"":city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Object getStatus() {
        return status==null?"":status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTrcFlag() {
        return trcFlag==null?"":trcFlag;
    }

    public void setTrcFlag(String trcFlag) {
        this.trcFlag = trcFlag;
    }



}
