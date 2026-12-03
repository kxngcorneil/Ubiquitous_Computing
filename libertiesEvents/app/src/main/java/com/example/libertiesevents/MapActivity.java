package com.example.libertiesevents;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapFragment;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class MapActivity extends AppCompatActivity
        implements OnMapReadyCallback {

    private GoogleMap map;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setContentView(R.layout.activity_map);
        super.onCreate(savedInstanceState);


        Button myActivitiesButton = findViewById(R.id.mapMyActivitiesButton);
        Button adminDashboardButton = findViewById(R.id.mapAdminDashboardButton);
        Button logoutButton = findViewById(R.id.mapLogoutButton);

        myActivitiesButton.setOnClickListener(v ->{
            Intent intent = new Intent(MapActivity.this, MyActivitiesActivity.class);
            startActivity(intent);
        });

        adminDashboardButton.setVisibility(View.GONE);

        FirebaseAuth auth = FirebaseAuth.getInstance();
        if(auth.getCurrentUser() != null){
            String userId = auth.getCurrentUser().getUid();
            FirebaseFirestore.getInstance() .collection("users") .document(userId) .get() .addOnSuccessListener(document ->{
                String role = document.getString("role");

                if("admin".equals(role)){
                    adminDashboardButton.setVisibility(View.VISIBLE);

                    adminDashboardButton.setOnClickListener(v -> {
                        Intent intent = new Intent(MapActivity.this, AdminDashboardActivity.class);
                        startActivity(intent);
                    });


                }
            });
        }
        logoutButton.setOnClickListener(v ->{
            auth.signOut();
            Intent intent = new Intent(MapActivity.this, MainActivity.class);

            intent.setFlags(   Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);
            finish();
        });



        MapFragment mapFragment = (MapFragment)
                getFragmentManager().findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }



    }
    @Override
    public void onMapReady(GoogleMap googleMap) {
        map = googleMap;

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Load all listings from Firestore
        db.collection("listings")
                .get()
                .addOnSuccessListener(result -> {

                    for (DocumentSnapshot document : result) {

                        Double latitude = document.getDouble("latitude");
                        Double longitude = document.getDouble("longitude");

                        if (latitude != null && longitude != null) {

                            String title = document.getString("title");
                            String type = document.getString("type");

                            // Create the marker
                            Marker marker = map.addMarker(
                                    new MarkerOptions()
                                            .position(new LatLng(latitude, longitude))
                                            .title(title)
                                            .snippet(type)
                            );

                            // Remember which listing belongs to this marker
                            if (marker != null) {
                                marker.setTag(document.getId());
                            }
                        }
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Could not load listings",
                                Toast.LENGTH_SHORT).show()
                );

        // Handle marker clicks
        map.setOnMarkerClickListener(marker -> {

            String listingId = (String) marker.getTag();

            if (listingId == null) {
                return true;
            }

            // Retrieve the specific listing
            db.collection("listings")
                    .document(listingId)
                    .get()
                    .addOnSuccessListener(document -> {

                        if (document.exists()) {

                            Intent intent = new Intent(
                                    MapActivity.this,
                                    ListingDetailsActivity.class
                            );

                            intent.putExtra("listingId", document.getId());
                            intent.putExtra("title", document.getString("title"));
                            intent.putExtra("type", document.getString("type"));
                            intent.putExtra("location", document.getString("location"));
                            intent.putExtra("description", document.getString("description"));

                            startActivity(intent);
                        }
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Could not open listing",
                                    Toast.LENGTH_SHORT).show()
                    );

            return true;
        });
    }}