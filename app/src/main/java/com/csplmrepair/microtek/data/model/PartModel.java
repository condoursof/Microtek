package com.csplmrepair.microtek.data.model;

public class PartModel {
    String partid, partname, productid, partcode, saleprice, status, unitid, modelid, servicecost, alternate_partcode,eng_ok_stock;

    public String getEng_ok_stock() {
        return eng_ok_stock==null?"0":eng_ok_stock;
    }

    public void setEng_ok_stock(String eng_ok_stock) {
        this.eng_ok_stock = eng_ok_stock;
    }

    public String getServicecost() {
        return servicecost;
    }

    public void setServicecost(String servicecost) {
        this.servicecost = servicecost;
    }

    public String getModelid() {
        return modelid;
    }

    public void setModelid(String modelid) {
        this.modelid = modelid;
    }

    public String getPartid() {
        return partid;
    }

    public void setPartid(String partid) {
        this.partid = partid;
    }

    public String getPartname() {
        return partname;
    }

    public String getAlternate_partcode() {
        return alternate_partcode;
    }

    public void setAlternate_partcode(String alternate_partcode) {
        this.alternate_partcode = alternate_partcode;
    }

    public void setPartname(String partname) {
        this.partname = partname;
    }

    public String getProductid() {
        return productid;
    }

    public void setProductid(String productid) {
        this.productid = productid;
    }

    public String getPartcode() {
        return partcode;
    }

    public void setPartcode(String partcode) {
        this.partcode = partcode;
    }

    public String getSaleprice() {
        return saleprice;
    }

    public void setSaleprice(String saleprice) {
        this.saleprice = saleprice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUnitid() {
        return unitid;
    }

    public void setUnitid(String unitid) {
        this.unitid = unitid;
    }

    @Override
    public String toString() {

        if (partname.equals ("Please Select")) {
            return partname;
        }
        else {
            if (!alternate_partcode.isEmpty ()) {
                return partname + " | " + partcode + " " + " - ( " + alternate_partcode + " )";
            } else {
                return partname + " | " + partcode;
            }
        }
    }
}
