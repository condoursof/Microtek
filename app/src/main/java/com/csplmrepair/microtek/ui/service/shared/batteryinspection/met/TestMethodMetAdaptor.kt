package com.csplmrepair.microtek.ui.service.shared.batteryinspection.met

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.csplmrepair.microtek.databinding.ActivityMetDataViewBinding
import com.csplmrepair.microtek.data.model.MetDataModels

class TestMethodMetAdaptor(val list:List<MetDataModels>) : RecyclerView.Adapter<TestMethodMetAdaptor.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
      return ActivityMetDataViewBinding.inflate(LayoutInflater.from(parent.context), parent, false).let{ ViewHolder(it) }
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
       holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size

    class ViewHolder(val binding: ActivityMetDataViewBinding): RecyclerView.ViewHolder(binding.root){
        fun bind(item: MetDataModels){
            binding.data = item
        }
    }
}