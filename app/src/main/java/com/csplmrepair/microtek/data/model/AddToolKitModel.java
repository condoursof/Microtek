package com.csplmrepair.microtek.data.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class AddToolKitModel {

    String type, spare, qty, subType, subTypeCode, reqno, docket_no, courier_name, dispatch_date, avl_qty, status, reqDate;
    boolean req_from;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSpare() {
        return spare;
    }

    public void setSpare(String spare) {
        this.spare = spare;
    }

    public String getQty() {
        return qty;
    }

    public void setQty(String qty) {
        this.qty = qty;
    }

    public String getSubType() {
        return subType;
    }

    public void setSubType(String subType) {
        this.subType = subType;
    }

    public String getSubTypeCode() {
        return subTypeCode;
    }

    public void setSubTypeCode(String subTypeCode) {
        this.subTypeCode = subTypeCode;
    }

    public String getReqNo() {
        return reqno;
    }

    public void setReqNo(String reqno) {
        this.reqno = reqno;
    }

    public String getDocketNo() {
        return docket_no;
    }

    public void setDocketNo(String docket_no) {
        this.docket_no = docket_no;
    }

    public String getCourierName() {
        return courier_name;
    }

    public void setCourierName(String courier_name) {
        this.courier_name = courier_name;
    }

    public String getDispatchDate() {
        return dispatch_date;
    }

    public void setDispatchDate(String dispatch_date) {
        this.dispatch_date = dispatch_date;
    }

    public boolean getReqFrom() {
        return req_from;
    }

    public void setReqFrom(boolean req_from) {
        this.req_from = req_from;
    }

    public String getAvlQty() {
        return avl_qty;
    }

    public void setAvlQty(String avl_qty) {
        this.avl_qty = avl_qty;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReqDate() {
        return reqDate;
    }

    public void setReqDate(String reqDate) {
        this.reqDate = reqDate;
    }

}


