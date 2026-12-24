package com.csplmrepair.microtek.ui.utils

import android.text.Editable
import android.text.TextWatcher
import com.google.firebase.database.core.Context

class MWatcher(val watcher: (Editable) -> Unit) : TextWatcher {
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
    override fun afterTextChanged(s: Editable) {
        watcher(s)
    }
}
