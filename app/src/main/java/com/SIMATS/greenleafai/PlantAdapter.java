package com.SIMATS.greenleafai;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class PlantAdapter extends RecyclerView.Adapter<PlantAdapter.PlantViewHolder> {

    private List<PlantModel> plantList = new ArrayList<>();
    private boolean showActions;

    // Interface for action clicks like edit/delete/view details
    public interface OnPlantActionListener {
        void onPlantClick(PlantModel plant);

        void onEditClick(PlantModel plant);

        void onDeleteClick(PlantModel plant);
    }

    private OnPlantActionListener listener;

    public void setOnPlantActionListener(OnPlantActionListener listener) {
        this.listener = listener;
    }

    public void setPlants(List<PlantModel> plants, boolean showActions) {
        this.plantList = plants;
        this.showActions = showActions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PlantViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_plant_card, parent, false);
        return new PlantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlantViewHolder holder, int position) {
        PlantModel plant = plantList.get(position);
        holder.bind(plant, showActions, listener);
    }

    @Override
    public int getItemCount() {
        return plantList.size();
    }

    static class PlantViewHolder extends RecyclerView.ViewHolder {
        TextView tvPlantName, tvPlantLocation, tvHealthStatus, tvDateAdded;
        ImageView ivPlantImage;
        View vHealthIndicator;
        LinearLayout llActions;
        ImageView ivEdit, ivDelete;

        public PlantViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPlantName = itemView.findViewById(R.id.tv_plant_name);
            tvPlantLocation = itemView.findViewById(R.id.tv_plant_location);
            tvHealthStatus = itemView.findViewById(R.id.tv_health_status);
            tvDateAdded = itemView.findViewById(R.id.tv_date_added);
            ivPlantImage = itemView.findViewById(R.id.iv_plant_image);
            vHealthIndicator = itemView.findViewById(R.id.v_health_indicator);
            llActions = itemView.findViewById(R.id.ll_actions);
            ivEdit = itemView.findViewById(R.id.iv_edit);
            ivDelete = itemView.findViewById(R.id.iv_delete);
        }

        public void bind(PlantModel plant, boolean showActions, OnPlantActionListener listener) {
            tvPlantName.setText(plant.getName());
            tvPlantLocation.setText(plant.getLocation() + " • " + plant.getSpecies());
            tvHealthStatus.setText(plant.getHealthStatus());
            tvDateAdded.setText("Added: " + plant.getDateAdded());

            // Simple status color check
            if (plant.getHealthStatus().equalsIgnoreCase("warning")) {
                vHealthIndicator.setBackgroundColor(Color.parseColor("#FF9800"));
            } else if (plant.getHealthStatus().equalsIgnoreCase("sick")) {
                vHealthIndicator.setBackgroundColor(Color.parseColor("#F44336"));
            } else {
                vHealthIndicator.setBackgroundColor(Color.parseColor("#4CAF50")); // Default healthy color
            }

            // Load image using Glide
            String imageUrl = plant.getImageUrl();
            if (imageUrl != null && !imageUrl.isEmpty()) {
                // Remove backslashes if backend sends Windows paths (e.g. "uploads\image.jpg")
                imageUrl = imageUrl.replace("\\", "/");

                if (!imageUrl.startsWith("http")) {
                    if (imageUrl.startsWith("/")) {
                        imageUrl = RetrofitClient.BASE_URL + imageUrl;
                    } else {
                        imageUrl = RetrofitClient.BASE_URL + "/" + imageUrl;
                    }
                }

                com.bumptech.glide.Glide.with(itemView.getContext())
                        .load(imageUrl)
                        .centerCrop()
                        .into(ivPlantImage);
            } else {
                ivPlantImage.setImageResource(R.drawable.ic_leaf_outline_green); // Optional placeholder fallback
            }

            // Click listener for the whole card to open details
            itemView.setOnClickListener(v -> {
                if (listener != null)
                    listener.onPlantClick(plant);
            });

            if (showActions) {
                llActions.setVisibility(View.VISIBLE);

                ivEdit.setOnClickListener(v -> {
                    if (listener != null)
                        listener.onEditClick(plant);
                });

                ivDelete.setOnClickListener(v -> {
                    if (listener != null)
                        listener.onDeleteClick(plant);
                });
            } else {
                llActions.setVisibility(View.GONE);
            }
        }
    }
}
