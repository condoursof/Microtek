package com.csplmrepair.microtek.ui.navdrawer.support;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.TrainingListModel;

import java.util.ArrayList;

public class CustomerSupportAdapter extends BaseAdapter {
    Activity context;
    ArrayList<TrainingListModel> trainingListModels;

    public CustomerSupportAdapter(Activity activity, ArrayList<TrainingListModel> modelArrayList){
        this.trainingListModels = modelArrayList;
        this.context = activity;
    }

    @Override
    public int getCount() {
        return trainingListModels.size();
    }

    @Override
    public Object getItem(int position) {
        return null;
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        final ViewHolder holder1;
        LayoutInflater inflater1 = context.getLayoutInflater();
        TrainingListModel complaintMasterModel = trainingListModels.get(position);
        if (convertView == null) {
            convertView = inflater1.inflate(R.layout.customer_support_row, parent, false);
            holder1 = new ViewHolder();
            holder1.txtname = convertView
                    .findViewById(R.id.cusname_text);
            holder1.status_text = convertView
                    .findViewById(R.id.status_text);
            holder1.txtjobno = convertView
                    .findViewById(R.id.job_no_text);
            convertView.setTag(holder1);
        } else {
            holder1 = (ViewHolder) convertView.getTag();
        }
        holder1.txtname.setText(complaintMasterModel.getDetails());
        holder1.txtjobno.setText(complaintMasterModel.getSub());
        holder1.status_text.setText(complaintMasterModel.getReq_no());
        return convertView;
    }

    private static class ViewHolder {
        TextView txtname;
        TextView txtjobno;
        TextView status_text;
    }
}
