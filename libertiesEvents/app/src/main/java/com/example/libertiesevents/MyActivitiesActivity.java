package com.example.libertiesevents;

import android.content.Intent;
import android.os.Bundle;
import android.view.SurfaceView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class MyActivitiesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_activities_actiity);

        ListView myActivitiesList = findViewById(R.id.myActivitiesList);
        Button backButton = findViewById(R.id.myActivitiesBackButton);

        backButton.setOnClickListener(v -> finish());

        String userId = FirebaseAuth.getInstance()
                        .getCurrentUser().getUid();

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        ArrayList<String> activityNames = new ArrayList<>();
        ArrayList<String> activityIds = new ArrayList<>();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, activityNames);

        myActivitiesList.setAdapter(adapter);
        myActivitiesList.setOnItemClickListener((parent, view, posisiton, id) ->{

            Intent intent = new Intent(MyActivitiesActivity.this, SurveyActivity.class);
            intent.putExtra("listingId", activityIds.get(posisiton));
            startActivity(intent);
        });

        db.collection("subscriptions")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(result -> {

                    activityNames.clear();
                    activityIds.clear();

                    if (result.isEmpty()) {
                        activityNames.add("Nothing registered for");
                        adapter.notifyDataSetChanged();
                        return;
                    }

                    for (DocumentSnapshot subscription : result) {

                        String listingId = subscription.getString("listingId");

                        db.collection("listings")
                                .document(listingId)
                                .get()
                                .addOnSuccessListener(listing -> {

                                    if (listing.exists()) {
                                        String title = listing.getString("title");
                                        String type = listing.getString("type");
                                        String location = listing.getString("location");

                                        activityNames.add(
                                                title + " (" + type + ") - " + location
                                        );
                                        activityIds.add(listing.getId());

                                        adapter.notifyDataSetChanged();
                                    }
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(this,
                                                "Could not load listing: " + e.getMessage(),
                                                Toast.LENGTH_LONG).show()
                                );
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Could not load activities: " + e.getMessage(),
                                Toast.LENGTH_LONG).show()
                );







        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}