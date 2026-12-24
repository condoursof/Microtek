package com.csplmrepair.microtek.ui.service.complaints.pending.addon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.csplmrepair.microtek.data.imp.CommonRepositoryImp
import com.csplmrepair.microtek.domain.usecase.TelephonicUseCase
import com.csplmrepair.microtek.ui.service.shared.telephonicresolved.presenter.TelephonicViewModel

class AddOnVMFactory(private val useCase: CommonRepositoryImp) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddOnViewModel::class.java)) {
            return AddOnViewModel(useCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
