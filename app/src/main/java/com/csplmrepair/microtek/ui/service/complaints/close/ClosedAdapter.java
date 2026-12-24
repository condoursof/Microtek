package com.csplmrepair.microtek.ui.service.complaints.close;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;
import com.csplmrepair.microtek.ui.utils.Constant;

import java.util.ArrayList;

public class ClosedAdapter extends BaseAdapter {
    Activity context;
    ArrayList<ComplaintMasterModel> modelArrayList;

    public ClosedAdapter(Activity context, ArrayList<ComplaintMasterModel> masterModels) {
        this.context = context;
        this.modelArrayList = masterModels;
    }

    public int getCount() {
        // TODO Auto-generated method stub
        return modelArrayList.size ();
    }

    public Object getItem(int position) {
        // TODO Auto-generated method stub
        return null;
    }

    public long getItemId(int position) {
        // TODO Auto-generated method stub
        return 0;
    }

    private static class ViewHolder {
        TextView txtname;
        TextView txtjobno;
        TextView status_text,wty_stus,btr_tv;
        ImageView category_image;
    }

    public View getView(final int position, View convertView1, ViewGroup parent) {
        // TODO Auto-generated method stub
        final ViewHolder holder1;
        LayoutInflater inflater1 = context.getLayoutInflater ();
        ComplaintMasterModel complaintMasterModel = modelArrayList.get (position);
        if (convertView1 == null) {
            convertView1 = inflater1.inflate (R.layout.complaint_close_row, parent, false);
            holder1 = new ViewHolder ();
            holder1.txtname = convertView1
                    .findViewById (R.id.cusname_text);
            holder1.status_text = convertView1
                    .findViewById (R.id.status_text);
            holder1.txtjobno = convertView1
                    .findViewById (R.id.job_no_text);
            holder1.wty_stus = convertView1
                    .findViewById(R.id.wty_stus);
            holder1.category_image = convertView1
                    .findViewById(R.id.category_image);
            holder1.btr_tv = convertView1
                    .findViewById(R.id.btr_tv);
            convertView1.setTag (holder1);

        } else {
            holder1 = (ViewHolder) convertView1.getTag ();
        }
        holder1.txtname.setText (complaintMasterModel.getName ());
        holder1.txtjobno.setText (complaintMasterModel.getJob_no ());
        holder1.status_text.setText (complaintMasterModel.getContact_no ());

        String wty_status = complaintMasterModel.getWarranty_status();
        holder1.wty_stus.setText(wty_status);
        if (wty_status.equalsIgnoreCase("IN")){
            holder1.wty_stus.setTextColor(ContextCompat.getColor(context, R.color.approve_color));
            holder1.wty_stus.setBackgroundResource(R.drawable.bg_shape_in);
        }else {
            holder1.wty_stus.setTextColor(Color.RED);
            holder1.wty_stus.setBackgroundResource(R.drawable.bg_status);
        }

        if(complaintMasterModel.getBtr_flag().equalsIgnoreCase("BTR")){
            holder1.btr_tv.setText(R.string.btr);
            holder1.category_image.setImageResource(R.drawable.battery_charging);
        }else{
            holder1.btr_tv.setText(R.string.invetor);
            holder1.category_image.setImageResource(R.drawable.high_voltage);
        }

        convertView1.setOnClickListener (v -> {
            // TODO Auto-generated method stub
            String job_no = complaintMasterModel.getJob_no ();

            Intent i1 = new Intent (context, ClosedView.class);
            i1.putExtra ("id", job_no);
            i1.putExtra ("btr_flag", complaintMasterModel.getBtr_flag());
            i1.putExtra ("flag", Constant.Closed);
            context.startActivity (i1);

        });
        return convertView1;
    }
}