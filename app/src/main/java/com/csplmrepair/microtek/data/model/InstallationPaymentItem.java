package com.csplmrepair.microtek.data.model;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class InstallationPaymentItem {

    @SerializedName("job_no")
    @Expose
    public String jobNo;
    @SerializedName("service_charge")
    @Expose
    public String serviceCharge;
    @SerializedName("partnerId")
    @Expose
    public String partnerId;
    @SerializedName("partner_name_val")
    @Expose
    public String partnerNameVal;
    @SerializedName("partnerTypeName")
    @Expose
    public String partnerTypeName;
    @SerializedName("totalAmt")
    @Expose
    public String totalAmt;
    @SerializedName("cash_handle_charg")
    @Expose
    public String cashHandleCharg;

    @SerializedName("card_charges")
    @Expose
    private String cardCharges;

    public String getCardCharges() {
        return cardCharges==null?"":cardCharges;
    }

    public void setCardCharges(String cardCharges) {
        this.cardCharges = cardCharges;
    }

    public String getJobNo() {
        return jobNo;
    }

    public void setJobNo(String jobNo) {
        this.jobNo = jobNo;
    }

    public String getServiceCharge() {
        return serviceCharge==null?"":serviceCharge;
    }

    public void setServiceCharge(String serviceCharge) {
        this.serviceCharge = serviceCharge;
    }

    public String getPartnerId() {
        return partnerId;
    }

    public void setPartnerId(String partnerId) {
        this.partnerId = partnerId;
    }

    public String getPartnerNameVal() {
        return partnerNameVal==null?"":partnerNameVal;
    }

    public void setPartnerNameVal(String partnerNameVal) {
        this.partnerNameVal = partnerNameVal==null?"":partnerNameVal;
    }

    public String getPartnerTypeName() {
        return partnerTypeName;
    }

    public void setPartnerTypeName(String partnerTypeName) {
        this.partnerTypeName = partnerTypeName;
    }

    public String getTotalAmt() {
        return totalAmt;
    }

    public void setTotalAmt(String totalAmt) {
        this.totalAmt = totalAmt;
    }

    public String getCashHandleCharg() {
        return cashHandleCharg;
    }

    public void setCashHandleCharg(String cashHandleCharg) {
        this.cashHandleCharg = cashHandleCharg;
    }
}