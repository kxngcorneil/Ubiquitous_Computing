package com.example.libertiesevents;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ListingDetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {





        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_listing_details);

        Button backButton = findViewById(R.id.backButton);



        TextView titleText = findViewById(R.id.detailTitle);
        TextView typeText = findViewById(R.id.detailType);
        TextView locationText = findViewById(R.id.detailLocation);
        TextView descriptionText =
                findViewById(R.id.detailDescription);


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;


        });
        Intent intent = getIntent();

        String title = intent.getStringExtra("title");
        String type = intent.getStringExtra("type");
        String location = intent.getStringExtra("location");
        String description = intent.getStringExtra("description");

        titleText.setText(title == null ? "Untitled listing" : title);
        typeText.setText(type == null ? "Listing" : type);
        locationText.setText(location == null ? "Location unavailable" : location);
        descriptionText.setText(description == null ? "No description available" : description);

        backButton.setOnClickListener(v -> finish());




    }
}