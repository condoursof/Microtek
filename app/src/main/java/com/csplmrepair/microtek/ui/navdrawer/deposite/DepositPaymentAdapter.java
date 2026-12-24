package com.csplmrepair.microtek.ui.navdrawer.deposite;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.DepositPaymentList;

import java.util.ArrayList;

public class DepositPaymentAdapter extends BaseAdapter {
    Activity context;
    ArrayList<DepositPaymentList> trainingListModels;
    public DepositPaymentAdapter(Activity activity, ArrayList<DepositPaymentList> modelArrayList){
        this.trainingListModels = modelArrayList;
        this.context = activity;
    }


    @Override
    public int getCount()
    {
        int ret = 0;
        if(trainingListModels!=null)
        {
            ret = trainingListModels.size();
        }
        return ret;
    }

    @Override
    public Object getItem(int position) {
        Object ret = null;
        if(trainingListModels!=null) {
            ret = trainingListModels.get(position);
        }
        return ret;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
         ListViewItemViewHolder holder1 = null;
         if(convertView!=null){
             holder1 = (ListViewItemViewHolder) convertView.getTag();
         }

        else {
            convertView = View.inflate(context,R.layout.deposit_payment_row, null);
            TextView job_no_text = convertView
                    .findViewById(R.id.job_no_text);
            TextView crdate_text = convertView
                    .findViewById(R.id.crdate_text);
            TextView amt_text = convertView
                    .findViewById(R.id.amt_text);
            TextView mode_text = convertView
                    .findViewById(R.id.mode_text);
            CheckBox depositCheckBox = convertView
                    .findViewById(R.id.depositCheckBox);

             holder1 = new ListViewItemViewHolder(convertView);
             holder1.setDepositCheckBox(depositCheckBox);
             holder1.setAmt_text(amt_text);
             holder1.setCrdate_text(crdate_text);
             holder1.setJob_no_text(job_no_text);
             holder1.setMode_text(mode_text);

            convertView.setTag(holder1);
        }
        DepositPaymentList complaintMasterModel = trainingListModels.get(position);
        holder1.getJob_no_text().setText(complaintMasterModel.getJob_no());
        holder1.getCrdate_text().setText(complaintMasterModel.getCr_date());
        holder1.getAmt_text().setText(complaintMasterModel.getAmount());
        holder1.getMode_text().setText(complaintMasterModel.getPayment_mode());
        holder1.getDepositCheckBox().setChecked(complaintMasterModel.isChecked());

        return convertView;
    }

    private static class ListViewItemViewHolder extends RecyclerView.ViewHolder{
        TextView job_no_text;
        TextView crdate_text;
        TextView amt_text,mode_text;
        CheckBox depositCheckBox;

        public ListViewItemViewHolder(@NonNull View itemView) {
            super(itemView);
        }

        public TextView getJob_no_text() {
            return job_no_text;
        }

        public void setJob_no_text(TextView job_no_text) {
            this.job_no_text = job_no_text;
        }

        public TextView getCrdate_text() {
            return crdate_text;
        }

        public void setCrdate_text(TextView crdate_text) {
            this.crdate_text = crdate_text;
        }

        public TextView getAmt_text() {
            return amt_text;
        }

        public void setAmt_text(TextView amt_text) {
            this.amt_text = amt_text;
        }

        public TextView getMode_text() {
            return mode_text;
        }

        public void setMode_text(TextView mode_text) {
            this.mode_text = mode_text;
        }

        public CheckBox getDepositCheckBox() {
            return depositCheckBox;
        }

        public void setDepositCheckBox(CheckBox depositCheckBox) {
            this.depositCheckBox = depositCheckBox;
        }
    }


}
