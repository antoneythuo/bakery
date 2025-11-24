package com.example.ness2.debts;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ness.R;
import com.example.ness2.debts.api.DebtsApiClient;
import com.example.ness2.debts.models.DebtSummary;
import com.example.ness2.debts.models.PaymentResponse;
import com.example.ness2.debts.models.SaleItemDebt;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DebtsActivity extends AppCompatActivity implements PostPaymentDialogFragment.OnPaymentPostedListener {

    private TextView tvTotalDebt;
    private TextView tvEmptyState;
    private Spinner spinnerCustomer;
    private RecyclerView rvDebts;
    private FloatingActionButton fabPostPayment;

    private SaleItemDebtAdapter adapter;
    private List<DebtSummary> customerList;
    private int selectedCustomerId = -1;
    private double totalDebt = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_debts);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Debts Management");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvTotalDebt = findViewById(R.id.tvTotalDebt);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        spinnerCustomer = findViewById(R.id.spinnerCustomer);
        rvDebts = findViewById(R.id.rvDebts);
        fabPostPayment = findViewById(R.id.fabPostPayment);

        adapter = new SaleItemDebtAdapter();
        rvDebts.setLayoutManager(new LinearLayoutManager(this));
        rvDebts.setAdapter(adapter);

        // Set delete click listener
        adapter.setOnDeleteClickListener(debt -> showDeleteConfirmationDialog(debt));

        customerList = new ArrayList<>();

        spinnerCustomer.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    // "All Customers" selected
                    selectedCustomerId = -1;
                    showAllDebts();
                } else {
                    DebtSummary customer = customerList.get(position - 1);
                    selectedCustomerId = customer.getCustomerId();
                    loadCustomerDebts(selectedCustomerId);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        fabPostPayment.setOnClickListener(v -> {
            if (selectedCustomerId == -1) {
                Toast.makeText(this, "Please select a customer first", Toast.LENGTH_SHORT).show();
            } else {
                PostPaymentDialogFragment dialog = PostPaymentDialogFragment.newInstance(selectedCustomerId, this);
                dialog.show(getSupportFragmentManager(), "PostPaymentDialog");
            }
        });

        loadDebtsOverview();
    }

    private void loadDebtsOverview() {
        ProgressDialog progress = new ProgressDialog(this);
        progress.setMessage("Loading debts...");
        progress.show();

        DebtsApiClient.getDebtsOverview(this, new DebtsApiClient.DataCallback<DebtsApiClient.DebtsOverview>() {
            @Override
            public void onSuccess(DebtsApiClient.DebtsOverview data) {
                progress.dismiss();
                totalDebt = data.totalDebt;
                customerList.clear();
                customerList.addAll(data.customers);

                tvTotalDebt.setText(String.format(Locale.getDefault(), "KES %.2f", totalDebt));

                // Setup spinner
                List<String> customerNames = new ArrayList<>();
                customerNames.add("All Customers");
                for (DebtSummary customer : customerList) {
                    customerNames.add(customer.getName() + " (KES "
                            + String.format(Locale.getDefault(), "%.2f", customer.getTotalDue()) + ")");
                }
                ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(DebtsActivity.this,
                        android.R.layout.simple_spinner_item, customerNames);
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerCustomer.setAdapter(spinnerAdapter);
            }

            @Override
            public void onError(String message) {
                progress.dismiss();
                Toast.makeText(DebtsActivity.this, "Error: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAllDebts() {
        // For "All Customers", we could either show nothing or aggregate all debts
        // For simplicity, let's show empty state and prompt user to select a customer
        adapter.setDebts(new ArrayList<>());
        tvEmptyState.setVisibility(View.VISIBLE);
        rvDebts.setVisibility(View.GONE);
    }

    private void loadCustomerDebts(int customerId) {
        ProgressDialog progress = new ProgressDialog(this);
        progress.setMessage("Loading customer debts...");
        progress.show();

        DebtsApiClient.getCustomerDebts(this, customerId, new DebtsApiClient.DataCallback<List<SaleItemDebt>>() {
            @Override
            public void onSuccess(List<SaleItemDebt> data) {
                progress.dismiss();
                adapter.setDebts(data);

                if (data.isEmpty()) {
                    tvEmptyState.setVisibility(View.VISIBLE);
                    rvDebts.setVisibility(View.GONE);
                } else {
                    tvEmptyState.setVisibility(View.GONE);
                    rvDebts.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onError(String message) {
                progress.dismiss();
                Toast.makeText(DebtsActivity.this, "Error: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onPaymentPosted(String date, double amount, String notes) {
        if (selectedCustomerId == -1) {
            Toast.makeText(this, "No customer selected", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressDialog progress = new ProgressDialog(this);
        progress.setMessage("Processing payment...");
        progress.show();

        DebtsApiClient.postPayment(this, selectedCustomerId, date, amount, notes,
                new DebtsApiClient.DataCallback<PaymentResponse>() {
                    @Override
                    public void onSuccess(PaymentResponse response) {
                        progress.dismiss();

                        // Update UI based on allocations
                        for (PaymentResponse.PaymentAllocation allocation : response.getAllocations()) {
                            // Calculate new amount_paid and remaining for this sale_item
                            // We need to update the adapter
                            adapter.updateDebt(allocation.getSaleItemId(),
                                    allocation.getAllocated(),
                                    0); // We'll recalculate in adapter
                        }

                        // Update total debt display
                        totalDebt -= (response.getPaidAmount() - response.getRemainingCredit());
                        tvTotalDebt.setText(String.format(Locale.getDefault(), "KES %.2f", totalDebt));

                        // Show success message
                        String message = String.format(Locale.getDefault(),
                                "KES %.2f applied. Remaining customer debt: KES %.2f",
                                response.getPaidAmount(), response.getCustomerTotalDue());

                        if (response.getRemainingCredit() > 0) {
                            message += String.format(Locale.getDefault(), "\nCredit: KES %.2f",
                                    response.getRemainingCredit());
                        }

                        Toast.makeText(DebtsActivity.this, message, Toast.LENGTH_LONG).show();

                        // Reload customer debts to get accurate data
                        loadCustomerDebts(selectedCustomerId);

                        // Reload overview to update totals
                        loadDebtsOverview();
                    }

                    @Override
                    public void onError(String message) {
                        progress.dismiss();
                        Toast.makeText(DebtsActivity.this, "Error: " + message, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showDeleteConfirmationDialog(SaleItemDebt debt) {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Delete Sale")
                .setMessage(String.format(Locale.getDefault(),
                        "Are you sure you want to delete this sale?\n\n" +
                                "Recipe: %s\n" +
                                "Packets: %d\n" +
                                "Total: KES %.2f\n" +
                                "Date: %s\n\n" +
                                "This action cannot be undone. The packets will be restored to inventory.",
                        debt.getRecipeName(),
                        debt.getPacketsSold(),
                        debt.getLineTotal(),
                        debt.getSaleDate()))
                .setPositiveButton("Yes, Delete", (dialog, which) -> deleteSale(debt.getSaleId()))
                .setNegativeButton("No, Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void deleteSale(int saleId) {
        ProgressDialog progress = new ProgressDialog(this);
        progress.setMessage("Deleting sale...");
        progress.show();

        DebtsApiClient.deleteSale(this, saleId, new DebtsApiClient.DataCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                progress.dismiss();
                Toast.makeText(DebtsActivity.this, "Sale deleted successfully", Toast.LENGTH_SHORT).show();

                // Reload customer debts if a customer is selected
                if (selectedCustomerId != -1) {
                    loadCustomerDebts(selectedCustomerId);
                }

                // Reload overview to update totals
                loadDebtsOverview();
            }

            @Override
            public void onError(String message) {
                progress.dismiss();
                Toast.makeText(DebtsActivity.this, "Error deleting sale: " + message, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
