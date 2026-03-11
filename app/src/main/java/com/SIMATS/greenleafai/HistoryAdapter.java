package com.SIMATS.greenleafai;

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

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private List<HistoryModel> historyList = new ArrayList<>();

    public void setHistoryList(List<HistoryModel> list) {
        this.historyList = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history_card, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        HistoryModel model = historyList.get(position);
        holder.bind(model);
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvDiagnosisName, tvDate, tvStatusText;
        ImageView ivPlantImage, ivStatusIcon;
        LinearLayout llStatusPill;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDiagnosisName = itemView.findViewById(R.id.tv_diagnosis_name);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvStatusText = itemView.findViewById(R.id.tv_status_text);
            ivPlantImage = itemView.findViewById(R.id.iv_plant_image);
            ivStatusIcon = itemView.findViewById(R.id.iv_status_icon);
            llStatusPill = itemView.findViewById(R.id.ll_status_pill);
        }

        public void bind(HistoryModel model) {
            tvDiagnosisName.setText(model.getDiagnosisName());
            tvDate.setText(model.getDate());
            tvStatusText.setText(model.getStatus());

            if (model.getStatus().equalsIgnoreCase("Healthy")) {
                llStatusPill.setBackgroundResource(R.drawable.bg_pill_healthy);
                ivStatusIcon.setImageResource(R.drawable.ic_check_circle);
            } else {
                llStatusPill.setBackgroundResource(R.drawable.bg_pill_warning);
                ivStatusIcon.setImageResource(R.drawable.ic_warning_outline);
            }

            // Load image using Glide
            if (model.getImageUrl() != null && !model.getImageUrl().isEmpty()) {
                String fullImageUrl = RetrofitClient.BASE_URL + "/" + model.getImageUrl();
                com.bumptech.glide.Glide.with(itemView.getContext())
                        .load(fullImageUrl)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_gallery)
                        .centerCrop()
                        .into(ivPlantImage);
            }

            itemView.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(itemView.getContext(), DiagnosisResultActivity.class);
                intent.putExtra("DISEASE_NAME", model.getDiagnosisName());
                intent.putExtra("CONFIDENCE", model.getConfidence());
                
                // Construct the full URL for the image
                String fullImageUrl = "";
                if (model.getImageUrl() != null && !model.getImageUrl().isEmpty()) {
                    fullImageUrl = RetrofitClient.BASE_URL + "/" + model.getImageUrl();
                }
                intent.putExtra("IMAGE_URI", fullImageUrl);
                
                // Pass treatments
                if (model.getTreatments() != null) {
                    intent.putExtra("TREATMENTS", new java.util.ArrayList<>(model.getTreatments()));
                }
                
                itemView.getContext().startActivity(intent);
            });
        }
    }
}
