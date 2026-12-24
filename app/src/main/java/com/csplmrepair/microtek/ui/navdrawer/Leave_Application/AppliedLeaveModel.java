package com.csplmrepair.microtek.ui.navdrawer.Leave_Application;

public class AppliedLeaveModel {

    String leaveid;
    String leave_type;
    String sub_leave_type;
    String leave_date;
    String leave_toDate;

    String app_date;
    String approve_by;
    String requested_by;
    String leave_reason;
    String status;

    public String getLeaveid() {
        return leaveid;
    }

    public void setLeaveid(String leaveid) {
        this.leaveid = leaveid;
    }

    public String getLeave_type() {
        return leave_type;
    }

    public void setLeave_type(String leave_type) {
        this.leave_type = leave_type;
    }

    public String getSub_leave_type() {
        return sub_leave_type;
    }

    public void setSub_leave_type(String sub_leave_type) {
        this.sub_leave_type = sub_leave_type;
    }

    public String getLeave_date() {
        return leave_date;
    }

    public void setLeave_date(String leave_date) {
        this.leave_date = leave_date;
    }

    public String getApp_date() {
        return app_date;
    }

    public void setApp_date(String app_date) {
        this.app_date = app_date;
    }

    public String getApprove_by() {
        return approve_by;
    }

    public void setApprove_by(String approve_by) {
        this.approve_by = approve_by;
    }

    public String getRequested_by() {
        return requested_by;
    }

    public void setRequested_by(String requested_by) {
        this.requested_by = requested_by;
    }

    public String getLeave_reason() {
        return leave_reason;
    }

    public void setLeave_reason(String leave_reason) {
        this.leave_reason = leave_reason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLeave_toDate() {
        return leave_toDate;
    }

    public void setLeave_toDate(String leave_toDate) {
        this.leave_toDate = leave_toDate;
    }
}
