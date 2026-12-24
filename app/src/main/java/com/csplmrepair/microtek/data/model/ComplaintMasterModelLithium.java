package com.csplmrepair.microtek.data.model;

import org.json.JSONArray;

import java.io.Serializable;
import java.util.List;

public class ComplaintMasterModelLithium implements Serializable {
    String cust_id;
    String job_no;
    String open_date;
    String serial_no;
    String cust_city;
    String amc_expiry_date;
    String amcid;
    String app_special_action;
    String product_name;
    String problem_detail;
    String warranty_status;
    String cancel_rejection_reason_flag;
    String frt_flag ;
    String final_date_source ;
    String model;
    String card_charges,job_cash_handle_charg, job_mode_of_payment;

    String manufactured_expiry_date;
    String product_id;
    String status;
    String dop;
    String scm;
    String scm2;
    String scm3;
    String sr_appr_jobwise;
    boolean allow_serial_change;
    String product_used_in;
    String non_recommended;
    String charger_installed;
    String charger_removed;
    String pending_reason;
    String service_charge;
    String service_charge_ext;
    String pcb_changed_flag;
    String old_pcb_number;
    String new_pcb_number;
    String payment_receive_flag;
    String primary_sale_date;
    String revisit_status;
    String revisit_date;
    String btr_flag;
    String initial_btr;
    String initial_btr_met_status;
    String test_met;
    String final_btr;
    String c_type;

    String quot_flag;

    String quot_no;
    String appr_discount_per;
    String partner_name;
    String partner_contact;
    String partner_location;
    String rejection_reason;
    String cust_gst;
    String amc_flag;
    String repair_status;

    String sr_prd_reg_type;
    private String prod_mobile_validate,prod_cust_mobile,sr_appr_by;
    String rejection_reason_date_time;
    String inv_img_path ,sr_appr_reject,prd_img_path;
    private String cust_state;


    String revisit_remark;
    String esti_data_flag;
    String serial_no_image;
    String latitude;
    String longitude;
    String server_time;
    String location_address;
    String complaint_remark;
    String modelid;
    String status_name;
    String gst_no;
    String customer_faulty;
    String amc_start_date;
    String amc_end_date;
    String load_in_wtt="";
    String receving_cus_faulty;
    String name, contact_no, alternate_contact, residence_number, address1, product, city, state, pincode, call_type,sr_img_path="";
    String close_date, location_code,ho_appr_status;
    String currentDate, punch_time, unhapppy_code, repeatcount, serial_validate,sr_validate_status;
    String sr_img_flag, prd_img_flag, inv_img_flag,charger_install_date,charger_install_time;
    String top_lid,terminal,water_level,containter;
    String partner_met_name,comp_attend_detail,comp_attend;
    String pro_upd_flag;
    String void_reason;
    String warr_void;
    /////////// New
    private String sold_unsold;
    private String whatsapp_no;
    private String whatsapp_no_flag;
    private String warranty_end_date;
    private String physical_condition;
    private String job_problem_observe ;
    private String temp ;
    private String use_alt_no ;
    private String partner_id,partner_type;
    private boolean wrt_card_img_flag,inv_job_img_flag,charg_img_flag,ocv_img_flag;
    private String wrt_card_img_path,inv_job_img_path,charg_img_path,ocv_img_path;

    private String estimate_id;
    private String discount_offerid;
    private String discount_per;
    private String customer_type="";
    private String esti_status="";
    private String retailer_sap_id="";
    private String actual_retailer_sap_id="";
    private String retailer_sap_name="";
    private String amc_orignal_amt="";
    private String amc_amount="";
    private String allow_serial_start_with_z="";
    private String phase_type="";
    private boolean hdfc_order_pay_flag;
    private String allow_customer_edit_pr;
    private boolean isDetailsUpdated;
    private String transaction_no1;
    private String mode_of_payment;
    private boolean isPaymentCharged;

    private String lithium_type,motor_make,motor_capacity,controller_make,controller_capacity,charger_make,charger_capacity,oem_name,oem_code;
    private String service_hub_name,service_hub_code,service_hub_city,cabinet,bezel,terminals,on_off_switch,display,mcb,connectors,commu_frc_cable;
    private String product_serial_no,internal_condition,cell_condition,condition_bms,led_indication,soc_status,warning,input_voltage,output_voltage,cell_welding,temp_sensor,voltage_sensor;

    private String scan_flag;

    public String getScan_flag() {
        return scan_flag==null?"":scan_flag;
    }

    public void setScan_flag(String scan_flag) {
        this.scan_flag = scan_flag;
    }
    public String getCard_charges() {
        return card_charges;
    }

