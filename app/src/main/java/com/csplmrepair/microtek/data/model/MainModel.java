package com.csplmrepair.microtek.data.model;



public class MainModel {

   private String pending_count;
   private String closed_count;
   private String all_count;
   private String war_collection;
   private String amt_collection;
    private String no_collection;
    private String pendingSeven;
    private String achievedTarget;

    public String getAchievedTarget() {
        return achievedTarget;
    }

    public void setAchievedTarget(String achievedTarget) {
        this.achievedTarget = achievedTarget;
    }

    public String getPendingSeven() {
        return pendingSeven;
    }

    public void setPendingSeven(String pendingSeven) {
        this.pendingSeven = pendingSeven;
    }

    public String getPending_count() {
        return pending_count;
    }

    public void setPending_count(String pending_count) {
        this.pending_count = pending_count;
    }

    public String getClosed_count() {
        return closed_count;
    }

    public void setClosed_count(String closed_count) {
        this.closed_count = closed_count;
    }

    public String getAll_count() {
        return all_count;
    }

    public void setAll_count(String all_count) {
        this.all_count = all_count;
    }

    public String getWar_collection() {
        return war_collection;
    }

    public void setWar_collection(String war_collection) {
        this.war_collection = war_collection;
    }

    public String getAmt_collection() {
        return amt_collection;
    }

    public void setAmt_collection(String amt_collection) {
        this.amt_collection = amt_collection;
    }

    public String getNo_collection() {
        return no_collection;
    }

    public void setNo_collection(String no_collection) {
        this.no_collection = no_collection;
    }
}
