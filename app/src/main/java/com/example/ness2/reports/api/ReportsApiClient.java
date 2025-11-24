package com.example.ness2.reports.api;

import android.content.Context;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.app.api.ApiEndpoints;
import com.example.ness2.reports.models.FilterOption;
import com.example.ness2.reports.models.ReportSummary;
import com.example.ness2.reports.models.SaleReportItem;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class ReportsApiClient {
    private Context context;
    private RequestQueue requestQueue;

    public ReportsApiClient(Context context) {
        this.context = context;
        this.requestQueue = Volley.newRequestQueue(context);
    }

    public interface SalesReportCallback {
        void onSuccess(ReportSummary summary, List<SaleReportItem> sales);

        void onError(String message);
    }

    public interface FiltersCallback {
        void onSuccess(List<FilterOption> recipes, List<FilterOption> customers);

        void onError(String message);
    }

    public void getSalesReport(String startDate, String endDate, Integer recipeId, Integer customerId,
            SalesReportCallback callback) {
        StringBuilder urlBuilder = new StringBuilder(ApiEndpoints.URL_GET_SALES_REPORT);
        urlBuilder.append("?start_date=").append(startDate);
        urlBuilder.append("&end_date=").append(endDate);

        if (recipeId != null && recipeId > 0) {
            urlBuilder.append("&recipe_id=").append(recipeId);
        }

        if (customerId != null && customerId > 0) {
            urlBuilder.append("&customer_id=").append(customerId);
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                urlBuilder.toString(),
                null,
                response -> {
                    try {
                        boolean success = response.getBoolean("success");
                        if (success) {
                            JSONObject data = response.getJSONObject("data");

                            // Parse summary
                            JSONObject summaryJson = data.getJSONObject("summary");
                            ReportSummary summary = new ReportSummary(
                                    summaryJson.getDouble("total_sales"),
                                    summaryJson.getDouble("total_profit"),
                                    summaryJson.getInt("total_items"));

                            // Parse sales items
                            JSONArray salesArray = data.getJSONArray("sales");
                            List<SaleReportItem> sales = new ArrayList<>();

                            for (int i = 0; i < salesArray.length(); i++) {
                                JSONObject saleJson = salesArray.getJSONObject(i);
                                SaleReportItem item = new SaleReportItem();
                                item.setSaleItemId(saleJson.getInt("sale_item_id"));
                                item.setSaleId(saleJson.getInt("sale_id"));
                                item.setSaleDate(saleJson.getString("sale_date"));
                                item.setSaleStatus(saleJson.getString("sale_status"));
                                item.setCustomerName(saleJson.getString("customer_name"));
                                item.setRecipeName(saleJson.getString("recipe_name"));
                                item.setPacketsSold(saleJson.getInt("packets_sold"));
                                item.setSellingPrice(saleJson.getDouble("selling_price"));
                                item.setCostPrice(saleJson.getDouble("cost_price"));
                                item.setProfitPerPacket(saleJson.getDouble("profit_per_packet"));
                                item.setLineTotal(saleJson.getDouble("line_total"));
                                item.setLineProfit(saleJson.getDouble("line_profit"));
                                sales.add(item);
                            }

                            callback.onSuccess(summary, sales);
                        } else {
                            callback.onError(response.getString("message"));
                        }
                    } catch (JSONException e) {
                        callback.onError("Error parsing response: " + e.getMessage());
                    }
                },
                error -> callback.onError("Network error: " + error.getMessage()));

        requestQueue.add(request);
    }

    public void getReportFilters(FiltersCallback callback) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                ApiEndpoints.URL_GET_REPORT_FILTERS,
                null,
                response -> {
                    try {
                        boolean success = response.getBoolean("success");
                        if (success) {
                            JSONObject data = response.getJSONObject("data");

                            // Parse recipes
                            JSONArray recipesArray = data.getJSONArray("recipes");
                            List<FilterOption> recipes = new ArrayList<>();
                            recipes.add(new FilterOption(0, "All Recipes"));
                            for (int i = 0; i < recipesArray.length(); i++) {
                                JSONObject recipeJson = recipesArray.getJSONObject(i);
                                recipes.add(new FilterOption(
                                        recipeJson.getInt("id"),
                                        recipeJson.getString("name")));
                            }

                            // Parse customers
                            JSONArray customersArray = data.getJSONArray("customers");
                            List<FilterOption> customers = new ArrayList<>();
                            customers.add(new FilterOption(0, "All Customers"));
                            for (int i = 0; i < customersArray.length(); i++) {
                                JSONObject customerJson = customersArray.getJSONObject(i);
                                customers.add(new FilterOption(
                                        customerJson.getInt("customer_id"),
                                        customerJson.getString("name")));
                            }

                            callback.onSuccess(recipes, customers);
                        } else {
                            callback.onError(response.getString("message"));
                        }
                    } catch (JSONException e) {
                        callback.onError("Error parsing response: " + e.getMessage());
                    }
                },
                error -> callback.onError("Network error: " + error.getMessage()));

        requestQueue.add(request);
    }

    public void deleteSale(int saleId, DataCallback callback) {
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("sale_id", saleId);
        } catch (JSONException e) {
            callback.onError("Error building request: " + e.getMessage());
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                ApiEndpoints.URL_DELETE_SALE,
                jsonBody,
                response -> {
                    try {
                        boolean success = response.getBoolean("success");
                        if (success) {
                            callback.onSuccess(null);
                        } else {
                            callback.onError(response.getString("message"));
                        }
                    } catch (JSONException e) {
                        callback.onError("Error parsing response: " + e.getMessage());
                    }
                },
                error -> callback.onError("Network error: " + error.getMessage()));

        requestQueue.add(request);
    }

    public interface DataCallback {
        void onSuccess(Void data);

        void onError(String message);
    }
}
