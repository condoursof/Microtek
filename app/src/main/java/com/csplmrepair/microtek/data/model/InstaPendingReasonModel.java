package com.csplmrepair.microtek.data.model;

public class InstaPendingReasonModel {
    String id = "", name = "";

    public InstaPendingReasonModel(){}
    public InstaPendingReasonModel(String id, String reason){
        this.id = id;
        this.name = reason;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getReason() {
        return name;
    }

    public void setReason(String reason) {
        this.name = reason;
    }

    @Override
    public String toString() {
        return name;
    }
}
