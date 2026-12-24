package com.csplmrepair.microtek.data.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import javax.annotation.processing.Generated;



@Generated("jsonschema2pojo")
public class PaymentItem {

    @SerializedName("job_no")
    @Expose
    public String jobNo;
    @SerializedName("physical_condition_name")
    @Expose
    public String physicalConditionName;

    @SerializedName("totalPartAmt")
    @Expose
    public String totalPartAmt;
    @SerializedName("service_charge")
    @Expose
    public String serviceCharge;
    @SerializedName("calulation_source")
    @Expose
    public String calulationSource;
    @SerializedName("manufacturing_date")
    @Expose
    public String manufacturingDate;
    @SerializedName("primary_sale_date")
    @Expose
    public String primarySaleDate;
    @SerializedName("secondary_sale_date")
    @Expose
    public String secondarySaleDate;
    @SerializedName("tertiary_sale_date")
    @Expose
    public String tertiarySaleDate;
    @SerializedName("partnerId")
    @Expose
    public String partnerId;
    @SerializedName("partnerName")
    @Expose
    public String partnerName;
    @SerializedName("partnerType")
    @Expose
    public String partnerType;
    @SerializedName("close_reason")
    @Expose
    public String closeReason;
    @SerializedName("battery_option")
    @Expose
    public String batteryOption;
    @SerializedName("other_battery_option")
    @Expose
    public String otherBatteryOption;
    @SerializedName("amc_collected")
    @Expose
    public String amcCollected;
    @SerializedName("physical_condition")
    @Expose
    public String physicalCondition;
    @SerializedName("comp_attend")
    @Expose
    public String compAttend;
    @SerializedName("comp_attend_detail")
    @Expose
    public String compAttendDetail;
    @SerializedName("sold_unsold")
    @Expose
    public String soldUnsold;
    @SerializedName("voc_code")
    @Expose
    public String vocCode;
    @SerializedName("voc_name")
    @Expose
    public String vocName;
    @SerializedName("solution_code")
    @Expose
    public String solutionCode;
    @SerializedName("solution_name")
    @Expose
    public String solutionName;
    @SerializedName("location_on_pcb")
    @Expose
    public String locationOnPcb;
    @SerializedName("part_code")
    @Expose
    public String partCode;
    @SerializedName("part_name")
    @Expose
    public String partName;
    @SerializedName("part_price")
    @Expose
    public String partPrice;
    @SerializedName("pcb_repairable")
    @Expose
    public String pcbRepairable;
    @SerializedName("part_filename")
    @Expose
    public String partFilename;
    @SerializedName("type")
    @Expose
    public String type;
    @SerializedName("new_serial")
    @Expose
    public String newSerial;
    @SerializedName("old_serial")
    @Expose
    public String oldSerial;
    @SerializedName("old_serial_fileName")
    @Expose
    public String oldSerialFileName;
    @SerializedName("old_type")
    @Expose
    public String oldType;

    @SerializedName("partnerTypeName")
    @Expose
    public String partnerTypeName;

    @SerializedName("faulty_flag")
    @Expose
    public Object faultyFlag;

    @SerializedName("customer_faulty")
    @Expose
    public Object customerFaulty;

    @SerializedName("receving_cus_faulty")
    @Expose
    public String recevingCusFaulty;

    @SerializedName("warranty_void")
    @Expose
    public String warrantyVoid;

    @SerializedName("warranty_void_reason")
    @Expose
    public String warrantyVoidReason;

    @SerializedName("repair_status")
    @Expose
    public String repair_status;

    @SerializedName("warranty_status")
    @Expose
    public String warrantyStatus;

    @SerializedName("card_charges")
    @Expose
    public String cardCharges;

    @SerializedName("scan_flag")
    @Expose
    private String scan_flag;

    public String getScan_flag() {
        return scan_flag==null?"":scan_flag;
    }

    public void setScan_flag(String scan_flag) {
        this.scan_flag = scan_flag;
    }

    public String getCardCharges() {
        return cardCharges==null?"":cardCharges;
    }

    public void setCardCharges(String cardCharges) {
        this.cardCharges = cardCharges;
    }

