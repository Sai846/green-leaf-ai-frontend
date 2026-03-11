package com.SIMATS.greenleafai;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class DiagnosisResultActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_diagnosis_result);

        View root = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        LinearLayout btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        android.widget.TextView tvDiseaseName = findViewById(R.id.tv_disease_name);
        android.widget.TextView tvConfidence = findViewById(R.id.tv_confidence);

        android.widget.ImageView ivPlantImage = findViewById(R.id.iv_plant_image);
        LinearLayout llTreatmentsContainer = findViewById(R.id.ll_treatments_container);

        if (getIntent() != null) {
            String diseaseName = getIntent().getStringExtra("DISEASE_NAME");
            float confidence = getIntent().getFloatExtra("CONFIDENCE", 0f);
            String imageUriString = getIntent().getStringExtra("IMAGE_URI");
            java.util.ArrayList<Treatment> treatments = (java.util.ArrayList<Treatment>) getIntent().getSerializableExtra("TREATMENTS");

            if (diseaseName != null && tvDiseaseName != null) {
                tvDiseaseName.setText(diseaseName);
            }

            if (tvConfidence != null) {
                tvConfidence.setText(confidence + "%");
            }

            if (imageUriString != null && ivPlantImage != null) {
                if (imageUriString.startsWith("http")) {
                    // Loading from History (Network URL)
                    com.bumptech.glide.Glide.with(this)
                            .load(imageUriString)
                            .placeholder(android.R.drawable.ic_menu_gallery)
                            .error(android.R.drawable.ic_menu_gallery)
                            .centerCrop()
                            .into(ivPlantImage);
                } else {
                    // Loading from freshly captured camera/gallery cache
                    ivPlantImage.setImageURI(android.net.Uri.parse(imageUriString));
                }
            }

            if (treatments != null && llTreatmentsContainer != null) {
                android.view.LayoutInflater inflater = android.view.LayoutInflater.from(this);
                for (Treatment treatment : treatments) {
                    View treatmentView = inflater.inflate(R.layout.item_treatment, llTreatmentsContainer, false);
                    
                    android.widget.TextView tvTitle = treatmentView.findViewById(R.id.tv_treatment_title);
                    android.widget.TextView tvDesc = treatmentView.findViewById(R.id.tv_treatment_desc);
                    android.widget.ImageView ivIcon = treatmentView.findViewById(R.id.iv_treatment_icon);

                    if (treatment.getTitle() != null) tvTitle.setText(treatment.getTitle());
                    if (treatment.getDescription() != null) tvDesc.setText(treatment.getDescription());

                    // Map icon types to drawable resources
                    if (treatment.getIconType() != null) {
                        switch (treatment.getIconType()) {
                            case "water":
                                ivIcon.setImageResource(R.drawable.ic_water_drop_green);
                                break;
                            case "leaf":
                                ivIcon.setImageResource(R.drawable.ic_leaf_outline_green);
                                break;
                            case "sprout":
                            default:
                                ivIcon.setImageResource(R.drawable.ic_sprout_green);
                                break;
                        }
                    }

                    llTreatmentsContainer.addView(treatmentView);
                }
            }
        }

        View btnSaveHistory = findViewById(R.id.btn_save_history);
        if (btnSaveHistory != null) {
            btnSaveHistory.setOnClickListener(v -> {
                Toast.makeText(this, "Saved to History!", Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }
}
