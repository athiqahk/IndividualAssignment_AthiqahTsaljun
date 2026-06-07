package com.example.individualassignment_athiqahtsaljun;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CursorAdapter;
import android.widget.TextView;

public class BillAdapter extends CursorAdapter {

    public BillAdapter(Context context, Cursor cursor) {
        super(context, cursor, 0);
    }

    // Creates a brand new empty row view
    @Override
    public View newView(Context context, Cursor cursor, ViewGroup parent) {
        return LayoutInflater.from(context)
                .inflate(R.layout.list_item_bill, parent, false);
    }

    // Fills an existing row view with data from the current cursor row
    @Override
    public void bindView(View view, Context context, Cursor cursor) {
        TextView tvMonth     = view.findViewById(R.id.tvItemMonth);
        TextView tvFinalCost = view.findViewById(R.id.tvItemFinalCost);

        String month     = cursor.getString(cursor.getColumnIndexOrThrow(DataHelper.COL_MONTH));
        double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(DataHelper.COL_FINAL_COST));

        tvMonth.setText(month);
        tvFinalCost.setText(String.format("RM %.2f", finalCost));
    }
}