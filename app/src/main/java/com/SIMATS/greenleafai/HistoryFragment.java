package com.SIMATS.greenleafai;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class HistoryFragment extends Fragment {

    private RecyclerView rvHistory;
    private HistoryAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        rvHistory = view.findViewById(R.id.rv_history_list);
        rvHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new HistoryAdapter();
        rvHistory.setAdapter(adapter);

        fetchDataFromApi();

        return view;
    }

    private void fetchDataFromApi() {
        android.content.SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs",
                android.content.Context.MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);

        if (userId == -1) {
            adapter.setHistoryList(new ArrayList<>());
            return;
        }

        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getDiagnosisHistory(userId).enqueue(new retrofit2.Callback<HistoryResponse>() {
            @Override
            public void onResponse(retrofit2.Call<HistoryResponse> call, retrofit2.Response<HistoryResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<com.SIMATS.greenleafai.models.DiagnosisHistory> backendHistory = response.body().getData();
                    List<HistoryModel> actualListFromApi = new ArrayList<>();

                    for (com.SIMATS.greenleafai.models.DiagnosisHistory h : backendHistory) {
                        String date = h.getCreatedAt() != null ? h.getCreatedAt().substring(0, 10) : "Unknown Date";
                        String confidence = h.getConfidence() > 0 ? String.format("%.1f%%", h.getConfidence()) : "";

                        actualListFromApi.add(new HistoryModel(
                                String.valueOf(h.getId()),
                                h.getDiseaseName() != null ? h.getDiseaseName() : "Unknown",
                                date,
                                confidence.isEmpty() ? "Analyzed" : "Confidence: " + confidence,
                                h.getImagePath(),
                                h.getConfidence(),
                                h.getTreatments()));
                    }
                    adapter.setHistoryList(actualListFromApi);
                } else {
                    android.widget.Toast
                            .makeText(getContext(), "Failed to load history", android.widget.Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<HistoryResponse> call, Throwable t) {
                android.widget.Toast
                        .makeText(getContext(), "Error connecting to server", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }
}
