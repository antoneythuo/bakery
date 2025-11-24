package com.example.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.app.api.ApiEndpoints;
import com.example.app.models.PaymentRecord;
import com.example.app.utils.LoadingUtils;
import com.example.ness.R;
import com.google.android.material.textfield.TextInputEditText;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class CustomerDetailActivity extends AppCompatActivity {

    public static final String EXTRA_CUSTOMER_ID = "customer_id";
    public static final String EXTRA_CUSTOMER_NAME = "customer_name";
    public static final String EXTRA_SELLING_PRICE = "selling_price";

    private int customerId;
    private TextInputEditText etCustomerName, etSellingPrice;
    private Button btnUpdateCustomer;
    private RecyclerView rvPaymentHistory;
    private PaymentHistoryAdapter adapter;
    private List<PaymentRecord> paymentList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_detail);

        customerId = getIntent().getIntExtra(EXTRA_CUSTOMER_ID, -1);
        String customerName = getIntent().getStringExtra(EXTRA_CUSTOMER_NAME);
        double sellingPrice = getIntent().getDoubleExtra(EXTRA_SELLING_PRICE, 0.0);

        if (customerId == -1) {
            Toast.makeText(this, "Invalid Customer", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etCustomerName = findViewById(R.id.etCustomerName);
        etSellingPrice = findViewById(R.id.etSellingPrice);
        btnUpdateCustomer = findViewById(R.id.btnUpdateCustomer);
        rvPaymentHistory = findViewById(R.id.rvPaymentHistory);

        etCustomerName.setText(customerName);
        etSellingPrice.setText(String.valueOf(sellingPrice));

        paymentList = new ArrayList<>();
        adapter = new PaymentHistoryAdapter(paymentList);
        rvPaymentHistory.setLayoutManager(new LinearLayoutManager(this));
        rvPaymentHistory.setAdapter(adapter);

        btnUpdateCustomer.setOnClickListener(v -> updateCustomer());

        fetchPaymentHistory();
    }

    private void updateCustomer() {
        String name = etCustomerName.getText().toString().trim();
        String priceStr = etSellingPrice.getText().toString().trim();

        if (name.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = Double.parseDouble(priceStr);

        LoadingUtils.showLoading(this, "Updating Customer...");
        JSONObject params = new JSONObject();
        try {
            params.put("customer_id", customerId);
            params.put("customer_name", name);
            params.put("selling_price", price);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, ApiEndpoints.URL_UPDATE_CUSTOMER, params,
                response -> {
                    LoadingUtils.hideLoading();
                    try {
                        if (response.getBoolean("success")) {
                            Toast.makeText(this, "Customer updated", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Update failed: " + response.getString("message"), Toast.LENGTH_SHORT)
                                    .show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    LoadingUtils.hideLoading();
                    Toast.makeText(this, "Network Error", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(this).add(request);
    }

    private void fetchPaymentHistory() {
        String url = ApiEndpoints.URL_GET_CUSTOMER_PAYMENTS + "?customer_id=" + customerId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getBoolean("success")) {
                            paymentList.clear();
                            org.json.JSONArray data = response.getJSONArray("data");
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                PaymentRecord record = new PaymentRecord(
                                        obj.getString("type"),
                                        obj.getInt("reference_id"),
                                        obj.getDouble("amount"),
                                        obj.getString("date"));
                                paymentList.add(record);
                            }
                            adapter.notifyDataSetChanged();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Failed to load history", Toast.LENGTH_SHORT).show());

        Volley.newRequestQueue(this).add(request);
    }
}
