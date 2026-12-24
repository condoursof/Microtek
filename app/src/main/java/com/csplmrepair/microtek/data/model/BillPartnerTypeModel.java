package com.csplmrepair.microtek.data.model;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class BillPartnerTypeModel {

    @SerializedName("userid")
    @Expose
    private String userid;
    @SerializedName("sap_id")
    @Expose
    private String sapId;
    @SerializedName("name")
    @Expose
    private String name;
    @SerializedName("type")
    @Expose
    private String type;
    @SerializedName("mobile")
    @Expose
    private String mobile;

    public String getMobile() {
        return mobile==null?"":mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getUserid() {
        return userid==null?"":userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public String getSapId() {
        return sapId==null?"":sapId;
    }

    public void setSapId(String sapId) {
        this.sapId = sapId;
    }

    public String getName() {
        return name==null?"":name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type==null?"":type;
    }

    public void setType(String type) {
        this.type = type;
    }

    @Override
    public String toString() {
        if(name==null){
            return "";
        }
        if(sapId==null){
            sapId = "";
        }
        if (mobile==null){
            mobile = "";
        }
        if(name=="Please Select"){
            return name;
        }
        return  name + "(" + sapId + ")"+" | "+mobile;
    }

}
