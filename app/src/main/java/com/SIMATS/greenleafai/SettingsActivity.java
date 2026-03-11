package com.SIMATS.greenleafai;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SettingsActivity extends AppCompatActivity {

    private SwitchCompat switchDarkMode;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);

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

        switchDarkMode = findViewById(R.id.switch_dark_mode);
        prefs = getSharedPreferences(MyApplication.PREFS_NAME, MODE_PRIVATE);

        // Set initial state from either our preference or system default
        boolean isDarkMode = false;
        if (prefs.contains(MyApplication.KEY_DARK_MODE)) {
            isDarkMode = prefs.getBoolean(MyApplication.KEY_DARK_MODE, false);
        } else {
            // Default check against system theme
            int currentNightMode = getResources().getConfiguration().uiMode
                    & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            isDarkMode = currentNightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        }

        switchDarkMode.setChecked(isDarkMode);

        // Ensure we don't trigger initial listener callback inadvertently
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean(MyApplication.KEY_DARK_MODE, isChecked);
            editor.apply();

            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        // Initialize Change Password Click Listener
        View cvChangePassword = findViewById(R.id.cv_change_password);
        if (cvChangePassword != null) {
            cvChangePassword.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(SettingsActivity.this,
                        ChangePasswordActivity.class);
                startActivity(intent);
            });
        }
    }
}
