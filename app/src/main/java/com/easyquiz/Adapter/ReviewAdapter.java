package com.easyquiz.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.easyquiz.Domain.QuestionModel;
import com.easyquiz.R;
import com.easyquiz.databinding.ViewholderReviewItemBinding;

import java.util.List;
import java.util.Locale;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ViewHolder> {
    private final List<QuestionModel> questions;
    private final OnAiExplainListener aiListener;
    private Context context;

    public interface OnAiExplainListener {
        void onAiExplain(QuestionModel question, int position);
    }

    public ReviewAdapter(List<QuestionModel> questions, OnAiExplainListener listener) {
        this.questions = questions;
        this.aiListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        ViewholderReviewItemBinding binding = ViewholderReviewItemBinding.inflate(
                LayoutInflater.from(context), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        QuestionModel q = questions.get(position);

        int qNum = position + 1;
        holder.binding.questionNumberTxt.setText(String.format(Locale.getDefault(), "Câu %d / %d", qNum, getItemCount()));
        holder.binding.questionContentTxt.setText(q.getContent());

        boolean isCorrect = q.getCorrectOption() == q.getSelectedOption();

        if (isCorrect) {
            holder.binding.statusBadgeTxt.setText("✓  Đúng");
            holder.binding.statusBadgeTxt.setBackgroundResource(R.drawable.bg_tag_correct);
            holder.binding.statusBadgeTxt.setTextColor(context.getColor(R.color.correct_green));
        } else {
            holder.binding.statusBadgeTxt.setText("✕  Sai");
            holder.binding.statusBadgeTxt.setBackgroundResource(R.drawable.bg_tag_wrong);
            holder.binding.statusBadgeTxt.setTextColor(context.getColor(R.color.incorrect_red));
        }

        // Code snippet check
        if (q.getContent().contains("class") || q.getContent().contains("Dog") || q.getContent().contains("Animal")) {
            holder.binding.codeSnippetContainer.setVisibility(View.VISIBLE);
            holder.binding.codeFilenameTxt.setText("Animal.java");
            holder.binding.codeContentTxt.setText("public class Dog ??? Animal {\n    // code implementation\n}");
        } else {
            holder.binding.codeSnippetContainer.setVisibility(View.GONE);
        }

        // Bind 4 options
        bindOption(holder.binding.optionACard, holder.binding.optionABadge, holder.binding.optionATxt, holder.binding.optionATag,
                "A", q.getOptionA(), 0, q.getCorrectOption(), q.getSelectedOption());

        bindOption(holder.binding.optionBCard, holder.binding.optionBBadge, holder.binding.optionBTxt, holder.binding.optionBTag,
                "B", q.getOptionB(), 1, q.getCorrectOption(), q.getSelectedOption());

        bindOption(holder.binding.optionCCard, holder.binding.optionCBadge, holder.binding.optionCTxt, holder.binding.optionCTag,
                "C", q.getOptionC(), 2, q.getCorrectOption(), q.getSelectedOption());

        bindOption(holder.binding.optionDCard, holder.binding.optionDBadge, holder.binding.optionDTxt, holder.binding.optionDTag,
                "D", q.getOptionD(), 3, q.getCorrectOption(), q.getSelectedOption());

        // Quick Explanation
        if (q.getExplanation() != null && !q.getExplanation().isEmpty()) {
            holder.binding.explanationBox.setVisibility(View.VISIBLE);
            holder.binding.explanationTxt.setText(q.getExplanation());
        } else {
            holder.binding.explanationBox.setVisibility(View.GONE);
        }

        // AI Explain Button
        com.easyquiz.Domain.UserModel user = new com.easyquiz.Helper.SessionManager(context).getUser();
        String companion = user != null ? user.getAvatarUrl() : "fox";
        String mascotName = com.easyquiz.Helper.MascotHelper.getMascotName(companion);
        holder.binding.aiExplainBtn.setText("✨  Mở giải thích chuyên sâu cùng " + mascotName + " AI");

        holder.binding.aiExplainBtn.setOnClickListener(v -> {
            if (aiListener != null) {
                aiListener.onAiExplain(q, position);
            }
        });
    }

    private void bindOption(View cardView, TextView badgeView, TextView txtView, TextView tagView,
                            String letter, String text, int optionIndex, int correctOption, int selectedOption) {
        badgeView.setText(letter);
        txtView.setText(text != null ? text : "");

        if (optionIndex == correctOption) {
            // Correct answer
            cardView.setBackgroundResource(R.drawable.bg_option_review_correct);
            badgeView.setBackgroundResource(R.drawable.bg_badge_answer_correct);
            badgeView.setTextColor(context.getColor(R.color.white));
            txtView.setTextColor(0xFF15803D);
            tagView.setVisibility(View.VISIBLE);
            tagView.setText("✓ Đáp án chuẩn");
            tagView.setBackgroundResource(R.drawable.bg_pill_correct_tag);
            tagView.setTextColor(0xFF16A34A);
        } else if (optionIndex == selectedOption) {
            // User wrongly picked this
            cardView.setBackgroundResource(R.drawable.bg_option_review_wrong);
            badgeView.setBackgroundResource(R.drawable.bg_badge_answer_wrong);
            badgeView.setTextColor(context.getColor(R.color.white));
            txtView.setTextColor(0xFFB91C1C);
            tagView.setVisibility(View.VISIBLE);
            tagView.setText("✕ Bạn đã chọn");
            tagView.setBackgroundResource(R.drawable.bg_pill_wrong_tag);
            tagView.setTextColor(0xFFDC2626);
        } else {
            // Neutral unselected
            cardView.setBackgroundResource(R.drawable.bg_option_review_neutral);
            badgeView.setBackgroundResource(R.drawable.bg_badge_answer_neutral);
            badgeView.setTextColor(0xFF64748B);
            txtView.setTextColor(0xFF475569);
            tagView.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return questions != null ? questions.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ViewholderReviewItemBinding binding;

        public ViewHolder(ViewholderReviewItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
