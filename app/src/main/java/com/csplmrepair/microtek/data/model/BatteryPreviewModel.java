package com.csplmrepair.microtek.data.model;

import java.io.File;
import java.io.Serializable;

public class BatteryPreviewModel implements Serializable {

  private ComplaintMasterModel complaintMasterModel;
  private String soldUnsold="";
  private String backupInMin="";
  private String backup_in_hrs="";
  private String physical_condition="";
  private String complaint_attent_point="";
  private String partner_name="";
  private String partner_mobile="";
  private String partner_location="";
  private String electric_failer_in_hrs="";
  private String current_loc_time="";
  private String current_loc ="";
  private String invoice="";
  private String complaint_remark="";
  private String problem_observer="";
  private String field_solution="";
  private String charger_installed="";
  private String charger_removed="";
  private String repair_status="";
  private String repair_status_code="";
  private String pending_reason="";
  private String expected_closer_date="";
  private String replacement_request="";
  private String scm_code_resend="";
  private String serial_no_image="";
  private String top_lid="";
  private String container="";
  private String terminal="";
  private String waterLevel="";
  private boolean complaintIsPending;
  private boolean partnerIsCustomer;
  private boolean serialNoImageAvailable;
  private boolean isChargerInstalled;
  private boolean is_scm_resend;
  private boolean isFieldSolutionReplacement;
  private File image1Path;
  private File image2Path;
  private File image3Path;
  private File image4Path;
  private File imageSerialNoPath;
  private File imageSingnaturePath;
  private File imageBtrPath;
  private String partnerType;
  private String partnerTypeName;
  private String nonRecommanded="";
  private String productUseIn="";
  private double latitude;
  private double longitude;

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public String getNonRecommanded() {
        return nonRecommanded==null?"":nonRecommanded;
    }

    public void setNonRecommanded(String nonRecommanded) {
        this.nonRecommanded = nonRecommanded;
    }

    public String getProductUseIn() {
        return productUseIn==null?"":productUseIn;
    }

    public void setProductUseIn(String productUseIn) {
        this.productUseIn = productUseIn;
    }

    public String getPartnerType() {
        return partnerType==null?"":partnerType;
    }

    public void setPartnerType(String partnerType) {
        this.partnerType = partnerType;
    }

    public String getPartnerTypeName() {
        return partnerTypeName==null?"":partnerTypeName;
    }

    public void setPartnerTypeName(String partnerTypeName) {
        this.partnerTypeName = partnerTypeName;
    }

    public ComplaintMasterModel getComplaintMasterModel() {
        return complaintMasterModel==null?new ComplaintMasterModel():complaintMasterModel;

    }

    public void setComplaintMasterModel(ComplaintMasterModel complaintMasterModel) {
        this.complaintMasterModel = complaintMasterModel;
    }

    public String getSoldUnsold() {
        return soldUnsold==null?"":soldUnsold;
    }

    public void setSoldUnsold(String soldUnsold) {
        this.soldUnsold = soldUnsold;
    }

    public String getBackupInMin() {

        return backupInMin==null?"":backupInMin;
    }

    public void setBackupInMin(String backupInMin) {
        this.backupInMin = backupInMin==null?"":backupInMin;
    }

    public String getPhysical_condition() {

        return physical_condition==null?"":physical_condition;
    }

    public void setPhysical_condition(String physical_condition) {
        this.physical_condition = physical_condition;
    }

    public String getComplaint_attent_point() {
        return complaint_attent_point==null?"":complaint_attent_point;
    }

    public void setComplaint_attent_point(String complaint_attent_point) {
        this.complaint_attent_point = complaint_attent_point;
    }

    public String getPartner_name() {
        return partner_name==null?"":partner_name;
    }

    public void setPartner_name(String partner_name) {
        this.partner_name = partner_name;
    }

    public String getPartner_mobile() {
        return partner_mobile==null?"":partner_mobile;
    }

    public void setPartner_mobile(String partner_mobile) {
        this.partner_mobile = partner_mobile;
    }

    public String getPartner_location() {
        return partner_location==null?"":partner_location;
    }

