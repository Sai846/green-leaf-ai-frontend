package com.SIMATS.greenleafai;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;

public class PlantDetailsActivity extends AppCompatActivity {

    private ImageView ivPlantHeaderBg, ivScanThumb;
    private TextView tvHeaderName, tvHeaderLocation;
    private TextView tvScanStatus, tvInfoType, tvInfoLocation, tvInfoAdded;
    private Button btnScanAgain;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plant_details);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        ivPlantHeaderBg = findViewById(R.id.iv_plant_header_bg);
        ivScanThumb = findViewById(R.id.iv_scan_thumb);
        tvHeaderName = findViewById(R.id.tv_header_name);
        tvHeaderLocation = findViewById(R.id.tv_header_location);
        tvScanStatus = findViewById(R.id.tv_scan_status);
        tvInfoType = findViewById(R.id.tv_info_type);
        tvInfoLocation = findViewById(R.id.tv_info_location);
        tvInfoAdded = findViewById(R.id.tv_info_added);
        btnScanAgain = findViewById(R.id.btn_scan_again);

        // Get plant details from intent
        Intent intent = getIntent();
        if (intent != null) {
            String name = intent.getStringExtra("PLANT_NAME");
            String location = intent.getStringExtra("PLANT_LOCATION");
            String species = intent.getStringExtra("PLANT_SPECIES");
            String healthStatus = intent.getStringExtra("PLANT_HEALTH");
            String dateAdded = intent.getStringExtra("PLANT_DATE");
            String imageUrl = intent.getStringExtra("PLANT_IMAGE_URL");

            // Populate Views
            tvHeaderName.setText(name != null ? name : "Unknown Plant");
            tvHeaderLocation.setText(location != null ? location : "Unknown Location");
            tvInfoLocation.setText(location != null ? location : "N/A");
            tvInfoType.setText(species != null ? species : "Unknown Species");
            tvInfoAdded.setText(dateAdded != null ? dateAdded : "Unknown Date");
            tvScanStatus.setText(healthStatus != null ? healthStatus : "Unknown");

            // Load Image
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

                Glide.with(this)
                        .load(imageUrl)
                        .centerCrop()
                        .into(ivPlantHeaderBg);

                Glide.with(this)
                        .load(imageUrl)
                        .centerCrop()
                        .into(ivScanThumb);
            }
        }

        btnScanAgain.setOnClickListener(v -> {
            startActivity(new Intent(PlantDetailsActivity.this, ScanPlantActivity.class));
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
