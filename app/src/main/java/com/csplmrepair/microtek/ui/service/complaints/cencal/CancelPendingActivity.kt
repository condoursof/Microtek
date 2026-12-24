package com.csplmrepair.microtek.ui.service.complaints.cencal

import android.app.ProgressDialog
import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.data.model.OptimizedComplaintMasterModel
import com.csplmrepair.microtek.databinding.ActivityRplcomplaintsBinding
import com.csplmrepair.microtek.ui.base.BaseActivity
import com.csplmrepair.microtek.ui.service.complaints.doprequestapproval.DopRAPAdaptor
import com.csplmrepair.microtek.ui.utils.Constant
import com.csplmrepair.microtek.ui.utils.SharedPrefs
import com.csplmrepair.microtek.ui.utils.Utils


class CancelPendingActivity : BaseActivity<ActivityRplcomplaintsBinding,CancelPendingViewModel>() {

    private lateinit var binding: ActivityRplcomplaintsBinding
    private lateinit var rplApprovedAdapter: DopRAPAdaptor
    private lateinit var viewModel: CancelPendingViewModel
    private val rplApprovedList = mutableListOf<OptimizedComplaintMasterModel>()
    private lateinit var progressDialog: ProgressDialog
    private lateinit var sharedPrefs: SharedPrefs
    private lateinit var cancelReason:String;
    private lateinit var cancelId:String;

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

    override fun getViewModel(): CancelPendingViewModel = ViewModelProvider(this)[CancelPendingViewModel::class.java]

    override fun getViewBinding(): ActivityRplcomplaintsBinding  = ActivityRplcomplaintsBinding.inflate(layoutInflater)

    private fun fetchApprovedComplaints() {
        val engId = sharedPrefs.engId.orEmpty()
        viewModel.rplApprovedList(engId)

    }

    private fun observeViewModel() {
        viewModel.getRplApprovedLiveData().observe(this) { list ->
            val filteredList = list.filter { it.getRepairStatus() == Constant.CANCEL_PENDING_COMPLAINT }
            rplApprovedList.clear()
            rplApprovedList.addAll(filteredList)
           // rplApprovedAdapter.updateData(rplApprovedList)
            rplApprovedAdapter = DopRAPAdaptor(rplApprovedList as ArrayList<OptimizedComplaintMasterModel>,this,"cancelPending")
            rplApprovedAdapter.setViewType(DopRAPAdaptor.CancelationView.CANCEL_PENDING_COMPLAINT)
            rplApprovedAdapter.setOnCancelItemListener(object : DopRAPAdaptor.CancelItemListener{
                override fun resendLinkListener(jobNo: String) {
                    viewModel.cancelComplaint(jobNo)
                }
            })
            binding.recyclerView.apply {
                //layoutManager = LinearLayoutManager(this@RPLApproved)
                adapter = rplApprovedAdapter
            }

          //  cancelId = list[0].getCancelReason()
        //    viewModel.getCancelReason()

        }

        viewModel.cancelLinkLiveData.observe(this) { model->
            if(model.isNotEmpty()){
                if(model[0].err_msg!=null){
                    Toast.makeText(this,model[0].err_msg, Toast.LENGTH_SHORT).show()
                }else if(model[0].status!=null){
                    Toast.makeText(this, "status= "+model[0].status, Toast.LENGTH_SHORT).show()
                }else{
                    Toast.makeText(this, "Msg has sent, Please check, your msg", Toast.LENGTH_SHORT).show()
                }
            }else{
                Toast.makeText(this, "Empty Response Please Try Again", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorLiveData.observe(this) { message ->
            showToast(message)
        }

        viewModel.loaderLiveData.observe(this) { isLoading ->
            toggleLoading(isLoading)
        }

        viewModel.cancelReasonLiveData.observe(this, Observer { list ->
            if(list.isNotEmpty()){

              for(i in 0 until list.size){
                  if(list.get(i).id.equals(cancelId)){
                      cancelReason =list.get(i).name
                  }
              }
            }
        })
    }

    private fun toggleLoading(isLoading: Boolean) {
        if (isLoading) progressDialog.show() else progressDialog.dismiss()
    }

    private fun showToast(message: String?) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun setupRecyclerView() {
        val list =rplApprovedList as ArrayList<OptimizedComplaintMasterModel>
        rplApprovedAdapter = DopRAPAdaptor(list,this,"cancelPending")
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
            toolbarTitle.text = getString(R.string.cancel_pending_comp)
        }
    }

    override fun onResume() {
        super.onResume()
        Utils.checkSimValidation(this, sharedPrefs)
    }
}



