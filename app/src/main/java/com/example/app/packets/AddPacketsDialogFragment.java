package com.example.app.packets;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.fragment.app.DialogFragment;
import com.example.app.api.PacketsApiClient;
import com.example.app.packets.models.PacketRecipe;
import com.example.app.utils.SharedPrefManager;
import com.example.ness.R;
import com.google.android.material.textfield.TextInputEditText;
import org.json.JSONException;
import org.json.JSONObject;

public class AddPacketsDialogFragment extends DialogFragment {

    private static final String ARG_RECIPE_ID = "recipe_id";
    private static final String ARG_RECIPE_NAME = "recipe_name";
    private static final String ARG_POSITION = "position";

    private int recipeId;
    private String recipeName;
    private int position;
    private OnPacketsAddedListener listener;

    public interface OnPacketsAddedListener {
        void onPacketsAdded(int position, int newCount, int totalPackets);
    }

    public static AddPacketsDialogFragment newInstance(PacketRecipe recipe, int position) {
        AddPacketsDialogFragment fragment = new AddPacketsDialogFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_RECIPE_ID, recipe.getRecipeId());
        args.putString(ARG_RECIPE_NAME, recipe.getName());
        args.putInt(ARG_POSITION, position);
        fragment.setArguments(args);
        return fragment;
    }

    public void setListener(OnPacketsAddedListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate( Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            recipeId = getArguments().getInt(ARG_RECIPE_ID);
            recipeName = getArguments().getString(ARG_RECIPE_NAME);
            position = getArguments().getInt(ARG_POSITION);
        }
    }

    @Override
    public Dialog onCreateDialog( Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_packets, null);

        TextInputEditText etPacketCount = view.findViewById(R.id.etPacketCount);
        TextInputEditText etComment = view.findViewById(R.id.etComment);
        Button btnCancel = view.findViewById(R.id.btnCancel);
        Button btnAdd = view.findViewById(R.id.btnAdd);

        builder.setView(view);
        AlertDialog dialog = builder.create();

        btnCancel.setOnClickListener(v -> dismiss());

        btnAdd.setOnClickListener(v -> {
            String countStr = etPacketCount.getText().toString().trim();
            if (countStr.isEmpty()) {
                etPacketCount.setError("Required");
                return;
            }

            int count;
            try {
                count = Integer.parseInt(countStr);
                if (count <= 0) {
                    etPacketCount.setError("Must be > 0");
                    return;
                }
            } catch (NumberFormatException e) {
                etPacketCount.setError("Invalid number");
                return;
            }

            String comment = etComment.getText().toString().trim();
            String userId = SharedPrefManager.getInstance(requireContext()).getUserName(); // Assuming this exists

            btnAdd.setEnabled(false); // Prevent double clicks

            PacketsApiClient.addPackets(requireContext(), recipeId, count, userId, comment,
                    new PacketsApiClient.PacketsResponseListener() {
                        @Override
                        public void onSuccess(JSONObject data) {
                            try {
                                int newCount = data.getInt("packets_available");
                                int totalPackets = data.getInt("total_packets");

                                if (listener != null) {
                                    listener.onPacketsAdded(position, newCount, totalPackets);
                                }
                                dismiss();
                            } catch (JSONException e) {
                                Toast.makeText(getContext(), "Error parsing response", Toast.LENGTH_SHORT).show();
                                btnAdd.setEnabled(true);
                            }
                        }

                        @Override
                        public void onError(String message) {
                            Toast.makeText(getContext(), "Error: " + message, Toast.LENGTH_SHORT).show();
                            btnAdd.setEnabled(true);
                        }
                    });
        });

        return dialog;
    }
}
