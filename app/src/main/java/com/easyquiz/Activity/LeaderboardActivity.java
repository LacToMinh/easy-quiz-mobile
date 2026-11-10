package com.easyquiz.Activity;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.easyquiz.Adapter.LeaderboardAdapter;
import com.easyquiz.Domain.LeaderboardModel;
import com.easyquiz.R;
import com.easyquiz.ViewModel.LeaderboardViewModel;
import com.easyquiz.databinding.ActivityLeaderboardBinding;

import java.util.ArrayList;
import java.util.List;

public class LeaderboardActivity extends AppCompatActivity {
    private ActivityLeaderboardBinding binding;
    private LeaderboardViewModel viewModel;
    private LeaderboardAdapter adapter;

    private enum TabTime { WEEK, MONTH, ALL }
    private TabTime currentTab = TabTime.MONTH;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLeaderboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(LeaderboardViewModel.class);

        setupUI();
        initRecyclerView();
        loadData();
        playPodiumAnimations();
    }

    private void setupUI() {
        binding.backBtn.setOnClickListener(v -> finish());
        binding.menuBtn.setOnClickListener(v -> 
            Toast.makeText(this, "Tùy chọn lọc bảng xếp hạng", Toast.LENGTH_SHORT).show()
        );

        // Time segment tabs
        binding.tabWeek.setOnClickListener(v -> selectTab(TabTime.WEEK));
        binding.tabMonth.setOnClickListener(v -> selectTab(TabTime.MONTH));
        binding.tabAllTime.setOnClickListener(v -> selectTab(TabTime.ALL));

        // Quick challenge button on sticky user rank widget
        binding.playNowBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuizPlayActivity.class);
            startActivity(intent);
        });

        // Bottom Navigation Buttons
        binding.navHomeBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        binding.navQuizzesBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuizLibraryActivity.class);
            startActivity(intent);
        });

        binding.navHistoryBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, HistoryActivity.class);
            startActivity(intent);
        });

        binding.navLeaderboardBtn.setOnClickListener(v -> {
            binding.leaderboardRecyclerview.smoothScrollToPosition(0);
        });

        refreshUserWidget();

        binding.navProfileBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshUserWidget();
    }

    private void refreshUserWidget() {
        com.easyquiz.Helper.SessionManager sessionManager = new com.easyquiz.Helper.SessionManager(this);
        com.easyquiz.Domain.UserModel user = sessionManager.getUser();
        if (user != null) {
            binding.myUserNameTxt.setText(user.getFullName() != null ? user.getFullName() : "Học viên");
            binding.myCoinsPill.setText("🪙 " + String.format(java.util.Locale.getDefault(), "%,d xu", user.getCoins()));
            binding.myAvatarImg.setImageResource(com.easyquiz.Helper.MascotHelper.getAvatarResId(user.getAvatarUrl()));
        }
    }

    private void showProfileMenu() {
        com.easyquiz.Helper.SessionManager sessionManager = new com.easyquiz.Helper.SessionManager(this);
        com.easyquiz.Domain.UserModel user = sessionManager.getUser();
        String name = user != null && user.getFullName() != null ? user.getFullName() : "Alex Johnson";
        String email = user != null && user.getEmail() != null ? user.getEmail() : "alex@easyquiz.com";
        int coins = user != null ? user.getCoins() : 150;
        int streak = user != null ? user.getStreakDays() : 5;
        String companion = user != null ? user.getAvatarUrl() : "fox";
        String mascotName = com.easyquiz.Helper.MascotHelper.getMascotName(companion);
        String mascotEmoji = com.easyquiz.Helper.MascotHelper.getMascotEmoji(companion);

        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle("Hồ sơ học viên EasyQuiz")
                .setMessage("👤 Tên: " + name + "\n📧 Email: " + email + "\n" + mascotEmoji + " Linh vật: " + mascotName + "\n🪙 Điểm tích lũy: " + coins + " xu\n🔥 Streak: " + streak + " ngày liên tiếp")
                .setPositiveButton("Đổi linh vật", (dialog, which) -> showChangeCompanionDialog())
                .setNeutralButton("Đăng xuất", (dialog, which) -> {
                    sessionManager.logout();
                    Toast.makeText(LeaderboardActivity.this, "Đã đăng xuất tài khoản", Toast.LENGTH_SHORT).show();
                    Intent authIntent = new Intent(LeaderboardActivity.this, AuthActivity.class);
                    authIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(authIntent);
                    finish();
                })
                .setNegativeButton("Kho đề cá nhân", (dialog, which) -> {
                    startActivity(new Intent(LeaderboardActivity.this, QuizLibraryActivity.class));
                })
                .show();
    }

    private void showChangeCompanionDialog() {
        String[] items = new String[] {
            "🎓 Alex Johnson (Thủ khoa Toàn diện)",
            "✨ Mia Linh (Chiến thần Ngoại ngữ)",
            "💡 Minh Triết (Bậc thầy Logic & Code)",
            "🎨 Hải Đăng (Siêu sao Khoa học Tự nhiên)"
        };
        String[] keys = new String[] { "alex", "mia", "minh", "haidang" };

        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("Chọn linh vật đồng hành ✨")
            .setItems(items, (dialog, which) -> {
                String selectedKey = keys[which];
                com.easyquiz.Helper.SessionManager sessionManager = new com.easyquiz.Helper.SessionManager(this);
                com.easyquiz.Domain.UserModel u = sessionManager.getUser();
                if (u != null) {
                    u.setAvatarUrl(selectedKey);
                    sessionManager.saveUser(u);
                    refreshUserWidget();
                    Toast.makeText(this, "Đã chọn " + items[which] + " làm bạn đồng hành! 🎉", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Hủy", null)
            .show();
    }

    private void selectTab(TabTime tab) {
        currentTab = tab;
        resetTabStyle(binding.tabWeek);
        resetTabStyle(binding.tabMonth);
        resetTabStyle(binding.tabAllTime);

        if (tab == TabTime.WEEK) {
            setTabActive(binding.tabWeek);
            binding.subtitleTxt.setText("Tuần 41, 2026");
            bindWeekData();
        } else if (tab == TabTime.MONTH) {
            setTabActive(binding.tabMonth);
            binding.subtitleTxt.setText("Tháng 10, 2026");
            bindMonthData();
        } else {
            setTabActive(binding.tabAllTime);
            binding.subtitleTxt.setText("Mọi thời đại");
            bindAllTimeData();
        }
    }

    private void resetTabStyle(TextView tabView) {
        tabView.setBackground(null);
        tabView.setTextColor(0xFF475569);
    }

    private void setTabActive(TextView tabView) {
        tabView.setBackgroundResource(R.drawable.bg_pill_terracotta_active);
        tabView.setTextColor(0xFFFFFFFF);
    }

    private void initRecyclerView() {
        binding.leaderboardRecyclerview.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LeaderboardAdapter(new ArrayList<>());
        binding.leaderboardRecyclerview.setAdapter(adapter);
    }

    private void loadData() {
        bindMonthData();

        viewModel.loadLeaderboard().observe(this, model -> {
            if (model != null && model.getTop3() != null) {
                bindTop3(model.getTop3());
                if (model.getOthers() != null && !model.getOthers().isEmpty()) {
                    adapter.updateList(model.getOthers());
                }
            }
        });
    }

    private void bindMonthData() {
        binding.nameRank1.setText("S.Kobayashi");
        binding.coinsRank1.setText("🪙 4,250 xu");

        binding.nameRank2.setText("Elijah");
        binding.coinsRank2.setText("🪙 3,140");

        binding.nameRank3.setText("Chihiro.Y");
        binding.coinsRank3.setText("🪙 1,480");

        List<LeaderboardModel.RankUser> others = new ArrayList<>();
        others.add(createRankUser(4, "Ellison Carroll", 3780));
        others.add(createRankUser(5, "A Lonely Night", 3410));
        others.add(createRankUser(6, "Yuka.U", 2490));
        others.add(createRankUser(7, "Elaine Cramer", 980));
        adapter.updateList(others);
    }

    private void bindWeekData() {
        binding.nameRank1.setText("S.Kobayashi");
        binding.coinsRank1.setText("🪙 1,450 xu");

        binding.nameRank2.setText("Minh Anh");
        binding.coinsRank2.setText("🪙 1,180");

        binding.nameRank3.setText("Chihiro.Y");
        binding.coinsRank3.setText("🪙 920");

        List<LeaderboardModel.RankUser> others = new ArrayList<>();
        others.add(createRankUser(4, "Ellison Carroll", 850));
        others.add(createRankUser(5, "A Lonely Night", 790));
        others.add(createRankUser(6, "Yuka.U", 640));
        others.add(createRankUser(7, "Elaine Cramer", 520));
        adapter.updateList(others);
    }

    private void bindAllTimeData() {
        binding.nameRank1.setText("S.Kobayashi");
        binding.coinsRank1.setText("🪙 18,450 xu");

        binding.nameRank2.setText("Alex Johnson");
        binding.coinsRank2.setText("🪙 15,200");

        binding.nameRank3.setText("Elijah");
        binding.coinsRank3.setText("🪙 12,980");

        List<LeaderboardModel.RankUser> others = new ArrayList<>();
        others.add(createRankUser(4, "Chihiro.Y", 11400));
        others.add(createRankUser(5, "Ellison Carroll", 9800));
        others.add(createRankUser(6, "Yuka.U", 8750));
        others.add(createRankUser(7, "A Lonely Night", 7600));
        adapter.updateList(others);
    }

    private LeaderboardModel.RankUser createRankUser(int rank, String name, int coins) {
        LeaderboardModel.RankUser u = new LeaderboardModel.RankUser();
        u.setRank(rank);
        u.setFullName(name);
        u.setCoins(coins);
        return u;
    }

    private void bindTop3(LeaderboardModel.Top3 top3) {
        if (top3 == null) {
            bindMonthData();
            return;
        }

        if (top3.getRank1() != null) {
            binding.nameRank1.setText(top3.getRank1().getFullName());
            binding.coinsRank1.setText("🪙 " + top3.getRank1().getCoins() + " xu");
        } else {
            binding.nameRank1.setText("S.Kobayashi");
            binding.coinsRank1.setText("🪙 4,250 xu");
        }

        if (top3.getRank2() != null) {
            binding.nameRank2.setText(top3.getRank2().getFullName());
            binding.coinsRank2.setText("🪙 " + top3.getRank2().getCoins());
        } else {
            binding.nameRank2.setText("Elijah");
            binding.coinsRank2.setText("🪙 3,140");
        }

        if (top3.getRank3() != null) {
            binding.nameRank3.setText(top3.getRank3().getFullName());
            binding.coinsRank3.setText("🪙 " + top3.getRank3().getCoins());
        } else {
            binding.nameRank3.setText("Chihiro.Y");
            binding.coinsRank3.setText("🪙 1,480");
        }
    }

    private void playPodiumAnimations() {
        ObjectAnimator float1 = ObjectAnimator.ofFloat(binding.avatarRank1, View.TRANSLATION_Y, 0f, -6f, 0f);
        float1.setDuration(2400);
        float1.setRepeatCount(ObjectAnimator.INFINITE);
        float1.setRepeatMode(ObjectAnimator.REVERSE);
        float1.setInterpolator(new DecelerateInterpolator());
        float1.start();

        ObjectAnimator float2 = ObjectAnimator.ofFloat(binding.avatarRank2, View.TRANSLATION_Y, 0f, -5f, 0f);
        float2.setDuration(2800);
        float2.setRepeatCount(ObjectAnimator.INFINITE);
        float2.setRepeatMode(ObjectAnimator.REVERSE);
        float2.setInterpolator(new DecelerateInterpolator());
        float2.start();

        ObjectAnimator float3 = ObjectAnimator.ofFloat(binding.avatarRank3, View.TRANSLATION_Y, 0f, -4f, 0f);
        float3.setDuration(2600);
        float3.setRepeatCount(ObjectAnimator.INFINITE);
        float3.setRepeatMode(ObjectAnimator.REVERSE);
        float3.setInterpolator(new DecelerateInterpolator());
        float3.start();
    }
}
