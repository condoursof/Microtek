package com.csplmrepair.microtek.ui.service.complaints.pending.pay

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.databinding.FragmentPaymentUtilsBinding
import com.csplmrepair.microtek.ui.utils.SharedPrefs
import com.csplmrepair.microtek.ui.utils.Utils
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import kotlinx.serialization.Serializable

class PaymentUtilsFragment(val totalAmt: Double,val serviceCharge: Double) : Fragment() , View.OnClickListener {

    private lateinit var  binding: FragmentPaymentUtilsBinding
    private var  cashInHand: Double = 0.00
    private var  cardCharges: Double = 0.00
    private val  cardChargedPer: Double = 0.02
    private val upiPayReq = 1209
    private var sharedPrefs: SharedPrefs? = null

    @Serializable
    data class  ChequeDetails(val chequeNo: String,val bankName:String, val branchName:String, val ifscCode: String, val transactionRemark:String,val chequeImagePath:String)

    sealed class PaymentMode(val name: String){
        data class CASH(var cashHandingCharges:Double=0.00): PaymentMode("CASH")
        data object UPI: PaymentMode("UPI")
        data class CARD(var cardCharges: Double=0.00): PaymentMode("CARD")
        data class CHEQUE(var chequeDetails:ChequeDetails?=null): PaymentMode("CHEQUE")
        data class NetBanking(var transactionId:Double=0.00): PaymentMode("NetBanking")

    }

    override fun onClick(view: View?) {



        when (view?.id) {

            R.id.cashRadioBtn -> {


                val amt =totalAmt + cashInHand
                updateAmt(cashInHand,amt)

                setRadioFocus(PaymentMode.CASH(cashInHand))
                showRadioDetails(PaymentMode.CASH(cashInHand))

            }

            R.id.upiRadioBtn -> {
                updateAmt(0.00)
                setRadioFocus(PaymentMode.UPI)
                showRadioDetails(PaymentMode.UPI)

            }

            R.id.cardRadioBtn -> {
                val amt =totalAmt + cardCharges
                updateAmt(cardCharges, amt)
                setRadioFocus(PaymentMode.CARD(cardCharges))
                showRadioDetails(PaymentMode.CARD(cardCharges))

            }
            R.id.chequeRadioBtn -> {
                updateAmt(0.00)
                setRadioFocus(PaymentMode.CHEQUE())
                showRadioDetails(PaymentMode.CHEQUE())

            }
            R.id.netBankingRadioBtn -> {
                updateAmt(0.00)
                setRadioFocus(PaymentMode.NetBanking())
                showRadioDetails(PaymentMode.NetBanking())

            }
        }



    }

    private fun getCashInHand(): Double {

        if (totalAmt <= 1500) return 100.00
        if (totalAmt > 1500) return 200.00

        return 0.00
    }

    private fun getCardCharges(): Double  = totalAmt * cardChargedPer


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        sharedPrefs = SharedPrefs(getContext())
        binding = FragmentPaymentUtilsBinding.inflate(inflater,container,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initComponent()
        initListener()
    }

    private fun initComponent() {
        cashInHand = getCashInHand()
        cardCharges = getCardCharges()
    }

    private fun initView() {

        updateAmt(0.00)

        binding.cashRadioBtn.text =   PaymentMode.CASH().name
        binding.upiRadioBtn.text =    PaymentMode.UPI.name
        binding.cardRadioBtn.text =   PaymentMode.CARD().name
        binding.chequeRadioBtn.text = PaymentMode.CHEQUE().name
        binding.netBankingRadioBtn.text = PaymentMode.NetBanking().name

    }

