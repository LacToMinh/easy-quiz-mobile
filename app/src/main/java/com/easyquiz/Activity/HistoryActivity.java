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
        loadHistoryData();
    }

    private void initViews() {
        AnimHelper.applyTouchBounce(binding.backBtn);
        AnimHelper.applyTouchBounce(binding.statsHeroCard);
        AnimHelper.applyTouchBounce(binding.filterAllBtn);
        AnimHelper.applyTouchBounce(binding.filterHighScoreBtn);

        binding.backBtn.setOnClickListener(v -> finish());

        // Setup user streak
        SessionManager sessionManager = new SessionManager(this);
        UserModel user = sessionManager.getUser();
        if (user != null) {
            binding.streakTxt.setText(user.getStreakDays() + " ngày");
        }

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
        AnimHelper.applyTouchBounce(binding.navHomeBtn);
        AnimHelper.applyTouchBounce(binding.navHistoryBtn);
        AnimHelper.applyTouchBounce(binding.fabBtn);
        AnimHelper.applyTouchBounce(binding.navQuizzesBtn);
        AnimHelper.applyTouchBounce(binding.navProfileBtn);

        // Tab 1: Home
        binding.navHomeBtn.setOnClickListener(v -> finish());

        // Tab 2: History (Active - scroll to top)
        binding.navHistoryBtn.setOnClickListener(v -> {
            binding.contentScrollView.smoothScrollTo(0, 0);
        });

        // Center FAB: Create Quiz
        binding.fabBtn.setOnClickListener(v -> {
            startActivity(new Intent(HistoryActivity.this, CreateQuizActivity.class));
        });

        // Tab 4: My Quizzes
        binding.navQuizzesBtn.setOnClickListener(v -> {
            startActivity(new Intent(HistoryActivity.this, QuizLibraryActivity.class));
            finish();
        });

        // Tab 5: Profile
        binding.navProfileBtn.setOnClickListener(v -> {
            startActivity(new Intent(HistoryActivity.this, ProfileActivity.class));
            finish();
        });
    }

    private void loadHistoryData() {
        binding.progressBar.setVisibility(View.VISIBLE);
        viewModel.loadAttemptHistory().observe(this, attempts -> {
            binding.progressBar.setVisibility(View.GONE);
            fullList.clear();
            if (attempts != null && !attempts.isEmpty()) {
                fullList.addAll(attempts);
            } else {
                fullList.addAll(generateSampleAttempts());
            }
            updateHeroStats();
            applyFilter();
        });
    }

    private void updateHeroStats() {
        int totalTests = fullList.size();
        int totalQuestions = 0;
        int totalCorrect = 0;
        int totalCoins = 0;

        for (QuizAttemptModel item : fullList) {
            totalQuestions += item.getTotalQuestions();
            totalCorrect += item.getCorrectCount();
            totalCoins += item.getCoinsEarned();
        }

        int avgAccuracy = totalQuestions > 0 ? (totalCorrect * 100) / totalQuestions : 0;

        binding.statsAccuracyRateTxt.setText(avgAccuracy + "%");
        binding.totalTestsTxt.setText(totalTests + " bài");
        binding.correctCountTxt.setText(totalCorrect + " câu");
        binding.coinsEarnedTxt.setText("+" + totalCoins + " xu");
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

    private List<QuizAttemptModel> generateSampleAttempts() {
        List<QuizAttemptModel> samples = new ArrayList<>();

        // Attempt 1: Java OOP
        QuizAttemptModel a1 = new QuizAttemptModel();
        a1.setId(101);
        a1.setScore(95);
        a1.setTotalQuestions(10);
        a1.setCorrectCount(9);
        a1.setWrongCount(1);
        a1.setDurationSeconds(225);
        a1.setCoinsEarned(50);
        a1.setCreatedAt("Hôm nay, 09:15");
        CategoryModel c1 = new CategoryModel();
        c1.setId(1);
        c1.setName("Lập trình Java & OOP");
        a1.setCategory(c1);
        a1.setDetails(createSampleQuestions());
        samples.add(a1);

        // Attempt 2: English IELTS
        QuizAttemptModel a2 = new QuizAttemptModel();
        a2.setId(102);
        a2.setScore(85);
        a2.setTotalQuestions(10);
        a2.setCorrectCount(8);
        a2.setWrongCount(2);
        a2.setDurationSeconds(310);
        a2.setCoinsEarned(40);
        a2.setCreatedAt("Hôm qua, 20:45");
        CategoryModel c2 = new CategoryModel();
        c2.setId(2);
        c2.setName("Tiếng Anh IELTS Căn Bản");
        a2.setCategory(c2);
        a2.setDetails(createSampleQuestions());
        samples.add(a2);

        // Attempt 3: Vật lý đại cương
        QuizAttemptModel a3 = new QuizAttemptModel();
        a3.setId(103);
        a3.setScore(70);
        a3.setTotalQuestions(10);
        a3.setCorrectCount(7);
        a3.setWrongCount(3);
        a3.setDurationSeconds(190);
        a3.setCoinsEarned(35);
        a3.setCreatedAt("3 ngày trước");
        CategoryModel c3 = new CategoryModel();
        c3.setId(3);
        c3.setName("Vật lý đại cương & Cơ học");
        a3.setCategory(c3);
        a3.setDetails(createSampleQuestions());
        samples.add(a3);

        return samples;
    }

    private List<QuestionModel> createSampleQuestions() {
        List<QuestionModel> qList = new ArrayList<>();
        QuestionModel q1 = new QuestionModel();
        q1.setId(1);
        q1.setContent("Trong Java, từ khóa nào sau đây được sử dụng để kế thừa một lớp (class)?");
        q1.setOptionA("extends");
        q1.setOptionB("implements");
        q1.setOptionC("inherits");
        q1.setOptionD("super");
        q1.setCorrectOption(0);
        q1.setSelectedOption(0);
        q1.setExplanation("Từ khóa 'extends' dùng để kế thừa một class cha. 'implements' dùng để triển khai interface.");
        qList.add(q1);

        QuestionModel q2 = new QuestionModel();
        q2.setId(2);
        q2.setContent("Biến static trong ngôn ngữ Java có đặc điểm gì?");
        q2.setOptionA("Thuộc về lớp (Class) và dùng chung cho mọi đối tượng");
        q2.setOptionB("Mỗi đối tượng có một bản sao riêng");
        q2.setOptionC("Không thể truy cập ngoài package");
        q2.setOptionD("Luôn tự động giải phóng bộ nhớ");
        q2.setCorrectOption(0);
        q2.setSelectedOption(0);
        q2.setExplanation("Biến static thuộc về Class, được cấp phát bộ nhớ khi nạp class và chia sẻ cho toàn bộ instance.");
        qList.add(q2);

        QuestionModel q3 = new QuestionModel();
        q3.setId(3);
        q3.setContent("Interface trong Java có thể chứa phương thức có thân hàm không (Java 8+)?");
        q3.setOptionA("Có, thông qua default method hoặc static method");
        q3.setOptionB("Không bao giờ, interface chỉ chứa hàm trừu tượng");
        q3.setOptionC("Chỉ khi kế thừa từ abstract class");
        q3.setOptionD("Chỉ trong package nội bộ");
        q3.setCorrectOption(0);
        q3.setSelectedOption(1); // wrong
        q3.setExplanation("Kể từ Java 8, Interface có thể chứa 'default method' và 'static method' có phần thân.");
        qList.add(q3);

        return qList;
    }
}
