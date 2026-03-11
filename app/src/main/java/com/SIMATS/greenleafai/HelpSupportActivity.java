package com.SIMATS.greenleafai;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class HelpSupportActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_help_support);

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

        View cvFaq = findViewById(R.id.cv_faq);
        if (cvFaq != null) {
            cvFaq.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(HelpSupportActivity.this,
                        FaqActivity.class);
                startActivity(intent);
            });
        }

        View cvContact = findViewById(R.id.cv_contact);
        if (cvContact != null) {
            cvContact.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(HelpSupportActivity.this,
                        ContactSupportActivity.class);
                startActivity(intent);
            });
        }

        View cvPolicy = findViewById(R.id.cv_policy);
        if (cvPolicy != null) {
            cvPolicy.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(HelpSupportActivity.this,
                        PrivacyPolicyActivity.class);
                startActivity(intent);
            });
        }
    }
}
