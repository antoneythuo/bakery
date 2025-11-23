package com.example.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.app.api.ApiEndpoints;
import com.example.app.utils.LoadingUtils;
import com.example.ness.R;

import org.json.JSONException;
import org.json.JSONObject;

public class AddCategoryActivity extends AppCompatActivity {

    private EditText etCategoryName;
    private Button btnSaveCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_category);

        etCategoryName = findViewById(R.id.etCategoryName);
        btnSaveCategory = findViewById(R.id.btnSaveCategory);

        btnSaveCategory.setOnClickListener(v -> saveCategory());
    }

    private void saveCategory() {
        String name = etCategoryName.getText().toString().trim();
        if (name.isEmpty()) {
            etCategoryName.setError("Name is required");
            return;
        }

        LoadingUtils.showLoading(this, "Adding Category...");
        String url = ApiEndpoints.URL_ADD_CATEGORY;
        JSONObject params = new JSONObject();
        try {
            params.put("category_name", name);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, params,
                response -> {
                    try {
                        LoadingUtils.hideLoading();
                        if (response.getBoolean("success")) {
                            Toast.makeText(this, "Category added", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(this, "Failed to add category", Toast.LENGTH_SHORT).show();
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
