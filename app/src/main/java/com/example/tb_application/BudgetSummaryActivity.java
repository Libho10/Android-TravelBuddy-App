package com.example.tb_application;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.content.Intent;
import java.util.Locale;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class BudgetSummaryActivity extends AppCompatActivity

{

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_budget_summary);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;

        });

        Button nextButton = findViewById(R.id.nextButton);
        nextButton.setOnClickListener(v ->
        {
            Intent intent = new Intent(BudgetSummaryActivity.this, MainActivityMenu.class);
            startActivity(intent);
            finish();
        });


        TextView  subtotalTextView = findViewById(R.id.subtotalTextView);
       TextView discountTextView = findViewById(R.id.discountTextView);
      TextView  finalTotalTextView = findViewById(R.id.finalTotalTextView);

        Intent intent = getIntent();
        double subtotal = intent.getDoubleExtra("subtotal", 0);
        double discount = intent.getDoubleExtra("discount", 0);
        double total = intent.getDoubleExtra("total", 0);

        subtotalTextView.setText(String.format(Locale.getDefault(), "Subtotal: $%.2f", subtotal));
        discountTextView.setText(String.format(Locale.getDefault(), "Discount: %.0f%% ($%.2f)", (discount > 0) ? (discount / subtotal) * 100 : 0, discount));
        finalTotalTextView.setText(String.format(Locale.getDefault(), "Total: $%.2f", total));


    }
}