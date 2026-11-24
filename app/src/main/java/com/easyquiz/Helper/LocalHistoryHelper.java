package com.easyquiz.Helper;

import android.content.Context;
import android.content.SharedPreferences;

import com.easyquiz.Domain.QuizAttemptModel;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class LocalHistoryHelper {
    private static final String PREF_NAME = "EasyQuizLocalHistory";
    private static final int MAX_RECORDS = 50;
    private static final Gson gson = new Gson();

    private static String keyForUser(int userId) {
        return "attempts_user_" + userId;
    }

    public static void saveAttempt(Context context, int userId, QuizAttemptModel attempt) {
        if (context == null || attempt == null) return;
        List<QuizAttemptModel> list = getAttempts(context, userId);
        // Thêm bài vừa làm lên đầu danh sách
        list.add(0, attempt);
        if (list.size() > MAX_RECORDS) {
            list = new ArrayList<>(list.subList(0, MAX_RECORDS));
        }
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(keyForUser(userId), gson.toJson(list)).apply();
    }

    public static List<QuizAttemptModel> getAttempts(Context context, int userId) {
        if (context == null) return new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(keyForUser(userId), null);
        if (json == null || json.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            Type listType = new TypeToken<ArrayList<QuizAttemptModel>>() {}.getType();
            List<QuizAttemptModel> parsed = gson.fromJson(json, listType);
            return parsed != null ? parsed : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
