package com.csplmrepair.microtek.data.model;

public class ValidateSerialImagesModel {
    private String product_img;
    private String invoice_img;
    private String serial_no;
    private String serial_img;
    private String type;

    public String getProduct_img() {
        return product_img==null?"":product_img;
    }

    public void setProduct_img(String product_img) {
        this.product_img = product_img;
    }

    public String getInvoice_img() {
        return invoice_img==null?"":invoice_img;
    }

    public void setInvoice_img(String invoice_img) {
        this.invoice_img = invoice_img;
    }

    public String getSerial_no() {
        return serial_no==null?"":serial_no;
    }

    public void setSerial_no(String serial_no) {
        this.serial_no = serial_no;
    }

    public String getSerial_img() {
        return serial_img==null?"":serial_img;
    }

    public void setSerial_img(String serial_img) {
        this.serial_img = serial_img;
    }

    public String getType() {
        return type==null?"":type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