    public void setPartner_location(String partner_location) {
        this.partner_location = partner_location;
    }

    public String getComplaint_remark() {

        return complaint_remark==null?"":complaint_remark;
    }

    public void setComplaint_remark(String complaint_remark) {
        this.complaint_remark = complaint_remark;
    }

    public String getSerial_no_image() {

        return serial_no_image==null?"":serial_no_image;
    }

    public void setSerial_no_image(String serial_no_image) {
        this.serial_no_image = serial_no_image;
    }

    public String getProblem_observer() {
        return problem_observer==null?"":problem_observer;
    }

    public void setProblem_observer(String problem_observer) {
        this.problem_observer = problem_observer;
    }

    public String getField_solution() {
        return field_solution==null?"":field_solution;
    }

    public void setField_solution(String field_solution) {
        this.field_solution = field_solution;
    }

    public String getCharger_installed() {
        return charger_installed==null?"":charger_installed;
    }

    public void setCharger_installed(String charger_installed) {
        this.charger_installed = charger_installed;
    }

    public String getCharger_removed() {
        return charger_removed==null?"":charger_removed;
    }

    public void setCharger_removed(String charger_removed) {
        this.charger_removed = charger_removed;
    }

    public String getRepair_status() {
        return repair_status==null?"":repair_status;
    }

    public void setRepair_status(String repair_status) {
        this.repair_status = repair_status;
    }

    public String getPending_reason() {
        return pending_reason==null?"":pending_reason;
    }

    public void setPending_reason(String pending_reason) {
        this.pending_reason = pending_reason;
    }

    public Boolean getComplaintIsPending() {
        return complaintIsPending;
    }

    public void setComplaintIsPending(Boolean complaintIsPending) {
        this.complaintIsPending = complaintIsPending;
    }

    public Boolean getPartnerIsCustomer() {
        return partnerIsCustomer;
    }

    public void setPartnerIsCustomer(Boolean partnerIsCustomer) {
        this.partnerIsCustomer = partnerIsCustomer;
    }

    public Boolean getSerialNoImageAvailable() {
        return serialNoImageAvailable;
    }

    public void setSerialNoImageAvailable(Boolean serialNoImageAvailable) {
        this.serialNoImageAvailable = serialNoImageAvailable;
    }

    public Boolean getIsChargerInstalled() {
        return isChargerInstalled;
    }

    public void setIsChargerInstalled(Boolean chargerInstalled) {
        isChargerInstalled = chargerInstalled;
    }

    public String getExpected_closer_date() {
        return expected_closer_date;
    }

    public void setExpected_closer_date(String expected_closer_date) {
        this.expected_closer_date = expected_closer_date;
    }

    public String getElectric_failer_in_hrs() {
        return electric_failer_in_hrs;
    }

    public void setElectric_failer_in_hrs(String electric_failer_in_hrs) {
        this.electric_failer_in_hrs = electric_failer_in_hrs;
    }

    public String getCurrent_loc_time() {
        return current_loc_time;
    }

    public void setCurrent_loc_time(String current_loc_time) {
        this.current_loc_time = current_loc_time;
    }

    public String getCurrent_loc() {
        return current_loc==null?"":current_loc;
    }

    public void setCurrent_loc(String current_loc) {
        this.current_loc = current_loc;
    }

    public String getBackup_in_hrs() {
        return backup_in_hrs;
    }

    public void setBackup_in_hrs(String backup_in_hrs) {
        this.backup_in_hrs = backup_in_hrs;
    }

    public String getInvoice() {
        return invoice;
    }

    public void setInvoice(String invoice) {
        this.invoice = invoice;
    }

    public Boolean getChargerInstalled() {
        return isChargerInstalled;
    }

    public void setChargerInstalled(Boolean chargerInstalled) {
        isChargerInstalled = chargerInstalled;
    }

    public String getScm_code_resend() {
        return scm_code_resend;
    }

    public void setScm_code_resend(String scm_code_resend) {
        this.scm_code_resend = scm_code_resend;
    }

