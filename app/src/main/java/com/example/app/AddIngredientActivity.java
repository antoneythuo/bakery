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
import com.example.app.utils.LoadingUtils;
import com.example.ness.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class AddIngredientActivity extends AppCompatActivity {

    private EditText etName, etStock, etCost, etMinStock;
    private Spinner spinnerUnit, spinnerCategory;
    private Button btnSave;
    private List<Category> categoryList;
    private ArrayAdapter<Category> categoryAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_ingredient);

        etName = findViewById(R.id.etIngredientName);
        etStock = findViewById(R.id.etStock);
        etCost = findViewById(R.id.etCost);
        etMinStock = findViewById(R.id.etMinStock);
        spinnerUnit = findViewById(R.id.spinnerUnit);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSave = findViewById(R.id.btnSaveIngredient);

        // Setup Unit Spinner
        ArrayAdapter<CharSequence> unitAdapter = ArrayAdapter.createFromResource(this,
                R.array.units_array, android.R.layout.simple_spinner_item);
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerUnit.setAdapter(unitAdapter);

        // Setup Category Spinner
        categoryList = new ArrayList<>();
        categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryList);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        loadCategories();

        btnSave.setOnClickListener(v -> saveIngredient());
    }

    private void loadCategories() {
        LoadingUtils.showLoading(this, "Loading Categories...");
        String url = ApiEndpoints.URL_GET_CATEGORIES;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        LoadingUtils.hideLoading();
                        if (response.getBoolean("success")) {
                            categoryList.clear();
                            JSONArray data = response.getJSONArray("data");
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                categoryList.add(new Category(
                                        obj.getInt("id"),
                                        obj.getString("category_name")));
                            }
                            categoryAdapter.notifyDataSetChanged();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    LoadingUtils.hideLoading();
                    Toast.makeText(this, "Error loading categories", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(this).add(request);
    }

    private void saveIngredient() {
        String name = etName.getText().toString().trim();
        String stockStr = etStock.getText().toString().trim();
        String costStr = etCost.getText().toString().trim();
        String minStockStr = etMinStock.getText().toString().trim();
        String unit = spinnerUnit.getSelectedItem().toString();
        Category selectedCategory = (Category) spinnerCategory.getSelectedItem();

        if (name.isEmpty() || stockStr.isEmpty() || costStr.isEmpty() || selectedCategory == null) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        LoadingUtils.showLoading(this, "Adding Ingredient...");
        String url = ApiEndpoints.URL_ADD_INGREDIENT;
        JSONObject params = new JSONObject();
        try {
            params.put("name", name);
            params.put("stock", stockStr);
            params.put("unit", unit);
            params.put("cost_per_unit", costStr);
            params.put("min_stock", minStockStr.isEmpty() ? "0" : minStockStr);
            params.put("category_id", selectedCategory.getId());
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, params,
                response -> {
                    try {
                        LoadingUtils.hideLoading();
                        if (response.getBoolean("success")) {
                            Toast.makeText(this, "Ingredient added", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(this, "Failed to add ingredient", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    LoadingUtils.hideLoading();
                    Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(this).add(request);
    }
}