    public void setCard_charges(String card_charges) {
        this.card_charges = card_charges;
    }

    public String getJob_cash_handle_charg() {
        return job_cash_handle_charg;
    }

    public void setJob_cash_handle_charg(String job_cash_handle_charg) {
        this.job_cash_handle_charg = job_cash_handle_charg;
    }

    public String getJob_mode_of_payment() {
        return job_mode_of_payment;
    }

    public void setJob_mode_of_payment(String job_mode_of_payment) {
        this.job_mode_of_payment = job_mode_of_payment;
    }

    public boolean isPaymentCharged() {
        return isPaymentCharged;
    }

    public void setPaymentCharged(boolean paymentCharged) {
        isPaymentCharged = paymentCharged;
    }

    public String getCust_state() {
        return cust_state;
    }

    public void setCust_state(String cust_state) {
        this.cust_state = cust_state;
    }

    public String getwarr_void() {
        return warr_void==null?"":warr_void;
    }
    public void setwarr_void(String warr_void) {
        this.warr_void = warr_void;
    }

    public String getlithium_type() {
        return lithium_type==null?"":lithium_type;
    }
    public void setlithium_type(String lithium_type) {
        this.lithium_type = lithium_type;
    }

    public String getMotor_make() {
        return motor_make != null ? motor_make : "";
    }

    public void setMotor_make(String motor_make) {
        this.motor_make = motor_make != null ? motor_make : "";
    }

    public String getMotor_capacity() {
        return motor_capacity != null ? motor_capacity : "";
    }

    public void setMotor_capacity(String motor_capacity) {
        this.motor_capacity = motor_capacity != null ? motor_capacity : "";
    }

    public String getController_make() {
        return controller_make != null ? controller_make : "";
    }

    public void setController_make(String controller_make) {
        this.controller_make = controller_make != null ? controller_make : "";
    }

    public String getController_capacity() {
        return controller_capacity != null ? controller_capacity : "";
    }

    public void setController_capacity(String controller_capacity) {
        this.controller_capacity = controller_capacity != null ? controller_capacity : "";
    }

    public String getCharger_make() {
        return charger_make != null ? charger_make : "";
    }

    public void setCharger_make(String charger_make) {
        this.charger_make = charger_make != null ? charger_make : "";
    }

    public String getCharger_capacity() {
        return charger_capacity != null ? charger_capacity : "";
    }

    public void setCharger_capacity(String charger_capacity) {
        this.charger_capacity = charger_capacity != null ? charger_capacity : "";
    }

    public String getOem_name() {
        return oem_name != null ? oem_name : "";
    }

    public void setOem_name(String oem_name) {
        this.oem_name = oem_name != null ? oem_name : "";
    }

    public String getOem_code() {
        return oem_code != null ? oem_code : "";
    }

    public void setOem_code(String oem_code) {
        this.oem_code = oem_code != null ? oem_code : "";
    }

    public String getService_hub_name() {
        return service_hub_name != null ? service_hub_name : "";
    }

    public void setService_hub_name(String service_hub_name) {
        this.service_hub_name = service_hub_name != null ? service_hub_name : "";
    }

    public String getService_hub_code() {
        return service_hub_code != null ? service_hub_code : "";
    }

    public void setService_hub_code(String service_hub_code) {
        this.service_hub_code = service_hub_code != null ? service_hub_code : "";
    }

    public String getService_hub_city() {
        return service_hub_city != null ? service_hub_city : "";
    }

    public void setService_hub_city(String service_hub_city) {
        this.service_hub_city = service_hub_city != null ? service_hub_city : "";
    }

    public String getCabinet() {
        return cabinet != null ? cabinet : "";
    }

    public void setCabinet(String cabinet) {
        this.cabinet = cabinet != null ? cabinet : "";
    }

    public String getBezel() {
        return bezel != null ? bezel : "";
    }

    public void setBezel(String bezel) {
        this.bezel = bezel != null ? bezel : "";
    }

    public String getTerminals() {
        return terminals != null ? terminals : "";
    }

    public void setTerminals(String terminals) {
        this.terminals = terminals != null ? terminals : "";
    }

    public String getOn_off_switch() {
        return on_off_switch != null ? on_off_switch : "";
    }

    public void setOn_off_switch(String on_off_switch) {
        this.on_off_switch = on_off_switch != null ? on_off_switch : "";
    }

    public String getDisplay() {
        return display != null ? display : "";
    }

    public void setDisplay(String display) {
        this.display = display != null ? display : "";
    }

    public String getMcb() {
        return mcb != null ? mcb : "";
    }

