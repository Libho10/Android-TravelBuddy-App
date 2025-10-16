package com.example.tb_application;

import android.os.Bundle;
import android.widget.Button;
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivityMenu extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_menu);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button viewGalleryButton = findViewById(R.id.viewGalleryButton);
        Button planTripButton = findViewById(R.id.planTripButton);
        Button createMemoryButton = findViewById(R.id.createMemoryButton);

        viewGalleryButton.setOnClickListener( v -> {//TODO: Add code to open gallery screen
             });

        planTripButton.setOnClickListener((v -> {
            Intent intent = new Intent (MainActivityMenu.this, ActivityPlanTrip.class);
            startActivity(intent);
             }));

        createMemoryButton.setOnClickListener(v->
        {
            Intent intent = new Intent(MainActivityMenu.this, CreateMemoryActivity.class);
            startActivity(intent);
        });
    }
}