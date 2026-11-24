package com.easyquiz.Domain;

import java.io.Serializable;

public class CategoryModel implements Serializable {
    private int id;
    private String name;
    private String description;
    private String iconName;
    private String colorHex;
    private boolean isPublic;
    private int questionCount;
    private int highScore;

    public CategoryModel() {
    }

    public CategoryModel(int id, String name, String description, String iconName, String colorHex, int questionCount,
            int highScore) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.iconName = iconName;
        this.colorHex = colorHex;
        this.questionCount = questionCount;
        this.highScore = highScore;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIconName() {
        return iconName;
    }

    public void setIconName(String iconName) {
        this.iconName = iconName;
    }

    public String getColorHex() {
        return colorHex;
    }

    public void setColorHex(String colorHex) {
        this.colorHex = colorHex;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public void setPublic(boolean aPublic) {
        isPublic = aPublic;
    }

    public int getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(int questionCount) {
        this.questionCount = questionCount;
    }

    public int getHighScore() {
        return highScore;
    }

    public void setHighScore(int highScore) {
        this.highScore = highScore;
    }
}
