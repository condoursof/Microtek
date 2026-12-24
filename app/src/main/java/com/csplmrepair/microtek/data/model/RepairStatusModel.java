package com.csplmrepair.microtek.data.model;

import java.io.Serializable;

public class RepairStatusModel implements Serializable {

    private String id;
    private String status_id;
    private String status;

    public RepairStatusModel(){}
    public RepairStatusModel(String status_id, String status){
        this.status_id = status_id;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStatus_id() {
        return status_id;
    }

    public void setStatus_id(String status_id) {
        this.status_id = status_id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return status;
    }
}
