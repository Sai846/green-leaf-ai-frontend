package com.SIMATS.greenleafai;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNavigation = findViewById(R.id.bottom_navigation);
        FloatingActionButton fabAdd = findViewById(R.id.fab_add);

        // Set Home as default
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment())
                    .commit();
            fabAdd.hide();
        }

        bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;

            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                selectedFragment = new HomeFragment();
                fabAdd.hide();
            } else if (itemId == R.id.nav_my_plants) {
                selectedFragment = new MyPlantsFragment();
                fabAdd.show();
            } else if (itemId == R.id.nav_history) {
                selectedFragment = new HistoryFragment();
                fabAdd.hide();
            } else if (itemId == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
                fabAdd.hide();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
            return true;
        });

        fabAdd.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(MainActivity.this, AddPlantActivity.class);
            startActivity(intent);
        });
    }
}