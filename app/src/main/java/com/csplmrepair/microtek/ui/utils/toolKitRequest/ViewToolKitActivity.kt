package com.csplmrepair.microtek.ui.utils.toolKitRequest

import android.app.ProgressDialog
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.data.local.SharedPere
import com.csplmrepair.microtek.data.model.AddToolKitModel
import com.csplmrepair.microtek.ui.utils.NetUtils
import com.csplmrepair.microtek.ui.utils.SharedPrefs
import com.csplmrepair.microtek.ui.utils.WebApi
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class ViewToolKitActivity : AppCompatActivity(), AdapterCallback {

    private fun displayRetailerForm(pos: AddToolKitModel) {
        val view = LayoutInflater.from(this@ViewToolKitActivity).inflate(R.layout.dialog_toolkit_view, null)
        val dialogue_reqno = view.findViewById<View>(R.id.dialogue_reqno) as TextView
        val dialogue_tv_request_date = view.findViewById<View>(R.id.dialogue_tv_request_date) as TextView
        val dialogue_tv_status = view.findViewById<View>(R.id.dialogue_tv_status) as TextView
        val dialogue_type = view.findViewById<View>(R.id.dialogue_type) as TextView
        val dialogue_subtype = view.findViewById<View>(R.id.dialogue_subtype) as TextView
        val dialogue_qty = view.findViewById<View>(R.id.dialogue_qty) as TextView
        val dialogue_docket_no = view.findViewById<View>(R.id.tv_docket_no) as TextView
        val dialogue_courier_name = view.findViewById<View>(R.id.tv_courier_name) as TextView
        val dialogue_dispatch_date = view.findViewById<View>(R.id.tv_dispatch_date) as TextView
        try {
            val adb = AlertDialog.Builder(this@ViewToolKitActivity)
            val d = adb.setView(view).create()
            if (d.window != null) {
                d.window!!.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN)
            }
            // (That new View is just there to have something inside the dialogLocation that can grow big enough to cover the whole screen.)
            val lp = WindowManager.LayoutParams()
            lp.copyFrom(d.window?.attributes)
            lp.width = WindowManager.LayoutParams.MATCH_PARENT
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT
            d.show()
            d.window?.attributes ?: lp
            Log.d("TAG", "Dialogue Request No=>" + pos.reqNo)
            dialogue_reqno.text = pos.reqNo
            dialogue_tv_request_date.text = pos.reqDate
            dialogue_tv_status.text = pos.status
            dialogue_type.text = pos.type
            dialogue_subtype.text = pos.subType
            dialogue_qty.text = pos.qty
            dialogue_docket_no.text = pos.docketNo
            //Log.d("in_dialog", pos.docketNo)
            dialogue_courier_name.text = pos.courierName
            //Log.d("in_dialog", pos.courierName)
            dialogue_dispatch_date.text = pos.dispatchDate
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onClickCallback(view: View?, itemModel: AddToolKitModel) {
        Log.d("TAG", "Dialogue Request No onClickCallback=>" + itemModel.reqNo)
        displayRetailerForm(itemModel)
    }

    lateinit var list: ArrayList<AddToolKitModel>
    var requestQueue: RequestQueue? = null
    lateinit var progressDialog : ProgressDialog
    /*override fun setOnApiResponseResult(Result: String?, apiname: String?) {
        Log.d("TAG", "Api Response:" + Result)
        dismissDialog()
        parseListResult(Result)
    }*/

    fun getMethod() {
        requestQueue = Volley.newRequestQueue(this)
        progressDialog = ProgressDialog(this, R.style.Custom)
        progressDialog.show()
        val stringRequest = StringRequest(
            Request.Method.GET,SharedPere.Companion.getBaseUrl()+WebApi.GET_TOOLKIT_REQ + eng_id,
            { response ->
                run {
                    parseListResult(response.toString())
                    progressDialog.dismiss()
                }
            },
            { error ->
                progressDialog.dismiss()
            })
        requestQueue?.add(stringRequest)
        requestQueue?.cache?.clear()
    }

    private fun parseListResult(result: String?) {

        list = ArrayList()
        try {
            val jsonArray = JSONArray(result)
            if (jsonArray.length() != 0) {
                for (i in 0 until jsonArray.length()) {
                    val viewModel = AddToolKitModel()
                    val jsonObject = jsonArray.get(i) as JSONObject
                    if (jsonObject.has("request_id")) {
                        val str_reqid = jsonObject
                                .getString("request_id")
                        viewModel.reqNo = str_reqid
                    }
                    if (jsonObject.has("request_date")) {
                        val str_reqdate = jsonObject
                                .getString("request_date")
                        viewModel.reqDate = str_reqdate
                    }
                    if (jsonObject.has("status")) {
                        val str_status = jsonObject
                                .getString("status")
                        viewModel.status = str_status
                    }
                    if (jsonObject.has("part_type")) {
                        val str_part_type = jsonObject
                                .getString("part_type")
                        viewModel.type = str_part_type
                    }
                    if (jsonObject.has("request_qty")) {
                        val str_request_qty = jsonObject
                                .getString("request_qty")
                        viewModel.qty = str_request_qty
                    }
                    if (jsonObject.has("part_name")) {
                        val str_partname = jsonObject
                                .getString("part_name")
                        viewModel.subType = str_partname
                    }
                    /*if (jsonObject.has("courier_no")) {
                        val str_docket_no = jsonObject
                                .getString("courier_no")
                        viewModel.docketNo = str_docket_no
                        Log.d("tag_for", str_docket_no)
                    }
                    if (jsonObject.has("courier_name")) {
                        val str_courier_name = jsonObject
                                .getString("courier_name")
                        viewModel.courierName = str_courier_name
                        Log.d("tag_for", str_courier_name)
                    }
                    if (jsonObject.has("dispatch_date")) {
                        val str_courier_name = jsonObject
                                .getString("dispatch_date")
                        viewModel.dispatchDate = str_courier_name
                        Log.d("tag_for", str_courier_name)
                    }*/
                    viewModel.reqFrom = true
                    list.add(viewModel)
                }
            } else {
                tv_nodataavialable.visibility = View.VISIBLE
                toolkit_viewrecycler_view.visibility = View.GONE
            }
        } catch (e: JSONException) {
            e.printStackTrace()
            Toast.makeText(this, "Sorry error occured while getting brands", Toast.LENGTH_SHORT).show()
        }
        if (list.size > 0) {
            setRecyclerViewAdapter(list)
            ll_header.visibility = View.VISIBLE
        }
    }

    //lateinit var sp: SharedPreferences
    var eng_id = ""
    var eng_name = ""
    lateinit var sp: SharedPrefs

    lateinit var mLayoutManager: RecyclerView.LayoutManager
    lateinit var mAdapter: ToolKitListAdapter
    lateinit var toolkit_viewrecycler_view: RecyclerView
    lateinit var tv_engname: TextView
    lateinit var tv_nodataavialable: TextView
    lateinit var ll_header: LinearLayout
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_tool_kit)
        val window = window
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = Color.parseColor("#173584")
        val toolbar_back = findViewById<ImageView>(R.id.toolbar_back)
        toolbar_back.setOnClickListener { view: View? -> onBackPressed() }
        gettingUserInfo()
        initializeRecyclerView()
        tv_nodataavialable = findViewById(R.id.tv_nodataavialable)
        ll_header = findViewById(R.id.ll_header)
        var model = ArrayList<AddToolKitModel>()
        setRecyclerViewAdapter(model)
        callToolkitListApi()
    }

    private fun callToolkitListApi() {
        if (NetUtils.checkConnection(this)) {
            val modelsUrl =SharedPere.Companion.getBaseUrl()+WebApi.GET_TOOLKIT_REQ + eng_id
            Log.d("TAg", "Url=>" + modelsUrl)
            getMethod()
            //volleyHelper.getMethod(modelsUrl, "List", mApiResponseInterface, StringResource.TAG_JsonArrayRequest)
        } else
            Toast.makeText(this, "Sorry but you need an internet connection. Go to your settings to turn on.", Toast.LENGTH_SHORT).show()
    }

    private fun initializeRecyclerView() {
        toolkit_viewrecycler_view = findViewById(R.id.toolkit_viewrecycler_view)
        toolkit_viewrecycler_view.setHasFixedSize(true)
        mLayoutManager = LinearLayoutManager(this)
        toolkit_viewrecycler_view.setLayoutManager(mLayoutManager)
    }

    private fun setRecyclerViewAdapter(models: ArrayList<AddToolKitModel>) {
        val modelArrayList = ArrayList<AddToolKitModel>()
        modelArrayList.addAll(models)
        val adapterCallback = this
        mAdapter = ToolKitListAdapter(modelArrayList, R.layout.toolkitlistadapter, this, adapterCallback)
        toolkit_viewrecycler_view.adapter = mAdapter
    }

    private fun gettingUserInfo() {
        sp = SharedPrefs(this)
        eng_id = sp.engId
        tv_engname = findViewById(R.id.tv_engname)
        tv_engname.text = sp.engId
    }
}