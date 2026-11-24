package com.easyquiz.Helper;

import android.content.Context;
import android.content.SharedPreferences;

import com.easyquiz.Domain.UserModel;
import com.google.gson.Gson;

public class SessionManager {
  private static final String PREF_NAME = "EasyQuizSession";
  private static final String KEY_TOKEN = "access_token";
  private static final String KEY_USER = "current_user";

  private final SharedPreferences pref;
  private final SharedPreferences.Editor editor;
  private final Gson gson;

  public SessionManager(Context context) {
    pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    editor = pref.edit();
    gson = new Gson();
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

  public int getCurrentUserId() {
    UserModel user = getUser();
    return user != null ? user.getId() : 0;
  }

  public void logout() {
    editor.clear();
    editor.apply();
  }

  public static String extractInitial(String fullName) {
    if (fullName == null || fullName.trim().isEmpty()) return "?";
    String[] parts = fullName.trim().split("\\s+");
    String lastWord = parts[parts.length - 1];
    return lastWord.substring(0, 1).toUpperCase();
  }
}
