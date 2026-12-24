package com.csplmrepair.microtek.data.model;

public class InitialReadingDetails {
    private String initial_c1="";
    private String initial_c2="";
    private String initial_c3="";
    private String initial_c4="";
    private String initial_c5="";
    private String initial_c6="";
    private String initial_c7="";
    private String met_status="";
    private String initial_ocv="";
    private String initial_temperature="";
    private String initial_sg_c1 ="", initial_sg_c2 ="", initial_sg_c3 ="", initial_sg_c4 ="", initial_sg_c5 ="", initial_sg_c6 ="";

    public String getInitial_temperature() {
        return initial_temperature;
    }

    public String getInitial_c7() {
        return initial_c7;
    }

    public void setInitial_c7(String initial_c7) {
        this.initial_c7 = initial_c7;
    }

    public String getMet_status() {
        return met_status==null?"":met_status;
    }

    public void setMet_status(String met_status) {
        this.met_status = met_status;
    }



    public void setInitial_temperature(String initial_temperature) {
        this.initial_temperature = initial_temperature;
    }

    public String getInitial_c1() {
        return initial_c1;
    }

    public void setInitial_c1(String initial_c1) {
        this.initial_c1 = initial_c1;
    }

    public String getInitial_c2() {
        return initial_c2;
    }

    public void setInitial_c2(String initial_c2) {
        this.initial_c2 = initial_c2;
    }

    public String getInitial_c3() {
        return initial_c3;
    }

    public void setInitial_c3(String initial_c3) {
        this.initial_c3 = initial_c3;
    }

    public String getInitial_c4() {
        return initial_c4;
    }

    public void setInitial_c4(String initial_c4) {
        this.initial_c4 = initial_c4;
    }

    public String getInitial_c5() {
        return initial_c5;
    }

    public void setInitial_c5(String initial_c5) {
        this.initial_c5 = initial_c5;
    }

    public String getInitial_ocv() {
        return initial_ocv;
    }

    public void setInitial_ocv(String initial_ocv) {
        this.initial_ocv = initial_ocv;
    }

    public String getInitial_sg_c1() {
        return initial_sg_c1;
    }

    public void setInitial_sg_c1(String initial_sg_c1) {
        this.initial_sg_c1 = initial_sg_c1;
    }

    public String getInitial_sg_c2() {
        return initial_sg_c2;
    }

    public void setInitial_sg_c2(String initial_sg_c2) {
        this.initial_sg_c2 = initial_sg_c2;
    }

    public String getInitial_sg_c3() {
        return initial_sg_c3;
    }

    public void setInitial_sg_c3(String initial_sg_c3) {
        this.initial_sg_c3 = initial_sg_c3;
    }

    public String getInitial_sg_c4() {
        return initial_sg_c4;
    }

    public void setInitial_sg_c4(String initial_sg_c4) {
        this.initial_sg_c4 = initial_sg_c4;
    }

    public String getInitial_sg_c5() {
        return initial_sg_c5;
    }

    public void setInitial_sg_c5(String initial_sg_c5) {
        this.initial_sg_c5 = initial_sg_c5;
    }

    public String getInitial_sg_c6() {
        return initial_sg_c6;
    }

    public void setInitial_sg_c6(String initial_sg_c6) {
        this.initial_sg_c6 = initial_sg_c6;
    }


    public String getInitial_c6() {
        return initial_c6;
    }

    public void setInitial_c6(String initial_c6) {
        this.initial_c6 = initial_c6;
    }

    public  void emptyModel(){
        this.initial_c1="";
        this.initial_c2="";
        this.initial_c3="";
        this.initial_c4="";
        this.initial_c5="";
        this.initial_c6="";
        this.initial_sg_c1 ="";
        this.initial_sg_c2 ="";
        this.initial_sg_c3 ="";
        this.initial_sg_c4 ="";
        this.initial_sg_c5 ="";
        this.initial_sg_c6 ="";
        this.initial_ocv="";
    }
}
