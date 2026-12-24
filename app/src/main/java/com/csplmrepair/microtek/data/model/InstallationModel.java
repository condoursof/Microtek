package com.csplmrepair.microtek.data.model;

import java.io.Serializable;

public class InstallationModel implements Serializable {

    private String installation_id, serial_no, installation_card_date, installation_card_time, product_name, modelname, mfd_expiry_date,
            date_intallation, eng_name, proposed_install_date, remark, dop, address1, scm, scm2,scm3,city, state, contact_no, name,cust_city, c_type,
            cust_id, pending_reason, _id, alternate_contact, pincode, installation_no, model, install_address_flag, install_address_id,
            status, status_name, product_id, warranty_status,installation_cat,allow_serial_change,frt_flag,btr_flag,rejection_reason,rejection_reason_date_time,
            sr_validate_status,sr_appr_jobwise,installation_type,job_no,sr_prd_reg_type,model_id,service_charge_ext,service_charge,customer_type,call_type,whatsapp_no,whatsapp_no_flag, fg_product_code;


    private String phase_type="";
    private String cust_gst="";
    private String commissioning_flag="";

    public String getFg_product_code() {
        return fg_product_code == null ? "" : fg_product_code;
    }

    public void setFg_product_code(String fg_product_code) {
        this.fg_product_code = fg_product_code;
    }



    public String getWhatsapp_no() {
        return whatsapp_no==null? "" : whatsapp_no;
    }

    public void setWhatsapp_no(String whatsapp_no) {
        this.whatsapp_no = whatsapp_no;
    }

    public String getWhatsapp_no_flag() {
        return whatsapp_no_flag==null?"":whatsapp_no_flag;
    }

    public void setWhatsapp_no_flag(String whatsapp_no_flag) {
        this.whatsapp_no_flag = whatsapp_no_flag;
    }

    public String getCommissioning_flag() {
        return commissioning_flag;
    }

    public void setCommissioning_flag(String commissioning_flag) {
        this.commissioning_flag = commissioning_flag;
    }

    public String getCust_gst() {
        return cust_gst;
    }

    public void setCust_gst(String cust_gst) {
        this.cust_gst = cust_gst;
    }

    public String getPhase_type() {
        return phase_type==null?"":phase_type;
    }

    public void setPhase_type(String phase_type) {
        this.phase_type = phase_type;
    }

    public String getCall_type() {
        return call_type==null?"":call_type;
    }

    public void setCall_type(String call_type) {
        this.call_type = call_type;
    }

    public String getJob_no() {
        return job_no;
    }

    public void setJob_no(String job_no) {
        this.job_no = job_no;
    }

    public String getInstallation_type() {
        return installation_type;
    }

    public String getCust_city() {
        return cust_city;
    }

    public void setCust_city(String cust_city) {
        this.cust_city = cust_city;
    }

    public void setInstallation_type(String installation_type) {
        this.installation_type = installation_type;
    }

    public String getSr_appr_jobwise() {
        return sr_appr_jobwise;
    }

    public void setSr_appr_jobwise(String sr_appr_jobwise) {
        this.sr_appr_jobwise = sr_appr_jobwise;
    }

    public String getSr_validate_status() {
        return sr_validate_status;
    }

    public void setSr_validate_status(String sr_validate_status) {
        this.sr_validate_status = sr_validate_status;
    }

    public String getRejection_reason() {
        return rejection_reason==null?"":rejection_reason;
    }

    public void setRejection_reason(String rejection_reason) {
        this.rejection_reason = rejection_reason;
    }

    public String getRejection_reason_date_time() {
        return rejection_reason_date_time==null?"":rejection_reason_date_time;
    }

    public void setRejection_reason_date_time(String rejection_reason_date_time) {
        this.rejection_reason_date_time = rejection_reason_date_time;
    }

    public String getBtr_flag() {
        return btr_flag;
    }

    public void setBtr_flag(String btr_flag) {
        this.btr_flag = btr_flag;
    }

    public String getFrt_flag() {
        return frt_flag==null?"":frt_flag;
    }

    public void setFrt_flag(String frt_flag) {
        this.frt_flag = frt_flag;
    }

    public String getAllow_serial_change() {
        return allow_serial_change==null?"":allow_serial_change;
    }

    public void setAllow_serial_change(String allow_serial_change) {
        this.allow_serial_change = allow_serial_change;
    }

    public String getStatus_name() {
        return status_name;
    }

    public void setStatus_name(String status_name) {
        this.status_name = status_name;
    }

    public String getProduct_id() {
        return product_id;
    }

    public void setProduct_id(String product_id) {
        this.product_id = product_id;
    }

    public String getWarrantyStatus() {
        return warranty_status;
    }

    public void setWarrantyStatus(String warranty_status) {
        this.warranty_status = warranty_status;
    }

