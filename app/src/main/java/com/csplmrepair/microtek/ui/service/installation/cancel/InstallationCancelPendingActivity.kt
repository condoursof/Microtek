package com.csplmrepair.microtek.ui.service.installation.cancel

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
import com.csplmrepair.microtek.ui.service.complaints.doprequestapproval.DopRAPAdaptor
import com.csplmrepair.microtek.ui.utils.Constant
import com.csplmrepair.microtek.ui.utils.SharedPrefs
import com.csplmrepair.microtek.ui.utils.Utils

class InstallationCancelPendingActivity : BaseActivity<ActivityRplcomplaintsBinding, InstallCancelPendingVM>() {

    private lateinit var binding: ActivityRplcomplaintsBinding
    private lateinit var rplApprovedAdapter: DopRAPAdaptor
    private lateinit var viewModel: InstallCancelPendingVM
    private val rplApprovedList = mutableListOf<OptimizedComplaintMasterModel>()
    private lateinit var progressDialog: ProgressDialog
    private lateinit var sharedPrefs: SharedPrefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStatusAndNavigation(bind.main)
        binding = bind

        initToolbar()
        initComponents()
        setupRecyclerView()
        observeViewModel()
        fetchApprovedComplaints()
    }

    override fun getViewModel(): InstallCancelPendingVM = ViewModelProvider(this)[InstallCancelPendingVM::class.java]

    override fun getViewBinding(): ActivityRplcomplaintsBinding = ActivityRplcomplaintsBinding.inflate(layoutInflater)

    private fun fetchApprovedComplaints() {
        val engId = sharedPrefs.engId.orEmpty()
        viewModel.rplApprovedList(engId)
    }

    private fun observeViewModel() {
        viewModel.getRplApprovedLiveData().observe(this) { list ->
            val filteredList = list.filter { it.getRepairStatus() == Constant.CANCEL_PENDING_INSALLATION }
            rplApprovedList.clear()
            rplApprovedList.addAll(filteredList)
           // rplApprovedAdapter.updateData(rplApprovedList)
            rplApprovedAdapter = DopRAPAdaptor(
                rplApprovedList as ArrayList<OptimizedComplaintMasterModel>,
                this,
                "cancelInstallation"
            )
            rplApprovedAdapter.setViewType(DopRAPAdaptor.CancelationView.INSTALLATION_CANCEL)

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
        rplApprovedAdapter = DopRAPAdaptor(list, this, "cancelInstallation")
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
            toolbarTitle.text = getString(R.string.cancel_pending_install)
        }
    }

    override fun onResume() {
        super.onResume()
        Utils.checkSimValidation(this, sharedPrefs)
    }
}