package com.easyquiz.Helper;

import android.view.MotionEvent;
import android.view.View;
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
}
