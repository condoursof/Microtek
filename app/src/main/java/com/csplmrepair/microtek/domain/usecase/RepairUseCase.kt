package com.csplmrepair.microtek.domain.usecase

import com.csplmrepair.microtek.data.model.JobDetailModel
import com.csplmrepair.microtek.data.model.PartnerTypeModel
import com.csplmrepair.microtek.data.model.PhysicalConditionModel
import com.csplmrepair.microtek.data.model.RepairStatusModel
import com.csplmrepair.microtek.domain.repository.CommonRepositories

class RepairUseCase(val repositories: CommonRepositories) {

    suspend fun getJobDetail(job:String?): List<JobDetailModel?>?{
        return repositories.getJobDetail(job)
    }
    suspend fun getPartnerTypeCall(pinCode:String?): List<PartnerTypeModel?>?{
        return repositories.getPartnerTypeCall(pinCode)
    }
    suspend fun getRepairStatusCall(repair:String?): List<RepairStatusModel?>?{
        return repositories.getRepairStatusCall(repair)
    }

    suspend fun physConditionInvCall(): List<PhysicalConditionModel?>?{
        return repositories.physConditionInvCall()
    }

    suspend fun getCustomerLocation(pinCode: String): List<com.csplmrepair.microtek.data.model.CityStateModel?>? {
        val res = repositories.getCustomerLocation(pinCode)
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
        val res = repositories.updateCustomerPincode(type, docNo, customerId, newPincode,  eid, latitude, longitude, locationAddress)
        return if (res.isSuccess) res.getOrNull() else null
    }

}