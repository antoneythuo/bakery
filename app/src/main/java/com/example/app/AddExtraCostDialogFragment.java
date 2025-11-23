package com.example.app;

import android.app.Dialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import com.example.ness.R;

public class AddExtraCostDialogFragment extends DialogFragment {

    private EditText etCostName, etCostAmount;
    private Button btnAdd, btnCancel;
    private OnCostAddedListener listener;

    public interface OnCostAddedListener {
        void onCostAdded(RecipeExtraCost cost);
    }

    public void setListener(OnCostAddedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_extra_cost, null);

        etCostName = view.findViewById(R.id.etCostName);
        etCostAmount = view.findViewById(R.id.etCostAmount);
        btnAdd = view.findViewById(R.id.btnAdd);
        btnCancel = view.findViewById(R.id.btnCancel);

        btnAdd.setOnClickListener(v -> addCost());
        btnCancel.setOnClickListener(v -> dismiss());

        builder.setView(view);
        return builder.create();
    }

    private void addCost() {
        String name = etCostName.getText().toString();
        String amountStr = etCostAmount.getText().toString();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(amountStr)) {
            Toast.makeText(getContext(), "Please enter all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            RecipeExtraCost cost = new RecipeExtraCost(name, amount);
            if (listener != null) {
                listener.onCostAdded(cost);
            }
            dismiss();
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Invalid amount", Toast.LENGTH_SHORT).show();
        }
    }
}
