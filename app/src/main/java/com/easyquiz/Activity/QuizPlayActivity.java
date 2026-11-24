package com.easyquiz.Activity;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.easyquiz.Domain.CategoryModel;
import com.easyquiz.Domain.QuestionModel;
import com.easyquiz.Helper.CountDownHelper;
import com.easyquiz.Network.Dto.AttemptDto;
import com.easyquiz.R;
import com.easyquiz.ViewModel.QuizViewModel;
import com.easyquiz.databinding.ActivityQuizPlayBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuizPlayActivity extends AppCompatActivity {
    private ActivityQuizPlayBinding binding;
    private QuizViewModel viewModel;
    private CountDownHelper countDownHelper;

    private CategoryModel category;
    private final List<QuestionModel> questionList = new ArrayList<>();
    private int currentIndex = 0;
    private long startTimeMillis;
    private int totalDurationSeconds = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuizPlayBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(QuizViewModel.class);
        countDownHelper = new CountDownHelper();
        startTimeMillis = System.currentTimeMillis();

        category = (CategoryModel) getIntent().getSerializableExtra("category");
        if (category == null) {
            category = new CategoryModel(1, "Lập trình Java", "Ôn tập trắc nghiệm", "ic_quiz_default", "#FF6B35", 10, 95);
        }

        String catEmoji = "📖 ";
        String cLower = category.getName() != null ? category.getName().toLowerCase() : "";
        if (cLower.contains("vật lý") || cLower.contains("vat ly")) catEmoji = "⚡ ";
        else if (cLower.contains("hóa") || cLower.contains("hoa")) catEmoji = "🧪 ";
        else if (cLower.contains("toán") || cLower.contains("math")) catEmoji = "📐 ";
        else if (cLower.contains("anh") || cLower.contains("english") || cLower.contains("ielts")) catEmoji = "🌐 ";
        else if (cLower.contains("sử") || cLower.contains("history")) catEmoji = "📚 ";
        else if (cLower.contains("lập trình") || cLower.contains("java") || cLower.contains("mạng") || cLower.contains("code")) catEmoji = "💻 ";
        binding.categoryNameTxt.setText(catEmoji + category.getName() + " • Mức độ: Trung bình");

        com.easyquiz.Domain.UserModel currentUser = new com.easyquiz.Helper.SessionManager(this).getUser();
        if (currentUser != null) {
            String name = currentUser.getFullName() != null && !currentUser.getFullName().trim().isEmpty()
                    ? currentUser.getFullName().trim() : "Học viên";
            binding.cheerAvatarImg.setText(com.easyquiz.Adapter.LeaderboardAdapter.extractInitial(name));
            binding.mascotNameTxt.setText(name + " 🎓");
        }

        setupListeners();
        loadQuestions();
        startTimer();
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

    private void startTimer() {
        // Đếm ngược 10 phút (600.000 ms)
        countDownHelper.start(600000, 1000, new CountDownHelper.TimerListener() {
            @Override
            public void onTick(long millisUntilFinished, String formattedTime) {
                binding.timerTxt.setText(formattedTime);
            }

            @Override
            public void onFinish() {
                Toast.makeText(QuizPlayActivity.this, "Đã hết thời gian làm bài!", Toast.LENGTH_SHORT).show();
                submitQuiz();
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

        // Cập nhật câu cổ vũ của mascot
        if (currentIndex < 3) {
            binding.mascotCheerTxt.setText("Bắt đầu bài thi nào! Hãy tự tin nhé 🚀");
        } else if (currentIndex < questionList.size() - 2) {
            binding.mascotCheerTxt.setText("Cố lên! Bạn đang làm rất tốt ✨");
        } else {
            binding.mascotCheerTxt.setText("Sắp về đích rồi! Cố gắng đạt điểm tối đa nào 🏆");
        }

        updateBookmarkIcon(q.isBookmarked());
        updateOptionStyles(q.getSelectedOption());
        renderQuestionNavJumpBar();

        // Cập nhật trạng thái các nút chuyển câu
        binding.prevBtn.setEnabled(currentIndex > 0);
        binding.prevBtn.setAlpha(currentIndex > 0 ? 1.0f : 0.4f);

        if (currentIndex == questionList.size() - 1) {
            binding.nextBtn.setText("Nộp bài thi →");
        } else {
            binding.nextBtn.setText("Câu tiếp theo →");
        }
    }

    private void updateOptionStyles(int selected) {
        // Reset all 4 options to clean inactive state
        resetOptionCard(binding.optionLayoutA, binding.badgeA, binding.optionTxtA, binding.selectedStatusTxtA, binding.radioA,
                R.drawable.bg_badge_a_normal, Color.parseColor("#E11D48"));
        resetOptionCard(binding.optionLayoutB, binding.badgeB, binding.optionTxtB, binding.selectedStatusTxtB, binding.radioB,
                R.drawable.bg_badge_b_normal, Color.parseColor("#2563EB"));
        resetOptionCard(binding.optionLayoutC, binding.badgeC, binding.optionTxtC, binding.selectedStatusTxtC, binding.radioC,
                R.drawable.bg_badge_c_normal, Color.parseColor("#D97706"));
        resetOptionCard(binding.optionLayoutD, binding.badgeD, binding.optionTxtD, binding.selectedStatusTxtD, binding.radioD,
                R.drawable.bg_badge_d_normal, Color.parseColor("#9333EA"));

        // Highlight selected option with Vibrant Green border, fill, status tag, and radio
        if (selected == 0) {
            setSelectedOptionCard(binding.optionLayoutA, binding.badgeA, binding.optionTxtA, binding.selectedStatusTxtA, binding.radioA,
                    R.drawable.bg_badge_a_normal, Color.parseColor("#E11D48"));
        } else if (selected == 1) {
            setSelectedOptionCard(binding.optionLayoutB, binding.badgeB, binding.optionTxtB, binding.selectedStatusTxtB, binding.radioB,
                    R.drawable.bg_badge_b_normal, Color.parseColor("#2563EB"));
        } else if (selected == 2) {
            setSelectedOptionCard(binding.optionLayoutC, binding.badgeC, binding.optionTxtC, binding.selectedStatusTxtC, binding.radioC,
                    R.drawable.bg_badge_c_normal, Color.parseColor("#D97706"));
        } else if (selected == 3) {
            setSelectedOptionCard(binding.optionLayoutD, binding.badgeD, binding.optionTxtD, binding.selectedStatusTxtD, binding.radioD,
                    R.drawable.bg_badge_d_normal, Color.parseColor("#9333EA"));
        }
    }

    private void resetOptionCard(View layout, TextView badge, TextView text, TextView statusTxt, android.widget.ImageView radio,
                                int bgBadgeRes, int badgeColor) {
        layout.setBackgroundResource(R.drawable.bg_option_card_inactive);
        badge.setBackgroundResource(bgBadgeRes);
        badge.setTextColor(badgeColor);
        text.setTextColor(Color.parseColor("#1E1B18"));
        statusTxt.setVisibility(View.GONE);
        radio.setImageResource(R.drawable.bg_radio_inactive);
    }

    private void setSelectedOptionCard(View layout, TextView badge, TextView text, TextView statusTxt, android.widget.ImageView radio,
                                       int bgBadgeRes, int badgeColor) {
        layout.setBackgroundResource(R.drawable.bg_option_card_active);
        badge.setBackgroundResource(bgBadgeRes);
        badge.setTextColor(badgeColor);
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

        // Bouncy spring animation on card tap
        View selectedLayout = null;
        android.widget.ImageView selectedRadio = null;
        if (optionIndex == 0) { selectedLayout = binding.optionLayoutA; selectedRadio = binding.radioA; }
        else if (optionIndex == 1) { selectedLayout = binding.optionLayoutB; selectedRadio = binding.radioB; }
        else if (optionIndex == 2) { selectedLayout = binding.optionLayoutC; selectedRadio = binding.radioC; }
        else if (optionIndex == 3) { selectedLayout = binding.optionLayoutD; selectedRadio = binding.radioD; }

        if (selectedLayout != null) {
            selectedLayout.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
            final View v = selectedLayout;
            v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(80).withEndAction(() ->
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).setInterpolator(new android.view.animation.OvershootInterpolator(2.0f)).start()
            ).start();
        }

        if (selectedRadio != null) {
            selectedRadio.setScaleX(0.2f);
            selectedRadio.setScaleY(0.2f);
            selectedRadio.animate().scaleX(1.0f).scaleY(1.0f).setDuration(180).setInterpolator(new android.view.animation.OvershootInterpolator(2.5f)).start();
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

        binding.bookmarkBtn.setOnClickListener(v -> {
            if (questionList.isEmpty()) return;
            QuestionModel q = questionList.get(currentIndex);
            boolean newStatus = !q.isBookmarked();
            q.setBookmarked(newStatus);
            updateBookmarkIcon(newStatus);
            viewModel.toggleBookmark(q.getId(), newStatus);
            Toast.makeText(this, newStatus ? "Đã lưu câu hỏi vào Bookmark ⭐" : "Đã bỏ lưu câu hỏi", Toast.LENGTH_SHORT).show();
        });

        binding.hintBtn.setOnClickListener(v -> {
            if (questionList.isEmpty()) return;
            QuestionModel q = questionList.get(currentIndex);
            String explanation = q.getExplanation() != null ? q.getExplanation() : "Hãy nhớ lại lý thuyết cốt lõi của bài học để chọn đáp án đúng nhất!";
            new MaterialAlertDialogBuilder(this)
                    .setTitle("💡 Gợi ý giải đố")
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

    private void updateBookmarkIcon(boolean isBookmarked) {
        binding.bookmarkIcon.setImageResource(R.drawable.ic_kid_star);
        binding.bookmarkIcon.setImageTintList(ColorStateList.valueOf(
                isBookmarked ? Color.parseColor("#FAC52E") : Color.parseColor("#94A3B8")));
    }

    private void confirmSubmit() {
        int unansweredCount = 0;
        for (QuestionModel q : questionList) {
            if (q.getSelectedOption() == -1) unansweredCount++;
        }

        String msg = "Bạn đã sẵn sàng nộp bài thi?";
        if (unansweredCount > 0) {
            msg = "Bạn còn " + unansweredCount + " câu chưa trả lời. Bạn có chắc muốn nộp bài?";
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Nộp bài thi")
                .setMessage(msg)
                .setPositiveButton("Nộp ngay", (dialog, which) -> submitQuiz())
                .setNegativeButton("Kiểm tra lại", null)
                .show();
    }

    private void submitQuiz() {
        countDownHelper.cancel();
        totalDurationSeconds = (int) ((System.currentTimeMillis() - startTimeMillis) / 1000);

        List<AttemptDto.AnswerItem> answers = new ArrayList<>();
        for (QuestionModel q : questionList) {
            answers.add(new AttemptDto.AnswerItem(q.getId(), q.getSelectedOption()));
        }

        AttemptDto.SubmitRequest req = new AttemptDto.SubmitRequest(category.getId(), totalDurationSeconds, answers);

        binding.nextBtn.setEnabled(false);
        binding.nextBtn.setText("Đang chấm điểm...");

        viewModel.submitQuiz(req).observe(this, response -> {
            AttemptDto.SubmitResponse finalResp = response;
            if (finalResp == null) {
                // Tự động chấm điểm dự phòng chuẩn xác nếu server offline
                int correctCount = 0;
                int wrongCount = 0;
                for (QuestionModel q : questionList) {
                    if (q.getSelectedOption() == q.getCorrectOption()) {
                        correctCount++;
                    } else {
                        wrongCount++;
                    }
                }
                int total = questionList.size() > 0 ? questionList.size() : 10;
                int score = (correctCount * 100) / total;
                finalResp = new AttemptDto.SubmitResponse(
                        "Đã hoàn thành bài thi!", -(int) (System.currentTimeMillis() % 1000000),
                        score, total, correctCount, wrongCount,
                        totalDurationSeconds, score == 100, null
                );
            }

            // Lưu lịch sử làm bài thật vào máy theo đúng userId hiện tại
            int currentUserId = new com.easyquiz.Helper.SessionManager(this).getCurrentUserId();
            com.easyquiz.Domain.QuizAttemptModel savedAttempt = new com.easyquiz.Domain.QuizAttemptModel();
            savedAttempt.setId(finalResp.getAttemptId());
            savedAttempt.setUserId(currentUserId);
            savedAttempt.setCategoryId(category.getId());
            savedAttempt.setScore((int) Math.round(finalResp.getScore()));
            savedAttempt.setTotalQuestions(finalResp.getTotalQuestions() > 0 ? finalResp.getTotalQuestions() : questionList.size());
            savedAttempt.setCorrectCount(finalResp.getCorrectCount());
            savedAttempt.setWrongCount(finalResp.getWrongCount());
            savedAttempt.setDurationSeconds(totalDurationSeconds);
            savedAttempt.setPerfect(finalResp.isPerfect());
            savedAttempt.setCreatedAt(new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(new java.util.Date()));
            savedAttempt.setCategory(category);
            savedAttempt.setDetails(new ArrayList<>(questionList));
            com.easyquiz.Helper.LocalHistoryHelper.saveAttempt(this, currentUserId, savedAttempt);

            Intent intent = new Intent(QuizPlayActivity.this, QuizResultActivity.class);
            intent.putExtra("submitResponse", finalResp);
            intent.putExtra("questionList", new ArrayList<>(questionList));
            intent.putExtra("category", category);
            startActivity(intent);
            finish();
        });
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownHelper != null) {
            countDownHelper.cancel();
        }
    }
}
