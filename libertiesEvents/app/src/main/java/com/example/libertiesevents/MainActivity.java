
package com.example.libertiesevents;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import android.widget.ArrayAdapter;
import android.widget.ListView;
import java.util.ArrayList;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;

import java.util.HashMap;
import android.content.Intent;
import java.util.Map;

public class MainActivity extends AppCompatActivity {


    private FirebaseAuth auth;
    private FirebaseFirestore db;


    private EditText nameInput;
    private EditText emailInput;
    private EditText passwordInput;

    private Button loginButton;
    private Button registerButton;
    private Button switchModeButton;


    private boolean registerMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();


        if (auth.getCurrentUser() != null) {
            showHome();
        } else {
            showLogin();
        }
    }


    private void showLogin() {
        setContentView(R.layout.activity_main);


        nameInput = findViewById(R.id.nameInput);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);

        loginButton = findViewById(R.id.loginButton);
        registerButton = findViewById(R.id.registerButton);
        switchModeButton = findViewById(R.id.switchModeButton);


        registerMode = false;
        updateLoginScreen();


        loginButton.setOnClickListener(v -> loginUser());


        registerButton.setOnClickListener(v -> registerUser());


        switchModeButton.setOnClickListener(v -> {
            registerMode = !registerMode;
            updateLoginScreen();
        });
    }


    private void updateLoginScreen() {

        if (registerMode) {
            nameInput.setVisibility(View.VISIBLE);
            loginButton.setVisibility(View.GONE);
            registerButton.setVisibility(View.VISIBLE);

            switchModeButton.setText(
                    "Already have an account? Sign in");

        } else {
            nameInput.setVisibility(View.GONE);
            loginButton.setVisibility(View.VISIBLE);
            registerButton.setVisibility(View.GONE);

            switchModeButton.setText(
                    "New here? Create an account");
        }
    }


    private void loginUser() {

        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this,
                    "Enter your email and password",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    Toast.makeText(this,
                            "Login successful",
                            Toast.LENGTH_SHORT).show();

                    showHome();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this,
                            e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }


    private void registerUser() {

        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this,
                    "Please fill in all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 1) {
            Toast.makeText(this,
                    "Password must be at least 1 characters",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {

                    String userId = auth.getCurrentUser().getUid();

                    Map<String, Object> userData = new HashMap<>();

                    userData.put("name", name);
                    userData.put("email", email);
                    userData.put("role", "user");
                    userData.put("createdAt",
                            FieldValue.serverTimestamp());

                    // save user
                    db.collection("users")
                            .document(userId)
                            .set(userData)
                            .addOnSuccessListener(unused -> {

                                Toast.makeText(this,
                                        "Account created!",
                                        Toast.LENGTH_SHORT).show();

                                showHome();
                            })
                            .addOnFailureListener(e -> {

                                Toast.makeText(this,
                                        "Profile could not be saved: "
                                                + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }


    private void showHome() {


        setContentView(R.layout.activity_home);


        TextView welcomeText = findViewById(R.id.welcomeText);
        TextView statusText = findViewById(R.id.statusText);
        Button logoutButton = findViewById(R.id.logoutButton);
        ListView listingsList = findViewById(R.id.listingsList);


        if (auth.getCurrentUser() != null) {
            welcomeText.setText(
                    "Signed in as " + auth.getCurrentUser().getEmail()
            );
        }

        ArrayList<String> listingNames = new ArrayList<>();
        ArrayList<com.google.firebase.firestore.DocumentSnapshot>
                listingDocuments = new ArrayList<>();


        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                listingNames
        );

        listingsList.setAdapter(adapter);

        // get firestore listings
        db.collection("listings")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    listingNames.clear();
                    listingDocuments.clear();

                    // loop through  listing in Firestore
                    for (com.google.firebase.firestore.DocumentSnapshot document
                            : querySnapshot.getDocuments()) {

                        String title = document.getString("title");
                        String type = document.getString("type");
                        String location = document.getString("location");


                        if (title == null) {
                            title = "Untitled listing";
                        }

                        if (type == null) {
                            type = "Listing";
                        }

                        if (location == null) {
                            location = "Location not provided";
                        }

                        //  listing to the data list
                        listingNames.add(
                                title + "\n" + type + " | " + location
                        );
                        listingDocuments.add(document);
                    }


                    adapter.notifyDataSetChanged();


                    if (listingNames.isEmpty()) {
                        statusText.setText(
                                "No events or services available yet."
                        );
                        statusText.setVisibility(View.VISIBLE);
                    } else {
                        statusText.setVisibility(View.GONE);
                    }
                })
                .addOnFailureListener(e -> {


                    statusText.setText(
                            "Could not load listings: " + e.getMessage()
                    );

                    statusText.setVisibility(View.VISIBLE);
                });

        listingsList.setOnItemClickListener((parent, view, position, id) -> {
            com.google.firebase.firestore.DocumentSnapshot selectedDocument = listingDocuments.get(position);

            Intent intent = new Intent(MainActivity.this, ListingDetailsActivity.class);

            intent.putExtra("title", selectedDocument.getString("title"));
            intent.putExtra("type", selectedDocument.getString("type"));
            intent.putExtra("location", selectedDocument.getString("location"));
            intent.putExtra("description", selectedDocument.getString("decription"));

            startActivity(intent);
        });



        logoutButton.setOnClickListener(v -> {
            auth.signOut();
            showLogin();
        });
    }
}