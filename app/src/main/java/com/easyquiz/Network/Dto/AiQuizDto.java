package com.easyquiz.Network.Dto;

import com.easyquiz.Domain.QuestionModel;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

public class AiQuizDto {

    public static class GenerateRequest implements Serializable {
        @SerializedName("topic")
        private String topic;

        @SerializedName("questionCount")
        private int questionCount;

        @SerializedName("difficulty")
        private String difficulty;

        public GenerateRequest(String topic, int questionCount, String difficulty) {
            this.topic = topic;
            this.questionCount = questionCount;
            this.difficulty = difficulty;
        }

        public String getTopic() { return topic; }
        public void setTopic(String topic) { this.topic = topic; }

        public int getQuestionCount() { return questionCount; }
        public void setQuestionCount(int questionCount) { this.questionCount = questionCount; }

        public String getDifficulty() { return difficulty; }
        public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    }

    public static class GenerateResponse implements Serializable {
        @SerializedName("success")
        private boolean success;

        @SerializedName("source")
        private String source;

        @SerializedName("model")
        private String model;

        @SerializedName("topic")
        private String topic;

        @SerializedName("questionCount")
        private int questionCount;

        @SerializedName("questions")
        private List<QuestionModel> questions;

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }

        public String getSource() { return source; }
        public void setSource(String source) { this.source = source; }

        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }

        public String getTopic() { return topic; }
        public void setTopic(String topic) { this.topic = topic; }

        public int getQuestionCount() { return questionCount; }
        public void setQuestionCount(int questionCount) { this.questionCount = questionCount; }

        public List<QuestionModel> getQuestions() { return questions; }
        public void setQuestions(List<QuestionModel> questions) { this.questions = questions; }
    }
}
