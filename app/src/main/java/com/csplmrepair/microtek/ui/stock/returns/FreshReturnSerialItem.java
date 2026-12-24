package com.csplmrepair.microtek.ui.stock.returns;

import com.csplmrepair.microtek.data.model.SerialListOKQtyResponse;
import com.csplmrepair.microtek.data.model.Stock;

import java.util.ArrayList;
import java.util.List;

/**
 * UI state wrapper around an existing {@link Stock} item and its {@link SerialListOKQtyResponse}
 * entries for the expandable Fresh Return screen.
 */
public class FreshReturnSerialItem {

    private final Stock stock;
    private boolean expanded;
    private boolean serialsLoading;
    private boolean serialsLoaded;
    private final List<SerialSelection> serials = new ArrayList<>();

    public FreshReturnSerialItem(Stock stock) {
        this.stock = stock;
        if (stock != null && stock.getSerialdetails() != null) {
            setSerialDetails(stock.getSerialdetails());
        }
    }

    public Stock getStock() {
        return stock;
    }

    public boolean isExpanded() {
        return expanded;
    }

    public void setExpanded(boolean expanded) {
        this.expanded = expanded;
    }

    public boolean isSerialsLoading() {
        return serialsLoading;
    }

    public void setSerialsLoading(boolean serialsLoading) {
        this.serialsLoading = serialsLoading;
    }

    public boolean isSerialsLoaded() {
        return serialsLoaded;
    }

    public void setSerialsLoaded(boolean serialsLoaded) {
        this.serialsLoaded = serialsLoaded;
    }

    public List<SerialSelection> getSerials() {
        return serials;
    }

    public void setSerialDetails(List<Stock.SerialDetail> details) {
        serials.clear();
        if (details != null) {
            for (Stock.SerialDetail detail : details) {
                if (detail != null) {
                    serials.add(new SerialSelection(detail));
                }
            }
        }
        serialsLoaded = true;
        serialsLoading = false;
        sortSerialsCheckedFirst();
        recalculateReturnQty();
    }

    public void setSerialResponses(List<SerialListOKQtyResponse> responses) {
        serials.clear();
        if (responses != null) {
            for (SerialListOKQtyResponse response : responses) {
                serials.add(new SerialSelection(response));
            }
        }
        serialsLoaded = true;
        serialsLoading = false;
        sortSerialsCheckedFirst();
        recalculateReturnQty();
    }

    /**
     * Updates a serial's selection state, moves newly checked serials to the top,
     * keeps all checked serials before unchecked ones, and refreshes return quantity.
     */
    public void setSerialChecked(SerialSelection target, boolean checked) {
        if (target == null) {
            return;
        }
        target.setChecked(checked);
        if (checked && serials.remove(target)) {
            serials.add(0, target);
        }
        sortSerialsCheckedFirst();
        recalculateReturnQty();
    }

    /**
     * Partitions {@link #serials} so all checked entries appear before unchecked entries,
     * preserving relative order within each group.
     */
    public void sortSerialsCheckedFirst() {
        if (serials.size() <= 1) {
            return;
        }
        List<SerialSelection> checkedList = new ArrayList<>();
        List<SerialSelection> uncheckedList = new ArrayList<>();
        for (SerialSelection selection : serials) {
            if (selection.isChecked()) {
                checkedList.add(selection);
            } else {
                uncheckedList.add(selection);
            }
        }
        serials.clear();
        serials.addAll(checkedList);
        serials.addAll(uncheckedList);
    }

    /**
     * Recomputes and syncs {@link Stock#setReturnQty(String)} from the currently checked serials.
     */
    public int recalculateReturnQty() {
        int count = 0;
        for (SerialSelection selection : serials) {
            if (selection.isChecked()) {
                count++;
            }
        }
        stock.setReturnQty(String.valueOf(count));
        return count;
    }

    public static class SerialSelection {
        private final SerialListOKQtyResponse serial;
        private final Stock.SerialDetail serialDetail;
        private boolean checked;

        public SerialSelection(SerialListOKQtyResponse serial) {
            this.serial = serial;
            this.serialDetail = null;
        }

        public SerialSelection(Stock.SerialDetail serialDetail) {
            this.serial = null;
            this.serialDetail = serialDetail;
        }

        public SerialListOKQtyResponse getSerial() {
            return serial;
        }

        public Stock.SerialDetail getSerialDetail() {
            return serialDetail;
        }

        public String getSerialNo() {
            if (serialDetail != null) {
                return serialDetail.getImei1() != null ? serialDetail.getImei1() : "";
            }
            return serial != null && serial.getSrNo() != null ? serial.getSrNo() : "";
        }

        public String getDescription() {
            if (serialDetail != null) {
                return serialDetail.getPart() != null ? serialDetail.getPart() : "";
            }
            return serial != null && serial.getStockType() != null ? serial.getStockType() : "";
        }

        public boolean isChecked() {
            return checked;
        }

        public void setChecked(boolean checked) {
            this.checked = checked;
        }
    }
}
