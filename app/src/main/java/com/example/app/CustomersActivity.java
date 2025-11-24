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
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class CustomersActivity extends AppCompatActivity {

    private RecyclerView rvCustomers;
    private CustomerAdapter adapter;
    private List<Customer> customerList;
    private FloatingActionButton fabAddCustomer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customers);

        rvCustomers = findViewById(R.id.rvCustomers);
        fabAddCustomer = findViewById(R.id.fabAddCustomer);

        customerList = new ArrayList<>();
        adapter = new CustomerAdapter(customerList);
        rvCustomers.setLayoutManager(new LinearLayoutManager(this));
        rvCustomers.setAdapter(adapter);

        adapter.setOnItemClickListener(customer -> {
            Intent intent = new Intent(CustomersActivity.this, CustomerDetailActivity.class);
            intent.putExtra(CustomerDetailActivity.EXTRA_CUSTOMER_ID, customer.getId());
            intent.putExtra(CustomerDetailActivity.EXTRA_CUSTOMER_NAME, customer.getName());
            intent.putExtra(CustomerDetailActivity.EXTRA_SELLING_PRICE, customer.getSellingPrice());
            startActivity(intent);
        });

        fabAddCustomer.setOnClickListener(v -> {
            Intent intent = new Intent(CustomersActivity.this, AddCustomerActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchCustomers();
    }

    private void fetchCustomers() {
        LoadingUtils.showLoading(this, "Loading Customers...");
        String url = ApiEndpoints.URL_GET_CUSTOMERS;

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    LoadingUtils.hideLoading();
                    try {
                        customerList.clear();
                        if (response.getBoolean("success")) {
                            org.json.JSONArray data = response.getJSONArray("data");
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                Customer customer = new Customer(
                                        obj.getInt("customer_id"),
                                        obj.getString("customer_name"),
                                        obj.getDouble("selling_price"));
                                customerList.add(customer);
                            }
                            adapter.notifyDataSetChanged();
                        } else {
                            Toast.makeText(this, "Failed to load customers", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "JSON Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    LoadingUtils.hideLoading();
                    Toast.makeText(this, "Network Error", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(this).add(jsonObjectRequest);
    }
}
