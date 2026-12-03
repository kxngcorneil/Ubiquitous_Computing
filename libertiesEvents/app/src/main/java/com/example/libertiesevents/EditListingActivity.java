package com.example.libertiesevents;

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

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EditListingActivity extends AppCompatActivity {

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_listing);

        db = FirebaseFirestore.getInstance();

        EditText titleInput = findViewById(R.id.editTitleInput);
        EditText locationInput = findViewById(R.id.editLocationInput);
        EditText descriptionInput = findViewById(R.id.editDescriptionInput);
        Spinner typeSpinner = findViewById(R.id.editTypeSpinner);

        Button updateButton = findViewById(R.id.updateListingButton);
        Button cancelButton = findViewById(R.id.cancelEditButton);
        EditText latitudeInput = findViewById(R.id.editLatitudeInput);

        EditText longitudeInput = findViewById(R.id.editLongitudeInput);

        String[] types = {"Event", "Service"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, types);

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        typeSpinner.setAdapter(adapter);

        String documentId = getIntent().getStringExtra("documentId");

        db.collection("listings")
                        .document(documentId).get() .addOnSuccessListener(document -> {
                    titleInput.setText(document.getString("title"));
                    locationInput.setText(document.getString("location"));
                    descriptionInput.setText(document.getString("description"));
                    Double longitude = document.getDouble("longitude");

                    Double latitude = document.getDouble("latitude");

                    String type = document.getString("type");

                    if(latitude != null){
                        latitudeInput.setText((String.valueOf(latitude)));
                    }

                    if(longitude != null){
                        longitudeInput.setText((String.valueOf(longitude)));
                    }


        if ("Service".equals(type)) {
            typeSpinner.setSelection(1);
        } else {
            typeSpinner.setSelection(0);
        }
    });

        updateButton.setOnClickListener(v -> {

            String title = titleInput.getText().toString().trim();
            String location = locationInput.getText().toString().trim();
            String description = descriptionInput.getText().toString().trim();
            String type = typeSpinner.getSelectedItem().toString();

            String latitudeText = latitudeInput.getText().toString().trim();
            String longitudeText = longitudeInput.getText().toString().trim();

            if (latitudeText.isEmpty() || longitudeText.isEmpty()) {
                Toast.makeText(this, "Enter latitude and longitude",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            double latitude;
            double longitude;

            try {
                latitude = Double.parseDouble(latitudeText);
                longitude = Double.parseDouble(longitudeText);

                if (latitude < -90 || latitude > 90
                        || longitude < -180 || longitude > 180) {
                    Toast.makeText(this, "Invalid coordinates",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

            } catch (NumberFormatException e) {
                Toast.makeText(this, "Enter valid coordinates",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (title.isEmpty() || location.isEmpty() || description.isEmpty()) {
                Toast.makeText(this, "Fill in all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> updates = new HashMap<>();
            updates.put("title", title);
            updates.put("type", type);
            updates.put("location", location);
            updates.put("description", description);
            updates.put("latitude", latitude);
            updates.put("longitude", longitude);

            db.collection("listings")
                    .document(documentId)
                    .update(updates)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Listing updated!",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Update failed: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show());
        });

        cancelButton.setOnClickListener(v -> finish());







        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}