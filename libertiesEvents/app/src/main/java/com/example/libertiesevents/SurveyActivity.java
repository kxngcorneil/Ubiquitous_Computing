
package com.example.libertiesevents;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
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

public class SurveyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable edge-to-edge display and load the survey layout
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_survey);

        // Connect Java variables to the views in the XML layout
        TextView surveyTitle = findViewById(R.id.surveyTitle);
        RatingBar ratingBar = findViewById(R.id.ratingBar);
        EditText feedbackComment = findViewById(R.id.feedbackComment);
        Button submitButton = findViewById(R.id.submitSurveyButton);
        Button backButton = findViewById(R.id.surveyBackButton);

        // Get the listing ID passed from MyActivitiesActivity
        String listingId = getIntent().getStringExtra("listingId");

        // Connect to Firebase Authentication and Firestore
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Check that a listing ID and logged-in user are available
        if (listingId == null || auth.getCurrentUser() == null) {
            Toast.makeText(this,
                    "Unable to open survey",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        // Get the ID of the currently logged-in user
        String userId = auth.getCurrentUser().getUid();

        // Retrieve the specific listing from Firestore using its document ID
        db.collection("listings")
                .document(listingId)
                .get()
                .addOnSuccessListener(document -> {

                    // Display the listing title at the top of the survey
                    if (document.exists()) {
                        surveyTitle.setText(
                                "Feedback: " + document.getString("title")
                        );
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Could not load listing",
                                Toast.LENGTH_SHORT).show()
                );

        // Return to the previous screen when Back is pressed
        backButton.setOnClickListener(v -> finish());

        // Runs when the user presses Submit Feedback
        submitButton.setOnClickListener(v -> {

            // Get the selected star rating and written comment
            float rating = ratingBar.getRating();
            String comment = feedbackComment.getText().toString().trim();

            // Make sure the user has selected a rating
            if (rating == 0) {
                Toast.makeText(this,
                        "Please select a rating",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Make sure the user has entered a comment
            if (comment.isEmpty()) {
                Toast.makeText(this,
                        "Please enter your feedback",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Create a Map containing the feedback information
            Map<String, Object> feedback = new HashMap<>();

            feedback.put("userId", userId);
            feedback.put("listingId", listingId);
            feedback.put("rating", rating);
            feedback.put("comment", comment);

            // Store the submission date using Firebase server time
            feedback.put("submittedAt", FieldValue.serverTimestamp());

            // Disable the button to prevent repeated clicks while saving
            submitButton.setEnabled(false);

            // Save the feedback as a new document in the feedback collection
            db.collection("feedback")
                    .add(feedback)
                    .addOnSuccessListener(result -> {

                        // Tell the user that their feedback was saved
                        Toast.makeText(this,
                                "Feedback submitted",
                                Toast.LENGTH_LONG).show();

                        // Close the survey screen
                        finish();
                    })
                    .addOnFailureListener(e -> {

                        // Re-enable the button if saving failed
                        submitButton.setEnabled(true);

                        Toast.makeText(this,
                                "Could not submit feedback: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });
        });

        // Adjust screen padding so content does not overlap system bars
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });
    }
}
