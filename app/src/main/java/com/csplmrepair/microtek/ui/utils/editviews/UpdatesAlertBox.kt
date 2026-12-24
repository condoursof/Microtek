package com.csplmrepair.microtek.ui.utils.editviews

import android.annotation.SuppressLint
import android.app.Dialog
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.csplmrepair.microtek.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class UpdatesAlertBox : DialogFragment() {

    private var listener: AlertBoxListener? = null

    private val jobNo: String? get() = arguments?.getString(ARG_JOB_NO)
    private val engId: String? get() = arguments?.getString(ARG_EID)
    private val repairStatus: String? get() = arguments?.getString(ARG_REPAIR_STATUS)
    private val callFor: String? get() = arguments?.getString(ARG_CALL_FOR)

    interface AlertBoxListener {
        fun onUpdated()
    }

    fun setAlertBoxListener(listener: AlertBoxListener) {
        this.listener = listener
    }


    companion object {
        private const val ARG_JOB_NO = "job_no"
        private const val ARG_EID = "eid"
        private const val ARG_REPAIR_STATUS = "repair_status"
        private const val ARG_CALL_FOR = "call_for"

        fun newInstance(jobNo: String, engId: String, repairStatus: String, callFor: String): UpdatesAlertBox {

            return UpdatesAlertBox().apply {
                arguments = Bundle().apply {
                    putString(ARG_JOB_NO, jobNo)
                    putString(ARG_EID, engId)
                    putString(ARG_REPAIR_STATUS, repairStatus)
                    putString(ARG_CALL_FOR, callFor)
                }
            }
        }
    }

    @SuppressLint("MissingInflatedId")
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = requireActivity().layoutInflater.inflate(R.layout.updated_alter_box_view, null)

        val tvJobNo = view.findViewById<TextView>(R.id.job_data_tv)
        val callTypeTv = view.findViewById<TextView>(R.id.call_type_tv)
        val getLocationBtn = view.findViewById<Button>(R.id.getLocation)
        val btnSave = view.findViewById<Button>(R.id.btnSave)


        tvJobNo.text = jobNo
        callTypeTv.text = callFor

        return MaterialAlertDialogBuilder(requireContext(), R.style.AppTheme3)
            .setTitle("Update Info")
            .setView(view)
            .create()
    }


}
