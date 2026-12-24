package com.csplmrepair.microtek.ui.service.complaints.pending.inverter.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.PaymentPartModel;

import java.util.List;

public class PaymentPartAdapter extends RecyclerView.Adapter<PaymentPartAdapter.ViewHolder> {
    private List<PaymentPartModel> list;

    public PaymentPartAdapter(List<PaymentPartModel> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_payment_part, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        PaymentPartModel model = list.get(position);

        holder.txtPartName.setText(model.getPartName());
        holder.txtAmount.setText("₹" + model.getAmount());
        holder.txtQty.setText(model.getQty());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtPartName, txtAmount, txtQty;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtPartName = itemView.findViewById(R.id.txtPartName);
            txtAmount = itemView.findViewById(R.id.txtAmount);
            txtQty = itemView.findViewById(R.id.txtQty);
        }
    }
}
