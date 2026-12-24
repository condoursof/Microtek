package com.csplmrepair.microtek.data.remote.metremote

import com.csplmrepair.microtek.data.model.MetDataModels
import com.csplmrepair.microtek.data.retrofit.client.ApiClient


class TestMethodMetRemoteDataImp : TestMethodMetRemote {
    override suspend fun getDetails(jobNo: String): Result<Unit> {
        val model:List<MetDataModels> = ApiClient.getApiCall().getMetDataDetail(jobNo) as List<MetDataModels>
        return if (model.isNotEmpty()) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("Failed to fetch details"))
        }
    }
}