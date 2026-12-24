package com.csplmrepair.microtek.ui.utils

import android.app.Dialog
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment

import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.databinding.MprogressDialogViewBinding

class MDialogFragment: DialogFragment() {

    private lateinit var dialog: AlertDialog
    private lateinit var binding: MprogressDialogViewBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = layoutInflater.inflate(R.layout.mprogress_dialog_view, null)
        binding = MprogressDialogViewBinding.bind(view)
        dialog = AlertDialog.Builder(requireContext())
            .setView(view)
            .create()
        dialog.setContentView(view)
        dialog.setCancelable(false)
        dialog.setCanceledOnTouchOutside(false)
        startCountdown(5000)
        Log.d("MDialogFragment", "added: "+isAdded)
        Log.d("MDialogFragment", "visiable: "+isVisible)
        return dialog
    }

    private fun startCountdown(durationMillis: Long) {
        object : CountDownTimer(durationMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsRemaining = millisUntilFinished / 1000
                binding.msg.text = "$secondsRemaining"
            }
            override fun onFinish() {
              //  dismiss() // or perform any action after countdown
            }
        }.start()
    }

    fun setTitle(title: String) {
        binding.title.text = title
    }


    fun show() =  {
        Log.d("MDialogFragment", "added1: "+isAdded)
        Log.d("MDialogFragment", "visiable1: "+isVisible)
        dialog.show()
       Log.d("MDialogFragment", "added2: "+isAdded)
        Log.d("MDialogFragment", "visiable2: "+isVisible)
    }

    fun hide() = {
        Log.d("MDialogFragment", "visiable23: "+isVisible)
        dialog.dismiss()
        Log.d("MDialogFragment", "visiable4: "+isVisible)
    }

    fun visible():Boolean =  dialog.isShowing


    /*
    ============= Main Code ===================================
    private fun showNewDismissOldPB() {

        val oldDialog = supportFragmentManager.findFragmentByTag("ProgressDialog") as? DialogFragment
        oldDialog?.dismissAllowingStateLoss()

        val newDialog = MDialogFragment()
        newDialog.show(supportFragmentManager, "ProgressDialog")

    }

    private fun dismiss() {
        val oldDialog = supportFragmentManager.findFragmentByTag("ProgressDialog") as? DialogFragment
        oldDialog?.dismissAllowingStateLoss()
    }

*/

}