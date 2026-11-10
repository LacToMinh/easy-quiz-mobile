package com.easyquiz.Activity;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.easyquiz.Domain.CategoryModel;
import com.easyquiz.Domain.QuestionModel;
import com.easyquiz.Network.Dto.AttemptDto;
import com.easyquiz.databinding.ActivityQuizResultBinding;

import java.util.ArrayList;
import java.util.Locale;

public class QuizResultActivity extends AppCompatActivity {
    private ActivityQuizResultBinding binding;
    private AttemptDto.SubmitResponse result;
    private ArrayList<QuestionModel> questionList;
    private CategoryModel category;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuizResultBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        result = (AttemptDto.SubmitResponse) getIntent().getSerializableExtra("submitResponse");
        questionList = (ArrayList<QuestionModel>) getIntent().getSerializableExtra("questionList");
        category = (CategoryModel) getIntent().getSerializableExtra("category");

        displayResult();
        setupClickListeners();
        playEntranceAnimations();
    }

    private void displayResult() {
        int score = 90;
        int correctCount = 18;
        int wrongCount = 2;
        int totalQuestions = 20;
        int durationSeconds = 452; // 07:32
        int coinsEarned = 50;
        int xpEarned = 120;
        int streakDays = 5;

        if (result != null) {
            score = (int) Math.round(result.getScore());
            correctCount = result.getCorrectCount();
            wrongCount = result.getWrongCount();
            totalQuestions = correctCount + wrongCount;
            if (totalQuestions == 0) totalQuestions = 10;
            durationSeconds = result.getDurationSeconds();
            coinsEarned = result.getCoinsEarned();
            xpEarned = correctCount * 10 + 20;
        } else {
            // Check if passed via standard primitive intent extras
            if (getIntent().hasExtra("score")) {
                score = getIntent().getIntExtra("score", 90);
                correctCount = getIntent().getIntExtra("correct", 18);
                wrongCount = getIntent().getIntExtra("wrong", 2);
                totalQuestions = getIntent().getIntExtra("total", 20);
                durationSeconds = getIntent().getIntExtra("duration", 452);
            }
        }

        int percentage = (totalQuestions > 0) ? (correctCount * 100 / totalQuestions) : score;

        // Cập nhật xu tích lũy và chuỗi streak vào Session
        com.easyquiz.Helper.SessionManager sessionManager = new com.easyquiz.Helper.SessionManager(this);
        if (coinsEarned > 0) {
            sessionManager.addCoins(coinsEarned);
        }
        com.easyquiz.Domain.UserModel currentUser = sessionManager.getUser();
        if (currentUser != null) {
            streakDays = currentUser.getStreakDays();
            String comp = currentUser.getAvatarUrl();
            binding.mascotTrophyImg.setImageResource(com.easyquiz.R.drawable.img_student_trophy_win);
        }

        // Cập nhật điểm kỷ lục cao nhất của danh mục vào Room DB
        if (category != null && percentage > category.getHighScore()) {
            category.setHighScore(percentage);
            com.easyquiz.Repository.CategoryRepository categoryRepo = new com.easyquiz.Repository.CategoryRepository(this);
            categoryRepo.updateCategoryHighScore(category.getId(), percentage);
        }

        // Circular progress
        binding.scoreCircularProgress.setProgress(percentage);
        binding.scorePercentageTxt.setText(percentage + "%");

        // Reward pills
        binding.rewardCoinsTxt.setText("+" + coinsEarned + " Xu");
        binding.rewardXpTxt.setText("+" + xpEarned + " XP");
        binding.rewardStreakTxt.setText(streakDays + " Ngày");

        // Summary details
        binding.scoreSummaryTxt.setText(String.format(Locale.getDefault(), "%d / %d câu trả lời đúng", correctCount, totalQuestions));

        // Stat mini cards
        binding.correctCountTxt.setText(String.format(Locale.getDefault(), "%02d", correctCount));
        binding.wrongCountTxt.setText(String.format(Locale.getDefault(), "%02d", wrongCount));

        int minutes = durationSeconds / 60;
        int seconds = durationSeconds % 60;
        binding.durationTxt.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));

        // Rank pill and Titles based on score
        if (percentage >= 90) {
            binding.achievementBadgeTxt.setText("🏆  Tuyệt Đỉnh Xuất Sắc! 🎉");
            binding.resultTitleTxt.setText("Perfect Scorer!");
            binding.resultDescTxt.setText("Bạn vừa lập kỷ lục điểm mới cho học phần ôn thi này.");
            binding.rankPillTxt.setText("🏅 Hạng S • Xuất sắc");
            binding.scoreCompareTxt.setText("Bạn nhanh hơn 94% học viên cùng tham gia kỳ thi này.");
        } else if (percentage >= 75) {
            binding.achievementBadgeTxt.setText("🌟  Thành Tích Giỏi! 👏");
            binding.resultTitleTxt.setText("Great Performance!");
            binding.resultDescTxt.setText("Kiến thức rất vững vàng, chỉ thiếu một chút nữa là hoàn hảo!");
            binding.rankPillTxt.setText("🥇 Hạng A • Giỏi");
            binding.scoreCompareTxt.setText("Bạn nhanh hơn 82% học viên cùng tham gia kỳ thi này.");
        } else if (percentage >= 50) {
            binding.achievementBadgeTxt.setText("💪  Đã Vượt Qua! 👍");
            binding.resultTitleTxt.setText("Well Done!");
            binding.resultDescTxt.setText("Bạn đã hoàn thành bài thi với điểm số đạt chuẩn.");
            binding.rankPillTxt.setText("🥈 Hạng B • Khá");
            binding.scoreCompareTxt.setText("Bạn nhanh hơn 58% học viên cùng tham gia kỳ thi này.");
        } else {
            binding.achievementBadgeTxt.setText("🔥  Cố Gắng Lên Nào! 💪");
            binding.resultTitleTxt.setText("Keep Practicing!");
            binding.resultDescTxt.setText("Đừng nản lòng, ôn tập lại các câu sai để bứt phá nhé.");
            binding.rankPillTxt.setText("🥉 Hạng C • Cần rèn luyện");
            binding.scoreCompareTxt.setText("Hãy tiếp tục nỗ lực để đạt thứ hạng cao hơn!");
        }
    }

    private void setupClickListeners() {
        binding.closeBtn.setOnClickListener(v -> finish());

        binding.shareBtn.setOnClickListener(v -> shareResult());

        binding.nextLevelBtn.setOnClickListener(v -> {
            Intent intent = new Intent(QuizResultActivity.this, QuizPlayActivity.class);
            if (category != null) {
                CategoryModel nextCat = new CategoryModel(category.getId() + 1, "Cấp độ tiếp theo", "Thử thách kiến thức nâng cao", "ic_trophy", "#3D7824", 10, 0);
                intent.putExtra("category", nextCat);
            }
            startActivity(intent);
            finish();
        });

        binding.reviewBtn.setOnClickListener(v -> {
            Intent intent = new Intent(QuizResultActivity.this, QuizReviewActivity.class);
            if (result != null) {
                intent.putExtra("attemptId", result.getAttemptId());
            }
            if (questionList != null) {
                intent.putExtra("questionList", questionList);
            }
            startActivity(intent);
        });

        binding.retryBtn.setOnClickListener(v -> {
            Intent intent = new Intent(QuizResultActivity.this, QuizPlayActivity.class);
            if (category != null) {
                intent.putExtra("category", category);
            }
            startActivity(intent);
            finish();
        });

        binding.bragFriendsBtn.setOnClickListener(v -> shareResult());
    }

    private void shareResult() {
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, "Tôi vừa đạt điểm xuất sắc " + binding.scorePercentageTxt.getText() + " trên EasyQuiz! Thử thách cùng tôi nhé!");
        sendIntent.setType("text/plain");
        Intent shareIntent = Intent.createChooser(sendIntent, "Khoe thành tích với bạn bè");
        startActivity(shareIntent);
    }

    private void playEntranceAnimations() {
        // Floating animation for mascot
        ObjectAnimator floatAnim = ObjectAnimator.ofFloat(binding.mascotTrophyImg, View.TRANSLATION_Y, 0f, -8f, 0f);
        floatAnim.setDuration(2600);
        floatAnim.setRepeatCount(ObjectAnimator.INFINITE);
        floatAnim.setRepeatMode(ObjectAnimator.REVERSE);
        floatAnim.setInterpolator(new DecelerateInterpolator());
        floatAnim.start();
    }
}
