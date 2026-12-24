package com.csplmrepair.microtek.ui.service.complaints.pending;

import android.text.Editable;
import android.widget.EditText;

import com.csplmrepair.microtek.R;

import java.util.Map;

/**
 * Manages dummy serial lock/clear state per old-serial EditText so a generated dummy serial
 * cannot be partially edited, can be cleared completely (resetting dummy metadata),
 * and allows subsequent manual entry or re-generation.
 */
public final class DummySerialFieldHelper {

    private static final int TAG_KEY = R.id.old_serial_txt;

    private DummySerialFieldHelper() {
    }

    private static final class FieldState {
        String activeDummySerial;
        boolean isInternalUpdate;
        String beforeText = "";
        boolean wasPureDeletion;
        boolean wasComposingBackspace;
    }

    private static FieldState getOrCreateState(EditText editText) {
        Object tag = editText.getTag(TAG_KEY);
        if (tag instanceof FieldState) {
            return (FieldState) tag;
        }
        FieldState state = new FieldState();
        editText.setTag(TAG_KEY, state);
        return state;
    }

    public static boolean hasActiveDummy(EditText editText) {
        if (editText == null) {
            return false;
        }
        Object tag = editText.getTag(TAG_KEY);
        return tag instanceof FieldState && ((FieldState) tag).activeDummySerial != null;
    }

    public static boolean isInternalUpdate(EditText editText) {
        if (editText == null) {
            return false;
        }
        Object tag = editText.getTag(TAG_KEY);
        return tag instanceof FieldState && ((FieldState) tag).isInternalUpdate;
    }

    /**
     * Populates the EditText with a generated dummy serial and marks it as locked against
     * partial edits while storing the actual normalized text held by the EditText.
     */
    public static void setDummySerial(EditText editText, String dummySerial) {
        if (editText == null) {
            return;
        }
        FieldState state = getOrCreateState(editText);
        state.isInternalUpdate = true;
        try {
            editText.setText(dummySerial);
            String actualText = editText.getText() != null ? editText.getText().toString() : "";
            state.activeDummySerial = actualText.isEmpty() ? null : actualText;
            if (!actualText.isEmpty()) {
                editText.setSelection(actualText.length());
            }
        } finally {
            state.isInternalUpdate = false;
        }
    }

    /**
     * Records the pre-edit snapshot while a dummy serial is active.
     */
    public static void onBeforeTextChanged(EditText editText, CharSequence s, int start, int count, int after) {
        if (editText == null) {
            return;
        }
        FieldState state = getOrCreateState(editText);
        if (state.isInternalUpdate || state.activeDummySerial == null) {
            return;
        }
        state.beforeText = s != null ? s.toString() : "";
        state.wasPureDeletion = (after == 0 && count > 0);
        state.wasComposingBackspace = (count > 1 && after == count - 1);
    }

    /**
     * Enforces dummy serial immutability on partial edits and performs full removal plus
     * metadata cleanup when the user deletes or clears the field.
     *
     * @return true if this helper handled (reverted or cleared) the edit and the caller should
     *         skip further afterTextChanged processing for this invocation.
     */
    public static boolean handleAfterTextChanged(
            EditText editText,
            Editable s,
            Map<String, String> dummySerialMap,
            Runnable onDummyCleared
    ) {
        if (editText == null || s == null) {
            return false;
        }
        FieldState state = getOrCreateState(editText);
        if (state.isInternalUpdate || state.activeDummySerial == null) {
            return false;
        }

        String currentText = s.toString();
        if (currentText.equals(state.activeDummySerial)) {
            return false;
        }

        boolean isDeletion = currentText.isEmpty()
                || state.wasPureDeletion
                || (state.wasComposingBackspace
                && currentText.length() == state.beforeText.length() - 1
                && (state.beforeText.startsWith(currentText) || state.beforeText.endsWith(currentText)));

        if (isDeletion) {
            String removedDummy = state.activeDummySerial;
            state.activeDummySerial = null;
            if (dummySerialMap != null && removedDummy != null) {
                dummySerialMap.remove(removedDummy);
            }
            if (!currentText.isEmpty()) {
                s.replace(0, s.length(), "");
            }
            if (onDummyCleared != null) {
                onDummyCleared.run();
            }
            return true;
        }

        state.isInternalUpdate = true;
        try {
            s.replace(0, s.length(), state.activeDummySerial);
            editText.setSelection(Math.min(state.activeDummySerial.length(), s.length()));
        } finally {
            state.isInternalUpdate = false;
        }
        return true;
    }
}
