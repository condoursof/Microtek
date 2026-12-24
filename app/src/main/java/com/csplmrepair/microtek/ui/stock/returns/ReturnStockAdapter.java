package com.csplmrepair.microtek.ui.stock.returns;

import android.media.Image;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.Stock;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReturnStockAdapter extends RecyclerView.Adapter<ReturnStockAdapter.MyViewHolder> {

    private final List<Stock> stockList;
    private final int id;
    private final ArrayList<Stock> filterList;

    public ReturnStockAdapter(List<Stock> stockList, int id) {
        this.stockList = stockList;
        this.id = id;
        this.filterList = new ArrayList<> ();
        this.filterList.addAll (stockList);
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from (parent.getContext ())
                .inflate (R.layout.return_stock_row, parent, false);
        return new MyViewHolder (itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        Stock stock = stockList.get (position);
        holder.partIdTextView.setText (stock.getPartid ());
        holder.partNameTextView.setText (stock.getPartname ());
        if (id == 1) {
            holder.qtyFreshTextView.setText (stock.getFreshQty ());
        } else {
            holder.qtyFreshTextView.setText (stock.getFaultyQty ());
        }
        holder.qty.setText (stock.getReturnQty ());
        //stock.setReturnQty("0");
    }

    @Override
    public int getItemCount() {
        return stockList.size ();
    }

    // Filter Class
    public void filterData(String charText) {
        charText = charText.toLowerCase (Locale.getDefault ());
        stockList.clear ();
        if (charText.length () == 0) {
            stockList.addAll (filterList);
        } else {
            for (Stock wp : filterList) {
                if (wp.getPartid ().toLowerCase (Locale.getDefault ()).contains (charText) || wp.getPartname ().toLowerCase (Locale.getDefault ()).contains (charText) || wp.getPartSerial().toLowerCase (Locale.getDefault ()).contains (charText)) {
                    stockList.add (wp);
                }
            }
        }
        notifyDataSetChanged ();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        public TextView partIdTextView, partNameTextView, qtyFreshTextView, decrease, increase, qty;

        public MyViewHolder(View view) {
            super (view);
            partIdTextView = view.findViewById (R.id.partIdTextView);
            partNameTextView = view.findViewById (R.id.partNameTextView);
            qtyFreshTextView = view.findViewById (R.id.qtyFreshTextView);
            decrease = view.findViewById (R.id.decrease);
            increase = view.findViewById (R.id.increase);
            qty = view.findViewById (R.id.qty);
            decrease.setOnClickListener (v -> {
                Stock stock = stockList.get (getAdapterPosition ());
                //Toast.makeText(v.getContext(), "- ITEM PRESSED = " + getAdapterPosition(), Toast.LENGTH_SHORT).show();
                int qtyVal = Integer.parseInt (qty.getText ().toString ());
                if (qtyVal > 0) {
                    qtyVal = qtyVal - 1;
                    qty.setText (qtyVal + "");
                    stock.setReturnQty (qtyVal + "");
                }
                notifyDataSetChanged ();
            });
            increase.setOnClickListener (v -> {
                Stock stock = stockList.get (getAdapterPosition ());
                //Toast.makeText(v.getContext(), "+ ITEM PRESSED = " + getAdapterPosition(), Toast.LENGTH_SHORT).show();
                int qtyVal = Integer.parseInt (qty.getText ().toString ());
                if (id == 1) {
                    if (Integer.parseInt (stock.getFreshQty ()) > qtyVal) {
                        qtyVal = qtyVal + 1;
                        qty.setText (qtyVal + "");
                        stock.setReturnQty (qtyVal + "");
                    }
                } else if (id == 0) {
                    if (Integer.parseInt (stock.getFaultyQty ()) > qtyVal) {
                        qtyVal = qtyVal + 1;
                        qty.setText (qtyVal + "");
                        stock.setReturnQty (qtyVal + "");
                    }
                }
                notifyDataSetChanged ();
            });
        }
    }
}
