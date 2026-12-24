package com.csplmrepair.microtek.ui.utils.toolKitRequest;

import android.view.View;

import com.csplmrepair.microtek.data.model.AddToolKitModel;

public interface AdapterCallback {
    void onClickCallback(View view, AddToolKitModel itemModel);
}