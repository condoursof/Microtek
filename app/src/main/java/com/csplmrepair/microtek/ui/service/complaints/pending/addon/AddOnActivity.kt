package com.csplmrepair.microtek.ui.service.complaints.pending.addon

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.csplmrepair.microtek.ui.base.BaseActivity
import com.csplmrepair.microtek.data.imp.CommonRepositoryImp
import com.csplmrepair.microtek.data.model.JobDetailResponse
import com.csplmrepair.microtek.data.model.SaveCallTypeResp
import com.csplmrepair.microtek.databinding.ActivityAddOnBinding
import com.csplmrepair.microtek.ui.service.complaints.pending.addon.AddOnAdapter.ItemClickedListener
import com.csplmrepair.microtek.ui.utils.NotifyUserUtils
import com.csplmrepair.microtek.ui.utils.SharedPrefs
import com.csplmrepair.microtek.ui.utils.Utils
import com.csplmrepair.microtek.ui.utils.editviews.EditAlert
import com.csplmrepair.microtek.ui.utils.editviews.EditCustomer
import com.csplmrepair.microtek.ui.utils.editviews.UpdatesAlertBox

class AddOnActivity : BaseActivity<ActivityAddOnBinding,AddOnViewModel>() , EditAlert.EditListener {

    private lateinit var jobNo: String
    private lateinit var engId: String
    private lateinit var repairStatus: String
    private var sharedPrefs: SharedPrefs? = null
    private  var jobDetailModel: JobDetailResponse? = null

    override fun getViewModel(): AddOnViewModel = ViewModelProvider(this,AddOnVMFactory(CommonRepositoryImp()))[AddOnViewModel::class.java]

    override fun getViewBinding(): ActivityAddOnBinding  = ActivityAddOnBinding.inflate(layoutInflater)
    private lateinit var pd:ProgressDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStatusAndNavigation(bind.main)

        initComponent()
        initObserver()
        callAPI()

    }

    private fun callAPI(){

    }

    private fun initAdaptor() {
        val isValidSerial = jobDetailModel?.allowSerialChange
        bind.addOnRv.layoutManager = GridLayoutManager(this,2)
        val list = vm.getAddOnList(jobDetailModel?.warrantyStatus,jobDetailModel?.serialNo)
        paymentDone = isPaymentDone();
        val adapter =  AddOnAdapter(jobNo,list,isValidSerial,engId,allowed,paymentDone)
        adapter.setOnCancelItemClickListener(object : ItemClickedListener{
            override fun onItemClick() {
                if(repairStatus=="2" && jobDetailModel?.callFor.equals("Repair") ){

                    oldDialogBox()

                }else{
                    val res = "You are  not allowed to update the call type...Update is allowed only for first time complaint is assigned."
                    NotifyUserUtils.showResponse(res, this@AddOnActivity)
                }
        } })

        bind.addOnRv.adapter = adapter
    }


      private fun isPaymentDone(): Boolean {
          if(vm.isPaymentBuild()){
              jobDetailModel.let {
                  if(it==null) return false
                  it.hdfcOrderPayFlag.let {
                      if(it==null) return false
                      if(it=="false"){
                          return false
                      }
                      return true
                  }
              }
          }

          return false
      }


    private fun oldDialogBox() {

        val bundle = Bundle().apply {
            putString("doc_no", jobNo)
            putString("customer_id", jobDetailModel?.custId)
            putString("type", "Job")
            putString("eid", engId)
            putString("EDIT_TO", EditCustomer.CALL_TYPE.name)
            putString("old", jobDetailModel?.callFor)
            putString("wty", jobDetailModel?.warrantyStatus)
        }

        val addressEditAlert1 = EditAlert().apply {
            setEditListener(this@AddOnActivity) // adjust context
            arguments = bundle
        }

        addressEditAlert1.show(fragmentManager, "")
    }

    private var allowed= false
    private var paymentDone= false

    private fun initObserver() {

         vm.paymentStatusDetail.observe(this) {
             if(it?.paymentStatus == "CHARGED"){
                 paymentDone =true;
             }

         }

        vm.serialWithZLiveData.observe(this) {
            it.let {
                if(it?.allowed_serial_flag=="Y"){
                    allowed = true
                }
                initAdaptor()
            }
         }

          vm.saveCallTypeLiveData.observe(
            this){ callTypeList: SaveCallTypeResp? ->
              if (callTypeList != null) {
                  if(callTypeList.status=="1"){
                      setResult(RESULT_OK, Intent())
                      finish()
                  }
                  Toast.makeText(this, callTypeList.msg, Toast.LENGTH_SHORT).show()
              }
          }

        vm.addOnLiveData.observe(this){ addOnModel->
            addOnModel.jobDetailModel.let { jobDetailModel->
               bind.viewmodel = jobDetailModel
               this.jobDetailModel = jobDetailModel

               if(jobDetailModel?.serialNo?.startsWith("Z") == true || jobDetailModel?.serialNo?.startsWith("z") == true){
                   vm.validateSerialNoWithZ(jobDetailModel.serialNo!!)
               }else{
                   initAdaptor()
               }

              // vm.checkPaymentStatus(jobNo)

           }
        }


        vm.loaderLiveData.observe(this){
            if(it) pd.show()
            else pd.dismiss()
        }

        vm.messageLiveData.observe(this) { it-> Toast.makeText(this, it, Toast.LENGTH_SHORT).show()  }
        vm.errorLiveData.observe(this) { error-> Toast.makeText(this, error, Toast.LENGTH_SHORT).show() }

    }

    private fun initComponent() {
        sharedPrefs = SharedPrefs(this)
        pd = ProgressDialog(this)
        pd.setMessage("Please wait...")
        pd.setCancelable(false)
        pd.setIndeterminate(false)

        jobNo = intent.extras?.getString("jobNo","").let { if(it.isNullOrEmpty()){ "" }
            else{
               setToolBar("Add On{ $it }", bind.include.toolbarTitle, bind.include.toolbarBack)
               vm.getJobDetail(it)
               it
            }

        }

        engId = intent.extras?.getString("engId","")!!
        repairStatus = intent.extras?.getString("repair_status","")!!


    }

    fun getAllCallType(){
        vm.getAllCallTypeDetail()

    }

    fun updateCallType(newCallType:String,latitude: String,logitude: String,address: String){
        vm.updateCallType(jobNo,newCallType,engId,latitude,logitude,address,repairStatus,jobDetailModel?.callFor!!)
    }

    override fun updated(new_address: String?, type: EditCustomer?) {

    }

    override fun onResume() {
        super.onResume()
        Utils.checkSimValidation(this, sharedPrefs)
    }

}