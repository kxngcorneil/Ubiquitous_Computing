package com.example.fragmentlab4;

import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

//Allows us to read contents
import java.io.InputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;

import android.widget.ArrayAdapter;
import android.widget.ListView;





public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);


        //only create fragment if activity being created for the first time
        if (savedInstanceState == null) {


            getSupportFragmentManager()
                    .beginTransaction()
                    //display recipeListFragment inside fragmentcontainer
                    .replace(R.id.fragmentContainer, new recipeListFragment())
                    .commit();

        }

    }
}