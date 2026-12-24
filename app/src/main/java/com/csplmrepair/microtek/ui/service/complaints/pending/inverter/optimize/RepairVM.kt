package com.csplmrepair.microtek.ui.service.complaints.pending.inverter.optimize

import androidx.lifecycle.viewModelScope
import com.csplmrepair.microtek.ui.base.activity.BaseVM
import com.csplmrepair.microtek.data.model.JobDetailModel
import com.csplmrepair.microtek.data.model.PartnerTypeModel
import com.csplmrepair.microtek.data.model.PhysicalConditionModel
import com.csplmrepair.microtek.data.model.RepairStatusModel
import com.csplmrepair.microtek.data.retrofit.client.apiCall
import com.csplmrepair.microtek.domain.usecase.RepairUseCase
import com.csplmrepair.microtek.ui.utils.DataSingletonJson
import com.csplmrepair.microtek.ui.utils.validation.ValidationResult
import com.csplmrepair.microtek.ui.utils.validation.validateAmount
import com.csplmrepair.microtek.ui.utils.validation.validateCalculationSource
import com.csplmrepair.microtek.ui.utils.validation.validateCallType
import com.csplmrepair.microtek.ui.utils.validation.validateContactNo
import com.csplmrepair.microtek.ui.utils.validation.validateCustomerID
import com.csplmrepair.microtek.ui.utils.validation.validateDop
import com.csplmrepair.microtek.ui.utils.validation.validateEngId
import com.csplmrepair.microtek.ui.utils.validation.validateJobNo
import com.csplmrepair.microtek.ui.utils.validation.validateLocation
import com.csplmrepair.microtek.ui.utils.validation.validateModelId
import com.csplmrepair.microtek.ui.utils.validation.validatePartCode
import com.csplmrepair.microtek.ui.utils.validation.validatePinCode
import com.csplmrepair.microtek.ui.utils.validation.validatePrimarySaleDate
import com.csplmrepair.microtek.ui.utils.validation.validateProductId
import com.csplmrepair.microtek.ui.utils.validation.validateQuotationNo
import com.csplmrepair.microtek.ui.utils.validation.validateSerialNo
import com.csplmrepair.microtek.ui.utils.validation.validateTypeReason
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


class RepairVM(val useCase: RepairUseCase): BaseVM() {

    private val cType = "repair"

    private val mJobDetailState = MutableStateFlow<List<JobDetailModel?>?>(emptyList())
    val jobDetailState : StateFlow<List<JobDetailModel?>?> = mJobDetailState


    private val mPhysicalConditionState = MutableStateFlow<List<PhysicalConditionModel?>?>(emptyList())
    val physicalConditionState : StateFlow<List<PhysicalConditionModel?>?> = mPhysicalConditionState


    private val mPartnerTypeState = MutableStateFlow<List<PartnerTypeModel?>?>(emptyList())
    val partnerTypeState : StateFlow<List<PartnerTypeModel?>?> = mPartnerTypeState


    private val mRepairStatusState = MutableStateFlow<List<RepairStatusModel?>?>(emptyList())
    val repairStatusState : StateFlow<List<RepairStatusModel?>?> = mRepairStatusState


    fun initInvAPIs(jobNo:String?,pinCode: String?){

        if(validateData(validateJobNo(jobNo))){
           return
        }

        if(validateData(validatePinCode(pinCode))){
           return
        }

        viewModelScope.launch {

          val result=  runCatching { useCase.getJobDetail(jobNo) }

          if(result.isSuccess){

              val jobDetailResponse:List<JobDetailModel?>? = result.getOrNull()
              mJobDetailState.value = jobDetailResponse

              val phyConditionList  = async { useCase.physConditionInvCall() }
              val partnerTypeList   = async { useCase.getPartnerTypeCall(pinCode) }
              val repairStatusList  = async { useCase.getRepairStatusCall(cType) }

              val physConditionResult = runCatching { phyConditionList.await() }
              val partnerTypeResult   = runCatching { partnerTypeList.await() }
              val repairStatusResult  = runCatching { repairStatusList.await() }

              if(physConditionResult.isSuccess){
                  mPhysicalConditionState.value = physConditionResult.getOrNull()
              }

              if(partnerTypeResult.isSuccess){
                  mPartnerTypeState.value = partnerTypeResult.getOrNull()
              }

              if(repairStatusResult.isSuccess){
                  mRepairStatusState.value    = repairStatusResult.getOrNull()
              }

          }
          else{
              showError(result.exceptionOrNull()?.message ?: "Job Detail not Found, Please try sometime later!!")
          }

        }

    }

    fun initBtrAPIs(jobNo:String?,pinCode: String?){

        if(validateData(validateJobNo(jobNo))){
            return
        }

        if(validateData(validatePinCode(pinCode))){
            return
        }

    }

