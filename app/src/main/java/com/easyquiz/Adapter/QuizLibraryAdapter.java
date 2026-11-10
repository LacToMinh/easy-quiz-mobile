package com.easyquiz.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.easyquiz.Domain.CategoryModel;
import com.easyquiz.Helper.AnimHelper;
import com.easyquiz.R;
import com.easyquiz.databinding.ViewholderQuizLibraryItemBinding;

import java.util.ArrayList;
import java.util.List;

public class QuizLibraryAdapter extends RecyclerView.Adapter<QuizLibraryAdapter.ViewHolder> {

    public interface OnQuizActionListener {
        void onPlayQuiz(CategoryModel category);
        void onManageQuiz(CategoryModel category);
        void onDeleteQuiz(CategoryModel category);
    }

    private final List<CategoryModel> items;
    private final OnQuizActionListener listener;
    private Context context;

    public QuizLibraryAdapter(List<CategoryModel> items, OnQuizActionListener listener) {
        this.items = items != null ? items : new ArrayList<>();
        this.listener = listener;
    }

    public void updateList(List<CategoryModel> newItems) {
        this.items.clear();
        if (newItems != null) {
            this.items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        ViewholderQuizLibraryItemBinding binding = ViewholderQuizLibraryItemBinding.inflate(
                LayoutInflater.from(context), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryModel item = items.get(position);
        if (item == null) return;

        String name = item.getName() != null ? item.getName() : "Bộ đề tự tạo";
        String desc = item.getDescription() != null ? item.getDescription() : "";
        int count = item.getQuestionCount() > 0 ? item.getQuestionCount() : 5;
        int highScore = item.getHighScore();

        holder.binding.quizTitleTxt.setText(name);
        holder.binding.questionCountBadge.setText("📝 " + count + " câu hỏi");
        holder.binding.highScoreBadge.setText(highScore > 0 ? ("🏆 Kỷ lục: " + highScore + " đ") : "⭐ Chưa làm bài");
        holder.binding.difficultyBadge.setText("🎯 Độ khó: Vừa");

        // Determine source badge
        holder.binding.sourceBadgeTxt.setBackgroundResource(R.drawable.bg_badge_ai_gemini_dark);
        holder.binding.sourceBadgeTxt.setTextColor(Color.WHITE);
        if (desc.contains("AI") || desc.contains("Gemini") || desc.contains("Zippy")) {
            holder.binding.sourceBadgeTxt.setText("✨ AI Gemini");
        } else if (desc.contains("Word") || desc.contains("tệp")) {
            holder.binding.sourceBadgeTxt.setText("📂 Tệp Word");
        } else {
            holder.binding.sourceBadgeTxt.setText("✏️ Thủ công");
        }

        // Subject Icon & Subject Name (Warm Amber squircle)
        holder.binding.categoryIconBox.setBackgroundResource(R.drawable.bg_squircle_amber);
        holder.binding.categoryIconImg.setColorFilter(Color.parseColor("#B45309"));

        String nameLower = name.toLowerCase();
        if (nameLower.contains("anh") || nameLower.contains("english") || nameLower.contains("ielts") || nameLower.contains("toeic") || nameLower.contains("tu vung")) {
            holder.binding.categorySubjectTxt.setText("Tiếng Anh & Ngoại ngữ");
            holder.binding.categoryIconImg.setImageResource(R.drawable.ic_cat_lang);
        } else if (nameLower.contains("hóa") || nameLower.contains("hoa hoc") || nameLower.contains("lý") || nameLower.contains("vật lý") || nameLower.contains("toán")) {
            holder.binding.categorySubjectTxt.setText("Khoa học tự nhiên");
            holder.binding.categoryIconImg.setImageResource(R.drawable.ic_cat_science);
        } else if (nameLower.contains("java") || nameLower.contains("code") || nameLower.contains("cntt") || nameLower.contains("lập trình") || nameLower.contains("mạng")) {
            holder.binding.categorySubjectTxt.setText("Lập trình & CNTT");
            holder.binding.categoryIconImg.setImageResource(R.drawable.ic_cat_code);
        } else {
            holder.binding.categorySubjectTxt.setText("Kiến thức tổng hợp");
            holder.binding.categoryIconImg.setImageResource(R.drawable.ic_cat_all);
        }

        // Creation time tag
        holder.binding.quizTimeTagTxt.setText("⏱ Đã lưu trong kho đề");

        // Click listeners
        AnimHelper.applyTouchBounce(holder.binding.btnPlayQuiz);
        AnimHelper.applyTouchBounce(holder.binding.btnManageQuiz);
        AnimHelper.applyTouchBounce(holder.binding.btnDeleteQuiz);
        AnimHelper.applyTouchBounce(holder.binding.quizCardContainer);

        holder.binding.btnPlayQuiz.setOnClickListener(v -> {
            if (listener != null) listener.onPlayQuiz(item);
        });

        holder.binding.btnManageQuiz.setOnClickListener(v -> {
            if (listener != null) listener.onManageQuiz(item);
        });

        holder.binding.quizCardContainer.setOnClickListener(v -> {
            if (listener != null) listener.onManageQuiz(item);
        });

        holder.binding.btnDeleteQuiz.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteQuiz(item);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ViewholderQuizLibraryItemBinding binding;

        public ViewHolder(ViewholderQuizLibraryItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
