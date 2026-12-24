package com.csplmrepair.microtek.domain.usecase

import com.csplmrepair.microtek.data.model.CityStateModel
import com.csplmrepair.microtek.data.model.RegisterUserModel
import com.csplmrepair.microtek.data.model.SaveModel
import com.csplmrepair.microtek.domain.repository.CommonRepositories

class RegisterUserUseCase(val repository: CommonRepositories) {

    suspend fun getRegisterCustomerDetail(number:String,): Result<List<RegisterUserModel?>?>{
        return repository.getRegisterCustomerDetail(number)
    }

    suspend fun getCustomerLocation(pinCode:String,): Result<List<CityStateModel?>?>{
        return repository.getCustomerLocation(pinCode)
    }

    suspend fun saveCustomerDetail(): Result<List<SaveModel?>?> {
        return repository.saveCustomerDetail()
    }

}