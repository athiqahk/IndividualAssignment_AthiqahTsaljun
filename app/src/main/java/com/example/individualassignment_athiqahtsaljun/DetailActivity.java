package com.example.individualassignment_athiqahtsaljun;

import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.slider.Slider;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    // View mode TextViews
    TextView tvDetailMonth, tvDetailUnits, tvDetailRebate,
            tvDetailTotalCharges, tvDetailFinalCost;

    // Edit mode inputs
    LinearLayout layoutEdit;
    Spinner spinnerEditMonth;
    EditText etEditUnits;
    Slider sliderEditRebate;
    EditText etEditRebate;
    TextView tvEditRebateValue;

    // Buttons
    Button btnEdit, btnSaveEdit, btnDelete;

    DataHelper db;
    long recordId;
    private boolean syncing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Bill Detail");
        }

        tvDetailMonth        = findViewById(R.id.tvDetailMonth);
        tvDetailUnits        = findViewById(R.id.tvDetailUnits);
        tvDetailRebate       = findViewById(R.id.tvDetailRebate);
        tvDetailTotalCharges = findViewById(R.id.tvDetailTotalCharges);
        tvDetailFinalCost    = findViewById(R.id.tvDetailFinalCost);

        layoutEdit        = findViewById(R.id.layoutEdit);
        spinnerEditMonth  = findViewById(R.id.spinnerEditMonth);
        etEditUnits       = findViewById(R.id.etEditUnits);
        sliderEditRebate  = findViewById(R.id.sliderEditRebate);
        etEditRebate      = findViewById(R.id.etEditRebate);
        tvEditRebateValue = findViewById(R.id.tvEditRebateValue);

        btnEdit     = findViewById(R.id.btnEdit);
        btnSaveEdit = findViewById(R.id.btnSaveEdit);
        btnDelete   = findViewById(R.id.btnDelete);

        recordId = getIntent().getLongExtra("RECORD_ID", -1);
        if (recordId == -1) {
            Toast.makeText(this, "Error: record not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db = new DataHelper(this);

        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEditMonth.setAdapter(monthAdapter);

        setupRebateSync();
        loadRecord();

        btnEdit.setOnClickListener(v -> {
            if (layoutEdit.getVisibility() == View.GONE) {
                layoutEdit.setVisibility(View.VISIBLE);
                btnEdit.setText("Cancel Edit");
                prefillEditFields();
            } else {
                layoutEdit.setVisibility(View.GONE);
                btnEdit.setText("Edit Record");
            }
        });

        btnSaveEdit.setOnClickListener(v -> {
            if (validateEditInput()) {
                saveEdits();
            }
        });

        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    // ─── Rebate slider <-> text box sync (decimals supported) ───
    private void setupRebateSync() {
        sliderEditRebate.addOnChangeListener((slider, value, fromUser) -> {
            tvEditRebateValue.setText("Rebate: " + MainActivity.fmtRebate(value) + "%");
            if (fromUser && !syncing) {
                syncing = true;
                etEditRebate.setText(MainActivity.fmtRebate(value));
                etEditRebate.setSelection(etEditRebate.getText().length());
                syncing = false;
            }
        });

        etEditRebate.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override
            public void afterTextChanged(Editable s) {
                if (syncing) return;
                String t = s.toString().trim();
                if (t.isEmpty() || t.equals(".")) {
                    tvEditRebateValue.setText("Rebate: 0%");
                    return;
                }
                try {
                    double v = Double.parseDouble(t);
                    if (v < 0) v = 0;
                    if (v > 5) { v = 5; etEditRebate.setError("Maximum rebate is 5%"); }
                    float fv = Math.round(v / 0.05f) * 0.05f;
                    syncing = true;
                    sliderEditRebate.setValue(fv);
                    syncing = false;
                    tvEditRebateValue.setText("Rebate: " + MainActivity.fmtRebate(v) + "%");
                } catch (NumberFormatException e) {
                    etEditRebate.setError("Enter a valid number");
                }
            }
        });
    }

    private double getEditRebate() {
        String t = etEditRebate.getText().toString().trim();
        if (t.isEmpty() || t.equals(".")) return 0;
        try {
            double v = Double.parseDouble(t);
            if (v < 0) v = 0;
            if (v > 5) v = 5;
            return v;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void loadRecord() {
        Cursor cursor = db.getRecordById(recordId);
        if (cursor != null && cursor.moveToFirst()) {
            String month        = cursor.getString(cursor.getColumnIndexOrThrow(DataHelper.COL_MONTH));
            double units        = cursor.getDouble(cursor.getColumnIndexOrThrow(DataHelper.COL_UNITS));
            double rebate       = cursor.getDouble(cursor.getColumnIndexOrThrow(DataHelper.COL_REBATE));
            double totalCharges = cursor.getDouble(cursor.getColumnIndexOrThrow(DataHelper.COL_TOTAL_CHARGES));
            double finalCost    = cursor.getDouble(cursor.getColumnIndexOrThrow(DataHelper.COL_FINAL_COST));

            tvDetailMonth.setText(month);
            tvDetailUnits.setText(String.format(Locale.US, "%.1f kWh", units));
            tvDetailRebate.setText(MainActivity.fmtRebate(rebate) + "%");
            tvDetailTotalCharges.setText(String.format(Locale.US, "RM %.2f", totalCharges));
            tvDetailFinalCost.setText(String.format(Locale.US, "RM %.2f", finalCost));

            cursor.close();
        }
    }

    private void prefillEditFields() {
        Cursor cursor = db.getRecordById(recordId);
        if (cursor != null && cursor.moveToFirst()) {
            String month = cursor.getString(cursor.getColumnIndexOrThrow(DataHelper.COL_MONTH));
            double units = cursor.getDouble(cursor.getColumnIndexOrThrow(DataHelper.COL_UNITS));
            double rebate = cursor.getDouble(cursor.getColumnIndexOrThrow(DataHelper.COL_REBATE));

            String[] months = getResources().getStringArray(R.array.months);
            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(month)) {
                    spinnerEditMonth.setSelection(i);
                    break;
                }
            }

            etEditUnits.setText(MainActivity.fmtRebate(units));
            etEditRebate.setText(MainActivity.fmtRebate(rebate));
            float fv = Math.round(Math.min(Math.max(rebate, 0), 5) / 0.05f) * 0.05f;
            sliderEditRebate.setValue(fv);
            tvEditRebateValue.setText("Rebate: " + MainActivity.fmtRebate(rebate) + "%");

            cursor.close();
        }
    }

    private boolean validateEditInput() {
        String unitsStr = etEditUnits.getText().toString().trim();
        if (unitsStr.isEmpty()) {
            etEditUnits.setError("Please enter the units used");
            etEditUnits.requestFocus();
            return false;
        }
        double units;
        try {
            units = Double.parseDouble(unitsStr);
        } catch (NumberFormatException e) {
            etEditUnits.setError("Enter a valid number");
            etEditUnits.requestFocus();
            return false;
        }
        if (units < 1 || units > 1000) {
            etEditUnits.setError("Units must be between 1 and 1000");
            etEditUnits.requestFocus();
            return false;
        }
        return true;
    }

    private void saveEdits() {
        String month  = spinnerEditMonth.getSelectedItem().toString();
        double units  = Double.parseDouble(etEditUnits.getText().toString().trim());
        double rebate = getEditRebate();

        double totalCharges = calculateElectricityBill(units);
        double finalCost    = totalCharges - (totalCharges * rebate / 100.0);

        db.updateRecord(recordId, month, units, rebate, totalCharges, finalCost);
        Toast.makeText(this, "Record updated successfully", Toast.LENGTH_SHORT).show();

        loadRecord();
        layoutEdit.setVisibility(View.GONE);
        btnEdit.setText("Edit Record");
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this bill record? This cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.deleteRecord(recordId);
                    Toast.makeText(this, "Record deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private double calculateElectricityBill(double kwh) {
        double total = 0;
        double remaining = kwh;
        if (remaining > 600) { total += (remaining - 600) * 0.546; remaining = 600; }
        if (remaining > 300) { total += (remaining - 300) * 0.516; remaining = 300; }
        if (remaining > 200) { total += (remaining - 200) * 0.334; remaining = 200; }
        total += remaining * 0.218;
        return total;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
