package com.example.app;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.app.api.ApiEndpoints;
import com.example.ness.R;
import com.google.android.material.textfield.TextInputEditText;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class AddRecipeActivity extends AppCompatActivity {

    private TextInputEditText etRecipeName, etPacketsPerMixer, etCakesPerPacket, etSellingPrice;
    private Spinner spinnerIngredients, spinnerUnits;
    private EditText etIngredientQuantity, etIngredientCost;
    private Button btnAddIngredient, btnAddCost, btnSaveRecipe;
    private RecyclerView rvIngredients, rvExtraCosts;
    private TextInputEditText etCostName, etCostAmount;

    private List<RecipeIngredient> ingredientList;
    private List<RecipeExtraCost> extraCostList;
    private AddIngredientAdapter ingredientAdapter;
    private AddExtraCostAdapter extraCostAdapter;
    private List<JSONObject> availableIngredients; // To store ingredient ID and Name

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe);

        // Initialize Views
        etRecipeName = findViewById(R.id.etRecipeName);
        etPacketsPerMixer = findViewById(R.id.etPacketsPerMixer);
        etCakesPerPacket = findViewById(R.id.etCakesPerPacket);
        etSellingPrice = findViewById(R.id.etSellingPrice);

        spinnerIngredients = findViewById(R.id.spinnerIngredients);
        spinnerUnits = findViewById(R.id.spinnerUnits);
        etIngredientQuantity = findViewById(R.id.etIngredientQuantity);
        etIngredientCost = findViewById(R.id.etIngredientCost);
        etIngredientCost.setFocusable(false);
        etIngredientCost.setClickable(false);
        btnAddIngredient = findViewById(R.id.btnAddIngredient);
        rvIngredients = findViewById(R.id.rvIngredients);

        etCostName = findViewById(R.id.etCostName);
        etCostAmount = findViewById(R.id.etCostAmount);
        btnAddCost = findViewById(R.id.btnAddCost);
        rvExtraCosts = findViewById(R.id.rvExtraCosts);

        btnSaveRecipe = findViewById(R.id.btnSaveRecipe);

        // Initialize Lists & Adapters
        ingredientList = new ArrayList<>();
        extraCostList = new ArrayList<>();
        availableIngredients = new ArrayList<>();

        ingredientAdapter = new AddIngredientAdapter(ingredientList);
        rvIngredients.setLayoutManager(new LinearLayoutManager(this));
        rvIngredients.setAdapter(ingredientAdapter);

        extraCostAdapter = new AddExtraCostAdapter(extraCostList);
        rvExtraCosts.setLayoutManager(new LinearLayoutManager(this));
        rvExtraCosts.setAdapter(extraCostAdapter);

        // Setup Unit Spinner
        ArrayAdapter<CharSequence> unitAdapter = ArrayAdapter.createFromResource(this,
                R.array.units_array, android.R.layout.simple_spinner_item);
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerUnits.setAdapter(unitAdapter);

        // Fetch Ingredients for Spinner
        fetchIngredients();

        // Listeners
        btnAddIngredient.setOnClickListener(v -> addIngredient());
        btnAddCost.setOnClickListener(v -> addExtraCost());
        btnSaveRecipe.setOnClickListener(v -> saveRecipe());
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

                            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                                    android.R.layout.simple_spinner_item, ingredientNames);
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spinnerIngredients.setAdapter(adapter);

                            spinnerIngredients
                                    .setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                                        @Override
                                        public void onItemSelected(android.widget.AdapterView<?> parent, View view,
                                                int position, long id) {
                                            try {
                                                JSONObject selectedIng = availableIngredients.get(position);
                                                double cost = selectedIng.getDouble("cost_per_unit");
                                                etIngredientCost.setText(String.valueOf(cost));
                                            } catch (JSONException e) {
                                                e.printStackTrace();
                                            }
                                        }

                                        @Override
                                        public void onNothingSelected(android.widget.AdapterView<?> parent) {
                                        }
                                    });
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error loading ingredients", Toast.LENGTH_SHORT).show());
        Volley.newRequestQueue(this).add(request);
    }

    private void addIngredient() {
        int selectedPosition = spinnerIngredients.getSelectedItemPosition();
        if (selectedPosition < 0 || availableIngredients.isEmpty())
            return;

        String quantityStr = etIngredientQuantity.getText().toString();
        String costStr = etIngredientCost.getText().toString();

        if (TextUtils.isEmpty(quantityStr) || TextUtils.isEmpty(costStr)) {
            Toast.makeText(this, "Please enter quantity and cost", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            JSONObject selectedIng = availableIngredients.get(selectedPosition);
            int id = selectedIng.getInt("id");
            String name = selectedIng.getString("name");
            double quantity = Double.parseDouble(quantityStr);
            double cost = Double.parseDouble(costStr);
            String unit = spinnerUnits.getSelectedItem().toString();

            RecipeIngredient ingredient = new RecipeIngredient(id, name, quantity, unit, cost);
            ingredientList.add(ingredient);
            ingredientAdapter.notifyDataSetChanged();

            etIngredientQuantity.setText("");
            etIngredientCost.setText("");
        } catch (Exception e) {
            Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT).show();
        }
    }

    private void addExtraCost() {
        String name = etCostName.getText().toString();
        String amountStr = etCostAmount.getText().toString();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(amountStr)) {
            Toast.makeText(this, "Please enter cost name and amount", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            RecipeExtraCost cost = new RecipeExtraCost(name, amount);
            extraCostList.add(cost);
            extraCostAdapter.notifyDataSetChanged();

            etCostName.setText("");
            etCostAmount.setText("");
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveRecipe() {
        String name = etRecipeName.getText().toString();
        String packetsStr = etPacketsPerMixer.getText().toString();
        String cakesStr = etCakesPerPacket.getText().toString();
        String priceStr = etSellingPrice.getText().toString();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(packetsStr) ||
                TextUtils.isEmpty(cakesStr) || TextUtils.isEmpty(priceStr)) {
            Toast.makeText(this, "Please fill all main details", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("name", name);
            jsonBody.put("packets_per_mixer", Double.parseDouble(packetsStr));
            jsonBody.put("cakes_per_packet", Double.parseDouble(cakesStr));
            jsonBody.put("selling_price", Double.parseDouble(priceStr));

            JSONArray ingredientsArray = new JSONArray();
            for (RecipeIngredient ing : ingredientList) {
                JSONObject ingObj = new JSONObject();
                ingObj.put("ingredient_id", ing.getIngredientId());
                ingObj.put("quantity", ing.getQuantity());
                ingObj.put("unit", ing.getUnit());
                ingObj.put("cost_per_unit", ing.getCostPerUnit());
                ingredientsArray.put(ingObj);
            }
            jsonBody.put("ingredients", ingredientsArray);

            JSONArray costsArray = new JSONArray();
            for (RecipeExtraCost cost : extraCostList) {
                JSONObject costObj = new JSONObject();
                costObj.put("cost_name", cost.getCostName());
                costObj.put("cost_amount", cost.getCostAmount());
                costsArray.put(costObj);
            }
            jsonBody.put("extra_costs", costsArray);

            String url = ApiEndpoints.URL_CREATE_RECIPE;
            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                    response -> {
                        try {
                            if (response.getBoolean("success")) {
                                Toast.makeText(this, "Recipe Saved!", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(this, "Error: " + response.getString("message"), Toast.LENGTH_LONG)
                                        .show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    },
                    error -> Toast.makeText(this, "Network Error", Toast.LENGTH_SHORT).show());

            Volley.newRequestQueue(this).add(request);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error preparing data", Toast.LENGTH_SHORT).show();
        }
    }
}
