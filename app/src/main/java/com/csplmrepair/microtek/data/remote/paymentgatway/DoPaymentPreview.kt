package com.csplmrepair.microtek.data.remote.paymentgatway

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.data.imp.CommonRepositoryImp
import com.csplmrepair.microtek.databinding.ActivityDoPaymentPreviewBinding
import com.csplmrepair.microtek.ui.base.BaseActivity
import com.csplmrepair.microtek.ui.base.GenericViewModelFactory
import com.csplmrepair.microtek.ui.server.getToolbarHeading
import com.csplmrepair.microtek.ui.service.complaints.pending.Pending
import com.csplmrepair.microtek.ui.service.complaints.pending.inverter.PendingEdit
import com.csplmrepair.microtek.ui.utils.Constant
import com.csplmrepair.microtek.ui.utils.QrUtils
import com.csplmrepair.microtek.ui.utils.SharedPrefs
import com.csplmrepair.microtek.ui.utils.Utils
import com.csplmrepair.microtek.ui.utils.validation.validateAmount
import com.csplmrepair.microtek.ui.utils.validation.validateContactNo
import com.csplmrepair.microtek.ui.utils.validation.validateCustomerID
import com.csplmrepair.microtek.ui.utils.validation.validateJobNo
import com.google.android.material.snackbar.Snackbar