    public void setMcb(String mcb) {
        this.mcb = mcb != null ? mcb : "";
    }

    public String getConnectors() {
        return connectors != null ? connectors : "";
    }

    public void setConnectors(String connectors) {
        this.connectors = connectors != null ? connectors : "";
    }

    public String getCommu_frc_cable() {
        return commu_frc_cable != null ? commu_frc_cable : "";
    }

    public void setCommu_frc_cable(String commu_frc_cable) {
        this.commu_frc_cable = commu_frc_cable != null ? commu_frc_cable : "";
    }

    public String getProduct_serial_no() {
        return product_serial_no != null ? product_serial_no : "";
    }

    public void setProduct_serial_no(String product_serial_no) {
        this.product_serial_no = product_serial_no != null ? product_serial_no : "";
    }

    public String getInternal_condition() {
        return internal_condition != null ? internal_condition : "";
    }

    public void setInternal_condition(String internal_condition) {
        this.internal_condition = internal_condition != null ? internal_condition : "";
    }

    public String getCell_condition() {
        return cell_condition != null ? cell_condition : "";
    }

    public void setCell_condition(String cell_condition) {
        this.cell_condition = cell_condition != null ? cell_condition : "";
    }

    public String getCondition_bms() {
        return condition_bms != null ? condition_bms : "";
    }

    public void setCondition_bms(String condition_bms) {
        this.condition_bms = condition_bms != null ? condition_bms : "";
    }

    public String getLed_indication() {
        return led_indication != null ? led_indication : "";
    }

    public void setLed_indication(String led_indication) {
        this.led_indication = led_indication != null ? led_indication : "";
    }

    public String getSoc_status() {
        return soc_status != null ? soc_status : "";
    }

    public void setSoc_status(String soc_status) {
        this.soc_status = soc_status != null ? soc_status : "";
    }

    public String getWarning() {
        return warning != null ? warning : "";
    }

    public void setWarning(String warning) {
        this.warning = warning != null ? warning : "";
    }

    public String getInput_voltage() {
        return input_voltage != null ? input_voltage : "";
    }

    public void setInput_voltage(String input_voltage) {
        this.input_voltage = input_voltage != null ? input_voltage : "";
    }

    public String getOutput_voltage() {
        return output_voltage != null ? output_voltage : "";
    }

    public void setOutput_voltage(String output_voltage) {
        this.output_voltage = output_voltage != null ? output_voltage : "";
    }

    public String getCell_welding() {
        return cell_welding != null ? cell_welding : "";
    }

    public void setCell_welding(String cell_welding) {
        this.cell_welding = cell_welding != null ? cell_welding : "";
    }

    public String getTemp_sensor() {
        return temp_sensor != null ? temp_sensor : "";
    }

    public void setTemp_sensor(String temp_sensor) {
        this.temp_sensor = temp_sensor != null ? temp_sensor : "";
    }

    public String getVoltage_sensor() {
        return voltage_sensor != null ? voltage_sensor : "";
    }

    public void setVoltage_sensor(String voltage_sensor) {
        this.voltage_sensor = voltage_sensor != null ? voltage_sensor : "";
    }

    public String gettransaction_no1() {
        return transaction_no1==null?"":transaction_no1;
    }
    public void settransaction_no1(String transaction_no1) {
        this.transaction_no1 = transaction_no1;
    }

    public String getmode_of_payment() {
        return mode_of_payment==null?"":mode_of_payment;
    }
    public void setmode_of_payment(String mode_of_payment) {
        this.mode_of_payment = mode_of_payment;
    }

    public String getvoid_reason() {
        return void_reason==null?"":void_reason;
    }
    public void setvoid_reason(String void_reason) {
        this.void_reason = void_reason;
    }

    public String getWhatsapp_no() {
        return whatsapp_no;
    }

    public void setWhatsapp_no(String whatsapp_no) {
        this.whatsapp_no = whatsapp_no;
    }

    public String getWhatsapp_no_flag() {
        return whatsapp_no_flag;
    }

    public void setWhatsapp_no_flag(String whatsapp_no_flag) {
        this.whatsapp_no_flag = whatsapp_no_flag;
    }

    public boolean isDetailsUpdated() {
        return isDetailsUpdated;
    }

    public void setDetailsUpdated(boolean detailsUpdated) {
        isDetailsUpdated = detailsUpdated;
    }

    public String isAllow_customer_edit_pr() {
        return allow_customer_edit_pr;
    }

    public void setAllow_customer_edit_pr(String allow_customer_edit_pr) {
        this.allow_customer_edit_pr = allow_customer_edit_pr;
    }

