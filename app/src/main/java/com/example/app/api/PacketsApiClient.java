package com.example.app.api;

import android.content.Context;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class PacketsApiClient {

    public interface PacketsResponseListener {
        void onSuccess(JSONObject response);

        void onError(String message);
    }

    public static void getOverview(Context context, final PacketsResponseListener listener) {
        String url = ApiEndpoints.URL_GET_PACKETS_OVERVIEW;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            if (response.getBoolean("success")) {
                                listener.onSuccess(response.getJSONObject("data"));
                            } else {
                                listener.onError(response.getString("message"));
                            }
                        } catch (JSONException e) {
                            listener.onError("JSON Parsing Error: " + e.getMessage());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        listener.onError("Network Error: " + error.getMessage());
                    }
                });

        VolleySingleton.getInstance(context).addToRequestQueue(request);
    }

    public static void addPackets(Context context, int recipeId, int addCount, String userId, String comment,
                                  final PacketsResponseListener listener) {
        String url = ApiEndpoints.URL_ADD_PACKETS;

        Map<String, String> params = new HashMap<>();
        params.put("recipe_id", String.valueOf(recipeId));
        params.put("add_count", String.valueOf(addCount));
        if (userId != null)
            params.put("user_id", String.valueOf(userId));
        if (comment != null)
            params.put("comment", comment);

        JSONObject jsonParams = new JSONObject(params);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jsonParams,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            if (response.getBoolean("success")) {
                                listener.onSuccess(response.getJSONObject("data"));
                            } else {
                                listener.onError(response.getString("message"));
                            }
                        } catch (JSONException e) {
                            listener.onError("JSON Parsing Error: " + e.getMessage());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        listener.onError("Network Error: " + error.getMessage());
                    }
                });

        VolleySingleton.getInstance(context).addToRequestQueue(request);
    }
}
