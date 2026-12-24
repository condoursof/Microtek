package com.csplmrepair.microtek.ui.stock.receive;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.ChallanModel;
import com.csplmrepair.microtek.data.model.DispatchStockModel;
import com.csplmrepair.microtek.ui.utils.web.WebViewActivity;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;

public class ReceivedStockAdapter extends BaseExpandableListAdapter {

    private Context context;
    private List<ChallanModel> listDocumentNumber;
    private HashMap<String, List<DispatchStockModel>> listDocumentDetails;
    private boolean show = false;

    public ReceivedStockAdapter(Context context, List<ChallanModel> listDocumentNumber, HashMap<String, List<DispatchStockModel>> listDocumentDetails, boolean show) {

        this.context = context;
        this.listDocumentNumber = listDocumentNumber;
        this.listDocumentDetails = listDocumentDetails;
        this.show = show;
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
    public View getChildView(int groupPosition, int childPosition, boolean isLastChild, View convertView, ViewGroup parent) {
        final DispatchStockModel childText = (DispatchStockModel) getChild(groupPosition, childPosition);
        if (convertView == null) {
            LayoutInflater infalInflater = (LayoutInflater) this.context
                    .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = infalInflater.inflate(R.layout.received_stock_row, null);
        }

        TextView txtListChild = convertView.findViewById(R.id.job_no);
        TextView txtPartCode = convertView.findViewById(R.id.part_code);
        TextView txtQty = convertView.findViewById(R.id.qty);
        TextView txtfresh = convertView.findViewById(R.id.t_cost);
        TextView txtShort = convertView.findViewById(R.id.short_qty);
        TextView txtReqQty = convertView.findViewById(R.id.req_qty);
        TextView txtReqLine = convertView.findViewById(R.id.req_qty_line);
        if(show){
            txtReqLine.setVisibility(View.VISIBLE);
            txtReqQty.setVisibility(View.VISIBLE);
            txtReqQty.setText(childText.getReq_qty());
        }
        txtListChild.setText(childText.getJobNo());
        txtPartCode.setText(childText.getPartCode());
        txtQty.setText(childText.getQty() + " / " + childText.getReceiveQty());
        txtfresh.setText(childText.getFreshQty() + " / " + childText.getDamageQty());
        //txtShort.setText(childText.getShortQty() + " / " + childText.getExcessQty());
        txtShort.setText(childText.getShortQty());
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
        if (convertView == null) {
            LayoutInflater infalInflater = (LayoutInflater) this.context
                    .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = infalInflater.inflate(R.layout.received_item_list_row, null);
        }
        TextView req_qty= convertView.findViewById(R.id.req_qty);
        if(show){
            req_qty.setVisibility(View.VISIBLE);
        }
        LinearLayout headerLayout = convertView.findViewById(R.id.header_row);
        if (isExpanded) {
            headerLayout.setVisibility(View.VISIBLE);
        } else {
            headerLayout.setVisibility(View.GONE);
        }
        TextView lblListHeader = convertView
                .findViewById(R.id.lblListHeader);
        TextView txtChallanDate = convertView.findViewById(R.id.challan_date);
        lblListHeader.setTypeface(null, Typeface.BOLD);
        lblListHeader.setText(headerTitle.getChallanNo());
        txtChallanDate.setText(headerTitle.getChallanDate());

        ImageView serialView = convertView.findViewById(R.id.serialView);

        String encoded = Base64.encodeToString(
                headerTitle.getChallanNo().getBytes(StandardCharsets.UTF_8),
                Base64.DEFAULT
        );

        serialView.setOnClickListener(v -> {
            Intent intent = new Intent(context, WebViewActivity.class);
            intent.putExtra("title", "View Invoice");
            intent.putExtra("url", SharedPere.Companion.getBaseUrl()+"issue_part_print.php?id="+encoded);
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
        return true;
    }
}
