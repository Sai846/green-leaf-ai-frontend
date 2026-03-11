package com.SIMATS.greenleafai;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import android.app.AlertDialog;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.SIMATS.greenleafai.models.ApiResponse;

public class MyPlantsFragment extends Fragment {

    private RecyclerView rvPlants;
    private TextView tvCountSubtitle;
    private PlantAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_plants, container, false);

        rvPlants = view.findViewById(R.id.rv_plants_list);
        tvCountSubtitle = view.findViewById(R.id.tv_count_subtitle);

        rvPlants.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PlantAdapter();

        // Let's configure the clicks for the action buttons
        adapter.setOnPlantActionListener(new PlantAdapter.OnPlantActionListener() {
            @Override
            public void onPlantClick(PlantModel plant) {
                android.content.Intent intent = new android.content.Intent(getContext(), PlantDetailsActivity.class);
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
                // Open Edit screen (reusing AddPlantActivity)
                android.content.Intent intent = new android.content.Intent(getContext(), AddPlantActivity.class);
                intent.putExtra("PLANT_ID", Integer.parseInt(plant.getId()));
                intent.putExtra("PLANT_NAME", plant.getName());
                intent.putExtra("PLANT_LOCATION", plant.getLocation());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(PlantModel plant) {
                new AlertDialog.Builder(getContext())
                        .setTitle("Delete Plant")
                        .setMessage("Are you sure you want to delete " + plant.getName() + "?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
                            apiService.deletePlant(Integer.parseInt(plant.getId()))
                                    .enqueue(new Callback<ApiResponse<Void>>() {
                                        @Override
                                        public void onResponse(Call<ApiResponse<Void>> call,
                                                Response<ApiResponse<Void>> response) {
                                            if (response.isSuccessful()) {
                                                Toast.makeText(getContext(), "Plant deleted", Toast.LENGTH_SHORT)
                                                        .show();
                                                fetchDataFromApi(); // Refresh the list
                                            } else {
                                                Toast.makeText(getContext(), "Failed to delete plant",
                                                        Toast.LENGTH_SHORT).show();
                                            }
                                        }

                                        @Override
                                        public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                                            Toast.makeText(getContext(), "Network error", Toast.LENGTH_SHORT).show();
                                        }
                                    });
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });

        rvPlants.setAdapter(adapter);

        fetchDataFromApi();

        return view;
    }

    private void fetchDataFromApi() {
        android.content.SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs",
                android.content.Context.MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);

        if (userId == -1) {
            tvCountSubtitle.setText("0 plants in your garden");
            adapter.setPlants(new ArrayList<>(), true);
            return;
        }

        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getPlants(userId).enqueue(new retrofit2.Callback<PlantsResponse>() {
            @Override
            public void onResponse(retrofit2.Call<PlantsResponse> call, retrofit2.Response<PlantsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<com.SIMATS.greenleafai.models.Plant> backendPlants = response.body().getData();
                    List<PlantModel> actualListFromApi = new ArrayList<>();

                    for (com.SIMATS.greenleafai.models.Plant p : backendPlants) {
                        // Map backend Plant to frontend PlantModel
                        String dateAdded = p.getCreatedAt() != null ? p.getCreatedAt().substring(0, 10) : "Unknown";
                        String species = p.getSpecies() != null ? p.getSpecies() : "Unknown Species";
                        String location = p.getLocation() != null && !p.getLocation().isEmpty() ? p.getLocation()
                                : "Indoor";

                        actualListFromApi.add(new PlantModel(
                                String.valueOf(p.getId()),
                                p.getName(),
                                location,
                                species,
                                "Healthy", // Default status, could derive from last_watered_date
                                dateAdded,
                                p.getImagePath()));
                    }

                    tvCountSubtitle.setText(actualListFromApi.size() + " plants in your garden");
                    adapter.setPlants(actualListFromApi, true); // true to show edit/delete on MyPlants screen
                } else {
                    Toast.makeText(getContext(), "Failed to load plants", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<PlantsResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Error connecting to server", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
