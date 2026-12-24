package com.csplmrepair.microtek.ui.stock.returns;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.model.SerialListOKQtyResponse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Expandable RecyclerView adapter for Fresh Return (Serialized) stock items.
 * Keeps master and displayed lists separate so filtering/clearing never loses item state.
 */
public class FreshReturnSerialAdapter extends RecyclerView.Adapter<FreshReturnSerialAdapter.PartViewHolder> {

    public enum ScanResult {
        MATCHED,
        ALREADY_SELECTED,
        NOT_FOUND
    }

    public interface OnPartExpandListener {
        void onExpandRequested(FreshReturnSerialItem item);
    }

    public interface OnScrollToTopListener {
        void onScrollToTop();
    }

    private final List<FreshReturnSerialItem> masterList;
    private final List<FreshReturnSerialItem> displayedList;
    private final IdentityHashMap<FreshReturnSerialItem, Integer> originalOrderMap = new IdentityHashMap<>();
    private final IdentityHashMap<FreshReturnSerialItem, Long> stableIdMap = new IdentityHashMap<>();
    private final OnPartExpandListener expandListener;
    private final OnScrollToTopListener scrollToTopListener;
    private String currentFilter = "";

    public FreshReturnSerialAdapter(List<FreshReturnSerialItem> items, OnPartExpandListener expandListener) {
        this(items, expandListener, null);
    }

    public FreshReturnSerialAdapter(
            List<FreshReturnSerialItem> items,
            OnPartExpandListener expandListener,
            OnScrollToTopListener scrollToTopListener
    ) {
        this.masterList = items != null ? new ArrayList<>(items) : new ArrayList<>();
        this.displayedList = new ArrayList<>(this.masterList);
        this.expandListener = expandListener;
        this.scrollToTopListener = scrollToTopListener;
        setHasStableIds(true);
        for (int i = 0; i < this.masterList.size(); i++) {
            FreshReturnSerialItem item = this.masterList.get(i);
            originalOrderMap.put(item, i);
            stableIdMap.put(item, (long) i);
        }
    }

