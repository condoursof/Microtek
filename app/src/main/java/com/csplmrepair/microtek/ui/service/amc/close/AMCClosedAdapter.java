package com.csplmrepair.microtek.ui.service.amc.close;

import android.app.Activity;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;

import java.util.ArrayList;

public class AMCClosedAdapter extends BaseAdapter {

    Activity context;
    ArrayList<ComplaintMasterModel> modelArrayList;
    private String activityType="";

    public AMCClosedAdapter(Activity context, ArrayList<ComplaintMasterModel> mArrayList, String activityType) {
        this.context = context;
        this.modelArrayList = mArrayList;
        this.activityType = activityType;
    }

    public int getCount() {
        // TODO Auto-generated method stub
        return modelArrayList.size();
    }

    public Object getItem(int position) {
        // TODO Auto-generated method stub
        return null;
    }

    public long getItemId(int position) {
        // TODO Auto-generated method stub
        return 0;
    }

    public View getView(final int position, View convertView, ViewGroup parent) {
        // TODO Auto-generated method stub

        ViewHolder holder;
        LayoutInflater inflater = context.getLayoutInflater();

        ComplaintMasterModel complaintMasterModel = modelArrayList.get(position);
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.row, parent, false);
            holder = new ViewHolder();
            holder.txtname = convertView.findViewById(R.id.cusname_text);
            holder.txtopen_date = convertView
                    .findViewById(R.id.status);
            holder.txtjob_no = convertView.findViewById(R.id.job_no_text);
            holder.status_text = convertView.findViewById(R.id.status_text);
            holder.btr_tv = convertView.findViewById(R.id.btr_tv);
            holder.category_image = convertView.findViewById(R.id.category_image);
            holder.contact_image = convertView.findViewById(R.id.contact_image);
            holder.contact_text = convertView.findViewById(R.id.contact_text);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        holder.txtname.setText(complaintMasterModel.getName());
        holder.txtjob_no.setText(complaintMasterModel.getJob_no());

        if(activityType.equalsIgnoreCase("AP")){
            holder.status_text.setText(complaintMasterModel.getStatus_name());
        }else{
            holder.status_text.setText(complaintMasterModel.getStatus());
        }
        holder.contact_text.setText("STATUS");
        holder.contact_image.setImageResource(R.drawable.ic_status);

        if("BTR".equalsIgnoreCase(complaintMasterModel.getBtr_flag())){
            holder.btr_tv.setText(R.string.btr);
            holder.category_image.setImageResource(R.drawable.battery_charging);
        }else{
            holder.btr_tv.setText(R.string.invetor);
            holder.category_image.setImageResource(R.drawable.high_voltage);

        }


        convertView.setOnClickListener(v -> {
            // TODO Auto-generated method stub
            String job = complaintMasterModel.getJob_no();
            Intent i = new Intent(context, AMCView.class);
            i.putExtra("id", job);
            context.startActivity(i);
            Log.d("button", "EDIT");
        });
        return convertView;
    }

    private static class ViewHolder {
        TextView txtname;
        TextView txtopen_date;
        TextView txtjob_no, status_text,btr_tv,contact_text;
        ImageView category_image,contact_image;
    }
}