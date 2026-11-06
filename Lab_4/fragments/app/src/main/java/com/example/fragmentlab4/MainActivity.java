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

        ArrayList<String> recipeNames = new ArrayList<>();

        //Storing the json object
        ArrayList<JSONObject> recipeData = new ArrayList<>();

        try {

            InputStream inputStream = getResources().openRawResource(R.raw.recipes);

            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));

            StringBuilder jsonText = new StringBuilder();
            String line;

            // read  file line by line
            while ((line = reader.readLine()) != null) {
                jsonText.append(line);
            }


            //  JSON text into an array
            JSONArray recipes = new JSONArray(jsonText.toString());


            // loop  recipes
            for (int i = 0; i < recipes.length(); i++) {

                JSONObject recipe = recipes.getJSONObject(i);
                String name = recipe.getString("name");
                Log.d("Recipe", name);
                recipeNames.add(name);
                recipeData.add(recipe);
            }

        } catch (Exception e) {
            Log.e("Recipe", "Error");
        }

        ListView recipeListView = findViewById(R.id.recipeListView);
        //display each name as a basic text view
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, recipeNames);
        //put them into list view
        recipeListView.setAdapter(adapter);

        recipeListView.setOnItemClickListener((parent, view, position, id) -> {

            // get  selected recipe
            JSONObject selectedRecipe = recipeData.get(position);

            try {
                // grab recipe information
                String name = selectedRecipe.getString("name");

                JSONArray ingredients = selectedRecipe.getJSONArray("ingredients");

                String method = selectedRecipe.getString("method");

                //  information to log
                Log.d("Selected Recipe", name);
                Log.d("Ingredients", ingredients.toString());
                Log.d("Method", method);

            } catch (Exception e) {
                Log.e("Recipe", "Error");
            }

        });


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.recipeListView), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;




        });
    }
}