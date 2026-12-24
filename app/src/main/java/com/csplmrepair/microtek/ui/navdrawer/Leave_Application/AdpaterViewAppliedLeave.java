package com.csplmrepair.microtek.ui.navdrawer.Leave_Application;

import android.content.Context;
import android.graphics.Color;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.utils.Utils;

import java.util.ArrayList;



public class AdpaterViewAppliedLeave extends RecyclerView.Adapter<AdpaterViewAppliedLeave.MyViewHolder> {
    private ArrayList<AppliedLeaveModel> arrayList;
    private Context context;

    public AdpaterViewAppliedLeave(ArrayList<AppliedLeaveModel> list, Context context)
    {
        this.arrayList=list;
        this.context=context;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v= LayoutInflater.from(parent.getContext()).inflate(R.layout.adpater_view_applied_leave,parent,false);

        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position)
    {

        AppliedLeaveModel m=arrayList.get(position);


        holder.tv_date.setText(m.getLeave_date());
        holder.tv_leave_type.setText(m.getLeave_type());

        try{

            holder.tv_totalDays.setText(""+(Math.abs(1+Utils.getDifferenceDays(m.leave_date,m.leave_toDate))));

            Log.d("date:","FromDate:"+m.leave_date+" ToDate:"+m.leave_toDate);

        }catch (Exception e){e.printStackTrace();}

        if(m.getStatus().equalsIgnoreCase("Approved"))
        {
            holder.tv_status.setTextColor(Color.parseColor("#00d848"));
            holder.tv_status.setText(m.getStatus());
        }
        else if(m.getStatus().equalsIgnoreCase("Rejected"))
        {
            holder.tv_status.setTextColor(Color.parseColor("#fa0505"));
            holder.tv_status.setText(m.getStatus());
        }
        else
        {
            holder.tv_status.setTextColor(Color.parseColor("#ffcd00"));
            holder.tv_status.setText(m.getStatus());
        }

    }

    @Override
    public int getItemCount() {
        return arrayList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder
    {
        TextView tv_totalDays,tv_date,tv_leave_type,tv_status;
        public MyViewHolder(View itemView)
        {
            super(itemView);
            tv_date= (TextView) itemView.findViewById(R.id.tv_date);
            tv_leave_type= (TextView) itemView.findViewById(R.id.tv_leave_type);
            tv_status= (TextView) itemView.findViewById(R.id.tv_status);
            tv_totalDays= (TextView) itemView.findViewById(R.id.tv_totalDays);

        }
    }
}
