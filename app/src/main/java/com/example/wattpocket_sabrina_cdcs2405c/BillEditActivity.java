package com.example.wattpocket_sabrina_cdcs2405c;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class BillEditActivity extends AppCompatActivity {

    Spinner editSpinnerMonth, editSpinnerRebate;
    EditText editUnits;
    Button btnUpdateBill, btnCancelEdit;

    BillDatabaseHelper databaseHelper;
    int billId;

    String[] months = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    String[] rebates = {
            "0%", "1%", "2%", "3%", "4%", "5%"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_edit);

        editSpinnerMonth = findViewById(R.id.editSpinnerMonth);
        editUnits = findViewById(R.id.editUnits);
        editSpinnerRebate = findViewById(R.id.editSpinnerRebate);
        btnUpdateBill = findViewById(R.id.btnUpdateBill);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);

        databaseHelper = new BillDatabaseHelper(this);

        // Set up Month Spinner
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        monthAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        editSpinnerMonth.setAdapter(monthAdapter);

        // Set up Rebate Spinner
        ArrayAdapter<String> rebateAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                rebates
        );

        rebateAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        editSpinnerRebate.setAdapter(rebateAdapter);

        // Get selected bill ID
        billId = getIntent().getIntExtra("bill_id", -1);

        // Load existing bill data
        loadExistingBill();

        // Update button
        btnUpdateBill.setOnClickListener(v -> updateBill());

        // Cancel button
        btnCancelEdit.setOnClickListener(v -> finish());
    }

    private void loadExistingBill() {

        Cursor cursor = databaseHelper.getBillById(billId);

        if (cursor != null && cursor.moveToFirst()) {

            String month = cursor.getString(
                    cursor.getColumnIndexOrThrow("month"));

            int units = cursor.getInt(
                    cursor.getColumnIndexOrThrow("units"));

            int rebatePercent = cursor.getInt(
                    cursor.getColumnIndexOrThrow("rebate_percent"));

            // Set existing month
            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(month)) {
                    editSpinnerMonth.setSelection(i);
                    break;
                }
            }

            // Set existing units
            editUnits.setText(String.valueOf(units));

            // Set existing rebate
            editSpinnerRebate.setSelection(rebatePercent);
        }

        if (cursor != null) {
            cursor.close();
        }
    }

    private void updateBill() {

        String unitsText = editUnits.getText().toString().trim();

        // Validate empty input
        if (unitsText.isEmpty()) {
            editUnits.setError("Please enter electricity units");
            editUnits.requestFocus();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(unitsText);
        } catch (NumberFormatException e) {
            editUnits.setError("Please enter a valid number");
            editUnits.requestFocus();
            return;
        }

        // Validate units range
        if (units < 1 || units > 1000) {
            editUnits.setError("Units must be between 1 and 1000");
            editUnits.requestFocus();
            return;
        }

        // Calculate tiered charges
        double charges = 0;

        if (units <= 200) {
            charges = units * 0.218;
        } else if (units <= 300) {
            charges = (200 * 0.218)
                    + ((units - 200) * 0.334);
        } else if (units <= 600) {
            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);
        } else {
            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        // Get selected rebate
        int rebatePercent = editSpinnerRebate.getSelectedItemPosition();

        // Calculate rebate and final cost
        double rebateAmount = charges * rebatePercent / 100.0;
        double finalCost = charges - rebateAmount;

        // Get selected month
        String month = editSpinnerMonth.getSelectedItem().toString();

        // Update existing bill in SQLite
        int result = databaseHelper.updateBill(
                billId,
                month,
                units,
                charges,
                rebatePercent,
                rebateAmount,
                finalCost
        );


        if (result > 0) {

            Toast.makeText(this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(
                    BillEditActivity.this,
                    BillHistoryActivity.class
            );

            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

            startActivity(intent);
            finish();

        } else {

            Toast.makeText(this,
                    "Failed to update bill.",
                    Toast.LENGTH_SHORT).show();
        }
    }
}