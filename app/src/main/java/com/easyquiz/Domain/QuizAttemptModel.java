package com.easyquiz.Domain;

import java.io.Serializable;
import java.util.List;

public class QuizAttemptModel implements Serializable {
    private int id;
    private int userId;
    private int categoryId;
    private int score;
    private int totalQuestions;
    private int correctCount;
    private int wrongCount;
    private int durationSeconds;
    private int coinsEarned;
    private boolean isPerfect;
    private String createdAt;
    private CategoryModel category;
    private List<QuestionModel> details;

    public QuizAttemptModel() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }

    public int getCorrectCount() { return correctCount; }
    public void setCorrectCount(int correctCount) { this.correctCount = correctCount; }

    public int getWrongCount() { return wrongCount; }
    public void setWrongCount(int wrongCount) { this.wrongCount = wrongCount; }

    public int getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(int durationSeconds) { this.durationSeconds = durationSeconds; }

    public int getCoinsEarned() { return coinsEarned; }
    public void setCoinsEarned(int coinsEarned) { this.coinsEarned = coinsEarned; }

    public boolean isPerfect() { return isPerfect; }
    public void setPerfect(boolean perfect) { isPerfect = perfect; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public CategoryModel getCategory() { return category; }
    public void setCategory(CategoryModel category) { this.category = category; }

    public List<QuestionModel> getDetails() { return details; }
    public void setDetails(List<QuestionModel> details) { this.details = details; }
}
