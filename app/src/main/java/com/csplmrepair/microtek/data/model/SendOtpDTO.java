package com.csplmrepair.microtek.data.model;

public class SendOtpDTO {
    private String otp;
    private String err_msg;

    public String getOtp() {
        return otp==null?"":otp;
    }

    public String getErr_msg() {
        return err_msg==null?"":err_msg;
    }


}