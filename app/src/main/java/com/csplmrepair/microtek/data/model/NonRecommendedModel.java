package com.csplmrepair.microtek.data.model;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;


public class NonRecommendedModel {

    @SerializedName("id")
    @Expose
    private String id="";
    @SerializedName("name")
    @Expose
    private String name="";

    public String getId() {
        return id==null?"":id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name==null?"":name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
     /*   if(name.equalsIgnoreCase("Please Select")){
            return name;
        }*/

       /* StringBuilder sb = new StringBuilder();
        sb.append(name);
        sb.append(" (");
        sb.append(id);
        sb.append(")");*/
        return name;
    }

}