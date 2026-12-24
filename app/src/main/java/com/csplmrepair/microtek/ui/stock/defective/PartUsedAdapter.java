package com.csplmrepair.microtek.ui.stock.defective;

import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.PartUsedModel;

import java.util.List;

public class PartUsedAdapter extends RecyclerView.Adapter<PartUsedAdapter.MyViewHolder> {

    private List<PartUsedModel> stockList;

    public class MyViewHolder extends RecyclerView.ViewHolder {

        public TextView snoTextView,partIdTextView,partNameTextView,qtyFreshTextView,qtyFaultyTextView;

        public MyViewHolder(View view) {
            super(view);
            snoTextView = (TextView) view.findViewById(R.id.snoTextView);
            partIdTextView = (TextView) view.findViewById(R.id.partIdTextView);
            partNameTextView = (TextView) view.findViewById(R.id.partNameTextView);
            qtyFreshTextView = (TextView) view.findViewById(R.id.qtyFreshTextView);
            qtyFaultyTextView = (TextView) view.findViewById(R.id.qtyFaultyTextView);

        }
    }


    public PartUsedAdapter(List<PartUsedModel> stockList) {
        this.stockList = stockList;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_part_used, parent, false);

        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        PartUsedModel stock = stockList.get(position);
        holder.snoTextView.setText(""+(position+1));
        holder.partIdTextView.setText(stock.getPartid());
        holder.partNameTextView.setText(stock.getPartname());
        holder.qtyFreshTextView.setText(stock.getDetailInvqty());
       /* holder.qtyFaultyTextView.setText(stock.getFaultyQty());*/
    }

    @Override
    public int getItemCount() {
        return stockList.size();
    }
}