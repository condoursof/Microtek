package com.csplmrepair.microtek.data.model;

import java.io.Serializable;

public class RepairDetailModel implements Serializable {
    String fault_code, repair_code, part_code,partamount, qty,oldserail_no,remark,code,pcb_repairable;

    public String getPcb_repairable() {
        return pcb_repairable;
    }

    public void setPcb_repairable(String pcb_repairable) {
        this.pcb_repairable = pcb_repairable;
    }

    public String getFault_code() {
        return fault_code;
    }

    public void setFault_code(String fault_code) {
        this.fault_code = fault_code;
    }

    public String getRepair_code() {
        return repair_code;
    }

    public void setRepair_code(String repair_code) {
        this.repair_code = repair_code;
    }

    public String getPart_code() {
        return part_code;
    }

    public void setPart_code(String part_code) {
        this.part_code = part_code;
    }

    public String getPartamount() {
        return partamount;
    }

    public void setPartamount(String partamount) {
        this.partamount = partamount;
    }

    public String getQty() {
        return qty;
    }

    public void setQty(String qty) {
        this.qty = qty;
    }

    public String getOldserail_no() {
        return oldserail_no;
    }

    public void setOldserail_no(String oldserail_no) {
        this.oldserail_no = oldserail_no;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
