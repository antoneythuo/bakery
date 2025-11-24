package com.example.ness2.reports;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ness.R;
import com.example.ness2.reports.api.ReportsApiClient;
import com.example.ness2.reports.models.FilterOption;
import com.example.ness2.reports.models.ReportSummary;
import com.example.ness2.reports.models.SaleReportItem;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ReportsActivity extends AppCompatActivity {

    private TextView tvStartDate, tvEndDate;
    private Spinner spinnerRecipe, spinnerCustomer;
    private Button btnGenerateReport;
    private CardView cardSummary;
    private TextView tvTotalSales, tvTotalProfit, tvTotalItems;
    private RecyclerView recyclerViewReports;
    private TextView tvEmptyState;

    private Calendar startDateCalendar, endDateCalendar;
    private ReportsApiClient apiClient;
    private ReportSaleAdapter adapter;

    private List<FilterOption> recipeOptions;
    private List<FilterOption> customerOptions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        // Setup toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Initialize views
        tvStartDate = findViewById(R.id.tvStartDate);
        tvEndDate = findViewById(R.id.tvEndDate);
        spinnerRecipe = findViewById(R.id.spinnerRecipe);
        spinnerCustomer = findViewById(R.id.spinnerCustomer);
        btnGenerateReport = findViewById(R.id.btnGenerateReport);
        cardSummary = findViewById(R.id.cardSummary);
        tvTotalSales = findViewById(R.id.tvTotalSales);
        tvTotalProfit = findViewById(R.id.tvTotalProfit);
        tvTotalItems = findViewById(R.id.tvTotalItems);
        recyclerViewReports = findViewById(R.id.recyclerViewReports);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        // Initialize API client
        apiClient = new ReportsApiClient(this);

        // Initialize RecyclerView
        adapter = new ReportSaleAdapter();
        recyclerViewReports.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewReports.setAdapter(adapter);

        // Set delete click listener
        adapter.setOnDeleteClickListener(item -> showDeleteConfirmationDialog(item));

        // Initialize dates (default to current month)
        startDateCalendar = Calendar.getInstance();
        startDateCalendar.set(Calendar.DAY_OF_MONTH, 1);
        endDateCalendar = Calendar.getInstance();
        updateDateDisplays();

        // Setup date pickers
        tvStartDate.setOnClickListener(v -> showDatePicker(true));
        tvEndDate.setOnClickListener(v -> showDatePicker(false));

        // Setup generate button
        btnGenerateReport.setOnClickListener(v -> generateReport());

        // Load filter options
        loadFilterOptions();
    }

    private void updateDateDisplays() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        tvStartDate.setText(sdf.format(startDateCalendar.getTime()));
        tvEndDate.setText(sdf.format(endDateCalendar.getTime()));
    }

    private void showDatePicker(boolean isStartDate) {
        Calendar calendar = isStartDate ? startDateCalendar : endDateCalendar;

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    updateDateDisplays();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void loadFilterOptions() {
        apiClient.getReportFilters(new ReportsApiClient.FiltersCallback() {
            @Override
            public void onSuccess(List<FilterOption> recipes, List<FilterOption> customers) {
                recipeOptions = recipes;
                customerOptions = customers;

                // Setup recipe spinner
                ArrayAdapter<FilterOption> recipeAdapter = new ArrayAdapter<>(
                        ReportsActivity.this,
                        android.R.layout.simple_spinner_item,
                        recipeOptions);
                recipeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerRecipe.setAdapter(recipeAdapter);

                // Setup customer spinner
                ArrayAdapter<FilterOption> customerAdapter = new ArrayAdapter<>(
                        ReportsActivity.this,
                        android.R.layout.simple_spinner_item,
                        customerOptions);
                customerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerCustomer.setAdapter(customerAdapter);
            }

            @Override
            public void onError(String message) {
                Toast.makeText(ReportsActivity.this, "Error loading filters: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void generateReport() {
        // Get selected dates
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String startDate = sdf.format(startDateCalendar.getTime());
        String endDate = sdf.format(endDateCalendar.getTime());

        // Validate date range
        if (startDateCalendar.after(endDateCalendar)) {
            Toast.makeText(this, "Start date must be before end date", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get selected filters
        FilterOption selectedRecipe = (FilterOption) spinnerRecipe.getSelectedItem();
        FilterOption selectedCustomer = (FilterOption) spinnerCustomer.getSelectedItem();

        Integer recipeId = (selectedRecipe != null && selectedRecipe.getId() > 0) ? selectedRecipe.getId() : null;
        Integer customerId = (selectedCustomer != null && selectedCustomer.getId() > 0) ? selectedCustomer.getId()
                : null;

        // Show loading state
        btnGenerateReport.setEnabled(false);
        btnGenerateReport.setText("GENERATING...");

        // Call API
        apiClient.getSalesReport(startDate, endDate, recipeId, customerId, new ReportsApiClient.SalesReportCallback() {
            @Override
            public void onSuccess(ReportSummary summary, List<SaleReportItem> sales) {
                // Reset button
                btnGenerateReport.setEnabled(true);
                btnGenerateReport.setText("GENERATE REPORT");

                // Update summary card
                tvTotalSales.setText(String.format(Locale.getDefault(), "KES %.2f", summary.getTotalSales()));
                tvTotalProfit.setText(String.format(Locale.getDefault(), "KES %.2f", summary.getTotalProfit()));
                tvTotalItems.setText(String.valueOf(summary.getTotalItems()));

                // Show/hide views based on results
                if (sales.isEmpty()) {
                    cardSummary.setVisibility(View.GONE);
                    recyclerViewReports.setVisibility(View.GONE);
                    tvEmptyState.setVisibility(View.VISIBLE);
                } else {
                    cardSummary.setVisibility(View.VISIBLE);
                    recyclerViewReports.setVisibility(View.VISIBLE);
                    tvEmptyState.setVisibility(View.GONE);

                    // Update RecyclerView
                    adapter.setSalesList(sales);
                }
            }

            @Override
            public void onError(String message) {
                // Reset button
                btnGenerateReport.setEnabled(true);
                btnGenerateReport.setText("GENERATE REPORT");

                Toast.makeText(ReportsActivity.this, "Error: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDeleteConfirmationDialog(SaleReportItem item) {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Delete Sale")
                .setMessage(String.format(Locale.getDefault(),
                        "Are you sure you want to delete this sale?\n\n" +
                                "Recipe: %s\n" +
                                "Customer: %s\n" +
                                "Packets: %d\n" +
                                "Total: KES %.2f\n" +
                                "Date: %s\n\n" +
                                "This action cannot be undone. The packets will be restored to inventory.",
                        item.getRecipeName(),
                        item.getCustomerName(),
                        item.getPacketsSold(),
                        item.getLineTotal(),
                        item.getSaleDate()))
                .setPositiveButton("Yes, Delete", (dialog, which) -> deleteSale(item.getSaleId()))
                .setNegativeButton("No, Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void deleteSale(int saleId) {
        android.app.ProgressDialog progress = new android.app.ProgressDialog(this);
        progress.setMessage("Deleting sale...");
        progress.show();

        apiClient.deleteSale(saleId, new ReportsApiClient.DataCallback() {
            @Override
            public void onSuccess(Void data) {
                progress.dismiss();
                Toast.makeText(ReportsActivity.this, "Sale deleted successfully", Toast.LENGTH_SHORT).show();

                // Re-generate the report to show updated data
                generateReport();
            }

            @Override
            public void onError(String message) {
                progress.dismiss();
                Toast.makeText(ReportsActivity.this, "Error deleting sale: " + message, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
