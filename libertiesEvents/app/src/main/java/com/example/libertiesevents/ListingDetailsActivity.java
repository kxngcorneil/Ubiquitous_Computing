
package com.example.libertiesevents;

// Android imports
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

// AndroidX imports
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// Firebase imports
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

// Java imports
import java.util.HashMap;
import java.util.Map;

public class ListingDetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_listing_details);

        // Connect the buttons and text fields to the layout
        Button backButton = findViewById(R.id.backButton);
        Button registerButton = findViewById(R.id.eventRegisterButton);

        TextView titleText = findViewById(R.id.detailTitle);
        TextView typeText = findViewById(R.id.detailType);
        TextView locationText = findViewById(R.id.detailLocation);
        TextView descriptionText = findViewById(R.id.detailDescription);

        // Get the listing information passed from the previous screen
        Intent intent = getIntent();

        String title = intent.getStringExtra("title");
        String type = intent.getStringExtra("type");
        String location = intent.getStringExtra("location");
        String description = intent.getStringExtra("description");

        String listingId = intent.getStringExtra("listingId");

        // Display the listing information
        titleText.setText(title == null ? "Untitled listing" : title);
        typeText.setText(type == null ? "Listing" : type);
        locationText.setText(location == null ? "Location unavailable" : location);
        descriptionText.setText(description == null ? "No description available" : description);

        // Register for the event or service
        registerButton.setOnClickListener(v -> {

            String userId = FirebaseAuth.getInstance()
                    .getCurrentUser().getUid();

            Map<String, Object> registration = new HashMap<>();

            registration.put("userId", userId);
            registration.put("listingId", listingId);
            registration.put("dateSubscribed", FieldValue.serverTimestamp());

            FirebaseFirestore.getInstance()
                    .collection("subscriptions")
                    .add(registration)

                    .addOnSuccessListener(documentReference -> {

                        Toast.makeText(this,
                                "Registration successful",
                                Toast.LENGTH_SHORT).show();

                        registerButton.setEnabled(false);
                        registerButton.setText("Registered");

                        // Get the event details from Firestore
                        FirebaseFirestore.getInstance()
                                .collection("listings")
                                .document(listingId)
                                .get()
                                .addOnSuccessListener(document -> {

                                    // Only schedule reminders for events
                                    if ("Event".equals(document.getString("type"))) {

                                        Long eventDateTime = document.getLong("eventDateTime");

                                        if (eventDateTime != null) {

                                            // Calculate one hour before the event
                                            long reminderTime =
                                                    eventDateTime - (60 * 1000);

                                            // Only schedule if the reminder is in the future
                                            if (reminderTime > System.currentTimeMillis()) {

                                                Intent reminderIntent = new Intent(
                                                        this,
                                                        EventReminderReceiver.class
                                                );

                                                reminderIntent.putExtra(
                                                        "eventTitle",
                                                        document.getString("title")
                                                );

                                                PendingIntent pendingIntent =
                                                        PendingIntent.getBroadcast(
                                                                this,
                                                                listingId.hashCode(),
                                                                reminderIntent,
                                                                PendingIntent.FLAG_UPDATE_CURRENT |
                                                                        PendingIntent.FLAG_IMMUTABLE
                                                        );

                                                // Get Android's alarm manager
                                                AlarmManager alarmManager =
                                                        (AlarmManager) getSystemService(ALARM_SERVICE);

                                                // Schedule the reminder
                                                if (alarmManager != null) {
                                                    alarmManager.set(
                                                            AlarmManager.RTC_WAKEUP,
                                                            reminderTime,
                                                            pendingIntent
                                                    );
                                                }
                                            }
                                        }
                                    }
                                });
                    })

                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Registration failed",
                                    Toast.LENGTH_SHORT).show()
                    );
        });

        // Back button returns to the previous screen
        backButton.setOnClickListener(v -> finish());

        // Adjust screen padding for system bars
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.adminTitle), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );
    }
}
