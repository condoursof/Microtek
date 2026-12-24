package com.csplmrepair.microtek.domain.usecase

import com.csplmrepair.microtek.data.model.BankNameModel
import com.csplmrepair.microtek.data.model.EngStockDTO
import com.csplmrepair.microtek.data.model.GstDTO
import com.csplmrepair.microtek.data.model.InventorStockModel
import com.csplmrepair.microtek.data.model.ReceiveCustomerFaultyModel
import com.csplmrepair.microtek.domain.repository.CommonRepositories
import kotlinx.coroutines.runBlocking

class PendingInvtUseCase(val repository: CommonRepositories) {

    fun getBankNameList(): List<BankNameModel?> {
        return repository.getBankNameList()
    }

    fun getReceiveCustomerFaulty(partCode: String): List<ReceiveCustomerFaultyModel?> {
        return repository.getReceiveCustomerFaulty(partCode)
    }

     fun getInventoryStockJ(engId: String?, modelId: String?, jobNo: String?, serialNo: String?): List<InventorStockModel> {

         val result= repository.getInventoryStockJ(engId,modelId,jobNo,serialNo)
         if(result.isSuccess){
             return result.getOrDefault(emptyList())
         }
         return mutableListOf(InventorStockModel(partname = "Failed:"+result.exceptionOrNull()?.message))

      //  return repository.getInventoryStock(engId,modelId,jobNo,serialNo)
    }

    fun getEngWiseInventoryStock(engId: String?): List<InventorStockModel>{
        val result= repository.getEngWiseInventoryStockJ(engId)
        if(result.isSuccess){
            return result.getOrDefault(emptyList())
        }
        return mutableListOf(InventorStockModel(partname = "Failed:"+result.exceptionOrNull()?.message))
    }

    fun getEngStock(engId: String?): List<EngStockDTO> {

        val result= repository.getEngStock(engId)
        if(result.isSuccess){
            return result.getOrDefault(emptyList())
        }
        return mutableListOf(EngStockDTO(_partname = "Failed:"+result.exceptionOrNull()?.message))


    }

    fun validateGST(gstNo: String): GstDTO? {

        try {
            val  result= repository.validateGST(gstNo)
            return result.getOrDefault(GstDTO(msgg = "GSTFailed: ${result.exceptionOrNull()?.message}"))

        }catch (e: Exception){
            return GstDTO(msgg = "GSTException: ${e.message}")
        }

        return null
    }

     fun getCustomerLocation(pinCode: String): List<com.csplmrepair.microtek.data.model.CityStateModel?>? {
        val res = repository.getCustomerLocation(pinCode)
        return if (res.isSuccess) res.getOrNull() else null
    }


    fun updateCustomerPincode(
        type: String?,
        docNo: String?,
        customerId: String?,
        newPincode: String?,
        eid: String?,
        latitude: String?,
        longitude: String?,
        locationAddress: String?
    ): List<com.csplmrepair.microtek.data.model.SaveCompResp>? {
        val res = repository.updateCustomerPincode(type, docNo, customerId, newPincode, eid, latitude, longitude, locationAddress)
        return if (res.isSuccess) res.getOrNull() else null
    }

}