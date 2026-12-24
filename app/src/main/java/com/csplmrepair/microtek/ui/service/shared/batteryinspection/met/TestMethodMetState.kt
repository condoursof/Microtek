package com.csplmrepair.microtek.ui.service.shared.batteryinspection.met

import com.csplmrepair.microtek.data.model.MetDataModels

data class TestMethodMetState(var isLoading: Boolean = false, var error: String? = null, var data: List<MetDataModels> = listOf())