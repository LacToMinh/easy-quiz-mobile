package com.easyquiz.Database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.easyquiz.Database.Dao.CategoryDao;
import com.easyquiz.Database.Dao.QuestionDao;
import com.easyquiz.Database.Entity.CategoryEntity;
import com.easyquiz.Database.Entity.QuestionEntity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {CategoryEntity.class, QuestionEntity.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
  public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(4);
  private static volatile AppDatabase INSTANCE;

  public static AppDatabase getInstance(final Context context) {
    if (INSTANCE == null) {
      synchronized (AppDatabase.class) {
        if (INSTANCE == null) {
          INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
            AppDatabase.class, "easyquiz_local_db")
           .fallbackToDestructiveMigration()
           .build();
        }
      }
    }
    return INSTANCE;
  }

  public abstract CategoryDao categoryDao();

  public abstract QuestionDao questionDao();
}
