package com.example.wattpocket_sabrina_cdcs2405c;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.Intent;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText editUnits;
    Button btnCalculate;
    SeekBar seekBarRebate;
    TextView txtRebateValue;

    LinearLayout resultCard;
    TextView txtResultMonth, txtResultUnits;
    TextView txtResultCharges, txtResultRebate, txtResultFinal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        txtRebateValue = findViewById(R.id.txtRebateValue);
        editUnits = findViewById(R.id.editUnits);
        btnCalculate = findViewById(R.id.btnCalculate);

        resultCard = findViewById(R.id.resultCard);
        txtResultMonth = findViewById(R.id.txtResultMonth);
        txtResultUnits = findViewById(R.id.txtResultUnits);
        txtResultCharges = findViewById(R.id.txtResultCharges);
        txtResultRebate = findViewById(R.id.txtResultRebate);
        txtResultFinal = findViewById(R.id.txtResultFinal);

        String[] months = {
                "January", "February", "March", "April",
                "May", "June", "July", "August",
                "September", "October", "November", "December"
        };

        String[] rebates = {"0%", "1%", "2%", "3%", "4%", "5%"};

        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, months);
        monthAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        txtRebateValue.setText("Selected rebate: " + progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        btnCalculate.setOnClickListener(v -> calculateBill());

        TextView navHistory = findViewById(R.id.navHistory);

        navHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BillHistoryActivity.class);
            startActivity(intent);
        });

        TextView navAbout = findViewById(R.id.navAbout);

        navAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });

        TextView navCalculator = findViewById(R.id.navCalculator);

        navCalculator.setOnClickListener(v -> {
            // Already on Calculator page
        });
    }

    private void calculateBill() {

        String unitsText = editUnits.getText().toString().trim();

        if (unitsText.isEmpty()) {
            editUnits.setError("Please enter electricity units");
            editUnits.requestFocus();
            Toast.makeText(this,
                    "Please enter your electricity usage.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(unitsText);
        } catch (NumberFormatException e) {
            editUnits.setError("Please enter a valid number");
            return;
        }

        if (units < 1 || units > 1000) {
            editUnits.setError("Units must be between 1 and 1000");
            editUnits.requestFocus();
            Toast.makeText(this,
                    "Electricity usage must be 1–1000 kWh.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        double charges;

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

        int rebatePercent = seekBarRebate.getProgress();

        double rebateAmount = charges * rebatePercent / 100.0;
        double finalCost = charges - rebateAmount;

        String month = spinnerMonth.getSelectedItem().toString();

// Save bill into SQLite database
        BillDatabaseHelper databaseHelper = new BillDatabaseHelper(this);

        long result = databaseHelper.insertBill(
                month,
                units,
                charges,
                rebatePercent,
                rebateAmount,
                finalCost
        );

        if (result != -1) {
            Toast.makeText(this,
                    "Bill calculated and saved successfully!",
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this,
                    "Calculation completed, but saving failed.",
                    Toast.LENGTH_SHORT).show();
        }

        displayResult(month, units, charges,
                rebatePercent, rebateAmount, finalCost);
    }

    private void displayResult(String month, int units,
                               double charges, int rebatePercent,
                               double rebateAmount, double finalCost) {

        txtResultMonth.setText("Month: " + month);
        txtResultUnits.setText("Units used: " + units + " kWh");

        txtResultCharges.setText(
                "Total charges: RM " +
                        String.format(Locale.US, "%.2f", charges));

        txtResultRebate.setText(
                "Rebate (" + rebatePercent + "%): RM " +
                        String.format(Locale.US, "%.2f", rebateAmount));

        txtResultFinal.setText(
                "FINAL COST: RM " +
                        String.format(Locale.US, "%.2f", finalCost));

        resultCard.setVisibility(LinearLayout.VISIBLE);
    }
}