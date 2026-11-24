package com.easyquiz.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.easyquiz.Adapter.LeaderboardAdapter;
import com.easyquiz.Domain.QuizAttemptModel;
import com.easyquiz.Domain.UserModel;
import com.easyquiz.Helper.AnimHelper;
import com.easyquiz.Helper.BottomNavHelper;
import com.easyquiz.Helper.SessionManager;
import com.easyquiz.ViewModel.QuizViewModel;
import com.easyquiz.databinding.ActivityProfileBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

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

    private boolean isGuestMode() {
        return !sessionManager.isLoggedIn() || currentUser == null || currentUser.getId() == 0;
    }

    private void initTouchEffects() {
        AnimHelper.applyTouchBounce(binding.backBtn);
        AnimHelper.applyTouchBounce(binding.logoutHeaderBtn);
        AnimHelper.applyTouchBounce(binding.actionLeaderboardBtn);
    }

    private void initNavigation() {
        binding.backBtn.setOnClickListener(v -> finish());
        BottomNavHelper.setup(this, binding.bottomNav, BottomNavHelper.Tab.PROFILE);
    }

    private void initActions() {
        binding.logoutHeaderBtn.setOnClickListener(v -> {
            if (isGuestMode()) {
                sessionManager.logout();
                Intent authIntent = new Intent(this, AuthActivity.class);
                startActivity(authIntent);
                finish();
                return;
            }
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Đăng xuất tài khoản?")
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
        });

        binding.actionLeaderboardBtn.setOnClickListener(v ->
                startActivity(new Intent(ProfileActivity.this, LeaderboardActivity.class)));
    }

    private void loadUserData() {
        currentUser = sessionManager.getUser();
        if (isGuestMode()) {
            binding.userNameTxt.setText("Khách");
            binding.userEmailTxt.setText("guest@easyquiz.local");
            binding.profileAvatarInitialTxt.setText("K");

            binding.logoutHeaderBtn.setBackgroundResource(com.easyquiz.R.drawable.bg_btn_pill_green);
            binding.logoutHeaderIcon.setVisibility(View.GONE);
            binding.logoutHeaderTxt.setText("Đăng nhập ngay");
            binding.logoutHeaderTxt.setTextColor(getColor(com.easyquiz.R.color.white));
            return;
        }

        String name = currentUser.getFullName() != null && !currentUser.getFullName().trim().isEmpty()
                ? currentUser.getFullName().trim() : "Học viên";
        String email = currentUser.getEmail() != null && !currentUser.getEmail().trim().isEmpty()
                ? currentUser.getEmail().trim() : "hocvien@easyquiz.edu.vn";

        binding.userNameTxt.setText(name);
        binding.userEmailTxt.setText(email);
        binding.profileAvatarInitialTxt.setText(LeaderboardAdapter.extractInitial(name));

        binding.logoutHeaderBtn.setBackgroundResource(com.easyquiz.R.drawable.bg_pill_logout);
        binding.logoutHeaderIcon.setVisibility(View.VISIBLE);
        binding.logoutHeaderTxt.setText("Đăng xuất");
        binding.logoutHeaderTxt.setTextColor(android.graphics.Color.parseColor("#EF4444"));
    }

    private void loadHistoryStats() {
        QuizViewModel quizViewModel = new ViewModelProvider(this).get(QuizViewModel.class);
        quizViewModel.loadAttemptHistory().observe(this, attempts -> {
            int totalQuizzes = attempts != null ? attempts.size() : 0;
            int totalQuestions = 0;
            int totalCorrect = 0;

            if (attempts != null && !attempts.isEmpty()) {
                for (QuizAttemptModel h : attempts) {
                    totalQuestions += h.getTotalQuestions();
                    totalCorrect += h.getCorrectCount();
                }
            }

            int avgAccuracy = totalQuestions > 0 ? (totalCorrect * 100 / totalQuestions) : 0;
            binding.statQuizzesTxt.setText(totalQuizzes + " bài");
            binding.statAccuracyTxt.setText(avgAccuracy + "%");
        });
    }
}
