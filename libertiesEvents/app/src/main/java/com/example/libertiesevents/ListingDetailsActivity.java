package com.example.libertiesevents;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ListingDetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {





        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_listing_details);

        Button backButton = findViewById(R.id.backButton);

        Button registerButton = findViewById(R.id.eventRegisterButton);
        registerButton.setOnClickListener (v -> {
            String listingId = getIntent().getStringExtra("listingId");
            String userId = FirebaseAuth.getInstance() .getCurrentUser().getUid();

            Map<String, Object> registration = new HashMap<>();
            registration.put("userId", userId);
            registration.put("listingId", listingId);
            registration.put("dateSubscribed", FieldValue.serverTimestamp());


            FirebaseFirestore.getInstance() .collection("subscriptions") .add(registration)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this, "Registration successful", Toast.LENGTH_SHORT).show();
                        registerButton.setEnabled(false);
                        registerButton.setText("Registered");
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Registration failed", Toast.LENGTH_SHORT).show());
        });



        TextView titleText = findViewById(R.id.detailTitle);
        TextView typeText = findViewById(R.id.detailType);
        TextView locationText = findViewById(R.id.detailLocation);
        TextView descriptionText =
                findViewById(R.id.detailDescription);


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.adminTitle), (v, insets) -> {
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