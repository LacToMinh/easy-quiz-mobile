package com.easyquiz.Activity;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.easyquiz.Adapter.LeaderboardAdapter;
import com.easyquiz.Domain.LeaderboardModel;
import com.easyquiz.Helper.BottomNavHelper;
import com.easyquiz.ViewModel.LeaderboardViewModel;
import com.easyquiz.databinding.ActivityLeaderboardBinding;

import java.util.ArrayList;
import java.util.List;

public class LeaderboardActivity extends AppCompatActivity {
    private ActivityLeaderboardBinding binding;
    private LeaderboardViewModel viewModel;
    private LeaderboardAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLeaderboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        viewModel = new ViewModelProvider(this).get(LeaderboardViewModel.class);

        binding.backBtn.setOnClickListener(v -> finish());
        BottomNavHelper.setup(this, binding.bottomNav, BottomNavHelper.Tab.NONE);

        binding.leaderboardRecyclerview.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LeaderboardAdapter(new ArrayList<>());
        binding.leaderboardRecyclerview.setAdapter(adapter);

        loadData();
    }

    private void loadData() {
        bindFallbackData();

        viewModel.loadLeaderboard().observe(this, model -> {
            if (model != null && model.getTop3() != null) {
                List<LeaderboardModel.RankUser> allUsers = collectAllUsers(model);
                mergeLocalAttemptsAndSort(allUsers);
                renderRankedUsers(allUsers);
            }
        });
    }

    private List<LeaderboardModel.RankUser> collectAllUsers(LeaderboardModel model) {
        List<LeaderboardModel.RankUser> list = new ArrayList<>();
        LeaderboardModel.Top3 top3 = model.getTop3();
        if (top3 != null) {
            if (top3.getRank1() != null) list.add(top3.getRank1());
            if (top3.getRank2() != null) list.add(top3.getRank2());
            if (top3.getRank3() != null) list.add(top3.getRank3());
        }
        if (model.getOthers() != null) {
            list.addAll(model.getOthers());
        }
        return list;
    }

    private void mergeLocalAttemptsAndSort(List<LeaderboardModel.RankUser> users) {
        for (LeaderboardModel.RankUser u : users) {
            if (u.getId() <= 0) continue;
            List<com.easyquiz.Domain.QuizAttemptModel> localAttempts =
                    com.easyquiz.Helper.LocalHistoryHelper.getAttempts(this, u.getId());
            int localOnlyCount = 0;
            for (com.easyquiz.Domain.QuizAttemptModel attempt : localAttempts) {
                // Chỉ cộng thêm các lượt thi cục bộ (đề tự tạo hoặc offline, id <= 0) để không đếm trùng với PostgreSQL
                if (attempt.getId() <= 0) {
                    localOnlyCount++;
                }
            }
            u.setTotalAttempts(u.getTotalAttempts() + localOnlyCount);
        }

        users.sort((a, b) -> {
            int cmp = Integer.compare(b.getTotalAttempts(), a.getTotalAttempts());
            if (cmp != 0) return cmp;
            return Integer.compare(a.getId(), b.getId());
        });

        for (int i = 0; i < users.size(); i++) {
            users.get(i).setRank(i + 1);
        }
    }

    private void renderRankedUsers(List<LeaderboardModel.RankUser> users) {
        if (users.isEmpty()) return;
        LeaderboardModel.Top3 top3 = new LeaderboardModel.Top3();
        if (users.size() >= 1) top3.setRank1(users.get(0));
        if (users.size() >= 2) top3.setRank2(users.get(1));
        if (users.size() >= 3) top3.setRank3(users.get(2));
        bindTop3(top3);

        List<LeaderboardModel.RankUser> others = users.size() > 3
                ? new ArrayList<>(users.subList(3, users.size()))
                : new ArrayList<>();
        adapter.updateList(others);
    }

    private void bindFallbackData() {
        bindRankSlot(binding.nameRank1, binding.avatarRank1, binding.attemptsRank1, "Minh Anh", 12);
        bindRankSlot(binding.nameRank2, binding.avatarRank2, binding.attemptsRank2, "Tuấn Kiệt", 9);
        bindRankSlot(binding.nameRank3, binding.avatarRank3, binding.attemptsRank3, "Thu Hà", 7);

        List<LeaderboardModel.RankUser> others = new ArrayList<>();
        others.add(createRankUser(4, "Gia Huy", 5));
        others.add(createRankUser(5, "Khánh Linh", 4));
        others.add(createRankUser(6, "Hoàng Nam", 3));
        adapter.updateList(others);
    }

    private void bindTop3(LeaderboardModel.Top3 top3) {
        if (top3.getRank1() != null) {
            bindRankSlot(binding.nameRank1, binding.avatarRank1, binding.attemptsRank1,
                    top3.getRank1().getFullName(), top3.getRank1().getTotalAttempts());
        }
        if (top3.getRank2() != null) {
            bindRankSlot(binding.nameRank2, binding.avatarRank2, binding.attemptsRank2,
                    top3.getRank2().getFullName(), top3.getRank2().getTotalAttempts());
        }
        if (top3.getRank3() != null) {
            bindRankSlot(binding.nameRank3, binding.avatarRank3, binding.attemptsRank3,
                    top3.getRank3().getFullName(), top3.getRank3().getTotalAttempts());
        }
    }

    private void bindRankSlot(android.widget.TextView nameView, android.widget.TextView avatarView,
                              android.widget.TextView attemptsView, String name, int attempts) {
        String safeName = name != null && !name.trim().isEmpty() ? name.trim() : "Học viên";
        nameView.setText(safeName);
        avatarView.setText(LeaderboardAdapter.extractInitial(safeName));
        attemptsView.setText(attempts + " bộ đề");
    }

    private LeaderboardModel.RankUser createRankUser(int rank, String name, int totalAttempts) {
        LeaderboardModel.RankUser u = new LeaderboardModel.RankUser();
        u.setRank(rank);
        u.setFullName(name);
        u.setTotalAttempts(totalAttempts);
        return u;
    }
}
