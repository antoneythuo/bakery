package com.example.app;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ness.R;
import java.util.List;

public class RecipeExtraCostAdapter extends RecyclerView.Adapter<RecipeExtraCostAdapter.ViewHolder> {

    private List<RecipeExtraCost> costList;
    private OnCostChangeListener listener;

    public interface OnCostChangeListener {
        void onCostChanged();

        void onCostRemoved(int position);
    }

    public RecipeExtraCostAdapter(List<RecipeExtraCost> costList, OnCostChangeListener listener) {
        this.costList = costList;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_editable_extra_cost, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        RecipeExtraCost cost = costList.get(position);

        holder.etCostName.removeTextChangedListener(holder.nameWatcher);
        holder.etCostAmount.removeTextChangedListener(holder.amountWatcher);

        holder.etCostName.setText(cost.getCostName());
        holder.etCostAmount.setText(String.valueOf(cost.getCostAmount()));

        holder.nameWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                cost.setCostName(s.toString());
            }
        };
        holder.etCostName.addTextChangedListener(holder.nameWatcher);

        holder.amountWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                try {
                    double amount = Double.parseDouble(s.toString());
                    cost.setCostAmount(amount);
                    listener.onCostChanged();
                } catch (NumberFormatException e) {
                    cost.setCostAmount(0);
                }
            }
        };
        holder.etCostAmount.addTextChangedListener(holder.amountWatcher);

        holder.btnRemove.setOnClickListener(v -> listener.onCostRemoved(holder.getAdapterPosition()));
    }

    @Override
    public int getItemCount() {
        return costList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        EditText etCostName, etCostAmount;
        ImageButton btnRemove;
        TextWatcher nameWatcher, amountWatcher;

        public ViewHolder(View itemView) {
            super(itemView);
            etCostName = itemView.findViewById(R.id.etCostName);
            etCostAmount = itemView.findViewById(R.id.etCostAmount);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }
    }
}
