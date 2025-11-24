package com.example.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.example.app.api.ApiEndpoints;
import com.example.app.api.VolleySingleton;
import com.example.app.utils.LoadingUtils;
import com.example.app.utils.SharedPrefManager;
import com.example.ness.R;

import org.json.JSONException;
import org.json.JSONObject;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvRecipes, tvInventory, tvProduction, tvPackets, tvCustomers, tvSales, tvReports;
    private TextView tvUserName;
    private ImageView ivLogout;
    private CardView cardRecipes, cardInventory, cardProduction, cardPackets, cardCustomers, cardSales, cardReports,
            cardDebts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        if (!SharedPrefManager.getInstance(this).isLoggedIn()) {
            finish();
            startActivity(new Intent(this, LoginActivity.class));
            return;
        }

        // No toolbar needed as we have a custom header
        // Toolbar toolbar = findViewById(R.id.toolbar);
        // setSupportActionBar(toolbar);

        initViews();
        setupClickListeners();
        fetchDashboardData();

        // Set user name
        String userName = SharedPrefManager.getInstance(this).getUserName();
        if (userName != null) {
            tvUserName.setText(userName);
        }
    }

    private void initViews() {
        tvUserName = findViewById(R.id.tvUserName);
        ivLogout = findViewById(R.id.ivLogout);

        tvRecipes = findViewById(R.id.tvRecipesCount);
        tvInventory = findViewById(R.id.tvInventoryCount);
        tvProduction = findViewById(R.id.tvProductionCount);
        tvPackets = findViewById(R.id.tvPacketsCount);
        tvCustomers = findViewById(R.id.tvCustomersCount);
        tvSales = findViewById(R.id.tvSalesCount);
        tvReports = findViewById(R.id.tvReportsCount);

        cardRecipes = findViewById(R.id.cardRecipes);
        cardInventory = findViewById(R.id.cardInventory);
        cardProduction = findViewById(R.id.cardProduction);
        cardPackets = findViewById(R.id.cardPackets);
        cardCustomers = findViewById(R.id.cardCustomers);
        cardSales = findViewById(R.id.cardSales);
        cardReports = findViewById(R.id.cardReports);
        cardDebts = findViewById(R.id.cardDebts);
    }

    private void setupClickListeners() {
        View.OnClickListener listener = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(DashboardActivity.this, PlaceholderActivity.class);
                String title = "Details";
                if (view.getId() == R.id.cardRecipes)
                    title = "Recipes";
                else if (view.getId() == R.id.cardInventory)
                    title = "Inventory";
                else if (view.getId() == R.id.cardProduction)
                    title = "Production";
                else if (view.getId() == R.id.cardPackets)
                    title = "Packets";
                else if (view.getId() == R.id.cardCustomers) {
                    startActivity(new Intent(DashboardActivity.this, CustomersActivity.class));
                    return;
                } else if (view.getId() == R.id.cardSales)
                    title = "Sales";
                else if (view.getId() == R.id.cardReports)
                    title = "Reports";
                else if (view.getId() == R.id.cardDebts)
                    title = "Debts";

                intent.putExtra("TITLE", title);
                startActivity(intent);
            }
        };

        cardRecipes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardActivity.this, RecipeListActivity.class));
            }
        });

        cardInventory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardActivity.this, InventoryListActivity.class));
            }
        });

        cardProduction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showProductionOptions();
            }
        });

        cardPackets.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardActivity.this, com.example.app.packets.PacketsActivity.class));
            }
        });
        cardCustomers.setOnClickListener(listener);

        cardSales.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardActivity.this, com.example.app.sales.LogSaleActivity.class));
            }
        });

        cardReports.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardActivity.this, com.example.ness2.reports.ReportsActivity.class));
            }
        });

        cardDebts.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardActivity.this, com.example.ness2.debts.DebtsActivity.class));
            }
        });

        ivLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SharedPrefManager.getInstance(getApplicationContext()).logout();
                finish();
                startActivity(new Intent(getApplicationContext(), LoginActivity.class));
            }
        });
    }

    private void fetchDashboardData() {
        LoadingUtils.showLoading(this, "Loading Dashboard...");
        StringRequest stringRequest = new StringRequest(Request.Method.GET, ApiEndpoints.URL_DASHBOARD,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            LoadingUtils.hideLoading();
                            JSONObject obj = new JSONObject(response);
                            if (obj.getBoolean("success")) {
                                JSONObject data = obj.getJSONObject("data");
                                tvRecipes.setText(String.valueOf(data.getInt("recipes")));
                                tvInventory.setText(String.valueOf(data.getInt("inventory")));
                                tvProduction.setText(String.valueOf(data.getInt("production")));
                                tvPackets.setText(String.valueOf(data.getInt("packets")));
                                tvCustomers.setText(String.valueOf(data.getInt("customers")));
                                tvSales.setText("-");
                                tvReports.setText("-");
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        LoadingUtils.hideLoading();
                        Toast.makeText(getApplicationContext(), "Error fetching data", Toast.LENGTH_SHORT).show();
                    }
                });

        VolleySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }

    private void showProductionOptions() {
        String[] options = { "Manage Categories", "Add Ingredient" };
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Production Management")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        startActivity(new Intent(DashboardActivity.this, CategoryListActivity.class));
                    } else if (which == 1) {
                        startActivity(new Intent(DashboardActivity.this, AddIngredientActivity.class));
                    }
                })
                .show();
    }
}
