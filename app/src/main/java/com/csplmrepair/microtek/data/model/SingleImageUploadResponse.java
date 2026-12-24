package com.csplmrepair.microtek.data.model;

import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

public class SingleImageUploadResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("success")
    private String success;

    @SerializedName("message")
    private String message;

    @SerializedName("msg")
    private String msg;

    @SerializedName("msgg")
    private String msgg;

    @SerializedName("img_path")
    private String imgPath;

    @SerializedName("image_path")
    private String imagePath;

    @SerializedName("path")
    private String path;

    @SerializedName("img_url")
    private String imgUrl;

    @SerializedName("file_path")
    private String filePath;

    @SerializedName("file_name")
    private String fileName;

    @SerializedName("filename")
    private String filename;

    @SerializedName("name")
    private String name;

    @SerializedName("file")
    private String file;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        if (!TextUtils.isEmpty(message)) return message;
        if (!TextUtils.isEmpty(msg)) return msg;
        if (!TextUtils.isEmpty(msgg)) return msgg;
        return "";
    }

    public String getImgPath() {
        if (!TextUtils.isEmpty(imgPath)) return imgPath;
        if (!TextUtils.isEmpty(imagePath)) return imagePath;
        if (!TextUtils.isEmpty(path)) return path;
        if (!TextUtils.isEmpty(imgUrl)) return imgUrl;
        if (!TextUtils.isEmpty(filePath)) return filePath;
        return "";
    }

    public void setImgPath(String imgPath) {
        this.imgPath = imgPath;
    }

    public String getFileName() {
        if (!TextUtils.isEmpty(fileName)) return fileName;
        if (!TextUtils.isEmpty(filename)) return filename;
        if (!TextUtils.isEmpty(name)) return name;
        if (!TextUtils.isEmpty(file)) return file;
        
        String resolvedPath = getImgPath();
        if (!TextUtils.isEmpty(resolvedPath)) {
            int lastIndex = resolvedPath.lastIndexOf("/");
            if (lastIndex >= 0 && lastIndex < resolvedPath.length() - 1) {
                return resolvedPath.substring(lastIndex + 1);
            }
            return resolvedPath;
        }
        return "";
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public boolean isSuccess() {
        if ("1".equalsIgnoreCase(status) || "true".equalsIgnoreCase(status) || "success".equalsIgnoreCase(status)) {
            return true;
        }
        if ("1".equalsIgnoreCase(success) || "true".equalsIgnoreCase(success) || "success".equalsIgnoreCase(success)) {
            return true;
        }
        return !TextUtils.isEmpty(getImgPath());
    }

    @NonNull
    @Override
    public String toString() {
        return "SingleImageUploadResponse{" +
                "status='" + status + '\'' +
                ", success='" + success + '\'' +
                ", message='" + message + '\'' +
                ", msg='" + msg + '\'' +
                ", msgg='" + msgg + '\'' +
                ", imgPath='" + imgPath + '\'' +
                ", imagePath='" + imagePath + '\'' +
                ", path='" + path + '\'' +
                ", imgUrl='" + imgUrl + '\'' +
                ", filePath='" + filePath + '\'' +
                ", fileName='" + fileName + '\'' +
                ", filename='" + filename + '\'' +
                ", name='" + name + '\'' +
                ", file='" + file + '\'' +
                ", message='" + getMessage() + '\'' +
                ", imgPath='" + getImgPath() + '\'' +
                ", fileName='" + getFileName() + '\'' +
                "}";
    }
}
