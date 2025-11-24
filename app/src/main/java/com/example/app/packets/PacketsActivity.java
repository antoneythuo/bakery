package com.example.app.packets;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.app.api.PacketsApiClient;
import com.example.app.packets.models.PacketRecipe;
import com.example.ness.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class PacketsActivity extends AppCompatActivity
        implements PacketAdapter.OnAddPacketsClickListener, AddPacketsDialogFragment.OnPacketsAddedListener {

    private TextView tvTotalPackets;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefreshLayout;
    private PacketAdapter adapter;
    private List<PacketRecipe> recipeList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_packets);

        tvTotalPackets = findViewById(R.id.tvTotalPackets);
        recyclerView = findViewById(R.id.recyclerViewPackets);
        progressBar = findViewById(R.id.progressBar);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);

        recipeList = new ArrayList<>();
        adapter = new PacketAdapter(recipeList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        swipeRefreshLayout.setOnRefreshListener(this::loadData);

        loadData();
    }

    private void loadData() {
        progressBar.setVisibility(View.VISIBLE);
        PacketsApiClient.getOverview(this, new PacketsApiClient.PacketsResponseListener() {
            @Override
            public void onSuccess(JSONObject data) {
                progressBar.setVisibility(View.GONE);
                swipeRefreshLayout.setRefreshing(false);
                try {
                    int totalPackets = data.getInt("total_packets");
                    tvTotalPackets.setText(String.valueOf(totalPackets));

                    JSONArray recipesArray = data.getJSONArray("recipes");
                    recipeList.clear();
                    for (int i = 0; i < recipesArray.length(); i++) {
                        JSONObject obj = recipesArray.getJSONObject(i);
                        recipeList.add(new PacketRecipe(
                                obj.getInt("recipe_id"),
                                obj.getString("name"),
                                obj.getInt("packets_available")));
                    }
                    adapter.notifyDataSetChanged();

                } catch (JSONException e) {
                    Toast.makeText(PacketsActivity.this, "Error parsing data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                swipeRefreshLayout.setRefreshing(false);
                Toast.makeText(PacketsActivity.this, "Error: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onAddPacketsClick(PacketRecipe recipe, int position) {
        AddPacketsDialogFragment dialog = AddPacketsDialogFragment.newInstance(recipe, position);
        dialog.setListener(this);
        dialog.show(getSupportFragmentManager(), "AddPacketsDialog");
    }

    @Override
    public void onPacketsAdded(int position, int newCount, int totalPackets) {
        adapter.updateItem(position, newCount);
        tvTotalPackets.setText(String.valueOf(totalPackets));
        Toast.makeText(this, "Packets added successfully", Toast.LENGTH_SHORT).show();
    }
}
