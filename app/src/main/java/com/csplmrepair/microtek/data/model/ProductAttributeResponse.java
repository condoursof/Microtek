package com.csplmrepair.microtek.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ProductAttributeResponse {

    @SerializedName("status")
    private boolean status;

    @SerializedName("product_id")
    private String productId;

    @SerializedName("model_id")
    private String modelId;

    @SerializedName("data")
    private List<ProductAttributeModel> data;


    private SerialNoModelValidateModel serialModel;

    public SerialNoModelValidateModel getSerialModel() {
        return serialModel;
    }

    public void setSerialModel(SerialNoModelValidateModel serialModel) {
        this.serialModel = serialModel;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getModelId() {
        return modelId;
    }

    public void setModelId(String modelId) {
        this.modelId = modelId;
    }

    public List<ProductAttributeModel> getData() {
        return data;
    }

    public void setData(List<ProductAttributeModel> data) {
        this.data = data;
    }
}