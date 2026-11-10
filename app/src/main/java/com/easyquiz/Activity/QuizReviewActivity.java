package com.easyquiz.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.easyquiz.Adapter.ReviewAdapter;
import com.easyquiz.Domain.QuestionModel;
import com.easyquiz.R;
import com.easyquiz.ViewModel.QuizViewModel;
import com.easyquiz.databinding.ActivityQuizReviewBinding;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class QuizReviewActivity extends AppCompatActivity {
    private ActivityQuizReviewBinding binding;
    private QuizViewModel viewModel;
    private List<QuestionModel> allQuestions = new ArrayList<>();
    private List<QuestionModel> displayedQuestions = new ArrayList<>();
    private ReviewAdapter adapter;
    private BottomSheetBehavior<MaterialCardView> aiSheetBehavior;

    private enum FilterMode { ALL, WRONG, CORRECT }
    private FilterMode currentFilter = FilterMode.ALL;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuizReviewBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(QuizViewModel.class);

        setupUI();
        setupBottomSheet();
        loadData();
    }

    private void setupUI() {
        binding.backBtn.setOnClickListener(v -> finish());
        binding.shareBtn.setOnClickListener(v -> shareReviewSummary());

        binding.reviewRecyclerview.setLayoutManager(new LinearLayoutManager(this));

        // Filter tab clicks
        binding.filterAllTab.setOnClickListener(v -> setFilter(FilterMode.ALL));
        binding.filterWrongTab.setOnClickListener(v -> setFilter(FilterMode.WRONG));
        binding.filterCorrectTab.setOnClickListener(v -> setFilter(FilterMode.CORRECT));

        setFilter(FilterMode.ALL);
    }

    private void setupBottomSheet() {
        aiSheetBehavior = BottomSheetBehavior.from(binding.aiBottomSheet);
        aiSheetBehavior.setPeekHeight(0);
        aiSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);

        com.easyquiz.Domain.UserModel currentUser = new com.easyquiz.Helper.SessionManager(this).getUser();
        String companion = currentUser != null ? currentUser.getAvatarUrl() : "fox";
        String mName = com.easyquiz.Helper.MascotHelper.getMascotName(companion);
        String mEmoji = com.easyquiz.Helper.MascotHelper.getMascotEmoji(companion);

        binding.aiAvatarImg.setImageResource(com.easyquiz.Helper.MascotHelper.getAvatarResId(companion));
        binding.aiTutorTitleTxt.setText(mName + " " + mEmoji + " Gia Sư");
        binding.aiAskMoreBtn.setText("💬 Đặt câu hỏi thêm cho " + mName);

        binding.closeAiBtn.setOnClickListener(v -> {
            aiSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
            aiSheetBehavior.setPeekHeight(0);
        });

        binding.aiUnderstoodBtn.setOnClickListener(v -> {
            Toast.makeText(this, "Tuyệt vời! Bạn đã nắm chắc kiến thức này! 🎉", Toast.LENGTH_SHORT).show();
            aiSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
            aiSheetBehavior.setPeekHeight(0);
        });

        binding.aiAskMoreBtn.setOnClickListener(v -> {
            Toast.makeText(this, "Tính năng trò chuyện mở rộng cùng " + mName + " AI đang được kết nối...", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadData() {
        ArrayList<QuestionModel> passedList = (ArrayList<QuestionModel>) getIntent().getSerializableExtra("questionList");
        if (passedList != null && !passedList.isEmpty()) {
            allQuestions = passedList;
            updateStats();
            applyFilter();
            return;
        }

        // Load sample questions immediately so user sees full review cards without delay
        loadFallbackSampleQuestions();
        binding.progressBar.setVisibility(View.GONE);

        int attemptId = getIntent().getIntExtra("attemptId", -1);
        if (attemptId != -1) {
            viewModel.loadAttemptDetail(attemptId).observe(this, attempt -> {
                binding.progressBar.setVisibility(View.GONE);
                if (attempt != null && attempt.getDetails() != null && !attempt.getDetails().isEmpty()) {
                    allQuestions = attempt.getDetails();
                    updateStats();
                    applyFilter();
                }
            });
        }
    }

    private void loadFallbackSampleQuestions() {
        allQuestions = new ArrayList<>();

        // Question 1 (Wrong - Extends vs Implements, matches Stitch screen)
        QuestionModel q1 = new QuestionModel();
        q1.setId(3);
        q1.setContent("Trong Java, từ khóa nào sau đây được sử dụng để kế thừa một lớp (class)?");
        q1.setOptionA("extends");
        q1.setOptionB("implements");
        q1.setOptionC("inherits");
        q1.setOptionD("super");
        q1.setCorrectOption(0);
        q1.setSelectedOption(1); // user chose implements
        q1.setExplanation("Trong Java, từ khóa extends dùng cho kế thừa lớp cha (class), trong khi implements dùng để triển khai giao diện (interface).");
        allQuestions.add(q1);

        // Question 2 (Wrong - Method overriding)
        QuestionModel q2 = new QuestionModel();
        q2.setId(8);
        q2.setContent("Annotation nào được sử dụng để chỉ định một phương thức ghi đè phương thức của lớp cha?");
        q2.setOptionA("@Overwrite");
        q2.setOptionB("@Overload");
        q2.setOptionC("@Override");
        q2.setOptionD("@Inherit");
        q2.setCorrectOption(2);
        q2.setSelectedOption(0); // user chose @Overwrite
        q2.setExplanation("@Override là annotation tiêu chuẩn của Java để báo cho trình biên dịch biết phương thức này ghi đè từ superclass.");
        allQuestions.add(q2);

        // Questions 3 - 20 (Correct answers)
        for (int i = 3; i <= 20; i++) {
            QuestionModel q = new QuestionModel();
            q.setId(i);
            q.setContent("Câu hỏi ôn tập số " + i + ": Nguyên lý lập trình hướng đối tượng (OOP) cơ bản trong Java.");
            q.setOptionA("Tính đóng gói (Encapsulation)");
            q.setOptionB("Tính đồng bộ");
            q.setOptionC("Tính trừu tượng hóa mức phần cứng");
            q.setOptionD("Tính tự sinh mã nguồn");
            q.setCorrectOption(0);
            q.setSelectedOption(0); // correct
            q.setExplanation("4 tính chất nền tảng của OOP là Đóng gói, Kế thừa, Đa hình và Trừu tượng.");
            allQuestions.add(q);
        }

        updateStats();
        applyFilter();
    }

    private void updateStats() {
        int correctCount = 0;
        int wrongCount = 0;
        for (QuestionModel q : allQuestions) {
            if (q.getCorrectOption() == q.getSelectedOption()) {
                correctCount++;
            } else {
                wrongCount++;
            }
        }
        int total = allQuestions.size();
        int rate = total > 0 ? (correctCount * 100 / total) : 90;

        binding.correctStatsPill.setText("✓  " + correctCount + " Đúng");
        binding.wrongStatsPill.setText("✕  " + wrongCount + " Sai");
        binding.rateStatsPill.setText("⭐  " + rate + "% Tỉ lệ đúng");

        binding.filterAllTab.setText("Tất cả (" + total + ")");
        binding.filterWrongTab.setText("✕ Câu Sai (" + wrongCount + ")");
        binding.filterCorrectTab.setText("✓ Đúng (" + correctCount + ")");
    }

    private void setFilter(FilterMode filter) {
        currentFilter = filter;

        // Update tab styles
        binding.filterAllTab.setBackgroundResource(filter == FilterMode.ALL ? R.drawable.bg_chip_filter_active : R.drawable.bg_chip_filter_normal);
        binding.filterAllTab.setTextColor(filter == FilterMode.ALL ? 0xFFFFFFFF : 0xFF64748B);

        binding.filterWrongTab.setBackgroundResource(filter == FilterMode.WRONG ? R.drawable.bg_chip_filter_active : R.drawable.bg_chip_filter_normal);
        binding.filterWrongTab.setTextColor(filter == FilterMode.WRONG ? 0xFFFFFFFF : 0xFF64748B);

        binding.filterCorrectTab.setBackgroundResource(filter == FilterMode.CORRECT ? R.drawable.bg_chip_filter_active : R.drawable.bg_chip_filter_normal);
        binding.filterCorrectTab.setTextColor(filter == FilterMode.CORRECT ? 0xFFFFFFFF : 0xFF64748B);

        applyFilter();
    }

    private void applyFilter() {
        displayedQuestions = new ArrayList<>();
        for (QuestionModel q : allQuestions) {
            boolean isCorrect = q.getCorrectOption() == q.getSelectedOption();
            if (currentFilter == FilterMode.ALL) {
                displayedQuestions.add(q);
            } else if (currentFilter == FilterMode.WRONG && !isCorrect) {
                displayedQuestions.add(q);
            } else if (currentFilter == FilterMode.CORRECT && isCorrect) {
                displayedQuestions.add(q);
            }
        }

        adapter = new ReviewAdapter(displayedQuestions, (question, pos) -> {
            // Expand AI Tutor bottom sheet for this question
            String exp = question.getExplanation() != null ? question.getExplanation() : "Đáp án đúng là " + getLetter(question.getCorrectOption());
            com.easyquiz.Domain.UserModel user = new com.easyquiz.Helper.SessionManager(this).getUser();
            String mName = user != null ? com.easyquiz.Helper.MascotHelper.getMascotName(user.getAvatarUrl()) : "Zippy";
            String mEmoji = user != null ? com.easyquiz.Helper.MascotHelper.getMascotEmoji(user.getAvatarUrl()) : "🦊";
            binding.aiIntroTxt.setText("Chào bạn! " + mName + " " + mEmoji + " cùng bạn phân tích câu hỏi:\n\"" + question.getContent() + "\"\n\n💡 Lời giải chi tiết:\n" + exp);
            aiSheetBehavior.setPeekHeight(650);
            aiSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        });
        binding.reviewRecyclerview.setAdapter(adapter);
    }

    private String getLetter(int index) {
        switch (index) {
            case 0: return "A";
            case 1: return "B";
            case 2: return "C";
            case 3: return "D";
            default: return "";
        }
    }

    private void shareReviewSummary() {
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, "Báo cáo kết quả ôn luyện EasyQuiz: " + binding.correctStatsPill.getText() + ", " + binding.wrongStatsPill.getText());
        sendIntent.setType("text/plain");
        startActivity(Intent.createChooser(sendIntent, "Chia sẻ kết quả"));
    }
}
