package com.csplmrepair.microtek.ui.service.complaints.pending.inverter.optimize

import android.os.Bundle
import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.ui.base.activity.BaseVMV2
import com.csplmrepair.microtek.data.imp.CommonRepositoryImp
import com.csplmrepair.microtek.databinding.ActivityRepairBinding
import com.csplmrepair.microtek.domain.usecase.RepairUseCase


class Repair : BaseVMV2<ActivityRepairBinding, RepairVM>(ActivityRepairBinding::inflate, RepairVM::class,{RepairVM(RepairUseCase(CommonRepositoryImp()));})
 {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initComponent()

    }

    private fun initComponent(){
        supportFragmentManager.beginTransaction()
            .replace(R.id.main, InverterRepair.newInstance())
            .commitNow()

    }



 }

