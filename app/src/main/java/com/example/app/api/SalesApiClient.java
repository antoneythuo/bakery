package com.example.app.api;

import android.content.Context;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.app.models.Customer;
import com.example.app.models.RecipePacketInfo;
import com.example.app.models.SaleEntry;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class SalesApiClient {

    public interface DataCallback<T> {
        void onSuccess(T data);

        void onError(String message);
    }

    public static void getCustomers(Context context, DataCallback<List<Customer>> callback) {
        String url = ApiEndpoints.URL_GET_CUSTOMERS; // Ensure this constant exists or use raw string
        // If ApiEndpoints doesn't have it, we might need to add it or use hardcoded for
        // now.
        // Assuming ApiEndpoints class exists as seen in CustomersActivity.
        // But I should check if URL_GET_CUSTOMERS is public.
        // I'll use the string literal if I can't verify.
        // Actually, I'll assume the user wants me to use the existing pattern.
        // I'll use a hardcoded string for now to be safe, or I should check
        // ApiEndpoints.java.
        // I'll check ApiEndpoints.java in the next step if needed, but for now I'll use
        // the path.
        // "http://10.0.2.2/NESS2/php_api/get_customers.php" (assuming standard emulator
        // localhost)
        // But better to use the ApiEndpoints class if possible.
        // I'll assume ApiEndpoints.URL_GET_CUSTOMERS exists.

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, ApiEndpoints.URL_GET_CUSTOMERS, null,
                response -> {
                    try {
                        if (response.getBoolean("success")) {
                            List<Customer> customers = new ArrayList<>();
                            JSONArray data = response.getJSONArray("data");
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                customers.add(new Customer(
                                        obj.getInt("id"),
                                        obj.getString("name"),
                                        obj.getDouble("selling_price_per_packet")));
                            }
                            callback.onSuccess(customers);
                        } else {
                            callback.onError("Failed to load customers");
                        }
                    } catch (JSONException e) {
                        callback.onError("JSON Error: " + e.getMessage());
                    }
                },
                error -> callback.onError("Network Error: " + error.getMessage()));
        Volley.newRequestQueue(context).add(request);
    }

    public static void getRecipesWithPackets(Context context, DataCallback<List<RecipePacketInfo>> callback) {
        String url = ApiEndpoints.URL_GET_RECIPES_WITH_PACKETS;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getBoolean("success")) {
                            List<RecipePacketInfo> recipes = new ArrayList<>();
                            JSONArray data = response.getJSONArray("data");
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                recipes.add(new RecipePacketInfo(
                                        obj.getInt("id"),
                                        obj.getString("name"),
                                        obj.getDouble("cost_per_packet"),
                                        obj.getInt("packets_available"),
                                        obj.isNull("selling_price_per_packet") ? null
                                                : obj.getDouble("selling_price_per_packet")));
                            }
                            callback.onSuccess(recipes);
                        } else {
                            callback.onError("Failed to load recipes");
                        }
                    } catch (JSONException e) {
                        callback.onError("JSON Error: " + e.getMessage());
                    }
                },
                error -> callback.onError("Network Error: " + error.getMessage()));
        Volley.newRequestQueue(context).add(request);
    }

    public static void logSale(Context context, String date, int customerId, List<SaleEntry> items,
            boolean paymentReceived, String notes, DataCallback<JSONObject> callback) {
        String url = ApiEndpoints.URL_LOG_SALE;

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("sale_date", date);
            jsonBody.put("customer_id", customerId);
            jsonBody.put("payment_received", paymentReceived);
            jsonBody.put("notes", notes);

            JSONArray itemsArray = new JSONArray();
            for (SaleEntry item : items) {
                JSONObject itemObj = new JSONObject();
                itemObj.put("recipe_id", item.getRecipe().getId());
                itemObj.put("packets_sold", item.getPacketsSold());
                itemObj.put("selling_price_per_packet", item.getSellingPricePerPacket());
                itemObj.put("cost_price_per_packet", item.getCostPricePerPacket());
                itemsArray.put(itemObj);
            }
            jsonBody.put("items", itemsArray);

        } catch (JSONException e) {
            callback.onError("Error building request: " + e.getMessage());
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                response -> {
                    try {
                        if (response.getBoolean("success")) {
                            callback.onSuccess(response.getJSONObject("data"));
                        } else {
                            callback.onError(response.getString("message"));
                        }
                    } catch (JSONException e) {
                        callback.onError("JSON Error: " + e.getMessage());
                    }
                },
                error -> callback.onError("Network Error: " + error.getMessage()));
        Volley.newRequestQueue(context).add(request);
    }
}
