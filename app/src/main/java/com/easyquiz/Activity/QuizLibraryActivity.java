package com.easyquiz.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.easyquiz.Adapter.QuizLibraryAdapter;
import com.easyquiz.Database.AppDatabase;
import com.easyquiz.Database.Entity.CategoryEntity;
import com.easyquiz.Domain.CategoryModel;
import com.easyquiz.Helper.AnimHelper;
import com.easyquiz.R;
import com.easyquiz.databinding.ActivityQuizLibraryBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

public class QuizLibraryActivity extends AppCompatActivity {

    private ActivityQuizLibraryBinding binding;
    private QuizLibraryAdapter adapter;
    private final List<CategoryModel> allQuizzes = new ArrayList<>();
    private final List<CategoryModel> displayedQuizzes = new ArrayList<>();
    private String currentFilterMode = "ALL"; // ALL, AI, WORD, MANUAL
    private String currentSearchKeyword = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuizLibraryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        initViews();
        initListeners();
        loadQuizzesFromDatabase();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadQuizzesFromDatabase();
    }

    private void initViews() {
        binding.quizLibraryRecyclerview.setLayoutManager(new LinearLayoutManager(this));
        adapter = new QuizLibraryAdapter(new ArrayList<>(), new QuizLibraryAdapter.OnQuizActionListener() {
            @Override
            public void onPlayQuiz(CategoryModel category) {
                Intent intent = new Intent(QuizLibraryActivity.this, QuizPlayActivity.class);
                intent.putExtra("category", category);
                startActivity(intent);
            }

            @Override
            public void onManageQuiz(CategoryModel category) {
                Intent intent = new Intent(QuizLibraryActivity.this, ManageQuizActivity.class);
                intent.putExtra("category", category);
                intent.putExtra("categoryId", category.getId());
                startActivity(intent);
            }

            @Override
            public void onDeleteQuiz(CategoryModel category) {
                new MaterialAlertDialogBuilder(QuizLibraryActivity.this)
                        .setTitle("Xác nhận xóa bộ đề 🗑")
                        .setMessage("Bạn có chắc chắn muốn xóa bộ đề '" + category.getName() + "' khỏi kho đề cá nhân không?")
                        .setPositiveButton("Xóa bộ đề", (dialog, which) -> {
                            AppDatabase.databaseWriteExecutor.execute(() -> {
                                AppDatabase db = AppDatabase.getInstance(QuizLibraryActivity.this);
                                db.categoryDao().deleteById(category.getId());
                                db.questionDao().deleteByCategory(category.getId());
                            });
                            allQuizzes.remove(category);
                            applyFilters();
                            Toast.makeText(QuizLibraryActivity.this, "Đã xóa bộ đề '" + category.getName() + "'!", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            }
        });
        binding.quizLibraryRecyclerview.setAdapter(adapter);

        AnimHelper.applyTouchBounce(binding.createNewQuizBtn);
        AnimHelper.applyTouchBounce(binding.emptyStateCreateBtn);
        AnimHelper.applyTouchBounce(binding.backBtn);
    }

    private void initListeners() {
        binding.backBtn.setOnClickListener(v -> finish());

        View.OnClickListener openCreateQuiz = v -> {
            Intent intent = new Intent(this, CreateQuizActivity.class);
            startActivity(intent);
        };
        binding.createNewQuizBtn.setOnClickListener(openCreateQuiz);
        binding.emptyStateCreateBtn.setOnClickListener(openCreateQuiz);
        binding.fabBtn.setOnClickListener(openCreateQuiz);
        binding.btnBannerCreate.setOnClickListener(openCreateQuiz);

        // Filter chips click
        binding.chipFilterAll.setOnClickListener(v -> setFilterMode("ALL"));
        binding.chipFilterAi.setOnClickListener(v -> setFilterMode("AI"));
        binding.chipFilterWord.setOnClickListener(v -> setFilterMode("WORD"));
        binding.chipFilterManual.setOnClickListener(v -> setFilterMode("MANUAL"));

        // Search text watcher
        binding.searchQuizEdt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchKeyword = s != null ? s.toString().trim().toLowerCase() : "";
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Bottom Nav setup
        binding.navHomeBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        binding.navHistoryBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, HistoryActivity.class);
            startActivity(intent);
            finish();
        });

        binding.navQuizzesBtn.setOnClickListener(v -> {
            binding.libraryScrollView.smoothScrollTo(0, 0);
        });

        binding.navProfileBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void setFilterMode(String mode) {
        currentFilterMode = mode;

        binding.chipFilterAll.setBackgroundResource("ALL".equals(mode) ? R.drawable.bg_chip_filter_dark : R.drawable.bg_chip_filter_white);
        binding.chipFilterAll.setTextColor("ALL".equals(mode) ? android.graphics.Color.WHITE : android.graphics.Color.parseColor("#4B5563"));

        binding.chipFilterAi.setBackgroundResource("AI".equals(mode) ? R.drawable.bg_chip_filter_dark : R.drawable.bg_chip_filter_white);
        binding.chipFilterAi.setTextColor("AI".equals(mode) ? android.graphics.Color.WHITE : android.graphics.Color.parseColor("#4B5563"));

        binding.chipFilterWord.setBackgroundResource("WORD".equals(mode) ? R.drawable.bg_chip_filter_dark : R.drawable.bg_chip_filter_white);
        binding.chipFilterWord.setTextColor("WORD".equals(mode) ? android.graphics.Color.WHITE : android.graphics.Color.parseColor("#4B5563"));

        binding.chipFilterManual.setBackgroundResource("MANUAL".equals(mode) ? R.drawable.bg_chip_filter_dark : R.drawable.bg_chip_filter_white);
        binding.chipFilterManual.setTextColor("MANUAL".equals(mode) ? android.graphics.Color.WHITE : android.graphics.Color.parseColor("#4B5563"));

        applyFilters();
    }

    private void loadQuizzesFromDatabase() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(QuizLibraryActivity.this);
            List<CategoryEntity> entities = db.categoryDao().getAllCategories();
            List<CategoryModel> customQuizzes = new ArrayList<>();

            if (entities != null) {
                for (CategoryEntity e : entities) {
                    // Lọc chỉ lấy các bộ đề do người dùng tự tạo (id >= 100)
                    if (e.id >= 100) {
                        customQuizzes.add(e.toModel());
                    }
                }
            }

            runOnUiThread(() -> {
                allQuizzes.clear();
                allQuizzes.addAll(customQuizzes);
                applyFilters();
            });
        });
    }

    private void applyFilters() {
        displayedQuizzes.clear();

        for (CategoryModel item : allQuizzes) {
            String name = item.getName() != null ? item.getName().toLowerCase() : "";
            String desc = item.getDescription() != null ? item.getDescription() : "";

            // 1. Keyword filter
            if (!currentSearchKeyword.isEmpty() && !name.contains(currentSearchKeyword)) {
                continue;
            }

            // 2. Chip filter
            if ("AI".equals(currentFilterMode)) {
                if (!desc.contains("AI") && !desc.contains("Gemini") && !desc.contains("Zippy")) {
                    continue;
                }
            } else if ("WORD".equals(currentFilterMode)) {
                if (!desc.contains("Word") && !desc.contains("tệp")) {
                    continue;
                }
            } else if ("MANUAL".equals(currentFilterMode)) {
                if (desc.contains("AI") || desc.contains("Word") || desc.contains("tệp")) {
                    continue;
                }
            }

            displayedQuizzes.add(item);
        }

        adapter.updateList(displayedQuizzes);

        // Update headers & badges
        int total = allQuizzes.size();
        binding.quizCountSubtitleTxt.setText(total + " bộ đề tự tạo sẵn sàng luyện tập");
        binding.libraryTotalBadge.setText(displayedQuizzes.size() + " bộ đề");

        if (displayedQuizzes.isEmpty()) {
            binding.emptyLibraryContainer.setVisibility(View.VISIBLE);
            binding.quizLibraryRecyclerview.setVisibility(View.GONE);
        } else {
            binding.emptyLibraryContainer.setVisibility(View.GONE);
            binding.quizLibraryRecyclerview.setVisibility(View.VISIBLE);
        }
    }
}
