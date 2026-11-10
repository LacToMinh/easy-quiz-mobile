package com.easyquiz.Helper;

import com.easyquiz.R;

public class MascotHelper {

    public static int getAvatarResId(String companionKey) {
        if (companionKey == null) return R.drawable.img_student_avatar_2d;
        String key = companionKey.toLowerCase().trim();
        if (key.contains("girl") || key.contains("mia") || key.contains("panda") || key.contains("orange")) {
            return R.drawable.img_student_girl_avatar_2d;
        }
        if (key.contains("genius") || key.contains("minh") || key.contains("lion") || key.contains("blue")) {
            return R.drawable.img_student_genius_avatar_2d;
        }
        if (key.contains("creative") || key.contains("haidang") || key.contains("cat") || key.contains("purple")) {
            return R.drawable.img_student_creative_avatar_2d;
        }
        return R.drawable.img_student_avatar_2d;
    }

    public static int getFullMascotResId(String companionKey) {
        return R.drawable.img_student_goal_banner;
    }

    public static String getMascotName(String companionKey) {
        if (companionKey == null) return "Alex Johnson";
        String key = companionKey.toLowerCase().trim();
        if (key.contains("girl") || key.contains("mia") || key.contains("panda") || key.contains("orange")) {
            return "Mia Linh";
        }
        if (key.contains("genius") || key.contains("minh") || key.contains("lion") || key.contains("blue")) {
            return "Minh Triết";
        }
        if (key.contains("creative") || key.contains("haidang") || key.contains("cat") || key.contains("purple")) {
            return "Hải Đăng";
        }
        return "Alex Johnson";
    }

    public static String getMascotEmoji(String companionKey) {
        if (companionKey == null) return "🎓";
        String key = companionKey.toLowerCase().trim();
        if (key.contains("girl") || key.contains("mia") || key.contains("panda") || key.contains("orange")) {
            return "✨";
        }
        if (key.contains("genius") || key.contains("minh") || key.contains("lion") || key.contains("blue")) {
            return "💡";
        }
        if (key.contains("creative") || key.contains("haidang") || key.contains("cat") || key.contains("purple")) {
            return "🎨";
        }
        return "🎓";
    }

    public static String getMascotTitle(String companionKey) {
        if (companionKey == null) return "Thủ khoa Toàn diện";
        String key = companionKey.toLowerCase().trim();
        if (key.contains("girl") || key.contains("mia") || key.contains("panda") || key.contains("orange")) {
            return "Chiến thần Ngoại ngữ";
        }
        if (key.contains("genius") || key.contains("minh") || key.contains("lion") || key.contains("blue")) {
            return "Bậc thầy Logic & Code";
        }
        if (key.contains("creative") || key.contains("haidang") || key.contains("cat") || key.contains("purple")) {
            return "Siêu sao Khoa học Tự nhiên";
        }
        return "Thủ khoa Toàn diện";
    }
}

