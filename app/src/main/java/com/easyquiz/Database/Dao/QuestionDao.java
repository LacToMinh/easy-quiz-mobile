package com.easyquiz.Database.Dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.easyquiz.Database.Entity.QuestionEntity;

import java.util.List;

@Dao
public interface QuestionDao {
    @Query("SELECT * FROM questions WHERE categoryId = :categoryId ORDER BY id ASC")
    LiveData<List<QuestionEntity>> getQuestionsByCategoryLive(int categoryId);

    @Query("SELECT * FROM questions WHERE categoryId = :categoryId ORDER BY id ASC")
    List<QuestionEntity> getQuestionsByCategory(int categoryId);

    @Query("SELECT * FROM questions WHERE isBookmarked = 1 ORDER BY id DESC")
    LiveData<List<QuestionEntity>> getBookmarkedQuestionsLive();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<QuestionEntity> questions);

    @Query("UPDATE questions SET isBookmarked = :isBookmarked WHERE id = :questionId")
    void updateBookmark(int questionId, boolean isBookmarked);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(QuestionEntity question);

    @androidx.room.Update
    void update(QuestionEntity question);

    @androidx.room.Delete
    void delete(QuestionEntity question);

    @Query("DELETE FROM questions WHERE id = :id")
    void deleteById(int id);

    @Query("DELETE FROM questions WHERE categoryId = :categoryId")
    void deleteByCategory(int categoryId);
}
