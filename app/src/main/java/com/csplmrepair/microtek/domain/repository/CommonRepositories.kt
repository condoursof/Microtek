package com.csplmrepair.microtek.domain.repository

import com.csplmrepair.microtek.data.model.AttendanceStatusResponse
import com.csplmrepair.microtek.data.model.BankNameModel
import com.csplmrepair.microtek.data.model.BomPartQtyModel
import com.csplmrepair.microtek.data.model.CallForModel
import com.csplmrepair.microtek.data.model.CityStateModel
import com.csplmrepair.microtek.data.model.EngStockDTO
import com.csplmrepair.microtek.data.model.GstDTO
import com.csplmrepair.microtek.data.model.ImageDetailModel
import com.csplmrepair.microtek.data.model.ImgResponse
import com.csplmrepair.microtek.data.model.InventorStockModel
import com.csplmrepair.microtek.data.model.JobDetailModel
import com.csplmrepair.microtek.data.model.JobDetailResponse
import com.csplmrepair.microtek.data.model.JobSaveResponse
import com.csplmrepair.microtek.data.model.PartnerTypeModel
import com.csplmrepair.microtek.data.model.PaymentDetailModel
import com.csplmrepair.microtek.data.model.PaymentDetailModel2
import com.csplmrepair.microtek.data.model.PaymentDetailModel3
import com.csplmrepair.microtek.data.model.PaymentDetailModel4
import com.csplmrepair.microtek.data.model.PhysicalConditionModel
import com.csplmrepair.microtek.data.model.QuotationPartDiscountItem
import com.csplmrepair.microtek.data.model.ReceiveCustomerFaultyModel
import com.csplmrepair.microtek.data.model.RegisterUserModel
import com.csplmrepair.microtek.data.model.RepairDetailModel
import com.csplmrepair.microtek.data.model.RepairStatusModel
import com.csplmrepair.microtek.data.model.SNoWithZValidationModel
import com.csplmrepair.microtek.data.model.SaveCallTypeResp
import com.csplmrepair.microtek.data.model.SaveCompResp
import com.csplmrepair.microtek.data.model.SaveModel
import com.csplmrepair.microtek.data.model.SerialNoModelValidateModel
import com.csplmrepair.microtek.data.model.UPIQRResponse
import com.csplmrepair.microtek.data.result.PaymentApiResult

interface CommonRepositories {

    suspend fun validateSerialNo(serialNo:String):Result<List<SerialNoModelValidateModel>?>?
    suspend fun validateSerialNoStartWithZ(serialNo:String): Result<List<SNoWithZValidationModel?>>
    suspend fun getJobDetails(job:String): Result<List<JobDetailResponse>>
    suspend fun getJobDetail(job:String?): List<JobDetailModel?>?

    suspend fun getInventoryStock(engId: String?, modelId: String?, jobNo: String?, serialNo: String?): Result<List<InventorStockModel>>
    fun getInventoryStockJ(engId: String?, modelId: String?, jobNo: String?, serialNo: String?): Result<List<InventorStockModel>>
    // suspend fun getModelWiseInventoryStock(engId: String?, modelId: String?, jobNo: String?, serialNo: String?): Result<List<InventorStockModel>>

    suspend fun getEngWiseInventoryStock(engId: String?): Result<List<InventorStockModel>>
    fun getEngWiseInventoryStockJ(engId: String?): Result<List<InventorStockModel>>

    suspend fun savePartEstimation(): Result<List<JobSaveResponse?>?>
    suspend fun getPartDiscount(): Result<List<QuotationPartDiscountItem>>
    suspend fun checkAttendanceStatus(engId:String, currentDate: String):List<AttendanceStatusResponse>
    suspend fun bomMaster(model:String, parCode: String): Result<List<BomPartQtyModel?>?>
    suspend fun getRegisterCustomerDetail(number:String,): Result<List<RegisterUserModel?>?>
     fun getCustomerLocation(pinCode:String): Result<List<CityStateModel?>?>
    suspend fun getPartnerTypeCall(pinCode:String?): List<PartnerTypeModel?>?
    suspend fun getRepairStatusCall(repair:String?): List<RepairStatusModel?>?
    suspend fun saveCustomerDetail(): Result<List<SaveModel?>?>
    suspend fun updateCallType(): Result<List<CallForModel?>?>
    suspend fun physConditionInvCall(): List<PhysicalConditionModel?>?
    suspend fun saveCallType(
        jobNo: String,
        newCallType: String,
        eid: String,
        latitude: String,
        longitude: String,
        locationAddress: String,
        repairStatus: String, callFor: String
    ): Result<List<SaveCallTypeResp?>?>

    /*   suspend fun paymentDetails2(
           jobNo: String,
           amt: String?,
           cusId: String?,
           phone: String?
       ): PaymentApiResult<PaymentDetailModel4?>*/

    suspend fun paymentDetails2(eid: String): PaymentApiResult<PaymentDetailModel4?>

    fun saveOtherImagesOfSerialNo() :Result<List<ImgResponse?>>
    fun saveImagesOfSerialNo() :Result<List<ImgResponse?>>
    fun saveDop() :Result<List<SaveModel?>>
    // fun getBankNameList() :Result<List<BankNameModel?>?>
    fun getBankNameList() :List<BankNameModel?>
    fun getReceiveCustomerFaulty(partCode: String) :List<ReceiveCustomerFaultyModel?>


    fun getEngStock(engId: String?): Result<List<EngStockDTO>>

    fun validateGST(gstNo: String): Result<GstDTO>

    suspend fun generateUPIQR(
        jobNo: String,
        customerId: String,
        amount: String,
        engId: String,
        contact: String,
        token: String
    ): PaymentApiResult<UPIQRResponse?>

    fun updateCustomerPincode(
        type: String?,
        docNo: String?,
        customerId: String?,
        newPincode: String?,
        eid: String?,
        latitude: String?,
        longitude: String?,
        locationAddress: String?
    ): Result<List<SaveCompResp>>

}