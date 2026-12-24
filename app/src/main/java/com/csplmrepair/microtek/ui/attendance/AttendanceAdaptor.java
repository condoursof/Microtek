package com.csplmrepair.microtek.ui.attendance;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.AttendanceModel;

import java.util.ArrayList;
public class AttendanceAdaptor extends BaseAdapter {

    ArrayList<AttendanceModel>dataset=new ArrayList<>();
    Context mcontext;


    public AttendanceAdaptor(ArrayList<AttendanceModel>data, Context context)
    {
        super();
        this.dataset=data;
        this.mcontext=context;
    }
    @Override
    public int getCount() {
        return dataset.size();
    }

    @Override
    public Object getItem(int position) {
        return null;
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    public static class ViewHolder
    {
        TextView date,time,status;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        LayoutInflater inflater=(LayoutInflater)mcontext.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        ViewHolder holder=new ViewHolder();

        convertView=inflater.inflate(R.layout.attendence_view_adapter,parent,false);

        holder.date=(TextView)convertView.findViewById(R.id.date);
        holder.time=(TextView)convertView.findViewById(R.id.time);
        holder.status=(TextView)convertView.findViewById(R.id.status);

        AttendanceModel model=dataset.get(position);

        holder.date.setText(model.getDate());
        holder.time.setText(model.getInTime());
        holder.status.setText(model.getOutTime());
        return convertView;
    }
}
