package com.csplmrepair.microtek.ui.service.complaints.pending.addon.part

import android.Manifest
import android.app.Activity
import android.app.ProgressDialog
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.data.imp.CommonRepositoryImp
import com.csplmrepair.microtek.data.model.InventorStockModel
import com.csplmrepair.microtek.data.model.JobDetailResponse
import com.csplmrepair.microtek.data.model.LocationModel
import com.csplmrepair.microtek.data.model.QuotationPartDiscountItem
import com.csplmrepair.microtek.databinding.ActivityPartEstBinding
import com.csplmrepair.microtek.databinding.ViewPartEstimationBinding
import com.csplmrepair.microtek.domain.usecase.PartEstUseCase
import com.csplmrepair.microtek.ui.base.BaseActivity
import com.csplmrepair.microtek.ui.server.isLithiumBuild
import com.csplmrepair.microtek.ui.utils.Constants
import com.csplmrepair.microtek.ui.utils.SharedPrefs
import com.csplmrepair.microtek.ui.utils.Utils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject


class PartEstimationActivity : BaseActivity<ActivityPartEstBinding, PartEstimationVM>() {

    private lateinit var jobNo: String

    val quotationTypeList = ArrayList<String>()
    private var sharedPrefs: SharedPrefs? = null
    private lateinit var pd:ProgressDialog
    private lateinit var resolutionLauncher: ActivityResultLauncher<IntentSenderRequest>

    private var jobDetail: JobDetailResponse?=null
    private var partList: List<InventorStockModel>?=null

    private var totalCharges: String=""

    private lateinit var bindPartEstChild: ViewPartEstimationBinding

    private  var locationModel = LocationModel()

    private  var selectedPartMap : MutableMap<String?,Int> = mutableMapOf()
    private  var expectedPartMap : MutableMap<String?,Int> = mutableMapOf()

    private  var partViewBindingList : ArrayList<ViewPartEstimationBinding> = ArrayList<ViewPartEstimationBinding>()

    override fun getViewModel(): PartEstimationVM = ViewModelProvider(this, PartEstVMFactory(PartEstUseCase(CommonRepositoryImp())))[PartEstimationVM::class.java]

    override fun getViewBinding(): ActivityPartEstBinding  = ActivityPartEstBinding.inflate(layoutInflater)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setStatusAndNavigation(bind.main)

