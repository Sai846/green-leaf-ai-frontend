package com.SIMATS.greenleafai.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.SIMATS.greenleafai.R;
import com.SIMATS.greenleafai.models.FaqModel;

import java.util.List;

public class FaqAdapter extends RecyclerView.Adapter<FaqAdapter.FaqViewHolder> {

    private List<FaqModel> faqList;

    public FaqAdapter(List<FaqModel> faqList) {
        this.faqList = faqList;
    }

    @NonNull
    @Override
    public FaqViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_faq, parent, false);
        return new FaqViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FaqViewHolder holder, int position) {
        FaqModel faq = faqList.get(position);
        holder.tvQuestion.setText(faq.getQuestion());
        holder.tvAnswer.setText(faq.getAnswer());

        boolean isExpanded = faq.isExpanded();
        holder.llFaqBody.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
        
        // Rotate the chevron based on expansion state
        if (isExpanded) {
            holder.ivExpandIcon.setRotation(90);
        } else {
            holder.ivExpandIcon.setRotation(0);
        }

        holder.llFaqHeader.setOnClickListener(v -> {
            faq.setExpanded(!faq.isExpanded());
            notifyItemChanged(position);
        });
    }

    @Override
    public int getItemCount() {
        return faqList != null ? faqList.size() : 0;
    }

    static class FaqViewHolder extends RecyclerView.ViewHolder {
        LinearLayout llFaqHeader;
        LinearLayout llFaqBody;
        TextView tvQuestion;
        TextView tvAnswer;
        ImageView ivExpandIcon;

        public FaqViewHolder(@NonNull View itemView) {
            super(itemView);
            llFaqHeader = itemView.findViewById(R.id.ll_faq_header);
            llFaqBody = itemView.findViewById(R.id.ll_faq_body);
            tvQuestion = itemView.findViewById(R.id.tv_question);
            tvAnswer = itemView.findViewById(R.id.tv_answer);
            ivExpandIcon = itemView.findViewById(R.id.iv_expand_icon);
        }
    }
}
