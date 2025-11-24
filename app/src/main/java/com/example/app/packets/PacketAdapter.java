package com.example.app.packets;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.app.packets.models.PacketRecipe;
import com.example.ness.R;

import java.util.List;

public class PacketAdapter extends RecyclerView.Adapter<PacketAdapter.ViewHolder> {

    private List<PacketRecipe> recipes;
    private OnAddPacketsClickListener listener;

    public interface OnAddPacketsClickListener {
        void onAddPacketsClick(PacketRecipe recipe, int position);
    }

    public PacketAdapter(List<PacketRecipe> recipes, OnAddPacketsClickListener listener) {
        this.recipes = recipes;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder( ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_packet_recipe, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder( ViewHolder holder, int position) {
        PacketRecipe recipe = recipes.get(position);
        holder.tvRecipeName.setText(recipe.getName());
        holder.tvPacketsCount.setText(String.valueOf(recipe.getPacketsAvailable()));

        holder.btnAddPackets.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAddPacketsClick(recipe, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    public void updateItem(int position, int newCount) {
        if (position >= 0 && position < recipes.size()) {
            recipes.get(position).setPacketsAvailable(newCount);
            notifyItemChanged(position);
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRecipeName;
        TextView tvPacketsCount;
        ImageButton btnAddPackets;

        public ViewHolder( View itemView) {
            super(itemView);
            tvRecipeName = itemView.findViewById(R.id.tvRecipeName);
            tvPacketsCount = itemView.findViewById(R.id.tvPacketsCount);
            btnAddPackets = itemView.findViewById(R.id.btnAddPackets);
        }
    }
}
