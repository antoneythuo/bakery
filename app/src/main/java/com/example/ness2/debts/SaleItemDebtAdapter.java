package com.example.ness2.debts;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ness.R;
import com.example.ness2.debts.models.SaleItemDebt;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SaleItemDebtAdapter extends RecyclerView.Adapter<SaleItemDebtAdapter.ViewHolder> {

    private List<SaleItemDebt> debts;
    private OnDeleteClickListener deleteClickListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(SaleItemDebt debt);
    }

    public SaleItemDebtAdapter() {
        this.debts = new ArrayList<>();
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.deleteClickListener = listener;
    }

    public void setDebts(List<SaleItemDebt> debts) {
        this.debts = debts;
        notifyDataSetChanged();
    }

    public void updateDebt(int saleItemId, double newAmountPaid, double newRemainingDue) {
        for (int i = 0; i < debts.size(); i++) {
            SaleItemDebt debt = debts.get(i);
            if (debt.getSaleItemId() == saleItemId) {
                debt.setAmountPaid(newAmountPaid);
                debt.setRemainingDue(newRemainingDue);

                // If fully paid, remove from list
                if (newRemainingDue <= 0.01) {
                    debts.remove(i);
                    notifyItemRemoved(i);
                } else {
                    notifyItemChanged(i);
                }
                break;
            }
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sale_item_debt, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        SaleItemDebt debt = debts.get(position);

        holder.tvRecipeName.setText(debt.getRecipeName());
        holder.tvSaleDate.setText(debt.getSaleDate());
        holder.tvPacketsSold.setText(String.format(Locale.getDefault(), "Packets: %d", debt.getPacketsSold()));
        holder.tvLineTotal.setText(String.format(Locale.getDefault(), "Total: KES %.2f", debt.getLineTotal()));
        holder.tvAmountPaid.setText(String.format(Locale.getDefault(), "Paid: KES %.2f", debt.getAmountPaid()));
        holder.tvRemainingDue
                .setText(String.format(Locale.getDefault(), "Remaining: KES %.2f", debt.getRemainingDue()));

        // Show notes if available
        if (debt.getNotes() != null && !debt.getNotes().isEmpty()) {
            holder.tvNotes.setVisibility(View.VISIBLE);
            holder.tvNotes.setText("Notes: " + debt.getNotes());
        } else {
            holder.tvNotes.setVisibility(View.GONE);
        }

        // Set delete button click listener
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteClickListener != null) {
                deleteClickListener.onDeleteClick(debt);
            }
        });
    }

    @Override
    public int getItemCount() {
        return debts.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRecipeName;
        TextView tvSaleDate;
        TextView tvPacketsSold;
        TextView tvLineTotal;
        TextView tvAmountPaid;
        TextView tvRemainingDue;
        TextView tvNotes;
        android.widget.ImageButton btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            tvRecipeName = itemView.findViewById(R.id.tvRecipeName);
            tvSaleDate = itemView.findViewById(R.id.tvSaleDate);
            tvPacketsSold = itemView.findViewById(R.id.tvPacketsSold);
            tvLineTotal = itemView.findViewById(R.id.tvLineTotal);
            tvAmountPaid = itemView.findViewById(R.id.tvAmountPaid);
            tvRemainingDue = itemView.findViewById(R.id.tvRemainingDue);
            tvNotes = itemView.findViewById(R.id.tvNotes);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
