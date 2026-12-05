package com.example.libertiesevents;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.text.ParseException;
import java.util.TimeZone;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AdminDashboardActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private double latitude;
    private double longitude;
    private long selectedEventDateTime = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_dashboard);

        CheckBox freeEvent = findViewById(R.id.freeEventCheckbox);
        EditText capacityInput = findViewById(R.id.capacityInput);
        EditText emailInput = findViewById(R.id.partnerEmailInput);
        EditText accessibilityInput = findViewById(R.id.accessibilityInput);
        Spinner categorySpinner = findViewById(R.id.categorySpinner);


        String[] categories = {
                "Education & Skills", "Environment & Volunteering",
                "Health & Wellbeing", "Sustainability & Makers",
                "Arts & Culture", "Family & Youth",
                "Advice & Support", "Social & Integration", "Other"
        };

        categorySpinner.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories));

        Button importButton = findViewById(R.id.importJsonButton);
        importButton.setOnClickListener(v -> importEvents());

        Button feedbackButton = findViewById(R.id.adminFeedbackButton);
        feedbackButton.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminFeedbackActivity.class));
        });


        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        EditText titleInput = findViewById(R.id.listingTitleInput);
        EditText locationInput = findViewById(R.id.listingLocationInput);
        EditText descriptionInput = findViewById(R.id.listingDescriptionInput);
        Spinner typeSpinner = findViewById(R.id.listingTypeSpinner);
        Button saveButton = findViewById(R.id.saveListingButton);
        Button backButton = findViewById(R.id.adminBackButton);
        ListView adminListingsList = findViewById(R.id.adminListingList);

        Button dateTimeButton = findViewById(R.id.selectEventDateTimeButton);
        TextView eventDateTimeText = findViewById(R.id.eventDateTimeText);

        EditText listingLatitudeInput = findViewById(R.id.listingLatitudeInput);
        EditText listingLongitudeInput = findViewById(R.id.listingLongitudeInput);

        String[] listingType = {"Event", "Service"};

        // adapter that displays spinner objects
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listingType);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(typeAdapter);

        backButton.setOnClickListener(v -> finish());

        dateTimeButton.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int startYear = calendar.get(Calendar.YEAR);
            int startMonth = calendar.get(Calendar.MONTH);
            int startDay = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePicker = new DatePickerDialog(this, (dateView, year, month, day) -> {
                Calendar selectedDate = Calendar.getInstance();
                selectedDate.set(Calendar.YEAR, year);
                selectedDate.set(Calendar.MONTH, month);
                selectedDate.set(Calendar.DAY_OF_MONTH, day);

                int startHour = calendar.get(Calendar.HOUR_OF_DAY);
                int startMinute = calendar.get(Calendar.MINUTE);

                TimePickerDialog timePicker = new TimePickerDialog(this, (timeView, hourOfDay, minute) -> {
                    selectedDate.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedDate.set(Calendar.MINUTE, minute);
                    selectedDate.set(Calendar.SECOND, 0);
                    selectedDate.set(Calendar.MILLISECOND, 0);

                    selectedEventDateTime = selectedDate.getTimeInMillis();

                    SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                    eventDateTimeText.setText(format.format(selectedDate.getTime()));
                }, startHour, startMinute, true);

                timePicker.show();
            }, startYear, startMonth, startDay);

            datePicker.show();
            // Prevent selecting dates in the past
            datePicker.getDatePicker().setMinDate(System.currentTimeMillis());
        });

        saveButton.setOnClickListener(v -> {
            String title = titleInput.getText().toString();
            String location = locationInput.getText().toString();
            String description = descriptionInput.getText().toString();
            String type = typeSpinner.getSelectedItem().toString();
            String latitudeText = listingLatitudeInput.getText().toString();
            String capacityText = capacityInput.getText().toString();
            String email = emailInput.getText().toString();
            String accessibility = accessibilityInput.getText().toString();
            String category = categorySpinner.getSelectedItem().toString();

            if(type.equals("Event") && selectedEventDateTime == 0){
                Toast.makeText(this,"please select event date and time", Toast.LENGTH_SHORT).show();
                return;
            }
            String longitudeText = listingLongitudeInput.getText().toString();

            if (title.isEmpty() || location.isEmpty() || description.isEmpty() || latitudeText.isEmpty() || longitudeText.isEmpty()) {
                Toast.makeText(this,
                        "Please fill in all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // coordinate check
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
            listing.put("isFree", freeEvent.isChecked());
            listing.put("capacity", capacityText);
            listing.put("category", category);
            listing.put("partnerEmail", email);
            listing.put("accessibility", accessibility);
            if (auth.getCurrentUser() != null) {
                listing.put("createdBy", auth.getCurrentUser().getUid());
            }
            listing.put("createdAt", FieldValue.serverTimestamp());
            listing.put("latitude", latitude);
            listing.put("longitude", longitude);
            if(type.equals("Event")){
                listing.put("eventDateTime", selectedEventDateTime);
            }

            db.collection("listings")
                    .add(listing)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this,
                                "Listing added successfully!",
                                Toast.LENGTH_SHORT).show();

                        titleInput.setText("");
                        locationInput.setText("");
                        descriptionInput.setText("");
                        listingLatitudeInput.setText("");
                        listingLongitudeInput.setText("");
                        capacityInput.setText("");
                        emailInput.setText("");
                        accessibilityInput.setText("");
                        freeEvent.setChecked(false);
                        categorySpinner.setSelection(0);
                        eventDateTimeText.setText("No date an time selected");
                        selectedEventDateTime = 0;
                        loadListings(adminListingsList);
                    })
                    .addOnFailureListener(e -> Toast.makeText(this,
                            "Error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show());
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.adminTitle), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void loadListings(ListView listView) {
        db.collection("listings")
                .get()
                .addOnSuccessListener(result -> {
                    ArrayList<String> listingNames = new ArrayList<>();
                    ArrayList<DocumentSnapshot> listingDocuments = new ArrayList<>();

                    for (DocumentSnapshot document : result) {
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
                        new AlertDialog.Builder(this).setTitle("Manage listing").setItems(options, (dialogue, which) -> {
                            if (which == 0) {
                                Intent intent = new Intent(AdminDashboardActivity.this, EditListingActivity.class);
                                intent.putExtra("documentId", documentId);
                                startActivity(intent);
                            } else if (which == 1) {
                                new AlertDialog.Builder(this)
                                        .setTitle("delete listing")
                                        .setMessage("Are you sure?")
                                        .setPositiveButton("Delete", (d, w) -> db.collection("listings")
                                                .document(documentId)
                                                .delete()
                                                .addOnSuccessListener(unused -> {
                                                    Toast.makeText(this, "Listing deleted",
                                                            Toast.LENGTH_SHORT).show();
                                                    loadListings(listView);
                                                })
                                                .addOnFailureListener(e -> Toast.makeText(this, "Delete failed",
                                                        Toast.LENGTH_SHORT).show()))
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


    private void importEvents() {
        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(getAssets().open("community_events.json")));

            StringBuilder json = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) json.append(line);
            reader.close();

            JSONArray events = new JSONArray(json.toString());
            com.google.firebase.firestore.WriteBatch batch = db.batch();

            for (int i = 0; i < events.length(); i++) {
                JSONObject event = events.getJSONObject(i);
                JSONObject date = event.getJSONObject("datetime");
                JSONObject place = event.getJSONObject("location");
                JSONObject coordinates = place.getJSONObject("coordinates");
                JSONObject partner = event.getJSONObject("partner_organization");

                Map<String, Object> listing = new HashMap<>();
                listing.put("title", event.getString("title"));
                listing.put("type", "Event");
                listing.put("description", event.getString("description"));
                listing.put("location", place.getString("venue_name") + ", " + place.getString("address"));
                listing.put("latitude", coordinates.getDouble("lat"));
                listing.put("longitude", coordinates.getDouble("lng"));
                listing.put("eventDateTime", parseDate(date.getString("start")));
                listing.put("endDateTime", parseDate(date.getString("end")));
                listing.put("category", event.getString("category"));
                listing.put("capacity", event.getInt("capacity"));
                listing.put("isFree", event.getBoolean("is_free"));
                listing.put("accessibility", event.getJSONArray("accessibility").toString());
                listing.put("partnerName", partner.getString("name"));
                listing.put("partnerEmail", partner.getString("contact_email"));
                listing.put("recurrence", date.getString("recurrence"));

                batch.set(db.collection("listings")
                        .document(event.getString("event_id")), listing);
            }

            batch.commit().addOnSuccessListener(unused -> {
                Toast.makeText(this, "10 events imported!", Toast.LENGTH_LONG).show();
                loadListings(findViewById(R.id.adminListingList));
            }).addOnFailureListener(e ->
                    Toast.makeText(this, "Import failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show());

        } catch (Exception e) {
            Toast.makeText(this, "Error reading JSON: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private long parseDate(String date) throws ParseException {
        SimpleDateFormat format = new SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.parse(date).getTime();
    }

}
