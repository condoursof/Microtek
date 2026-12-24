package com.csplmrepair.microtek.ui.stock.dispatched;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.DispatchStockModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;

public class DispatchStockAdapter extends BaseAdapter {

    private List<DispatchStockModel> listViewItemDtoList = null;
    private ArrayList<DispatchStockModel> filterList = null;
    private final IdentityHashMap<DispatchStockModel, Integer> originalOrderMap = new IdentityHashMap<>();
    private Context ctx = null;
    private String currentFilter = "";

    public DispatchStockAdapter(Context ctx, List<DispatchStockModel> listViewItemDtoList) {
        this.ctx = ctx;
        this.listViewItemDtoList = new ArrayList<>();
        this.filterList = new ArrayList<>();
        if (listViewItemDtoList != null) {
            this.listViewItemDtoList.addAll(listViewItemDtoList);
            this.filterList.addAll(listViewItemDtoList);
            for (int i = 0; i < this.filterList.size(); i++) {
                originalOrderMap.put(this.filterList.get(i), i);
            }
            reorderCheckedItems(null);
            filter(currentFilter);
        }
    }

    @Override
    public int getCount() {
        int ret = 0;
        if (listViewItemDtoList != null) {
            ret = listViewItemDtoList.size ();
        }
        return ret;
    }

    @Override
    public Object getItem(int itemIndex) {
        Object ret = null;
        if (listViewItemDtoList != null) {
            ret = listViewItemDtoList.get (itemIndex);
        }
        return ret;
    }

    @Override
    public long getItemId(int itemIndex) {
        return itemIndex;
    }

    @Override
    public View getView(int itemIndex, View convertView, ViewGroup viewGroup) {

        ListViewItemViewHolder viewHolder = null;

        if (convertView != null) {
            viewHolder = (ListViewItemViewHolder) convertView.getTag ();
        } else {
            convertView = View.inflate (ctx, R.layout.dispatch_stock_row, null);

            CheckBox listItemCheckbox = convertView.findViewById (R.id.list_view_item_checkbox);

            TextView jobNoTxt = convertView.findViewById (R.id.job_no);
            TextView partNameTxt = convertView.findViewById (R.id.part_name);
            TextView partCodeTxt = convertView.findViewById (R.id.part_code);
            TextView qtyTxt = convertView.findViewById (R.id.qty);
            TextView serail_no = convertView.findViewById (R.id.serail_no);
            TextView flag = convertView.findViewById (R.id.flag);
            TextView scan_flag_tv = convertView.findViewById (R.id.scan_flag_tv);
            LinearLayout containerLty = convertView.findViewById (R.id.containerLty);
            LinearLayout lty_scan_flag = convertView.findViewById (R.id.scan_flag_lty);
            viewHolder = new ListViewItemViewHolder (convertView);
            viewHolder.setItemCheckbox(listItemCheckbox);
            viewHolder.setItemTextView (jobNoTxt);
            viewHolder.setPartName (partNameTxt);
            viewHolder.setPartCode (partCodeTxt);
            viewHolder.setQty (qtyTxt);
            viewHolder.setSerail_no (serail_no);
            viewHolder.setContainerLty (containerLty);
            viewHolder.setFlag (flag);
            viewHolder.setScanFlagTv (scan_flag_tv);
            viewHolder.setLty_scan_flag (lty_scan_flag);
            convertView.setTag (viewHolder);
        }

        DispatchStockModel listViewItemDto = listViewItemDtoList.get (itemIndex);

        viewHolder.getItemCheckbox().setChecked(listViewItemDto.isChecked());

        viewHolder.getItemTextView ().setText (listViewItemDto.getJobNo ());
        viewHolder.getPartName ().setText (listViewItemDto.getPartName ());
        viewHolder.getPartCode ().setText (listViewItemDto.getPartCode ());
        viewHolder.getQty ().setText (listViewItemDto.getQty ());
        viewHolder.getSerail_no ().setText (listViewItemDto.getSerial_no ());

        if(!listViewItemDto.getScan_flag().isEmpty())   {

            viewHolder.getLty_scan_flag().setVisibility(VISIBLE);

            if(autoSelectedNonCheckableNotNeedToScan(listViewItemDto.getScan_flag())){
                viewHolder.getScanFlagTv().setText(ctx.getString(R.string.no));
                viewHolder.getItemCheckbox().setEnabled(false);
                viewHolder.getItemCheckbox().setChecked(true);
            }else{
                viewHolder.getScanFlagTv().setText(ctx.getString(R.string.yes));
                viewHolder.getItemCheckbox().setEnabled(true);
            }

        }
        else {
            viewHolder.getLty_scan_flag().setVisibility(GONE);

        }

        if (!listViewItemDto.getOk2faulty().isEmpty()) {
            viewHolder.getFlag ().setText (ctx.getString(R.string.fresh_faulty));
        }


        if (listViewItemDto.isChecked()) {
            viewHolder.getContainerLty().setBackgroundResource(R.drawable.bg_icon_name);
        } else {
            viewHolder.getContainerLty().setBackgroundResource(R.drawable.rectangle_bg);
        }


        return convertView;
    }

