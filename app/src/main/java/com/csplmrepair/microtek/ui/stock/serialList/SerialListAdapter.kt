package com.csplmrepair.microtek.ui.stock.serialList

import com.csplmrepair.microtek.databinding.SerialItemViewBinding
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.csplmrepair.microtek.data.model.SerialListOKQtyResponse

class SerialListAdapter(
    private val list: List<SerialListOKQtyResponse>,
    private val onClick: (SerialListOKQtyResponse) -> Unit
) : RecyclerView.Adapter<SerialListAdapter.SerialViewHolder>() {

    inner class SerialViewHolder(private val binding: SerialItemViewBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SerialListOKQtyResponse) {
            binding.partcodeTv.text = item.partcode
            binding.serialTv.text = item.srNo
            binding.serialTypeTv.text = item.stockType

            binding.root.setOnClickListener {
               // onClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SerialViewHolder {
        val binding = SerialItemViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SerialViewHolder(binding)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: SerialViewHolder, position: Int) {
        holder.bind(list[position])
    }
}