package com.easyquiz.Helper;

import android.os.CountDownTimer;

import java.util.Locale;

public class CountDownHelper {
    public interface TimerListener {
        void onTick(long millisUntilFinished, String formattedTime);
        void onFinish();
    }

    private CountDownTimer timer;

    public void start(long totalMillis, long intervalMillis, TimerListener listener) {
        cancel();
        timer = new CountDownTimer(totalMillis, intervalMillis) {
            @Override
            public void onTick(long millisUntilFinished) {
                long seconds = millisUntilFinished / 1000;
                long minutes = seconds / 60;
                long secs = seconds % 60;
                String formatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, secs);
                if (listener != null) {
                    listener.onTick(millisUntilFinished, formatted);
                }
            }

            @Override
            public void onFinish() {
                if (listener != null) {
                    listener.onFinish();
                }
            }
        };
        timer.start();
    }

    public void cancel() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }
}
