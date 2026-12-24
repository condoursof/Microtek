package com.csplmrepair.microtek.ui.service.complaints.pending.register

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.android.volley.DefaultRetryPolicy
import com.android.volley.NetworkResponse
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.csplmrepair.microtek.data.imp.CommonRepositoryImp
import com.csplmrepair.microtek.data.local.SharedPere
import com.csplmrepair.microtek.databinding.ActivityResgisterUserBinding
import com.csplmrepair.microtek.domain.usecase.RegisterUserUseCase
import com.csplmrepair.microtek.ui.MainActivity
import com.csplmrepair.microtek.ui.base.BaseActivity
import com.csplmrepair.microtek.ui.base.GenericViewModelFactory
import com.csplmrepair.microtek.ui.service.complaints.pending.addon.part.JsonSaver
import com.csplmrepair.microtek.ui.utils.SharedPrefs
import com.csplmrepair.microtek.ui.utils.Utils
import com.csplmrepair.microtek.ui.utils.editviews.CusDetailsUpdated
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject


class RegisterUserActivity : BaseActivity<ActivityResgisterUserBinding, RegisterUserViewModel>(){

    private var customerId: String? = null
    private var mobile: String? = null
    private var jobNo: String? = null
    private var engId: String? = null
    private var type: String? = null
    private var stateId:String? = null
    private var cityId:String? = null
    private var from:String? = null
    private var sharedPrefs: SharedPrefs? = null

    override fun getViewModel(): RegisterUserViewModel {
        return ViewModelProvider(this, GenericViewModelFactory<RegisterUserViewModel>(RegisterUserViewModel::class.java){
            RegisterUserViewModel(RegisterUserUseCase(CommonRepositoryImp()))
        })[RegisterUserViewModel::class.java]
    }

    override fun getViewBinding(): ActivityResgisterUserBinding {
       return ActivityResgisterUserBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStatusAndNavigation(bind.main)

        initIntent()


        initComponent()
        initObserver()
        initListener()

    }

    private fun initListener() {



        bind.done.setOnClickListener {
            if(bind.pincode.text.toString().isEmpty()){
                Toast.makeText(this, "Please Enter Pin Code", Toast.LENGTH_SHORT).show()
            }else if(bind.pincode.text.toString().length>6){
                Toast.makeText(this, "Please Enter Valid Pin Code", Toast.LENGTH_SHORT).show()
            }
            else{
                lifecycleScope.launch {
                    vm.getCustomerLocation(bind.pincode.text.toString())
                }
            }

        }

        bind.saveBtn.setOnClickListener {
            if(validSave()){

                sendJsonToServer()

            }
        }
    }

    fun postMethod(reqURL: String?, reqtype: Int, key: String?, body: String) {

        val stringRequest: StringRequest = object : StringRequest(
            Method.POST,
            reqURL,
            com.android.volley.Response.Listener { response: String? ->
                try{

                    val jsonArray = JSONArray(response)
                    val jsonObject = jsonArray.getJSONObject(0)
                    val status = jsonObject.getString("status")
                    val error_code = jsonObject.getString("error_code")
                    val error_msg = jsonObject.getString("error_msg")

                    if (status == "1") {
                        startActivity(Intent(this, MainActivity::class.java))
                        finishAffinity()
                    }
                    else if (error_code == "202") {

                        Toast.makeText(this, "Success: $error_msg", Toast.LENGTH_SHORT).show()
                    }
                    else {
                        Toast.makeText(this, "Failed: $error_msg", Toast.LENGTH_SHORT).show()
                    }

                }
                catch (e:Exception){
                    Toast.makeText(this, "Catch exception: ${e.message}", Toast.LENGTH_SHORT).show()

                }
            },
            com.android.volley.Response.ErrorListener { error: VolleyError? ->
                Log.d("DEMO20:", "EROOR: requestType:$reqtype ,Tesponse =>ERROR----$error")
                error!!.printStackTrace()
                Toast.makeText(this, "Timeout; Please try Again... " + error.networkResponse, Toast.LENGTH_SHORT).show()
            }) {
            override fun parseNetworkResponse(response: NetworkResponse): com.android.volley.Response<String?>? {
                var response = response
                if (response.headers == null) {
                    // cant just set a new empty map because the member is final.
                    response = NetworkResponse(
                        response.statusCode,
                        response.data,
                        mutableMapOf<String?, String?>(),  // this is the important line, set an empty but non-null map.
                        response.notModified,
                        response.networkTimeMs
                    )
                }
                return super.parseNetworkResponse(response)
            }

            override fun getParams(): MutableMap<String?, String?> {
                val map = HashMap<String?, String?>()
                map.put(key, body)
                return map
            }
        }

        stringRequest.setRetryPolicy(
            DefaultRetryPolicy(
                (1000 * 15) * 1,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
            )
        )

        val requestQueue = Volley.newRequestQueue(this)
        requestQueue.add<String?>(stringRequest)
        requestQueue.cache.clear()
    }