    public String getPending_reason() {
        return pending_reason;
    }

    public void setPending_reason(String pending_reason) {
        this.pending_reason = pending_reason;
    }

    public String get_id() {
        return _id;
    }

    public void set_id(String _id) {
        this._id = _id;
    }

    public String getAlternate_contact() {
        return alternate_contact;
    }

    public void setAlternate_contact(String alternate_contact) {
        this.alternate_contact = alternate_contact;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getInstallation_no() {
        return installation_no;
    }

    public void setInstallation_no(String installation_no) {
        this.installation_no = installation_no;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getInstall_address_flag() {
        return install_address_flag;
    }

    public void setInstall_address_flag(String install_address_flag) {
        this.install_address_flag = install_address_flag;
    }

    public String getInstall_address_id() {
        return install_address_id;
    }

    public void setInstall_address_id(String install_address_id) {
        this.install_address_id = install_address_id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getInstallation_id() {
        return installation_id;
    }

    public void setInstallation_id(String installation_id) {
        this.installation_id = installation_id;
    }

    public String getSerial_no() {
        return serial_no==null?"":serial_no;
    }

    public void setSerial_no(String serial_no) {
        this.serial_no = serial_no;
    }

    public String getInstallation_card_date() {
        return installation_card_date;
    }

    public void setInstallation_card_date(String installation_card_date) {
        this.installation_card_date = installation_card_date;
    }

    public String getInstallation_card_time() {
        return installation_card_time;
    }

    public void setInstallation_card_time(String installation_card_time) {
        this.installation_card_time = installation_card_time;
    }

    public String getProduct_name() {
        return product_name;
    }

    public void setProduct_name(String product_name) {
        this.product_name = product_name;
    }

    public String getModelname() {
        return modelname;
    }

    public void setModelname(String modelname) {
        this.modelname = modelname;
    }

    public String getMfd_expiry_date() {
        return mfd_expiry_date;
    }

    public void setMfd_expiry_date(String mfd_expiry_date) {
        this.mfd_expiry_date = mfd_expiry_date;
    }

    public String getDate_intallation() {
        return date_intallation;
    }

    public void setDate_intallation(String date_intallation) {
        this.date_intallation = date_intallation;
    }

    public String getEng_name() {
        return eng_name;
    }

    public void setEng_name(String eng_name) {
        this.eng_name = eng_name;
    }

    public String getProposed_install_date() {
        return proposed_install_date;
    }

    public void setProposed_install_date(String proposed_install_date) {
        this.proposed_install_date = proposed_install_date;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getDop() {
        return dop;
    }

    public void setDop(String dop) {
        this.dop = dop;
    }

    public String getAddress1() {
        return address1;
    }

    public void setAddress1(String address1) {
        this.address1 = address1;
    }

    public String getScm() {
        return scm;
    }

    public void setScm(String scm) {
        this.scm = scm;
    }

    public String getScm2() {
        return scm2;
    }

    public void setScm2(String scm2) {
        this.scm2 = scm2;
    }

    public String getScm3() {
        return scm3;
    }

    public void setScm3(String scm3) {
        this.scm3 = scm3;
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

    public String getContact_no() {
        return contact_no;
    }

    public void setContact_no(String contact_no) {
        this.contact_no = contact_no;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCust_id() {
        return cust_id;
    }

    public void setCust_id(String cust_id) {
        this.cust_id = cust_id;
    }

    public String getC_type(){return c_type;}

    public void setC_type(String c_type){ this.c_type = c_type;}

    public String getWarranty_status() {
        return warranty_status;
    }

    public void setWarranty_status(String warranty_status){
        this.warranty_status = warranty_status;
    }

    public String getInstallation_cat() {
        return installation_cat==null?"":installation_cat;
    }

    public void setInstallation_cat(String installation_cat) {
        this.installation_cat = installation_cat;
    }

    public String getSr_prd_reg_type() {
        return sr_prd_reg_type==null?"":sr_prd_reg_type;
    }

    public void setSr_prd_reg_type(String sr_prd_reg_type) {
        this.sr_prd_reg_type = sr_prd_reg_type;
    }

    public String getModel_id() {
        return model_id;
    }

    public void setModel_id(String model_id) {
        this.model_id = model_id;
    }

    public String getService_charge_ext() {
        return service_charge_ext;
    }

    public void setService_charge_ext(String service_charge_ext) {
        this.service_charge_ext = service_charge_ext;
    }

    public String getService_charge() {
        return service_charge==null?"":service_charge;
    }

    public void setService_charge(String service_charge) {
        this.service_charge = service_charge;
    }

    public String getCustomer_type() {
        return customer_type==null?"":customer_type;
    }

    public void setCustomer_type(String customer_type) {
        this.customer_type = customer_type;
    }
}
