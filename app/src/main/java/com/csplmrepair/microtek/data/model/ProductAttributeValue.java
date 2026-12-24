package com.csplmrepair.microtek.data.model;

import java.util.List;

public class ProductAttributeValue {

    public String attributeCode;
    public String attributeName;
    public String inputType;
    public String value;
    public String attributeStatusType;
    public String imageRequired;
    public String imageFile;
    public String fileName;
    public String imgPath;
    public List<String> dropDownValue;


    public ProductAttributeValue() {}

    public ProductAttributeValue(
            String attributeCode,
            String attributeName,
            String inputType,
            String value) {

        this.attributeCode = attributeCode;
        this.attributeName = attributeName;
        this.inputType = inputType;
        this.value = value;
    }

    public ProductAttributeValue(
            String attributeCode,
            String attributeName,
            String inputType,
            String value,
            String attributeStatusType,
            String imageRequired,
            String imageFile,
            String fileName,
            String imgPath,
            List<String> dropDownValue) {

        this.attributeCode = attributeCode;
        this.attributeName = attributeName;
        this.inputType = inputType;
        this.value = value;
        this.attributeStatusType = attributeStatusType;
        this.imageRequired = imageRequired;
        this.imageFile = imageFile;
        this.fileName = fileName;
        this.imgPath = imgPath;
        this.dropDownValue = dropDownValue;
    }
}