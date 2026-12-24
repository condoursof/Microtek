package com.csplmrepair.microtek.data.model;

public class SolutionModel {
    String _id, solution, product_id, product_cat, part_replace, solutioncode;

    public String get_id() {
        return _id;
    }

    public void set_id(String _id) {
        this._id = _id;
    }

    public String getSolution() {
        return solution==null?"":solution;
    }

    public void setSolution(String solution) {
        this.solution = solution;
    }

    public String getProduct_id() {
        return product_id==null?"":product_id;
    }

    public void setProduct_id(String product_id) {
        this.product_id = product_id;
    }

    public String getProduct_cat() {
        return product_cat==null?"":product_cat;
    }

    public void setProduct_cat(String product_cat) {
        this.product_cat = product_cat;
    }

    public String getPart_replace() {
        return part_replace==null?"":part_replace;
    }

    public void setPart_replace(String part_replace) {
        this.part_replace = part_replace;
    }

    public String getSolutioncode() {
        return solutioncode==null?"":solutioncode;
    }

    public void setSolutioncode(String solutioncode) {
        this.solutioncode = solutioncode;
    }

    @Override
    public String toString() {
        return solution;
    }
}

