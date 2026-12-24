package com.csplmrepair.microtek.data.model;

import java.io.Serializable;

public class JobModel implements Serializable {
    String cust_id, job_no, open_date, serial_no, amc_expiry_date, amcid, problem_detail, warranty_status, model, manufactured_expiry_date,
            product_id, status, dop, scm, pcb_changed_flag, old_pcb_number, new_pcb_number, payment_receive_flag, revisit_status, revisit_date,
            revisit_remark, serial_no_image, latitude, longitude, server_time, location_address, complaint_remark, modelid, status_name;

    String name, contact_no, alternate_contact, residence_number, address1, product, city, state, pincode;
    String close_date, location_code;
    String currentDate, punch_time, unhapppy_code, repeatcount;

    public String getRepeatcount() {
        return repeatcount;
    }

    public void setRepeatcount(String repeatcount) {
        this.repeatcount = repeatcount;
    }

    public String getUnhapppy_code() {
        return unhapppy_code;
    }

    public void setUnhapppy_code(String unhapppy_code) {
        this.unhapppy_code = unhapppy_code;
    }

    public String getPunch_time() {
        return punch_time;
    }

    public void setPunch_time(String punch_time) {
        this.punch_time = punch_time;
    }

    public String getCurrentDate() {
        return currentDate;
    }

    public void setCurrentDate(String currentDate) {
        this.currentDate = currentDate;
    }

    public String getClose_date() {
        return close_date;
    }

    public void setClose_date(String close_date) {
        this.close_date = close_date;
    }

    public String getStatus_name() {
        return status_name;
    }

    public void setStatus_name(String status_name) {
        this.status_name = status_name;
    }

    public String getCust_id() {
        return cust_id;
    }

    public void setCust_id(String cust_id) {
        this.cust_id = cust_id;
    }

    public String getJob_no() {
        return job_no;
    }

    public void setJob_no(String job_no) {
        this.job_no = job_no;
    }

    public String getOpen_date() {
        return open_date;
    }

    public void setOpen_date(String open_date) {
        this.open_date = open_date;
    }

    public String getSerial_no() {
        return serial_no;
    }

    public void setSerial_no(String serial_no) {
        this.serial_no = serial_no;
    }

    public String getAmc_expiry_date() {
        return amc_expiry_date;
    }

    public void setAmc_expiry_date(String amc_expiry_date) {
        this.amc_expiry_date = amc_expiry_date;
    }

    public String getAmcid() {
        return amcid;
    }

    public void setAmcid(String amcid) {
        this.amcid = amcid;
    }

    public String getProblem_detail() {
        return problem_detail;
    }

    public void setProblem_detail(String problem_detail) {
        this.problem_detail = problem_detail;
    }

    public String getWarranty_status() {
        return warranty_status;
    }

    public void setWarranty_status(String warranty_status) {
        this.warranty_status = warranty_status;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getManufactured_expiry_date() {
        return manufactured_expiry_date;
    }

    public void setManufactured_expiry_date(String manufactured_expiry_date) {
        this.manufactured_expiry_date = manufactured_expiry_date;
    }

    public String getProduct_id() {
        return product_id;
    }

    public void setProduct_id(String product_id) {
        this.product_id = product_id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDop() {
        return dop;
    }

    public void setDop(String dop) {
        this.dop = dop;
    }

    public String getScm() {
        return scm;
    }

    public void setScm(String scm) {
        this.scm = scm;
    }

    public String getPcb_changed_flag() {
        return pcb_changed_flag;
    }

    public void setPcb_changed_flag(String pcb_changed_flag) {
        this.pcb_changed_flag = pcb_changed_flag;
    }

    public String getOld_pcb_number() {
        return old_pcb_number;
    }

    public void setOld_pcb_number(String old_pcb_number) {
        this.old_pcb_number = old_pcb_number;
    }

    public String getNew_pcb_number() {
        return new_pcb_number;
    }

    public void setNew_pcb_number(String new_pcb_number) {
        this.new_pcb_number = new_pcb_number;
    }

    public String getPayment_receive_flag() {
        return payment_receive_flag;
    }

    public void setPayment_receive_flag(String payment_receive_flag) {
        this.payment_receive_flag = payment_receive_flag;
    }

    public String getRevisit_status() {
        return revisit_status;
    }

    public void setRevisit_status(String revisit_status) {
        this.revisit_status = revisit_status;
    }

    public String getRevisit_date() {
        return revisit_date;
    }

    public void setRevisit_date(String revisit_date) {
        this.revisit_date = revisit_date;
    }

    public String getRevisit_remark() {
        return revisit_remark;
    }

    public void setRevisit_remark(String revisit_remark) {
        this.revisit_remark = revisit_remark;
    }

    public String getSerial_no_image() {
        return serial_no_image;
    }

    public void setSerial_no_image(String serial_no_image) {
        this.serial_no_image = serial_no_image;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getServer_time() {
        return server_time;
    }

    public void setServer_time(String server_time) {
        this.server_time = server_time;
    }

    public String getLocation_address() {
        return location_address;
    }

    public void setLocation_address(String location_address) {
        this.location_address = location_address;
    }

    public String getComplaint_remark() {
        return complaint_remark;
    }

    public void setComplaint_remark(String complaint_remark) {
        this.complaint_remark = complaint_remark;
    }

    public String getModelid() {
        return modelid;
    }

    public void setModelid(String modelid) {
        this.modelid = modelid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContact_no() {
        return contact_no;
    }

    public void setContact_no(String contact_no) {
        this.contact_no = contact_no;
    }

    public String getAlternate_contact() {
        return alternate_contact;
    }

    public void setAlternate_contact(String alternate_contact) {
        this.alternate_contact = alternate_contact;
    }

    public String getResidence_number() {
        return residence_number;
    }

    public void setResidence_number(String residence_number) {
        this.residence_number = residence_number;
    }

    public String getAddress1() {
        return address1;
    }

    public void setAddress1(String address1) {
        this.address1 = address1;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getLocation_code() {
        return location_code;
    }

    public void setLocation_code(String location_code) {
        this.location_code = location_code;
    }
    @Override
    public String toString() {
        return job_no;
    }
}
