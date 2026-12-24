package com.csplmrepair.microtek.domain.usecase

import com.csplmrepair.microtek.data.imp.CommonRepositoryImp
import com.csplmrepair.microtek.data.model.BatterySaveModel
import com.csplmrepair.microtek.data.model.BomPartQtyModel
import com.csplmrepair.microtek.data.model.InventorStockModel
import com.csplmrepair.microtek.data.model.JobDetailModel
import com.csplmrepair.microtek.data.model.JobDetailResponse
import com.csplmrepair.microtek.data.model.JobSaveResponse
import com.csplmrepair.microtek.data.model.QuotationPartDiscountItem
import com.csplmrepair.microtek.domain.repository.CommonRepositories
import retrofit2.Call

class PartEstUseCase(val repository: CommonRepositories) {

    suspend fun getJobDetails(job: String): Result<List<JobDetailResponse>> {
        return repository.getJobDetails(job)
    }

    suspend fun getInventoryStock(engId: String?, modelId: String?, jobNo: String?, serialNo: String?): Result<List<InventorStockModel>> {
        return repository.getInventoryStock(engId,modelId,jobNo,serialNo)
    }

    suspend fun savePartEstimation(): Result<List<JobSaveResponse?>?> {
        return repository.savePartEstimation()
    }

    suspend fun bomMaster(model:String, parCode: String):Result<List<BomPartQtyModel?>?> {
        return repository.bomMaster(model,parCode)
    }

    suspend fun getPartDiscount(): Result<List<QuotationPartDiscountItem>> {
        return repository.getPartDiscount()
    }


}