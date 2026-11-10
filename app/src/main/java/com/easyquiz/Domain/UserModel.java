package com.easyquiz.Domain;

import java.io.Serializable;

public class UserModel implements Serializable {
    private int id;
    private String email;
    private String fullName;
    private String avatarUrl;
    private int coins;
    private int streakDays;

    public UserModel() {}

    public UserModel(int id, String email, String fullName, String avatarUrl, int coins, int streakDays) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.avatarUrl = avatarUrl;
        this.coins = coins;
        this.streakDays = streakDays;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public int getCoins() { return coins; }
    public void setCoins(int coins) { this.coins = coins; }

    public int getStreakDays() { return streakDays; }
    public void setStreakDays(int streakDays) { this.streakDays = streakDays; }
}
