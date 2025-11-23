package com.example.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ness.R;

import java.util.List;

public class AddIngredientAdapter extends RecyclerView.Adapter<AddIngredientAdapter.ViewHolder> {

    private List<RecipeIngredient> ingredientList;

    public AddIngredientAdapter(List<RecipeIngredient> ingredientList) {
        this.ingredientList = ingredientList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_add_ingredient, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder( ViewHolder holder, int position) {
        RecipeIngredient ingredient = ingredientList.get(position);
        holder.tvIngredientName.setText(ingredient.getIngredientName());
        holder.tvQuantity.setText(ingredient.getQuantity() + " " + ingredient.getUnit());
        holder.tvCost.setText(String.format("%.2f KES", ingredient.getQuantity() * ingredient.getCostPerUnit()));

        holder.btnRemove.setOnClickListener(v -> {
            ingredientList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, ingredientList.size());
        });
    }

    @Override
    public int getItemCount() {
        return ingredientList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvIngredientName, tvQuantity, tvCost;
        ImageButton btnRemove;

        public ViewHolder(View itemView) {
            super(itemView);
            tvIngredientName = itemView.findViewById(R.id.tvIngredientName);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvCost = itemView.findViewById(R.id.tvCost);
            btnRemove = itemView.findViewById(R.id.btnRemoveIngredient);
        }
    }
}
