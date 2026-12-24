package com.csplmrepair.microtek.domain.usecase

import androidx.lifecycle.LiveData
import com.csplmrepair.microtek.data.model.DuplicationSerialNoModel
import com.csplmrepair.microtek.data.model.GstDTO
import com.csplmrepair.microtek.data.model.ImageDetailModel
import com.csplmrepair.microtek.data.model.ImgResponse
import com.csplmrepair.microtek.data.model.SNoWithZValidationModel
import com.csplmrepair.microtek.data.model.SaveModel
import com.csplmrepair.microtek.domain.repository.CommonRepositories

open class SerialValidationUseCase(val repository: CommonRepositories){

    fun saveOtherImagesOfSerialNo(): Result<List<ImgResponse?>> {
       return repository.saveOtherImagesOfSerialNo()
    }

    fun saveImagesOfSerialNo(): Result<List<ImgResponse?>> {
       return repository.saveImagesOfSerialNo()
    }

    fun saveDop(): Result<List<SaveModel?>> {
       return repository.saveDop()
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


}