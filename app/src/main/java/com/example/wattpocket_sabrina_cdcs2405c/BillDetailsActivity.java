package com.example.wattpocket_sabrina_cdcs2405c;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class BillDetailsActivity extends AppCompatActivity {

    TextView detailMonth, detailUnits, detailCharges,
            detailRebate, detailFinalCost;
    Button btnEditBill, btnDeleteBill;

    BillDatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_details);

        detailMonth = findViewById(R.id.detailMonth);
        detailUnits = findViewById(R.id.detailUnits);
        detailCharges = findViewById(R.id.detailCharges);
        detailRebate = findViewById(R.id.detailRebate);
        detailFinalCost = findViewById(R.id.detailFinalCost);
        btnEditBill = findViewById(R.id.btnEditBill);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);

        databaseHelper = new BillDatabaseHelper(this);

        int billId = getIntent().getIntExtra("bill_id", -1);

        loadBillDetails(billId);
        btnEditBill.setOnClickListener(v -> {

            Intent intent = new Intent(
                    BillDetailsActivity.this,
                    BillEditActivity.class
            );

            intent.putExtra("bill_id", billId);

            startActivity(intent);
        });

        btnDeleteBill.setOnClickListener(v -> {

            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Delete Bill")
                    .setMessage("Are you sure you want to delete this bill?")
                    .setPositiveButton("Delete", (dialog, which) -> {

                        databaseHelper.deleteBill(billId);

                        Toast.makeText(this,
                                "Bill deleted successfully!",
                                Toast.LENGTH_SHORT).show();

                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();

        });
    }

    private void loadBillDetails(int billId) {

        Cursor cursor = databaseHelper.getBillById(billId);

        if (cursor != null && cursor.moveToFirst()) {

            String month = cursor.getString(
                    cursor.getColumnIndexOrThrow("month"));

            int units = cursor.getInt(
                    cursor.getColumnIndexOrThrow("units"));

            double charges = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("charges"));

            int rebatePercent = cursor.getInt(
                    cursor.getColumnIndexOrThrow("rebate_percent"));

            double rebateAmount = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("rebate_amount"));

            double finalCost = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("final_cost"));

            detailMonth.setText("Month: " + month);

            detailUnits.setText("Units used: " + units + " kWh");

            detailCharges.setText(String.format(
                    Locale.US, "Total charges: RM %.2f", charges));

            detailRebate.setText(String.format(
                    Locale.US, "Rebate: %d%% (RM %.2f)",
                    rebatePercent, rebateAmount));

            detailFinalCost.setText(String.format(
                    Locale.US, "Final Cost: RM %.2f", finalCost));
        }

        if (cursor != null) {
            cursor.close();
        }
    }
}