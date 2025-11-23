package com.example.app;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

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

public class EditIngredientActivity extends AppCompatActivity {

    private EditText etName, etAddStock, etCost;
    private Spinner spinnerUnit, spinnerCategory;
    private Button btnUpdate;
    private Ingredient ingredient;
    private List<Category> categoryList;
    private ArrayAdapter<Category> categoryAdapter;
    private ArrayAdapter<CharSequence> unitAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_ingredient);

        ingredient = (Ingredient) getIntent().getSerializableExtra("ingredient");

        etName = findViewById(R.id.etEditName);
        etAddStock = findViewById(R.id.etAddStock);
        etCost = findViewById(R.id.etEditCost);
        spinnerUnit = findViewById(R.id.spinnerEditUnit);
        spinnerCategory = findViewById(R.id.spinnerEditCategory);
        btnUpdate = findViewById(R.id.btnUpdateIngredient);

        // Setup Unit Spinner
        unitAdapter = ArrayAdapter.createFromResource(this,
                R.array.units_array, android.R.layout.simple_spinner_item);
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerUnit.setAdapter(unitAdapter);

        // Setup Category Spinner
        categoryList = new ArrayList<>();
        categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryList);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        loadCategories();

        if (ingredient != null) {
            populateFields();
        }

        btnUpdate.setOnClickListener(v -> updateIngredient());
    }

    private void populateFields() {
        etName.setText(ingredient.getName());
        etCost.setText(String.valueOf(ingredient.getCostPerUnit()));

        // Set Unit Spinner
        int unitPosition = unitAdapter.getPosition(ingredient.getUnit());
        spinnerUnit.setSelection(unitPosition);
    }

    private void loadCategories() {
        String url = ApiEndpoints.URL_GET_CATEGORIES;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getBoolean("success")) {
                            categoryList.clear();
                            JSONArray data = response.getJSONArray("data");
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                Category cat = new Category(
                                        obj.getInt("id"),
                                        obj.getString("category_name"));
                                categoryList.add(cat);
                                if (ingredient != null && cat.getId() == ingredient.getCategoryId()) {
                                    spinnerCategory.setSelection(categoryList.indexOf(cat));
                                }
                            }
                            categoryAdapter.notifyDataSetChanged();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error loading categories", Toast.LENGTH_SHORT).show());

        Volley.newRequestQueue(this).add(request);
    }

    private void updateIngredient() {
        String name = etName.getText().toString().trim();
        String addStockStr = etAddStock.getText().toString().trim();
        String costStr = etCost.getText().toString().trim();
        String unit = spinnerUnit.getSelectedItem().toString();
        Category selectedCategory = (Category) spinnerCategory.getSelectedItem();

        if (costStr.isEmpty() || selectedCategory == null) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = ApiEndpoints.URL_UPDATE_INGREDIENT;
        JSONObject params = new JSONObject();
        try {
            params.put("id", ingredient.getId());
            if (!name.isEmpty())
                params.put("name", name);
            if (!addStockStr.isEmpty())
                params.put("add_stock", addStockStr);
            params.put("cost_per_unit", costStr);
            params.put("unit", unit);
            params.put("category_id", selectedCategory.getId());
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, params,
                response -> {
                    try {
                        if (response.getBoolean("success")) {
                            Toast.makeText(this, "Ingredient updated", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(this, "Failed to update", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show());

        Volley.newRequestQueue(this).add(request);
    }
}