    public String getPrimarySaleDate() {
        return primary_sale_date;
    }

    public void setPrimarySaleDate(String primary_sale_date) {
        this.primary_sale_date = primary_sale_date;
    }

    public String getWarranty_end_date() {
        return warranty_end_date;
    }

    public void setWarranty_end_date(String warranty_end_date) {
        this.warranty_end_date = warranty_end_date;
    }

    public boolean getHDFCPaymentFlag() {
        return hdfc_order_pay_flag;
    }

    public void setHDFCPaymentFlag(boolean hdfc_order_pay_flag) {
        this.hdfc_order_pay_flag = hdfc_order_pay_flag;
    }

    public String getPhase_type() {
        return phase_type==null?"":phase_type;
    }

    public void setPhase_type(String phase_type) {
        this.phase_type = phase_type;
    }

    public String getAllow_serial_start_with_z() {
        return allow_serial_start_with_z;
    }

    public void setAllow_serial_start_with_z(String allow_serial_start_with_z) {
        this.allow_serial_start_with_z = allow_serial_start_with_z;
    }

    private JSONArray trioSerialDetails;

    public String getSr_appr_by() {
        return sr_appr_by;
    }

    public void setSr_appr_by(String sr_appr_by) {
        this.sr_appr_by = sr_appr_by;
    }

    public String getProd_cust_mobile() {
        return prod_cust_mobile;
    }

    public void setProd_cust_mobile(String prod_cust_mobile) {
        this.prod_cust_mobile = prod_cust_mobile;
    }

    public String getProd_mobile_validate() {
        return prod_mobile_validate;
    }

    public void setProd_mobile_validate(String prod_mobile_validate) {
        this.prod_mobile_validate = prod_mobile_validate;
    }

    private List<ComplaintMasterModelLithium.SerialDetails> trioserialdetails;

    public List<SerialDetails> getTrioserialdetails() {
        return trioserialdetails;
    }

    public void setTrioserialdetails(List<SerialDetails> trioserialdetails) {
        this.trioserialdetails = trioserialdetails;
    }

    public String getRetailer_sap_name() {
        if(retailer_sap_name==null) return "";
        if(retailer_sap_name.isEmpty()) return "";
        return retailer_sap_id+"("+retailer_sap_name+")";
    }

    public void setRetailer_sap_name(String retailer_sap_name) {
        this.retailer_sap_name = retailer_sap_name;
    }

    public String getRetailer_sap_id() {
        return retailer_sap_id;
    }

    public void setRetailer_sap_id(String retailer_sap_id) {
        this.retailer_sap_id = retailer_sap_id;
    }

    public String getActual_retailer_sap_id() {
        return actual_retailer_sap_id;
    }

    public void setActual_retailer_sap_id(String actual_retailer_sap_id) {
        this.actual_retailer_sap_id = actual_retailer_sap_id;
    }

    public String getEsti_status() {
        return esti_status;
    }

    public void setEsti_status(String esti_status) {
        this.esti_status = esti_status;
    }

    public String getCustomer_type() {
        return customer_type==null?"":customer_type;
    }

    public void setCustomer_type(String customer_type) {
        this.customer_type = customer_type;
    }

    public String getEsti_data_flag() {
        return esti_data_flag==null?"FALSE":esti_data_flag;
    }

    public void setEsti_data_flag(String esti_data_flag) {
        this.esti_data_flag = esti_data_flag;
    }

    public String getAppr_discount_per() {
        return appr_discount_per==null?"":appr_discount_per;
    }

    public void setAppr_discount_per(String appr_discount_per) {
        this.appr_discount_per = appr_discount_per;
    }

    public String getEstimate_id() {
        return estimate_id==null?"":estimate_id;
    }

    public void setEstimate_id(String estimate_id) {
        this.estimate_id = estimate_id;
    }

    public String getDiscount_offerid() {
        return discount_offerid==null?"":discount_offerid;
    }

    public void setDiscount_offerid(String discount_offerid) {
        this.discount_offerid = discount_offerid;
    }

    public String getDiscount_per() {
        return discount_per==null?"":discount_per;
    }

    public void setDiscount_per(String discount_per) {
        this.discount_per = discount_per;
    }

    public String getRepair_status() {
        return repair_status;
    }

    public void setRepair_status(String repair_status) {
        this.repair_status = repair_status;
    }

    public String getFinal_date_source() {
        return final_date_source==null?"":final_date_source;
    }

    public void setFinal_date_source(String final_date_source) {
        this.final_date_source = final_date_source;
    }


    public String getServiceCharge() {
        return service_charge==null?"":service_charge;
    }