    private fun updateAmt(charges: Double, totalValue: Double? = null,price: Double? = null) {

        val displayPrice = price ?: totalAmt
        val displayTotal = totalValue ?: totalAmt

        binding.priceAdditionalAmtTv.text = buildString {
            append(displayPrice)
            append("\n")
            append(charges)
        }
        binding.totalAmtTv.text = displayTotal.toString()
    }
    private fun initListener() {

        binding.cashRadioBtn.setOnClickListener(this)
        binding.upiRadioBtn.setOnClickListener(this)
        binding.cardRadioBtn.setOnClickListener(this)
        binding.chequeRadioBtn.setOnClickListener(this)
        binding.netBankingRadioBtn.setOnClickListener(this)


        binding.upiPayBtn.setOnClickListener {
            val upiUri = ("upi://pay?pa=8826244027@axl" +
                    "&pn=Your Business Name" +
                    "&tn=Order Payment" +
                    "&am=${binding.totalAmtTv.text}" +
                    "&cu=INR").toUri()

            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = upiUri

            val chooser = Intent.createChooser(intent, "Pay with")

            startActivityForResult(chooser, upiPayReq)
        }

    }
    private fun showRadioDetails(paymentMode: PaymentMode) {

        when (paymentMode) {

            is PaymentMode.CASH -> {

                binding.cashDetailsLty.visibility = VISIBLE

                binding.upiDetailsLty.visibility = GONE
                binding.cardDetailsLty.visibility = GONE
                binding.chequeDetailsLty.visibility = GONE

                binding.transactionLty.visibility = GONE

            }
            is PaymentMode.UPI -> {

                binding.cashDetailsLty.visibility = GONE

                binding.upiDetailsLty.visibility = VISIBLE
                binding.cardDetailsLty.visibility = GONE
                binding.chequeDetailsLty.visibility = GONE

                binding.transactionLty.visibility = VISIBLE

                val bitmap = generateUpiQr(
                    "8826244027@axl",
                    "Kajal  Testing",
                    totalAmt.toString(),
                    "Invoice Payment"
                )

                binding.ivQrCode.setImageBitmap(bitmap)

            }
            is PaymentMode.CARD -> {

                binding.cashDetailsLty.visibility = GONE

                binding.upiDetailsLty.visibility = GONE
                binding.cardDetailsLty.visibility = VISIBLE
                binding.chequeDetailsLty.visibility = GONE

                binding.transactionLty.visibility = VISIBLE

            }

            is PaymentMode.CHEQUE -> {

                binding.cashDetailsLty.visibility = GONE

                binding.upiDetailsLty.visibility = GONE
                binding.cardDetailsLty.visibility = GONE
                binding.chequeDetailsLty.visibility = VISIBLE

                binding.transactionLty.visibility = GONE

            }


            is PaymentMode.NetBanking -> {

                binding.cashDetailsLty.visibility = GONE

                binding.upiDetailsLty.visibility = GONE
                binding.cardDetailsLty.visibility = GONE
                binding.chequeDetailsLty.visibility = GONE

                binding.transactionLty.visibility = VISIBLE

            }
        }
    }

