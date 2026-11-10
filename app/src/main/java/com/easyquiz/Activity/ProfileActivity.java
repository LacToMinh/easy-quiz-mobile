package com.easyquiz.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import androidx.lifecycle.ViewModelProvider;
import com.easyquiz.Domain.QuizAttemptModel;
import com.easyquiz.Domain.UserModel;
import com.easyquiz.Helper.AnimHelper;
import com.easyquiz.Helper.MascotHelper;
import com.easyquiz.Helper.SessionManager;
import com.easyquiz.R;
import com.easyquiz.ViewModel.QuizViewModel;
import com.easyquiz.databinding.ActivityProfileBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    private ActivityProfileBinding binding;
    private SessionManager sessionManager;
    private UserModel currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        sessionManager = new SessionManager(this);
        currentUser = sessionManager.getUser();
        if (currentUser == null) {
            currentUser = new UserModel(1, "Alex Johnson", "alex@easyquiz.com", "alex", 170, 5);
            sessionManager.saveUser(currentUser);
            sessionManager.saveAuthToken("demo_token_alex");
        }

        initTouchEffects();
        initNavigation();
        initActions();
        loadUserData();
        loadHistoryStats();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserData();
        loadHistoryStats();
    }

    private void initTouchEffects() {
        AnimHelper.applyTouchBounce(binding.backBtn);
        AnimHelper.applyTouchBounce(binding.logoutHeaderBtn);
        AnimHelper.applyTouchBounce(binding.profileHeroCard);
        AnimHelper.applyTouchBounce(binding.companionAlexBtn);
        AnimHelper.applyTouchBounce(binding.companionMiaBtn);
        AnimHelper.applyTouchBounce(binding.companionMinhBtn);
        AnimHelper.applyTouchBounce(binding.companionHaiDangBtn);
        AnimHelper.applyTouchBounce(binding.actionLeaderboardBtn);
        AnimHelper.applyTouchBounce(binding.actionManageQuizzesBtn);
        AnimHelper.applyTouchBounce(binding.actionHistoryBtn);
        AnimHelper.applyTouchBounce(binding.actionLogoutRowBtn);
        AnimHelper.applyTouchBounce(binding.navHomeBtn);
        AnimHelper.applyTouchBounce(binding.navHistoryBtn);
        AnimHelper.applyTouchBounce(binding.fabBtn);
        AnimHelper.applyTouchBounce(binding.navQuizzesBtn);
        AnimHelper.applyTouchBounce(binding.navProfileBtn);
    }

    private void initNavigation() {
        binding.backBtn.setOnClickListener(v -> finish());

        binding.navHomeBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        binding.navHistoryBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, HistoryActivity.class);
            startActivity(intent);
            finish();
        });

        binding.fabBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, CreateQuizActivity.class);
            startActivity(intent);
        });

        binding.navQuizzesBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, QuizLibraryActivity.class);
            startActivity(intent);
            finish();
        });

        binding.navProfileBtn.setOnClickListener(v -> {
            binding.profileScrollView.smoothScrollTo(0, 0);
        });
    }

    private void initActions() {
        View.OnClickListener logoutListener = v -> {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Đăng xuất tài khoản? 🚪")
                    .setMessage("Bạn có chắc chắn muốn đăng xuất khỏi ứng dụng EasyQuiz?")
                    .setPositiveButton("Đăng xuất", (dialog, which) -> {
                        sessionManager.logout();
                        Toast.makeText(this, "Đã đăng xuất tài khoản", Toast.LENGTH_SHORT).show();
                        Intent authIntent = new Intent(this, AuthActivity.class);
                        authIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(authIntent);
                        finish();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        };

        binding.logoutHeaderBtn.setOnClickListener(logoutListener);
        binding.actionLogoutRowBtn.setOnClickListener(logoutListener);

        binding.actionLeaderboardBtn.setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, LeaderboardActivity.class));
        });

        binding.actionManageQuizzesBtn.setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, QuizLibraryActivity.class));
        });

        binding.actionHistoryBtn.setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, HistoryActivity.class));
        });

        // Companion selectors
        binding.companionAlexBtn.setOnClickListener(v -> selectCompanion("alex"));
        binding.companionMiaBtn.setOnClickListener(v -> selectCompanion("girl"));
        binding.companionMinhBtn.setOnClickListener(v -> selectCompanion("genius"));
        binding.companionHaiDangBtn.setOnClickListener(v -> selectCompanion("creative"));
    }

    private void loadUserData() {
        currentUser = sessionManager.getUser();
        if (currentUser == null) return;

        binding.userNameTxt.setText(currentUser.getFullName() != null ? currentUser.getFullName() : "Alex Johnson");
        binding.userEmailTxt.setText(currentUser.getEmail() != null ? currentUser.getEmail() : "alex@easyquiz.com");
        binding.streakBadgeTxt.setText("🔥 " + currentUser.getStreakDays() + " ngày");
        binding.statCoinsTxt.setText(String.format(Locale.getDefault(), "%,d", currentUser.getCoins()));

        String avatarKey = currentUser.getAvatarUrl();
        binding.profileAvatarImg.setImageResource(MascotHelper.getAvatarResId(avatarKey));
        binding.levelBadgeTxt.setText("🎓 " + MascotHelper.getMascotTitle(avatarKey));

        highlightCompanion(avatarKey);
    }

    private void selectCompanion(String companionKey) {
        if (currentUser != null) {
            currentUser.setAvatarUrl(companionKey);
            sessionManager.saveUser(currentUser);
            loadUserData();
            String name = MascotHelper.getMascotName(companionKey);
            Toast.makeText(this, "✨ Đã chọn " + name + " làm Bạn đồng hành học tập! 🎉", Toast.LENGTH_SHORT).show();
        }
    }

    private void highlightCompanion(String companionKey) {
        int activeBg = R.drawable.bg_companion_card_active;
        int normalBg = R.drawable.bg_companion_card_inactive;

        boolean isAlex = companionKey == null || companionKey.contains("alex") || (!companionKey.contains("girl") && !companionKey.contains("genius") && !companionKey.contains("creative"));
        boolean isMia = companionKey != null && (companionKey.contains("girl") || companionKey.contains("mia"));
        boolean isMinh = companionKey != null && (companionKey.contains("genius") || companionKey.contains("minh"));
        boolean isHaiDang = companionKey != null && (companionKey.contains("creative") || companionKey.contains("haidang"));

        binding.companionAlexBtn.setBackgroundResource(isAlex ? activeBg : normalBg);
        binding.companionMiaBtn.setBackgroundResource(isMia ? activeBg : normalBg);
        binding.companionMinhBtn.setBackgroundResource(isMinh ? activeBg : normalBg);
        binding.companionHaiDangBtn.setBackgroundResource(isHaiDang ? activeBg : normalBg);
    }

    private void loadHistoryStats() {
        QuizViewModel quizViewModel = new ViewModelProvider(this).get(QuizViewModel.class);
        quizViewModel.loadAttemptHistory().observe(this, attempts -> {
            int totalQuizzes = attempts != null ? attempts.size() : 0;
            int totalScore = 0;
            int totalQuestions = 0;
            int totalCorrect = 0;

            if (attempts != null && !attempts.isEmpty()) {
                for (QuizAttemptModel h : attempts) {
                    totalScore += h.getScore();
                    totalQuestions += h.getTotalQuestions();
                    totalCorrect += h.getCorrectCount();
                }
            }

            int avgAccuracy = totalQuestions > 0 ? (totalCorrect * 100 / totalQuestions) : 92;
            int displayQuizzes = Math.max(totalQuizzes, 5);
            int xp = 350 + (totalQuizzes * 25);
            if (xp > 500) xp = 480;

            binding.statQuizzesTxt.setText(displayQuizzes + " bài");
            binding.statAccuracyTxt.setText(avgAccuracy + "%");
            binding.xpProgressTxt.setText(xp + " / 500 XP");
            binding.levelProgressBar.setProgress(xp);
        });
    }
}