    public String getRepair_status() {
        return repair_status;
    }

    public void setRepair_status(String repair_status) {
        this.repair_status = repair_status;
    }

    public String getWarrantyStatus() {
        return warrantyStatus==null?"":warrantyStatus;
    }

    public void setWarrantyStatus(String warrantyStatus) {
        this.warrantyStatus = warrantyStatus;
    }

    public String getWarrantyVoid() {
        return warrantyVoid==null?"":warrantyVoid;
    }

    public void setWarrantyVoid(String warrantyVoid) {
        this.warrantyVoid = warrantyVoid;
    }

    public String getWarrantyVoidReason() {
        return warrantyVoidReason==null?"":warrantyVoidReason;
    }

    public void setWarrantyVoidReason(String warrantyVoidReason) {
        this.warrantyVoidReason = warrantyVoidReason;
    }

    public String getJobNo() {
        return jobNo==null?"":jobNo;
    }

    public void setJobNo(String jobNo) {
        this.jobNo = jobNo;
    }

    public String getTotalPartAmt() {
        return totalPartAmt==null?"":totalPartAmt;
    }

    public void setTotalPartAmt(String totalPartAmt) {
        this.totalPartAmt = totalPartAmt;
    }

    public String getServiceCharge() {
        return serviceCharge==null?"":serviceCharge;
    }

    public void setServiceCharge(String serviceCharge) {
        this.serviceCharge = serviceCharge;
    }

    public String getCalulationSource() {
        return calulationSource==null?"":calulationSource;
    }

    public void setCalulationSource(String calulationSource) {
        this.calulationSource = calulationSource;
    }

    public String getManufacturingDate() {
        return manufacturingDate==null?"":manufacturingDate;
    }

    public void setManufacturingDate(String manufacturingDate) {
        this.manufacturingDate = manufacturingDate;
    }

    public String getPrimarySaleDate() {
        return primarySaleDate==null?"":primarySaleDate;
    }

    public void setPrimarySaleDate(String primarySaleDate) {
        this.primarySaleDate = primarySaleDate;
    }

    public String getSecondarySaleDate() {
        return secondarySaleDate==null?"":secondarySaleDate;
    }

    public void setSecondarySaleDate(String secondarySaleDate) {
        this.secondarySaleDate = secondarySaleDate;
    }

    public String getTertiarySaleDate() {
        return tertiarySaleDate==null?"":tertiarySaleDate;
    }

    public void setTertiarySaleDate(String tertiarySaleDate) {
        this.tertiarySaleDate = tertiarySaleDate;
    }

    public String getPartnerId() {
        return partnerId==null?"":partnerId;
    }

    public void setPartnerId(String partnerId) {
        this.partnerId = partnerId;
    }

    public String getPartnerName() {
        return partnerName==null?"":partnerName;
    }

    public void setPartnerName(String partnerName) {
        this.partnerName = partnerName;
    }

    public String getPartnerType() {
        return partnerType==null?"":partnerType;
    }

    public void setPartnerType(String partnerType) {
        this.partnerType = partnerType;
    }

    public String getCloseReason() {
        return closeReason==null?"":closeReason;
    }

    public void setCloseReason(String closeReason) {
        this.closeReason = closeReason;
    }

    public String getBatteryOption() {
        return batteryOption==null?"":batteryOption;
    }

    public void setBatteryOption(String batteryOption) {
        this.batteryOption = batteryOption;
    }

    public String getOtherBatteryOption() {
        return otherBatteryOption==null?"":otherBatteryOption;
    }

    public void setOtherBatteryOption(String otherBatteryOption) {
        this.otherBatteryOption = otherBatteryOption;
    }

    public String getAmcCollected() {
        return amcCollected==null?"":amcCollected;
    }

    public void setAmcCollected(String amcCollected) {
        this.amcCollected = amcCollected;
    }

    public String getPhysicalCondition() {
        return physicalCondition==null?"":physicalCondition;
    }

    public void setPhysicalCondition(String physicalCondition) {
        this.physicalCondition = physicalCondition;
    }

