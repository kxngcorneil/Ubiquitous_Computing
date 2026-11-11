package com.example.fragmentlab4;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;
import android.content.res.Configuration;

import android.widget.Button;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link recipeDetailsFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class recipeDetailsFragment  extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "name";
    private static final String ARG_PARAM2 = "ingredients";
    private static final String ARG_PARAM3 = "method";


    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private String mParam3;

    public recipeDetailsFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @param param3 Parameter 2.
     * @return A new instance of fragment recipeDetailsFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static recipeDetailsFragment newInstance(String param1, String param2, String param3) {
        recipeDetailsFragment fragment = new recipeDetailsFragment();
        Bundle args = new Bundle();

        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        args.putString(ARG_PARAM3, param3);

        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
            mParam3 = getArguments().getString(ARG_PARAM3);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_recipe_details, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView recipeName = view.findViewById(R.id.recipeNameText);
        TextView ingredients = view.findViewById(R.id.ingredientsText);
        TextView method = view.findViewById(R.id.methodText);

        recipeName.setText(mParam1);
        ingredients.setText(mParam2);
        method.setText(mParam3);

        Button backButton = view.findViewById(R.id.backButton);

        backButton.setOnClickListener(v -> {

            if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT) {

                // if portriat close the details Activity
                requireActivity().finish();

            } else if(getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {


                getParentFragmentManager()
                        .beginTransaction()
                        .remove(this)
                        .commit();

            }
        });
    }
}

