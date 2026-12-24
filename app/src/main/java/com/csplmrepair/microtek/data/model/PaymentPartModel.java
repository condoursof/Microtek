package com.csplmrepair.microtek.data.model;

public class PaymentPartModel {

    private String partName;
    private String amount;
    private String qty;

    public PaymentPartModel(String partName, String amount, String qty) {
        this.partName = partName;
        this.amount = amount;
        this.qty = qty;
    }

    public String getPartName() {
        return partName;
    }

    public String getAmount() {
        return amount;
    }

    public String getQty() {
        return qty;
    }
}
