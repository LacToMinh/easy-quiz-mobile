package com.easyquiz.Adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.easyquiz.Domain.LeaderboardModel;
import com.easyquiz.R;
import com.easyquiz.databinding.ViewholderLeaderboardUserBinding;

import java.util.List;
import java.util.Locale;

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
        holder.binding.rankTxt.setText(String.valueOf(user.getRank()));
        holder.binding.nameTxt.setText(user.getFullName());

        if (position == 0) {
            holder.binding.trendTxt.setText("↗ +32 bậc");
            holder.binding.trendTxt.setTextColor(0xFF10B981);
        } else if (position == 1) {
            holder.binding.trendTxt.setText("↗ +17 bậc");
            holder.binding.trendTxt.setTextColor(0xFF10B981);
        } else if (position == 2) {
            holder.binding.trendTxt.setText("↗ +14 bậc");
            holder.binding.trendTxt.setTextColor(0xFF10B981);
        } else {
            holder.binding.trendTxt.setText("↘ -10 bậc");
            holder.binding.trendTxt.setTextColor(0xFFDC2626);
        }

        int[] avatarPool = {
                R.drawable.img_companion_fox_avatar,
                R.drawable.img_companion_panda_avatar,
                R.drawable.img_companion_lion_avatar,
                R.drawable.img_companion_cat_avatar,
                R.drawable.img_companion_rocket_avatar
        };
        holder.binding.avatarImg.setImageResource(avatarPool[position % avatarPool.length]);

        holder.binding.coinsBadge.setText(String.format(Locale.getDefault(), "🪙 %,d xu", user.getCoins()));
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
