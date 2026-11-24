package com.easyquiz.Activity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.easyquiz.Domain.CategoryModel;
import com.easyquiz.Domain.QuestionModel;
import com.easyquiz.Domain.QuizAttemptModel;
import com.easyquiz.Helper.LocalHistoryHelper;
import com.easyquiz.Helper.SessionManager;
import com.easyquiz.Network.Dto.AttemptDto;
import com.easyquiz.R;
import com.easyquiz.ViewModel.QuizViewModel;
import com.easyquiz.databinding.ActivityQuizPlayBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class QuizPlayActivity extends AppCompatActivity {
    private final List<QuestionModel> questionList = new ArrayList<>();
    private ActivityQuizPlayBinding binding;
    private QuizViewModel viewModel;
    private CategoryModel category;
    private int currentIndex = 0;
    private long startTimeMillis;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuizPlayBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(QuizViewModel.class);
        startTimeMillis = System.currentTimeMillis();

        category = (CategoryModel) getIntent().getSerializableExtra("category");
        if (category == null) {
            category = new CategoryModel(1, "Lập trình Java", "Ôn tập trắc nghiệm", "ic_quiz_default", "#FF6B35", 10, 95);
        }

        binding.categoryNameTxt.setText(category.getName());

        setupListeners();
        loadQuestions();
    }

    private void loadQuestions() {
        viewModel.loadQuestions(category.getId()).observe(this, questions -> {
            if (questions != null && !questions.isEmpty()) {
                questionList.clear();
                questionList.addAll(questions);
                // Đảo ngẫu nhiên thứ tự câu hỏi để tránh học vẹt
                Collections.shuffle(questionList);
                binding.quizProgressBar.setMax(questionList.size());
                renderQuestionNavJumpBar();
                showQuestion(0);
            } else {
                binding.questionTxt.setText("Chưa có câu hỏi cho danh mục này.");
            }
        });
    }

    private void renderQuestionNavJumpBar() {
        binding.questionNavContainer.removeAllViews();
        int size = dpToPx(34);
        int margin = dpToPx(4);

        for (int i = 0; i < questionList.size(); i++) {
            final int targetIndex = i;
            TextView navCircle = new TextView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            lp.setMargins(margin, 0, margin, 0);
            navCircle.setLayoutParams(lp);
            navCircle.setGravity(Gravity.CENTER);
            navCircle.setTextSize(12f);
            navCircle.setTypeface(null, android.graphics.Typeface.BOLD);

            QuestionModel q = questionList.get(i);
            if (i == currentIndex) {
                navCircle.setBackgroundResource(R.drawable.bg_nav_circle_current);
                navCircle.setTextColor(Color.WHITE);
                navCircle.setText(String.valueOf(i + 1));
            } else if (q.getSelectedOption() != -1) {
                navCircle.setBackgroundResource(R.drawable.bg_nav_circle_answered);
                navCircle.setTextColor(Color.parseColor("#2E5E1B"));
                navCircle.setText("✓");
            } else {
                navCircle.setBackgroundResource(R.drawable.bg_circle_button_white);
                navCircle.setTextColor(Color.parseColor("#4A6B3E"));
                navCircle.setText(String.valueOf(i + 1));
            }

            navCircle.setOnClickListener(v -> showQuestion(targetIndex));
            binding.questionNavContainer.addView(navCircle);
        }
    }

    private void showQuestion(int index) {
        if (index < 0 || index >= questionList.size()) return;

        currentIndex = index;
        QuestionModel q = questionList.get(index);

        binding.questionCountTxt.setText("Câu " + (index + 1) + "/" + questionList.size());
        binding.quizProgressBar.setProgress(index + 1);
        binding.questionTxt.setText(q.getContent());

        binding.optionTxtA.setText(q.getOptionA());
        binding.optionTxtB.setText(q.getOptionB());
        binding.optionTxtC.setText(q.getOptionC());
        binding.optionTxtD.setText(q.getOptionD());

        updateOptionStyles(q.getSelectedOption());
        renderQuestionNavJumpBar();

        binding.prevBtn.setEnabled(currentIndex > 0);
        binding.prevBtn.setAlpha(currentIndex > 0 ? 1.0f : 0.4f);

        if (currentIndex == questionList.size() - 1) {
            binding.nextBtn.setText("Nộp bài thi →");
        } else {
            binding.nextBtn.setText("Câu tiếp theo →");
        }
    }

    private void updateOptionStyles(int selected) {
        resetOptionCard(binding.optionLayoutA, binding.optionTxtA, binding.selectedStatusTxtA, binding.radioA);
        resetOptionCard(binding.optionLayoutB, binding.optionTxtB, binding.selectedStatusTxtB, binding.radioB);
        resetOptionCard(binding.optionLayoutC, binding.optionTxtC, binding.selectedStatusTxtC, binding.radioC);
        resetOptionCard(binding.optionLayoutD, binding.optionTxtD, binding.selectedStatusTxtD, binding.radioD);

        if (selected == 0) {
            setSelectedOptionCard(binding.optionLayoutA, binding.optionTxtA, binding.selectedStatusTxtA, binding.radioA);
        } else if (selected == 1) {
            setSelectedOptionCard(binding.optionLayoutB, binding.optionTxtB, binding.selectedStatusTxtB, binding.radioB);
        } else if (selected == 2) {
            setSelectedOptionCard(binding.optionLayoutC, binding.optionTxtC, binding.selectedStatusTxtC, binding.radioC);
        } else if (selected == 3) {
            setSelectedOptionCard(binding.optionLayoutD, binding.optionTxtD, binding.selectedStatusTxtD, binding.radioD);
        }
    }

    private void resetOptionCard(View layout, TextView text, TextView statusTxt, ImageView radio) {
        layout.setBackgroundResource(R.drawable.bg_option_card_inactive);
        text.setTextColor(Color.parseColor("#1E1B18"));
        statusTxt.setVisibility(View.GONE);
        radio.setImageResource(R.drawable.bg_radio_inactive);
    }

    private void setSelectedOptionCard(View layout, TextView text, TextView statusTxt, ImageView radio) {
        layout.setBackgroundResource(R.drawable.bg_option_card_active);
        text.setTextColor(Color.parseColor("#2E6815"));
        statusTxt.setVisibility(View.VISIBLE);
        radio.setImageResource(R.drawable.bg_radio_active);
    }

    private void selectOption(int optionIndex) {
        if (questionList.isEmpty()) return;
        QuestionModel q = questionList.get(currentIndex);
        q.setSelectedOption(optionIndex);
        updateOptionStyles(optionIndex);
        renderQuestionNavJumpBar();

        View selectedLayout = null;
        ImageView selectedRadio = null;
        if (optionIndex == 0) {
            selectedLayout = binding.optionLayoutA;
            selectedRadio = binding.radioA;
        } else if (optionIndex == 1) {
            selectedLayout = binding.optionLayoutB;
            selectedRadio = binding.radioB;
        } else if (optionIndex == 2) {
            selectedLayout = binding.optionLayoutC;
            selectedRadio = binding.radioC;
        } else if (optionIndex == 3) {
            selectedLayout = binding.optionLayoutD;
            selectedRadio = binding.radioD;
        }

        if (selectedLayout != null) {
            selectedLayout.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            final View v = selectedLayout;
            v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(80).withEndAction(() ->
                    v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).setInterpolator(new OvershootInterpolator(2.0f)).start()
            ).start();
        }

        if (selectedRadio != null) {
            selectedRadio.setScaleX(0.2f);
            selectedRadio.setScaleY(0.2f);
            selectedRadio.animate().scaleX(1.0f).scaleY(1.0f).setDuration(180).setInterpolator(new OvershootInterpolator(2.5f)).start();
        }
    }

    private void setupListeners() {
        binding.optionLayoutA.setOnClickListener(v -> selectOption(0));
        binding.optionLayoutB.setOnClickListener(v -> selectOption(1));
        binding.optionLayoutC.setOnClickListener(v -> selectOption(2));
        binding.optionLayoutD.setOnClickListener(v -> selectOption(3));

        binding.prevBtn.setOnClickListener(v -> {
            if (currentIndex > 0) showQuestion(currentIndex - 1);
        });

        binding.nextBtn.setOnClickListener(v -> {
            if (currentIndex < questionList.size() - 1) {
                showQuestion(currentIndex + 1);
            } else {
                confirmSubmit();
            }
        });

        binding.hintBtn.setOnClickListener(v -> {
            if (questionList.isEmpty()) return;
            QuestionModel q = questionList.get(currentIndex);
            String explanation = q.getExplanation() != null ? q.getExplanation() : "Hãy nhớ lại lý thuyết cốt lõi của bài học để chọn đáp án đúng nhất!";
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Gợi ý")
                    .setMessage(explanation)
                    .setPositiveButton("Đã hiểu", (dialog, which) -> dialog.dismiss())
                    .show();
        });

        binding.closeBtn.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Thoát bài thi?")
                    .setMessage("Kết quả hiện tại sẽ không được lưu nếu bạn thoát ngay bây giờ.")
                    .setPositiveButton("Thoát", (dialog, which) -> finish())
                    .setNegativeButton("Làm tiếp", null)
                    .show();
        });
    }

    private void confirmSubmit() {
        int unansweredCount = 0;
        for (QuestionModel q : questionList) {
            if (q.getSelectedOption() == -1) unansweredCount++;
        }

        String msg = unansweredCount > 0
                ? "Bạn còn " + unansweredCount + " câu chưa trả lời. Bạn có chắc muốn nộp bài?"
                : "Bạn đã sẵn sàng nộp bài thi?";

        new MaterialAlertDialogBuilder(this)
                .setTitle("Nộp bài thi")
                .setMessage(msg)
                .setPositiveButton("Nộp ngay", (dialog, which) -> submitQuiz())
                .setNegativeButton("Kiểm tra lại", null)
                .show();
    }

    private void submitQuiz() {
        int totalDurationSeconds = (int) ((System.currentTimeMillis() - startTimeMillis) / 1000);

        List<AttemptDto.AnswerItem> answers = new ArrayList<>();
        for (QuestionModel q : questionList) {
            answers.add(new AttemptDto.AnswerItem(q.getId(), q.getSelectedOption()));
        }

        AttemptDto.SubmitRequest req = new AttemptDto.SubmitRequest(category.getId(), totalDurationSeconds, answers);

        binding.nextBtn.setEnabled(false);
        binding.nextBtn.setText("Đang chấm điểm...");

        viewModel.submitQuiz(req).observe(this, response -> {
            if (response == null) return;

            int currentUserId = new SessionManager(this).getCurrentUserId();
            QuizAttemptModel savedAttempt = new QuizAttemptModel();
            savedAttempt.setId(response.getAttemptId());
            savedAttempt.setUserId(currentUserId);
            savedAttempt.setCategoryId(category.getId());
            savedAttempt.setScore(response.getScore());
            savedAttempt.setTotalQuestions(response.getTotalQuestions() > 0 ? response.getTotalQuestions() : questionList.size());
            savedAttempt.setCorrectCount(response.getCorrectCount());
            savedAttempt.setWrongCount(response.getWrongCount());
            savedAttempt.setDurationSeconds(totalDurationSeconds);
            savedAttempt.setPerfect(response.isPerfect());
            savedAttempt.setCreatedAt(new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date()));
            savedAttempt.setCategory(category);
            savedAttempt.setDetails(new ArrayList<>(questionList));
            LocalHistoryHelper.saveAttempt(this, currentUserId, savedAttempt);

            Intent intent = new Intent(QuizPlayActivity.this, QuizResultActivity.class);
            intent.putExtra("submitResponse", response);
            intent.putExtra("questionList", new ArrayList<>(questionList));
            intent.putExtra("category", category);
            startActivity(intent);
            finish();
        });
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
