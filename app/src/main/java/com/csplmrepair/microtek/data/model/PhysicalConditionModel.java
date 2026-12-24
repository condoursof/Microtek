package com.csplmrepair.microtek.data.model;

import androidx.annotation.NonNull;

public class PhysicalConditionModel {
    private String name;
    private String id;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }


    @NonNull
    @Override
    public String toString() {
        if(name.equalsIgnoreCase("Please Select")){
            return name;
        }
        return name+"("+id+")";
    }
}