    private fun setRadioFocus(paymentMode: PaymentMode){

        when (paymentMode) {

            is PaymentMode.CASH -> {

                binding.cashRadioBtn.isChecked = true
                binding.upiRadioBtn.isChecked = false
                binding.cardRadioBtn.isChecked = false
                binding.chequeRadioBtn.isChecked = false
                binding.netBankingRadioBtn.isChecked = false

                binding.cashRadioBtn.setTypeface(null, Typeface.BOLD)
                binding.upiRadioBtn.setTypeface(null, Typeface.NORMAL)
                binding.cardRadioBtn.setTypeface(null, Typeface.NORMAL)
                binding.chequeRadioBtn.setTypeface(null, Typeface.NORMAL)
                binding.netBankingRadioBtn.setTypeface(null, Typeface.NORMAL)

                binding.cashRadioBtn.setTextColor(activity?.resources?.getColor(R.color.black, null) ?: Color.BLACK)
                binding.upiRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)
                binding.cardRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)
                binding.chequeRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)
                binding.netBankingRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)


            }
            is PaymentMode.UPI -> {

                binding.cashRadioBtn.isChecked = false
                binding.upiRadioBtn.isChecked = true
                binding.cardRadioBtn.isChecked = false
                binding.chequeRadioBtn.isChecked = false
                binding.netBankingRadioBtn.isChecked = false


                binding.cashRadioBtn.setTypeface(null, Typeface.NORMAL)
                binding.upiRadioBtn.setTypeface(null, Typeface.BOLD)
                binding.cardRadioBtn.setTypeface(null, Typeface.NORMAL)
                binding.chequeRadioBtn.setTypeface(null, Typeface.NORMAL)
                binding.netBankingRadioBtn.setTypeface(null, Typeface.NORMAL)

                binding.cashRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)
                binding.upiRadioBtn.setTextColor(activity?.resources?.getColor(R.color.black, null) ?: Color.BLACK)
                binding.cardRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)
                binding.chequeRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)
                binding.netBankingRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)

            }
            is PaymentMode.CARD -> {

                binding.cashRadioBtn.isChecked = false
                binding.upiRadioBtn.isChecked = false
                binding.cardRadioBtn.isChecked = true
                binding.chequeRadioBtn.isChecked = false
                binding.netBankingRadioBtn.isChecked = false


                binding.cashRadioBtn.setTypeface(null, Typeface.NORMAL)
                binding.upiRadioBtn.setTypeface(null, Typeface.NORMAL)
                binding.cardRadioBtn.setTypeface(null, Typeface.BOLD)
                binding.chequeRadioBtn.setTypeface(null, Typeface.NORMAL)
                binding.netBankingRadioBtn.setTypeface(null, Typeface.NORMAL)

                binding.cashRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)
                binding.upiRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)
                binding.cardRadioBtn.setTextColor(activity?.resources?.getColor(R.color.black, null) ?: Color.BLACK)
                binding.chequeRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)
                binding.netBankingRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)


            }

            is PaymentMode.CHEQUE -> {

                binding.cashRadioBtn.isChecked = false
                binding.upiRadioBtn.isChecked = false
                binding.cardRadioBtn.isChecked = false
                binding.chequeRadioBtn.isChecked = true
                binding.netBankingRadioBtn.isChecked = false


                binding.cashRadioBtn.setTypeface(null, Typeface.NORMAL)
                binding.upiRadioBtn.setTypeface(null, Typeface.NORMAL)
                binding.cardRadioBtn.setTypeface(null, Typeface.NORMAL)
                binding.chequeRadioBtn.setTypeface(null, Typeface.BOLD)
                binding.netBankingRadioBtn.setTypeface(null, Typeface.NORMAL)

                binding.cashRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)
                binding.upiRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)
                binding.cardRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)
                binding.chequeRadioBtn.setTextColor(activity?.resources?.getColor(R.color.black, null) ?: Color.BLACK)
                binding.netBankingRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)

            }
            is PaymentMode.NetBanking -> {

                binding.cashRadioBtn.isChecked = false
                binding.upiRadioBtn.isChecked = false
                binding.cardRadioBtn.isChecked = false
                binding.chequeRadioBtn.isChecked = false
                binding.netBankingRadioBtn.isChecked = true


                binding.cashRadioBtn.setTypeface(null, Typeface.NORMAL)
                binding.upiRadioBtn.setTypeface(null, Typeface.NORMAL)
                binding.cardRadioBtn.setTypeface(null, Typeface.NORMAL)
                binding.chequeRadioBtn.setTypeface(null, Typeface.NORMAL)
                binding.netBankingRadioBtn.setTypeface(null, Typeface.BOLD)

                binding.cashRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)
                binding.upiRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)
                binding.cardRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)
                binding.chequeRadioBtn.setTextColor(activity?.resources?.getColor(R.color.grey_text, null) ?: Color.GRAY)
                binding.netBankingRadioBtn.setTextColor(activity?.resources?.getColor(R.color.black, null) ?: Color.BLACK)

            }
        }
    }
    @Deprecated("Deprecated in Java")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == upiPayReq) {
            val response = data?.getStringExtra("response") ?: data?.run {
                // Some apps return the response in the data string itself
                dataString
            }
            if (response != null) {
                val status = response.lowercase()
                if (status.contains("success")) {
                    Toast.makeText(requireContext(), "Payment Successful", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Payment Failed or Cancelled", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "No response from UPI app", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun generateUpiQr(
        upiId: String,
        name: String,
        amount: String,
        note: String
    ): Bitmap {

        val upiUri = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", upiId)
            .appendQueryParameter("pn", name)
            .appendQueryParameter("tn", note)
            .appendQueryParameter("am", amount)
            .appendQueryParameter("cu", "INR")
            .build()
            .toString()

        val bitMatrix = MultiFormatWriter().encode(
            upiUri,
            BarcodeFormat.QR_CODE,
            800,
            800
        )

        val width = bitMatrix.width
        val height = bitMatrix.height

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)

        for (x in 0 until width) {
            for (y in 0 until height) {
                bitmap.setPixel(
                    x,
                    y,
                    if (bitMatrix[x, y])
                        Color.BLACK
                    else
                        Color.WHITE
                )
            }
        }

        return bitmap
    }

    override fun onResume() {
        super.onResume()
        Utils.checkSimValidation(context, sharedPrefs)
    }

}