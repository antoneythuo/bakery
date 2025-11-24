package com.example.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.app.models.PaymentRecord;
import com.example.ness.R;
import java.util.List;

public class PaymentHistoryAdapter extends RecyclerView.Adapter<PaymentHistoryAdapter.PaymentViewHolder> {

    private List<PaymentRecord> paymentList;

    public PaymentHistoryAdapter(List<PaymentRecord> paymentList) {
        this.paymentList = paymentList;
    }

    @NonNull
    @Override
    public PaymentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_payment_history, parent, false);
        return new PaymentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PaymentViewHolder holder, int position) {
        PaymentRecord payment = paymentList.get(position);

        String typeDisplay = payment.getType().equals("SALE") ? "Sale (Paid)" : "Debt Payment";
        holder.tvPaymentType.setText(typeDisplay);
        holder.tvPaymentDate.setText(payment.getDate());
        holder.tvPaymentAmount.setText(String.format("KES %.2f", payment.getAmount()));
    }

    @Override
    public int getItemCount() {
        return paymentList.size();
    }

    static class PaymentViewHolder extends RecyclerView.ViewHolder {
        TextView tvPaymentType, tvPaymentDate, tvPaymentAmount;

        public PaymentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPaymentType = itemView.findViewById(R.id.tvPaymentType);
            tvPaymentDate = itemView.findViewById(R.id.tvPaymentDate);
            tvPaymentAmount = itemView.findViewById(R.id.tvPaymentAmount);
        }
    }
}
