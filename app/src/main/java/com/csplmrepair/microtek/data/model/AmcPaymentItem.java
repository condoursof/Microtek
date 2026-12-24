package com.csplmrepair.microtek.data.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class AmcPaymentItem {

    @SerializedName("amcid")
    @Expose
    private String amcid;
    @SerializedName("isActualSap")
    @Expose
    private String isActualSap;
    @SerializedName("actualRetailerSapId")
    @Expose
    private String actualRetailerSapId;
    @SerializedName("partner_name_val")
    @Expose
    private String partnerNameVal;
    @SerializedName("partnerTypeName")
    @Expose
    private String partnerTypeName;
    @SerializedName("totalAmt")
    @Expose
    private String totalAmt;
    @SerializedName("cash_handle_charg")
    @Expose
    private String cashHandleCharg;

    @SerializedName("card_charges")
    @Expose
    private String cardCharges;

    public String getCardCharges() {
        return cardCharges==null?"":cardCharges;
    }

    public void setCardCharges(String cardCharges) {
        this.cardCharges = cardCharges;
    }


    public String getAmcid() {
        return amcid==null?"":amcid;
    }

    public void setAmcid(String amcid) {
        this.amcid = amcid;
    }

    public String getIsActualSap() {
        return isActualSap==null?"":isActualSap;
    }

    public void setIsActualSap(String isActualSap) {
        this.isActualSap = isActualSap;
    }

    public String getActualRetailerSapId() {
        return actualRetailerSapId==null?"":actualRetailerSapId;
    }

    public void setActualRetailerSapId(String actualRetailerSapId) {
        this.actualRetailerSapId = actualRetailerSapId;
    }

    public String getPartnerNameVal() {
        return partnerNameVal==null?"":partnerNameVal;
    }

    public void setPartnerNameVal(String partnerNameVal) {
        this.partnerNameVal = partnerNameVal;
    }

    public String getPartnerTypeName() {
        return partnerTypeName==null?"":partnerTypeName;
    }

    public void setPartnerTypeName(String partnerTypeName) {
        this.partnerTypeName = partnerTypeName;
    }

    public String getTotalAmt() {
        return totalAmt==null?"":totalAmt;
    }

    public void setTotalAmt(String totalAmt) {
        this.totalAmt = totalAmt;
    }

    public String getCashHandleCharg() {
        return cashHandleCharg==null?"":cashHandleCharg;
    }

    public void setCashHandleCharg(String cashHandleCharg) {
        this.cashHandleCharg = cashHandleCharg;
    }
}


