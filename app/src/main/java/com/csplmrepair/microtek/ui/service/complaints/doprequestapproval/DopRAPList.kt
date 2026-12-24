package com.csplmrepair.microtek.ui.service.complaints.doprequestapproval

import android.app.ProgressDialog
import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.data.model.OptimizedComplaintMasterModel
import com.csplmrepair.microtek.databinding.ActivityRplcomplaintsBinding
import com.csplmrepair.microtek.ui.base.BaseActivity
import com.csplmrepair.microtek.ui.utils.Constant
import com.csplmrepair.microtek.ui.utils.SharedPrefs
import com.csplmrepair.microtek.ui.utils.Utils


/* RAP => RequestApprovalPending */

class DopRAPList : BaseActivity<ActivityRplcomplaintsBinding, DopRAPViewModel>() {

    private lateinit var binding: ActivityRplcomplaintsBinding
    private lateinit var rplApprovedAdapter: DopRAPAdaptor
    private lateinit var viewModel: DopRAPViewModel
    private val rplApprovedList = mutableListOf<OptimizedComplaintMasterModel>()
    private lateinit var progressDialog: ProgressDialog
    private lateinit var sharedPrefs: SharedPrefs


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

//        binding = ActivityRplcomplaintsBinding.inflate(layoutInflater)
//        setContentView(binding.root)

        setStatusAndNavigation(bind.main)
         binding = bind

        initToolbar()
        initComponents()
        setupRecyclerView()
        observeViewModel()
        fetchApprovedComplaints()
    }

    override fun getViewModel(): DopRAPViewModel {
      return ViewModelProvider(this)[DopRAPViewModel::class.java]
    }

    override fun getViewBinding(): ActivityRplcomplaintsBinding {
        return ActivityRplcomplaintsBinding.inflate(layoutInflater)
    }

    private fun fetchApprovedComplaints() {
        val engId = sharedPrefs.engId.orEmpty()
        viewModel.rplApprovedList(engId)
    }

    private fun observeViewModel() {
        viewModel.getRplApprovedLiveData().observe(this) { list ->
            val filteredList = list.filter { it.getRepairStatus() == Constant.REPLACEMENT_APPROVED_COMPLAINT }
            rplApprovedList.clear()
            rplApprovedList.addAll(filteredList)
           // rplApprovedAdapter.updateData(rplApprovedList)
            rplApprovedAdapter = DopRAPAdaptor(rplApprovedList as ArrayList<OptimizedComplaintMasterModel>,this,Constant.RPL)
            rplApprovedAdapter.setViewType(DopRAPAdaptor.CancelationView.DOP_REQUEST_APPROVAL_PENDING)
            binding.recyclerView.apply {
                //layoutManager = LinearLayoutManager(this@RPLApproved)
                adapter = rplApprovedAdapter
            }
        }

        viewModel.errorLiveData.observe(this) { message ->
            showToast(message)
        }

        viewModel.loaderLiveData.observe(this) { isLoading ->
            toggleLoading(isLoading)
        }
    }

    private fun toggleLoading(isLoading: Boolean) {
        if (isLoading) progressDialog.show() else progressDialog.dismiss()
    }

    private fun showToast(message: String?) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun setupRecyclerView() {
        val list =rplApprovedList as ArrayList<OptimizedComplaintMasterModel>
        rplApprovedAdapter = DopRAPAdaptor(list,this,Constant.RPL)
        binding.recyclerView.apply {
            //layoutManager = LinearLayoutManager(this@RPLApproved)
            adapter = rplApprovedAdapter
        }
    }

    private fun initComponents() {
        viewModel = vm
        sharedPrefs = SharedPrefs(this)

        progressDialog = ProgressDialog(this).apply {
            setMessage(getString(R.string.please_wait))
            isIndeterminate = true
            setCancelable(false)
        }
    }

    private fun initToolbar() {
        with(window) {
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            statusBarColor = Color.parseColor("#173584")
        }
        with(binding.indlude) {
            toolbarBack.setOnClickListener { onBackPressed() }
            toolbarTitle.text = getString(R.string.rpl_comp)
        }
    }

    override fun onResume() {
        super.onResume()
        Utils.checkSimValidation(this, sharedPrefs)
    }
}



