package com.csplmrepair.microtek.ui.service.complaints.pending.inverter.optimize

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.databinding.FragmentInverterRepairBinding
import org.apache.commons.lang3.ObjectUtils.Null

class InverterRepair : Fragment() {

    companion object {
        fun newInstance() = InverterRepair()
    }

    private lateinit var binding: FragmentInverterRepairBinding

    private  var viewModel: RepairVM? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        if(requireActivity() is Repair){ viewModel = (requireActivity() as Repair).viewModel }
        binding = FragmentInverterRepairBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initComponent()
        initListener()
        initObserver()
    }

    private fun initComponent(){
        binding.refreshLayout.isEnabled = false
        binding.includeRepair.includeJobDetail.includeToolbar.toolbarTitle.text = getString(R.string.inverter_repair)

    }

    private fun initListener(){
        binding.includeRepair.includeJobDetail.customerDetailsContain.setOnLongClickListener {  binding.refreshLayout.isEnabled = true; true }

    }

    private fun initObserver(){

     /* viewModel?.messageLiveData?.observe(requireActivity()){ message -> showToast(message) }
        viewModel?.errorLiveData?.observe(requireActivity()){ message -> showToast(message) }
        viewModel?.loaderLiveData?.observe(requireActivity()){ mBoolean -> startLoader(mBoolean) }*/

    }

    private fun startLoader(b: Boolean){

    }

    private fun showToast(info: String){
        binding.refreshLayout.isRefreshing = false
        binding.refreshLayout.isEnabled = false
        Toast.makeText(requireActivity(), info, Toast.LENGTH_SHORT).show()
    }

}