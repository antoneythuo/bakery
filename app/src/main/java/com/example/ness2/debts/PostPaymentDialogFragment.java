package com.example.ness2.debts;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.DialogFragment;

import com.example.ness.R;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class PostPaymentDialogFragment extends DialogFragment {

    private TextView tvPaymentDate;
    private EditText etAmount;
    private EditText etNotes;
    private Button btnCancel;
    private Button btnPostPayment;

    private int customerId;
    private OnPaymentPostedListener listener;
    private Calendar selectedDate;

    public interface OnPaymentPostedListener {
        void onPaymentPosted(String date, double amount, String notes);
    }

    public static PostPaymentDialogFragment newInstance(int customerId, OnPaymentPostedListener listener) {
        PostPaymentDialogFragment fragment = new PostPaymentDialogFragment();
        fragment.customerId = customerId;
        fragment.listener = listener;
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_post_payment, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvPaymentDate = view.findViewById(R.id.tvPaymentDate);
        etAmount = view.findViewById(R.id.etAmount);
        etNotes = view.findViewById(R.id.etNotes);
        btnCancel = view.findViewById(R.id.btnCancel);
        btnPostPayment = view.findViewById(R.id.btnPostPayment);

        // Initialize with today's date
        selectedDate = Calendar.getInstance();
        updateDateDisplay();

        // Date picker
        tvPaymentDate.setOnClickListener(v -> showDatePicker());

        btnCancel.setOnClickListener(v -> dismiss());

        btnPostPayment.setOnClickListener(v -> postPayment());
    }

    @Override
    public void onStart() {
        super.onStart();
        // Set dialog window size - width 90%, height wrap content
        if (getDialog() != null && getDialog().getWindow() != null) {
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.90);
            getDialog().getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(Calendar.YEAR, year);
                    selectedDate.set(Calendar.MONTH, month);
                    selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    updateDateDisplay();
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void updateDateDisplay() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        tvPaymentDate.setText(sdf.format(selectedDate.getTime()));
    }

    private void postPayment() {
        String dateStr = tvPaymentDate.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        if (dateStr.isEmpty()) {
            Toast.makeText(getContext(), "Please select a date", Toast.LENGTH_SHORT).show();
            return;
        }

        if (amountStr.isEmpty()) {
            Toast.makeText(getContext(), "Please enter an amount", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                Toast.makeText(getContext(), "Amount must be greater than 0", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Invalid amount", Toast.LENGTH_SHORT).show();
            return;
        }

        if (listener != null) {
            listener.onPaymentPosted(dateStr, amount, notes);
        }
        dismiss();
    }
}
