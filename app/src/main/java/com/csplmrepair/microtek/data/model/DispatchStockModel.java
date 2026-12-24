package com.csplmrepair.microtek.data.model;

import java.io.Serializable;
import java.util.ArrayList;

public class DispatchStockModel implements Serializable {

    private boolean checked = false;
    private String partName = "";
    private String challan_no = "";
    private String partId = "";
    private String jobNo = "";
    private String partCode = "";
    private String qty = "";
    private String consumeDate = "";
    private String status = "";
    private String engId = "";
    private String receiveQty = "";
    private String freshQty = "";
    private String damageQty = "";
    private String shortQty = "";
    private String excessQty = "";
    private String req_qty = "";
    private String remark = "";
    private String partSerializ;
    private String serial_no;
    private String ok2faulty;
    private String scan_flag;
    private int scanQty;
    private ArrayList<ReceivedSerial> serial_details;
    private boolean shouldChecked =false;

    public String getChallan_no() {
        return challan_no;
    }

    public void setChallan_no(String challan_no) {
        this.challan_no = challan_no;
    }

    public String getScan_flag() {
        return scan_flag == null ? "" : scan_flag;
    }

    public void setScan_flag(String scan_flag) {
        this.scan_flag = scan_flag;
    }

    public boolean shouldChecked() {
        return shouldChecked;
    }
    public void setShouldChecked(boolean shouldChecked) {
        this.shouldChecked = shouldChecked;
    }

    private ArrayList<SacnedModel> sacnedModelArrayList;

    public ArrayList<SacnedModel> getSacnedModelArrayList() {
        return sacnedModelArrayList;
    }

    public int getScanQty() {
        return scanQty;
    }

    public void setScanQty(int scanQty) {
        this.scanQty = scanQty;
    }

    public void setSacnedModelArrayList(ArrayList<SacnedModel> sacnedModelArrayList) {
        this.sacnedModelArrayList = sacnedModelArrayList;
    }

    public String getSerial_no() {
        return serial_no;
    }

    public void setSerial_no(String serial_no) {
        this.serial_no = serial_no;
    }

    public String getOk2faulty() {
        return ok2faulty;
    }

    public void setOk2faulty(String ok2faulty) {
        this.ok2faulty = ok2faulty;
    }

    public String getPartSerializ() {
        return partSerializ == null ? "" : partSerializ;
    }

    public void setPartSerializ(String partSerializ) {
        this.partSerializ = partSerializ;
    }

    public boolean isChecked() {
        return checked;
    }

    public void setChecked(boolean checked) {
        this.checked = checked;
    }

    public String getPartName() {
        return partName;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }

    public void setPartId(String partId) {
        this.partId = partId;
    }

    public String getPartId() {
        return partId;
    }

    public void setJobNo(String jobNo) {
        this.jobNo = jobNo;
    }

    public String getJobNo() {
        return jobNo;
    }

    public void setPartCode(String partCode) {
        this.partCode = partCode;
    }

    public String getPartCode() {
        return partCode;
    }

    public void setQty(String qty) {
        this.qty = qty;
    }

    public String getQty() {
        return qty;
    }

    public void setConsumeDate(String consumeDate) {
        this.consumeDate = consumeDate;
    }

    public String getConsumeDate() {
        return consumeDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setReceiveQty(String receiveQty) {
        this.receiveQty = receiveQty;
    }

    public String getReceiveQty() {
        return receiveQty;
    }

    public void setFreshQty(String freshQty) {
        this.freshQty = freshQty;
    }

    public String getFreshQty() {
        return freshQty;
    }

    public void setDamageQty(String damageQty) {
        this.damageQty = damageQty;
    }

    public String getDamageQty() {
        return damageQty;
    }

    public void setShortQty(String shortQty) {
        this.shortQty = shortQty;
    }

    public String getShortQty() {
        return shortQty;
    }

    public void setExcessQty(String excessQty) {
        this.excessQty = excessQty;
    }

    public String getExcessQty() {
        return excessQty;
    }

    public void setReq_qty(String req_qty) {
        this.req_qty = req_qty;
    }

    public String getReq_qty() {
        return req_qty;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getRemark() {
        return remark;
    }

    public ArrayList<ReceivedSerial> getSerial_details() {
        return serial_details;
    }

    public void setList(ArrayList<ReceivedSerial> list) {
        this.serial_details = list;
    }

    public static class  ReceivedSerial{
         private String imei1;
         private String part;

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
