package com.csplmrepair.microtek.ui.service.shared.telephonicresolved.presenter

import com.csplmrepair.microtek.data.model.AttendanceStatusResponse

sealed class TelephonicDataConst {
    data class Result(val data: List<AttendanceStatusResponse>) : TelephonicDataConst()
}
