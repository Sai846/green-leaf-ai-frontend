package com.SIMATS.greenleafai;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class UploadPlantActivity extends AppCompatActivity {

    private ActivityResultLauncher<String> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_upload_plant);

        View root = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        String cachedUriString = uri.toString();
                        try {
                            java.io.InputStream in = getContentResolver().openInputStream(uri);
                            if (in != null) {
                                java.io.File tempFile = new java.io.File(getCacheDir(), "selected_upload.jpg");
                                java.io.OutputStream out = new java.io.FileOutputStream(tempFile);
                                byte[] buffer = new byte[1024];
                                int len;
                                while ((len = in.read(buffer)) != -1) {
                                    out.write(buffer, 0, len);
                                }
                                in.close();
                                out.close();
                                cachedUriString = android.net.Uri.fromFile(tempFile).toString();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        Intent intent = new Intent(UploadPlantActivity.this, ImagePreviewActivity.class);
                        intent.putExtra("MODE", "UPLOAD");
                        intent.putExtra("IMAGE_URI", cachedUriString);
                        startActivity(intent);
                        finish(); // Optionally finish upload screen
                    }
                });

        LinearLayout btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        View cvUploadAction = findViewById(R.id.cv_upload_action);
        if (cvUploadAction != null) {
            cvUploadAction.setOnClickListener(v -> {
                imagePickerLauncher.launch("image/*");
            });
        }
    }
}