    public Boolean getIs_scm_resend() {
        return is_scm_resend;
    }

    public void setIs_scm_resend(Boolean is_scm_resend) {
        this.is_scm_resend = is_scm_resend;
    }

    public boolean isComplaintIsPending() {
        return complaintIsPending;
    }

    public void setComplaintIsPending(boolean complaintIsPending) {
        this.complaintIsPending = complaintIsPending;
    }

    public boolean isPartnerIsCustomer() {
        return partnerIsCustomer;
    }

    public void setPartnerIsCustomer(boolean partnerIsCustomer) {
        this.partnerIsCustomer = partnerIsCustomer;
    }

    public boolean isSerialNoImageAvailable() {
        return serialNoImageAvailable;
    }

    public void setSerialNoImageAvailable(boolean serialNoImageAvailable) {
        this.serialNoImageAvailable = serialNoImageAvailable;
    }

    public boolean isChargerInstalled() {
        return isChargerInstalled;
    }

    public void setChargerInstalled(boolean chargerInstalled) {
        isChargerInstalled = chargerInstalled;
    }

    public boolean isIs_scm_resend() {
        return is_scm_resend;
    }

    public void setIs_scm_resend(boolean is_scm_resend) {
        this.is_scm_resend = is_scm_resend;
    }

    public File getImage1Path() {
        return image1Path==null?new File(""):image1Path;
    }

    public void setImage1Path(File image1Path) {
        this.image1Path = image1Path;
    }

    public File getImage2Path() {

        return image2Path==null?new File(""):image2Path;
    }

    public void setImage2Path(File image2Path) {
        this.image2Path = image2Path;
    }

    public File getImage3Path() {

        return image3Path==null?new File(""):image3Path;
    }

    public void setImage3Path(File image3Path) {
        this.image3Path = image3Path;
    }

    public File getImage4Path() {

        return image4Path==null?new File(""):image4Path;
    }

    public void setImage4Path(File image4Path) {
        this.image4Path = image4Path;
    }

    public File getImageSerialNoPath() {
        return imageSerialNoPath==null?new File("") :imageSerialNoPath;
    }

    public void setImageSerialNoPath(File imageSerialNoPath) {
        this.imageSerialNoPath = imageSerialNoPath;
    }

    public File getImageSingnaturePath() {
        return imageSingnaturePath;
    }

    public void setImageSingnaturePath(File imageSingnaturePath) {
        this.imageSingnaturePath = imageSingnaturePath;
    }

    public File getImageBtrPath() {

        return imageBtrPath==null?new File(""):imageBtrPath;
    }

    public void setImageBtrPath(File imageBtrPath) {
        this.imageBtrPath = imageBtrPath;
    }

    public String getReplacement_request() {
        return replacement_request;
    }

    public void setReplacement_request(String replacement_request) {
        this.replacement_request = replacement_request;
    }

    public boolean getIsFieldSolutionReplacement() {
        return isFieldSolutionReplacement;
    }

    public void setIsFieldSolutionReplacement(boolean isFieldSolutionReplacement) {
        this.isFieldSolutionReplacement = isFieldSolutionReplacement;
    }

    public String getTop_lid() {
        return top_lid;
    }

    public void setTop_lid(String top_lid) {
        this.top_lid = top_lid;
    }

    public String getContainer() {
        return container;
    }

    public void setContainer(String container) {
        this.container = container;
    }

    public String getTerminal() {
        return terminal;
    }

    public void setTerminal(String terminal) {
        this.terminal = terminal;
    }

    public String getWaterLevel() {
        return waterLevel;
    }

    public void setWaterLevel(String waterLevel) {
        this.waterLevel = waterLevel;
    }

    public boolean isFieldSolutionReplacement() {
        return isFieldSolutionReplacement;
    }

    public void setFieldSolutionReplacement(boolean fieldSolutionReplacement) {
        isFieldSolutionReplacement = fieldSolutionReplacement;
    }

    public String getRepair_status_code() {
        return repair_status_code;
    }

    public void setRepair_status_code(String repair_status_code) {
        this.repair_status_code = repair_status_code;
    }
}
