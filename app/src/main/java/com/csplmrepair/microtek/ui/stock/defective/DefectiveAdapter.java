package com.csplmrepair.microtek.ui.stock.defective;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.BaseExpandableListAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.PartDefectiveModel;

import java.util.ArrayList;

public class DefectiveAdapter extends BaseExpandableListAdapter {
    Activity context;
    ArrayList<PartDefectiveModel> modelArrayList;

    public DefectiveAdapter(Activity context, ArrayList<PartDefectiveModel> masterModels) {
        this.context = context;
        this.modelArrayList = masterModels;
    }

    public int getCount() {
        return modelArrayList.size ();
    }

    public Object getItem(int position) {
        return null;
    }

    public long getItemId(int position) {
        return 0;
    }

    @Override
    public int getGroupCount() {
        return modelArrayList.size();
    }

    @Override
    public int getChildrenCount(int i) {
        return 1;
    }

    @Override
    public Object getGroup(int i) {
        return modelArrayList.get(i);
    }

    @Override
    public Object getChild(int i, int i1) {
        return modelArrayList.get(i);
    }

    @Override
    public long getGroupId(int i) {
        return i;
    }

    @Override
    public long getChildId(int i, int i1) {
        return i;
    }

    @Override
    public boolean hasStableIds() {
        return false;
    }


    @Override
    public View getGroupView(int groupPosition, boolean isExpanded, View convertView, ViewGroup parent) {

        ViewHolderGroup holder;

        if (convertView == null) {
            convertView = context.getLayoutInflater()
                    .inflate(R.layout.list_defective_document, parent, false);

            holder = new ViewHolderGroup();
            holder.lblListHeader = convertView.findViewById(R.id.lblListHeader);
            holder.challan_date = convertView.findViewById(R.id.challan_date);
            holder.header_row = convertView.findViewById (R.id.header_row);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolderGroup) convertView.getTag();

        }

        PartDefectiveModel model = modelArrayList.get(groupPosition);

        holder.lblListHeader.setText(model.getJob_no());
        holder.challan_date.setText(model.getEntry_date());
        if (isExpanded) {
            holder.header_row.setVisibility (View.VISIBLE);
        } else {
            holder.header_row.setVisibility (View.GONE);
        }

        return convertView;
    }
    @Override
    public View getChildView(int groupPosition, int childPosition,
                             boolean isLastChild, View convertView, ViewGroup parent) {

        ViewHolderChild holder;

        if (convertView == null) {
            convertView = context.getLayoutInflater()
                    .inflate(R.layout.defective_child_view, parent, false);

            holder = new ViewHolderChild();
            holder.partcode_text = convertView.findViewById(R.id.partcode_text);
            holder.serial_no_text = convertView.findViewById(R.id.serial_no_text);
            holder.part_name_text = convertView.findViewById(R.id.part_name_text);
            holder.qty_text = convertView.findViewById(R.id.qty_text);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolderChild) convertView.getTag();
        }

        PartDefectiveModel model = modelArrayList.get(groupPosition);

        holder.partcode_text.setText(model.getPartcode());
        holder.serial_no_text.setText(model.getSerial_no());
        holder.part_name_text.setText(model.getPart_name());
        holder.qty_text.setText(model.getQty());

        return convertView;
    }
    @Override
    public boolean isChildSelectable(int i, int i1) {
        return false;
    }
    private static class ViewHolderGroup {
        TextView lblListHeader, challan_date;
        LinearLayout header_row;
    }

    private static class ViewHolderChild {
        TextView partcode_text, serial_no_text, part_name_text, qty_text;
    }

}