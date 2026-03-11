package com.SIMATS.greenleafai;

import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    private OnboardingAdapter onboardingAdapter;
    private LinearLayout layoutOnboardingIndicators;
    private MaterialButton buttonOnboardingAction;
    private ViewPager2 onboardingViewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_onboarding);

        layoutOnboardingIndicators = findViewById(R.id.ll_indicators);
        buttonOnboardingAction = findViewById(R.id.btn_next);
        onboardingViewPager = findViewById(R.id.vp_onboarding);

        setupOnboardingItems();

        onboardingViewPager.setAdapter(onboardingAdapter);

        setupOnboardingIndicators();
        setCurrentOnboardingIndicator(0);

        onboardingViewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                setCurrentOnboardingIndicator(position);
            }
        });

        buttonOnboardingAction.setOnClickListener(v -> {
            if (onboardingViewPager.getCurrentItem() + 1 < onboardingAdapter.getItemCount()) {
                onboardingViewPager.setCurrentItem(onboardingViewPager.getCurrentItem() + 1);
            } else {
                completeOnboarding();
            }
        });

        findViewById(R.id.tv_skip).setOnClickListener(v -> {
            completeOnboarding();
        });
    }

    private void completeOnboarding() {
        android.content.SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        prefs.edit().putBoolean("has_completed_onboarding", true).apply();
        startActivity(new Intent(getApplicationContext(), LoginActivity.class));
        finish();
    }

    private void setupOnboardingItems() {
        List<OnboardingItem> onboardingItems = new ArrayList<>();

        OnboardingItem itemPlantScan = new OnboardingItem(
                R.drawable.img_leaf_close,
                "Instant Disease\nDetection",
                "Upload a photo and get AI-powered\ndiagnosis in seconds.");

        OnboardingItem itemPlantHealth = new OnboardingItem(
                R.drawable.img_plant_ui,
                "Track Your Plant's\nHealth",
                "Monitor scan history and keep your plants\nhealthy over time.");

        OnboardingItem itemFastGrowth = new OnboardingItem(
                R.drawable.img_indoor_plants,
                "Grow Healthier Plants",
                "Get fertilizer suggestions and care tips.");

        onboardingItems.add(itemPlantScan);
        onboardingItems.add(itemPlantHealth);
        onboardingItems.add(itemFastGrowth);

        onboardingAdapter = new OnboardingAdapter(onboardingItems);
    }

    private void setupOnboardingIndicators() {
        ImageView[] indicators = new ImageView[onboardingAdapter.getItemCount()];
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        int margin = (int) (8 * getResources().getDisplayMetrics().density);
        layoutParams.setMargins(margin, 0, margin, 0);

        for (int i = 0; i < indicators.length; i++) {
            indicators[i] = new ImageView(getApplicationContext());
            indicators[i].setImageDrawable(ContextCompat.getDrawable(
                    getApplicationContext(),
                    R.drawable.bg_indicator_inactive_dark));
            indicators[i].setLayoutParams(layoutParams);
            layoutOnboardingIndicators.addView(indicators[i]);
        }
    }

    private void setCurrentOnboardingIndicator(int index) {
        int childCount = layoutOnboardingIndicators.getChildCount();
        for (int i = 0; i < childCount; i++) {
            ImageView imageView = (ImageView) layoutOnboardingIndicators.getChildAt(i);
            if (i == index) {
                imageView.setImageDrawable(
                        ContextCompat.getDrawable(getApplicationContext(), R.drawable.bg_indicator_active));
            } else {
                imageView.setImageDrawable(
                        ContextCompat.getDrawable(getApplicationContext(), R.drawable.bg_indicator_inactive_dark));
            }
        }

        if (index == onboardingAdapter.getItemCount() - 1) {
            buttonOnboardingAction.setText("Get Started");
            buttonOnboardingAction.setIcon(null);
            findViewById(R.id.tv_skip).setVisibility(TextView.INVISIBLE);
        } else {
            buttonOnboardingAction.setText("Next");
            buttonOnboardingAction.setIcon(ContextCompat.getDrawable(this, R.drawable.ic_arrow_right));
            findViewById(R.id.tv_skip).setVisibility(TextView.VISIBLE);
        }
    }
}
