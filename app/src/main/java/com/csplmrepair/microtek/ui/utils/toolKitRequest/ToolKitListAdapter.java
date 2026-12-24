package com.csplmrepair.microtek.ui.utils.toolKitRequest;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.AddToolKitModel;

import java.util.ArrayList;

public class ToolKitListAdapter extends RecyclerView.Adapter<ToolKitListAdapter.MyViewHolder> {

    Context context;
    private ArrayList<AddToolKitModel> list;
    private int i;
    private AdapterCallback adapterCallback;

    public ToolKitListAdapter(ArrayList<AddToolKitModel> arrayList, int i, Context context, AdapterCallback adapterCallback) {
        this.list = arrayList;
        this.i = i;
        this.context = context;
        this.adapterCallback = adapterCallback;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.toolkitlistadapter, parent, false);
        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

        if (list.get(position).getReqFrom()) {
            holder.tv_type.setText(list.get(position).getReqNo());
            holder.tv_spare.setText(list.get(position).getStatus());
            holder.btn_view.setVisibility(View.VISIBLE);
            holder.tv_qty.setVisibility(View.GONE);
            holder.btn_view.setOnClickListener(view -> {
                Log.d("TAG", "Dialogue Request No onClickCallback=>" + list.get(position).getReqNo());
                adapterCallback.onClickCallback(view, list.get(position));
                // displayRetailerForm(model);
            });
        } else {
            holder.tv_type.setText(list.get(position).getType());
            holder.tv_spare.setText(list.get(position).getSubType());
            holder.tv_qty.setVisibility(View.VISIBLE);
            holder.tv_qty.setText(list.get(position).getQty());
            holder.tv_avl_qty.setVisibility(View.GONE);
            holder.tv_avl_qty.setText(list.get(position).getAvlQty());
            Log.d("TAG", "RequestQty=>" + list.get(position).getQty());
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tv_type, tv_spare, tv_qty, tv_avl_qty;
        Button btn_view;

        public MyViewHolder(View itemView) {
            super(itemView);
            tv_type = (TextView) itemView.findViewById(R.id.tv_type);
            tv_spare = (TextView) itemView.findViewById(R.id.tv_spare);
            tv_qty = (TextView) itemView.findViewById(R.id.tv_qty);
            btn_view = (Button) itemView.findViewById(R.id.btn_view);
            tv_avl_qty = itemView.findViewById(R.id.tv_avl_qty);
        }
    }
}