package com.csplmrepair.microtek.ui.navdrawer.deposite;

import android.app.Activity;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.DepositPaymentList;

import java.util.ArrayList;

public class DepositAdapter extends BaseAdapter {

    Activity context;
    ArrayList<DepositPaymentList> modelArrayList;

    public DepositAdapter(Activity context, ArrayList<DepositPaymentList> installationModels) {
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
        // TODO Auto-generated method stub
        DepositAdapter.ViewHolder holder;
        LayoutInflater inflater = context.getLayoutInflater();
        DepositPaymentList installationModel = modelArrayList.get(position);
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.deposit_row, parent, false);
            holder = new DepositAdapter.ViewHolder();
            holder.deposit_no_text = (TextView) convertView.findViewById(R.id.deposit_no_text);
            holder.date_text = (TextView) convertView.findViewById(R.id.date_text);
            holder.amt_text = (TextView) convertView.findViewById(R.id.amt_text);
            holder.mode_text = (TextView) convertView.findViewById(R.id.mode_text);
            holder.statusTxt = (TextView) convertView.findViewById(R.id.statusTxt);



            convertView.setTag(holder);
        } else {
            holder = (DepositAdapter.ViewHolder) convertView.getTag();
        }

        holder.deposit_no_text.setText(installationModel.getJob_no());
        holder.date_text.setText(installationModel.getCr_date());
        holder.amt_text.setText(installationModel.getAmount());
        holder.mode_text.setText(installationModel.getPayment_mode());
        holder.statusTxt.setText(installationModel.getCr_no());

        return convertView;
    }

    private static class ViewHolder {

        TextView deposit_no_text;
        TextView date_text;
        TextView amt_text,mode_text,statusTxt;
    }
}