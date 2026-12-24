package com.csplmrepair.microtek.ui.stock.defective;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.csplmrepair.microtek.data.model.PartModel;

import java.util.ArrayList;

public class PartAdapter extends RecyclerView.Adapter<PartAdapter.MyViewHolder> {

    Context context;
    ArrayList<PartModel> arrayList;

    public PartAdapter(Context context, ArrayList<PartModel> partModels){
        this.context = context;
        this.arrayList = partModels;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

    }

    @Override
    public int getItemCount() {
        return arrayList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }
}
