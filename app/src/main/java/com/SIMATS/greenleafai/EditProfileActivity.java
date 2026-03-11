package com.SIMATS.greenleafai;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.SIMATS.greenleafai.models.User;
import com.SIMATS.greenleafai.UserResponse;

import java.io.File;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditProfileActivity extends AppCompatActivity {

    private EditText etFullName, etEmail, etPhone, etLocation;
    private ImageView ivProfileImage;
    private ApiService apiService;
    private int userId;

    private Uri selectedImageUri = null;
    private File selectedImageFile = null;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    try {
                        // Display the selected image
                        InputStream imageStream = getContentResolver().openInputStream(selectedImageUri);
                        Bitmap selectedImage = BitmapFactory.decodeStream(imageStream);
                        ivProfileImage.setImageBitmap(selectedImage);

                        // Get real file path for upload
                        String[] filePathColumn = { MediaStore.Images.Media.DATA };
                        Cursor cursor = getContentResolver().query(selectedImageUri, filePathColumn, null, null, null);
                        if (cursor != null) {
                            cursor.moveToFirst();
                            int columnIndex = cursor.getColumnIndex(filePathColumn[0]);
                            String picturePath = cursor.getString(columnIndex);
                            cursor.close();
                            if (picturePath != null) {
                                selectedImageFile = new File(picturePath);
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_profile);

        View root = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize UI Elements
        etFullName = findViewById(R.id.et_full_name);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etLocation = findViewById(R.id.et_location);
        ivProfileImage = findViewById(R.id.iv_profile_image);

        LinearLayout btnBack = findViewById(R.id.btn_back);
        LinearLayout btnSave = findViewById(R.id.btn_save);
        ImageView btnChangePhoto = findViewById(R.id.btn_change_photo);

        apiService = RetrofitClient.getClient().create(ApiService.class);

        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        userId = prefs.getInt("user_id", -1);

        // Load existing profile data
        loadUserProfile();

        // Listeners
        if (btnBack != null)
            btnBack.setOnClickListener(v -> finish());
        if (btnChangePhoto != null)
            btnChangePhoto.setOnClickListener(v -> openGallery());
        if (btnSave != null)
            btnSave.setOnClickListener(v -> saveProfile());
    }

    private void loadUserProfile() {
        if (userId == -1)
            return;

        apiService.getUserProfile(userId).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body().getData();
                    if (user.getUsername() != null)
                        etFullName.setText(user.getUsername());
                    if (user.getEmail() != null)
                        etEmail.setText(user.getEmail());
                    if (user.getPhoneNumber() != null)
                        etPhone.setText(user.getPhoneNumber());
                    if (user.getLocation() != null)
                        etLocation.setText(user.getLocation());

                    // Notice: Loading existing image from URL would usually require Glide/Picasso
                    // here
                    // Given the current basic setup, we'll keep the default icon unless changed for
                    // now.
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                Toast.makeText(EditProfileActivity.this, "Failed to load profile data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private void saveProfile() {
        if (userId == -1) {
            Toast.makeText(this, "Session expired", Toast.LENGTH_SHORT).show();
            return;
        }

        String username = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String location = etLocation.getText().toString().trim();

        if (username.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Name and Email are required", Toast.LENGTH_SHORT).show();
            return;
        }

        LinearLayout btnSave = findViewById(R.id.btn_save);
        btnSave.setEnabled(false); // disable while uploading

        // Prepare multi-part request text fields
        RequestBody rbUsername = RequestBody.create(MediaType.parse("text/plain"), username);
        RequestBody rbEmail = RequestBody.create(MediaType.parse("text/plain"), email);
        RequestBody rbPhone = RequestBody.create(MediaType.parse("text/plain"), phone);
        RequestBody rbLocation = RequestBody.create(MediaType.parse("text/plain"), location);

        // Prepare image part
        MultipartBody.Part imagePart = null;
        if (selectedImageFile != null && selectedImageFile.exists()) {
            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), selectedImageFile);
            imagePart = MultipartBody.Part.createFormData("profile_image", selectedImageFile.getName(), requestFile);
        }

        apiService.updateUserProfileWithImage(userId, rbUsername, rbEmail, rbPhone, rbLocation, imagePart)
                .enqueue(new Callback<UserResponse>() {
                    @Override
                    public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                        btnSave.setEnabled(true);
                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(EditProfileActivity.this, "Profile Updated", Toast.LENGTH_SHORT).show();
                            finish(); // Return to previous screen
                        } else {
                            Toast.makeText(EditProfileActivity.this, "Update failed: " + response.code(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<UserResponse> call, Throwable t) {
                        btnSave.setEnabled(true);
                        Toast.makeText(EditProfileActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT)
                                .show();
                    }
                });
    }
}
