package com.csplmrepair.microtek.ui.service.complaints.pna;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.csplmrepair.microtek.ui.service.complaints.pending.addon.AddOnActivity;
import com.csplmrepair.microtek.ui.service.complaints.pending.inverter.PendingEdit;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.service.complaints.pending.batteryRepair.BatteryRepairEdit;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;
import com.csplmrepair.microtek.ui.utils.Constant;

import java.util.ArrayList;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class PNAAdapter extends BaseAdapter {

    Activity context;
    ArrayList<ComplaintMasterModel> modelArrayList;
    private ArrayList<ComplaintMasterModel> filterList;
    private boolean ascending = true;
    String str_status;

    public PNAAdapter(Activity context, ArrayList<ComplaintMasterModel> mArrayList, String str) {
        this.context = context;
        this.modelArrayList = mArrayList;
        this.str_status = str;
        this.filterList = new ArrayList<> ();
        this.filterList.addAll (modelArrayList);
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

    public View getView(final int position, View convertView, ViewGroup parent) {
        // TODO Auto-generated method stub

        ViewHolder holder;
        LayoutInflater inflater = context.getLayoutInflater ();

        ComplaintMasterModel complaintMasterModel = modelArrayList.get (position);
        if (convertView == null) {
            convertView = inflater.inflate (R.layout.pna, parent, false);
            holder = new ViewHolder ();

            holder.view_details =  convertView.findViewById (R.id.view_details);
            holder.wty_stus_lty = (LinearLayout) convertView.findViewById (R.id.wty_stus_lty);
            holder.txt_wtyStatus =  convertView.findViewById (R.id.wty_stus);

            holder.txtname = (TextView) convertView.findViewById (R.id.cusname_text);
            holder.txtopen_date = (TextView) convertView
                    .findViewById (R.id.status);
            holder.addOn =  convertView.findViewById (R.id.add_on);
            holder.txtjob_no = (TextView) convertView.findViewById (R.id.job_no_text);
            holder.status_text = (TextView) convertView.findViewById (R.id.status_text);
            holder.validate_sno_tv = (CircleImageView) convertView.findViewById(R.id.validate_iv);
            holder.validation_view = convertView.findViewById(R.id.validation_view);
            holder.btr_tv = (TextView) convertView.findViewById(R.id.btr_tv);
            holder.category_image = (ImageView) convertView.findViewById(R.id.category_image);

            holder.map =  convertView.findViewById (R.id.map);
            holder.map.setText(complaintMasterModel.getAddress1());

            convertView.setTag (holder);
        }
        else {
            holder = (ViewHolder) convertView.getTag ();
        }

        holder.map.setOnClickListener (v -> {
            Uri mapUri = Uri.parse ("geo:0,0?q=" + Uri.encode (complaintMasterModel.getAddress1()));
            Intent intent = new Intent (Intent.ACTION_VIEW, mapUri);
            intent.setPackage ("com.google.android.apps.maps");
            context.startActivity (intent);
        });

        holder.txtname.setText (complaintMasterModel.getName ());
        holder.txtjob_no.setText (complaintMasterModel.getJob_no ());
        holder.status_text.setText (complaintMasterModel.getContact_no ());

        if(!complaintMasterModel.isAllow_serial_change()){
            holder.validation_view.setBackgroundResource(R.drawable.circle_image);
        }else{
            holder.validation_view.setBackgroundResource(R.drawable.red_dot);
        }

        if(complaintMasterModel.getEsti_data_flag().equalsIgnoreCase("FALSE")){
            holder.addOn.setBackgroundResource(R.drawable.bg_quotation_reject);
            holder.addOn.setTextColor(ContextCompat.getColor(context, R.color.appRedColor));
        }else{

            holder.addOn.setBackgroundResource(R.drawable.bg_quotation_approve);
            holder.addOn.setTextColor(ContextCompat.getColor(context, R.color.approve_color));
        }

        String wty_status = complaintMasterModel.getWarranty_status();
        holder.txt_wtyStatus.setText(wty_status);
        if (wty_status.equalsIgnoreCase("IN")){
            holder.txt_wtyStatus.setTextColor(ContextCompat.getColor(context, R.color.approve_color));
            holder.txt_wtyStatus.setBackgroundResource(R.drawable.bg_shape_in);
        }else {
            holder.txt_wtyStatus.setTextColor(Color.RED);
            holder.txt_wtyStatus.setBackgroundResource(R.drawable.bg_status);
        }

        if(complaintMasterModel.getBtr_flag().equalsIgnoreCase("BTR")){
            holder.btr_tv.setText(R.string.btr);
            holder.category_image.setImageResource(R.drawable.battery_charging);
        }else{
            holder.btr_tv.setText(R.string.invetor);
            holder.category_image.setImageResource(R.drawable.high_voltage);

        }

        holder.addOn.setOnClickListener(view -> {
            Intent intent = new Intent(context, AddOnActivity.class);
            intent.putExtra("jobNo", complaintMasterModel.getJob_no());
            intent.putExtra("engId", complaintMasterModel.getEng_id());
            intent.putExtra("repair_status",complaintMasterModel.getRepair_status());
            context.startActivity(intent);
        });

        convertView.setOnClickListener (view -> {
            String job = complaintMasterModel.getJob_no ();
            try {
                if(complaintMasterModel.getBtr_flag().equalsIgnoreCase("BTR")){
                    Intent intent = new Intent (context, BatteryRepairEdit.class);
                    intent.putExtra ("id", job);
                    intent.putExtra ("product_id", complaintMasterModel.getProduct_id());
                    intent.putExtra ("customerId", complaintMasterModel.getCust_id());
                    intent.putExtra ("wtty", complaintMasterModel.getWarranty_status());
                    context.startActivityForResult(intent,100);

                }else{
                    Intent intent = new Intent (context, PendingEdit.class);
                    intent.putExtra ("id", job);
                    intent.putExtra ("model", complaintMasterModel);
                    context.startActivity (intent);
                }


            } catch (Exception e) {
                Toast.makeText(context, "Adaptor Exception: "+e.getMessage(), Toast.LENGTH_SHORT).show();
            }

        });

        return convertView;
    }

    public void notifiyAdaptor(ArrayList<ComplaintMasterModel> complaintModelArrayList) {
        this.modelArrayList = complaintModelArrayList;
        notifyDataSetChanged ();
    }

    private static class ViewHolder {
        TextView txtname;
        Button addOn;
        TextView txtopen_date,map;
        TextView txtjob_no, status_text, txt_wtyStatus,btr_tv;
        ImageView category_image;;
        CircleImageView validate_sno_tv;
        LinearLayout mapLayout, view_details,wty_stus_lty;
        View validation_view;
    }

    // Filter Class
    public void filter(String charText) {
        charText = charText.toLowerCase (Locale.getDefault ());
        modelArrayList.clear ();
        if (charText.length () == 0) {
            modelArrayList.addAll (filterList);
        } else {
            for (ComplaintMasterModel wp : filterList) {
                if (wp.getContact_no ().toLowerCase (Locale.getDefault ()).contains (charText)) {
                    modelArrayList.add (wp);
                }
            }
        }
        notifyDataSetChanged ();
    }
}