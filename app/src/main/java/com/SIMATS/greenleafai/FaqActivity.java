package com.SIMATS.greenleafai;

import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.SIMATS.greenleafai.adapters.FaqAdapter;
import com.SIMATS.greenleafai.models.FaqModel;

import java.util.ArrayList;
import java.util.List;

public class FaqActivity extends AppCompatActivity {

    private RecyclerView rvFaq;
    private FaqAdapter faqAdapter;
    private List<FaqModel> faqList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_faq);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        rvFaq = findViewById(R.id.rv_faq);
        rvFaq.setLayoutManager(new LinearLayoutManager(this));

        LinearLayout btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        loadFaqData();
    }

    private void loadFaqData() {
        faqList = new ArrayList<>();
        
        faqList.add(new FaqModel(getString(R.string.faq_q1), getString(R.string.faq_a1)));
        faqList.add(new FaqModel(getString(R.string.faq_q2), getString(R.string.faq_a2)));
        faqList.add(new FaqModel(getString(R.string.faq_q3), getString(R.string.faq_a3)));
        faqList.add(new FaqModel(getString(R.string.faq_q4), getString(R.string.faq_a4)));
        faqList.add(new FaqModel(getString(R.string.faq_q5), getString(R.string.faq_a5)));
        faqList.add(new FaqModel(getString(R.string.faq_q6), getString(R.string.faq_a6)));
        faqList.add(new FaqModel(getString(R.string.faq_q7), getString(R.string.faq_a7)));
        faqList.add(new FaqModel(getString(R.string.faq_q8), getString(R.string.faq_a8)));

        faqAdapter = new FaqAdapter(faqList);
        rvFaq.setAdapter(faqAdapter);
    }
}
