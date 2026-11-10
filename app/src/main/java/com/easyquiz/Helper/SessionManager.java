package com.easyquiz.Helper;

import android.content.Context;
import android.content.SharedPreferences;

import com.easyquiz.Domain.UserModel;
import com.google.gson.Gson;

public class SessionManager {
  private static final String PREF_NAME = "EasyQuizSession";
  private static final String KEY_TOKEN = "access_token";
  private static final String KEY_USER = "current_user";

  private static final String KEY_ONBOARDING = "has_seen_onboarding";

  private final SharedPreferences pref;
  private final SharedPreferences.Editor editor;
  private final Gson gson;

  public SessionManager(Context context) {
    pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    editor = pref.edit();
    gson = new Gson();
  }

  public boolean hasSeenOnboarding() {
    return pref.getBoolean(KEY_ONBOARDING, false);
  }

  public void setSeenOnboarding(boolean seen) {
    editor.putBoolean(KEY_ONBOARDING, seen);
    editor.apply();
  }

  public void saveAuthToken(String token) {
    editor.putString(KEY_TOKEN, token);
    editor.apply();
  }

  public String getAuthToken() {
    return pref.getString(KEY_TOKEN, null);
  }

  public boolean isLoggedIn() {
    return getAuthToken() != null;
  }

  public void saveUser(UserModel user) {
    String json = gson.toJson(user);
    editor.putString(KEY_USER, json);
    editor.apply();
  }

  public UserModel getUser() {
    String json = pref.getString(KEY_USER, null);
    if (json == null) return null;
    try {
      return gson.fromJson(json, UserModel.class);
    } catch (Exception e) {
      return null;
    }
  }

  public void addCoins(int coins) {
    UserModel user = getUser();
    if (user != null) {
      user.setCoins(user.getCoins() + coins);
      saveUser(user);
    }
  }

  public void incrementStreak() {
    UserModel user = getUser();
    if (user != null) {
      user.setStreakDays(user.getStreakDays() + 1);
      saveUser(user);
    }
  }

  public void logout() {
    boolean seenOnboarding = hasSeenOnboarding();
    editor.clear();
    editor.putBoolean(KEY_ONBOARDING, seenOnboarding);
    editor.apply();
  }
}
