package com.example.wattpocket_sabrina_cdcs2405c;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        TextView navCalculatorAbout = findViewById(R.id.navCalculatorAbout);
        TextView navHistoryAbout = findViewById(R.id.navHistoryAbout);
        TextView navAboutCurrent = findViewById(R.id.navAboutCurrent);

        navCalculatorAbout.setOnClickListener(v -> {
            Intent intent = new Intent(AboutActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        navHistoryAbout.setOnClickListener(v -> {
            Intent intent = new Intent(AboutActivity.this, BillHistoryActivity.class);
            startActivity(intent);
            finish();
        });

        navAboutCurrent.setOnClickListener(v -> {
            // Already on About page
        });

        TextView txtWebsite = findViewById(R.id.txtWebsite);

        txtWebsite.setOnClickListener(v -> {
            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    android.net.Uri.parse("https://github.com/sabrinabbas/WattPocket-")
            );
            startActivity(intent);
        });
    }
}