    public void setServiceCharge(String service_charge) {
        this.service_charge = service_charge;
    }

    public String getService_charge_ext() {
        return service_charge_ext==null?"":service_charge_ext;
    }

    public void setService_charge_ext(String service_charge_ext) {
        this.service_charge_ext = service_charge_ext;
    }

    public String getHo_appr_status() {
        return ho_appr_status;
    }

    public void setHo_appr_status(String ho_appr_status) {
        this.ho_appr_status = ho_appr_status;
    }

    public boolean isWrt_card_img_flag() {
        return wrt_card_img_flag;
    }

    public void setWrt_card_img_flag(boolean wrt_card_img_flag) {
        this.wrt_card_img_flag = wrt_card_img_flag;
    }

    public boolean isInv_job_img_flag() {
        return inv_job_img_flag;
    }

    public void setInv_job_img_flag(boolean inv_job_img_flag) {
        this.inv_job_img_flag = inv_job_img_flag;
    }

    public boolean isCharg_img_flag() {
        return charg_img_flag;
    }

    public void setCharg_img_flag(boolean charg_img_flag) {
        this.charg_img_flag = charg_img_flag;
    }

    public boolean isOcv_img_flag() {
        return ocv_img_flag;
    }

    public void setOcv_img_flag(boolean ocv_img_flag) {
        this.ocv_img_flag = ocv_img_flag;
    }

    public String getWrt_card_img_path() {
        return wrt_card_img_path==null?"":wrt_card_img_path;
    }

    public void setWrt_card_img_path(String wrt_card_img_path) {
        this.wrt_card_img_path = wrt_card_img_path;
    }

    public String getInv_job_img_path() {
        return inv_job_img_path==null?"":inv_job_img_path;
    }

    public void setInv_job_img_path(String inv_job_img_path) {
        this.inv_job_img_path = inv_job_img_path;
    }

    public String getCharg_img_path() {
        return charg_img_path==null?"":charg_img_path;
    }

    public void setCharg_img_path(String charg_img_path) {
        this.charg_img_path = charg_img_path;
    }

    public String getOcv_img_path() {
        return ocv_img_path==null?"":ocv_img_path;
    }

    public void setOcv_img_path(String ocv_img_path) {
        this.ocv_img_path = ocv_img_path;
    }

    public String getJob_problem_observe() {
        return job_problem_observe==null?"":job_problem_observe;
    }

    public void setJob_problem_observe(String job_problem_observe) {
        this.job_problem_observe = job_problem_observe;
    }

    public String getQuot_flag() {
        return quot_flag==null?"":quot_flag;
    }

    public void setQuot_flag(String quot_flag) {
        this.quot_flag = quot_flag;
    }

    public String getQuot_no() {
        return quot_no==null?"":quot_no;
    }

    public void setQuot_no(String quot_no) {
        this.quot_no = quot_no;
    }

    public String getTemp() {
        return temp==null?"":temp;
    }

    public void setTemp(String temp) {
        this.temp = temp;
    }

    public String getPartner_id() {
        return partner_id==null?"":partner_id;
    }

    public void setPartner_id(String partner_id) {
        this.partner_id = partner_id;
    }

    public String getPartner_type() {
        return partner_type==null?"":partner_type;
    }

    public void setPartner_type(String partner_type) {
        this.partner_type = partner_type;
    }

    public String getBtr_flag() {
        return btr_flag==null?"":btr_flag;
    }
    public void setBtr_flag(String btr_flag) {
        this.btr_flag = btr_flag;
    }
    public String getPhysical_condition() {
        return physical_condition;
    }

    public void setPhysical_condition(String physical_condition) {
        this.physical_condition = physical_condition;
    }

    public String getFrt_flag() {
        return frt_flag==null?"":frt_flag;
    }

    public void setFrt_flag(String frt_flag) {
        this.frt_flag = frt_flag;
    }

    public String getSold_unsold() {
        return sold_unsold==null?"":sold_unsold;
    }

    public void setSold_unsold(String sold_unsold) {
        this.sold_unsold = sold_unsold;
    }

    public String getSr_validate_status() {
        return sr_validate_status;
    }

    public void setSr_validate_status(String sr_validate_status) {
        this.sr_validate_status = sr_validate_status;
    }

    public String getSr_img_flag() {
        return sr_img_flag==null?"":sr_img_flag;
    }

    public void setSr_img_flag(String sr_img_flag) {
        this.sr_img_flag = sr_img_flag;
    }

    public String getPrd_img_flag() {
        return prd_img_flag;
    }

    public void setPrd_img_flag(String prd_img_flag) {
        this.prd_img_flag = prd_img_flag;
    }

