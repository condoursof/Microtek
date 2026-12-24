package com.csplmrepair.microtek.data.model;

import java.util.List;

public class FaultyResult {
    private final String partCode;
    private final int index;
    private final List<ReceiveCustomerFaultyModel> list;

    public FaultyResult(String partCode, int index, List<ReceiveCustomerFaultyModel> list) {
        this.partCode = partCode;
        this.index = index;
        this.list = list;
    }


    public String getPartCode() {
        return partCode;
    }

    public int getIndex() {
        return index;
    }

    public List<ReceiveCustomerFaultyModel> getList() {
        return list;
    }
}
