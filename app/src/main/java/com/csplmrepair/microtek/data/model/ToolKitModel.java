package com.csplmrepair.microtek.data.model;

import java.io.Serializable;

public class ToolKitModel implements Serializable {

    private String id;
    private String name = "";
    private String code = "";

    public void setId(String id) {
        this.id = id;
    }

    public String getid() {
        return id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    @Override
    public String toString() {
        return name.trim()+" "+ code;
    }
}
