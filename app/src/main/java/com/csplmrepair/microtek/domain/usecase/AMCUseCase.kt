package com.csplmrepair.microtek.domain.usecase

import com.csplmrepair.microtek.data.model.BankNameModel
import com.csplmrepair.microtek.data.model.GstDTO
import com.csplmrepair.microtek.domain.repository.CommonRepositories

class AMCUseCase(val repository: CommonRepositories) {


    fun getBankNameList(): List<BankNameModel?> {
        return repository.getBankNameList()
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

        if (res.isSuccess) return res.getOrNull()

        return null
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
        val res = repository.updateCustomerPincode(type, docNo, customerId, newPincode,  eid, latitude, longitude, locationAddress)
        return if (res.isSuccess) res.getOrNull() else null
    }
}