package com.csplmrepair.microtek.data.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

public class Stock implements Serializable {
    private String partid;
    private String partcode;
    private String partname;
    private String price;
    private String sale_price_ext;
    private String FreshQty;
    private String FaultyQty;
    private String status;
    private String RGP;
    private String eng;
    private String stock_report_link;
    private String partSerializ;
    private String part_searilized;
    private List<SerialDetail> serialdetails;

    private String returnQty;
    private String holdQty;
    private String part_group;
    private String uom;
    private String additional_price;
    private boolean repair_under_days;
    private boolean repair_under_days_sr;
    private boolean isDummyGenerated;

    public Stock() {
    }

    public List<SerialDetail> getSerialdetails() {
        return serialdetails;
    }

    public void setSerialdetails(List<SerialDetail> serialdetails) {
        this.serialdetails = serialdetails;
    }

    public String getPart_searilized() {
        return part_searilized;
    }

    public void setPart_searilized(String part_searilized) {
        this.part_searilized = part_searilized;
    }

    public boolean isDummyGenerated() {
        return isDummyGenerated;
    }

    public void setDummyGenerated(boolean dummyGenerated) {
        isDummyGenerated = dummyGenerated;
    }

    public String getSale_price_ext(){
        if(sale_price_ext==null) return "0.00";
        if(sale_price_ext.isEmpty()) return "0.00";
        return sale_price_ext;
    }

    public void setSale_price_ext(String sale_price_ext) {
        this.sale_price_ext = sale_price_ext;
    }

    public boolean isRepair_under_days() {
        return repair_under_days;
    }

    public void setRepair_under_days(boolean repair_under_days) {
        this.repair_under_days = repair_under_days;
    }

    public boolean isRepair_under_days_sr() {
        return repair_under_days_sr;
    }

    public void setRepair_under_days_sr(boolean repair_under_days_sr) {
        this.repair_under_days_sr = repair_under_days_sr;
    }

    public boolean isRepairUnderDaysSr() {
        return repair_under_days_sr;
    }

    public void setRepairUnderDaysSr(boolean repair_under_days_sr) {
        this.repair_under_days_sr = repair_under_days_sr;
    }


    public boolean isUnderDays() {
        return repair_under_days;
    }

    public void setUnderDays(boolean underDays) {
        this.repair_under_days = underDays;
    }

    public Stock(String partcode, String partname) {
        this.partcode = partcode;
        this.partname = partname;
    }

    public String getAdditional_price() {
        return additional_price==null?"":additional_price;
    }

    public void setAdditional_price(String additional_price) {
        this.additional_price = additional_price;
    }

    public String getUom() {
        return uom==null?"":uom;
    }

    public void setUom(String uom) {
        this.uom = uom;
    }

    public String getPart_group() {
        return part_group==null?"":part_group;
    }

    public void setPart_group(String part_group) {
        this.part_group = part_group;
    }

    public String getPartSerial() {
        return partSerializ==null?"":partSerializ;
    }

    public void setPartSerial(String serializ) {
        this.partSerializ = serializ;
    }

    public String getStock_report_link() {
        return stock_report_link==null?"":stock_report_link;
    }

    public void setStock_report_link(String stock_report_link) {
        this.stock_report_link = stock_report_link;
    }

    public String getPartid() {
        return partid==null?"":partid;
    }

    public void setPartid(String partid) {
        this.partid = partid;
    }

    public String getPartcode() {
        return partcode==null?"":partcode;
    }

    public void setPartcode(String partcode) {
        this.partcode = partcode;
    }

    public String getPartname() {
        return partname==null?"":partname;
    }

    public void setPartname(String partname) {
        this.partname = partname;
    }

    public String getPrice() {
        if(price==null || price.isEmpty()) return "0.00";
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getFreshQty() {
        return FreshQty==null?"":FreshQty;
    }

    public void setFreshQty(String freshQty) {
        FreshQty = freshQty;
    }

    public String getFaultyQty() {
        return FaultyQty==null?"":FaultyQty;
    }

    public void setFaultyQty(String faultyQty) {
        FaultyQty = faultyQty;
    }

    public String getStatus() {
        return status==null?"":status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getEng() {
        return eng==null?"":eng;
    }

    public void setEng(String eng) {
        this.eng = eng;
    }

    public String getRGP() {
        return RGP;
    }

    public void setRGP(String RGP) {
        this.RGP = RGP;
    }

    @Override
    public String toString() {
        if (partname.equals ("Please Select")) {
            return partname;
        } else {
            return partname + "|" + partcode;
        }
    }

    public String getReturnQty() {
        return returnQty==null?"":returnQty;
    }

    public void setReturnQty(String returnQty) {
        this.returnQty = returnQty;
    }

    public String getHoldQty() {
        return holdQty==null?"":holdQty;
    }

    public void setHoldQty(String holdQty) {
        this.holdQty = holdQty;
    }


   public static class SerialDetail implements Serializable {

       String imei1 = null;

       String part = null;

       public String getImei1() {
           return imei1;
       }

       public void setImei1(String imei1) {
           this.imei1 = imei1;
       }

       public String getPart() {
           return part;
       }

       public void setPart(String part) {
           this.part = part;
       }
   }

}

///////////////



