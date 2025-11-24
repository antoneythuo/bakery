package com.example.ness2.reports;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ness.R;
import com.example.ness2.reports.models.SaleReportItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReportSaleAdapter extends RecyclerView.Adapter<ReportSaleAdapter.ViewHolder> {

    private List<SaleReportItem> salesList;
    private OnDeleteClickListener deleteClickListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(SaleReportItem item);
    }

    public ReportSaleAdapter() {
        this.salesList = new ArrayList<>();
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.deleteClickListener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_report_sale, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        SaleReportItem item = salesList.get(position);

        holder.tvRecipeName.setText(item.getRecipeName());
        holder.tvCustomerName.setText(item.getCustomerName());
        holder.tvSaleDate.setText(item.getSaleDate());
        holder.tvPacketsSold.setText(String.valueOf(item.getPacketsSold()));
        holder.tvSellingPrice.setText(String.format(Locale.getDefault(), "KES %.2f", item.getSellingPrice()));
        holder.tvCostPrice.setText(String.format(Locale.getDefault(), "KES %.2f", item.getCostPrice()));
        holder.tvProfitPerPacket.setText(String.format(Locale.getDefault(), "KES %.2f", item.getProfitPerPacket()));
        holder.tvLineTotal.setText(String.format(Locale.getDefault(), "KES %.2f", item.getLineTotal()));
        holder.tvLineProfit.setText(String.format(Locale.getDefault(), "KES %.2f", item.getLineProfit()));

        // Set delete button click listener
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteClickListener != null) {
                deleteClickListener.onDeleteClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return salesList.size();
    }

    public void setSalesList(List<SaleReportItem> salesList) {
        this.salesList = salesList;
        notifyDataSetChanged();
    }

    public void clearSales() {
        this.salesList.clear();
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRecipeName;
        TextView tvCustomerName;
        TextView tvSaleDate;
        TextView tvPacketsSold;
        TextView tvSellingPrice;
        TextView tvCostPrice;
        TextView tvProfitPerPacket;
        TextView tvLineTotal;
        TextView tvLineProfit;
        android.widget.ImageButton btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            tvRecipeName = itemView.findViewById(R.id.tvRecipeName);
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            tvSaleDate = itemView.findViewById(R.id.tvSaleDate);
            tvPacketsSold = itemView.findViewById(R.id.tvPacketsSold);
            tvSellingPrice = itemView.findViewById(R.id.tvSellingPrice);
            tvCostPrice = itemView.findViewById(R.id.tvCostPrice);
            tvProfitPerPacket = itemView.findViewById(R.id.tvProfitPerPacket);
            tvLineTotal = itemView.findViewById(R.id.tvLineTotal);
            tvLineProfit = itemView.findViewById(R.id.tvLineProfit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
