package com.easyquiz.Database.Entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.easyquiz.Domain.QuestionModel;

@Entity(tableName = "questions")
public class QuestionEntity {
    @PrimaryKey
    public int id;
    public int categoryId;
    public String content;
    public String optionA;
    public String optionB;
    public String optionC;
    public String optionD;
    public int correctOption;
    public String explanation;
    public String difficulty;
    public boolean isBookmarked;

    public QuestionEntity() {}

    public static QuestionEntity fromModel(QuestionModel model) {
        QuestionEntity entity = new QuestionEntity();
        entity.id = model.getId();
        entity.categoryId = model.getCategoryId();
        entity.content = model.getContent();
        entity.optionA = model.getOptionA();
        entity.optionB = model.getOptionB();
        entity.optionC = model.getOptionC();
        entity.optionD = model.getOptionD();
        entity.correctOption = model.getCorrectOption();
        entity.explanation = model.getExplanation();
        entity.difficulty = model.getDifficulty();
        entity.isBookmarked = model.isBookmarked();
        return entity;
    }

    public QuestionModel toModel() {
        QuestionModel model = new QuestionModel();
        model.setId(id);
        model.setCategoryId(categoryId);
        model.setContent(content);
        model.setOptionA(optionA);
        model.setOptionB(optionB);
        model.setOptionC(optionC);
        model.setOptionD(optionD);
        model.setCorrectOption(correctOption);
        model.setExplanation(explanation);
        model.setDifficulty(difficulty);
        model.setBookmarked(isBookmarked);
        return model;
    }
}
