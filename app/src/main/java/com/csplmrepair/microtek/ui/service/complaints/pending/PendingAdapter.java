package com.csplmrepair.microtek.ui.service.complaints.pending;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import static com.csplmrepair.microtek.ui.server.ServerNameKt.isLithiumBuild;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.csplmrepair.microtek.data.remote.paymentgatway.DoPaymentPreview;
import com.csplmrepair.microtek.ui.service.complaints.pending.addon.AddOnActivity;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.ui.service.complaints.pending.batteryRepair.BatteryRepairEdit;
import com.csplmrepair.microtek.data.model.ComplaintMasterModel;
import com.csplmrepair.microtek.ui.service.complaints.pending.inverter.PendingEdit;
import com.csplmrepair.microtek.ui.service.complaints.pending.inverter.optimize.Repair;
import com.csplmrepair.microtek.ui.service.complaints.pending.lithium.LithiumEdit;
import com.csplmrepair.microtek.ui.utils.Constant;
import com.csplmrepair.microtek.ui.utils.enums.VariantTypeCheck;

import java.util.ArrayList;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class PendingAdapter extends BaseAdapter {

    Activity context;
    ArrayList<ComplaintMasterModel> modelArrayList;
    private ArrayList<ComplaintMasterModel> filterList;
    private boolean ascending = true;
    String str_status;
    String engId;

    private OnItemClickListener onItemClickListener;

    public interface OnItemClickListener{
        void onItemClick();
    }

    public PendingAdapter(Activity context, ArrayList<ComplaintMasterModel> mArrayList, String str,String engId,OnItemClickListener listener) {
        this.context = context;
        this.modelArrayList = mArrayList;
        this.str_status = str;
        this.engId = engId;
        this.onItemClickListener = listener;

        this.filterList = new ArrayList<> ();
        this.filterList.addAll (modelArrayList);
    }

    public int getCount() {
        // TODO Auto-generated method stub
        return modelArrayList.size ();
    }

    public Object getItem(int position) {
        // TODO Auto-generated method stub
        return modelArrayList.get(position);
    }

    public long getItemId(int position) {
        // TODO Auto-generated method stub
        return position;
    }

    public View getView(final int position, View convertView, ViewGroup parent) {
        // TODO Auto-generated method stub

        ViewHolder holder;
        LayoutInflater inflater = context.getLayoutInflater ();

        ComplaintMasterModel complaintMasterModel = modelArrayList.get (position);
        if (convertView == null) {
            convertView = inflater.inflate (R.layout.pending_view, parent, false);
            holder = new ViewHolder ();

            holder.mapLayout = (LinearLayout) convertView.findViewById (R.id.mapLayout);
            holder.view_details = (LinearLayout) convertView.findViewById (R.id.view_details);
            holder.wty_stus_lty = (LinearLayout) convertView.findViewById (R.id.wty_stus_lty);
            holder.txt_wtyStatus =  convertView.findViewById (R.id.wty_stus);
            holder.validate_sno_tv =  convertView.findViewById (R.id.validate_iv);
            holder.invalidate_sno_tv =  convertView.findViewById (R.id.invalidate_iv);
            holder.addOn =  convertView.findViewById (R.id.add_on);
            holder.btr_tv =  convertView.findViewById (R.id.btr_tv);
            holder.notAllowedShareQuotaion =  convertView.findViewById (R.id.notAllowedShareQuotaion);
            holder.allowedShareQuotaion =  convertView.findViewById (R.id.allowedShareQuotaion);
            holder.cancelBtn = convertView.findViewById(R.id.cancelBtn);

            holder.validation_view = convertView.findViewById(R.id.validation_view);
            holder.map =  convertView.findViewById (R.id.map);

            holder.txtname = (TextView) convertView.findViewById (R.id.cusname_text);
            holder.txtopen_date = (TextView) convertView
                    .findViewById (R.id.status);
            holder.txtjob_no = (TextView) convertView.findViewById (R.id.job_no_text);
            holder.status_text = (TextView) convertView.findViewById (R.id.status_text);


            holder.callTypeDivider =    convertView.findViewById(R.id.callTypeDivider);
            holder.call_type =    convertView.findViewById(R.id.call_type);
            holder.phaseTypeDivider =    convertView.findViewById(R.id.phaseTypeDivider);
            holder.phase_type =    convertView.findViewById(R.id.phase_type);
            holder.layout_call_type = convertView.findViewById(R.id.layout_call_type);
            holder.category_image = convertView.findViewById(R.id.category_image);
            holder.layout_call = convertView.findViewById(R.id.layout_call);
            holder.layout_text_wty = convertView.findViewById(R.id.layout_text_wty);
            holder.contact_title = convertView.findViewById(R.id.contact_title);
            holder.paymentLayout = convertView.findViewById(R.id.paymentLayout);


            convertView.setTag (holder);
        }
        else {
            holder = (ViewHolder) convertView.getTag ();
        }

        holder.map.setText(complaintMasterModel.getAddress1());
        holder.map.setOnClickListener (v -> {
            Uri mapUri = Uri.parse ("geo:0,0?q=" + Uri.encode (complaintMasterModel.getAddress1()));
            Intent intent = new Intent (Intent.ACTION_VIEW, mapUri);
            intent.setPackage ("com.google.android.apps.maps");
            context.startActivity (intent);
        });

        String callType = complaintMasterModel.getCall_type();
        String phaseType = complaintMasterModel.getPhase_type();

        boolean hasCallType = "PMS".equalsIgnoreCase(callType);
        boolean hasPhaseType = phaseType != null && !phaseType.trim().isEmpty();

        if (hasCallType) {
            holder.callTypeDivider.setVisibility(VISIBLE);
            holder.call_type.setVisibility(VISIBLE);
            holder.call_type.setText(callType);
        } else {
            holder.callTypeDivider.setVisibility(GONE);
            holder.call_type.setVisibility(GONE);
            holder.call_type.setText("");
        }

        if (hasPhaseType) {

            holder.phaseTypeDivider.setVisibility(VISIBLE);
            holder.phase_type.setVisibility(VISIBLE);
            holder.phase_type.setText(phaseType);

            if ("PRIORITY".equalsIgnoreCase(phaseType)) {
                holder.phase_type.setTextColor(
                        ContextCompat.getColor(context, R.color.approve_color)
                );
            } else {
                holder.phase_type.setTextColor(
                        ContextCompat.getColor(context, R.color.appRedColor)
                );
            }

        } else {

            holder.phaseTypeDivider.setVisibility(GONE);
            holder.phase_type.setVisibility(GONE);
            holder.phase_type.setText("");
        }

        if (hasCallType || hasPhaseType) {
            holder.layout_call_type.setVisibility(VISIBLE);
        } else {
            holder.layout_call_type.setVisibility(GONE);
        }


        if ("BTR".equalsIgnoreCase(complaintMasterModel.getBtr_flag())) {

            holder.btr_tv.setText(R.string.btr);
            holder.category_image.setImageResource(R.drawable.battery_charging);
            holder.cancelBtn.setVisibility(GONE);
        }else{

            if(isLithiumBuild()){
                if ("LITHIUM".equalsIgnoreCase(complaintMasterModel.getBtr_flag())) {
                    if ("56".equalsIgnoreCase(complaintMasterModel.getProduct_id())) {
                        holder.btr_tv.setText(R.string.lithium_er);
                    }
                    else if ("54".equalsIgnoreCase(complaintMasterModel.getProduct_id())) {
                        holder.btr_tv.setText(R.string.lithium_ess);
                    }
                    else {
                        holder.btr_tv.setText(R.string.lithium);
                    }

                } else {
                    holder.btr_tv.setText(R.string.invetor);
                }
            }else{
                holder.btr_tv.setText(R.string.invetor);
            }

            holder.category_image.setImageResource(R.drawable.high_voltage);

            holder.cancelBtn.setVisibility(complaintMasterModel.isPaymentCharged() ? GONE : VISIBLE);
        }


        if(!complaintMasterModel.isAllow_serial_change()){
            holder.validate_sno_tv.setVisibility(GONE);
            holder.invalidate_sno_tv.setVisibility(GONE);
            holder.validation_view.setBackgroundResource(R.drawable.circle_image);
        }else{
            holder.validate_sno_tv.setVisibility(GONE);
            holder.invalidate_sno_tv.setVisibility(GONE);
            holder.validation_view.setBackgroundResource(R.drawable.red_dot);
        }

        if(complaintMasterModel.getEsti_data_flag().equalsIgnoreCase("FALSE")){
            holder.allowedShareQuotaion.setVisibility(GONE);
            holder.notAllowedShareQuotaion.setVisibility(VISIBLE);
            holder.addOn.setBackgroundResource(R.drawable.bg_quotation_reject);
            holder.addOn.setTextColor(ContextCompat.getColor(context, R.color.appRedColor));
        }else{
            holder.allowedShareQuotaion.setVisibility(VISIBLE);
            holder.notAllowedShareQuotaion.setVisibility(GONE);
            holder.addOn.setBackgroundResource(R.drawable.bg_quotation_approve);
            holder.addOn.setTextColor(ContextCompat.getColor(context, R.color.approve_color));
        }

        String callCenterRejectedComplaint = complaintMasterModel.getCancel_rejection_reason_flag();

        if("Y".equalsIgnoreCase(callCenterRejectedComplaint)){
            holder.txtjob_no.setTextColor(Color.RED);
        }else{
            holder.txtjob_no.setTextColor(Color.BLACK);
        }

        String wty_status = complaintMasterModel.getWarranty_status();
        holder.txt_wtyStatus.setText(wty_status);
        if ("IN".equalsIgnoreCase(wty_status)){
            holder.txt_wtyStatus.setTextColor(ContextCompat.getColor(context, R.color.approve_color));
            holder.txt_wtyStatus.setBackgroundResource(R.drawable.bg_shape_in);
        }else {
            holder.txt_wtyStatus.setTextColor(Color.RED);
            holder.txt_wtyStatus.setBackgroundResource(R.drawable.bg_status);
        }

        holder.txtname.setText (complaintMasterModel.getName ());
        holder.txtjob_no.setText (complaintMasterModel.getJob_no ());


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

        convertView.setOnClickListener(view -> {

            if (onItemClickListener != null) {
                onItemClickListener.onItemClick();
            }

            String job = complaintMasterModel.getJob_no();

            try {

                if(isLithiumBuild()){
                    if ("BTR".equalsIgnoreCase(complaintMasterModel.getBtr_flag())) {

                        Intent intent = new Intent(context, BatteryRepairEdit.class);
                        intent.putExtra("id", job);
                        intent.putExtra("product_id", complaintMasterModel.getProduct_id());
                        intent.putExtra("customerId", complaintMasterModel.getCust_id());
                        intent.putExtra("wtty", complaintMasterModel.getWarranty_status());

                        context.startActivityForResult(intent, Constant.PENDING_RETURN);

                    }
                    else if ("LITHIUM".equalsIgnoreCase(complaintMasterModel.getBtr_flag())) {
                    Intent intent = new Intent(context, LithiumEdit.class);
                    intent.putExtra("id", job);
                    intent.putExtra("model", complaintMasterModel);

                    context.startActivityForResult(intent, Constant.PENDING_RETURN);
                   }
                    else {

                        Intent intent = null;

                        if (VariantTypeCheck.INSTANCE.isOptimize()) {
                            intent = new Intent(context, Repair.class);
                        } else {
                            intent = new Intent(context, PendingEdit.class);
                        }

                        intent.putExtra("id", job);
                        intent.putExtra("model", complaintMasterModel);

                        context.startActivityForResult(intent, Constant.PENDING_RETURN);

                    }
                }else{
                    if ("BTR".equalsIgnoreCase(complaintMasterModel.getBtr_flag())) {

                        Intent intent = new Intent(context, BatteryRepairEdit.class);
                        intent.putExtra("id", job);
                        intent.putExtra("product_id", complaintMasterModel.getProduct_id());
                        intent.putExtra("customerId", complaintMasterModel.getCust_id());
                        intent.putExtra("wtty", complaintMasterModel.getWarranty_status());

                        context.startActivityForResult(intent, Constant.PENDING_RETURN);

                    }
                    else {

                        Intent intent = null;

                        if (VariantTypeCheck.INSTANCE.isOptimize()) {
                            intent = new Intent(context, Repair.class);
                        } else {
                            intent = new Intent(context, PendingEdit.class);
                        }

                        intent.putExtra("id", job);
                        intent.putExtra("model", complaintMasterModel);

                        context.startActivityForResult(intent, Constant.PENDING_RETURN);

                    }
                }


            } catch (Exception e) {
                Toast.makeText(context, "Adaptor Exception: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }

        });


        holder.addOn.setOnClickListener(view -> {
            Intent intent = new Intent(context, AddOnActivity.class);
            intent.putExtra("jobNo", complaintMasterModel.getJob_no());
            intent.putExtra("engId",engId);
            intent.putExtra("repair_status",complaintMasterModel.getRepair_status());
            context.startActivityForResult(intent,Constant.PENDING_RETURN);
        });

        holder.cancelBtn.setOnClickListener(view -> {
            if(customerNameInvalid(complaintMasterModel)){
               Toast.makeText(context,"Customer Name is Invalid",Toast.LENGTH_LONG).show();
            }else if(customerAddressInvalid(complaintMasterModel)){
                Toast.makeText(context,"Customer Name is Invalid",Toast.LENGTH_LONG).show();
            }else{
                Intent intent = new Intent(context, PendingEdit.class);
                intent.putExtra("OPEN_REPAIR", true);
                intent.putExtra ("id", complaintMasterModel.getJob_no ());
                intent.putExtra ("model", complaintMasterModel);
                context.startActivityForResult(intent,Constant.PENDING_RETURN);
            }

        });

        return convertView;

    }


    private boolean customerNameInvalid(ComplaintMasterModel cm) {

        return cm.getName().isEmpty()
        || cm.getName().equalsIgnoreCase(Constant.REGISTER_CUSTOMER) ||
                cm.getName().equalsIgnoreCase(Constant.REGISTER_CUSTOMER2) ||
                cm.getName().equalsIgnoreCase(Constant.FRT_EDITABLE);
    }

    private boolean customerAddressInvalid(ComplaintMasterModel cm) {

        return cm.getAddress1().isEmpty() || cm.getAddress1().startsWith("FSE Please update customer address during FRT");

    }

    public void notifiyAdaptor(ArrayList<ComplaintMasterModel> complaintModelArrayList) {
        this.modelArrayList = complaintModelArrayList;

        this.filterList.clear();
        this.filterList.addAll(complaintModelArrayList);

        notifyDataSetChanged();
    }

    private static class ViewHolder {
        TextView txtname;
        TextView txtopen_date;
        TextView txtjob_no, status_text, txt_wtyStatus,btr_tv,call_type,phase_type,callTypeDivider;
        Button cancelBtn,addOn;
        TextView map,contact_title;
        CircleImageView validate_sno_tv, invalidate_sno_tv;
        CircleImageView notAllowedShareQuotaion, allowedShareQuotaion;
        LinearLayout mapLayout, view_details,wty_stus_lty,layout_call_type,layout_call;

        RelativeLayout layout_text_wty,paymentLayout;
        ImageView category_image;
        View validation_view,phaseTypeDivider;
    }

    // Filter Class
    public void filter(String charText) {
        charText = charText.toLowerCase(Locale.getDefault());

        modelArrayList.clear();

        if (charText.isEmpty()) {
            modelArrayList.addAll(filterList);
        } else {
            for (ComplaintMasterModel wp : filterList) {
                if (wp.getJob_no() != null &&
                        wp.getJob_no().toLowerCase(Locale.getDefault()).contains(charText)||
                        wp.getBtr_flag() != null &&
                                wp.getBtr_flag().toLowerCase(Locale.getDefault()).contains(charText)||
                        wp.getName() != null &&
                                wp.getName().toLowerCase(Locale.getDefault()).contains(charText)||
                        wp.getContact_no() != null &&
                                wp.getContact_no().toLowerCase(Locale.getDefault()).contains(charText)) {
                    modelArrayList.add(wp);
                }
            }
        }
        notifyDataSetChanged();
    }
}