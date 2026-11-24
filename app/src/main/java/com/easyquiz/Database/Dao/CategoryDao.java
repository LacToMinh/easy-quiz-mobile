package com.easyquiz.Database.Dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.easyquiz.Database.Entity.CategoryEntity;

import java.util.List;

@Dao
public interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY (CASE WHEN id >= 100 THEN 0 ELSE 1 END), id ASC")
    LiveData<List<CategoryEntity>> getAllCategoriesLive();

    @Query("SELECT * FROM categories ORDER BY (CASE WHEN id >= 100 THEN 0 ELSE 1 END), id ASC")
    List<CategoryEntity> getAllCategories();

    @Query("SELECT * FROM categories WHERE id < 100 OR ownerUserId = :userId ORDER BY (CASE WHEN id >= 100 THEN 0 ELSE 1 END), id ASC")
    List<CategoryEntity> getCategoriesForUser(int userId);

    @Query("SELECT * FROM categories WHERE id >= 100 AND ownerUserId = :userId ORDER BY id DESC")
    List<CategoryEntity> getCustomCategoriesForUser(int userId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<CategoryEntity> categories);

    @Query("UPDATE categories SET highScore = :highScore WHERE id = :id AND highScore < :highScore")
    void updateHighScore(int id, int highScore);

    @Query("UPDATE categories SET questionCount = :count WHERE id = :id")
    void updateQuestionCount(int id, int count);

    @Query("DELETE FROM categories WHERE id = :id")
    void deleteById(int id);

    @Query("DELETE FROM categories")
    void deleteAll();
}
