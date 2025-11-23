package com.example.app;

import android.app.Dialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.app.api.ApiEndpoints;
import com.example.ness.R;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class AddIngredientDialogFragment extends DialogFragment {

    private Spinner spinnerIngredients, spinnerUnits;
    private EditText etQuantity, etCostPerUnit;
    private Button btnAdd, btnCancel;
    private List<JSONObject> availableIngredients;
    private OnIngredientAddedListener listener;

    public interface OnIngredientAddedListener {
        void onIngredientAdded(RecipeIngredient ingredient);
    }

    public void setListener(OnIngredientAddedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_ingredient, null);

        spinnerIngredients = view.findViewById(R.id.spinnerIngredients);
        spinnerUnits = view.findViewById(R.id.spinnerUnits);
        etQuantity = view.findViewById(R.id.etQuantity);
        etCostPerUnit = view.findViewById(R.id.etCostPerUnit);
        btnAdd = view.findViewById(R.id.btnAdd);
        btnCancel = view.findViewById(R.id.btnCancel);

        availableIngredients = new ArrayList<>();

        // Setup Unit Spinner
        ArrayAdapter<CharSequence> unitAdapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.units_array, android.R.layout.simple_spinner_item);
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerUnits.setAdapter(unitAdapter);

        fetchIngredients();

        btnAdd.setOnClickListener(v -> addIngredient());
        btnCancel.setOnClickListener(v -> dismiss());

        builder.setView(view);
        return builder.create();
    }

    private void fetchIngredients() {
        String url = ApiEndpoints.URL_GET_INGREDIENTS;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getBoolean("success")) {
                            JSONArray data = response.getJSONArray("data");
                            List<String> ingredientNames = new ArrayList<>();
                            availableIngredients.clear();

                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                availableIngredients.add(obj);
                                ingredientNames.add(obj.getString("name"));
                            }

                            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                                    android.R.layout.simple_spinner_item, ingredientNames);
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spinnerIngredients.setAdapter(adapter);

                            spinnerIngredients.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                @Override
                                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                                    try {
                                        JSONObject selectedIng = availableIngredients.get(position);
                                        double cost = selectedIng.getDouble("cost_per_unit");
                                        etCostPerUnit.setText(String.valueOf(cost));
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                }

                                @Override
                                public void onNothingSelected(AdapterView<?> parent) {
                                }
                            });
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(getContext(), "Error loading ingredients", Toast.LENGTH_SHORT).show());
        Volley.newRequestQueue(requireContext()).add(request);
    }

    private void addIngredient() {
        int selectedPosition = spinnerIngredients.getSelectedItemPosition();
        if (selectedPosition < 0 || availableIngredients.isEmpty())
            return;

        String quantityStr = etQuantity.getText().toString();
        String costStr = etCostPerUnit.getText().toString();

        if (TextUtils.isEmpty(quantityStr) || TextUtils.isEmpty(costStr)) {
            Toast.makeText(getContext(), "Please enter quantity", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            JSONObject selectedIng = availableIngredients.get(selectedPosition);
            int ingredientId = selectedIng.getInt("id");
            String name = selectedIng.getString("name");
            double quantity = Double.parseDouble(quantityStr);
            double cost = Double.parseDouble(costStr);
            String unit = spinnerUnits.getSelectedItem().toString();

            RecipeIngredient ingredient = new RecipeIngredient(ingredientId, name, quantity, unit, cost);
            if (listener != null) {
                listener.onIngredientAdded(ingredient);
            }
            dismiss();
        } catch (Exception e) {
            Toast.makeText(getContext(), "Invalid input", Toast.LENGTH_SHORT).show();
        }
    }
}
