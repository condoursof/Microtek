package com.csplmrepair.microtek.ui.service.shared.telephonicresolved.presenter


import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.AdapterView.OnItemSelectedListener
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.csplmrepair.microtek.ui.service.complaints.pending.batteryRepair.BatteryRepairEdit
import com.csplmrepair.microtek.ui.service.complaints.pending.inverter.PendingEdit
import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.ui.base.BaseActivity
import com.csplmrepair.microtek.data.imp.CommonRepositoryImp
import com.csplmrepair.microtek.databinding.ActivityTelephonicResolvedBinding
import com.csplmrepair.microtek.domain.usecase.TelephonicUseCase
import com.csplmrepair.microtek.data.model.ComplaintMasterModel
import com.csplmrepair.microtek.data.model.FieldSolutionModel
import com.csplmrepair.microtek.data.model.ProblemObserverModel
import com.csplmrepair.microtek.ui.utils.service.GPSTracker
import com.csplmrepair.microtek.ui.utils.Constant
import com.csplmrepair.microtek.ui.utils.DataSingleton
import com.csplmrepair.microtek.ui.utils.NetUtils
import com.csplmrepair.microtek.ui.utils.SharedPrefs
import com.csplmrepair.microtek.ui.utils.Utils
import com.csplmrepair.microtek.ui.utils.Validate
import com.google.android.gms.common.ConnectionResult
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class TelephonicResolved : BaseActivity<ActivityTelephonicResolvedBinding, TelephonicViewModel>(), GPSTracker.GPSTrackerListener {

    private lateinit var versionName: String

    private lateinit var binding: ActivityTelephonicResolvedBinding

    private var jobNO =""

    private var btrJobFlag = false

    private lateinit var gpsTracker: GPSTracker

    private lateinit var viewModel: TelephonicViewModel

    private lateinit var complaintMasterModel: ComplaintMasterModel

    private val problemObserverList = ArrayList<ProblemObserverModel>()

    private val fieldSolutionList = ArrayList<FieldSolutionModel>()

    private lateinit var sharedPrefs: SharedPrefs

    private var pd: ProgressDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        setStatusAndNavigation(bind.main)
        binding = bind


        packageManager.getPackageInfo(packageName, 0).let {
            versionName = it.versionName!!
        }

        initComponent()
        initObserver()
        initSelectedItem()
        initListener()

    }

    override fun getViewModel(): TelephonicViewModel {
      val factory = TelephonicViewModelFactory(TelephonicUseCase(CommonRepositoryImp()))
      return ViewModelProvider(this, factory)[TelephonicViewModel::class.java]
    }

    override fun getViewBinding(): ActivityTelephonicResolvedBinding {
       return ActivityTelephonicResolvedBinding.inflate(layoutInflater)
    }

    private fun initListener() {
        binding.btnSave.setOnClickListener{ if(validJson()){ viewModel.telephonicResolvedSave()} }
        binding.scmBtn.setOnClickListener{ viewModel.scmResend(jobNO)}
        binding.btGetLocation.setOnClickListener{
            Log.d("GETLoationTT"," Btn Clicked")
            viewModel.getCurrentLocation(sharedPrefs.getEngId(),Utils.getCurrentDateCalendar())
        }
    }



    private fun validJson(): Boolean {

        if(valid()){

            val jsonArray=JsonArray()
            val telephonicJson=JsonObject()

            telephonicJson.addProperty("job_no",jobNO)
            telephonicJson.addProperty("eid",sharedPrefs.engId)
            telephonicJson.addProperty("app_version",versionName)
            telephonicJson.addProperty("name",complaintMasterModel.name)
            telephonicJson.addProperty("location_code",complaintMasterModel.location_code)
            telephonicJson.addProperty("remark",binding.remark.text.toString())
            telephonicJson.addProperty("latitude",latitude)
            telephonicJson.addProperty("longitude",longitude)
            telephonicJson.addProperty("location_address",address)
            telephonicJson.addProperty("voc_code",problemObserverList[binding.spinnerProblemObserver.selectedItemPosition].symp_code)
            telephonicJson.addProperty("solution_code",fieldSolutionList[binding.spinnerFieldSolution.selectedItemPosition].solutioncode)

            jsonArray.add(telephonicJson)
            DataSingleton.getInstance().savejsonArray=jsonArray.toString()

            return true
        }

        return false
    }

    private fun valid(): Boolean {

        if(jobNO.isEmpty()){
            Toast.makeText(this, "Job No is empty", Toast.LENGTH_SHORT).show()
            return false
        }

        if(binding.spinnerProblemObserver.selectedItemPosition==0){
            Toast.makeText(this, "Please Select Problem Observer", Toast.LENGTH_SHORT).show()
            return false
        }

        if(binding.spinnerProblemObserver.selectedItemPosition>0 && binding.spinnerFieldSolution.selectedItemPosition==0){
            Toast.makeText(this, "Please Select Field Solution", Toast.LENGTH_SHORT).show()
            return false
        }

        if(binding.remark.text.toString().isEmpty()){
            Toast.makeText(this, "Remark is empty", Toast.LENGTH_SHORT).show()
            return false
        }

        if (!Validate.remarkValidation(binding.remark.text.toString())) {
            showResponse(Validate.msg,"Invalid Remark");
            return false;
        }

        if(binding.scmEd.text.toString().isEmpty() ){
            Toast.makeText(this, "Please enter SCM Code", Toast.LENGTH_SHORT).show()
            return false
        }

        if( binding.scmEd.text.toString()!= complaintMasterModel.scm){
            Toast.makeText(this, "Invalid SCM Code", Toast.LENGTH_SHORT).show()
            return false
        }

        if((latitude.equals(0.0) && longitude.equals(0.0)) || address.isEmpty()){
            Toast.makeText(this, "Please tap on get Location button to get Location", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    fun showResponse(res: String?, title: String?) {
        val builder = AlertDialog.Builder(this)
        builder.setMessage(res)
            .setCancelable(false).setPositiveButton(
                "OK",
                DialogInterface.OnClickListener { dialog: DialogInterface?, id: Int -> dialog!!.cancel() })
        val alert = builder.create()
        alert.setTitle(title)
        alert.show()
    }

    private fun initSelectedItem() {
        binding.spinnerProblemObserver.onItemSelectedListener = object : OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View, position: Int, id: Long) {

                val problemObserverCode: String = problemObserverList[binding.spinnerProblemObserver.selectedItemPosition].symp_code
                val productId: String = problemObserverList[binding.spinnerProblemObserver.selectedItemPosition].product_id

                if (position > 0) {
                    binding.ltyFieldSolution.visibility= View.VISIBLE
                    viewModel.getFieldSolution(productId, problemObserverCode)
                   /* if(btrJobFlag){
                        viewModel.getFieldSolution(productId, problemObserverCode)
                    }*/
                }else{
                    if(binding.ltyFieldSolution.isVisible){
                        binding.ltyFieldSolution.visibility= View.GONE
                    }

                }

            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }
    }

    private fun initObserver() {

        viewModel.attendanceStatusState.observe(this) { attendanceStatus->
            Log.d("GETLoationTT"," observer"+ attendanceStatus[0])
            if(attendanceStatus.isNotEmpty()){
                val status = attendanceStatus[0]
                if(true){
                    Log.d("GETLoationTT"," observer"+ attendanceStatus[0].status_in)
                    if(status.status_in.isEmpty()){
                        Toast.makeText(this, "Attendance not marked..", Toast.LENGTH_SHORT).show();
                        finish();
                    }

                    if(!status.status_in.isEmpty()){

                        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            Log.d("GETLoationTT"," Request")
                            requestPermissions(
                                arrayOf(
                                    android.Manifest.permission.ACCESS_COARSE_LOCATION,
                                    android.Manifest.permission.ACCESS_FINE_LOCATION
                                ),
                                Constant.LOCATION_REQUEST_CODE
                            )
                        }
                        else{

                            if (NetUtils.checkConnection(applicationContext)) {

                                gpsTracker.checkLocationSettings()
                                flagCanUpdateLocation = true

                            } else {
                                Toast.makeText(applicationContext, "Please turn on internet", Toast.LENGTH_LONG).show()
                            }

                        }
                    }
                    else{
                        Toast.makeText(this, "Mark Attendance first...!!!", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                }

            }

        }


        viewModel.complaintMasterVM.observe(this) {
            run {

                complaintMasterModel = it

                viewModel.getProblemObserver(complaintMasterModel.product_id)

                /* if(!btrJobFlag){
                     if(!binding.ltyFieldSolution.isVisible) binding.ltyFieldSolution.visibility= View.VISIBLE
                     viewModel.getFieldSolutionIvt(complaintMasterModel.product_id)
                 }*/

                binding.apply {
                    binding.tvJobNo.text = complaintMasterModel.job_no
                    binding.name.text = complaintMasterModel.name
                    binding.phone.text = complaintMasterModel.contact_no
                    binding.address1.text = complaintMasterModel.address1
                }

            }
        }

        viewModel.problemObserverLiveData.observe(this) { list ->
            if (list != null && list.isNotEmpty()) {
                problemObserveResponse(list)
            }
        }

        viewModel.fieldSolutionViewModel.observe(this,{ list->
            if(list!=null && list.isNotEmpty()){
                binding.ltyFieldSolution.visibility= View.VISIBLE
                fieldSolutionResponse(list)
            }else{
                Toast.makeText(this, "Field Solution Not Found", Toast.LENGTH_SHORT).show()
                binding.ltyFieldSolution.visibility= View.GONE
            }
        })
        viewModel.compSaveCall.observe(this,{
            if(it!=null && it.isNotEmpty() && it[0].status=="1"){
                val intent : Intent = if(btrJobFlag) Intent(this, BatteryRepairEdit::class.java) else Intent(this, PendingEdit::class.java)
                setResult(Constant.TELEPHONIC_RESOLVED, intent)
                finish()

            }else{
                Toast.makeText(this, "Telephonic Resolved Save Failed", Toast.LENGTH_SHORT).show()
            }
        })
        viewModel.errorLiveData.observe(this,{Toast.makeText(this, it, Toast.LENGTH_SHORT).show() })
        viewModel.messageLiveData.observe(this, { Toast.makeText(this, it, Toast.LENGTH_SHORT).show() })
        viewModel.scmModel.observe(this,{
            /*ScmModel(scm=7207, err_msg=Message sent successfully)*/
            if(it != null && it.isNotEmpty() && it[0].scm.isNotEmpty()){
                if(it[0].err_msg.isNotEmpty()) Toast.makeText(this,it[0].err_msg, Toast.LENGTH_SHORT).show()
                else Toast.makeText(this, "SCM Resend Successfully", Toast.LENGTH_SHORT).show()
            }
            else{
                if(it[0].err_msg.isNotEmpty()) Toast.makeText(this,it[0].err_msg, Toast.LENGTH_SHORT).show()
                else Toast.makeText(this, "SCM Resend Failed", Toast.LENGTH_SHORT).show()
            }
        })
        viewModel.loaderLiveData.observe(this, {
            if (it) {
                pd!!.show()
            } else {
                pd!!.dismiss()
            }
         }
        )
    }

    private suspend fun checkLocationSettings() {
       delay(1000)


    }

    private fun initComponent() {

       jobNO= intent.extras?.getString("jobNo").toString()

       if(intent.extras?.getString("typeBtr").toString() == "true"){ btrJobFlag =true }


       viewModel = vm

       viewModel.getJobDetail(jobNO)

       binding.apply {
            val  title = "${getString(R.string.telephonic_resolved)} $jobNO"
            included.toolbarTitle.text = title
       }

        gpsTracker = GPSTracker()
        gpsTracker.setListener(this)
        gpsTracker.init(this)

       sharedPrefs = SharedPrefs(this)

        pd = ProgressDialog(this)
        pd!!.setMessage("Loading...")
        pd!!.isIndeterminate = false
        pd!!.setCancelable(false)
    }

    private fun problemObserveResponse(list: List<ProblemObserverModel>) {
        problemObserverList.clear()

        val model1 = ProblemObserverModel()
        model1.id = ""
        model1.product_id = ""
        model1.symp_code = ""
        model1.details = "Please Select"
        problemObserverList.add(0, model1)
        problemObserverList.addAll(list)

        val stockEngArrayAdapter: ArrayAdapter<ProblemObserverModel> = ArrayAdapter<ProblemObserverModel>(this,R.layout.spinnertext1, problemObserverList)
        stockEngArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerProblemObserver.setAdapter(stockEngArrayAdapter)


    }

    private fun fieldSolutionResponse(fieldSolutionLists: List<FieldSolutionModel>) {
        fieldSolutionList.clear()

        val model1 = FieldSolutionModel()
        model1._id = ""
        model1.product_id = ""
        model1.part_replace = ""
        model1.solutioncode = ""
        model1.product_cat = ""
        model1.solution = "Please Select"

        fieldSolutionList.add(0, model1)
        fieldSolutionList.addAll(fieldSolutionLists)

        try {
            val stockEngArrayAdapter: ArrayAdapter<FieldSolutionModel> =
                ArrayAdapter<FieldSolutionModel>(
                    this, R.layout.spinnertext1, fieldSolutionList
                )
            stockEngArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerFieldSolution.adapter = stockEngArrayAdapter
        } catch (ee: Exception) {
            ee.printStackTrace()
        }
    }
    private var flagCanUpdateLocation = false
    private var latitude: Double = 0.0
    private var longitude: Double = 0.0
    private var address = ""

    override fun onLocationChanged(location: Location?) {
        if(location==null){
          pd?.isShowing ?: Toast.makeText(this, "Could not get Location .Please try Again", Toast.LENGTH_SHORT).show()
        }
        location.let {

            if (flagCanUpdateLocation) {

                flagCanUpdateLocation = false;

                latitude = it?.latitude ?: 0.0
                longitude = it?.longitude ?: 0.0

                lifecycleScope.launch(Dispatchers.IO) {
                    address = getFullAddress(latitude, longitude)
                    withContext(Dispatchers.Main) {
                        binding.currentLocation.visibility = View.VISIBLE
                        binding.currentLocation.text = buildString {
                            append("Longitude:")
                            append(longitude)
                            append(" Latitude:")
                            append(latitude)
                            append("\nAddress: ")
                            append(address)
                           }
                    }
                }

                Toast.makeText(this, "Longitude:$longitude\nLatitude:$latitude", Toast.LENGTH_SHORT).show();

            }
        }

    }

    fun getFullAddress(latitude: Double, longitude: Double): String {
        return try {
            val geocoder = Geocoder(this, Locale.getDefault())
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)
            if (!addresses.isNullOrEmpty()) {
                addresses[0].getAddressLine(0) ?: "Address not found"
            } else {
                "Address not found"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            "Unable to get address"
        }
    }

    override fun onConnectionSuspended(cause: Int) {
        TODO("Not yet implemented")
    }

    override fun onConnectionFailed(result: ConnectionResult?) {
        TODO("Not yet implemented")
    }

    override fun onConnected(connectionHint: Bundle?) {
        TODO("Not yet implemented")
    }

    @Override
    override fun  onStart() {
        super.onStart();
        gpsTracker.onStart();
    }

    override fun onResume() {
        super.onResume();
        if (true) gpsTracker.onResume();
    }

    override fun onPause() {
        super.onPause();
        gpsTracker.onPause();
    }

    override fun onStop() {
        super.onStop();
        gpsTracker.onStop();
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        try {
            if (requestCode == Constant.LOCATION_REQUEST_CODE) {

                val accessCoarseLocation = grantResults.getOrNull(0) == PackageManager.PERMISSION_GRANTED
                val accessFineLocation = grantResults.getOrNull(1) == PackageManager.PERMISSION_GRANTED

                if (accessFineLocation && accessCoarseLocation) {
                    if (NetUtils.checkConnection(applicationContext)) {
                        gpsTracker.checkLocationSettings()
                        flagCanUpdateLocation = true
                    } else {
                        Toast.makeText(applicationContext, "Please turn on internet", Toast.LENGTH_LONG).show()
                    }
                } else {
                    Log.d("requestPermission", "Permission not granted; Android version >= Marshmallow")
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        when (requestCode) {
            GPSTracker.REQUEST_CHECK_SETTINGS -> {
                when (resultCode) {
                    RESULT_OK -> {
                        Log.d("TAG", "User agreed to make required location settings changes.")
                        gpsTracker.startLocationUpdates()
                    }

                    RESULT_CANCELED -> {
                        Log.d("TAG", "User chose not to make required location settings changes.")
                        pd?.isShowing ?:pd?.dismiss()
                    }
                }
            }
        }
    }



}


