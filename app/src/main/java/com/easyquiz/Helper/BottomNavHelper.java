package com.easyquiz.Helper;

import android.content.Intent;
import android.graphics.Typeface;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.easyquiz.Activity.CreateQuizActivity;
import com.easyquiz.Activity.HistoryActivity;
import com.easyquiz.Activity.MainActivity;
import com.easyquiz.Activity.ProfileActivity;
import com.easyquiz.Activity.QuizLibraryActivity;
import com.easyquiz.R;
import com.easyquiz.databinding.LayoutBottomNavBinding;

public class BottomNavHelper {

    public enum Tab { HOME, HISTORY, QUIZZES, PROFILE, NONE }

    /**
     * Gắn logic điều hướng và trạng thái đang chọn cho thanh Bottom Navigation dùng chung.
     */
    public static void setup(AppCompatActivity activity, LayoutBottomNavBinding nav, Tab activeTab) {
        if (nav == null) return;

        int activeColor = ContextCompat.getColor(activity, R.color.brand_primary);
        int inactiveColor = 0xFF8C9E89;

        applyTabState(nav.navHomeIcon, nav.navHomeTxt, nav.navHomeIndicator, activeTab == Tab.HOME, activeColor, inactiveColor);
        applyTabState(nav.navHistoryIcon, nav.navHistoryTxt, nav.navHistoryIndicator, activeTab == Tab.HISTORY, activeColor, inactiveColor);
        applyTabState(nav.navQuizzesIcon, nav.navQuizzesTxt, nav.navQuizzesIndicator, activeTab == Tab.QUIZZES, activeColor, inactiveColor);
        applyTabState(nav.navProfileIcon, nav.navProfileTxt, nav.navProfileIndicator, activeTab == Tab.PROFILE, activeColor, inactiveColor);

        AnimHelper.applyTouchBounce(nav.navHomeBtn);
        AnimHelper.applyTouchBounce(nav.navHistoryBtn);
        AnimHelper.applyTouchBounce(nav.fabBtn);
        AnimHelper.applyTouchBounce(nav.navQuizzesBtn);
        AnimHelper.applyTouchBounce(nav.navProfileBtn);

        nav.navHomeBtn.setOnClickListener(v -> {
            if (activeTab == Tab.HOME) return;
            Intent intent = new Intent(activity, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(intent);
            if (activeTab != Tab.NONE) activity.finish();
        });

        nav.navHistoryBtn.setOnClickListener(v -> {
            if (activeTab == Tab.HISTORY) return;
            activity.startActivity(new Intent(activity, HistoryActivity.class));
            if (activeTab != Tab.HOME && activeTab != Tab.NONE) activity.finish();
        });

        nav.fabBtn.setOnClickListener(v -> {
            activity.startActivity(new Intent(activity, CreateQuizActivity.class));
        });

        nav.navQuizzesBtn.setOnClickListener(v -> {
            if (activeTab == Tab.QUIZZES) return;
            activity.startActivity(new Intent(activity, QuizLibraryActivity.class));
            if (activeTab != Tab.HOME && activeTab != Tab.NONE) activity.finish();
        });

        nav.navProfileBtn.setOnClickListener(v -> {
            if (activeTab == Tab.PROFILE) return;
            activity.startActivity(new Intent(activity, ProfileActivity.class));
            if (activeTab != Tab.HOME && activeTab != Tab.NONE) activity.finish();
        });
    }

    private static void applyTabState(ImageView icon, TextView label, View indicator, boolean isActive, int activeColor, int inactiveColor) {
        int color = isActive ? activeColor : inactiveColor;
        icon.setColorFilter(color);
        label.setTextColor(color);
        label.setTypeface(label.getTypeface(), isActive ? Typeface.BOLD : Typeface.NORMAL);
        indicator.setVisibility(isActive ? View.VISIBLE : View.INVISIBLE);
    }
}
