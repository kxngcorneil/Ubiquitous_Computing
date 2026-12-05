
package com.example.libertiesevents;

// Android imports
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

// AndroidX imports
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

// Google Maps imports
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapFragment;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

// Firebase imports
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class MapActivity extends AppCompatActivity
        implements OnMapReadyCallback {

    private GoogleMap map;

    // Used to get the phone's location
    private LocationManager locationManager;

    // Permission request number
    private static final int LOCATION_PERMISSION_CODE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Connect the buttons
        Button myActivitiesButton = findViewById(R.id.mapMyActivitiesButton);
        Button adminDashboardButton = findViewById(R.id.mapAdminDashboardButton);
        Button logoutButton = findViewById(R.id.mapLogoutButton);
        Button myLocationButton = findViewById(R.id.mapMyLocationButton);

        // Open My Activities
        myActivitiesButton.setOnClickListener(v -> {
            Intent intent = new Intent(MapActivity.this, MyActivitiesActivity.class);
            startActivity(intent);
        });

        // Hide admin button unless the user is an admin
        adminDashboardButton.setVisibility(View.GONE);

        FirebaseAuth auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() != null) {
            String userId = auth.getCurrentUser().getUid();

            FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(userId)
                    .get()
                    .addOnSuccessListener(document -> {

                        String role = document.getString("role");

                        if ("admin".equals(role)) {
                            adminDashboardButton.setVisibility(View.VISIBLE);

                            adminDashboardButton.setOnClickListener(v -> {
                                Intent intent = new Intent(
                                        MapActivity.this,
                                        AdminDashboardActivity.class
                                );
                                startActivity(intent);
                            });
                        }
                    });
        }

        // Log out
        logoutButton.setOnClickListener(v -> {
            auth.signOut();

            Intent intent = new Intent(MapActivity.this, MainActivity.class);

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });

        // Find the user's location when the button is pressed
        myLocationButton.setOnClickListener(v -> findMyLocation());

        // Open Google Maps
        MapFragment mapFragment = (MapFragment)
                getFragmentManager().findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    // Find the user's current location
    private void findMyLocation() {

        // Check whether location permission has been granted
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED) {

            // Ask the user for permission
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE
            );

            return;
        }

        // Get the location manager
        locationManager = (LocationManager)
                getSystemService(LOCATION_SERVICE);

        try {

            // Try to get the last known location
            Location location = null;

            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                location = locationManager.getLastKnownLocation(
                        LocationManager.GPS_PROVIDER
                );
            }

            if (location == null &&
                    locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {

                location = locationManager.getLastKnownLocation(
                        LocationManager.NETWORK_PROVIDER
                );
            }

            // Move the map if a location was found
            if (location != null) {

                LatLng userLocation = new LatLng(
                        location.getLatitude(),
                        location.getLongitude()
                );

                map.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(userLocation, 16)
                );

            } else {
                Toast.makeText(this,
                        "Location not available yet. Try again shortly.",
                        Toast.LENGTH_LONG).show();
            }

        } catch (SecurityException e) {
            Toast.makeText(this,
                    "Location permission is required",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // Handle the location permission response
    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_CODE) {

            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                findMyLocation();

            } else {
                Toast.makeText(this,
                        "Location permission denied",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Called when Google Maps is ready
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

            // Retrieve the selected listing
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
    }
}