    private fun saveJson(): JSONObject {

        val jsonObject = JSONObject()
        val jsonArray = JSONArray()

        try {

            jsonObject.put("docno", jobNo)
            jsonObject.put("doc_type",type)
            jsonObject.put("mobile", mobile)
            jsonObject.put("customer_name",bind.cusName.text.toString())
            jsonObject.put("pincode",bind.pincode.text.toString())
            jsonObject.put("cityid", cityId)
            jsonObject.put("city", bind.city.text.toString())
            jsonObject.put("stateid",stateId)
            jsonObject.put("state", bind.state.text.toString())
            jsonObject.put("address",bind.cusAddress.text.toString())
            jsonObject.put("gst", bind.gst.text.toString())
            jsonObject.put("eid", engId)

            JsonSaver.setSaveJson(jsonObject)
            jsonArray.put(jsonObject)

            //return jsonArray.toString()
            return jsonObject
        } catch (e: Exception) {
            Log.e("TAG", "finalChargingJson: " + e.message)
            return jsonObject
          //  return jsonArray.toString()
        }
    }


    fun sendJsonToServer() {

        try {

            val url = SharedPere.getBaseUrl() + "POST_cust_Registration.php"

            val jsonBody = saveJson()

            val jsonArray = JSONArray().put(jsonBody)

            val request = object : StringRequest(Method.POST, url,{response ->

                try {

                   val jsonArrayResponse = JSONArray(response.toString())

                   val jsonObject = jsonArrayResponse.getJSONObject(0)

                    if(jsonObject!=null){

                        val error_code = jsonObject.getString("error_code")
                        val error_msg = jsonObject.getString("error_msg")

                        if (error_code == "200") {
                            if(from.equals("CustomerDetailsEdit")){

                                val resultIntent = Intent()

                                resultIntent.putExtra("name",bind.cusName.text.toString())
                                resultIntent.putExtra("mobile",mobile)
                                resultIntent.putExtra("address",bind.cusAddress.text.toString())

                                val cusDetailsUpdated = CusDetailsUpdated(bind.cusName.text.toString(),mobile!!,bind.cusAddress.text.toString(),bind.pincode.text.toString(),bind.city.text.toString(),bind.state.text.toString());
                                resultIntent.putExtra("cusDetailsUpdated",cusDetailsUpdated)

                                setResult(RESULT_OK, resultIntent)

                                finish()

                            }else{
                                startActivity(Intent(this, MainActivity::class.java))
                                finishAffinity()
                            }

                        } else if (error_code == "202") {
                            Toast.makeText(this, "Success: $error_msg", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, "Failed: $error_msg", Toast.LENGTH_SHORT).show()
                        }
                    }
                    else{
                        Toast.makeText(this, "Failed: Response is Empty", Toast.LENGTH_SHORT).show();
                    }


            } catch (e: Exception) {
                Toast.makeText(this, "Parsing error: ${e.message}", Toast.LENGTH_SHORT).show()
            }},
               { error ->
                    Toast.makeText(this, "Volley error: ${error.message}", Toast.LENGTH_SHORT).show()
                    Log.e("VolleyError", "Error: ${error.message}")
                }
            ) {
                override fun getParams(): MutableMap<String, String> {
                    val params = HashMap<String, String>()
                    params["CustJSON"] = jsonArray.toString()
                    return params
                }

                override fun getHeaders(): MutableMap<String, String> {
                    val headers = HashMap<String, String>()
                    headers["Content-Type"] = "application/x-www-form-urlencoded"
                    return headers
                }
            }

            Volley.newRequestQueue(this).add(request)

        } catch (e: Exception) {
            Toast.makeText(this, "Exception: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }




    private fun initComponent() {
        sharedPrefs = SharedPrefs(this)

        setToolBar("Register Customer {$jobNo}", bind.include.toolbarTitle, bind.include.toolbarBack)

        bind.compNo.text = jobNo
        bind.cusPhone.text = mobile

        bind.mobileEdit.setText(mobile)

        if(from == "CustomerDetailsEdit"){

            bind.mobileEdit.visibility = View.VISIBLE
        //    bind.mobileTitle.visibility = View.VISIBLE

            bind.gstTitle.visibility = View.GONE
            bind.gst.visibility = View.GONE

        }
        else{

            bind.mobileEdit.visibility = View.VISIBLE
        //    bind.mobileTitle.visibility = View.GONE

            bind.gstTitle.visibility = View.VISIBLE
            bind.gst.visibility = View.VISIBLE

        }
    }

    private fun initObserver() {

       vm.customerLocationLiveData.observe(this){
           it.let {
               if(it!=null && it.isNotEmpty()){

                   val cityStateModel = it[0]

                   bind.city.text = cityStateModel?.cityName
                   bind.state.text = cityStateModel?.stateName

                   stateId = cityStateModel?.stateId
                   cityId = cityStateModel?.cityid

               }else{
                   Toast.makeText(this, "City And State No Data Found: try Again", Toast.LENGTH_SHORT).show()
               }
           }
       }

       vm.loaderLiveData.observe(this){
           if(it){
               bind.progress.visibility = ViewGroup.VISIBLE
               bind.saveBtn.visibility = ViewGroup.GONE
           }else{
               bind.progress.visibility = ViewGroup.GONE
               bind.saveBtn.visibility = ViewGroup.VISIBLE
           }
       }

        vm.messageLiveData.observe(this){
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        vm.errorLiveData.observe(this){
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        vm.saveCustomerDetailLiveData.observe(this){
            it.let {
                if(it!=null && it.isNotEmpty()){
                    val saveModel = it[0]
                    if(saveModel==null){
                        Toast.makeText(this, "Customer Detail Not Saved", Toast.LENGTH_SHORT).show()
                        return@observe
                    }else{
                        if(saveModel.status==null){
                            Toast.makeText(this, "Customer Detail Save Response Status is null:Please try again", Toast.LENGTH_SHORT).show()
                        }else{
                            if(saveModel.status.toString() == "1"){
                                Toast.makeText(this, "Customer Detail Save Successfully", Toast.LENGTH_SHORT).show()
                                val intent = Intent(this, MainActivity::class.java)
                                startActivity(intent)
                                finishAffinity()
                            }else{
                                Toast.makeText(this, "Something went wrong:Please try again", Toast.LENGTH_SHORT).show()
                            }

                        }
                    }

                }else{
                    Toast.makeText(this, "Customer Detail Not Saved", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun initIntent() {
        mobile = intent.getStringExtra("number")
        customerId = intent.getStringExtra("customerId")
        jobNo =  intent.getStringExtra("jobNo")
        engId =  intent.getStringExtra("engId")
        type =  intent.getStringExtra("type")
        from =  intent.getStringExtra("from")
    }

    private fun validSave(): Boolean {

        if(bind.cusName.text.toString().isEmpty()){
            Toast.makeText(this, "Please Enter Customer Name", Toast.LENGTH_SHORT).show()
            return false
        }

        if(bind.city.text.toString().isEmpty()){
            Toast.makeText(this, "Please Enter City", Toast.LENGTH_SHORT).show()
            return false
        }

        if(bind.gst.text.toString().isEmpty() && from!="CustomerDetailsEdit"){
            Toast.makeText(this, "Please Enter GST No.", Toast.LENGTH_SHORT).show()
            return false
        }

        if(bind.cusAddress.text.toString().isEmpty()){
            Toast.makeText(this, "Please Enter Address", Toast.LENGTH_SHORT).show()
            return false
        }

        if(bind.state.text.toString().isEmpty()){
            Toast.makeText(this, "Please Enter State", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    override fun onResume() {
        super.onResume()
        Utils.checkSimValidation(this, sharedPrefs)
    }


}


