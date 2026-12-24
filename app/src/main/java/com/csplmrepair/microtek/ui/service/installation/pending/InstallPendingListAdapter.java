package com.csplmrepair.microtek.ui.service.installation.pending;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import static com.csplmrepair.microtek.ui.server.ServerNameKt.isCommissioningBuild;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.text.TextUtils;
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
import com.csplmrepair.microtek.data.model.InstallationModel;
import com.csplmrepair.microtek.ui.utils.Constant;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class InstallPendingListAdapter extends BaseAdapter {

    Activity context;
    ArrayList<InstallationModel> modelArrayList;

    public InstallPendingListAdapter(Activity context, ArrayList<InstallationModel> installationModels) {
        super();
        this.context = context;
        this.modelArrayList = installationModels;
        Log.d("TAG", "InstallationClosedAdapterSize: " + installationModels.size());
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

        InstallPendingListAdapter.ViewHolder holder;
        LayoutInflater inflater = context.getLayoutInflater();
        InstallationModel installationModel = modelArrayList.get(position);
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.row, parent, false);
            holder         =  new InstallPendingListAdapter.ViewHolder();
            holder.txtname =  convertView.findViewById(R.id.cusname_text);
            holder.btr_tv =    convertView.findViewById(R.id.btr_tv);

            holder.txtjob_no =  convertView.findViewById(R.id.job_no_text);
            holder.status_text =  convertView.findViewById(R.id.status_text);
            holder.validate_sno_tv =  convertView.findViewById(R.id.validate_iv);
            holder.invalidate_sno_tv =  convertView.findViewById(R.id.invalidate_iv);

            holder.txt_wtyStatus =  convertView.findViewById (R.id.wty_stus);
            holder.callTypeDivider =    convertView.findViewById(R.id.callTypeDivider);
            holder.call_type =    convertView.findViewById(R.id.call_type);
            holder.phaseTypeDivider =    convertView.findViewById(R.id.phaseTypeDivider);
            holder.phase_type =    convertView.findViewById(R.id.phase_type);
            holder.category_image = convertView.findViewById(R.id.category_image);
            holder.layout_call_type = convertView.findViewById(R.id.layout_call_type);
            holder.validation_view = convertView.findViewById(R.id.validation_view);
            holder.contact_title = convertView.findViewById(R.id.contact_text);
            holder.layout_call = convertView.findViewById(R.id.layout_call);
            convertView.setTag(holder);
        } else {
            holder = (InstallPendingListAdapter.ViewHolder) convertView.getTag();
        }
        holder.txtname.setText(installationModel.getName());
        holder.txtjob_no.setText(installationModel.getInstallation_id());



        String callType = installationModel.getCall_type();
        if(callType.equals("PMS")){
            holder.callTypeDivider.setVisibility(VISIBLE);
            holder.call_type.setText(callType);
            holder.layout_call_type.setVisibility(VISIBLE);
        }else{
            holder.callTypeDivider.setVisibility(GONE);
        }



        String phaseType = installationModel.getPhase_type();
        if(!phaseType.isEmpty()){

            holder.phase_type.setText(phaseType);
            holder.phaseTypeDivider.setVisibility(VISIBLE);
            holder.layout_call_type.setVisibility(VISIBLE);

            if(phaseType.equals("PRIORITY")){
                holder.phase_type.setTextColor(context.getResources().getColor(R.color.approve_color,null));
            }else{
                holder.phase_type.setTextColor(context.getResources().getColor(R.color.appRedColor,null));
            }

        }else{
            holder.phaseTypeDivider.setVisibility(GONE);
        }


        if(installationModel.getBtr_flag().equalsIgnoreCase("BTR")){
            holder.btr_tv.setText(R.string.btr);
            holder.category_image.setImageResource(R.drawable.battery_charging);
        }else{
            holder.btr_tv.setText(R.string.invetor);
            holder.category_image.setImageResource(R.drawable.high_voltage);
        }

        if(installationModel.getAllow_serial_change().equalsIgnoreCase("FALSE")){
            holder.validate_sno_tv.setVisibility(GONE);
            holder.invalidate_sno_tv.setVisibility(GONE);
            holder.validation_view.setVisibility(VISIBLE);
            holder.validation_view.setBackgroundResource(R.drawable.circle_image);
        }else{
            holder.validate_sno_tv.setVisibility(GONE);
            holder.invalidate_sno_tv.setVisibility(GONE);
            holder.validation_view.setVisibility(VISIBLE);
            holder.validation_view.setBackgroundResource(R.drawable.red_dot);
        }

        String wty_status = installationModel.getWarranty_status();

        if (wty_status != null && !wty_status.trim().isEmpty()) {

            holder.txt_wtyStatus.setText(wty_status);
            holder.txt_wtyStatus.setVisibility(VISIBLE);
            if ("IN".equalsIgnoreCase(wty_status)) {
                holder.txt_wtyStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.approve_color));
                holder.txt_wtyStatus.setBackgroundResource(R.drawable.bg_shape_in);
            } else {
                holder.txt_wtyStatus.setTextColor(Color.RED);
                holder.txt_wtyStatus.setBackgroundResource(R.drawable.bg_status);
            }

        } else {
            holder.txt_wtyStatus.setVisibility(GONE);
        }

        if ("Y".equalsIgnoreCase(installationModel.getFrt_flag())) {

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
            holder.status_text.setText(installationModel.getContact_no());
            holder.status_text.setTextColor(
                    ContextCompat.getColor(context, R.color.dark_gray)
            );
            holder.contact_title.setTextColor(Color.parseColor("#888888"));
            holder.layout_call.setOnClickListener(v -> {
                String number = installationModel.getContact_no();
                if (number != null && !number.isEmpty()) {

                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + number));
                    v.getContext().startActivity(intent);
                }
            });
        }

        convertView.setOnClickListener(v -> {

            if(isCommissioningBuild()){

                if ("X".equalsIgnoreCase(installationModel.getCommissioning_flag())){
                    Intent i = new Intent(context, InstallCommissioningEdit.class);
                    i.putExtra("id", installationModel.getInstallation_id());
                    context.startActivityForResult(i,Constant.REFRESH_INSTALLATION);
                }else{
                    Intent i = new Intent(context, InstallationEdit.class);
                    i.putExtra("id", installationModel.getInstallation_id());
                    context.startActivityForResult(i,Constant.REFRESH_INSTALLATION);
                }

            }
            else{
                Intent i = new Intent(context, InstallationEdit.class);
                i.putExtra("id", installationModel.getInstallation_id());
                context.startActivityForResult(i,Constant.REFRESH_INSTALLATION);
            }

        });

        return convertView;
    }

    private static class ViewHolder {

        TextView txtname,btr_tv,call_type,phase_type,callTypeDivider;
        TextView txtjob_no, status_text,txt_wtyStatus,contact_title;
        CircleImageView validate_sno_tv, invalidate_sno_tv;
        ImageView category_image;
        LinearLayout layout_call_type,layout_call;
        View phaseTypeDivider,validation_view;
    }
}