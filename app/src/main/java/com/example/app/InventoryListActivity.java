package com.example.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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

public class InventoryListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private IngredientAdapter adapter;
    private List<Ingredient> ingredientList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory_list);

        recyclerView = findViewById(R.id.recyclerViewInventory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        ingredientList = new ArrayList<>();
        adapter = new IngredientAdapter(this, ingredientList, ingredient -> {
            Intent intent = new Intent(InventoryListActivity.this, EditIngredientActivity.class);
            intent.putExtra("ingredient", ingredient);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadIngredients();
    }

    private void loadIngredients() {
        LoadingUtils.showLoading(this, "Loading Inventory...");
        String url = ApiEndpoints.URL_GET_INGREDIENTS;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        LoadingUtils.hideLoading();
                        if (response.getBoolean("success")) {
                            ingredientList.clear();
                            JSONArray data = response.getJSONArray("data");
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                ingredientList.add(new Ingredient(
                                        obj.getInt("id"),
                                        obj.getString("name"),
                                        obj.getDouble("stock"),
                                        obj.getString("unit"),
                                        obj.getDouble("cost_per_unit"),
                                        obj.getDouble("min_stock"),
                                        obj.getInt("category_id"),
                                        obj.optString("category_name", "Unknown")));
                            }
                            adapter.notifyDataSetChanged();
                        } else {
                            Toast.makeText(this, "Failed to load ingredients", Toast.LENGTH_SHORT).show();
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
