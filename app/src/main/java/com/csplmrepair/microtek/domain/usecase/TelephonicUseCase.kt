package com.csplmrepair.microtek.domain.usecase


import com.csplmrepair.microtek.data.model.AttendanceStatusResponse
import com.csplmrepair.microtek.domain.repository.CommonRepositories

class TelephonicUseCase(val telephonicRepository: CommonRepositories) {
    suspend fun checkAttendanceStatus(engId:String, currentDate: String):List<AttendanceStatusResponse>{
      return  telephonicRepository.checkAttendanceStatus(engId,currentDate)
    }

}