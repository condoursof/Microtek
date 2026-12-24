package com.csplmrepair.microtek.data.model;

import java.io.Serializable;

public class PartUsedModel implements Serializable {

    String jobno;
    String partname;
    String serialNo;
    String detailInvqty;
    String detailrate;
    String detailamt;
    String cunsumedt;
    String partid;

    public String getJobno() {
        return jobno;
    }

    public void setJobno(String jobno) {
        this.jobno = jobno;
    }

    public String getPartname() {
        return partname;
    }

    public void setPartname(String partname) {
        this.partname = partname;
    }

    public String getSerialNo() {
        return serialNo;
    }

    public void setSerialNo(String serialNo) {
        this.serialNo = serialNo;
    }

    public String getDetailInvqty() {
        return detailInvqty;
    }

    public void setDetailInvqty(String detailInvqty) {
        this.detailInvqty = detailInvqty;
    }

    public String getDetailrate() {
        return detailrate;
    }

    public void setDetailrate(String detailrate) {
        this.detailrate = detailrate;
    }

    public String getDetailamt() {
        return detailamt;
    }

    public void setDetailamt(String detailamt) {
        this.detailamt = detailamt;
    }

    public String getCunsumedt() {
        return cunsumedt;
    }

    public void setCunsumedt(String cunsumedt) {
        this.cunsumedt = cunsumedt;
    }

    public String getPartid() {
        return partid;
    }

    public void setPartid(String partid) {
        this.partid = partid;
    }
}
