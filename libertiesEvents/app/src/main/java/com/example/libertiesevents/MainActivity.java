
package com.example.libertiesevents;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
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
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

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

        // Ask for notification permission on Android 13 and newer
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        100
                );
            }
        }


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
        Intent intent = new Intent(MainActivity.this, MapActivity.class);
        startActivity(intent);
        finish();
    }


}