package com.csplmrepair.microtek.ui.service.amc;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;
import com.csplmrepair.microtek.ui.service.amc.pending.AMCEdit;
import com.csplmrepair.microtek.ui.utils.Constant;

import org.w3c.dom.Text;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class AMCPendingAdapter extends BaseAdapter {

    Activity context;
    ArrayList<ComplaintMasterModel> modelArrayList;

    public AMCPendingAdapter(Activity context, ArrayList<ComplaintMasterModel> mArrayList) {
        this.context = context;
        this.modelArrayList = mArrayList;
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
            holder.txtname = (TextView) convertView.findViewById(R.id.cusname_text);
            holder.txtopen_date = (TextView) convertView
                    .findViewById(R.id.status);
            holder.txtjob_no = (TextView) convertView.findViewById(R.id.job_no_text);
            holder.status_text = (TextView) convertView.findViewById(R.id.status_text);
            holder.validate_sno_tv = (CircleImageView) convertView.findViewById(R.id.validate_iv);
            holder.invalidate_sno_tv = (CircleImageView) convertView.findViewById(R.id.invalidate_iv);
            holder.btr_tv = (TextView) convertView.findViewById(R.id.btr_tv);
            holder.wty_text = (TextView) convertView.findViewById(R.id.wty_stus);
            holder.category_image = (ImageView) convertView.findViewById(R.id.category_image);
            holder.layout_call = convertView.findViewById(R.id.layout_call);
            holder.contact_title = convertView.findViewById(R.id.contact_text);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        holder.txtname.setText(complaintMasterModel.getName());
        Log.d("TAG", "getViewNN: " + complaintMasterModel.getName());
        holder.txtjob_no.setText(complaintMasterModel.getJob_no());

        if(complaintMasterModel.getBtr_flag().equalsIgnoreCase("BTR")){
            holder.btr_tv.setText(R.string.btr);
            holder.category_image.setImageResource(R.drawable.battery_charging);
        }else{
            holder.btr_tv.setText(R.string.invetor);
            holder.category_image.setImageResource(R.drawable.high_voltage);

        }

        if ("Y".equalsIgnoreCase(complaintMasterModel.getFrt_flag())) {

            holder.layout_call.setBackgroundResource(R.drawable.bg_shape_in);
            holder.status_text.setText("Call Done");
            holder.status_text.setTextColor(
                    ContextCompat.getColor(context, R.color.approve_color)
            );
            holder.contact_title.setTextColor(
                    ContextCompat.getColor(context, R.color.approve_color)
            );
            holder.layout_call.setOnClickListener(null);

        } else {
            holder.layout_call.setBackgroundResource(R.drawable.bg_gray_box);
            holder.status_text.setText(complaintMasterModel.getContact_no());
            holder.status_text.setTextColor(
                    ContextCompat.getColor(context, R.color.dark_gray)
            );
            holder.contact_title.setTextColor(Color.parseColor("#888888"));
            holder.layout_call.setOnClickListener(v -> {
                String number = complaintMasterModel.getContact_no();
                if (number != null && !number.isEmpty()) {

                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + number));
                    v.getContext().startActivity(intent);
                }
            });
        }


        convertView.setOnClickListener(v -> {
            // TODO Auto-generated method stub
            String job = complaintMasterModel.getJob_no();
            Intent i = new Intent(context, AMCEdit.class);
            i.putExtra("id", job);
            i.putExtra("model", complaintMasterModel);
            context.startActivityForResult(i, Constant.REFRESH_AMC);

        });
        return convertView;
    }

    private static class ViewHolder {
        TextView txtname,contact_title;
        TextView txtopen_date;
        TextView txtjob_no, status_text,btr_tv,wty_text;
        CircleImageView validate_sno_tv, invalidate_sno_tv;
        ImageView category_image;
        LinearLayout layout_call;
    }
}