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
                bindTop3(model.getTop3());
                if (model.getOthers() != null) {
                    adapter.updateList(model.getOthers());
                }
            }
        });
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
