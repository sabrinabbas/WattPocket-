package com.example.wattpocket_sabrina_cdcs2405c;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

public class BillHistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    TextView navCalculatorHistory, navHistoryCurrent, navAboutHistory;
    BillDatabaseHelper databaseHelper;

    ArrayList<Integer> billIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_history);

        listViewBills = findViewById(R.id.listViewBills);

        navCalculatorHistory = findViewById(R.id.navCalculatorHistory);
        navHistoryCurrent = findViewById(R.id.navHistoryCurrent);
        navAboutHistory = findViewById(R.id.navAboutHistory);

        navCalculatorHistory.setOnClickListener(v -> {
            Intent intent = new Intent(BillHistoryActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        navHistoryCurrent.setOnClickListener(v -> {
            // Already on History page
        });

        navAboutHistory.setOnClickListener(v -> {
            Intent intent = new Intent(BillHistoryActivity.this, AboutActivity.class);
            startActivity(intent);
            finish();
        });

        databaseHelper = new BillDatabaseHelper(this);


        listViewBills.setOnItemClickListener((parent, view, position, id) -> {

            int selectedBillId = billIds.get(position);

            Intent intent = new Intent(
                    BillHistoryActivity.this,
                    BillDetailsActivity.class
            );

            intent.putExtra("bill_id", selectedBillId);

            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBillHistory();
    }

    private void loadBillHistory() {

        ArrayList<String> billList = new ArrayList<>();

        billIds.clear();

        Cursor cursor = databaseHelper.getAllBills();

        if (cursor != null) {

            while (cursor.moveToNext()) {

                int billId = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id"));

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow("month"));

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("final_cost"));

                billIds.add(billId);

                String billInfo = month + "        RM "
                        + String.format("%.2f", finalCost);

                billList.add(billInfo);
            }

            cursor.close();
        }

        BillHistoryAdapter adapter = new BillHistoryAdapter(
                this,
                billList
        );

        listViewBills.setAdapter(adapter);

        listViewBills.setAdapter(adapter);
    }
    private class BillHistoryAdapter extends ArrayAdapter<String> {

        public BillHistoryAdapter(Context context, ArrayList<String> bills) {
            super(context, 0, bills);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {

            View view = convertView;

            if (view == null) {
                view = LayoutInflater.from(getContext())
                        .inflate(R.layout.item_bill_history, parent, false);
            }

            String billInfo = getItem(position);
            String[] parts = billInfo.split("        RM ");

            TextView txtMonth = view.findViewById(R.id.txtHistoryMonth);
            TextView txtCost = view.findViewById(R.id.txtHistoryCost);

            txtMonth.setText(parts[0]);
            txtCost.setText("RM " + parts[1]);

            return view;
        }
    }
}