    @NonNull
    @Override
    public PartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.fresh_return_serial_row, parent, false);
        return new PartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PartViewHolder holder, int position) {
        FreshReturnSerialItem item = displayedList.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return displayedList.size();
    }

    @Override
    public long getItemId(int position) {
        FreshReturnSerialItem item = displayedList.get(position);
        Long id = stableIdMap.get(item);
        return id != null ? id : RecyclerView.NO_ID;
    }

    public void updateSerialsForPart(FreshReturnSerialItem item, List<SerialListOKQtyResponse> responses) {
        item.setSerialResponses(responses);
        applyExactSerialCheck(currentFilter);
        filter(currentFilter);
    }

    public void setSerialLoadFailed(FreshReturnSerialItem item) {
        item.setSerialsLoading(false);
        notifyDataSetChanged();
    }

    /**
     * Filters by part code, part name, or serial number/description, and automatically checks
     * any serial matching the searched serial number.
     */
    public void filter(String queryText) {
        currentFilter = queryText != null ? queryText.trim() : "";
        boolean newlyChecked = applyExactSerialCheck(currentFilter);
        rebuildDisplayedList();
        notifyDataSetChanged();
        if (newlyChecked) {
            notifyScrollToTop();
        }
    }

    /**
     * Finds and checks the serial matching {@code scannedSerial}, expanding its parent part
     * and moving it to the top of the list.
     */
    public ScanResult selectSerialByScan(String scannedSerial) {
        if (scannedSerial == null || scannedSerial.trim().isEmpty()) {
            return ScanResult.NOT_FOUND;
        }
        String target = scannedSerial.trim();
        for (FreshReturnSerialItem item : masterList) {
            for (FreshReturnSerialItem.SerialSelection selection : item.getSerials()) {
                if (target.equalsIgnoreCase(selection.getSerialNo().trim())) {
                    item.setExpanded(true);
                    if (selection.isChecked()) {
                        return ScanResult.ALREADY_SELECTED;
                    }
                    item.setSerialChecked(selection, true);
                    reorderMasterList(item);
                    rebuildDisplayedList();
                    notifyDataSetChanged();
                    notifyScrollToTop();
                    return ScanResult.MATCHED;
                }
            }
        }
        return ScanResult.NOT_FOUND;
    }

    private boolean applyExactSerialCheck(String trimmedQuery) {
        if (trimmedQuery == null || trimmedQuery.isEmpty()) {
            return false;
        }
        boolean anyNewlyChecked = false;
        List<FreshReturnSerialItem> itemsToPrioritize = new ArrayList<>();
        for (FreshReturnSerialItem item : masterList) {
            List<FreshReturnSerialItem.SerialSelection> matches = new ArrayList<>();
            for (FreshReturnSerialItem.SerialSelection selection : item.getSerials()) {
                if (trimmedQuery.equalsIgnoreCase(selection.getSerialNo().trim())) {
                    matches.add(selection);
                }
            }
            for (FreshReturnSerialItem.SerialSelection match : matches) {
                if (!match.isChecked()) {
                    item.setSerialChecked(match, true);
                    itemsToPrioritize.add(item);
                    anyNewlyChecked = true;
                }
                item.setExpanded(true);
            }
        }
        for (FreshReturnSerialItem prioritized : itemsToPrioritize) {
            reorderMasterList(prioritized);
        }
        return anyNewlyChecked;
    }

    private void rebuildDisplayedList() {
        String queryLower = currentFilter.toLowerCase(Locale.getDefault());
        displayedList.clear();
        if (queryLower.isEmpty()) {
            displayedList.addAll(masterList);
        } else {
            for (FreshReturnSerialItem item : masterList) {
                if (matchesItem(item, queryLower)) {
                    displayedList.add(item);
                }
            }
        }
    }

    private void reorderMasterList(FreshReturnSerialItem prioritizedItem) {
        List<FreshReturnSerialItem> checkedItems = new ArrayList<>();
        List<FreshReturnSerialItem> uncheckedItems = new ArrayList<>();

        if (prioritizedItem != null && hasCheckedSerial(prioritizedItem)) {
            checkedItems.add(prioritizedItem);
        }

        for (FreshReturnSerialItem item : masterList) {
            if (item == prioritizedItem && hasCheckedSerial(item)) {
                continue;
            }
            if (hasCheckedSerial(item)) {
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

        masterList.clear();
        masterList.addAll(checkedItems);
        masterList.addAll(uncheckedItems);
    }

    /**
     * Collects all currently checked serial numbers grouped by their parent part code.
     */
    public Map<String, List<String>> getSelectedSerialsByPartCode() {
        Map<String, List<String>> selectedSerialsMap = new HashMap<>();
        for (FreshReturnSerialItem item : masterList) {
            if (item == null || item.getStock() == null) {
                continue;
            }
            String partCode = item.getStock().getPartid();
            if (partCode.isEmpty()) {
                continue;
            }
            List<String> selectedSerials = new ArrayList<>();
            for (FreshReturnSerialItem.SerialSelection selection : item.getSerials()) {
                if (selection != null && selection.isChecked()) {
                    String serialNo = selection.getSerialNo().trim();
                    if (!serialNo.isEmpty()) {
                        selectedSerials.add(serialNo);
                    }
                }
            }
            if (!selectedSerials.isEmpty()) {
                List<String> existing = selectedSerialsMap.get(partCode);
                if (existing == null) {
                    selectedSerialsMap.put(partCode, selectedSerials);
                } else {
                    existing.addAll(selectedSerials);
                }
            }
        }
        return selectedSerialsMap;
    }

    private boolean hasCheckedSerial(FreshReturnSerialItem item) {
        for (FreshReturnSerialItem.SerialSelection selection : item.getSerials()) {
            if (selection.isChecked()) {
                return true;
            }
        }
        return false;
    }

    private void notifyScrollToTop() {
        if (scrollToTopListener != null) {
            scrollToTopListener.onScrollToTop();
        }
    }

    private boolean matchesItem(FreshReturnSerialItem item, String queryLower) {
        String partCode = item.getStock().getPartid().toLowerCase(Locale.getDefault());
        String partName = item.getStock().getPartname().toLowerCase(Locale.getDefault());
        if (partCode.contains(queryLower) || partName.contains(queryLower)) {
            return true;
        }
        for (FreshReturnSerialItem.SerialSelection selection : item.getSerials()) {
            String srNo = selection.getSerialNo().toLowerCase(Locale.getDefault());
            String desc = selection.getDescription().toLowerCase(Locale.getDefault());
            if (srNo.contains(queryLower) || desc.contains(queryLower)) {
                return true;
            }
        }
        return false;
    }

    private boolean partMatchesHeaderQuery(FreshReturnSerialItem item, String queryLower) {
        if (queryLower.isEmpty()) {
            return true;
        }
        String partCode = item.getStock().getPartid().toLowerCase(Locale.getDefault());
        String partName = item.getStock().getPartname().toLowerCase(Locale.getDefault());
        return partCode.contains(queryLower) || partName.contains(queryLower);
    }

    class PartViewHolder extends RecyclerView.ViewHolder {

        private final View parentRow;
        private final TextView partCodeTv;
        private final TextView partNameTv;
        private final TextView returnQtyTv;
        private final ImageView expandIcon;
        private final View expandableSection;
        private final ProgressBar serialLoadingPb;
        private final TextView serialEmptyTv;
        private final LinearLayout serialRowsContainer;

        PartViewHolder(@NonNull View itemView) {
            super(itemView);
            parentRow = itemView.findViewById(R.id.parentRow);
            partCodeTv = itemView.findViewById(R.id.partCodeTv);
            partNameTv = itemView.findViewById(R.id.partNameTv);
            returnQtyTv = itemView.findViewById(R.id.returnQtyTv);
            expandIcon = itemView.findViewById(R.id.expandIcon);
            expandableSection = itemView.findViewById(R.id.expandableSection);
            serialLoadingPb = itemView.findViewById(R.id.serialLoadingPb);
            serialEmptyTv = itemView.findViewById(R.id.serialEmptyTv);
            serialRowsContainer = itemView.findViewById(R.id.serialRowsContainer);
        }

        void bind(FreshReturnSerialItem item) {
            partCodeTv.setText(item.getStock().getPartid());
            partNameTv.setText(item.getStock().getPartname());
            updateQtyDisplay(item.recalculateReturnQty());
            expandIcon.setRotation(item.isExpanded() ? 180f : 0f);
            expandableSection.setVisibility(item.isExpanded() ? View.VISIBLE : View.GONE);

            parentRow.setOnClickListener(v -> {
                boolean nextExpanded = !item.isExpanded();
                item.setExpanded(nextExpanded);
                if (nextExpanded && !item.isSerialsLoaded() && !item.isSerialsLoading() && expandListener != null) {
                    expandListener.onExpandRequested(item);
                }
                int pos = displayedList.indexOf(item);
                if (pos != RecyclerView.NO_POSITION) {
                    notifyItemChanged(pos);
                } else {
                    notifyDataSetChanged();
                }
            });

            if (item.isExpanded()) {
                bindSerialChildren(item);
            } else {
                serialRowsContainer.removeAllViews();
            }
        }

        private void bindSerialChildren(FreshReturnSerialItem item) {
            serialRowsContainer.removeAllViews();

            if (item.isSerialsLoading()) {
                serialLoadingPb.setVisibility(View.VISIBLE);
                serialEmptyTv.setVisibility(View.GONE);
                return;
            }
            serialLoadingPb.setVisibility(View.GONE);

            String queryLower = currentFilter.toLowerCase(Locale.getDefault());
            boolean showAllSerials = queryLower.isEmpty() || partMatchesHeaderQuery(item, queryLower);

            LayoutInflater inflater = LayoutInflater.from(itemView.getContext());
            int addedCount = 0;

            for (FreshReturnSerialItem.SerialSelection selection : item.getSerials()) {
                if (!showAllSerials) {
                    String srNo = selection.getSerialNo().toLowerCase(Locale.getDefault());
                    String desc = selection.getDescription().toLowerCase(Locale.getDefault());
                    if (!srNo.contains(queryLower) && !desc.contains(queryLower)) {
                        continue;
                    }
                }

                View childView = inflater.inflate(R.layout.fresh_return_serial_child_row, serialRowsContainer, false);
                TextView serialNoTv = childView.findViewById(R.id.serialNoTv);
                TextView descriptionTv = childView.findViewById(R.id.descriptionTv);
                CheckBox serialCheckBox = childView.findViewById(R.id.serialCheckBox);

                serialNoTv.setText(selection.getSerialNo());
                descriptionTv.setText(selection.getDescription());
                serialCheckBox.setChecked(selection.isChecked());

                childView.setOnClickListener(v -> {
                    boolean nextChecked = !selection.isChecked();
                    item.setSerialChecked(selection, nextChecked);
                    reorderMasterList(nextChecked ? item : null);
                    rebuildDisplayedList();
                    notifyDataSetChanged();
                    if (nextChecked) {
                        notifyScrollToTop();
                    }
                });

                childView.setOnLongClickListener(v -> {
                    copySerialToClipboard(v.getContext(), selection.getSerialNo());
                    return true;
                });

                serialRowsContainer.addView(childView);
                addedCount++;
            }

            serialEmptyTv.setVisibility(addedCount == 0 ? View.VISIBLE : View.GONE);
        }

        private void copySerialToClipboard(Context context, String serialNo) {
            if (serialNo == null || serialNo.trim().isEmpty()) {
                return;
            }
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                ClipData clip = ClipData.newPlainText("Serial Number", serialNo.trim());
                clipboard.setPrimaryClip(clip);
                Toast.makeText(context, "Serial number copied", Toast.LENGTH_SHORT).show();
            }
        }

        private void updateQtyDisplay(int qty) {
            returnQtyTv.setText(String.valueOf(qty));
            int colorRes = qty > 0 ? R.color.appColor : R.color.textpart;
            returnQtyTv.setTextColor(ContextCompat.getColor(itemView.getContext(), colorRes));
        }
    }
}
