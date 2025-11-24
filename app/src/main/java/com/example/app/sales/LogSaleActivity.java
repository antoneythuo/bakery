package com.example.app.sales;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.app.api.SalesApiClient;
import com.example.app.models.Customer;
import com.example.app.models.RecipePacketInfo;
import com.example.app.models.SaleEntry;
import com.example.app.utils.LoadingUtils;
import com.example.ness.R;
import com.google.android.material.textfield.TextInputEditText;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class LogSaleActivity extends AppCompatActivity implements SaleRecipeAdapter.OnSaleItemChangeListener {

    private TextInputEditText etSaleDate, etNotes;
    private Spinner spinnerCustomer;
    private RecyclerView rvSaleItems;
    private TextView tvOrderTotal, tvOrderProfit;
    private CheckBox cbPaymentReceived;
    private Button btnAddItem, btnLogSale;

    private List<Customer> customerList = new ArrayList<>();
    private List<RecipePacketInfo> recipeList = new ArrayList<>();
    private List<SaleEntry> saleEntries = new ArrayList<>();
    private SaleRecipeAdapter adapter;
    private Calendar calendar;
    private Customer selectedCustomer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log_sale);

        initViews();
        setupDatePicker();
        setupRecyclerView();
        loadData();
    }

    private void initViews() {
        etSaleDate = findViewById(R.id.etSaleDate);
        etNotes = findViewById(R.id.etNotes);
        spinnerCustomer = findViewById(R.id.spinnerCustomer);
        rvSaleItems = findViewById(R.id.rvSaleItems);
        tvOrderTotal = findViewById(R.id.tvOrderTotal);
        tvOrderProfit = findViewById(R.id.tvOrderProfit);
        cbPaymentReceived = findViewById(R.id.cbPaymentReceived);
        btnAddItem = findViewById(R.id.btnAddItem);
        btnLogSale = findViewById(R.id.btnLogSale);

        calendar = Calendar.getInstance();
        updateDateLabel();

        btnAddItem.setOnClickListener(v -> showAddRecipeDialog());
        btnLogSale.setOnClickListener(v -> submitSale());

        spinnerCustomer.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCustomer = customerList.get(position);
                updatePricesForCustomer();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupDatePicker() {
        etSaleDate.setOnClickListener(v -> {
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateDateLabel();
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });
    }

    private void updateDateLabel() {
        String myFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        etSaleDate.setText(sdf.format(calendar.getTime()));
    }

    private void setupRecyclerView() {
        adapter = new SaleRecipeAdapter(saleEntries, this);
        rvSaleItems.setLayoutManager(new LinearLayoutManager(this));
        rvSaleItems.setAdapter(adapter);
    }

    private void loadData() {
        LoadingUtils.showLoading(this, "Loading data...");

        // Load Customers
        SalesApiClient.getCustomers(this, new SalesApiClient.DataCallback<List<Customer>>() {
            @Override
            public void onSuccess(List<Customer> data) {
                customerList.clear();
                customerList.addAll(data);
                ArrayAdapter<Customer> customerAdapter = new ArrayAdapter<>(LogSaleActivity.this,
                        android.R.layout.simple_spinner_item, customerList);
                customerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerCustomer.setAdapter(customerAdapter);

                // Load Recipes after customers
                loadRecipes();
            }

            @Override
            public void onError(String message) {
                LoadingUtils.hideLoading();
                Toast.makeText(LogSaleActivity.this, "Error loading customers: " + message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadRecipes() {
        SalesApiClient.getRecipesWithPackets(this, new SalesApiClient.DataCallback<List<RecipePacketInfo>>() {
            @Override
            public void onSuccess(List<RecipePacketInfo> data) {
                LoadingUtils.hideLoading();
                recipeList.clear();
                recipeList.addAll(data);
            }

            @Override
            public void onError(String message) {
                LoadingUtils.hideLoading();
                Toast.makeText(LogSaleActivity.this, "Error loading recipes: " + message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showAddRecipeDialog() {
        if (recipeList.isEmpty()) {
            Toast.makeText(this, "No recipes available", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] recipeNames = new String[recipeList.size()];
        for (int i = 0; i < recipeList.size(); i++) {
            RecipePacketInfo r = recipeList.get(i);
            recipeNames[i] = r.getName() + " (" + r.getPacketsAvailable() + " avail)";
        }

        new AlertDialog.Builder(this)
                .setTitle("Select Recipe")
                .setItems(recipeNames, (dialog, which) -> {
                    addRecipeToSale(recipeList.get(which));
                })
                .show();
    }

    private void addRecipeToSale(RecipePacketInfo recipe) {
        // Check if already added
        for (SaleEntry entry : saleEntries) {
            if (entry.getRecipe().getId() == recipe.getId()) {
                Toast.makeText(this, "Recipe already added", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        double sellingPrice = selectedCustomer != null ? selectedCustomer.getSellingPricePerPacket() : 0.0;
        SaleEntry newEntry = new SaleEntry(recipe, 1, sellingPrice, recipe.getCostPerPacket());
        saleEntries.add(newEntry);
        adapter.notifyItemInserted(saleEntries.size() - 1);
        calculateTotals();
    }

    private void updatePricesForCustomer() {
        if (selectedCustomer == null)
            return;

        for (SaleEntry entry : saleEntries) {
            entry.setSellingPricePerPacket(selectedCustomer.getSellingPricePerPacket());
        }
        adapter.notifyDataSetChanged();
        calculateTotals();
    }

    private void calculateTotals() {
        double totalAmount = 0;
        double totalProfit = 0;

        for (SaleEntry entry : saleEntries) {
            totalAmount += entry.getLineTotal();
            totalProfit += entry.getLineProfit();
        }

        tvOrderTotal.setText(String.format(Locale.getDefault(), "%.2f", totalAmount));
        tvOrderProfit.setText(String.format(Locale.getDefault(), "%.2f", totalProfit));

        // Check for stock errors to enable/disable button
        boolean hasError = false;
        for (SaleEntry entry : saleEntries) {
            if (entry.getPacketsSold() > entry.getRecipe().getPacketsAvailable()) {
                hasError = true;
                break;
            }
        }
        btnLogSale.setEnabled(!hasError && !saleEntries.isEmpty());
        btnLogSale.setAlpha(btnLogSale.isEnabled() ? 1.0f : 0.5f);
    }

    @Override
    public void onItemChanged() {
        calculateTotals();
    }

    @Override
    public void onItemRemoved(int position) {
        saleEntries.remove(position);
        adapter.notifyItemRemoved(position);
        calculateTotals();
    }

    private void submitSale() {
        if (saleEntries.isEmpty()) {
            Toast.makeText(this, "Please add at least one item", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedCustomer == null) {
            Toast.makeText(this, "Please select a customer", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validation
        boolean paymentReceived = cbPaymentReceived.isChecked();
        for (SaleEntry entry : saleEntries) {
            if (entry.getPacketsSold() <= 0) {
                Toast.makeText(this, "Quantity must be > 0 for " + entry.getRecipe().getName(), Toast.LENGTH_SHORT)
                        .show();
                return;
            }
            if (paymentReceived && entry.getPacketsSold() > entry.getRecipe().getPacketsAvailable()) {
                Toast.makeText(this, "Not enough stock for " + entry.getRecipe().getName(), Toast.LENGTH_SHORT).show();
                return;
            }
        }

        LoadingUtils.showLoading(this, "Logging Sale...");

        SalesApiClient.logSale(this,
                etSaleDate.getText().toString(),
                selectedCustomer.getId(),
                saleEntries,
                paymentReceived,
                etNotes.getText().toString(),
                new SalesApiClient.DataCallback<JSONObject>() {
                    @Override
                    public void onSuccess(JSONObject data) {
                        LoadingUtils.hideLoading();
                        Toast.makeText(LogSaleActivity.this, "Sale Logged Successfully!", Toast.LENGTH_LONG).show();
                        finish();
                    }

                    @Override
                    public void onError(String message) {
                        LoadingUtils.hideLoading();
                        new AlertDialog.Builder(LogSaleActivity.this)
                                .setTitle("Error")
                                .setMessage(message)
                                .setPositiveButton("OK", null)
                                .show();
                    }
                });
    }
}