    public String getInv_img_flag() {
        return inv_img_flag;
    }

    public void setInv_img_flag(String inv_img_flag) {
        this.inv_img_flag = inv_img_flag;
    }

    public String getSerial_validate() {
        return serial_validate;
    }

    public String getSr_img_path() {
        return sr_img_path==null?"":sr_img_path;
    }

    public void setSr_img_path(String sr_img_path) {
        this.sr_img_path = sr_img_path;
    }

    public void setSerial_validate(String serial_validate) {
        this.serial_validate = serial_validate;
    }

    public String getRepeatcount() {
        return repeatcount;
    }

    public void setRepeatcount(String repeatcount) {
        this.repeatcount = repeatcount;
    }

    public String getUnhapppy_code() {
        return unhapppy_code==null?"":unhapppy_code;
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
        return cust_id==null?"":cust_id;
    }

    public void setCust_id(String cust_id) {
        this.cust_id = cust_id;
    }

    public String getJob_no() {
        return job_no==null?"":job_no;
    }

    public void setJob_no(String job_no) {
        this.job_no = job_no;
    }

    public String getOpen_date() {
        return open_date==null?"":open_date;
    }

    public void setOpen_date(String open_date) {
        this.open_date = open_date;
    }

    public String getSerial_no() {
        return serial_no==null?"":serial_no;
    }

    public void setSerial_no(String serial_no) {
        this.serial_no = serial_no;
    }

    public String getCust_city() {
        return cust_city==null?"":cust_city;
    }

    public void setCust_city(String cust_city) {
        this.cust_city = cust_city;
    }

    public String getAmc_expiry_date() {
        return amc_expiry_date==null?"":amc_expiry_date;
    }

    public String getCall_type() {
        return call_type;
    }

    public void setCall_type(String call_type) {
        this.call_type = call_type;
    }

    public void setAmc_expiry_date(String amc_expiry_date) {
        this.amc_expiry_date = amc_expiry_date;
    }

    public String getApp_special_action() {
        return app_special_action == null ? "" : app_special_action;
    }

    public void setApp_special_action(String app_special_action) {
        this.app_special_action = app_special_action;
    }

    public String getAmcid() {
        return amcid==null?"":amcid;
    }

    public void setAmcid(String amcid) {
        this.amcid = amcid;
    }

    public String getProblem_detail() {
        return problem_detail==null?"":problem_detail;
    }

    public void setProblem_detail(String problem_detail) {
        this.problem_detail = problem_detail;
    }

    public String getWarranty_status() {
        return warranty_status==null?"":warranty_status;
    }

    public void setWarranty_status(String warranty_status) {
        this.warranty_status = warranty_status;
    }
    public String getCancel_rejection_reason_flag() {
        return cancel_rejection_reason_flag==null?"":cancel_rejection_reason_flag;
    }

    public void setCancel_rejection_reason_flag(String cancel_rejection_reason_flag) {
        this.cancel_rejection_reason_flag = cancel_rejection_reason_flag;
    }
    public String getCustomer_faulty() {
        return customer_faulty;
    }

    public void setCustomer_faulty(String customer_faulty) {
        this.customer_faulty = customer_faulty;
    }

    public String getAmc_start_date() {
        return amc_start_date==null?"":amc_start_date;
    }

    public void setAmc_start_date(String amc_start_date) {
        this.amc_start_date = amc_start_date;
    }

    public String getAmc_end_date() {
        return amc_end_date==null?"":amc_end_date;
    }

    public void setAmc_end_date(String amc_end_date) {
        this.amc_end_date = amc_end_date;
    }

    public String getReceving_cus_faulty() {
        return receving_cus_faulty;
    }

    public void setReceving_cus_faulty(String receving_cus_faulty) {
        this.receving_cus_faulty = receving_cus_faulty;
    }

    public String getModel() {
        return model==null?"":model;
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
        return product_id==null?"":product_id;
    }

    public void setProduct_id(String product_id) {
        this.product_id = product_id;
    }

