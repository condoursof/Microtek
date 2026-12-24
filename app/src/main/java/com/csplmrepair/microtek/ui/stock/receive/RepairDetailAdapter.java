package com.csplmrepair.microtek.ui.stock.receive;

import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.RepairDetailModel;

import java.util.List;

public class RepairDetailAdapter extends RecyclerView.Adapter<RepairDetailAdapter.MyViewHolder> {

    private List<RepairDetailModel> stockList;

    public class MyViewHolder extends RecyclerView.ViewHolder {

        public TextView snoTextView, probObservTextView, solGivTextView, partTextView, amount, qty, oldsrno, remark, repairable;
        public LinearLayout remak_layout, olds_layout, pcb_layout;

        public MyViewHolder(View view) {
            super (view);
            snoTextView = view.findViewById (R.id.snoTextView);
            probObservTextView = view.findViewById (R.id.probObservTextView);
            solGivTextView = view.findViewById (R.id.solGivTextView);
            partTextView = view.findViewById (R.id.partTextView);
            amount = view.findViewById (R.id.amount);
            qty = view.findViewById (R.id.qty);
            oldsrno = view.findViewById (R.id.oldsrno);
            remark = view.findViewById (R.id.remark);
            repairable = view.findViewById (R.id.repairable);
            remak_layout = view.findViewById (R.id.remak_layout);
            olds_layout = view.findViewById (R.id.olds_layout);
            pcb_layout = view.findViewById (R.id.pcb_layout);
        }
    }

    public RepairDetailAdapter(List<RepairDetailModel> stockList) {
        this.stockList = stockList;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from (parent.getContext ())
                .inflate (R.layout.row_part_used, parent, false);
        return new MyViewHolder (itemView);
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        RepairDetailModel stock = stockList.get (position);
        holder.snoTextView.setText ("" + (position + 1));
        if (stock.getFault_code ().isEmpty () || stock.getFault_code () == null || stock.getFault_code ().equals ("null")) {
            holder.probObservTextView.setText ("");
        } else {
            holder.probObservTextView.setText (stock.getFault_code ());
        }
        if (stock.getRepair_code ().isEmpty () || stock.getRepair_code () == null || stock.getRepair_code ().equals ("null")) {
            holder.solGivTextView.setText ("");
        } else {
            holder.solGivTextView.setText (stock.getRepair_code ());
        }
        if (stock.getPart_code ().isEmpty () || stock.getPart_code () == null || stock.getPart_code ().equals ("null")) {
            holder.partTextView.setText ("");
        } else {
            holder.partTextView.setText (stock.getCode () + "|" + stock.getPart_code ());
        }
        if (stock.getPartamount ().isEmpty () || stock.getPartamount () == null || stock.getPartamount ().equals ("null")) {
            holder.partTextView.setText ("");
        } else {
            holder.amount.setText (stock.getPartamount ());
        }

        if (stock.getQty ().isEmpty () || stock.getQty () == null || stock.getQty ().equals ("null")) {
            holder.qty.setText ("");
        } else {
            holder.qty.setText (stock.getQty ());
        }
        if (stock.getOldserail_no ().isEmpty () || stock.getOldserail_no () == null || stock.getOldserail_no ().equals ("null")) {
            holder.oldsrno.setText ("");
            holder.olds_layout.setVisibility (View.GONE);
        } else {
            holder.oldsrno.setText (stock.getOldserail_no ());
        }
        if (stock.getRemark ().isEmpty () || stock.getRemark () == null || stock.getRemark ().equals ("null")) {
            holder.remark.setText ("");
            holder.remak_layout.setVisibility (View.GONE);
        } else {
            holder.remark.setText (stock.getRemark ());

            if (stock.getPart_code ().equalsIgnoreCase ("SERVICE CHARGE")) {
                holder.remak_layout.setVisibility (View.GONE);
            }
        }
        if (stock.getPcb_repairable ().isEmpty () || stock.getPcb_repairable () == null || stock.getPcb_repairable ().equals ("null")) {
            holder.repairable.setText ("");
            holder.pcb_layout.setVisibility (View.GONE);
        } else {
            holder.repairable.setText (stock.getPcb_repairable ());
        }
    }

    @Override
    public int getItemCount() {
        return stockList.size ();
    }
}