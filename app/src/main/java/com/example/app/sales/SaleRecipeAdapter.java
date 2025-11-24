package com.example.app.sales;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.app.models.SaleEntry;
import com.example.ness.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.List;
import java.util.Locale;

public class SaleRecipeAdapter extends RecyclerView.Adapter<SaleRecipeAdapter.ViewHolder> {

    private List<SaleEntry> saleEntries;
    private OnSaleItemChangeListener listener;

    public interface OnSaleItemChangeListener {
        void onItemChanged();

        void onItemRemoved(int position);
    }

    public SaleRecipeAdapter(List<SaleEntry> saleEntries, OnSaleItemChangeListener listener) {
        this.saleEntries = saleEntries;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sale_recipe_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SaleEntry entry = saleEntries.get(position);
        holder.bind(entry, position);
    }

    @Override
    public int getItemCount() {
        return saleEntries.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRecipeName, tvPacketsAvailable, tvCostPrice, tvSellingPrice, tvLineTotal, tvLineProfit;
        TextInputEditText etPacketsSold;
        TextInputLayout tilPacketsSold;
        ImageButton btnRemoveRow;
        TextWatcher textWatcher;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRecipeName = itemView.findViewById(R.id.tvRecipeName);
            tvPacketsAvailable = itemView.findViewById(R.id.tvPacketsAvailable);
            tvCostPrice = itemView.findViewById(R.id.tvCostPrice);
            tvSellingPrice = itemView.findViewById(R.id.tvSellingPrice);
            tvLineTotal = itemView.findViewById(R.id.tvLineTotal);
            tvLineProfit = itemView.findViewById(R.id.tvLineProfit);
            etPacketsSold = itemView.findViewById(R.id.etPacketsSold);
            tilPacketsSold = itemView.findViewById(R.id.tilPacketsSold);
            btnRemoveRow = itemView.findViewById(R.id.btnRemoveRow);
        }

        public void bind(SaleEntry entry, int position) {
            tvRecipeName.setText(entry.getRecipe().getName());
            tvPacketsAvailable
                    .setText(String.format(Locale.getDefault(), "Avail: %d", entry.getRecipe().getPacketsAvailable()));
            tvCostPrice.setText(String.format(Locale.getDefault(), "Cost: %.2f", entry.getCostPricePerPacket()));
            tvSellingPrice.setText(String.format(Locale.getDefault(), "%.2f", entry.getSellingPricePerPacket()));

            // Remove previous watcher to avoid infinite loops or wrong updates
            if (textWatcher != null) {
                etPacketsSold.removeTextChangedListener(textWatcher);
            }

            etPacketsSold.setText(String.valueOf(entry.getPacketsSold()));

            updateCalculations(entry);

            textWatcher = new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    try {
                        int qty = s.toString().isEmpty() ? 0 : Integer.parseInt(s.toString());
                        entry.setPacketsSold(qty);
                        updateCalculations(entry);
                        if (listener != null)
                            listener.onItemChanged();
                    } catch (NumberFormatException e) {
                        // Ignore invalid input
                    }
                }
            };
            etPacketsSold.addTextChangedListener(textWatcher);

            btnRemoveRow.setOnClickListener(v -> {
                if (listener != null)
                    listener.onItemRemoved(getAdapterPosition());
            });
        }

        private void updateCalculations(SaleEntry entry) {
            tvLineTotal.setText(String.format(Locale.getDefault(), "Total: %.2f", entry.getLineTotal()));
            tvLineProfit.setText(String.format(Locale.getDefault(), "Profit: %.2f", entry.getLineProfit()));

            if (entry.getPacketsSold() > entry.getRecipe().getPacketsAvailable()) {
                tilPacketsSold.setError("Not enough stock");
            } else {
                tilPacketsSold.setError(null);
            }
        }
    }
}
