package com.csplmrepair.microtek.ui.service.installation.close;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.InstallationModel;

import java.util.ArrayList;

public class InstallClosedAdapter extends BaseAdapter {
    Activity context;

    ArrayList<InstallationModel> modelArrayList;

    public InstallClosedAdapter(Activity context, ArrayList<InstallationModel> installationModels) {
        super();
        this.context = context;
        this.modelArrayList = installationModels;

        Log.d("TAG", "InstallationClosedAdapterSize: " + installationModels.size());
    }

    public int getCount() {
        return modelArrayList.size();
    }

    public Object getItem(int position) {
        return null;
    }

    public long getItemId(int position) {
        return 0;
    }

    public View getView(final int position, View convertView1, ViewGroup parent) {
        final ViewHolder holder1;
        LayoutInflater inflater1 = context.getLayoutInflater();
        InstallationModel installationModel = modelArrayList.get(position);
        if (convertView1 == null) {
            convertView1 = inflater1.inflate(R.layout.complaint_close_row, parent, false);
            holder1 = new ViewHolder();
            holder1.txtname = (TextView) convertView1
                    .findViewById(R.id.cusname_text);
            holder1.status_text = (TextView) convertView1
                    .findViewById(R.id.status_text);
            holder1.txtjobno = (TextView) convertView1
                    .findViewById(R.id.job_no_text);
            holder1.wty_stus = convertView1
                    .findViewById(R.id.wty_stus);
            holder1.category_image = convertView1
                    .findViewById(R.id.category_image);
            holder1.btr_tv = convertView1
                    .findViewById(R.id.btr_tv);
            convertView1.setTag(holder1);
        } else {
            holder1 = (ViewHolder) convertView1.getTag();
        }
        holder1.txtname.setText(installationModel.getName());
        holder1.status_text.setText(installationModel.getContact_no());
        holder1.txtjobno.setText(installationModel.getInstallation_id());

        String wty_status = installationModel.getWarranty_status();
        holder1.wty_stus.setText(wty_status);
        if ("IN".equalsIgnoreCase(wty_status)) {
            holder1.wty_stus.setTextColor(ContextCompat.getColor(context, R.color.approve_color));
            holder1.wty_stus.setBackgroundResource(R.drawable.bg_shape_in);
        }else {
            holder1.wty_stus.setTextColor(Color.RED);
            holder1.wty_stus.setBackgroundResource(R.drawable.bg_status);
        }

        if("BTR".equalsIgnoreCase(installationModel.getBtr_flag())){
            holder1.btr_tv.setText(R.string.btr);
            holder1.category_image.setImageResource(R.drawable.battery_charging);
        }else{
            holder1.btr_tv.setText(R.string.invetor);
            holder1.category_image.setImageResource(R.drawable.high_voltage);
        }
        // holder1.txtjobno.setTextColor(Color.BLUE);
        convertView1.setOnClickListener(v -> {
//                String job_no = (job.get(position)).toString();
            Intent i1 = new Intent(context, InstallClosedView.class);
            i1.putExtra("id", installationModel.getInstallation_id());
            i1.putExtra("model", installationModel);
            context.startActivity(i1);
            Log.d("button1", "view");
        });

        return convertView1;
    }

    private static class ViewHolder {
        TextView txtname;
        TextView txtjobno;
        TextView status_text,wty_stus,btr_tv;
        Button b_view1;
        ImageView category_image;
    }
}
