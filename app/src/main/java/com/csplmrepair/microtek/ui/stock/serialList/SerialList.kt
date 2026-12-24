package com.csplmrepair.microtek.ui.stock.serialList

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.data.model.SerialListOKQtyResponse
import com.csplmrepair.microtek.data.retrofit.client.ApiClient
import com.csplmrepair.microtek.databinding.SerialListViewBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SerialList : DialogFragment() {

    companion object {
        private const val ARG_EID = "eid"
        private const val ARG_PART_CODE = "partCode"
        private const val ARG_TYPE = "type"
        private const val ARG_QTY = "quantity"
    }

    private var _binding: SerialListViewBinding? = null
    private val binding get() = _binding!!

    private var eid: String = ""
    private var partCode: String = ""
    private var type: String = ""
    private var quantity: String = ""

    // Set data before calling show()
    fun setData(eid: String, partCode: String, type: String, quantity: String) {
        arguments = Bundle().apply {
            putString(ARG_EID, eid)
            putString(ARG_PART_CODE, partCode)
            putString(ARG_TYPE, type)
            putString(ARG_QTY, quantity)
        }
    }

    private fun fetchArguments() {
        arguments?.let {

            eid = it.getString(ARG_EID, "")
            partCode = it.getString(ARG_PART_CODE, "")
            type = it.getString(ARG_TYPE, "")
            quantity = it.getString(ARG_QTY, "")

            binding.qtyTitleTv.text = "${resources.getString(R.string.total_ok_qty)} $quantity"

        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = SerialListViewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()

        fetchArguments()
        setupDialogSize()
        initListener()
        setAdapter(emptyList());
        requestForOkQty()

        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

    }

    private fun initListener() {
        binding.cancel.setOnClickListener { dismiss()  }
    }

    private fun setupDialogSize() {
        dialog?.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT
        )
    }

    private fun requestForOkQty() {

        binding.loader.visibility = View.VISIBLE

        ApiClient.getApiCall()
            .serialList(eid, partCode, type)
            .enqueue(object : Callback<List<SerialListOKQtyResponse>> {

                override fun onResponse(
                    call: Call<List<SerialListOKQtyResponse>>,
                    response: Response<List<SerialListOKQtyResponse>>
                ) {
                    if (!isAdded) return

                    binding.loader.visibility = View.GONE

                    if (response.isSuccessful ) {
                        setAdapter(response.body()!!)
                    } else {
                        toast("List Details Not Found")
                    }
                }

                override fun onFailure(
                    call: Call<List<SerialListOKQtyResponse>>,
                    t: Throwable
                ) {
                    if (!isAdded) return

                    binding.loader.visibility = View.GONE
                    toast("List Failed: ${t.message}")
                }
            })
    }

    private fun setAdapter(list: List<SerialListOKQtyResponse>){

        val adapter = SerialListAdapter(list) { item -> }

        binding.recyclerview.adapter = adapter
    }

    private fun toast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }




    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null // Prevent memory leak
    }
}