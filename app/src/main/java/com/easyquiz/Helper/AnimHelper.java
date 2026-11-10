package com.easyquiz.Helper;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

public class AnimHelper {

    /**
     * Gắn hiệu ứng touch bounce (co nhẹ khi bấm, nảy đàn hồi khi thả)
     * cực kỳ mượt mà cho bất kỳ CardView hoặc Button nào.
     */
    public static void applyTouchBounce(View view) {
        if (view == null) return;
        view.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate()
                            .scaleX(0.96f)
                            .scaleY(0.96f)
                            .setDuration(100)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(160)
                            .setInterpolator(new OvershootInterpolator(1.6f))
                            .start();
                    break;
            }
            return false; // Cho phép click listener thông thường hoạt động bình thường
        });
    }

    /**
     * Hiệu ứng xuất hiện so le (Staggered Entrance) cho các danh sách hoặc khối thẻ khi mở màn hình
     */
    public static void animateCascadeEntrance(ViewGroup container) {
        if (container == null) return;
        int count = container.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = container.getChildAt(i);
            child.setAlpha(0f);
            child.setTranslationY(40f);
            child.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(i * 45L)
                    .setDuration(320)
                    .setInterpolator(new DecelerateInterpolator(1.5f))
                    .start();
        }
    }

    /**
     * Tạo hiệu ứng nhấp nhô lơ lửng tại chỗ (Idle Floating / Bobbing)
     * kết hợp co giãn bóng đổ tự nhiên
     */
    public static AnimatorSet createIdleBobbing(View target, View shadow) {
        // Nhấp nhô trục Y: -12dp đến +6dp
        ObjectAnimator bobY = ObjectAnimator.ofFloat(target, "translationY", 0f, -14f, 0f, 6f, 0f);
        bobY.setDuration(1800);
        bobY.setRepeatCount(ValueAnimator.INFINITE);
        bobY.setInterpolator(new AccelerateDecelerateInterpolator());

        // Nghiêng nhẹ góc lắc -1.5 đến +1.5 độ
        ObjectAnimator tilt = ObjectAnimator.ofFloat(target, "rotation", 0f, -1.8f, 0f, 1.8f, 0f);
        tilt.setDuration(1800);
        tilt.setRepeatCount(ValueAnimator.INFINITE);
        tilt.setInterpolator(new AccelerateDecelerateInterpolator());

        AnimatorSet set = new AnimatorSet();
        if (shadow != null) {
            ObjectAnimator shadowScaleX = ObjectAnimator.ofFloat(shadow, "scaleX", 1.0f, 0.85f, 1.0f, 1.1f, 1.0f);
            shadowScaleX.setDuration(1800);
            shadowScaleX.setRepeatCount(ValueAnimator.INFINITE);
            shadowScaleX.setInterpolator(new AccelerateDecelerateInterpolator());

            ObjectAnimator shadowAlpha = ObjectAnimator.ofFloat(shadow, "alpha", 0.7f, 0.45f, 0.7f, 0.9f, 0.7f);
            shadowAlpha.setDuration(1800);
            shadowAlpha.setRepeatCount(ValueAnimator.INFINITE);
            shadowAlpha.setInterpolator(new AccelerateDecelerateInterpolator());

            set.playTogether(bobY, tilt, shadowScaleX, shadowAlpha);
        } else {
            set.playTogether(bobY, tilt);
        }

        return set;
    }
}
