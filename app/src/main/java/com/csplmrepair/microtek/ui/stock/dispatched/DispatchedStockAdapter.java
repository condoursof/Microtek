package com.csplmrepair.microtek.ui.stock.dispatched;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import android.widget.Button;
import android.widget.ExpandableListView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.ChallanModel;
import com.csplmrepair.microtek.data.model.DispatchStockModel;
import com.csplmrepair.microtek.ui.service.amc.NewAmcActivity;
import com.csplmrepair.microtek.ui.utils.web.WebViewActivity;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;

public class DispatchedStockAdapter extends BaseExpandableListAdapter {

    boolean show;
    private Context context;
    private List<ChallanModel> listDocumentNumber;
    private HashMap<String, List<DispatchStockModel>> listDocumentDetails;
    private String baseUrl;

    public DispatchedStockAdapter(Context context, List<ChallanModel> listDocumentNumber, HashMap<String, List<DispatchStockModel>> listDocumentDetails, boolean show, String baseUrl) {

        this.context = context;
        this.listDocumentNumber = listDocumentNumber;
        this.listDocumentDetails = listDocumentDetails;
        this.show = show;
        this.baseUrl = baseUrl;
    }

    @Override
    public Object getChild(int groupPosition, int childPosition) {

        return this.listDocumentDetails.get(this.listDocumentNumber.get(groupPosition).getChallanNo()).get(childPosition);
    }

    @Override
    public long getChildId(int groupPosition, int childPosition) {
        return childPosition;
    }

    @Override
    public View getChildView(int groupPosition, final int childPosition, boolean isLastChild, View convertView, ViewGroup parent) {

        final DispatchStockModel childText = (DispatchStockModel) getChild(groupPosition, childPosition);
        if (convertView == null) {
            LayoutInflater infalInflater = (LayoutInflater) this.context
                    .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = infalInflater.inflate(R.layout.dispatched_stock_item_row, null);
        }
        TextView txtListChild = convertView.findViewById(R.id.job_no);
        TextView txtPartName = convertView.findViewById(R.id.part_name);
        TextView txtPartCode = convertView.findViewById(R.id.part_code);
        TextView txtQty = convertView.findViewById(R.id.qty);
        if (childText.getJobNo().equalsIgnoreCase("No")) {
            txtListChild.setVisibility(View.GONE);
            txtPartName.setVisibility(View.VISIBLE);
        } else {
            txtListChild.setVisibility(View.VISIBLE);
            txtPartName.setVisibility(View.VISIBLE);
        }
        txtListChild.setText(childText.getJobNo());
        txtPartCode.setText(childText.getPartCode());
        txtQty.setText(childText.getQty());
        txtPartName.setText(childText.getPartName());
        return convertView;
    }

    @Override
    public int getChildrenCount(int groupPosition) {
        return this.listDocumentDetails.get(this.listDocumentNumber.get(groupPosition).getChallanNo()).size();
    }

    @Override
    public Object getGroup(int groupPosition) {
        return this.listDocumentNumber.get(groupPosition);
    }

    @Override
    public int getGroupCount() {
        return this.listDocumentNumber.size();
    }

    @Override
    public long getGroupId(int groupPosition) {
        return groupPosition;
    }

    @Override
    public View getGroupView(int groupPosition, boolean isExpanded, View convertView, ViewGroup parent) {
        ChallanModel headerTitle = (ChallanModel) getGroup(groupPosition);
        final DispatchStockModel childText = (DispatchStockModel) getChild(groupPosition, 0);
        if (convertView == null) {
            LayoutInflater infalInflater = (LayoutInflater) this.context
                    .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = infalInflater.inflate(R.layout.list_dispatch_stock_document, null);
        }
        LinearLayout headerLayout = convertView.findViewById(R.id.header_row);
        LinearLayout layoutdispatch = convertView.findViewById(R.id.layoutdispatch);
        if (isExpanded) {
            headerLayout.setVisibility(View.VISIBLE);
        } else {
            headerLayout.setVisibility(View.GONE);
        }
        TextView lblListHeader = convertView.findViewById(R.id.lblListHeader);
        TextView txtChallanDate = convertView.findViewById(R.id.challan_date);
        TextView txt_job = convertView.findViewById(R.id.job_no);
        TextView txt_part_name = convertView.findViewById(R.id.part_name);
        TextView txt_status = convertView.findViewById(R.id.challan_status);
        if (show) {
            txt_status.setVisibility(View.VISIBLE);
        } else {
            txt_status.setVisibility(View.GONE);
        }
        if (childText.getJobNo().equalsIgnoreCase("No")) {
            txt_job.setVisibility(View.GONE);
            txt_part_name.setVisibility(View.VISIBLE);
        } else {
            txt_job.setVisibility(View.VISIBLE);
            txt_part_name.setVisibility(View.VISIBLE);
        }
        lblListHeader.setTypeface(null, Typeface.BOLD);
        lblListHeader.setText(headerTitle.getChallanNo());
        txtChallanDate.setText(headerTitle.getChallanDate());
        txt_status.setText(headerTitle.getStatus());
        if (headerTitle.getStatus().equalsIgnoreCase("Received")){
            txt_status.setBackgroundResource(R.drawable.bg_green_box);
            txt_status.setTextColor(
                    ContextCompat.getColor(context, R.color.approve_color)
            );
        }else {
            txt_status.setBackgroundResource(R.drawable.bg_orange_box);
            txt_status.setTextColor(
                    ContextCompat.getColor(context, R.color.approval_pending_color)
            );
        }

        ImageView btnExpand = convertView.findViewById(R.id.view_expand);


        btnExpand.setOnClickListener(v -> {

            ExpandableListView expandableListView = (ExpandableListView) parent;

            if (expandableListView.isGroupExpanded(groupPosition)) {
                expandableListView.collapseGroup(groupPosition);
            } else {
                expandableListView.expandGroup(groupPosition);
            }
        });

        ImageView serialView = convertView.findViewById(R.id.serialView);

        String encoded = Base64.encodeToString(
                headerTitle.getChallanNo().getBytes(StandardCharsets.UTF_8),
                Base64.DEFAULT
        );

        serialView.setOnClickListener(v -> {
            Intent intent = new Intent(context, WebViewActivity.class);
            intent.putExtra("title", "View Invoice");
            intent.putExtra("url",baseUrl+encoded);
            context.startActivity(intent);

        });


        return convertView;
    }

    @Override
    public boolean hasStableIds() {
        return false;
    }

    @Override
    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return false;
    }
}