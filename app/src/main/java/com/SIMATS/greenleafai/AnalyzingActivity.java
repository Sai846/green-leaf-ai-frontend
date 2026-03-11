package com.SIMATS.greenleafai;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AnalyzingActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_analyzing);

        View root = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        View dot1 = findViewById(R.id.dot1);
        View dot2 = findViewById(R.id.dot2);
        View dot3 = findViewById(R.id.dot3);

        if (dot1 != null && dot2 != null && dot3 != null) {
            animateDot(dot1, 0);
            animateDot(dot2, 150);
            animateDot(dot3, 300);
        }

        String imageUriString = getIntent().getStringExtra("IMAGE_URI");
        java.io.File uploadFile = null;

        if (imageUriString != null) {
            android.net.Uri imageUri = android.net.Uri.parse(imageUriString);
            try {
                java.io.InputStream inputStream = getContentResolver().openInputStream(imageUri);
                uploadFile = new java.io.File(getCacheDir(), "upload_leaf.jpg");
                java.io.OutputStream outputStream = new java.io.FileOutputStream(uploadFile);
                byte[] buffer = new byte[1024];
                int bytesRead;
                if (inputStream != null) {
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }
                    inputStream.close();
                }
                outputStream.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (uploadFile == null || !uploadFile.exists()) {
            Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        okhttp3.RequestBody requestFile = okhttp3.RequestBody.create(okhttp3.MediaType.parse("image/jpeg"), uploadFile);
        okhttp3.MultipartBody.Part body = okhttp3.MultipartBody.Part.createFormData("image", "upload_leaf.jpg",
                requestFile);

        // Get user_id from SharedPreferences
        android.content.SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);

        okhttp3.RequestBody userIdBody = null;
        if (userId != -1) {
            userIdBody = okhttp3.RequestBody.create(okhttp3.MediaType.parse("text/plain"), String.valueOf(userId));
        }

        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        retrofit2.Call<DiagnosisResponse> call = apiService.diagnosePlant(body, userIdBody);
        call.enqueue(new retrofit2.Callback<DiagnosisResponse>() {
            @Override
            public void onResponse(retrofit2.Call<DiagnosisResponse> call,
                    retrofit2.Response<DiagnosisResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    DiagnosisResponse parsed = response.body();
                    DiagnosisResponse.DiagnosisData data = parsed.getData();

                    android.content.Intent intent = new android.content.Intent(AnalyzingActivity.this,
                            DiagnosisResultActivity.class);
                    intent.putExtra("DISEASE_NAME", data.getDiseaseName());
                    intent.putExtra("CONFIDENCE", data.getConfidence());
                    if (imageUriString != null) {
                        intent.putExtra("IMAGE_URI", imageUriString);
                    }
                    if (data.getTreatments() != null) {
                        java.util.ArrayList<Treatment> treatmentsList = new java.util.ArrayList<>(data.getTreatments());
                        intent.putExtra("TREATMENTS", treatmentsList);
                    }
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(AnalyzingActivity.this, "API Error: " + response.code(), Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<DiagnosisResponse> call, Throwable t) {
                Toast.makeText(AnalyzingActivity.this, "Network Failure: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void animateDot(View dot, long delay) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(dot, "translationY", 0f, -15f, 0f);
        animator.setDuration(600);
        animator.setRepeatCount(ObjectAnimator.INFINITE);
        animator.setStartDelay(delay);
        animator.start();
    }
}
