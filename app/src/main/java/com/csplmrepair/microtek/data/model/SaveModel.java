package com.csplmrepair.microtek.data.model;


import com.google.gson.JsonElement;

public class SaveModel {
    private String id;
    private JsonElement status;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public JsonElement getStatus() {
        return status;
    }

    public void setStatus(JsonElement status) {
        this.status = status;
    }
}
