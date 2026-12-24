package com.csplmrepair.microtek.data.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName



class OptimizedComplaintMasterModel{
    @SerializedName("name")
    @Expose
    private var name: String? = null

    @SerializedName("contact_no")
    @Expose
    private var contactNo: String? = null

    @SerializedName("job_no")
    @Expose
    private var jobNo: String? = null

    @SerializedName("open_date")
    @Expose
    private var openDate: String? = null

    @SerializedName("serial_no")
    @Expose
    private var serialNo: String? = null

    @SerializedName("warranty_status")
    @Expose
    private var warrantyStatus: String? = null

    @SerializedName("model")
    @Expose
    private var model: String? = null

    @SerializedName("model_id")
    @Expose
    private var modelId: String? = null

    @SerializedName("product_id")
    @Expose
    private var productId: String? = null

    @SerializedName("product_name")
    @Expose
    private var productName: String? = null

    @SerializedName("brand_id")
    @Expose
    private var brandId: String? = null

    @SerializedName("brand_name")
    @Expose
    private var brandName: String? = null

    @SerializedName("repair_status")
    @Expose
    private var repairStatus: String? = null

    @SerializedName("status")
    @Expose
    private var status: String? = null

    @SerializedName("customer_id")
    @Expose
    private var customerId: String? = null

    @SerializedName("cancel_reason")
    @Expose
    private var cancelReason: String? = null

    @SerializedName("c_type")
    @Expose
    private var cType: String? = null

    @SerializedName("close_date")
    @Expose
    private var closeDate: String? = null

    @SerializedName("status_name")
    @Expose
    private var statusName: String? = null

    @SerializedName("address1")
    @Expose
    private var address1: String? = null

    @SerializedName("serial_validate")
    @Expose
    private var serialValidate: String? = null

    @SerializedName("btr_flag")
    @Expose
    private var btrFlag: String? = null

    fun getName(): String {
        return name?:return ""
    }

    fun setName(name: String?) {
        this.name = name
    }

    fun getCancelReason(): String {
        return cancelReason?:return ""
    }

    fun setCancelReason(cancelReason: String?) {
        this.cancelReason = cancelReason
    }

    fun getContactNo(): String {
        return contactNo?:return ""
    }

    fun setContactNo(contactNo: String?) {
        this.contactNo = contactNo
    }

    fun getJobNo(): String {
        return jobNo?:return ""
    }

    fun setJobNo(jobNo: String?) {
        this.jobNo = jobNo
    }

    fun getOpenDate(): String {
        return openDate?:return ""
    }

    fun setOpenDate(openDate: String?) {
        this.openDate = openDate
    }

    fun getSerialNo(): String {
        return serialNo?:return ""
    }

    fun setSerialNo(serialNo: String?) {
        this.serialNo = serialNo
    }

    fun getWarrantyStatus(): String {
        return warrantyStatus?:return ""
    }

    fun setWarrantyStatus(warrantyStatus: String?) {
        this.warrantyStatus = warrantyStatus
    }

    fun getModel(): String {
        return model?:return ""
    }

    fun setModel(model: String?) {
        this.model = model
    }

    fun getModelId(): String {
        return modelId?:return ""
    }

    fun setModelId(modelId: String?) {
        this.modelId = modelId
    }

    fun getProductId(): String {
        return productId?:return ""
    }

    fun setProductId(productId: String?) {
        this.productId = productId
    }

    fun getProductName(): String {
        return productName?:return ""
    }

    fun setProductName(productName: String?) {
        this.productName = productName
    }

    fun getBrandId(): String {
        return brandId?:return ""
    }

    fun setBrandId(brandId: String?) {
        this.brandId = brandId
    }

    fun getBrandName(): String {
        return brandName?:return ""
    }

    fun setBrandName(brandName: String?) {
        this.brandName = brandName
    }

    fun getRepairStatus(): String {
        return repairStatus?:return ""
    }

    fun setRepairStatus(repairStatus: String?) {
        this.repairStatus = repairStatus
    }

    fun getStatus(): String {
        return status?:return ""
    }

    fun setStatus(status: String?) {
        this.status = status
    }

    fun getCustomerId(): String {
        return customerId?:return ""
    }

    fun setCustomerId(customerId: String?) {
        this.customerId = customerId
    }

    fun getcType(): String {
        return cType?:return ""
    }

    fun setcType(cType: String?) {
        this.cType = cType
    }

    fun getCloseDate(): String {
        return closeDate?:return ""
    }

    fun setCloseDate(closeDate: String?) {
        this.closeDate = closeDate
    }

    fun getStatusName(): String {
        return statusName?:return ""
    }

    fun setStatusName(statusName: String?) {
        this.statusName = statusName
    }

    fun getAddress1(): String {
        return address1?:return ""
    }

    fun setAddress1(address1: String?) {
        this.address1 = address1
    }

    fun getSerialValidate(): String {
        return serialValidate?:return ""
    }

    fun setSerialValidate(serialValidate: String?) {
        this.serialValidate = serialValidate
    }

    fun getBtrFlag(): String {
        return btrFlag?:return ""
    }

    fun setBtrFlag(btrFlag: String?) {
        this.btrFlag = btrFlag
    }

    override fun toString(): String {
        return super.toString()
    }

/*    override fun equals(other: Any?): Boolean {
        if (other == this) {
            return true;
        }
        if(other !is OptimizedComplaintMasterModel) {
            return false;
        }
        val rhs = other
        return this.repairStatus == rhs.repairStatus
    }*/

    /*override fun hashCode(): Int {
        var result = 1
        result = ((result * 31) + (if ((this.repairStatus == null)) 0 else result.hashCode()))
        return result
    }*/
}
