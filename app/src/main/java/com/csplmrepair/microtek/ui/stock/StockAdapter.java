package com.csplmrepair.microtek.ui.stock;

import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.Stock;
import com.csplmrepair.microtek.ui.stock.serialList.StockItemListener;
import com.csplmrepair.microtek.ui.utils.web.WebViewActivity;
import com.csplmrepair.microtek.ui.utils.web.WebViewAttachSerialActivity;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StockAdapter extends RecyclerView.Adapter<StockAdapter.MyViewHolder> {

    private List<Stock> stockList;
    private ArrayList<Stock> filterList;

    public class MyViewHolder extends RecyclerView.ViewHolder {

        public TextView snoTextView, partIdTextView, partNameTextView, qtyFreshTextView, qtyFaultyTextView;
        public ImageView addSerial;

        public MyViewHolder(View view) {
            super (view);
            snoTextView = (TextView) view.findViewById (R.id.snoTextView);
            partIdTextView = (TextView) view.findViewById (R.id.partIdTextView);
            partNameTextView = (TextView) view.findViewById (R.id.partNameTextView);
            qtyFreshTextView = (TextView) view.findViewById (R.id.qtyFreshTextView);
            qtyFaultyTextView = (TextView) view.findViewById (R.id.qtyFaultyTextView);
            addSerial =  view.findViewById (R.id.addSerial);

        }
    }


    private StockItemListener listener;
   private Context context;
   private String engId;
    public StockAdapter(List<Stock> stockList, StockItemListener listener, Context context, String engId) {
        this.stockList = stockList;
        this.listener = listener;
        this.context = context;
        this.engId = engId;
        this.filterList = new ArrayList<> ();
        this.filterList.addAll (stockList);
    }

    // Filter Class
    public void filter(String charText) {
        charText = charText.toLowerCase (Locale.getDefault ());
        stockList.clear ();
        if (charText.length () == 0) {
            stockList.addAll (filterList);
        } else {
            for (Stock wp : filterList) {
                if (wp.getPartcode ().toLowerCase (Locale.getDefault ()).contains (charText) || wp.getPartname ().toLowerCase (Locale.getDefault ()).contains (charText)) {
                    stockList.add (wp);
                }
            }
        }
        notifyDataSetChanged ();
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from (parent.getContext ())
                .inflate (R.layout.row_stock, parent, false);

        return new MyViewHolder (itemView);
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        Stock stock = stockList.get (position);
        holder.snoTextView.setText ("" + (position + 1));
        holder.partIdTextView.setText (stock.getPartcode ());
        holder.partNameTextView.setText (stock.getPartname ());
        holder.qtyFreshTextView.setText (stock.getFreshQty ());
        holder.qtyFaultyTextView.setText (stock.getFaultyQty ());

        holder.qtyFreshTextView.setOnClickListener(v -> {
            listener.onOkQtyClick(stock.getFreshQty(),position,stock.getPartcode());
        });

        holder.qtyFaultyTextView.setOnClickListener(v -> {
            listener.onFaultyQtyClick(stock.getFaultyQty(),position,stock.getPartcode());
        });

        if(stock.getPart_searilized().equalsIgnoreCase("Y")){
            holder.addSerial.setEnabled(true);
            holder.addSerial.setVisibility(VISIBLE);

        }else{
            holder.addSerial.setEnabled(false);
            holder.addSerial.setVisibility(INVISIBLE);

        }


        holder.addSerial.setOnClickListener(v -> {
            String pc = Base64.encodeToString(
                    stock.getPartcode().getBytes(StandardCharsets.UTF_8),
                    Base64.DEFAULT
            );
            String engId2 = Base64.encodeToString(
                    engId.getBytes(StandardCharsets.UTF_8),
                    Base64.DEFAULT
            );

            showFreshFaultyDialog(pc,engId2);
        });
    }



    private void showFreshFaultyDialog(String partcode, String engId) {

        AlertDialog.Builder builder = new AlertDialog.Builder(context);

        builder.setTitle("Select Stock Type");

        builder.setMessage("Please select stock type to upload serial numbers.");

        builder.setPositiveButton("Fresh", (dialog, which) -> {
            String fresh = Base64.encodeToString(
                    "okqty".getBytes(StandardCharsets.UTF_8),
                    Base64.DEFAULT
            );
            Intent intent = new Intent(context, WebViewAttachSerialActivity.class);
            intent.putExtra("title", "Attach Serials");
            intent.putExtra("part_code", partcode);
            intent.putExtra("part_type", fresh);
            intent.putExtra("eng_id", engId);
            intent.putExtra("url", SharedPere.Companion.getBaseUrl()+"inventory_stock_serial_upd_scan.php?partcode="+partcode+"&parttype="+fresh+"&engid="+engId+"&serialno=");
            context.startActivity(intent);
        });

        builder.setNegativeButton("Faulty", (dialog, which) -> {
            String faulty = Base64.encodeToString(
                    "faulty".getBytes(StandardCharsets.UTF_8),
                    Base64.DEFAULT
            );
            Intent intent = new Intent(context, WebViewAttachSerialActivity.class);
            intent.putExtra("title", "Attach Serials");
            intent.putExtra("part_code", partcode);
            intent.putExtra("part_type", faulty);
            intent.putExtra("eng_id", engId);
            intent.putExtra("url", SharedPere.Companion.getBaseUrl()+"inventory_stock_serial_upd_scan.php?partcode="+partcode+"&parttype="+faulty+"&engid="+engId+"&serialno=");
            context.startActivity(intent);
        });

        builder.setNeutralButton("Cancel", (dialog, which) -> {

            dialog.dismiss();

        });

        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    @Override
    public int getItemCount() {
        return stockList.size ();
    }
}