    public String getStatus() {
        return status==null?"":status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDop() {
        return dop==null?"":dop;
    }

    public void setDop(String dop) {
        this.dop = dop;
    }

    public String getScm() {
        return scm==null?"":scm;
    }

    public void setScm(String scm) {
        this.scm = scm;
    }

    public String getScm2() {
        return scm2==null?"":scm2;
    }

    public void setScm2(String scm2) {
        this.scm2 = scm2;
    }
    public String getScm3() {
        return scm3==null?"":scm3;
    }

    public void setScm3(String scm3) {
        this.scm3 = scm3;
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
        return complaint_remark==null?"":complaint_remark;
    }

    public void setComplaint_remark(String complaint_remark) {
        this.complaint_remark = complaint_remark;
    }

    public String getModelid() {
        return modelid==null?"":modelid;
    }

    public void setModelid(String modelid) {
        this.modelid = modelid;
    }

    public String getName() {
        return name==null?"":name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContact_no() {
        return contact_no==null?"":contact_no;
    }

    public void setContact_no(String contact_no) {
        this.contact_no = contact_no;
    }

    public String getAlternate_contact() {
        return alternate_contact==null?"":alternate_contact;
    }

    public void setAlternate_contact(String alternate_contact) {
        this.alternate_contact = alternate_contact;
    }

    public String getResidence_number() {
        return residence_number==null?"":residence_number;
    }

    public void setResidence_number(String residence_number) {
        this.residence_number = residence_number;
    }

    public String getAddress1() {
        return address1==null?"":address1;
    }

    public void setAddress1(String address1) {
        this.address1 = address1;
    }

    public String getProduct() {
        return product==null?"":product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public String getCity() {
        return city==null?"":city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state==null?"":state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPincode() {
        return pincode==null?"":pincode;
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

    public String getGst_no() {
        return gst_no;
    }

    public void setGst_no(String gst_no) {
        this.gst_no = gst_no;
    }

    public String getCharger_install_date() {
        return charger_install_date;
    }

    public void setCharger_install_date(String charger_install_date) {
        this.charger_install_date = charger_install_date;
    }

    public String getCharger_install_time() {
        return charger_install_time;
    }

    public void setCharger_install_time(String charger_install_time) {
        this.charger_install_time = charger_install_time;
    }

    public String getInitial_btr() {
        return initial_btr;
    }

    public void setInitial_btr(String initial_btr) {
        this.initial_btr = initial_btr;
    }

    public String getInitial_btr_met_status() {
        return initial_btr_met_status==null?"":initial_btr_met_status;
    }

    public void setInitial_btr_met_status(String initial_btr_met_status) {
        this.initial_btr_met_status = initial_btr_met_status;
    }

    public String getTest_met() {
        return test_met;
    }

    public void setTest_met(String test_met) {
        this.test_met = test_met;
    }

    public String getFinal_btr() {
        return final_btr;
    }

    public void setFinal_btr(String final_btr) {
        this.final_btr = final_btr;
    }

    public String getTop_lid() {
        return top_lid==null?"":top_lid;
    }

    public void setTop_lid(String top_lid) {
        this.top_lid = top_lid;
    }

    public String getTerminal() {
        return terminal==null?"":terminal;
    }

    public void setTerminal(String terminal) {
        this.terminal = terminal;
    }

    public String getWater_level() {
        return water_level;
    }

    public void setWater_level(String water_level) {
        this.water_level = water_level;
    }

    public String getContainter() {
        return containter==null?"":containter;
    }

    public void setContainter(String containter) {
        this.containter = containter;
    }

    public String getPartner_met_name() {
        return partner_met_name;
    }

    public void setPartner_met_name(String partner_met_name) {
        this.partner_met_name = partner_met_name;
    }

    public String getComp_attend_detail() {
        return comp_attend_detail;
    }

    public void setComp_attend_detail(String comp_attend_detail) {
        this.comp_attend_detail = comp_attend_detail;
    }

    public String getComp_attend() {
        return comp_attend;
    }

    public void setComp_attend(String comp_attend) {
        this.comp_attend = comp_attend;
    }

    public String getPro_upd_flag(){return pro_upd_flag==null?"":pro_upd_flag;}

    public void setPro_upd_flag(String pro_upd_flag){
        this.pro_upd_flag = pro_upd_flag;
    }

    public String getC_type() {
        return c_type;
    }

    public void setC_type(String c_type) {
        this.c_type = c_type;
    }

    public boolean getAllow_serial_change() {
        return allow_serial_change;
    }

    public void setAllow_serial_change(boolean allow_serial_change) {
        this.allow_serial_change = allow_serial_change;
    }

    public boolean isAllow_serial_change() {
        return allow_serial_change;
    }

    public String getPartner_name() {
        return "".equals(partner_name)?"" : partner_name;
    }

    public void setPartner_name(String partner_name) {
        this.partner_name = partner_name;
    }

    public String getPartner_contact() {
        return  "".equals(partner_contact)?"" : partner_contact;
    }

    public void setPartner_contact(String partner_contact) {
        this.partner_contact = partner_contact;
    }

    public String getPartner_location() {
        return  partner_location==null ?"" : partner_location;
    }

    public void setPartner_location(String partner_location) {
        this.partner_location = partner_location;
    }

    public String getRejection_reason() {
        if(rejection_reason==null) return "";
        return  "".equals(rejection_reason)?"" : rejection_reason;
    }

    public void setRejection_reason(String rejection_reason) {
        this.rejection_reason = rejection_reason;
    }

    public String getCust_gst() {
        return cust_gst==null?"":cust_gst;
    }

    public void setCust_gst(String cust_gst) {
        this.cust_gst = cust_gst;
    }

    public String getAmc_flag() {
        return amc_flag==null?"":amc_flag;
    }

    public void setAmc_flag(String amc_flag) {
        this.amc_flag = amc_flag;
    }

    public String getRejection_reason_date_time() {
        return  "".equals(rejection_reason_date_time)?"" : rejection_reason_date_time;
    }

    public void setRejection_reason_date_time(String rejection_reason_date_time) {
        this.rejection_reason_date_time = rejection_reason_date_time;
    }

    public String getInv_img_path() {
        return inv_img_path==null?"":inv_img_path;
    }

    public void setInv_img_path(String inv_img_path) {
        this.inv_img_path = inv_img_path;
    }

    public String getSr_appr_reject() {
        return sr_appr_reject;
    }

    public void setSr_appr_reject(String sr_appr_reject) {
        this.sr_appr_reject = sr_appr_reject;
    }

    public String getPrd_img_path() {
        return prd_img_path==null?"":prd_img_path;
    }

    public void setPrd_img_path(String prd_img_path) {
        this.prd_img_path = prd_img_path;
    }

    public String getSr_appr_jobwise() {
        return sr_appr_jobwise==null?"":sr_appr_jobwise;
    }

    public void setSr_appr_jobwise(String sr_appr_jobwise) {
        this.sr_appr_jobwise = sr_appr_jobwise;
    }

    public String getCharger_installed() {
        return charger_installed==null?"":charger_installed;
    }

    public void setCharger_installed(String charger_installed) {
        this.charger_installed = charger_installed;
    }

    public String getProduct_used_in() {
        return product_used_in==null?"":product_used_in;
    }

    public void setProduct_used_in(String product_used_in) {
        this.product_used_in = product_used_in;
    }

    public String getNon_recommended() {
        return non_recommended==null?"":non_recommended;
    }

    public void setNon_recommended(String non_recommended) {
        this.non_recommended = non_recommended;
    }

    public String getCharger_removed() {
         if(charger_removed==null)
             return "";

         if(charger_removed.equalsIgnoreCase("No") ||
                 charger_removed.equalsIgnoreCase("N"))
             return "No";

        return charger_removed;
    }

    public void setCharger_removed(String charger_removed) {
        this.charger_removed = charger_removed;
    }

    public String getService_charge() {
        return service_charge;
    }

    public void setService_charge(String service_charge) {
        this.service_charge = service_charge;
    }

    public String getPending_reason() {
        return pending_reason==null?"":pending_reason;
    }

    public void setPending_reason(String pending_reason) {
        this.pending_reason = pending_reason;
    }

    public String getLoad_in_wtt() {
        return load_in_wtt;
    }

    public void setLoad_in_wtt(String load_in_wtt) {
        this.load_in_wtt = load_in_wtt;
    }

    public String getUse_alt_no() {
        return use_alt_no==null?"":use_alt_no;
    }

    public void setUse_alt_no(String use_alt_no) {
        this.use_alt_no = use_alt_no;
    }

    public String getSr_prd_reg_type() {
        return sr_prd_reg_type==null?"":sr_prd_reg_type;
    }

    public void setSr_prd_reg_type(String sr_prd_reg_type) {
        this.sr_prd_reg_type = sr_prd_reg_type;
    }

    public String getProduct_name() {
        return product_name==null?"":product_name;
    }

    public void setProduct_name(String product_name) {
        this.product_name = product_name;
    }

    public String getAmcOrignalAmt() {
        return amc_orignal_amt==null?"":amc_orignal_amt;
    }

    public void setAmcOrignalAmt(String amc_orignal_amt) {
        this.amc_orignal_amt = amc_orignal_amt;
    }
    public String getAmcAmount() {
        return amc_amount==null?"":amc_amount;
    }
    public void setAmcAmount(String amc_amount) {
        this.amc_amount = amc_amount;
    }


    public static class SerialDetails{
        private String imei1;
        private String part;

        public String getImei1() {
            return imei1;
        }

        public void setImei1(String imei1) {
            this.imei1 = imei1;
        }

        public String getPart() {
            return part;
        }

        public void setPart(String part) {
            this.part = part;
        }
    }
}