    private boolean autoSelectedNonCheckableNotNeedToScan(String scanFlag) {
        return scanFlag.equalsIgnoreCase("Y");
    }

    // Filter Class
    public void filter(String charText) {
        currentFilter = charText != null ? charText : "";
        String query = currentFilter.toLowerCase(Locale.getDefault());

        listViewItemDtoList.clear();

        if (query.isEmpty()) {
            listViewItemDtoList.addAll(filterList);
        } else {
            for (DispatchStockModel wp : filterList) {
                String partCode = wp.getPartCode() != null ? wp.getPartCode().toLowerCase(Locale.getDefault()) : "";
                String serialNo = wp.getSerial_no() != null ? wp.getSerial_no().toLowerCase(Locale.getDefault()) : "";
                if (partCode.contains(query) || serialNo.contains(query)) {
                    listViewItemDtoList.add(wp);
                }
            }
        }

        notifyDataSetChanged();
    }

    public void setItemChanged(List<DispatchStockModel> stocks) {
        if (stocks != null && this.filterList != stocks) {
            this.filterList.clear();
            this.filterList.addAll(stocks);
            for (DispatchStockModel item : this.filterList) {
                if (!originalOrderMap.containsKey(item)) {
                    originalOrderMap.put(item, originalOrderMap.size());
                }
            }
        }

        reorderCheckedItems(null);
        // Re-apply active filter so displayed results stay filtered while keeping full filterList intact
        filter(currentFilter);
    }

    /**
     * Moves a newly checked item to index 0 while keeping all checked items above unchecked items.
     */
    public void moveCheckedItemToTop(DispatchStockModel item) {
        reorderCheckedItems(item);
        filter(currentFilter);
    }

    /**
     * Reorders the master list so all checked items remain at the top followed by unchecked items.
     */
    public void refreshCheckedOrder() {
        reorderCheckedItems(null);
        filter(currentFilter);
    }

    public List<DispatchStockModel> getMasterList() {
        return filterList;
    }

    private void reorderCheckedItems(DispatchStockModel prioritizedItem) {
        List<DispatchStockModel> checkedItems = new ArrayList<>();
        List<DispatchStockModel> uncheckedItems = new ArrayList<>();

        if (prioritizedItem != null && prioritizedItem.isChecked() && filterList.contains(prioritizedItem)) {
            checkedItems.add(prioritizedItem);
        }

        for (DispatchStockModel item : filterList) {
            if (item == prioritizedItem && item.isChecked()) {
                continue;
            }
            if (item.isChecked()) {
                checkedItems.add(item);
            } else {
                uncheckedItems.add(item);
            }
        }

        Collections.sort(uncheckedItems, (a, b) -> {
            Integer orderA = originalOrderMap.get(a);
            Integer orderB = originalOrderMap.get(b);
            int idxA = orderA != null ? orderA : Integer.MAX_VALUE;
            int idxB = orderB != null ? orderB : Integer.MAX_VALUE;
            return Integer.compare(idxA, idxB);
        });

        filterList.clear();
        filterList.addAll(checkedItems);
        filterList.addAll(uncheckedItems);
    }

    public class ListViewItemViewHolder extends RecyclerView.ViewHolder {

        private CheckBox itemCheckbox;
        private LinearLayout lty_scan_flag,containerLty;

        private TextView itemTextView, partName, partCode, qty, flag, serail_no,scanFlagTv;


        public ListViewItemViewHolder(View itemView) {
            super (itemView);
        }

        public CheckBox getItemCheckbox() {
            return itemCheckbox;
        }

        public LinearLayout getContainerLty() {
            return containerLty;
        }

        public void setContainerLty(LinearLayout containerLty) {
            this.containerLty = containerLty;
        }


        public void setItemCheckbox(CheckBox itemCheckbox) {
            this.itemCheckbox = itemCheckbox;
        }

        public TextView getItemTextView() {
            return itemTextView;
        }

        public void setItemTextView(TextView itemTextView) {
            this.itemTextView = itemTextView;
        }

        public TextView getPartName() {
            return partName;
        }

        public void setPartName(TextView partName) {
            this.partName = partName;
        }

        public TextView getPartCode() {
            return partCode;
        }

        public void setPartCode(TextView partCode) {
            this.partCode = partCode;
        }

        public TextView getQty() {
            return qty;
        }

        public void setQty(TextView qty) {
            this.qty = qty;
        }

        public TextView getFlag() {
            return flag;
        }

        public void setFlag(TextView flag) {
            this.flag = flag;
        }

        public TextView getSerail_no() {
            return serail_no;
        }

        public void setSerail_no(TextView serail_no) {
            this.serail_no = serail_no;
        }

        public TextView getScanFlagTv() {
            return scanFlagTv;
        }

        public LinearLayout getLty_scan_flag() {
            return lty_scan_flag;
        }

        public void setLty_scan_flag(LinearLayout lty_scan_flag) {
            this.lty_scan_flag = lty_scan_flag;
        }

        public void setScanFlagTv(TextView scanFlagTv) {
            this.scanFlagTv = scanFlagTv;
        }
    }
}