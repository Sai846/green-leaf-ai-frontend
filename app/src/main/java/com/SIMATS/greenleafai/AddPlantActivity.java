package com.SIMATS.greenleafai;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

import android.content.Context;
import android.content.SharedPreferences;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AddPlantActivity extends AppCompatActivity {

    private ActivityResultLauncher<String> imagePickerLauncher;
    private Uri selectedImageUri;
    private boolean isEditMode = false;
    private int editPlantId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_plant);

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
                        selectedImageUri = uri;
                        ImageView ivSelectedImage = findViewById(R.id.iv_selected_image);
                        View placeholder = findViewById(R.id.ll_upload_placeholder);
                        if (ivSelectedImage != null && placeholder != null) {
                            ivSelectedImage.setImageURI(uri);
                            ivSelectedImage.setVisibility(View.VISIBLE);
                            placeholder.setVisibility(View.GONE);
                        }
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

        // Setup Location Spinner
        Spinner spinnerLocation = findViewById(R.id.spinner_location);
        if (spinnerLocation != null) {
            ArrayAdapter<CharSequence> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                    new String[] { "Terrace", "Balcony", "Indoor", "Garden" });
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerLocation.setAdapter(adapter);
        }

        // Setup Date Picker
        TextView tvDateAdded = findViewById(R.id.tv_date_added);
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
        if (tvDateAdded != null) {
            tvDateAdded.setText(dateFormat.format(calendar.getTime()));
            tvDateAdded.setOnClickListener(v -> {
                new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    tvDateAdded.setText(dateFormat.format(calendar.getTime()));
                }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
                        .show();
            });
        }

        View cvUploadImage = findViewById(R.id.cv_upload_image);
        if (cvUploadImage != null) {
            cvUploadImage.setOnClickListener(v -> {
                imagePickerLauncher.launch("image/*");
            });
        }

        View btnSavePlant = findViewById(R.id.btn_save_plant);

        // Check if we are in Edit Mode
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("PLANT_ID")) {
            isEditMode = true;
            editPlantId = intent.getIntExtra("PLANT_ID", -1);

            String plantNameExtra = intent.getStringExtra("PLANT_NAME");
            if (plantNameExtra != null) {
                ((android.widget.EditText) findViewById(R.id.et_plant_name)).setText(plantNameExtra);
            }

            String plantLocationExtra = intent.getStringExtra("PLANT_LOCATION");
            if (plantLocationExtra != null && spinnerLocation != null) {
                ArrayAdapter adapterInstance = (ArrayAdapter) spinnerLocation.getAdapter();
                if (adapterInstance != null) {
                    for (int i = 0; i < adapterInstance.getCount(); i++) {
                        if (adapterInstance.getItem(i).toString().equalsIgnoreCase(plantLocationExtra)) {
                            spinnerLocation.setSelection(i);
                            break;
                        }
                    }
                }
            }

            if (btnSavePlant instanceof android.widget.Button) {
                ((android.widget.Button) btnSavePlant).setText("Update Plant");
            }
        }

        if (btnSavePlant != null) {
            btnSavePlant.setOnClickListener(v -> {
                String plantName = ((android.widget.EditText) findViewById(R.id.et_plant_name)).getText().toString();
                if (plantName.trim().isEmpty()) {
                    Toast.makeText(this, "Please enter a plant name", Toast.LENGTH_SHORT).show();
                    return;
                }

                String location = ((Spinner) findViewById(R.id.spinner_location)).getSelectedItem().toString();

                // Convert displayed date "MMM dd, yyyy" to Backend requested "yyyy-MM-dd"
                String dateAddedDisplay = ((TextView) findViewById(R.id.tv_date_added)).getText().toString();
                String dateAddedBackend = "";
                try {
                    SimpleDateFormat displayFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
                    SimpleDateFormat backendFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                    dateAddedBackend = backendFormat.format(displayFormat.parse(dateAddedDisplay));
                } catch (Exception e) {
                    e.printStackTrace();
                }

                // Get logged in user ID
                SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                int userId = prefs.getInt("user_id", -1);

                if (userId == -1) {
                    Toast.makeText(this, "Error: User not logged in", Toast.LENGTH_SHORT).show();
                    return;
                }

                File imageFile = null;
                MultipartBody.Part imagePart = null;

                if (selectedImageUri != null) {
                    imageFile = getFileFromUri(selectedImageUri);
                    if (imageFile == null) {
                        Toast.makeText(this, "Failed to read image", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), imageFile);
                    imagePart = MultipartBody.Part.createFormData("image", imageFile.getName(), requestFile);
                } else if (!isEditMode) {
                    Toast.makeText(this, "Please select an image first", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Create RequestBodies
                RequestBody userIdBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(userId));
                RequestBody nameBody = RequestBody.create(MediaType.parse("text/plain"), plantName);
                RequestBody locationBody = RequestBody.create(MediaType.parse("text/plain"), location);
                RequestBody dateAddedBody = RequestBody.create(MediaType.parse("text/plain"), dateAddedBackend);
                RequestBody waterFreqBody = RequestBody.create(MediaType.parse("text/plain"), "0"); // Default for now

                btnSavePlant.setEnabled(false); // Prevent multiple submissions
                Toast.makeText(this, isEditMode ? "Updating plant..." : "Saving plant...", Toast.LENGTH_SHORT).show();

                ApiService apiService = RetrofitClient.getClient().create(ApiService.class);

                Call<SinglePlantResponse> call;
                if (isEditMode) {
                    call = apiService.updatePlant(editPlantId, nameBody, locationBody, dateAddedBody, waterFreqBody,
                            imagePart);
                } else {
                    call = apiService.addPlant(userIdBody, nameBody, locationBody, dateAddedBody, waterFreqBody,
                            imagePart);
                }

                call.enqueue(new Callback<SinglePlantResponse>() {

                    @Override
                    public void onResponse(Call<SinglePlantResponse> call,
                            Response<SinglePlantResponse> response) {
                        if (response.isSuccessful() && response.body() != null
                                && "success".equals(response.body().getStatus())) {
                            Toast.makeText(AddPlantActivity.this,
                                    isEditMode ? "Plant updated!" : "Plant saved successfully!",
                                    Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK); // Optional: inform caller to refresh list
                            finish();
                        } else {
                            btnSavePlant.setEnabled(true);
                            try {
                                String errorBody = response.errorBody() != null ? response.errorBody().string()
                                        : "No error body";
                                Toast.makeText(AddPlantActivity.this, "Failed: " + response.code() + " - "
                                        + response.message() + "\nBody: " + errorBody, Toast.LENGTH_LONG).show();
                            } catch (Exception e) {
                                Toast.makeText(AddPlantActivity.this,
                                        "Failed: " + response.code() + " - " + response.message(), Toast.LENGTH_LONG)
                                        .show();
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<SinglePlantResponse> call, Throwable t) {
                        btnSavePlant.setEnabled(true);
                        Toast.makeText(AddPlantActivity.this,
                                "Network error: " + t.getMessage() + "\nCause: "
                                        + (t.getCause() != null ? t.getCause().getMessage() : "None"),
                                Toast.LENGTH_LONG).show();
                    }

                });
            });
        }
    }

    private File getFileFromUri(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null)
                return null;
            File tempFile = File.createTempFile("upload", ".jpg", getCacheDir());
            OutputStream outputStream = new FileOutputStream(tempFile);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.close();
            inputStream.close();
            return tempFile;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
