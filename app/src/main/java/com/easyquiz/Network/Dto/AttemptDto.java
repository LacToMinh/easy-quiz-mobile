package com.easyquiz.Network.Dto;

import com.easyquiz.Domain.CategoryModel;

import java.io.Serializable;
import java.util.List;

public class AttemptDto {
    public static class AnswerItem implements Serializable {
        private int questionId;
        private int selectedOption;

        public AnswerItem(int questionId, int selectedOption) {
            this.questionId = questionId;
            this.selectedOption = selectedOption;
        }

        public int getQuestionId() { return questionId; }
        public int getSelectedOption() { return selectedOption; }
    }

    public static class SubmitRequest implements Serializable {
        private int categoryId;
        private int durationSeconds;
        private List<AnswerItem> answers;

        public SubmitRequest(int categoryId, int durationSeconds, List<AnswerItem> answers) {
            this.categoryId = categoryId;
            this.durationSeconds = durationSeconds;
            this.answers = answers;
        }

        public int getCategoryId() { return categoryId; }
        public int getDurationSeconds() { return durationSeconds; }
        public List<AnswerItem> getAnswers() { return answers; }
    }

    public static class SubmitResponse implements Serializable {
        private String message;
        private int attemptId;
        private int score;
        private int totalQuestions;
        private int correctCount;
        private int wrongCount;
        private int durationSeconds;
        private int coinsEarned;
        private boolean isPerfect;
        private CategoryModel category;

        public SubmitResponse() {}

        public SubmitResponse(String message, int attemptId, int score, int totalQuestions, int correctCount, int wrongCount, int durationSeconds, int coinsEarned, boolean isPerfect, CategoryModel category) {
            this.message = message;
            this.attemptId = attemptId;
            this.score = score;
            this.totalQuestions = totalQuestions;
            this.correctCount = correctCount;
            this.wrongCount = wrongCount;
            this.durationSeconds = durationSeconds;
            this.coinsEarned = coinsEarned;
            this.isPerfect = isPerfect;
            this.category = category;
        }

        public String getMessage() { return message; }
        public int getAttemptId() { return attemptId; }
        public int getScore() { return score; }
        public int getTotalQuestions() { return totalQuestions; }
        public int getCorrectCount() { return correctCount; }
        public int getWrongCount() { return wrongCount; }
        public int getDurationSeconds() { return durationSeconds; }
        public int getCoinsEarned() { return coinsEarned; }
        public boolean isPerfect() { return isPerfect; }
        public CategoryModel getCategory() { return category; }
    }
}
