package com.csplmrepair.microtek.data.model;

import androidx.annotation.NonNull;

public class FieldResultModel {
    private String fault;
    private String fault_id;

    public String getFault() {
        return fault;
    }

    public void setFault(String fault) {
        this.fault = fault;
    }

    public String getFault_id() {
        return fault_id;
    }

    public void setFault_id(String fault_id) {
        this.fault_id = fault_id;
    }

    @NonNull
    @Override
    public String toString() {
        return fault;
    }
}
