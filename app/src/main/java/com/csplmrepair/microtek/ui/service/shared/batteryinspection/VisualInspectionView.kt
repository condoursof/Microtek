package com.csplmrepair.microtek.ui.service.shared.batteryinspection

import android.app.ProgressDialog
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.ui.base.BaseActivity
import com.csplmrepair.microtek.data.model.ChargingModel
import com.csplmrepair.microtek.data.model.CharingBeforeAfterModel
import com.csplmrepair.microtek.data.model.FinalReadingDetails
import com.csplmrepair.microtek.data.model.InitialReadingDetails
import com.csplmrepair.microtek.data.retrofit.client.ApiClient
import com.csplmrepair.microtek.databinding.ActivityBatteryChargingViewBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class VisualInspectionView : BaseActivity<ActivityBatteryChargingViewBinding, VisualInspectionVM>() {

    private lateinit var binding: ActivityBatteryChargingViewBinding
    private lateinit var chargingModel: ChargingModel
    private lateinit var job_no:String
    private lateinit var jobType:String
    private lateinit var pd: ProgressDialog
    private lateinit var viewModel: VisualInspectionVM

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStatusAndNavigation(bind.rel)
        binding = bind
        viewModel = vm

        pd = ProgressDialog(this)
        pd.setMessage("Please wait...")
        pd.setCancelable(false)
        pd.setIndeterminate(false)

        job_no = intent.getStringExtra("job_no").toString()
        jobType = intent.getStringExtra("job_type").toString()

        if (intent.getStringExtra("btn").equals("starting", ignoreCase = true)) {
            initToolbar("Battery Inspection Details")
            binding.batteryInspLayout.visibility = View.VISIBLE
            binding.batteryAfterReLayout.visibility = View.GONE

            if(getString(R.string.jobTypeLithium) == jobType){
                binding.editSg1Lty.visibility = View.GONE
                binding.editSg2Lty.visibility = View.GONE
                binding.editSg3Lty.visibility = View.GONE
                binding.editSg4Lty.visibility = View.GONE
                binding.editSg5Lty.visibility = View.GONE
                binding.editSg6Lty.visibility = View.GONE
            }
        }
        else {
            initToolbar("Readings After Recharging")
            binding.batteryAfterReLayout.visibility = View.VISIBLE
            binding.batteryInspLayout.visibility = View.GONE

            if(getString(R.string.jobTypeLithium) == jobType){
                binding.editSg1ALty.visibility = View.GONE
                binding.editSg2ALty.visibility = View.GONE
                binding.editSg3ALty.visibility = View.GONE
                binding.editSg4ALty.visibility = View.GONE
                binding.editSg5ALty.visibility = View.GONE
                binding.editSg6ALty.visibility = View.GONE
            }
        }

        getBeforeAfterCharging()

        binding.root
    }

    override fun getViewModel(): VisualInspectionVM {
        return ViewModelProvider(this)[VisualInspectionVM::class.java]
    }

    override fun getViewBinding(): ActivityBatteryChargingViewBinding {
        return DataBindingUtil.setContentView(this, R.layout.activity_battery_charging_view)
    }

    private fun initToolbar(batteryBeforeCharging: String) {
        val window = window
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = Color.parseColor("#173584")
        binding.toolbar.toolbarTitle.text = batteryBeforeCharging
        binding.toolbar.toolbarBack.setOnClickListener { onBackPressed() }
    }

    fun getBeforeAfterCharging(){

        pd.show()

        ApiClient.getApiCall().getChargingDetail(job_no)
            .enqueue(object : Callback<List<CharingBeforeAfterModel?>?> {
                override fun onResponse(call: Call<List<CharingBeforeAfterModel?>?>, response: Response<List<CharingBeforeAfterModel?>?>) {

                pd.dismiss()
                    if(response.body()!=null && response.body()?.get(0)!=null){

                         var finalReadingDetails  = FinalReadingDetails();
                         var initialReadingDetails  = InitialReadingDetails();

                        if(response.body()?.get(0)?.finalreadingdetails?.size!! == 1){
                            finalReadingDetails = response.body()?.get(0)?.finalreadingdetails!!.get(0);
                        }else{
                            finalReadingDetails.emptyModel();
                        }
                        if(response.body()?.get(0)?.initialreadingdetails?.size!! == 1){
                            initialReadingDetails = response.body()?.get(0)?.initialreadingdetails!!.get(0);
                        }else{
                            initialReadingDetails.emptyModel()

                        }
                        chargingModel = ChargingModel(initialReadingDetails, finalReadingDetails);
                        binding.data=chargingModel;

                        if(initialReadingDetails.met_status == "MET"){
                            binding.ocvLty.visibility = View.GONE
                            binding.tocLty.visibility = View.GONE
                            binding.ocv1Lty.visibility = View.GONE
                        }
                    }
                }

                override fun onFailure(
                    call: Call<List<CharingBeforeAfterModel?>?>,
                    throwable: Throwable
                ) {
                    pd.dismiss()
                }
            })
    }


}