        initToolbar()
        initComponent()
        initObserver()
        initListener()
        apiCalls()

    }

    private fun apiCalls() {
        vm.getDiscount()
    }

    private fun initToolbar() {
        jobNo = intent.extras?.getString("jobNo", "").let {
            if (it.isNullOrEmpty()) {
                ""
            } else {

                setToolBar(
                    "${resources.getString(R.string.part_estimation)} { $it }",
                    bind.include.toolbarTitle,
                    bind.include.toolbarBack
                )

                vm.getJobDetail(it)

                it

            }
        }
    }

    private fun initListener() {

        bind.addButton.setOnClickListener {
            addPart()
        }

        bind.removeButton.setOnClickListener {
            removePart()
        }

        bind.save.setOnClickListener {
            if(isValid()){
                createSaveJson()
            }
        }

        bind.locationBtn.setOnClickListener {
            getLocation()
        }

    }

    private fun getLocation() {
        if (ContextCompat.checkSelfPermission(this@PartEstimationActivity, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)
        {
            getLocationM()
        }
        else {
            ActivityCompat.requestPermissions((this@PartEstimationActivity as Activity?)!!, arrayOf<String>(Manifest.permission.ACCESS_FINE_LOCATION), 101)
        }
    }

    private fun getLocationM() {
        bind.locationBtn.isEnabled = false
        bind.locationBtn.setBackgroundColor(ContextCompat.getColor(this, R.color.gray1))
        vm.getLocation(this@PartEstimationActivity, resolutionLauncher)
    }

    private fun createSaveJson() {

        lifecycleScope.launch {

            try {

                saveButtonDisable(true)

                val saveJson = savePartArray() ?: run {
                    saveButtonDisable()
                    return@launch
                }

                val totalText = bind.total.text.toString()

                val totalCharges = totalText.toDoubleOrNull() ?: 0.0
                val amountStr = String.format("%.2f", totalCharges)

                saveJson.put("repair_status","5")
                saveJson.put("serviceCharge", bind.serviceCharge.text)
                saveJson.put("totalAmt",amountStr)
                saveJson.put("amc_collected", "")

                val selectedPosition = bind.discountCharge.selectedItemPosition

                if (selectedPosition > 0 && selectedPosition <= discountList.size) {

                    val selectedItem = discountList[selectedPosition - 1]

                    saveJson.put("discount_per", selectedItem.discount_per)
                    saveJson.put("offerid", selectedItem.offerid)

                } else {

                    saveJson.put("discount_per", "")
                    saveJson.put("offerid", "")
                }

                saveJson.put("send_cust_link",bind.quotationType.selectedItem.toString())
                saveJson.put("s_c_m", "")

                JsonSaver.setSaveJson(saveJson)
                vm.saveEstimation()

            }
            catch (e: Exception){
                Toast.makeText(this@PartEstimationActivity,"Catch Exception: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e("Exception", e.toString())
                saveButtonDisable()
            }

        }

    }

    private fun saveButtonDisable(bool: Boolean=false) {

        if(bool){
            bind.save.isEnabled = false
            bind.save.setBackgroundColor(ContextCompat.getColor(this, R.color.gray1))
        }else{
            bind.save.isEnabled = true
            bind.save.setBackgroundColor(ContextCompat.getColor(this, R.color.white))
        }

    }

    private suspend fun savePartArray(): JSONObject?{

            delay(1000)

            val allPartJson = customerJson()
            val partArray = JSONArray()

           try{

               for (i in 0 until bind.partEstParentLty.childCount) {

                   val view = bind.partEstParentLty.getChildAt(i)

                   val part = view.findViewById<Spinner>(R.id.part)
                   val price = view.findViewById<TextView>(R.id.price)
                   val qty = view.findViewById<TextView>(R.id.qty)
                   val partStatus = view.findViewById<Spinner>(R.id.partStatusSpinner)


                   val partChildViewJson = JSONObject()

                   partChildViewJson.put(
                       "partcode",
                       partList?.getOrNull(part.selectedItemPosition - 1)?.partcode ?: ""
                   )

                   partChildViewJson.put("price", price.text?.toString() ?: "")
                   partChildViewJson.put("qty", qty.text?.toString() ?: "")
                   partChildViewJson.put(
                       "part_status",
                       partStatus.selectedItem?.toString() ?: ""
                   )

                   partArray.put(partChildViewJson)
               }
              allPartJson.put("epList",partArray)
              return allPartJson
           }
           catch (ee: Exception) {
               Log.e("MicrotekException", "savePartArray", ee)
               throw ee
           }

    }

    private fun customerJson(): JSONObject {

        val customerJson = JSONObject()

        customerJson.put("job_no", jobNo)
        customerJson.put("eid", sharedPrefs?.engId)
        customerJson.put("latitude",locationModel.latitude)
        customerJson.put("longitude",locationModel.longitude)
        customerJson.put("location_address",locationModel.address)
        customerJson.put("warranty_status", jobDetail?.warrantyStatus)
        customerJson.put("app_version", Utils.getVersionName(this))
        customerJson.put("dop", jobDetail?.dop)
        customerJson.put("serial_no", jobDetail?.serialNo)
        customerJson.put("model_id", jobDetail?.modelid)
        customerJson.put("model", jobDetail?.model)
        customerJson.put("remark", jobDetail?.complaintRemark)
        customerJson.put("ws_void", jobDetail?.warrVoid)
        customerJson.put("ws_void_reason", jobDetail?.voidReason)

        return customerJson
    }

    private fun isValid(): Boolean {


        if(bind.location.text.toString().isEmpty()) {
            Toast.makeText(this, "Please Get Location", Toast.LENGTH_SHORT).show()
            return false
        }

        if(bind.quotationType.selectedItemPosition == 0) {
            Toast.makeText(this, "Please Select Quotation Type", Toast.LENGTH_SHORT).show()
            return false
        }

        return true

    }

    private fun msg(key: String?): String = "You can only select ${expectedPartMap[key]} qty for the part code:- $key as per BOM. In case of any query please contact CRM Team."

    private fun isPartAddValid(): Boolean {

        val view:View = bind.partEstParentLty.getChildAt(bind.partEstParentLty.childCount-1)
        val part = view.findViewById<Spinner>(R.id.part)

        if(part.selectedItemPosition == 0 ) {
            Toast.makeText(this, "Please Select Part", Toast.LENGTH_SHORT).show()
            return false
        }

        return true

    }

    private fun initObserver() {

        vm.getDiscountLiveData.observe(this) { response ->

            discountList.clear()
            discountList.addAll(response)

            lifecycleScope.launch {
                initDiscountAdaptor()
            }
        }

        vm.bomMasterLiveData.observe(this) {
            if(!it.isNullOrEmpty()){
             //   expectedPartMap.put(it[0]?.partcode,expectedPartMap.getOrDefault(it[0]?.partcode,0)+1)
                expectedPartMap.put(it[0]?.partcode, it[0]?.reqQty?.toInt() ?: 0)
                initPartViews()
            }
        }

        vm.jobDetailLiveData.observe(this){ jobDetailModel->

            with(jobDetailModel){
                bind.viewmodel = jobDetailModel
                jobDetail = jobDetailModel
                bind.serviceCharge.text = jobDetailModel.serviceCharge?:jobDetailModel.serviceChargeExt
                calculateTotalCharge()
                vm.getInventoryStock(sharedPrefs?.engId, jobDetailModel?.modelid, jobDetailModel?.jobNo, jobDetailModel?.serialNo )
            }

        }

        vm.inventoryStockLiveData.observe(this){ inventorStockList->

            if(inventorStockList.isEmpty()){
                Toast.makeText(this, "Inventory is no found for this model "+jobDetail?.model , Toast.LENGTH_SHORT).show()
                addPart(true, true)
            }

            inventorStockList.let { it->
                if(it.isNotEmpty()){
                    partList = inventorStockList!!
                    pd.show()
                    addPart(true)
                }
            }

        }

        vm.locationLiveData.observe(this){ locationModel->

            bind.locationBtn.isEnabled = true
            bind.locationBtn.setBackgroundColor(ContextCompat.getColor(this, R.color.white))

            if(locationModel!=null){

                this.locationModel = locationModel

                if(locationModel.longitude.isNotEmpty()){
                    bind.location.visibility =View.VISIBLE
                    bind.location.text = buildString {
                        append("Location: ")
                        append("latitude: ")
                        append(locationModel.latitude)
                        append("\nlongitude: ")
                        append(locationModel.longitude)
                        append("\naddress: ")
                        append(locationModel.address)
                    }
                }
                else{
                    bind.location.visibility =View.GONE
                }
            }
        }

        vm.saveEstimationLiveData.observe(this){ saveEstimationList->

           saveButtonDisable()

           if(saveEstimationList!=null){

               if(saveEstimationList.isNotEmpty() && saveEstimationList[0]?.status.equals("1")){
                   Toast.makeText(this, resources.getString(R.string.save_estimation_success), Toast.LENGTH_SHORT).show()
                   finish()
               }
               else{
                   Toast.makeText(this,"Status: ${saveEstimationList[0]?.status}", Toast.LENGTH_SHORT).show()
               }

           }
           else{
               Toast.makeText(this,"Status is null,Please try again later", Toast.LENGTH_SHORT).show()
           }

        }

        vm.messageLiveData.observe(this) { Toast.makeText(this, it, Toast.LENGTH_SHORT).show()  }

        vm.errorLiveData.observe(this) { error->
            if(error.startsWith("Location fetch failed")){
                bind.locationBtn.isEnabled = true
                bind.locationBtn.setBackgroundColor(ContextCompat.getColor(this, R.color.white))
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
            }
            if(error.startsWith(Constants.SAVE_ESTIMATION_FAILED)){
                saveButtonDisable()
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
            }
        }

        vm.loaderLiveData.observe(this){
            if(it) pd.show()
            else pd.dismiss()
        }

    }

    private fun calculateTotalCharge() {
        val result = totalCharges + bind.serviceCharge.text
        setTotalAmount(result.toDouble())

    }

    private fun initComponent() {

        sharedPrefs = SharedPrefs(this)

        pd = ProgressDialog(this)
        pd.setMessage("Please wait...")
        pd.setCancelable(false)
        pd.setIndeterminate(false)
        pd.show()

        resolutionLauncher = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                vm.getLocation(this@PartEstimationActivity,resolutionLauncher)
            }
            else {
                bind.locationBtn.isEnabled = true
                bind.locationBtn.setBackgroundColor(ContextCompat.getColor(this, R.color.white))
                Toast.makeText(this, "Location settings not enabled", Toast.LENGTH_SHORT).show()
            }
        }

        lifecycleScope.launch {
//            initDiscountAdaptor()
            initDQuotationTypeAdaptor()
        }


    }


    private val discountList = ArrayList<QuotationPartDiscountItem>()
    private suspend fun initDiscountAdaptor() {
        delay(600)

        val list = ArrayList<String>()
        list.add("No Discount")

//        for (dis in discountList) {
//            if(dis.isNotEmpty()){
//                list.add("$dis%")
//            }
//        }

        discountList.forEach { item ->
            list.add("${item.discount_per}% - ${item.name}")
        }

        val discountAdaptor: ArrayAdapter<String>  = ArrayAdapter<String>(this, R.layout.spinnertext1, list)
        bind.discountCharge.adapter = discountAdaptor
        bind.discountCharge.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
               // Toast.makeText(this@PartEstimationActivity, "${discountList.size} > $position", Toast.LENGTH_SHORT).show()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }

    }

    private  fun initDQuotationTypeAdaptor() {


        val quotationTypeList = ArrayList<String>()
        quotationTypeList.add("Please Select")
        quotationTypeList.add("Share quotation to customer")
        quotationTypeList.add("Directly apply discount in job")

        val quotationTypeAdaptor: ArrayAdapter<String>  = ArrayAdapter<String>(this, R.layout.spinnertext1, quotationTypeList)
        bind.quotationType.adapter = quotationTypeAdaptor



    }

    private fun addPart(isDefaultPart: Boolean = false,inventoryNoFound: Boolean = false){
       if(isDefaultPart){
              clearMapping()
              addChild(inventoryNoFound)
       }else{
           if(isPartAddValid()){
               disableChildView()
               addChild()
           }
       }

    }

    private fun addChild(inventoryNoFound: Boolean = false) {

        val view:View = bindPartLayout()

        enableCurrPartChildView(inventoryNoFound)

        bind.partEstParentLty.addView(view)
    }

    private fun bindPartLayout(): View {
        val view:View = layoutInflater.inflate(R.layout.view_part_estimation, null)
        bindPartEstChild = ViewPartEstimationBinding.bind(view)
        partViewBindingList.add(bindPartEstChild)
        return view
    }

    private fun removePart() {

        if(isDefaultPart()){
            Toast.makeText(this, "At least one part is required", Toast.LENGTH_SHORT).show()
        }
        else
        {
            try {
                removeAddedPriceInTotal()
                updatePartChangedInMap()

            } catch (ee: Exception) {
                Log.e("MicrotekException", "remove part catch:${ee.message}")
            }

        }

    }

    private fun partRemoved() {
        val count = bind.partEstParentLty.childCount-1
        bind.partEstParentLty.removeViewAt(count)
        bindPartEstChild = partViewBindingList[count]
        previousPart()
    }

    private fun previousPart() {
        disableChildView(false)
    }


    private fun isDefaultPart(): Boolean = bind.partEstParentLty.childCount<=1

    private fun removeAddedPriceInTotal() {

        val view = bind.partEstParentLty.getChildAt(bind.partEstParentLty.childCount-1)

        val value1 = totalCharges.toDoubleOrNull() ?: 0.0
        val value2 = view.findViewById<TextView>(R.id.price).text.toString().toDoubleOrNull() ?: 0.0

        val result = value1 - value2
        if(result>0){
            setTotalAmount(result)
        }else{
            setTotalAmount(0.00)
        }

        partRemoved()
    }

    fun setTotalPrice(price: Double = 0.00) {

        val value1 = totalCharges.toDoubleOrNull() ?: 0.0

        val result = value1 + price - preAmount

        preAmount = price

        setTotalAmount(result)
        Log.e("TTTTTT", "yyyyyy total="+ result)

    }

    private fun setTotalAmount(result: Double) {
        totalCharges = String.format("%.2f", result)
        bind.total.text = totalCharges
    }

    private fun isValidPartChildView(saveChildValidBinding: View) : Boolean {

        val part = saveChildValidBinding.findViewById<Spinner>(R.id.part)

        if(part.selectedItemPosition == 0 ) {
            Toast.makeText(this, "Please Select Part", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    private fun disableChildView(boolean: Boolean=true) {
        val newCount = bind.partEstParentLty.childCount
        if (newCount > 0) {
            val view: View = bind.partEstParentLty.getChildAt(newCount - 1)
            val partSp:Spinner = view.findViewById<Spinner>(R.id.part)
            val partStatusSp:Spinner = view.findViewById<Spinner>(R.id.partStatusSpinner)
            partSp.isEnabled = !boolean
            partChangedInSpinner = partSp.selectedItem.toString()
            partStatusSp.isEnabled = !boolean

        }

    }

    private fun enableCurrPartChildView(inventoryNoFound: Boolean = false) {

        var list:ArrayList<InventorStockModel> = ArrayList()

        if(!inventoryNoFound){
            list = ArrayList<InventorStockModel>(partList)
        }

        list.add(0, InventorStockModel(partname="Please Select"))


        partAdaptor(list)


    }

    private  fun partStatusAdaptor(list: ArrayList<String>) {


        bindPartEstChild.partStatusSpinner.visibility = View.VISIBLE
        bindPartEstChild.partStatusTitle.visibility = View.VISIBLE

        val partStatusAdaptor: ArrayAdapter<String>  = ArrayAdapter<String>(this, R.layout.spinnertext1, list)
        bindPartEstChild.partStatusSpinner.adapter = partStatusAdaptor

        bindPartEstChild.partStatusSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {

                val item = parent?.adapter?.getItem(position) as String

                val partPos = bindPartEstChild.part.selectedItemPosition

                if(partPos!=0){

                    val partModel = partList?.get(bindPartEstChild.part.selectedItemPosition-1)

                    if(isAlternativePart(partModel?.salePrice) && item!="Normal"){
                        pcbAndFaultyPriceValidation(partModel?.salePriceExt!!,item)
                    }
                    else{
                        pcbAndFaultyPriceValidation(partModel?.salePrice!!,item)
                    }
                }


            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                Toast.makeText(this@PartEstimationActivity, "Nothing Selected", Toast.LENGTH_SHORT).show()
            }

        }

    }

    private fun  pcbAndFaultyPriceValidation(salePrice:String, item:String) {

        val currPrice = vm.validateDouble(salePrice)

        if(item.startsWith("Faulty")){
            setPrice((currPrice * 2).toString())
        }
        else if(item.startsWith("PCB")){

            /*15Dec2026*/
            if(isLithiumBuild()){
                setPrice((currPrice * 2).toString())
            }else{
                setPrice((currPrice * 1.5).toString())
            }


        }
        else{
            setPrice(salePrice)
        }
    }

    private var preAmount: Double = 0.0

    private  var partChangedInSpinner: String =""

    private fun partAdaptor(list:ArrayList<InventorStockModel>) {

        preAmount = 0.0

        val partAdaptor:ArrayAdapter<InventorStockModel>  = ArrayAdapter<InventorStockModel>(this, R.layout.spinnertext1, list)

        bindPartEstChild.part.adapter = partAdaptor

        partChangedInSpinner = ""

       // val list = ArrayList<String>()
      //  list.add("Normal")
      //  list.add("Faulty Not Return")

       // partStatusAdaptor(list)

        bindPartEstChild.part.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(partAdaptor: AdapterView<*>?, p1: View?, pos: Int, p3: Long) {
                if(pos>0){

                    partList?.get(pos-1).also { partModel->

                        if(!expectedPartMap.containsKey(partModel?.partcode)){
                            vm.bomMaster(jobDetail?.modelid, partModel?.partcode)
                        }
                        else {
                            initPartViews()
                        }

                        bindPartEstChild.partGroupTv.visibility = View.VISIBLE
                        bindPartEstChild.partGroupTitle.visibility = View.VISIBLE
                        bindPartEstChild.partGroupTv.text = partModel?.partGroup

                        partStatusAdaptor(getPartGroupList(partModel?.partGroup))

                    }

                }
                else{
                    bindPartEstChild.partGroupTv.visibility = View.GONE
                    bindPartEstChild.partGroupTitle.visibility = View.GONE

                }
            }


            override fun onNothingSelected(p0: AdapterView<*>?) {}

        }


        pd.dismiss()
    }

    private fun isAlternativePart(string: String?): Boolean {
        return string!!.startsWith("0") ;
    }

    private fun getPartGroupList(partGroup: String?): ArrayList<String> {

        val list = ArrayList<String>()

        if(partGroup.equals("PCB")){
            list.add("Normal")
            list.add("PCB Not Repairable")
            list.add("Faulty Not Return")
            return list
        }

        list.add("Normal")
        list.add("Faulty Not Return")

        return list
    }



    private fun isPartQtyGreater(partcode: String?):Boolean{

        if(selectedPartMap.isEmpty()) return true

        if(!selectedPartMap.containsKey(partcode)) return true

        try{

            val differences: Map<String?, Int> = expectedPartMap.keys.filter{ selectedPartMap.containsKey(it) }.associateWith { key ->
                selectedPartMap[key]!! - expectedPartMap[key]!!
            }

            if(differences.containsKey(partcode)){
                val value = differences[partcode]

                value?.let {
                    if (it >= 0) {
                        Toast.makeText(this,msg(partcode), Toast.LENGTH_SHORT).show()
                        return false
                    }
                }

                return true
            }

        }
        catch (ee: Exception){
            Toast.makeText(this,"isPartQtyGreater catch:${ee.message}", Toast.LENGTH_SHORT).show()
            return false
        }

        return false
    }

    private fun setPrice(pri: String?) {
        if(bind.partEstParentLty.childCount>0){

            val view:View = bind.partEstParentLty.getChildAt(bind.partEstParentLty.childCount-1)
            val price = view.findViewById<TextView>(R.id.price)

            price.text = ""
            price.text = pri
            /*bindPartEstChild.price.text = ""
            bindPartEstChild.price.text = pri*/

            setTotalPrice(pri?.toDouble() ?: 0.00)
        }


    }

    private fun updatePartChangedInMap() {

        if(selectedPartMap.isEmpty()) return

        val view  = bind.partEstParentLty.getChildAt(bind.partEstParentLty.childCount-1)
        val part = view.findViewById<Spinner>(R.id.part)
        val value2 = view.findViewById<TextView>(R.id.price).text.toString().toDoubleOrNull() ?: 0.0

        val pos = part.selectedItemPosition

        //val pos = bindPartEstChild.part.selectedItemPosition

        if(pos!=0){

            val code = partList?.get(pos-1)?.partcode

            val value = selectedPartMap[code]

            if(value==1){
                selectedPartMap.remove(code)
            }
            else{
                selectedPartMap.put(code,value!!-1)
            }

            preAmount =  value2

        }

    }

    private fun partMapping(partcode: String) {
        partChangedInSpinner = partcode
        selectedPartMap.put(partcode,selectedPartMap.getOrDefault(partcode,0)+1)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 101) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLocationM()
            }
            else {
                Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        vm.bomMasterLiveData.removeObservers(this)
        vm.jobDetailLiveData.removeObservers(this)
        vm.inventoryStockLiveData.removeObservers(this)
        vm.locationLiveData.removeObservers(this)
        vm.saveEstimationLiveData.removeObservers(this)
        vm.messageLiveData.removeObservers(this)
        vm.errorLiveData.removeObservers(this)
        vm.loaderLiveData.removeObservers(this)
        selectedPartMap.clear()
        expectedPartMap.clear()
    }

    private fun initPartViews() {

        val pos = bindPartEstChild.part.selectedItemPosition

        if(pos!=0){

            val partModel = partList?.get(pos-1)


            if(partChangedInSpinner.isNotEmpty()){
                partChanged(partChangedInSpinner, partModel?.partcode ?:"")
            }

           if(isPartQtyGreater(partModel?.partcode)){

                setPrice(partModel?.salePrice)

                setPartQty()

                partMapping(partModel?.partcode ?:"")

            }else{
                bindPartEstChild.part.setSelection(0)
                setPartQty(false)
            }


        }

    }

    private fun partChanged(prevPart: String="",partcode: String="") {

        if(selectedPartMap.isEmpty()) return

        val prevValue = selectedPartMap[prevPart]

        if(prevValue==1){
            selectedPartMap.remove(prevPart)
        }else{
            selectedPartMap.put(prevPart,prevValue!!-1)
        }


    }

    private fun setPartQty(itemSelected: Boolean=true){
        if(itemSelected){
            bindPartEstChild.qty.text = ""
            bindPartEstChild.qty.text = "1"
        }else{
            bindPartEstChild.qty.text = ""
            bindPartEstChild.qty.text = "0"
        }
    }

    private fun clearMapping(){
        selectedPartMap.clear()
        expectedPartMap.clear()
    }

    override fun onResume() {
        super.onResume()
        Utils.checkSimValidation(this, sharedPrefs)
    }

}





