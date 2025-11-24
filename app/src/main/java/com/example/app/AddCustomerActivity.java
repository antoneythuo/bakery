package com.example.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.app.api.ApiEndpoints;
import com.example.app.utils.LoadingUtils;
import com.example.ness.R;
import com.google.android.material.textfield.TextInputEditText;
import org.json.JSONException;
import org.json.JSONObject;

public class AddCustomerActivity extends AppCompatActivity {

    private TextInputEditText etCustomerName, etSellingPrice;
    private Button btnSaveCustomer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_customer);

        etCustomerName = findViewById(R.id.etCustomerName);
        etSellingPrice = findViewById(R.id.etSellingPrice);
        btnSaveCustomer = findViewById(R.id.btnSaveCustomer);

        btnSaveCustomer.setOnClickListener(v -> saveCustomer());
    }

    private void saveCustomer() {
        String name = etCustomerName.getText().toString().trim();
        String priceStr = etSellingPrice.getText().toString().trim();

        if (name.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid price", Toast.LENGTH_SHORT).show();
            return;
        }

        LoadingUtils.showLoading(this, "Saving Customer...");
        JSONObject postData = new JSONObject();
        try {
            postData.put("customer_name", name);
            postData.put("selling_price", price);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.POST, ApiEndpoints.URL_ADD_CUSTOMER, postData,
                response -> {
                    LoadingUtils.hideLoading();
                    try {
                        if (response.getBoolean("success")) {
                            Toast.makeText(this, "Customer added successfully", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(this, "Failed to add customer: " + response.getString("message"),
                                    Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "JSON Error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    LoadingUtils.hideLoading();
                    Toast.makeText(this, "Network Error", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(this).add(jsonObjectRequest);
    }
}