    public String getCompAttend() {
        return compAttend==null?"":compAttend;
    }

    public void setCompAttend(String compAttend) {
        this.compAttend = compAttend;
    }

    public String getCompAttendDetail() {
        return compAttendDetail==null?"":compAttendDetail;
    }

    public void setCompAttendDetail(String compAttendDetail) {
        this.compAttendDetail = compAttendDetail;
    }

    public String getSoldUnsold() {
        return soldUnsold==null?"":soldUnsold;
    }

    public void setSoldUnsold(String soldUnsold) {
        this.soldUnsold = soldUnsold;
    }

    public String getVocCode() {
        return vocCode==null?"":vocCode;
    }

    public void setVocCode(String vocCode) {
        this.vocCode = vocCode;
    }

    public String getVocName() {
        return vocName==null?"":vocName;
    }

    public void setVocName(String vocName) {
        this.vocName = vocName;
    }

    public String getSolutionCode() {
        return solutionCode==null?"":solutionCode;
    }

    public void setSolutionCode(String solutionCode) {
        this.solutionCode = solutionCode;
    }

    public String getSolutionName() {
        return solutionName==null?"":solutionName;
    }

    public void setSolutionName(String solutionName) {
        this.solutionName = solutionName;
    }

    public String getLocationOnPcb() {
        return locationOnPcb==null?"":locationOnPcb;
    }

    public void setLocationOnPcb(String locationOnPcb) {
        this.locationOnPcb = locationOnPcb;
    }

    public String getPartCode() {
        return partCode==null?"":partCode;
    }

    public void setPartCode(String partCode) {
        this.partCode = partCode;
    }

    public String getPartName() {
        return partName==null?"":partName;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }

    public String getPartPrice() {
        return partPrice==null?"":partPrice;
    }

    public void setPartPrice(String partPrice) {
        this.partPrice = partPrice;
    }

    public String getPcbRepairable() {
        return pcbRepairable==null?"":pcbRepairable;
    }

    public void setPcbRepairable(String pcbRepairable) {
        this.pcbRepairable = pcbRepairable;
    }

    public String getPartFilename() {
        return partFilename==null?"":partFilename;
    }

    public void setPartFilename(String partFilename) {
        this.partFilename = partFilename;
    }

    public String getType() {
        return type==null?"":type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getNewSerial() {
        return newSerial==null?"":newSerial;
    }

    public void setNewSerial(String newSerial) {
        this.newSerial = newSerial;
    }

    public String getOldSerial() {
        return oldSerial==null?"":oldSerial;
    }

    public void setOldSerial(String oldSerial) {
        this.oldSerial = oldSerial;
    }

    public String getOldSerialFileName() {
        return oldSerialFileName==null?"":oldSerialFileName;
    }

    public void setOldSerialFileName(String oldSerialFileName) {
        this.oldSerialFileName = oldSerialFileName;
    }

    public String getOldType() {
        return oldType==null?"":oldType;
    }

    public void setOldType(String oldType) {
        this.oldType = oldType;
    }

    public String getPartnerTypeName() {
        return partnerTypeName==null?"":partnerTypeName;
    }

    public void setPartnerTypeName(String partnerTypeName) {
        this.partnerTypeName = partnerTypeName;
    }

    public Object getFaultyFlag() {
        return faultyFlag==null?"":faultyFlag;
    }

    public void setFaultyFlag(Object faultyFlag) {
        this.faultyFlag = faultyFlag;
    }

    public Object getCustomerFaulty() {
        return customerFaulty==null?"":customerFaulty;
    }

    public void setCustomerFaulty(Object customerFaulty) {
        this.customerFaulty = customerFaulty;
    }

    public String getRecevingCusFaulty() {
        return recevingCusFaulty==null?"":recevingCusFaulty;
    }

    public void setRecevingCusFaulty(String recevingCusFaulty) {
        this.recevingCusFaulty = recevingCusFaulty;
    }

    public String getPhysicalConditionName() {
        return physicalConditionName==null?"":physicalConditionName;
    }

    public void setPhysicalConditionName(String physicalConditionName) {
        this.physicalConditionName = physicalConditionName;
    }
}