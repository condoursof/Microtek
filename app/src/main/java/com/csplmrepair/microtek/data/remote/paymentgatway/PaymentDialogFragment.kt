package com.csplmrepair.microtek.data.remote.paymentgatway

import android.app.Dialog
import android.content.DialogInterface
import android.graphics.Bitmap
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.Gravity
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.data.imp.CommonRepositoryImp
import com.csplmrepair.microtek.databinding.DialogPaymentQrBinding
import com.csplmrepair.microtek.ui.base.GenericViewModelFactory
import com.csplmrepair.microtek.ui.utils.Constant
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PaymentDialogFragment(
    private val bitmap: Bitmap?,
    private val job: String
) : DialogFragment() {

    private var _binding: DialogPaymentQrBinding? = null
    private val binding get() = _binding!!

    private var timer: CountDownTimer? = null
    private var listener: PaymentStatusListener? = null
    private var host: DoPaymentPreview? = null
    private var vm: DoPaymentPreviewViewModel? = null

    private var isTransactionProcessing = false
    private var isPaymentCompleted = false
    private var callbackSent = false

    interface PaymentStatusListener {
        fun onPaymentTimeout(msg: String, status: String?)
        fun onBackBlocked()
    }

    fun setListener(listener: PaymentStatusListener) {
        this.listener = listener

        if (context is DoPaymentPreview) {
            host = context as DoPaymentPreview
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        vm = ViewModelProvider(
            this,
            GenericViewModelFactory<DoPaymentPreviewViewModel>(
                DoPaymentPreviewViewModel::class.java
            ) {
                DoPaymentPreviewViewModel(CommonRepositoryImp())
            }
        )[DoPaymentPreviewViewModel::class.java]
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {

        _binding = DialogPaymentQrBinding.inflate(
            LayoutInflater.from(context)
        )

        initObserver()
        setupButtonWithDialog()

        val dialog = MaterialAlertDialogBuilder(
            requireContext(),
            R.style.Theme_PaymentDialog
        )
            .setView(binding.root)
            .setCancelable(false)
            .create()

        dialog.setOnKeyListener { _, keyCode, event ->

            if (
                keyCode == KeyEvent.KEYCODE_BACK &&
                event.action == KeyEvent.ACTION_UP
            ) {
                listener?.onBackBlocked()
                true
            } else {
                false
            }
        }

        return dialog
    }

    private fun initObserver() {

        vm?.paymentStatusDetail?.observe(this) {

            Log.d("TAGPay", "Payment status API requested")

            if (!isAdded || _binding == null) {
                return@observe
            }

            if (it != null) {

                Log.d("TAGPay", "status: ${it.paymentStatus}")

                when (it.paymentStatus?.uppercase()) {

                    "NEW" -> {

                        isPaymentCompleted = false
                        isTransactionProcessing = true

                        binding.tvStatus.text = "Waiting for Payment"
                        binding.tvStatus.setTextColor(
                            resources.getColor(
                                R.color.session_expire_color,
                                null
                            )
                        )
                    }

                    "CHARGED" -> {

                        isPaymentCompleted = true
                        isTransactionProcessing = false

                        binding.tvStatus.text = "Successful"
                        binding.tvStatus.setTextColor(
                            resources.getColor(
                                R.color.successfull_color,
                                null
                            )
                        )

                        sendCallback(
                            Constant.PaymentSuccessful,
                            it.txnId
                        )
                    }

                    else -> {

                        isPaymentCompleted = true
                        isTransactionProcessing = false

                        binding.tvStatus.text = "Payment Failed"
                        binding.tvStatus.setTextColor(
                            resources.getColor(
                                R.color.failed_color,
                                null
                            )
                        )

                        sendCallback(
                            Constant.Failed,
                            it.paymentStatus
                        )
                    }
                }

            } else {

                isPaymentCompleted = false
                isTransactionProcessing = false

                binding.tvStatus.text = "Payment Initializing..."
                binding.tvStatus.setTextColor(
                    resources.getColor(
                        R.color.session_expire_color,
                        null
                    )
                )
            }
        }

        vm?.messageLiveData?.observe(this) {

            if (!isAdded || _binding == null) {
                return@observe
            }

            if (it.startsWith(Constant.PayStatusEmpty)) {

                isPaymentCompleted = false
                isTransactionProcessing = true

                host?.let { activity ->

                    Snackbar.make(
                        activity.bind.include.toolbar,
                        "Waiting Pay...",
                        Snackbar.LENGTH_SHORT
                    ).show()
                }

            } else {

                Toast.makeText(
                    requireContext(),
                    it,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun sendCallback(
        message: String,
        status: String?
    ) {

        if (callbackSent) {
            return
        }

        callbackSent = true

        timer?.cancel()

        listener?.onPaymentTimeout(
            message,
            status
        )

        dismissAllowingStateLoss()
    }

    private fun startTimer() {

        val totalMillis = 5 * 60 * 1000L

        timer = object : CountDownTimer(
            totalMillis,
            1000
        ) {

            override fun onTick(ms: Long) {

                if (_binding == null) {
                    return
                }

                val seconds = ms / 1000
                val min = seconds / 60
                val sec = seconds % 60

                binding.tvTimer.text = String.format(
                    "%02d:%02d",
                    min,
                    sec
                )
            }

            override fun onFinish() {

                if (isPaymentCompleted) {
                    return
                }

                isTransactionProcessing = false

                sendCallback(
                    Constant.Dismiss,
                    "QRTimeout"
                )
            }
        }.start()
    }

    private fun setupButtonWithDialog() {

        if (bitmap != null) {

            binding.ivQr.setImageBitmap(bitmap)
            binding.ivQr.adjustViewBounds = true
            binding.ivQr.scaleType = ImageView.ScaleType.FIT_CENTER
            binding.ivQr.setPadding(
                16,
                16,
                16,
                16
            )

            isTransactionProcessing = true
            isPaymentCompleted = false

            lifecycleScope.launch {

                delay(1500)

                if (isAdded && !isPaymentCompleted) {
                    startPaymentStatusPolling()
                }
            }

            startTimer()

        } else {

            Toast.makeText(
                requireContext(),
                "Could not decode image.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun startPaymentStatusPolling() {

        lifecycleScope.launch {

            delay(5000)

            val startTime = System.currentTimeMillis()
            val timeout = 2 * 60 * 1000L

            while (
                System.currentTimeMillis() - startTime < timeout &&
                !isPaymentCompleted &&
                isAdded
            ) {

                Log.d(
                    "TAGPay",
                    "Calling payment status API"
                )

                vm?.checkPaymentStatus(job)

                delay(5000L)
            }
        }
    }

    override fun onDestroyView() {

        timer?.cancel()
        timer = null

        _binding = null

        super.onDestroyView()
    }

    override fun onDetach() {

        host = null
        listener = null

        super.onDetach()
    }

    override fun onDismiss(dialog: DialogInterface) {

        timer?.cancel()

        super.onDismiss(dialog)
    }
}