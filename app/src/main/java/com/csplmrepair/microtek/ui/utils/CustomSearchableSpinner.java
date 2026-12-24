package com.csplmrepair.microtek.ui.utils;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.ArrayAdapter;



import java.util.List;

public class CustomSearchableSpinner extends androidx.appcompat.widget.AppCompatAutoCompleteTextView {
//AutoCompleteTextView
    private List<String> items;
    private int selectedPosition = -1;

    public CustomSearchableSpinner(Context context) {
        super(context);
    }

    public CustomSearchableSpinner(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public CustomSearchableSpinner(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    /**
     * Sets the items for the spinner.
     *
     * @param data List of items to be displayed in the dropdown.
     */
    public void setItems(List<String> data) {
        this.items = data;
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_dropdown_item_1line, items);
        setAdapter(adapter);

        setOnItemClickListener((parent, view, position, id) -> {
            String selectedItem = parent.getItemAtPosition(position).toString();
            selectedPosition = items.indexOf(selectedItem);
        });
    }

    /**
     * Gets the currently selected item.
     *
     * @return The selected item as a String or null if nothing is selected.
     */
    public String getItemSelected() {
        if (selectedPosition != -1 && items != null) {
            return items.get(selectedPosition);
        }
        return null;
    }

    /**
     * Gets the position of the selected item.
     *
     * @return The position of the selected item or -1 if nothing is selected.
     */
    public int getPositionSelected() {
        return selectedPosition;
    }
}
