package com.csplmrepair.microtek.data.model;

public class SacnedModel {
    public String partcode;
    public String serial_no;
    public String no;
    public String fileName = "";
    public String encodedeString = "";
    public String type;

    public String getEncodedeString() {
        return encodedeString;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setEncodedeString(String encodedeString) {
        this.encodedeString = encodedeString;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getPartcode() {
        return partcode;
    }

    public void setPartcode(String partcode) {
        this.partcode = partcode;
    }

    public String getSerial_no() {
        return serial_no;
    }

    public void setSerial_no(String serial_no) {
        this.serial_no = serial_no;
    }

    public String getNo() {
        return no;
    }

    public void setNo(String no) {
        this.no = no;
    }
}
