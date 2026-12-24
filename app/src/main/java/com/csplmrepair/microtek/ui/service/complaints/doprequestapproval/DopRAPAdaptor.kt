package com.csplmrepair.microtek.ui.service.complaints.doprequestapproval

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.data.model.OptimizedComplaintMasterModel
import com.csplmrepair.microtek.databinding.RplApprovedViewBinding
import com.csplmrepair.microtek.ui.service.complaints.close.ClosedView
/*RAP => RequestApprovalPending */
class DopRAPAdaptor(var rplApprovedList: ArrayList<OptimizedComplaintMasterModel>, val context: Context, val flag:String) :
    RecyclerView.Adapter<DopRAPAdaptor.MViewHolder>()
{

    private  var listener: CancelItemListener?=null
    private lateinit var viewType: CancelationView

    enum class CancelationView{
        DOP_REQUEST_APPROVAL_PENDING,INSTALLATION_CANCEL,CANCEL_PENDING_COMPLAINT,
    }

    fun setViewType(viewType:CancelationView){
        this.viewType = viewType
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding: RplApprovedViewBinding = DataBindingUtil.inflate(inflater, R.layout.rpl_approved_view, parent, false)
        return MViewHolder(binding)
    }

    override fun getItemCount(): Int = rplApprovedList.size

    override fun onBindViewHolder(holder: MViewHolder, position: Int) {
        Log.d("onBindViewHolder", "onBindViewHolder: $position")

        holder.bind(rplApprovedList[position],context,flag,viewType,listener)
    }

    fun updateData(rplApprovedList: List<OptimizedComplaintMasterModel>) {
        this.rplApprovedList.clear()
        this.rplApprovedList.addAll(rplApprovedList)
        notifyDataSetChanged()

    }

    class MViewHolder(private val binding: RplApprovedViewBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(
            item: OptimizedComplaintMasterModel,
            context: Context,
            flag: String,
            viewType: CancelationView,
            listener: CancelItemListener?
        ) {
            binding.data = item
            binding.executePendingBindings()
            if(viewType.equals(CancelationView.CANCEL_PENDING_COMPLAINT)){
               binding.reSendLink.visibility = View.VISIBLE
               binding.reSendLink.setOnClickListener { listener?.resendLinkListener(item.getJobNo()) }
            }else{
                binding.reSendLink.visibility = View.GONE

            }

            if (item.getModel().equals("BTR", ignoreCase = true)) {
                binding.btrTv.setText(R.string.btr)
                binding.categoryImage.setImageResource(R.drawable.battery_charging)
            } else {
                binding.btrTv.setText(R.string.invetor)
                binding.categoryImage.setImageResource(R.drawable.high_voltage)
            }
            binding.root.setOnClickListener {

                val job_no: String = item.getJobNo()

                val i1 = Intent(context, ClosedView::class.java)
                i1.putExtra("id", job_no)
                i1.putExtra("btr_flag", item.getBtrFlag())
                i1.putExtra("flag",flag)
                context.startActivity(i1)
            }
        }



    }


    interface CancelItemListener{
        fun resendLinkListener(jobNo: String)
    }
    fun setOnCancelItemListener(listener: CancelItemListener){
        this.listener = listener
    }
}