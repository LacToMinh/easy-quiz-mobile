package com.easyquiz.Adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.easyquiz.Domain.LeaderboardModel;
import com.easyquiz.databinding.ViewholderLeaderboardUserBinding;

import java.util.List;

public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.ViewHolder> {
    private List<LeaderboardModel.RankUser> userList;

    public LeaderboardAdapter(List<LeaderboardModel.RankUser> userList) {
        this.userList = userList;
    }

    public void updateList(List<LeaderboardModel.RankUser> newList) {
        this.userList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ViewholderLeaderboardUserBinding binding = ViewholderLeaderboardUserBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LeaderboardModel.RankUser user = userList.get(position);
        String name = user.getFullName() != null && !user.getFullName().trim().isEmpty()
                ? user.getFullName().trim() : "Học viên";

        holder.binding.rankTxt.setText(String.valueOf(user.getRank()));
        holder.binding.nameTxt.setText(name);
        holder.binding.avatarInitialTxt.setText(extractInitial(name));
        holder.binding.attemptsBadge.setText(user.getTotalAttempts() + " bộ đề");
    }

    public static String extractInitial(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) return "?";
        String[] parts = fullName.trim().split("\\s+");
        String lastWord = parts[parts.length - 1];
        return lastWord.substring(0, 1).toUpperCase();
    }

    @Override
    public int getItemCount() {
        return userList != null ? userList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ViewholderLeaderboardUserBinding binding;

        public ViewHolder(ViewholderLeaderboardUserBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
