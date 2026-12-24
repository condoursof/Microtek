package com.csplmrepair.microtek.ui.service.shared.batteryinspection.met

import android.app.ProgressDialog
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.ui.base.BaseActivity
import com.csplmrepair.microtek.databinding.ActivityMetDataBinding
import com.csplmrepair.microtek.ui.utils.Constant
import kotlinx.coroutines.launch

class TestMethodMet : BaseActivity<ActivityMetDataBinding,TestMethodMetVM>() {

    private lateinit var binding: ActivityMetDataBinding

    private lateinit var viewModel: TestMethodMetVM
    private lateinit var jobNo: String
    private var pd: ProgressDialog? = null


    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setStatusAndNavigation(bind.main)

        binding = bind
        viewModel = vm

        initWindow()

        setContentView(binding.root)

        initComponents()

        initListener()

        initObserver()

    }

    override fun getViewModel(): TestMethodMetVM {
        return ViewModelProvider(this)[TestMethodMetVM::class.java]
    }

    override fun getViewBinding(): ActivityMetDataBinding {
        return ActivityMetDataBinding.inflate(layoutInflater)
    }

    private fun initWindow() {

        val window = getWindow()
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = resources.getColor(R.color.status_bar_color)

    }

    private fun initListener() {
        binding.included.toolbarBack.setOnClickListener { finish() }
    }

    private fun initComponents() {

        initIntents()

        initToolbar()

        initTitle()

        pd = ProgressDialog(this)
        pd!!.setMessage("Please wait...")
        pd!!.setCancelable(false)

        viewModel.getMetDataDetails(jobNo)

    }


    private fun initObserver() {
        lifecycleScope.launch {
            viewModel.metDataUpdates.collect {
                if(it.isLoading) {
                    Toast.makeText(this@TestMethodMet, "Data Loading..", Toast.LENGTH_SHORT).show()
                    pd?.show()
                }
                else if (it.error != null) {
                   Toast.makeText(this@TestMethodMet, it.error, Toast.LENGTH_SHORT).show()
                   pd?.dismiss()
                    if(it.error== Constant.DetailNotFound){
                        binding.emptyList.visibility = View.VISIBLE
                        binding.mrecyclerview.visibility = View.GONE
                    }
                }
                else if(it.data.isNotEmpty()) {
                     Toast.makeText(this@TestMethodMet, "Data fetched successfully", Toast.LENGTH_SHORT).show()
                     pd?.dismiss()
                     binding.mrecyclerview.adapter = viewModel.getMetDataAdaptor(it.data)
                     binding.mrecyclerview.visibility = View.VISIBLE
                     binding.emptyList.visibility = View.GONE
                }
                else{
                    pd?.dismiss()
                }

            }
        }

    }




    private fun initIntents() {
       jobNo = intent.getStringExtra("jobNo") ?: ""
    }

    private fun initToolbar() {

        binding.included.toolbarTitle.text = buildString { append(getString(R.string.met_data))
                                                  append(" {")
                                                  append(jobNo)
                                                  append(" }")
                                            }

    }

    private fun initTitle() {
        binding.data = viewModel.getMetDataTitles(this)
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }

    override fun onDestroy() {
        super.onDestroy()
        pd=null
    }
}