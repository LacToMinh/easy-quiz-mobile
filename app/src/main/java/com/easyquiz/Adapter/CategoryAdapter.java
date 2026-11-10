package com.easyquiz.Adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.easyquiz.Domain.CategoryModel;
import com.easyquiz.Helper.AnimHelper;
import com.easyquiz.R;
import com.easyquiz.databinding.ViewholderCategoryBinding;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {
    public interface OnCategoryClickListener {
        void onCategoryClick(CategoryModel category);
    }

    private final List<CategoryModel> items;
    private final OnCategoryClickListener listener;
    private Context context;

    public CategoryAdapter(List<CategoryModel> items, OnCategoryClickListener listener) {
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
        ViewholderCategoryBinding binding = ViewholderCategoryBinding.inflate(
                LayoutInflater.from(context), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryModel item = items.get(position);
        if (item == null) return;

        String name = item.getName() != null ? item.getName() : "Bộ đề thi";
        String nameLower = name.toLowerCase();
        int count = item.getQuestionCount() > 0 ? item.getQuestionCount() : 10;
        int highScore = item.getHighScore();

        // 1. Text setup (Foodie For-You Card style)
        holder.binding.titleTxt.setText(name);

        int heroImgRes;
        int glowColor;
        String subtitleText;
        String timeText = "15 phút";

        if (item.getId() >= 100) {
            // Bộ đề tự tạo của người dùng
            subtitleText = "Đề tự tạo · " + count + " câu hỏi";
            if (nameLower.contains("vật lý") || nameLower.contains("vat ly") || nameLower.contains("hóa học") || nameLower.contains("sinh")) {
                heroImgRes = R.drawable.img_3d_cat_science;
                glowColor = Color.parseColor("#EDE9FE"); // Soft Lavender
            } else if (nameLower.contains("anh") || nameLower.contains("english") || nameLower.contains("ielts")) {
                heroImgRes = R.drawable.img_3d_cat_lang;
                glowColor = Color.parseColor("#DCFCE7"); // Soft Mint
            } else if (nameLower.contains("java") || nameLower.contains("lập trình") || nameLower.contains("code") || nameLower.contains("sql")) {
                heroImgRes = R.drawable.img_3d_cat_code;
                glowColor = Color.parseColor("#DBEAFE"); // Soft Ice Blue
            } else {
                heroImgRes = R.drawable.img_3d_cat_all;
                glowColor = Color.parseColor("#FEF3C7"); // Warm Champagne
            }
        } else if (nameLower.contains("java") || nameLower.contains("lập trình")) {
            heroImgRes = R.drawable.img_3d_thumb_java;
            glowColor = Color.parseColor("#FEF3C7"); // Warm Amber Cream for Coffee Mug
            subtitleText = "OOP, Java Core · " + count + " câu";
            timeText = "15 phút";
        } else if (nameLower.contains("anh") || nameLower.contains("english") || nameLower.contains("ielts")) {
            heroImgRes = R.drawable.img_3d_cat_lang;
            glowColor = Color.parseColor("#DCFCE7"); // Fresh Mint Green for Globe & Headphones
            subtitleText = "IELTS & IT Vocab · " + count + " câu";
            timeText = "20 phút";
        } else if (nameLower.contains("cấu trúc") || nameLower.contains("giải thuật") || nameLower.contains("algorithm")) {
            heroImgRes = R.drawable.img_3d_cat_trivia;
            glowColor = Color.parseColor("#FEF9C3"); // Sunny Honey for Cube & Dice
            subtitleText = "Tree, Stack, Queue · " + count + " câu";
            timeText = "20 phút";
        } else if (nameLower.contains("cơ sở") || nameLower.contains("sql") || nameLower.contains("database") || nameLower.contains("dữ liệu")) {
            heroImgRes = R.drawable.img_3d_cat_code;
            glowColor = Color.parseColor("#EEF2FF"); // Soft Indigo for Database/Laptop
            subtitleText = "RDBMS, Query · " + count + " câu";
            timeText = "15 phút";
        } else if (nameLower.contains("khoa học") || nameLower.contains("trí thức") || nameLower.contains("tự nhiên")) {
            heroImgRes = R.drawable.img_3d_cat_science;
            glowColor = Color.parseColor("#F3E8FF"); // Soft Purple Glow for Magic Flask
            subtitleText = "Vật lý & Tự nhiên · " + count + " câu";
            timeText = "15 phút";
        } else {
            heroImgRes = R.drawable.img_3d_cat_all;
            glowColor = Color.parseColor("#FFEDD5"); // Soft Peach for Gold Trophy
            subtitleText = "Mạng & Bảo mật · " + count + " câu";
            timeText = "15 phút";
        }

        holder.binding.subTitleTxt.setText(subtitleText);
        holder.binding.hero3dImg.setImageResource(heroImgRes);
        holder.binding.ambientGlowView.setBackgroundTintList(ColorStateList.valueOf(glowColor));

        // Bottom Stats Meta
        if (highScore > 0) {
            holder.binding.metaScoreTxt.setText(highScore + " điểm");
        } else {
            holder.binding.metaScoreTxt.setText("Chưa thi");
        }
        holder.binding.metaTimeTxt.setText(timeText);

        // Hiệu ứng bấm nảy card (Touch bounce) cực mượt
        AnimHelper.applyTouchBounce(holder.binding.cardContainer);
        AnimHelper.applyTouchBounce(holder.binding.btnQuickStart);

        holder.binding.cardContainer.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCategoryClick(item);
            }
        });

        holder.binding.btnQuickStart.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCategoryClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ViewholderCategoryBinding binding;

        public ViewHolder(ViewholderCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
