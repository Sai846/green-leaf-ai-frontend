package com.SIMATS.greenleafai;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class ProfileFragment extends Fragment {

    private TextView tvUserName, tvUserEmail;
    private TextView tvPlantsCount, tvScansCount;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        tvUserName = view.findViewById(R.id.tv_user_name);
        tvUserEmail = view.findViewById(R.id.tv_user_email);
        tvPlantsCount = view.findViewById(R.id.tv_plants_count);
        tvScansCount = view.findViewById(R.id.tv_scans_count);

        View menuEditProfile = view.findViewById(R.id.menu_edit_profile);
        View menuSettings = view.findViewById(R.id.menu_settings);
        View menuHelp = view.findViewById(R.id.menu_help);
        LinearLayout btnLogout = view.findViewById(R.id.btn_logout);

        // Setup menu item titles and icons
        setupMenuItem(menuEditProfile, "Edit Profile", R.drawable.ic_edit);
        setupMenuItem(menuSettings, "Settings", R.drawable.ic_settings);
        setupMenuItem(menuHelp, "Help & Support", R.drawable.ic_help);

        fetchProfileDataFromApi();

        // Click listeners
        menuEditProfile.setOnClickListener(
                v -> startActivity(new Intent(getContext(), EditProfileActivity.class)));
        menuSettings.setOnClickListener(v -> startActivity(new Intent(getContext(), SettingsActivity.class)));
        menuHelp.setOnClickListener(v -> startActivity(new Intent(getContext(), HelpSupportActivity.class)));

        btnLogout.setOnClickListener(v -> {
            // Logout logic: clear SharedPreferences
            android.content.SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs",
                    android.content.Context.MODE_PRIVATE);
            prefs.edit().remove("user_id").apply();

            startActivity(new Intent(getContext(), LoginActivity.class));
            if (getActivity() != null)
                getActivity().finishAffinity();
        });

        return view;
    }

    private void setupMenuItem(View view, String title, int iconRes) {
        TextView tvTitle = view.findViewById(R.id.tv_menu_title);
        ImageView ivIcon = view.findViewById(R.id.iv_menu_icon);
        tvTitle.setText(title);
        ivIcon.setImageResource(iconRes);
    }

    private void fetchProfileDataFromApi() {
        android.content.SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs",
                android.content.Context.MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);

        if (userId == -1) {
            tvUserName.setText("Guest");
            tvUserEmail.setText("Not logged in");
            return;
        }

        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getUserProfile(userId).enqueue(new retrofit2.Callback<UserResponse>() {
            @Override
            public void onResponse(retrofit2.Call<UserResponse> call, retrofit2.Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.SIMATS.greenleafai.models.User user = response.body().getData();
                    tvUserName.setText(user.getUsername() != null ? user.getUsername() : "User");
                    tvUserEmail.setText(user.getEmail() != null ? user.getEmail() : "");

                    tvPlantsCount.setText(String.valueOf(user.getPlantsCount()));
                    tvScansCount.setText(String.valueOf(user.getScansCount()));
                } else {
                    Toast.makeText(getContext(), "Failed to load profile", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<UserResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Error connecting to server", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
