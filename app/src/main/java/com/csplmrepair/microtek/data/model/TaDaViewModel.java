package com.csplmrepair.microtek.data.model;

public class TaDaViewModel {
    private String foodexpense, courier_expense, mobile_expense, other_expense, Local_conveyance, total_km, conveyance_type, total_cost;

    private String submit_date;

    private String jobNumber;

    public String getFoodexpense() {
        return foodexpense;
    }

    public void setFoodexpense(String foodexpense) {
        this.foodexpense = foodexpense;
    }

    public String getCourier_expense() {
        return courier_expense;
    }

    public void setCourier_expense(String courier_expense) {
        this.courier_expense = courier_expense;
    }

    public String getLocal_conveyance() {
        return Local_conveyance;
    }

    public void setLocal_conveyance(String local_conveyance) {
        this.Local_conveyance = local_conveyance;
    }

    public String getMobile_expense() {
        return mobile_expense;
    }

    public void setMobile_expense(String mobile_expense) {
        this.mobile_expense = mobile_expense;
    }

    public String getOther_expense() {
        return other_expense;
    }

    public void setOther_expense(String other_expense) {
        this.other_expense = other_expense;
    }

    public String getTotal_km() {
        return total_km;
    }

    public void setTotal_km(String total_km) {
        this.total_km = total_km;
    }

    public String getTotal_cost() {
        return total_cost;
    }

    public void setTotal_cost(String total_cost) {
        this.total_cost = total_cost;
    }

    public String getSubmit_date() {
        return submit_date;
    }

    public void setSubmit_date(String submit_date) {
        this.submit_date = submit_date;
    }

    public String getConveyance_type() {
        return conveyance_type;
    }

    public void setConveyance_type(String conveyance_type) {
        this.conveyance_type = conveyance_type;
    }

    public String getJobNumber() {
        return jobNumber;
    }

    public void setJobNumber(String jobNumber) {
        this.jobNumber = jobNumber;
    }
}