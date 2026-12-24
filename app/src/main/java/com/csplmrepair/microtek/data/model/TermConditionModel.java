package com.csplmrepair.microtek.data.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
public class TermConditionModel {
    @SerializedName("usercode")
    @Expose
    private String usercode;
    @SerializedName("eng_name")
    @Expose
    private String engName;
    @SerializedName("agrement_flag")
    @Expose
    private String agrementFlag;
    @SerializedName("agree_date")
    @Expose
    private String agreeDate;
    @SerializedName("msg_id")
    @Expose
    private String msgId;

    public String getUsercode() {
        return usercode;
    }

    public void setUsercode(String usercode) {
        this.usercode = usercode;
    }

    public String getEngName() {
        return engName;
    }

    public void setEngName(String engName) {
        this.engName = engName;
    }

    public String getAgrementFlag() {
        return agrementFlag==null?"":agrementFlag;
    }

    public void setAgrementFlag(String agrementFlag) {
        this.agrementFlag = agrementFlag;
    }

    public String getAgreeDate() {
        return agreeDate==null?"":agreeDate;
    }

    public void setAgreeDate(String agreeDate) {
        this.agreeDate = agreeDate;
    }

    public String getMsgId() {
        return msgId;
    }

    public void setMsgId(String msgId) {
        this.msgId = msgId;
    }

}
