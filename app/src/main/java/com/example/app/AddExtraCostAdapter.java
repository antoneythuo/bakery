package com.example.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ness.R;

import java.util.List;

public class AddExtraCostAdapter extends RecyclerView.Adapter<AddExtraCostAdapter.ViewHolder> {

    private List<RecipeExtraCost> costList;

    public AddExtraCostAdapter(List<RecipeExtraCost> costList) {
        this.costList = costList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_add_extra_cost, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        RecipeExtraCost cost = costList.get(position);
        holder.tvCostName.setText(cost.getCostName());
        holder.tvCostAmount.setText(String.format("%.2f KES", cost.getCostAmount()));

        holder.btnRemove.setOnClickListener(v -> {
            costList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, costList.size());
        });
    }

    @Override
    public int getItemCount() {
        return costList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCostName, tvCostAmount;
        ImageButton btnRemove;

        public ViewHolder(View itemView) {
            super(itemView);
            tvCostName = itemView.findViewById(R.id.tvCostName);
            tvCostAmount = itemView.findViewById(R.id.tvCostAmount);
            btnRemove = itemView.findViewById(R.id.btnRemoveCost);
        }
    }
}