class DoPaymentPreview :
    BaseActivity<ActivityDoPaymentPreviewBinding, DoPaymentPreviewViewModel>(),
    PaymentDialogFragment.PaymentStatusListener {

    private var totalAmt: String? = null
    private var customerId: String? = null
    private var customerName: String? = null
    private var customerPhone: String? = null
    private var paymentMode: String = ""

    private var isTransactionProcessing = false

    private var qrDialog: AlertDialog? = null
    private var qrImageView: ImageView? = null
    private var dialog: PaymentDialogFragment? = null

    private var isFirstTime = true
    private var reGenenrate = false
    private var refresh = false

    private lateinit var sp: SharedPrefs

    private var isFailed: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->

            val systemBars =
                insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        initComponent()
        initListener()
        initObserver()
        checkIfPaymentAlreadyDone()
    }

    private fun initComponent() {

        sp = SharedPrefs(this)

        var jobNo: String? = ""

        try {

            val additionalAmt = intent.getStringExtra("additional_amt")

            jobNo = intent.getStringExtra("jobNo")

            totalAmt = intent.extras?.getString("total_amt", "1.11")
            customerId = intent.getStringExtra("customerId")
            customerName = intent.extras?.getString("name")
            customerPhone = intent.getStringExtra("mobile")
            paymentMode = intent.getStringExtra("paymentMode") ?: ""
            bind.cusName.text = intent.getStringExtra("name")
            bind.cusPhone.text = intent.getStringExtra("mobile")
            bind.additionAmt.text = additionalAmt
            bind.jobNo.text = jobNo
            bind.paymentMode.text = paymentMode
            bind.totalAmt.text = totalAmt

            totalAmt?.toDouble()?.minus(additionalAmt?.toDouble() ?: 0.00)
                ?.let {
                    if (it > 0) {
                        bind.productAmt.text =
                            it.toString()
                    }
                }

        } catch (e: Exception) {

            Log.e(
                "DoPaymentPreview",
                "initComponent",
                e
            )
        }

        bind.include.toolbarTitle.text = getToolbarHeading("Do Payment", jobNo ?: "")
    }

    /*DynamicPayment hide kajal 26Nov2026*/
    private fun isUPIPayment(): Boolean {

       // return paymentMode.equals("BY UPI", ignoreCase = true) || paymentMode.equals("UPI", ignoreCase = true)
        return false
    }

    private fun checkIfPaymentAlreadyDone() {

        bind.generateQrRadioBtn.isChecked = true

        vm.checkPaymentStatus(
            jobNo = bind.jobNo.text.toString()
        )
    }

    private fun initObserver() {

        vm.paymentStatusDetail.observe(this) {

            bind.errorImg.setImageDrawable(null)
            bind.space3.text = ""

            if (it != null) {

                if (
                    it.paymentStatus.equals(
                        "CHARGED",
                        ignoreCase = true
                    )
                ) {

                    isTransactionProcessing = false
                    qrImageView = null

                    dialog?.dismiss()
                    dialog = null

                    paymentSucessfull()

                    val intent =
                        Intent(
                            this,
                            PendingEdit::class.java
                        )

                    intent.putExtra(
                        "status",
                        it.txnId
                    )

                    setResult(
                        Constant.PENDING_RETURN,
                        intent
                    )

                    finish()

                } else {

                    isTransactionProcessing = true

                    if (isFirstTime) {

                        if (isUPIPayment()) {
                            startGeneratingUPIQR()
                        } else {
                            startGenratingQR()
                        }

                        isFirstTime = false

                    } else if (refresh) {

                        payFailedIntent()
                        refresh = false

                    } else if (reGenenrate) {

                        if (isUPIPayment()) {
                            startGeneratingUPIQR()
                        } else {
                            startGenratingQR()
                        }

                        reGenenrate = false
                    }
                }

            } else {

                isTransactionProcessing = true

                if (isFirstTime) {

                    if (isUPIPayment()) {
                        startGeneratingUPIQR()
                    } else {
                        startGenratingQR()
                    }

                    isFirstTime = false

                } else if (refresh) {

                    payFailedIntent()
                    refresh = false

                } else if (reGenenrate) {

                    if (isUPIPayment()) {
                        startGeneratingUPIQR()
                    } else {
                        startGenratingQR()
                    }

                    reGenenrate = false
                }
            }
        }

        vm.paymentDetailsLive4Data.observe(this) {

            convertLinkToBitmap(
                it?.paymentLinks?.web
            )
        }

        vm.upiQRResponse.observe(this) { response ->

            if (
                response?.status == true && !response.upi_string.isNullOrEmpty()
            ) {

                convertUPILinkToBitmap(
                    response.upi_string
                )

            } else {

                isTransactionProcessing = false
                showPaymentBtn(true)

                Toast.makeText(
                    this,
                    response?.message
                        ?: "UPI QR generation failed",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        vm.messageLiveData.observe(this) {

            bind.progressBar.visibility =
                View.GONE

            if (
                it.startsWith(
                    Constant.PayStatusEmpty
                )
            ) {

                isTransactionProcessing = true

                if (isFirstTime) {

                    if (isUPIPayment()) {
                        startGeneratingUPIQR()
                    } else {
                        startGenratingQR()
                    }

                    isFirstTime = false

                } else if (refresh) {

                    payFailedIntent()
                    refresh = false

                } else if (reGenenrate) {

                    if (isUPIPayment()) {
                        startGeneratingUPIQR()
                    } else {
                        startGenratingQR()
                    }

                    reGenenrate = false
                }

            } else if (
                it.startsWith(
                    Constant.LinkNotFound
                )
            ) {

                isTransactionProcessing = false

                Toast.makeText(
                    this,
                    "Payment QR Link Not Found,Please try again.",
                    Toast.LENGTH_SHORT
                ).show()

                isFailed(
                    "QR Link Not Found",
                    resources.getColor(
                        R.color.appRedColor,
                        null
                    )
                )

                bind.backBtn.text =
                    "Back/Regenerate QR"

            } else {

                Toast.makeText(
                    this,
                    it,
                    Toast.LENGTH_SHORT
                ).show()

                isFailed(
                    it,
                    resources.getColor(
                        R.color.appRedColor,
                        null
                    )
                )
            }
        }

        vm.errorLiveData.observe(this) {

            Toast.makeText(
                this,
                it,
                Toast.LENGTH_SHORT
            ).show()
        }

        vm.loaderLiveData.observe(this) {

            bind.progressBar.visibility =
                if (it) View.VISIBLE
                else View.GONE
        }
    }

    private fun initListener() {

        bind.include.toolbarBack.setOnClickListener {

            if (isTransactionProcessing) {

                Snackbar.make(
                    bind.main,
                    "Transaction is in progress,Please wait...",
                    Snackbar.LENGTH_SHORT
                ).show()

            } else {

                finish()
            }
        }

        bind.backBtn.setOnClickListener {

//            if (isUPIPayment()) {
//
//                startGeneratingUPIQR()
//
//            } else {

            reGenenrate = false
            refresh = true

            vm.checkPaymentStatus(
                bind.jobNo.text.toString()
            )

        }

        bind.refreshBtn.setOnClickListener {

            refresh = true

            vm.checkPaymentStatus(
                bind.jobNo.text.toString()
            )
        }

        bind.reGenerateQRBtn.setOnClickListener {

            isFailed = false
            reGenenrate = true

            bind.errorImg.setImageDrawable(null)
            bind.space3.text = ""

            if (isUPIPayment()) {

                startGeneratingUPIQR()

                reGenenrate = false

            }
            else {

                vm.checkPaymentStatus(jobNo = bind.jobNo.text.toString())
            }
        }
    }

    private fun startGenratingQR() {

        bind.errorImg.setImageDrawable(null)

        isFailed(
            "",
            resources.getColor(
                R.color.white,
                null
            )
        )

        if (isPaymentRequestDetailsValid()) {

            vm.getPaymentQR(
                sp.engId
            )

        } else {

            showPaymentBtn(true)
        }
    }

    private fun startGeneratingUPIQR() {

        bind.errorImg.setImageDrawable(null)
        bind.space3.text = ""

        val jobNo =
            bind.jobNo.text.toString()

        val customer = customerId ?: ""

        val amount = totalAmt ?: ""

        if (
            !vm.validateData(
                validateJobNo(jobNo)
            )
        ) {

            paymentInvalidAmt(
                "Invalid Job No"
            )

            isTransactionProcessing = false
            showPaymentBtn(true)

            return
        }

        if (
            !vm.validateData(
                validateAmount(amount)
            )
        ) {

            paymentInvalidAmt(
                "Invalid Amount"
            )

            isTransactionProcessing = false
            showPaymentBtn(true)

            return
        }

        if (
            !vm.validateData(
                validateCustomerID(customer)
            )
        ) {

            paymentInvalidAmt(
                "Invalid Customer ID"
            )

            isTransactionProcessing = false
            showPaymentBtn(true)

            return
        }

        isTransactionProcessing = true

        vm.generateUPIQR(
            jobNo = jobNo,
            customerId = customer,
            amount = amount,
            engId = sp.engId,
            contact = customerPhone ?: "",
            token = sp.appToken,
        )
    }

    private fun isPaymentRequestDetailsValid(): Boolean {

        if (
            !vm.validateData(
                validateJobNo(
                    bind.jobNo.text.toString()
                )
            )
        ) {

            paymentInvalidAmt(
                "Invalid Job No"
            )

            return false
        }

        if (
            !vm.validateData(
                validateAmount(totalAmt)
            )
        ) {

            paymentInvalidAmt(
                "Invalid Amount"
            )

            return false
        }

        if (
            !vm.validateData(
                validateCustomerID(customerId)
            )
        ) {

            paymentInvalidAmt(
                "Invalid Customer ID"
            )

            return false
        }

        if (
            !vm.validateData(
                validateContactNo(customerPhone)
            )
        ) {

            paymentInvalidAmt(
                "Invalid Customer Phone"
            )

            return false
        }

        return true
    }

    private fun convertLinkToBitmap(
        url: String?
    ) {

        val color =
            resources.getColor(
                R.color.appRedColor,
                null
            )

        if (
            url.isNullOrEmpty()
        ) {

            showPaymentBtn(true)

            isTransactionProcessing = false

            isFailed(
                "QR Link Not Found",
                color
            )

            return
        }

        val qrBitmap =
            QrUtils.generateQr(
                url,
                1000
            )

        if (qrBitmap != null) {

            dialog =
                PaymentDialogFragment(
                    qrBitmap,
                    bind.jobNo.text.toString()
                )

            dialog?.setListener(this)

            dialog?.show(
                supportFragmentManager,
                "PaymentDialog"
            )

        } else {

            showPaymentBtn(true)

            isTransactionProcessing = false

            isFailed(
                "Failed to create QR code",
                color
            )
        }
    }

    private fun convertUPILinkToBitmap(
        upiString: String
    ) {

        val color =
            resources.getColor(
                R.color.appRedColor,
                null
            )

        if (
            !upiString.startsWith(
                "upi://pay",
                ignoreCase = true
            )
        ) {

            showPaymentBtn(true)

            isTransactionProcessing = false

            isFailed(
                "Invalid UPI QR String",
                color
            )

            return
        }

        val qrBitmap =
            QrUtils.generateQr(
                upiString,
                1000
            )

        if (qrBitmap != null) {

            dialog =
                PaymentDialogFragment(
                    qrBitmap,
                    bind.jobNo.text.toString()
                )

            dialog?.setListener(this)

            dialog?.show(
                supportFragmentManager,
                "PaymentDialog"
            )

        } else {

            showPaymentBtn(true)

            isTransactionProcessing = false

            isFailed(
                "Failed to create UPI QR code",
                color
            )
        }
    }

    fun showPaymentBtn(
        boolean: Boolean
    ) {

        if (boolean) {

            bind.reGenerateQRBtn.visibility =
                View.VISIBLE

            bind.progressBar.visibility =
                View.GONE

        } else {

            bind.reGenerateQRBtn.visibility =
                View.GONE

            bind.progressBar.visibility =
                View.VISIBLE
        }
    }

    fun showQR(
        boolean: Boolean
    ) {

        if (!boolean) {
            dialog?.dismiss()
        }
    }

    override fun getViewModel():
            DoPaymentPreviewViewModel {

        return ViewModelProvider(
            this,
            GenericViewModelFactory<DoPaymentPreviewViewModel>(
                DoPaymentPreviewViewModel::class.java
            ) {
                DoPaymentPreviewViewModel(
                    CommonRepositoryImp()
                )
            }
        )[DoPaymentPreviewViewModel::class.java]
    }

    override fun getViewBinding():
            ActivityDoPaymentPreviewBinding {

        return ActivityDoPaymentPreviewBinding.inflate(
            layoutInflater
        )
    }

    override fun onPaymentTimeout(
        msg: String,
        status: String?
    ) {

        bind.errorImg.setImageDrawable(null)
        bind.space3.text = ""

        if (msg == Constant.PaymentSuccessful) {

            showQR(false)

            paymentSucessfull()

            val intent =
                Intent(
                    this@DoPaymentPreview,
                    Pending::class.java
                )

            intent.putExtra(
                "status",
                status
            )

            setResult(
                Constant.PENDING_RETURN,
                intent
            )

            finish()

        } else if (
            msg == Constant.Failed
        ) {

            isFailed = true

            showQR(false)

            paymentFailed()

        } else if (
            msg == Constant.Dismiss &&
            !isFailed
        ) {

            qrDissmiss()

        } else {

            showQR(false)

            paymentFailed()
        }
    }

    private fun paymentFailed() {

        bind.errorImg.setImageResource(
            R.drawable.payment_failed
        )

        isFailed(
            "Payment Failed",
            resources.getColor(
                R.color.appRedColor
            )
        )
    }

    private fun paymentSucessfull() {

        bind.errorImg.setImageDrawable(null)

        isFailed(
            "Payment Successfull",
            resources.getColor(
                R.color.successfull_color
            )
        )
    }

    private fun paymentInvalidAmt(
        s: String
    ) {

        bind.errorImg.setImageResource(
            R.drawable.payment_failed
        )

        isFailed(
            "Invalid Details $s",
            resources.getColor(
                R.color.appRedColor
            )
        )
    }

    private fun qrDissmiss() {

        bind.errorImg.setImageResource(
            R.drawable.session_expire_rv_bg
        )

        isFailed(
            "Session Expired",
            resources.getColor(
                R.color.charger_bg_color
            )
        )
    }

    override fun onBackBlocked() {

        Toast.makeText(
            this,
            "transaction is processing",
            Toast.LENGTH_SHORT
        ).show()

        Snackbar.make(
            findViewById(android.R.id.content),
            "You cannot close this screen until timer ends",
            Snackbar.LENGTH_SHORT
        ).show()

        payFailedIntent()
    }

    private fun payFailedIntent() {

        val intent =
            Intent(
                this@DoPaymentPreview,
                Pending::class.java
            )

        intent.putExtra(
            "status",
            ""
        )

        if (isFailed) {

            setResult(
                Constant.PAY_FAILED,
                intent
            )

        } else {

            setResult(
                Constant.PAY_SESSION_EXPIRE,
                intent
            )
        }

        finish()
    }

    private fun isFailed(
        status: String,
        color: Int
    ) {

        bind.space3.text = status
        bind.space3.setTextColor(color)
    }
}