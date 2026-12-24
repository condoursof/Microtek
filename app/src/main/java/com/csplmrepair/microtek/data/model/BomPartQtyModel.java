package com.csplmrepair.microtek.data.model;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class BomPartQtyModel {

    @SerializedName("id")
    @Expose
    private String id;
    @SerializedName("model_id")
    @Expose
    private String modelId;
    @SerializedName("partcode")
    @Expose
    private String partcode;
    @SerializedName("req_qty")
    @Expose
    private String reqQty;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getModelId() {
        return modelId;
    }

    public void setModelId(String modelId) {
        this.modelId = modelId;
    }

    public String getPartcode() {
        return partcode;
    }

    public void setPartcode(String partcode) {
        this.partcode = partcode;
    }

    public String getReqQty() {
        return reqQty;
    }

    public void setReqQty(String reqQty) {
        this.reqQty = reqQty;
    }

}