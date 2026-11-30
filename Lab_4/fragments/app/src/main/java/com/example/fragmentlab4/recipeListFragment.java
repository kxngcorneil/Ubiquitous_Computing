package com.example.fragmentlab4;

import static android.text.TextUtils.replace;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import android.util.Log;
import android.content.Intent;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link recipeListFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class recipeListFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public recipeListFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment recipeListFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static recipeListFragment newInstance(String param1, String param2) {
        recipeListFragment fragment = new recipeListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_recipe_list, container, false);
    }



    @Override
    public void onViewCreated(View view, Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);

        ArrayList<String> recipeNames =  new ArrayList<>();
        ArrayList<JSONObject> recipeData = new ArrayList<>();

        try{
            InputStream inputStream = getResources().openRawResource(R.raw.recipes);
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));

            StringBuilder jsonText = new StringBuilder();
            String line;

            while ((line = reader.readLine()) !=null){
                jsonText.append(line);
            }

            JSONArray recipes = new JSONArray(jsonText.toString());

            for(int i = 0; i < recipes.length(); i++){
                JSONObject recipe = recipes.getJSONObject(i);

                String name = recipe.getString("name");

                Log.d("Recipe", name);
                recipeNames.add(name);
                recipeData.add(recipe);


            }

        }

        catch(Exception e){
            Log.d("Recipe", "error");
        }


        ListView recipeListView = view.findViewById(R.id.recipeListView);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, recipeNames);

        recipeListView.setAdapter(adapter);

        recipeListView.setOnItemClickListener((parent, itemView, position,id) -> {
            JSONObject selectedRecipe = recipeData.get(position);

            String name = selectedRecipe.optString("name");
            String ingredients = selectedRecipe.optJSONArray("ingredients").toString();
            String method = selectedRecipe.optString("method");



            recipeDetailsFragment detailsFragment =  recipeDetailsFragment.newInstance(name, ingredients, method);

            if(requireActivity().findViewById(R.id.detailsContainer) !=null){
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.detailsContainer, detailsFragment)
                        .commit();
            } else{
                Intent intent = new Intent(requireContext(), recipeDetails.class);

                intent.putExtra("name", name);
                intent.putExtra("ingredients", ingredients);
                intent.putExtra("method", method);

                startActivity(intent);
            }


        });
    }
}