package com.example.libertiesevents;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class AdminFeedbackActivity extends AppCompatActivity {
    private FirebaseFirestore db;
    private ArrayList<String> feedbackItems;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_feedback);

        db = FirebaseFirestore.getInstance();
        ListView feedbackList = findViewById(R.id.feedbackList);
        feedbackItems = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, feedbackItems);
        feedbackList.setAdapter(adapter);

        Button backbutton = findViewById(R.id.feedbackBackButton);
        backbutton.setOnClickListener(v -> finish());

        loadFeedback();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }



        private void loadFeedback() {
            db.collection("feedback").get().addOnSuccessListener(result -> {
                feedbackItems.clear();

                for (DocumentSnapshot doc : result) {
                    String comment = doc.getString("comment");
                    Double rating = doc.getDouble("rating");

                    feedbackItems.add("Rating: " + (rating == null ? "N/A" : rating + "/5")
                            + "\n" + comment);
                }

                if (feedbackItems.isEmpty()) feedbackItems.add("No feedback yet.");

                adapter.notifyDataSetChanged();
            }).addOnFailureListener(e ->
                    Toast.makeText(this, "Failed to load feedback", Toast.LENGTH_SHORT).show());
        }

    }