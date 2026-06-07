package com.example.individualassignment_athiqahtsaljun;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.slider.Slider;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // UI elements
    Spinner spinnerMonth;
    EditText etUnits;
    Slider sliderRebate;       // slider for quick rebate selection
    EditText etRebate;         // box for exact decimal rebate (e.g. 1.2, 3.45)
    TextView tvRebateValue, tvTotalCharges, tvFinalCost;
    LinearLayout layoutResult;
    Button btnCalculate, btnViewRecords;

    // Guard flag so slider <-> text syncing doesn't loop forever
    private boolean syncing = false;

    // Holds calculated values so we can save them to DB
    double totalCharges = 0;
    double finalCost = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Assign View objects
        spinnerMonth   = findViewById(R.id.spinnerMonth);
        etUnits        = findViewById(R.id.etUnits);
        sliderRebate   = findViewById(R.id.sliderRebate);
        etRebate       = findViewById(R.id.etRebate);
        tvRebateValue  = findViewById(R.id.tvRebateValue);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost    = findViewById(R.id.tvFinalCost);
        layoutResult   = findViewById(R.id.layoutResult);
        btnCalculate   = findViewById(R.id.btnCalculate);
        btnViewRecords = findViewById(R.id.btnViewRecords);

        // 2. Fill up the month Spinner from the String Array
        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.months,
                android.R.layout.simple_spinner_item
        );
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        // 3. Keep slider and text box in sync (both allow decimals now)
        setupRebateSync();

        // 4. Calculate button
        btnCalculate.setOnClickListener(v -> {
            if (validateInput()) {
                performCalculation();
            }
        });

        // 5. View Records button
        btnViewRecords.setOnClickListener(v ->
                startActivity(new Intent(this, RecordsActivity.class)));

    }

    // ─────────────────────────────────────────────
    // REBATE: two-way sync between slider and text box
    // ─────────────────────────────────────────────
    private void setupRebateSync() {
        // Dragging the slider updates the text box
        sliderRebate.addOnChangeListener((slider, value, fromUser) -> {
            updateRebateLabel(value);
            if (fromUser && !syncing) {
                syncing = true;
                etRebate.setText(trimNum(value));
                etRebate.setSelection(etRebate.getText().length());
                syncing = false;
            }
        });

        // Typing in the box updates the slider
        etRebate.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override
            public void afterTextChanged(Editable s) {
                if (syncing) return;
                String t = s.toString().trim();
                if (t.isEmpty() || t.equals(".")) {
                    updateRebateLabel(0);
                    return;
                }
                try {
                    double v = Double.parseDouble(t);
                    if (v < 0) v = 0;
                    if (v > 5) {
                        v = 5;
                        etRebate.setError("Maximum rebate is 5%");
                    }
                    // round to slider step grid (0.05) before setting the slider
                    float fv = Math.round(v / 0.05f) * 0.05f;
                    syncing = true;
                    sliderRebate.setValue(fv);
                    syncing = false;
                    updateRebateLabel(v);
                } catch (NumberFormatException e) {
                    etRebate.setError("Enter a valid number");
                }
            }
        });
    }

    private void updateRebateLabel(double value) {
        tvRebateValue.setText("Rebate: " + fmtRebate(value) + "%");
    }

    // Reads the exact rebate the user wants (text box is the source of truth)
    private double getRebate() {
        String t = etRebate.getText().toString().trim();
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

    // ─────────────────────────────────────────────
    // INPUT VALIDATION
    // ─────────────────────────────────────────────
    private boolean validateInput() {
        String unitsStr = etUnits.getText().toString().trim();

        if (unitsStr.isEmpty()) {
            etUnits.setError("Please enter the units used");
            etUnits.requestFocus();
            return false;
        }

        double units;
        try {
            units = Double.parseDouble(unitsStr);
        } catch (NumberFormatException e) {
            etUnits.setError("Enter a valid number");
            etUnits.requestFocus();
            return false;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000");
            etUnits.requestFocus();
            return false;
        }

        return true;
    }

    // ─────────────────────────────────────────────
    // CALCULATION
    // ─────────────────────────────────────────────
    private void performCalculation() {
        double units    = Double.parseDouble(etUnits.getText().toString().trim());
        double rebatePct = getRebate();
        String month    = spinnerMonth.getSelectedItem().toString();

        totalCharges = calculateElectricityBill(units);
        finalCost    = totalCharges - (totalCharges * rebatePct / 100.0);

        tvTotalCharges.setText(String.format(Locale.US, "RM %.2f", totalCharges));
        tvFinalCost.setText(String.format(Locale.US, "RM %.2f", finalCost));
        layoutResult.setVisibility(android.view.View.VISIBLE);

        DataHelper db = new DataHelper(this);
        db.insertRecord(month, units, rebatePct, totalCharges, finalCost);

        Toast.makeText(this, "Record saved for " + month, Toast.LENGTH_SHORT).show();
    }

    // ─────────────────────────────────────────────
    // TIERED BILLING LOGIC
    // ─────────────────────────────────────────────
    private double calculateElectricityBill(double kwh) {
        double total = 0;
        double remaining = kwh;

        if (remaining > 600) { total += (remaining - 600) * 0.546; remaining = 600; }
        if (remaining > 300) { total += (remaining - 300) * 0.516; remaining = 300; }
        if (remaining > 200) { total += (remaining - 200) * 0.334; remaining = 200; }
        total += remaining * 0.218;

        return total;
    }

    // ─────────────────────────────────────────────
    // NUMBER FORMATTING HELPERS
    // ─────────────────────────────────────────────
    // Shows a rebate without ugly trailing zeros: 5 -> "5", 1.20 -> "1.2", 3.45 -> "3.45"
    static String fmtRebate(double r) {
        if (r == Math.rint(r)) {
            return String.valueOf((long) r);
        }
        String s = String.format(Locale.US, "%.2f", r);
        if (s.endsWith("0")) s = s.substring(0, s.length() - 1);
        return s;
    }

    // Same idea but for the slider->text box value
    private String trimNum(double r) {
        return fmtRebate(r);
    }

    // ─────────────────────────────────────────────
    // OPTIONS MENU (Theme switch + About)
    // ─────────────────────────────────────────────
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_theme) {
            showThemeDialog();
            return true;
        } else if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Light / Dark / Follow-system chooser
    private void showThemeDialog() {
        final String[] options = getResources().getStringArray(R.array.theme_options);
        int current = ThemePrefs.getMode(this);

        new AlertDialog.Builder(this)
                .setTitle(R.string.theme_dialog_title)
                .setSingleChoiceItems(options, current, (dialog, which) -> {
                    ThemePrefs.saveMode(this, which);
                    ThemePrefs.applyMode(which);
                    dialog.dismiss();
                    recreate(); // re-draw this screen with the new theme
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
