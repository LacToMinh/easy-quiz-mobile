package com.easyquiz.Domain;

import java.io.Serializable;
import java.util.List;

public class LeaderboardModel implements Serializable {
    public static class RankUser implements Serializable {
        private int rank;
        private int id;
        private String fullName;
        private String avatarUrl;
        private int coins;
        private int streakDays;
        private int totalAttempts;
        private boolean isCurrentUser;

        public int getRank() { return rank; }
        public void setRank(int rank) { this.rank = rank; }

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }

        public String getAvatarUrl() { return avatarUrl; }
        public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

        public int getCoins() { return coins; }
        public void setCoins(int coins) { this.coins = coins; }

        public int getStreakDays() { return streakDays; }
        public void setStreakDays(int streakDays) { this.streakDays = streakDays; }

        public int getTotalAttempts() { return totalAttempts; }
        public void setTotalAttempts(int totalAttempts) { this.totalAttempts = totalAttempts; }

        public boolean isCurrentUser() { return isCurrentUser; }
        public void setCurrentUser(boolean currentUser) { isCurrentUser = currentUser; }
    }

    public static class Top3 implements Serializable {
        private RankUser rank1;
        private RankUser rank2;
        private RankUser rank3;

        public RankUser getRank1() { return rank1; }
        public void setRank1(RankUser rank1) { this.rank1 = rank1; }

        public RankUser getRank2() { return rank2; }
        public void setRank2(RankUser rank2) { this.rank2 = rank2; }

        public RankUser getRank3() { return rank3; }
        public void setRank3(RankUser rank3) { this.rank3 = rank3; }
    }

    private Top3 top3;
    private List<RankUser> others;
    private Integer currentUserRank;
    private int totalParticipants;

    public Top3 getTop3() { return top3; }
    public void setTop3(Top3 top3) { this.top3 = top3; }

    public List<RankUser> getOthers() { return others; }
    public void setOthers(List<RankUser> others) { this.others = others; }

    public Integer getCurrentUserRank() { return currentUserRank; }
    public void setCurrentUserRank(Integer currentUserRank) { this.currentUserRank = currentUserRank; }

    public int getTotalParticipants() { return totalParticipants; }
    public void setTotalParticipants(int totalParticipants) { this.totalParticipants = totalParticipants; }
}
