package com.example.libertiesevents;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class AdminDashboardActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    double latitude;
    double longitude;

    @Override
    protected void onCreate(Bundle savedInstanceState) {




        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_dashboard);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        EditText titleInput = findViewById(R.id.listingTitleInput);
        EditText locationInput = findViewById(R.id.listingLocationInput);
        EditText descriptionInput = findViewById(R.id.listingDescriptionInput);
        Spinner typeSpinner = findViewById(R.id.listingTypeSpinner);
        Button saveButton = findViewById(R.id.saveListingButton);
        Button backButton = findViewById(R.id.adminBackButton);
        ListView adminListingsList = findViewById(R.id.adminListingList);

        EditText listingLatitudeInput =
                findViewById(R.id.listingLatitudeInput);

        EditText listingLongitudeInput =
                findViewById(R.id.listingLongitudeInput);


        String[] listingType = {"Event", "Service"};

        //adapter that displays spinner objects
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listingType);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(typeAdapter);
        backButton.setOnClickListener(v -> finish());

        saveButton.setOnClickListener(v -> {
            String title = titleInput.getText().toString();
            String location = locationInput.getText().toString();
            String description = descriptionInput.getText().toString();
            String type = typeSpinner.getSelectedItem().toString();
            String latitudeText = listingLatitudeInput.getText().toString();
            String longitudeText = listingLongitudeInput.getText().toString();


            if (title.isEmpty() || location.isEmpty() || description.isEmpty() || latitudeText.isEmpty()|| longitudeText.isEmpty()) {
                Toast.makeText(this,
                        "Please fill in all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

                //coordinate check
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




            Map<String, Object> listing = new HashMap<>();
            listing.put("title", title);
            listing.put("type", type);
            listing.put("location", location);
            listing.put("description", description);
            listing.put("createdBy", auth.getCurrentUser().getUid());
            listing.put("createdAt", com.google.firebase.firestore.FieldValue.serverTimestamp());
            listing.put("latitude", latitude);
            listing.put("longitude", longitude);


            db.collection("listings")
                    .add(listing)
                    .addOnSuccessListener(documentReference -> {

                        Toast.makeText(this,
                                "Listing added successfully!",
                                Toast.LENGTH_SHORT).show();

                        titleInput.setText("");
                        locationInput.setText("");
                        descriptionInput.setText("");
                        loadListings(adminListingsList);

                    })
                    .addOnFailureListener(e -> {

                        Toast.makeText(this,
                                "Error: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();

                    });












        });








        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.adminTitle), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void loadListings(ListView listView){
        db.collection("listings")
                .get()
                .addOnSuccessListener(result -> {
                    ArrayList<String> listingNames = new ArrayList<>();
                    ArrayList<DocumentSnapshot> listingDocuments = new ArrayList<>();

                    for(DocumentSnapshot document : result){
                        String title = document.getString("title");
                        String type = document.getString("type");
                        String location = document.getString("location");


                        listingNames.add(title + " (" + type + ") - " + location);
                        listingDocuments.add(document);
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listingNames);

                    listView.setAdapter(adapter);

                    listView.setOnItemClickListener((parent, view, position, id) -> {

                        Toast.makeText(this, "You clicked listing " + position,
                                Toast.LENGTH_LONG).show();

                        DocumentSnapshot selectedDocument = listingDocuments.get(position);
                        String documentId = selectedDocument.getId();

                        String[] options = {"Edit listing", "delete listing", "cancel"};
                        new AlertDialog.Builder(this) .setTitle("Manage listing") .setItems(options, (dialogue, which) -> {
                            if(which == 0){
                                Intent intent = new Intent(AdminDashboardActivity.this, EditListingActivity.class);
                                intent.putExtra("documentId", documentId);
                                startActivity(intent);
                            } else if (which ==1){
                                new AlertDialog.Builder(this)
                                        .setTitle("delete listing")
                                        .setMessage("Are you sure?")
                                        .setPositiveButton("Delete", (d, w) -> {

                                            db.collection("listings")
                                                    .document(documentId)
                                                    .delete()
                                                    .addOnSuccessListener(unused -> {
                                                        Toast.makeText(this, "Listing deleted",
                                                                Toast.LENGTH_SHORT).show();
                                                        loadListings(listView);
                                                    })
                                                    .addOnFailureListener(e ->
                                                            Toast.makeText(this, "Delete failed",
                                                                    Toast.LENGTH_SHORT).show());
                                        })
                                        .setNegativeButton("Cancel", null)
                                        .show();

                            }
                        }).show();



                    });
                });


    }
    @Override
    protected void onResume() {
        super.onResume();

        ListView listView = findViewById(R.id.adminListingList);

        if (db != null && listView != null) {
            loadListings(listView);
        }
    }

}