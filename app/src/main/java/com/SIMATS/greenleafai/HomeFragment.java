package com.SIMATS.greenleafai;

import android.Manifest;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class HomeFragment extends Fragment {

    private RecyclerView rvPlants;
    private PlantAdapter adapter;
    private CardView cvUpload;
    private CardView cvScan;

    private ActivityResultLauncher<String> cameraPermissionLauncher;
    private ActivityResultLauncher<String> storagePermissionLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        cameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        launchScanActivity();
                    }
                });

        storagePermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        launchUploadActivity();
                    }
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        rvPlants = view.findViewById(R.id.rv_plants);
        rvPlants.setLayoutManager(new LinearLayoutManager(getContext()));

        cvUpload = view.findViewById(R.id.cv_upload);
        cvScan = view.findViewById(R.id.cv_scan);

        cvUpload.setOnClickListener(v -> handleUploadClick());
        cvScan.setOnClickListener(v -> handleScanClick());

        adapter = new PlantAdapter();
        rvPlants.setAdapter(adapter);

        adapter.setOnPlantActionListener(new PlantAdapter.OnPlantActionListener() {
            @Override
            public void onPlantClick(PlantModel plant) {
                Intent intent = new Intent(getContext(), PlantDetailsActivity.class);
                intent.putExtra("PLANT_ID", plant.getId());
                intent.putExtra("PLANT_NAME", plant.getName());
                intent.putExtra("PLANT_LOCATION", plant.getLocation());
                intent.putExtra("PLANT_SPECIES", plant.getSpecies());
                intent.putExtra("PLANT_HEALTH", plant.getHealthStatus());
                intent.putExtra("PLANT_DATE", plant.getDateAdded());
                intent.putExtra("PLANT_IMAGE_URL", plant.getImageUrl());
                startActivity(intent);
            }

            @Override
            public void onEditClick(PlantModel plant) {
                // Not shown on Home by default
            }

            @Override
            public void onDeleteClick(PlantModel plant) {
                // Not shown on Home by default
            }
        });

        fetchDataFromApi();

        return view;
    }

    private void handleScanClick() {
        if (ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchScanActivity();
        } else {
            showPermissionDialog(Manifest.permission.CAMERA, "Camera Access",
                    "We need access to your camera to scan and analyze plant leaves in real-time for disease detection.",
                    R.drawable.ic_camera_nav, cameraPermissionLauncher);
        }
    }

    private void handleUploadClick() {
        String permission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ? Manifest.permission.READ_MEDIA_IMAGES
                : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED) {
            launchUploadActivity();
        } else {
            showPermissionDialog(permission, "Storage Access",
                    "We need access to your storage to upload plant images from your gallery for analysis.",
                    R.drawable.ic_upload, storagePermissionLauncher);
        }
    }

    private void showPermissionDialog(String permission, String title, String desc, int iconRes,
            ActivityResultLauncher<String> launcher) {
        Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_permission);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        ImageView ivIcon = dialog.findViewById(R.id.iv_permission_icon);
        TextView tvTitle = dialog.findViewById(R.id.tv_permission_title);
        TextView tvDesc = dialog.findViewById(R.id.tv_permission_desc);
        View btnAllow = dialog.findViewById(R.id.btn_allow);
        View btnNotNow = dialog.findViewById(R.id.btn_not_now);

        ivIcon.setImageResource(iconRes);
        tvTitle.setText(title);
        tvDesc.setText(desc);

        if (title.contains("Storage")) {
            ((TextView) btnAllow).setText("Allow Storage");
        } else {
            ((TextView) btnAllow).setText("Allow Camera");
        }

        btnAllow.setOnClickListener(v -> {
            dialog.dismiss();
            launcher.launch(permission);
        });

        btnNotNow.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void launchScanActivity() {
        Intent intent = new Intent(getActivity(), ScanPlantActivity.class);
        startActivity(intent);
    }

    private void launchUploadActivity() {
        Intent intent = new Intent(getActivity(), UploadPlantActivity.class);
        startActivity(intent);
    }

    private void fetchDataFromApi() {
        android.content.SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs",
                android.content.Context.MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);

        if (userId == -1) {
            adapter.setPlants(new ArrayList<>(), false);
            return;
        }

        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getPlants(userId).enqueue(new retrofit2.Callback<PlantsResponse>() {
            @Override
            public void onResponse(retrofit2.Call<PlantsResponse> call, retrofit2.Response<PlantsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    java.util.List<com.SIMATS.greenleafai.models.Plant> backendPlants = response.body().getData();
                    java.util.List<PlantModel> actualListFromApi = new ArrayList<>();

                    for (com.SIMATS.greenleafai.models.Plant p : backendPlants) {
                        // Map backend Plant to frontend PlantModel
                        String dateAdded = p.getCreatedAt() != null ? p.getCreatedAt().substring(0, 10) : "Unknown";
                        String species = p.getSpecies() != null ? p.getSpecies() : "Unknown Species";

                        actualListFromApi.add(new PlantModel(
                                String.valueOf(p.getId()),
                                p.getName(),
                                "Indoor", // Default location since backend doesn't have it
                                species,
                                "Healthy", // Default status, could derive from last_watered_date
                                dateAdded,
                                p.getImagePath()));
                    }
                    adapter.setPlants(actualListFromApi, false); // false means hide edit/delete buttons on Home
                } else {
                    android.widget.Toast
                            .makeText(getContext(), "Failed to load plants", android.widget.Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<PlantsResponse> call, Throwable t) {
                android.widget.Toast
                        .makeText(getContext(), "Error connecting to server", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }
}
