package com.example.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import com.example.app.api.ApiEndpoints;
import com.example.ness.R;

public class CategoryListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CategoryAdapter adapter;
    private List<Category> categoryList;
    private Button btnAddCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_list);

        recyclerView = findViewById(R.id.recyclerViewCategories);
        btnAddCategory = findViewById(R.id.btnAddCategory);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        categoryList = new ArrayList<>();
        adapter = new CategoryAdapter(this, categoryList, new CategoryAdapter.OnCategoryActionListener() {
            @Override
            public void onEdit(Category category) {
                // Handle edit - could open a dialog or activity
                showEditDialog(category);
            }

            @Override
            public void onDelete(Category category) {
                deleteCategory(category);
            }
        });
        recyclerView.setAdapter(adapter);

        btnAddCategory.setOnClickListener(v -> {
            startActivity(new Intent(CategoryListActivity.this, AddCategoryActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCategories();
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
                                categoryList.add(new Category(
                                        obj.getInt("id"),
                                        obj.getString("category_name")));
                            }
                            adapter.notifyDataSetChanged();
                        } else {
                            Toast.makeText(this, "Failed to load categories", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show());

        Volley.newRequestQueue(this).add(request);
    }

    private void deleteCategory(Category category) {
        String url = ApiEndpoints.URL_DELETE_CATEGORY;
        JSONObject params = new JSONObject();
        try {
            params.put("id", category.getId());
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, params,
                response -> {
                    try {
                        if (response.getBoolean("success")) {
                            Toast.makeText(this, "Category deleted", Toast.LENGTH_SHORT).show();
                            loadCategories();
                        } else {
                            Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show());

        Volley.newRequestQueue(this).add(request);
    }

    private void showEditDialog(Category category) {
        // Simple dialog to edit name
        // For brevity, assuming AddCategoryActivity can handle edits or we use a dialog
        // here.
        // Let's use a dialog for quick edit as per requirement "Delete or edit a
        // category"
        // But the requirement says "EditIngredientActivity" exists, doesn't explicitly
        // say "EditCategoryActivity".
        // I'll implement a simple dialog here or reuse AddCategoryActivity with extras.
        // Let's reuse AddCategoryActivity for simplicity if possible, or just a dialog.
        // Given the prompt "AddCategoryActivity" is listed, but "EditCategoryActivity"
        // is NOT.
        // So I will implement edit inside a Dialog or reuse AddCategoryActivity.
        // Let's use a Dialog for now as it's cleaner for just a name change.

        android.widget.EditText input = new android.widget.EditText(this);
        input.setText(category.getCategoryName());

        new AlertDialog.Builder(this)
                .setTitle("Edit Category")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    updateCategory(category.getId(), input.getText().toString());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateCategory(int id, String newName) {
        String url = ApiEndpoints.URL_UPDATE_CATEGORY;
        JSONObject params = new JSONObject();
        try {
            params.put("id", id);
            params.put("category_name", newName);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, params,
                response -> {
                    try {
                        if (response.getBoolean("success")) {
                            Toast.makeText(this, "Category updated", Toast.LENGTH_SHORT).show();
                            loadCategories();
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
