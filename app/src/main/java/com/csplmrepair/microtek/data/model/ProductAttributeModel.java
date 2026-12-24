package com.csplmrepair.microtek.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class ProductAttributeModel {

    @SerializedName("parameter_category")
    private String parameterCategory;

    @SerializedName("attributes")
    private List<Attribute> attributes;

    public String getParameterCategory() {
        return parameterCategory;
    }

    public void setParameterCategory(String parameterCategory) {
        this.parameterCategory = parameterCategory;
    }

    public List<Attribute> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<Attribute> attributes) {
        this.attributes = attributes;
    }

    public static class Attribute {

        private int attributeIndex;
        private int categoryIndex;
        @SerializedName("attribute_code")
        private String attributeCode;

        @SerializedName("attribute_name")
        private String attributeName;

        @SerializedName("image_required")
        private String imageRequired;

        @SerializedName("input_type")
        private String inputType;

        @SerializedName("drop_down_value")
        private List<String> dropDownValue;

        @SerializedName("status_type_ok")
        private List<String> statusTypeOk;

        @SerializedName("status_type_not_ok")
        private List<String> statusTypeNotOk;

        public int getAttributeIndex() {
            return attributeIndex;
        }

        public void setAttributeIndex(int attributeIndex) {
            this.attributeIndex = attributeIndex;
        }

        public int getCategoryIndex() {
            return categoryIndex;
        }

        public void setCategoryIndex(int categoryIndex) {
            this.categoryIndex = categoryIndex;
        }

        public String getAttributeCode() {
            return attributeCode;
        }

        public void setAttributeCode(String attributeCode) {
            this.attributeCode = attributeCode;
        }

        public String getAttributeName() {
            return attributeName;
        }

        public void setAttributeName(String attributeName) {
            this.attributeName = attributeName;
        }

        public String getImageRequired() {
            return imageRequired;
        }

        public void setImageRequired(String imageRequired) {
            this.imageRequired = imageRequired;
        }

        public String getInputType() {
            return inputType;
        }

        public void setInputType(String inputType) {
            this.inputType = inputType;
        }

        public List<String> getDropDownValue() {
            return dropDownValue;
        }

        public void setDropDownValue(List<String> dropDownValue) {
            this.dropDownValue = dropDownValue;
        }

        public List<String> getStatusTypeOk() {
            return statusTypeOk;
        }

        public void setStatusTypeOk(List<String> statusTypeOk) {
            this.statusTypeOk = statusTypeOk;
        }

        public List<String> getStatusTypeNotOk() {
            return statusTypeNotOk;
        }

        public void setStatusTypeNotOk(List<String> statusTypeNotOk) {
            this.statusTypeNotOk = statusTypeNotOk;
        }
    }
}