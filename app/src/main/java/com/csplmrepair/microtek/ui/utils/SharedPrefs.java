package com.csplmrepair.microtek.ui.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefs {
    private static SharedPreferences mSharedPrefs = null;
    SharedPreferences mySharedPref;

    public SharedPrefs(Context context) {
        mySharedPref = context.getSharedPreferences("filename", Context.MODE_PRIVATE);
    }

    public void setUserName(String username) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("username", username);
        editor.apply();
    }

    public String getUserName() {
        String id = mySharedPref.getString("username", "");
        return id;
    }

    public void setMode(String state) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("mode", state);
        editor.apply();
    }

    public String loadMode() {
        String state = mySharedPref.getString("mode", "");
        return state;
    }

    public void setEngId(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("eng_id", id);
        editor.apply();
    }

    public String getEngId() {
        String id = mySharedPref.getString("eng_id", "");
        return id;
    }

    public void setPwd(String pwd) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("pwd", pwd);
        editor.apply();
    }

    public String getPwd() {
        String pwd = mySharedPref.getString("pwd", "");
        return pwd;
    }

    public void setType(String pwd) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("type", pwd);
        editor.apply();
    }

    public String getType() {
        String pwd = mySharedPref.getString("type", "");
        return pwd;
    }

    public void setLoginId(String loginId) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("loginID", loginId);
        editor.apply();
    }

    public void setNotScanAttempt(int attempt) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putInt("attempt", attempt);
        editor.apply();
    }

    public int getNotScanAttempt() {
        return mySharedPref.getInt("attempt", 0);
    }

    public void setIsAttendanceMarked(boolean att_marked) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putBoolean("att_marked", att_marked);
        editor.apply();
    }

    public boolean getIsAttendanceMarked() {
        return mySharedPref.getBoolean("att_marked", false);
    }

    public void setTermFlag(boolean termFlag) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putBoolean("termFlag", termFlag);
        editor.apply();
    }

    public String getLoginId() {
        String loginId = mySharedPref.getString("loginID", "");
        return loginId;
    }

    public boolean getTermFlag(){
        return mySharedPref.getBoolean("termFlag", false);
    }

    public void setUserCode(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("usercode", id);
        editor.apply();
    }

    public String getUserCode() {
        String id = mySharedPref.getString("usercode", "");
        return id;
    }

    public void setContactNo(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("contactNo", id);
        editor.apply();
    }

    public String getContactNo() {
        String id = mySharedPref.getString("contactNo", "");
        return id;
    }

    public void setAppToken(String token) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("token", token);
        editor.apply();
    }

    public String getAppToken() {
        String token = mySharedPref.getString("token", "");
        return token;
    }

    public void setBranch(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("branch", id);
        editor.apply();
    }

    public String getBranch() {
        String id = mySharedPref.getString("branch", "");
        return id;
    }

    public void removeType() {
        mySharedPref.edit().remove("type").commit();

    }

    public void setCity(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("city", id);
        editor.apply();
    }

    public String getCity() {
        String id = mySharedPref.getString("city", "");
        return id;
    }

    public void setReadNotice(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("read", id);
        editor.apply();
    }

    public String getReadNotice() {
        return mySharedPref.getString("read", "");
    }

    public void removeInAttendancedetails() {
        mySharedPref.edit().remove("in_latitude").commit();
        mySharedPref.edit().remove("in_longitude").commit();
        mySharedPref.edit().remove("status_in").commit();
        mySharedPref.edit().remove("in_dateTime").commit();
        mySharedPref.edit().remove("address_in").commit();
        mySharedPref.edit().remove("in_insert_date").commit();

    }


    public void removeOutAttendancedetails() {
        mySharedPref.edit().remove("out_latitude").commit();
        mySharedPref.edit().remove("out_longitude").commit();
        mySharedPref.edit().remove("status_out").commit();
        mySharedPref.edit().remove("out_dateTime").commit();
        mySharedPref.edit().remove("address_out").commit();
        mySharedPref.edit().remove("out_insert_date").commit();

    }

    public void setInLatitude(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("in_latitude", id);
        editor.apply();
    }

    public String getInLatitude() {
        return mySharedPref.getString("in_latitude", "");
    }

    public void setInLongitude(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("in_longitude", id);
        editor.apply();
    }

    public String getInLongitude() {
        return mySharedPref.getString("in_longitude", "");
    }

    public void setStatusIn(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("status_in", id);
        editor.apply();
    }

    public String getStatusIn() {
        return mySharedPref.getString("status_in", "");
    }

    public void setInDateTime(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("in_dateTime", id);
        editor.apply();
    }

    public String getInDateTime() {
        return mySharedPref.getString("in_dateTime", "");
    }

    public void setAddressIn(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("address_in", id);
        editor.apply();
    }

    public String getAddressIn() {
        return mySharedPref.getString("address_in", "");
    }

    public void setInInsertDate(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("in_insert_date", id);
        editor.apply();
    }

    public String getInInsertDate() {
        return mySharedPref.getString("in_insert_date", "");
    }

    public void setImageOutPath(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("image_out_path", id);
        editor.apply();
    }

    public String getImageOutPath() {
        return mySharedPref.getString("image_out_path", "");
    }

    public void setOutLatitude(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("out_latitude", id);
        editor.apply();
    }

    public String getOutLatitude() {
        return mySharedPref.getString("out_latitude", "");
    }

    public void setOutLongitude(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("out_longitude", id);
        editor.apply();
    }

    public String getOutLongitude() {
        return mySharedPref.getString("out_longitude", "");
    }

    public void setStatusOut(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("status_out", id);
        editor.apply();
    }

    public String getStatusOut() {
        return mySharedPref.getString("status_out", "");
    }

    public void setOutDateTime(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("out_dateTime", id);
        editor.apply();
    }

    public String getOutDateTime() {
        return mySharedPref.getString("out_dateTime", "");
    }

    public void setAddressOut(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("address_out", id);
        editor.apply();
    }

    public String getAddressOut() {
        return mySharedPref.getString("address_out", "");
    }

    public void setOutInsertDate(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("out_insert_date", id);
        editor.apply();
    }

    public String getOutInsertDate() {
        return mySharedPref.getString("out_insert_date", "");
    }

    public void setImageInPath(String id) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("image_in_path", id);
        editor.apply();
    }

    public String getImageInPath() {
        return mySharedPref.getString("image_in_path", "");
    }


   /* public void setBaseUrl(@Nullable String base_url) {
        SharedPreferences.Editor editor = mySharedPref.edit();
        editor.putString("base_url", base_url);
        editor.apply();
    }

    public String getBaseUrl() {
        return mySharedPref.getString("base_url", "");
    }*/
}
