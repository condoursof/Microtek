package com.csplmrepair.microtek.ui.service.complaints.pending.addon

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.data.model.ItemModel
import com.csplmrepair.microtek.databinding.AddOnItemBinding
import com.csplmrepair.microtek.ui.service.amc.NewAmcActivity
import com.csplmrepair.microtek.ui.service.complaints.pending.addon.part.PartEstimationActivity
import com.csplmrepair.microtek.ui.utils.Constants

class AddOnAdapter(
    val jobNumber: String,
    val list: List<ItemModel>,
    val isValidSerial: String?,
    val engID: String?,
    val allowed: Boolean,
    val paymentDone: Boolean
) : RecyclerView.Adapter<AddOnAdapter.AddOnViewHolder>() {

    fun interface ItemClickedListener {
        fun onItemClick()
    }
    private lateinit var itemClickedListener:ItemClickedListener

    fun setOnCancelItemClickListener(listener: ItemClickedListener) {
        this.itemClickedListener = listener
    }

    class AddOnViewHolder(val view: AddOnItemBinding,val itemClickedListener: ItemClickedListener? = null) : RecyclerView.ViewHolder(view.root) {


        fun bind(
            item: ItemModel,
            jobNumber: String,
            isValidSerial: String?,
            engID: String?,
            allowed: Boolean,
            paymentDone: Boolean
        ) {
           view.data = item
           view.rootCard.setOnClickListener {
              item.serialNo?.let { it1 ->
                  if((!item.serialNo.startsWith("Z") && isValidSerial == "FALSE")|| (allowed && isValidSerial == "FALSE")){

                      if(item.title.startsWith(Constants.PART_EST) ){
                          if(paymentDone){
                              Toast.makeText(view.root.context,view.root.context.resources.getString(R.string.payment_done_msg_qts), Toast.LENGTH_SHORT).show()
                          }else if(valid(item)){
                              val intent = Intent(view.root.context, PartEstimationActivity::class.java)
                              intent.putExtra("jobNo",jobNumber)
                              view.root.context.startActivity(intent)
                          }else{
                              Toast.makeText(view.root.context,view.root.context.resources.getString(R.string.wty_error), Toast.LENGTH_SHORT).show()
                          }
                      }
                      else if(item.title.startsWith(Constants.AMC_EST)){
                          val intent = Intent(view.root.context, NewAmcActivity::class.java)
                          intent.putExtra("url", "https://microtek.cancrm.in/asp/amc_make_eapp_estimate.php?eid=$engID")
                          view.root.context.startActivity(intent)
                      }
                      else if(item.title.startsWith(Constants.UPDATE_CALL_TYPE)){
                          itemClickedListener?.onItemClick()
                      }
                      else{
                          Toast.makeText(view.root.context,"Invalid selection. Please contact admin.", Toast.LENGTH_SHORT).show()
                      }

                  }else{
                      Toast.makeText(view.root.context,"Kindly validate the serial number first.", Toast.LENGTH_SHORT).show()
                  }
              }


           }
        }

        private fun valid(item: ItemModel): Boolean{
            if(item.wtyStatus.isNullOrEmpty()){
                Toast.makeText(view.root.context,view.root.context.resources.getString(R.string.wty_empty), Toast.LENGTH_SHORT).show()
                return false
            }
            if(item.wtyStatus == "IN"){
                Toast.makeText(view.root.context,view.root.context.resources.getString(R.string.wty_error), Toast.LENGTH_SHORT).show()
                return false
            }
            return true
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddOnViewHolder {
       return AddOnViewHolder(DataBindingUtil.inflate(LayoutInflater.from(parent.context),R.layout.add_on_item,parent,false),itemClickedListener)
    }

    override fun onBindViewHolder(holder: AddOnViewHolder, position: Int) {
        holder.bind(list[position],jobNumber,isValidSerial,engID,allowed,paymentDone)
    }

    override fun getItemCount(): Int = list.size

}


