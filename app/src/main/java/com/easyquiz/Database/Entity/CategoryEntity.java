package com.easyquiz.Database.Entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.easyquiz.Domain.CategoryModel;

@Entity(tableName = "categories")
public class CategoryEntity {
    @PrimaryKey
    public int id;
    public String name;
    public String description;
    public String iconName;
    public String colorHex;
    public boolean isPublic;
    public int questionCount;
    public int highScore;
    public int ownerUserId;

    public CategoryEntity() {}

    public static CategoryEntity fromModel(CategoryModel model) {
        CategoryEntity entity = new CategoryEntity();
        entity.id = model.getId();
        entity.name = model.getName();
        entity.description = model.getDescription();
        entity.iconName = model.getIconName();
        entity.colorHex = model.getColorHex();
        entity.isPublic = model.isPublic();
        entity.questionCount = model.getQuestionCount();
        entity.highScore = model.getHighScore();
        entity.ownerUserId = 0;
        return entity;
    }

    public CategoryModel toModel() {
        return new CategoryModel(id, name, description, iconName, colorHex, questionCount, highScore);
    }
}
