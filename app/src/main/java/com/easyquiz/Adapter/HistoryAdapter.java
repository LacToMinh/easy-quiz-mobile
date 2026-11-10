package com.easyquiz.Adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.easyquiz.Domain.CategoryModel;
import com.easyquiz.Domain.QuizAttemptModel;
import com.easyquiz.Helper.AnimHelper;
import com.easyquiz.R;
import com.easyquiz.databinding.ViewholderHistoryItemBinding;

import java.util.ArrayList;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
    private final List<QuizAttemptModel> items = new ArrayList<>();
    private final OnHistoryActionListener actionListener;

    public interface OnHistoryActionListener {
        void onReview(QuizAttemptModel attempt);
        void onRetake(QuizAttemptModel attempt);
    }

    public HistoryAdapter(List<QuizAttemptModel> list, OnHistoryActionListener listener) {
        if (list != null) {
            this.items.addAll(list);
        }
        this.actionListener = listener;
    }

    public void updateList(List<QuizAttemptModel> newList) {
        items.clear();
        if (newList != null) {
            items.addAll(newList);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ViewholderHistoryItemBinding binding = ViewholderHistoryItemBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private final ViewholderHistoryItemBinding binding;

        public ViewHolder(ViewholderHistoryItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            AnimHelper.applyTouchBounce(binding.reviewBtn);
            AnimHelper.applyTouchBounce(binding.retakeBtn);
        }

        public void bind(QuizAttemptModel model) {
            CategoryModel cat = model.getCategory();
            String catName = cat != null && cat.getName() != null ? cat.getName() : "Bài thi trắc nghiệm";
            binding.quizTitleTxt.setText(catName);

            // Duration & Date
            int minutes = model.getDurationSeconds() / 60;
            int seconds = model.getDurationSeconds() % 60;
            String durationStr = (minutes > 0 ? minutes + " phút " : "") + seconds + " giây";
            String dateStr = model.getCreatedAt() != null ? model.getCreatedAt() : "Hôm nay, 09:15";
            binding.dateDurationTxt.setText(dateStr + " • " + durationStr);

            // Score badge with conditional colors
            int score = model.getScore();
            binding.scoreTxt.setText(score + "/100");
            if (score >= 90) {
                binding.scoreBadge.setBackgroundResource(R.drawable.bg_score_pill_amber);
                binding.scoreTxt.setTextColor(Color.parseColor("#92400E"));
            } else if (score >= 80) {
                binding.scoreBadge.setBackgroundResource(R.drawable.bg_score_pill_emerald);
                binding.scoreTxt.setTextColor(Color.parseColor("#065F46"));
            } else {
                binding.scoreBadge.setBackgroundResource(R.drawable.bg_score_pill_blue);
                binding.scoreTxt.setTextColor(Color.parseColor("#1E40AF"));
            }

            // Detail tags
            binding.correctCountPill.setText("✓ " + model.getCorrectCount() + "/" + model.getTotalQuestions() + " đúng");
            binding.coinsPill.setText("🪙 +" + model.getCoinsEarned() + " xu");

            int accuracy = model.getTotalQuestions() > 0 ?
                    (model.getCorrectCount() * 100) / model.getTotalQuestions() : 0;
            binding.accuracyPill.setText("Chính xác: " + accuracy + "%");

            // Mini Progress Bar
            binding.miniProgressBar.setProgress(accuracy);

            // Actions
            binding.reviewBtn.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onReview(model);
                }
            });

            binding.retakeBtn.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onRetake(model);
                }
            });
        }
    }
}
