package com.csplmrepair.microtek.data.model;

import androidx.annotation.NonNull;

public class FieldSolutionModel {
    private String _id;
    private String solution;
    private String product_cat;
    private String product_id;
    private String part_replace;
    private String solutioncode;

    public String get_id() {
        return _id;
    }

    public void set_id(String _id) {
        this._id = _id;
    }

    public String getSolution() {
        return solution;
    }

    public void setSolution(String solution) {
        this.solution = solution;
    }

    public String getProduct_cat() {
        return product_cat;
    }

    public void setProduct_cat(String product_cat) {
        this.product_cat = product_cat;
    }

    public String getProduct_id() {
        return product_id;
    }

    public void setProduct_id(String product_id) {
        this.product_id = product_id;
    }

    public String getPart_replace() {
        return part_replace;
    }

    public void setPart_replace(String part_replace) {
        this.part_replace = part_replace;
    }

    public String getSolutioncode() {
        return solutioncode;
    }

    public void setSolutioncode(String solutioncode) {
        this.solutioncode = solutioncode;
    }

    @NonNull
    @Override
    public String toString() {
        if(solution.equalsIgnoreCase("Please Select")){
            return solution;
        }
        return solution+"("+solutioncode+")";
    }
}
