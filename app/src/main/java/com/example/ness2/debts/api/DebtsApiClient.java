package com.example.ness2.debts.api;

import android.content.Context;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.app.api.ApiEndpoints;
import com.example.ness2.debts.models.DebtSummary;
import com.example.ness2.debts.models.PaymentResponse;
import com.example.ness2.debts.models.SaleItemDebt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class DebtsApiClient {

    public interface DataCallback<T> {
        void onSuccess(T data);

        void onError(String message);
    }

    public static class DebtsOverview {
        public double totalDebt;
        public List<DebtSummary> customers;

        public DebtsOverview(double totalDebt, List<DebtSummary> customers) {
            this.totalDebt = totalDebt;
            this.customers = customers;
        }
    }

    /**
     * Get debts overview (total debt + customers with debts)
     */
    public static void getDebtsOverview(Context context, DataCallback<DebtsOverview> callback) {
        String url = ApiEndpoints.URL_GET_DEBTS_OVERVIEW;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getBoolean("success")) {
                            JSONObject data = response.getJSONObject("data");
                            double totalDebt = data.getDouble("total_debt");

                            List<DebtSummary> customers = new ArrayList<>();
                            JSONArray customersArray = data.getJSONArray("customers");
                            for (int i = 0; i < customersArray.length(); i++) {
                                JSONObject obj = customersArray.getJSONObject(i);
                                customers.add(new DebtSummary(
                                        obj.getInt("customer_id"),
                                        obj.getString("name"),
                                        obj.getDouble("total_due")));
                            }

                            callback.onSuccess(new DebtsOverview(totalDebt, customers));
                        } else {
                            callback.onError("Failed to load debts overview");
                        }
                    } catch (JSONException e) {
                        callback.onError("JSON Error: " + e.getMessage());
                    }
                },
                error -> callback.onError(
                        "Network Error: " + (error.getMessage() != null ? error.getMessage() : "Unknown error")));

        Volley.newRequestQueue(context).add(request);
    }

    /**
     * Get customer debts (outstanding sale items)
     */
    public static void getCustomerDebts(Context context, int customerId, DataCallback<List<SaleItemDebt>> callback) {
        String url = ApiEndpoints.URL_GET_CUSTOMER_DEBTS + "?customer_id=" + customerId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getBoolean("success")) {
                            List<SaleItemDebt> debts = new ArrayList<>();
                            JSONArray data = response.getJSONArray("data");
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                debts.add(new SaleItemDebt(
                                        obj.getInt("sale_item_id"),
                                        obj.getInt("sale_id"),
                                        obj.getString("recipe_name"),
                                        obj.getInt("packets_sold"),
                                        obj.getDouble("line_total"),
                                        obj.getDouble("amount_paid"),
                                        obj.getDouble("remaining_due"),
                                        obj.getString("sale_date"),
                                        obj.isNull("notes") ? "" : obj.getString("notes")));
                            }
                            callback.onSuccess(debts);
                        } else {
                            callback.onError("Failed to load customer debts");
                        }
                    } catch (JSONException e) {
                        callback.onError("JSON Error: " + e.getMessage());
                    }
                },
                error -> callback.onError(
                        "Network Error: " + (error.getMessage() != null ? error.getMessage() : "Unknown error")));

        Volley.newRequestQueue(context).add(request);
    }

    /**
     * Post a debt payment
     */
    public static void postPayment(Context context, int customerId, String paymentDate,
            double paidAmount, String notes, DataCallback<PaymentResponse> callback) {
        String url = ApiEndpoints.URL_POST_DEBT_PAYMENT;

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("customer_id", customerId);
            jsonBody.put("payment_date", paymentDate);
            jsonBody.put("paid_amount", paidAmount);
            jsonBody.put("notes", notes);
        } catch (JSONException e) {
            callback.onError("Error building request: " + e.getMessage());
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                response -> {
                    try {
                        if (response.getBoolean("success")) {
                            JSONObject data = response.getJSONObject("data");

                            // Parse allocations
                            List<PaymentResponse.PaymentAllocation> allocations = new ArrayList<>();
                            JSONArray allocArray = data.getJSONArray("allocations");
                            for (int i = 0; i < allocArray.length(); i++) {
                                JSONObject obj = allocArray.getJSONObject(i);
                                allocations.add(new PaymentResponse.PaymentAllocation(
                                        obj.getInt("sale_item_id"),
                                        obj.getInt("sale_id"),
                                        obj.getDouble("allocated")));
                            }

                            PaymentResponse paymentResponse = new PaymentResponse(
                                    data.getInt("payment_id"),
                                    data.getDouble("paid_amount"),
                                    allocations,
                                    data.getDouble("remaining_credit"),
                                    data.getDouble("customer_total_due"));

                            callback.onSuccess(paymentResponse);
                        } else {
                            callback.onError(response.getString("message"));
                        }
                    } catch (JSONException e) {
                        callback.onError("JSON Error: " + e.getMessage());
                    }
                },
                error -> callback.onError(
                        "Network Error: " + (error.getMessage() != null ? error.getMessage() : "Unknown error")));

        Volley.newRequestQueue(context).add(request);
    }

    /**
     * Delete a sale
     */
    public static void deleteSale(Context context, int saleId, DataCallback<Void> callback) {
        String url = ApiEndpoints.URL_DELETE_SALE;

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("sale_id", saleId);
        } catch (JSONException e) {
            callback.onError("Error building request: " + e.getMessage());
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                response -> {
                    try {
                        if (response.getBoolean("success")) {
                            callback.onSuccess(null);
                        } else {
                            callback.onError(response.getString("message"));
                        }
                    } catch (JSONException e) {
                        callback.onError("JSON Error: " + e.getMessage());
                    }
                },
                error -> callback.onError(
                        "Network Error: " + (error.getMessage() != null ? error.getMessage() : "Unknown error")));

        Volley.newRequestQueue(context).add(request);
    }
}
