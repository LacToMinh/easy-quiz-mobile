package com.easyquiz.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.easyquiz.Adapter.HistoryAdapter;
import com.easyquiz.Domain.CategoryModel;
import com.easyquiz.Domain.QuestionModel;
import com.easyquiz.Domain.QuizAttemptModel;
import com.easyquiz.Domain.UserModel;
import com.easyquiz.Helper.AnimHelper;
import com.easyquiz.Helper.SessionManager;
import com.easyquiz.R;
import com.easyquiz.ViewModel.QuizViewModel;
import com.easyquiz.databinding.ActivityHistoryBinding;

import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {
    private ActivityHistoryBinding binding;
    private QuizViewModel viewModel;
    private HistoryAdapter adapter;
    private final List<QuizAttemptModel> fullList = new ArrayList<>();
    private boolean isHighScoreOnly = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(QuizViewModel.class);

        initViews();
        initNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHistoryData();
    }

    private void initViews() {
        AnimHelper.applyTouchBounce(binding.backBtn);
        AnimHelper.applyTouchBounce(binding.statsHeroCard);
        AnimHelper.applyTouchBounce(binding.filterAllBtn);
        AnimHelper.applyTouchBounce(binding.filterHighScoreBtn);

        binding.backBtn.setOnClickListener(v -> finish());

        // Recycler View
        binding.historyRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistoryAdapter(new ArrayList<>(), new HistoryAdapter.OnHistoryActionListener() {
            @Override
            public void onReview(QuizAttemptModel attempt) {
                Intent intent = new Intent(HistoryActivity.this, QuizReviewActivity.class);
                intent.putExtra("attemptId", attempt.getId());
                if (attempt.getDetails() != null && !attempt.getDetails().isEmpty()) {
                    intent.putExtra("questionList", new ArrayList<>(attempt.getDetails()));
                }
                startActivity(intent);
            }

            @Override
            public void onRetake(QuizAttemptModel attempt) {
                CategoryModel cat = attempt.getCategory();
                if (cat == null) {
                    cat = new CategoryModel();
                    cat.setId(attempt.getCategoryId());
                    cat.setName("Bài thi luyện tập");
                }
                Intent intent = new Intent(HistoryActivity.this, QuizPlayActivity.class);
                intent.putExtra("category", cat);
                startActivity(intent);
            }
        });
        binding.historyRecyclerView.setAdapter(adapter);

        // Filter tabs
        binding.filterAllBtn.setOnClickListener(v -> {
            isHighScoreOnly = false;
            binding.filterAllBtn.setBackgroundResource(R.drawable.bg_chip_filter_dark);
            binding.filterAllBtn.setTextColor(getColor(R.color.white));
            binding.filterHighScoreBtn.setBackgroundResource(R.drawable.bg_chip_filter_white);
            binding.filterHighScoreBtn.setTextColor(android.graphics.Color.parseColor("#4B5563"));
            applyFilter();
        });

        binding.filterHighScoreBtn.setOnClickListener(v -> {
            isHighScoreOnly = true;
            binding.filterHighScoreBtn.setBackgroundResource(R.drawable.bg_chip_filter_dark);
            binding.filterHighScoreBtn.setTextColor(getColor(R.color.white));
            binding.filterAllBtn.setBackgroundResource(R.drawable.bg_chip_filter_white);
            binding.filterAllBtn.setTextColor(android.graphics.Color.parseColor("#4B5563"));
            applyFilter();
        });
    }

    private void initNavigation() {
        com.easyquiz.Helper.BottomNavHelper.setup(this, binding.bottomNav,
                com.easyquiz.Helper.BottomNavHelper.Tab.HISTORY);
    }

    private void loadHistoryData() {
        binding.progressBar.setVisibility(View.VISIBLE);
        viewModel.loadAttemptHistory().observe(this, attempts -> {
            binding.progressBar.setVisibility(View.GONE);
            fullList.clear();
            if (attempts != null && !attempts.isEmpty()) {
                fullList.addAll(attempts);
            }
            updateHeroStats();
            applyFilter();
        });
    }

    private void updateHeroStats() {
        int totalTests = fullList.size();
        int totalQuestions = 0;
        int totalCorrect = 0;

        for (QuizAttemptModel item : fullList) {
            totalQuestions += item.getTotalQuestions();
            totalCorrect += item.getCorrectCount();
        }

        int avgAccuracy = totalQuestions > 0 ? (totalCorrect * 100) / totalQuestions : 0;

        binding.totalTestsTxt.setText(totalTests + " bài");
        binding.correctCountTxt.setText(totalCorrect + " câu");
    }

    private void applyFilter() {
        List<QuizAttemptModel> filtered = new ArrayList<>();
        for (QuizAttemptModel item : fullList) {
            if (!isHighScoreOnly || item.getScore() >= 80) {
                filtered.add(item);
            }
        }

        if (filtered.isEmpty()) {
            binding.emptyStateLayout.setVisibility(View.VISIBLE);
            binding.historyRecyclerView.setVisibility(View.GONE);
        } else {
            binding.emptyStateLayout.setVisibility(View.GONE);
            binding.historyRecyclerView.setVisibility(View.VISIBLE);
        }

        adapter.updateList(filtered);
    }
}
