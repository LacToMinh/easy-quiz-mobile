package com.easyquiz.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.easyquiz.Adapter.ReviewAdapter;
import com.easyquiz.Domain.QuestionModel;
import com.easyquiz.R;
import com.easyquiz.ViewModel.QuizViewModel;
import com.easyquiz.databinding.ActivityQuizReviewBinding;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.List;

public class QuizReviewActivity extends AppCompatActivity {
    private ActivityQuizReviewBinding binding;
    private QuizViewModel viewModel;
    private List<QuestionModel> allQuestions = new ArrayList<>();
    private List<QuestionModel> displayedQuestions = new ArrayList<>();
    private ReviewAdapter adapter;

    private enum FilterMode { ALL, WRONG, CORRECT }
    private FilterMode currentFilter = FilterMode.ALL;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuizReviewBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(QuizViewModel.class);

        setupUI();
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

    private void loadData() {
        ArrayList<QuestionModel> passedList = (ArrayList<QuestionModel>) getIntent().getSerializableExtra("questionList");
        if (passedList != null && !passedList.isEmpty()) {
            allQuestions = passedList;
            updateStats();
            applyFilter();
            return;
        }

        int attemptId = getIntent().getIntExtra("attemptId", -1);
        if (attemptId != -1) {
            binding.progressBar.setVisibility(View.VISIBLE);
            viewModel.loadAttemptDetail(attemptId).observe(this, attempt -> {
                binding.progressBar.setVisibility(View.GONE);
                if (attempt != null && attempt.getDetails() != null && !attempt.getDetails().isEmpty()) {
                    allQuestions = attempt.getDetails();
                } else {
                    allQuestions = new ArrayList<>();
                    android.widget.Toast.makeText(this, "Không có chi tiết câu hỏi cho lượt thi này.", android.widget.Toast.LENGTH_SHORT).show();
                }
                updateStats();
                applyFilter();
            });
        } else {
            binding.progressBar.setVisibility(View.GONE);
            allQuestions = new ArrayList<>();
            updateStats();
            applyFilter();
        }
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
        int rate = total > 0 ? (correctCount * 100 / total) : 0;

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
        binding.filterAllTab.setBackgroundResource(filter == FilterMode.ALL ? R.drawable.bg_chip_filter_dark : R.drawable.bg_chip_filter_white);
        binding.filterAllTab.setTextColor(filter == FilterMode.ALL ? 0xFFFFFFFF : 0xFF64748B);

        binding.filterWrongTab.setBackgroundResource(filter == FilterMode.WRONG ? R.drawable.bg_chip_filter_dark : R.drawable.bg_chip_filter_white);
        binding.filterWrongTab.setTextColor(filter == FilterMode.WRONG ? 0xFFFFFFFF : 0xFF64748B);

        binding.filterCorrectTab.setBackgroundResource(filter == FilterMode.CORRECT ? R.drawable.bg_chip_filter_dark : R.drawable.bg_chip_filter_white);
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

        adapter = new ReviewAdapter(displayedQuestions, (question, pos) -> showAiTutorDialog(question));
        binding.reviewRecyclerview.setAdapter(adapter);
    }

    private void showAiTutorDialog(QuestionModel question) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_ai_tutor, null);
        dialog.setContentView(sheetView);

        TextView titleTxt = sheetView.findViewById(R.id.aiTutorTitleTxt);
        TextView questionTxt = sheetView.findViewById(R.id.aiQuestionTxt);
        TextView introTxt = sheetView.findViewById(R.id.aiIntroTxt);

        titleTxt.setText("Gia Sư Zippy");
        questionTxt.setText(question.getContent());

        String exp = question.getExplanation();
        if (exp == null || exp.trim().isEmpty()) {
            exp = "Đáp án đúng là " + getLetter(question.getCorrectOption()) + ".";
        }
        introTxt.setText(exp);

        sheetView.findViewById(R.id.closeAiBtn).setOnClickListener(v -> dialog.dismiss());
        sheetView.findViewById(R.id.aiUnderstoodBtn).setOnClickListener(v -> dialog.dismiss());

        dialog.show();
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
