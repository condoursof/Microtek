package com.csplmrepair.microtek.ui.service.complaints.pending.addon.part

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.csplmrepair.microtek.domain.usecase.PartEstUseCase

class PartEstVMFactory(private val useCase: PartEstUseCase) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PartEstimationVM::class.java)) {
            return PartEstimationVM(useCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
