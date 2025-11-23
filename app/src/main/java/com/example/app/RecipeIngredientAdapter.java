package com.example.app;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ness.R;
import java.util.List;

public class RecipeIngredientAdapter extends RecyclerView.Adapter<RecipeIngredientAdapter.ViewHolder> {

    private List<RecipeIngredient> ingredientList;
    private OnIngredientChangeListener listener;

    public interface OnIngredientChangeListener {
        void onIngredientChanged();

        void onIngredientRemoved(int position);
    }

    public RecipeIngredientAdapter(List<RecipeIngredient> ingredientList, OnIngredientChangeListener listener) {
        this.ingredientList = ingredientList;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_editable_ingredient, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        RecipeIngredient ingredient = ingredientList.get(position);

        // Remove listeners before setting text to avoid infinite loops
        holder.etQuantity.removeTextChangedListener(holder.quantityWatcher);
        holder.etCostPerUnit.removeTextChangedListener(holder.costWatcher);

        holder.tvIngredientName.setText(ingredient.getIngredientName());
        holder.etQuantity.setText(String.valueOf(ingredient.getQuantity()));
     //   holder.tvUnit.setText(ingredient.getUnit());
        holder.tvBaseUnit.setText(ingredient.getBaseUnit() != null ? ingredient.getBaseUnit() : ingredient.getUnit());
        holder.etCostPerUnit.setText(String.valueOf(ingredient.getCostPerUnit()));

        // Calculate subtotal for display
        double subtotal = ingredient.getQuantity() * ingredient.getCostPerUnit();
        // Handle unit conversion if necessary (e.g. g -> kg)
        if (ingredient.getUnit().equalsIgnoreCase("g") || ingredient.getUnit().equalsIgnoreCase("ml")) {
            subtotal = (ingredient.getQuantity() / 1000.0) * ingredient.getCostPerUnit();
        }
        holder.tvSubtotal.setText(String.format("%.2f", subtotal));

        // Add listeners back
        holder.quantityWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                try {
                    double qty = Double.parseDouble(s.toString());
                    ingredient.setQuantity(qty);
                    listener.onIngredientChanged();
                } catch (NumberFormatException e) {
                    ingredient.setQuantity(0);
                }
            }
        };
        holder.etQuantity.addTextChangedListener(holder.quantityWatcher);

        holder.costWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                try {
                    double cost = Double.parseDouble(s.toString());
                    ingredient.setCostPerUnit(cost);
                    listener.onIngredientChanged();
                } catch (NumberFormatException e) {
                    ingredient.setCostPerUnit(0);
                }
            }
        };
        holder.etCostPerUnit.addTextChangedListener(holder.costWatcher);

        holder.btnRemove.setOnClickListener(v -> listener.onIngredientRemoved(holder.getAdapterPosition()));
    }

    @Override
    public int getItemCount() {
        return ingredientList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvIngredientName, tvUnit, tvBaseUnit, tvSubtotal;
        EditText etQuantity, etCostPerUnit;
        ImageButton btnRemove;
        TextWatcher quantityWatcher, costWatcher;

        public ViewHolder(View itemView) {
            super(itemView);
            tvIngredientName = itemView.findViewById(R.id.tvIngredientName);
            //tvUnit = itemView.findViewById(R.id.tvUnit);
            tvBaseUnit = itemView.findViewById(R.id.tvBaseUnit);
            tvSubtotal = itemView.findViewById(R.id.tvSubtotal);
            etQuantity = itemView.findViewById(R.id.etQuantity);
            etCostPerUnit = itemView.findViewById(R.id.etCostPerUnit);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }
    }
}