    fun getJobDetail(jobNo:String?=null){
      if(validateData(validateJobNo(jobNo))){
         // apiCall()?.getJobDetail(jobNo)
      }
    }

    fun getRepairStatus(repairType:String?){
       // Request for repair status API
    }

    fun getElectricFail(){
       // Request for electric fail API
    }

    fun getBatteryBrand(){
       // Request for battery brand API
    }

    fun getReason(type:String?=null){

        if(validateData(validateTypeReason(type))){
          // Request for pending reason API
        }
        else{
          // Request for close reason API
        }

    }

    fun getCancelReason(type:String?=""){
       // Request for cancel reason API
    }

    fun getRequestReason(){
       // apiCall()?.getServiceCharge(callType,modelId)
    }

    fun getPart(modelId: String?, engId:String?){

       if(validateData(validateModelId(modelId)) && validateData(validateEngId(engId))){
          // apiCall()?.getServiceCharge(callType,modelId)
       }

    }

    fun getAlternativePart(partCode:String?){

      if(validateData(validatePartCode(partCode))){
         // apiCall()?.getServiceCharge(callType,modelId)
      }

    }

    fun getPartSerialNo(engId:String?,partCode:String?){
       if(validateData(validateEngId(engId)) && validateData(validatePartCode(partCode))){
         //  apiCall()?.getServiceCharge(callType,modelId)
       }
    }

    fun getServiceCharge(callType:String?,modelId: String?){
       if(validateData(validateCallType(callType)) && validateData(validateModelId(modelId))){
          apiCall()?.getServiceCharge(callType,modelId)
       }
    }

    fun getPaymentLink(jobNo:String?,receivedAmt: String?,contactNo:String?,baseUrl: String?){
       if(validateData(validateJobNo(jobNo)) && validateData(validateAmount(receivedAmt)) && validateData(validateContactNo(contactNo))){
           apiCall(baseUrl)?.getPaymentLint(jobNo,contactNo,receivedAmt)
       }
    }

    fun getSolutionGiven(productId:String?){
       if(validateData(validateProductId(productId))){
           apiCall()?.solutionGivenInv(productId)
       }
    }


    fun getProblemObserver(productId:String?){
       if(validateData(validateProductId(productId))){
           apiCall()?.getProblemObserverInv(productId)
       }
    }

    fun getQuotation(quotationNo:String?){
       if(validateData(validateQuotationNo(quotationNo))){
           apiCall()?.getQuotation(quotationNo)
       }
    }

    fun getPhysicalCondition(){
        apiCall()?.getPhysicalConditionCallInv()
    }

    fun getPartnerType(pinCode:String){
        apiCall()?.getPartnerTypeCall(pinCode)
    }

    fun getComplaintUnderAging( productId: String?,
                                   cs: String?,
                                   newDop: String?,
                                   serviceLocation: String?,
                                   psd: String?) {

        if( validateData(validateProductId(productId)) &&
            validateData(validatePrimarySaleDate(psd)) &&
            validateData(validateCalculationSource(cs)) &&
            validateData(validateDop(newDop)) &&
            validateData(validateLocation(serviceLocation)))
        {
           apiCall()?.getCheckUnderAgingComplaintCall(productId, cs, newDop, serviceLocation, psd)
        }

    }

    fun getBomMater(modelId: String?,partcode: String?){
        if(validateData(validateModelId(modelId)) && validateData(validatePartCode(partcode))){
            apiCall()?.getBomPartQty(modelId,partcode)

        }

    }

    fun getValidateSerialNo(serialNo:String?,calculationSource:String?){
        if(validateData(validateSerialNo(serialNo,calculationSource))){
            apiCall()?.getSerialNoModelValidation(serialNo!!)
        }
    }

    fun getValidateSerialNoWithZ(serialNo:String?="",calculationSource:String?){
        if(validateData(validateSerialNo(serialNo,calculationSource))){
            apiCall()?.serialNoStartWithZValidation(serialNo!!)

        }
    }

    fun upiGenerateQRFromLink(jobNo: String?,cusId:String?,amount:String?,contactNo:String?,baseUrl:String?=null){

        if(validateData(validateJobNo(jobNo)) &&
            validateData(validateCustomerID(jobNo))&&
            validateData(validateAmount(amount)) && validateData(validateContactNo(contactNo))
            ){

            val json = DataSingletonJson.getInstance().saveArray
            apiCall(baseUrl)?.paymentDetails2(jobNo,amount,cusId,contactNo,json)

        }

    }

    private fun validateData(result: ValidationResult): Boolean {

        if (result is ValidationResult.Invalid) {
            showError(result.message)
            return false
        }

        return true
    }



}