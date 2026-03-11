package com.SIMATS.greenleafai;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ImagePreviewActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_image_preview);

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

        View btnClose = findViewById(R.id.btn_close_preview);
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> finish());
        }

        View btnChooseAnother = findViewById(R.id.btn_choose_another);
        if (btnChooseAnother != null) {
            btnChooseAnother.setOnClickListener(v -> finish());
        }

        String imageUriString = getIntent().getStringExtra("IMAGE_URI");
        android.widget.ImageView ivPreview = findViewById(R.id.iv_preview);
        if (imageUriString != null && ivPreview != null) {
            ivPreview.setImageURI(android.net.Uri.parse(imageUriString));
        }

        View btnAnalyze = findViewById(R.id.btn_analyze);
        if (btnAnalyze != null) {
            btnAnalyze.setOnClickListener(v -> {
                Intent intent = new Intent(ImagePreviewActivity.this, AnalyzingActivity.class);
                if (imageUriString != null) {
                    intent.putExtra("IMAGE_URI", imageUriString);
                }
                startActivity(intent);
            });
        }

        TextView tvTitle = findViewById(R.id.tv_title);
        TextView tvSubtitle = findViewById(R.id.tv_subtitle);

        String mode = getIntent().getStringExtra("MODE");
        if ("SCAN".equals(mode)) {
            tvTitle.setText("Scan Image 🌿");
            tvSubtitle.setText("Select an image from your gallery");
        } else {
            tvTitle.setText("Upload Plant Image 🌿");
            tvSubtitle.setText("Select an image from your gallery");
        }
    }
}
