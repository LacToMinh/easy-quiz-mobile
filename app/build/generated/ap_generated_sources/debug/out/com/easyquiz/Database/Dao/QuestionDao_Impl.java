package com.easyquiz.Database.Dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.easyquiz.Database.Entity.QuestionEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class QuestionDao_Impl implements QuestionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<QuestionEntity> __insertionAdapterOfQuestionEntity;

  private final EntityDeletionOrUpdateAdapter<QuestionEntity> __deletionAdapterOfQuestionEntity;

  private final EntityDeletionOrUpdateAdapter<QuestionEntity> __updateAdapterOfQuestionEntity;

  private final SharedSQLiteStatement __preparedStmtOfUpdateBookmark;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  private final SharedSQLiteStatement __preparedStmtOfDeleteByCategory;

  public QuestionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfQuestionEntity = new EntityInsertionAdapter<QuestionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `questions` (`id`,`categoryId`,`content`,`optionA`,`optionB`,`optionC`,`optionD`,`correctOption`,`explanation`,`difficulty`,`isBookmarked`) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final QuestionEntity entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.categoryId);
        if (entity.content == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.content);
        }
        if (entity.optionA == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.optionA);
        }
        if (entity.optionB == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.optionB);
        }
        if (entity.optionC == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.optionC);
        }
        if (entity.optionD == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.optionD);
        }
        statement.bindLong(8, entity.correctOption);
        if (entity.explanation == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.explanation);
        }
        if (entity.difficulty == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.difficulty);
        }
        final int _tmp = entity.isBookmarked ? 1 : 0;
        statement.bindLong(11, _tmp);
      }
    };
    this.__deletionAdapterOfQuestionEntity = new EntityDeletionOrUpdateAdapter<QuestionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `questions` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final QuestionEntity entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfQuestionEntity = new EntityDeletionOrUpdateAdapter<QuestionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `questions` SET `id` = ?,`categoryId` = ?,`content` = ?,`optionA` = ?,`optionB` = ?,`optionC` = ?,`optionD` = ?,`correctOption` = ?,`explanation` = ?,`difficulty` = ?,`isBookmarked` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final QuestionEntity entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.categoryId);
        if (entity.content == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.content);
        }
        if (entity.optionA == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.optionA);
        }
        if (entity.optionB == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.optionB);
        }
        if (entity.optionC == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.optionC);
        }
        if (entity.optionD == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.optionD);
        }
        statement.bindLong(8, entity.correctOption);
        if (entity.explanation == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.explanation);
        }
        if (entity.difficulty == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.difficulty);
        }
        final int _tmp = entity.isBookmarked ? 1 : 0;
        statement.bindLong(11, _tmp);
        statement.bindLong(12, entity.id);
      }
    };
    this.__preparedStmtOfUpdateBookmark = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE questions SET isBookmarked = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM questions WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteByCategory = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM questions WHERE categoryId = ?";
        return _query;
      }
    };
  }

  @Override
  public void insertAll(final List<QuestionEntity> questions) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfQuestionEntity.insert(questions);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void insert(final QuestionEntity question) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfQuestionEntity.insert(question);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final QuestionEntity question) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfQuestionEntity.handle(question);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final QuestionEntity question) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfQuestionEntity.handle(question);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void updateBookmark(final int questionId, final boolean isBookmarked) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateBookmark.acquire();
    int _argIndex = 1;
    final int _tmp = isBookmarked ? 1 : 0;
    _stmt.bindLong(_argIndex, _tmp);
    _argIndex = 2;
    _stmt.bindLong(_argIndex, questionId);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfUpdateBookmark.release(_stmt);
    }
  }

  @Override
  public void deleteById(final int id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteById.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteById.release(_stmt);
    }
  }

  @Override
  public void deleteByCategory(final int categoryId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteByCategory.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, categoryId);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteByCategory.release(_stmt);
    }
  }

  @Override
  public LiveData<List<QuestionEntity>> getQuestionsByCategoryLive(final int categoryId) {
    final String _sql = "SELECT * FROM questions WHERE categoryId = ? ORDER BY id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, categoryId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"questions"}, false, new Callable<List<QuestionEntity>>() {
      @Override
      @Nullable
      public List<QuestionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
          final int _cursorIndexOfOptionA = CursorUtil.getColumnIndexOrThrow(_cursor, "optionA");
          final int _cursorIndexOfOptionB = CursorUtil.getColumnIndexOrThrow(_cursor, "optionB");
          final int _cursorIndexOfOptionC = CursorUtil.getColumnIndexOrThrow(_cursor, "optionC");
          final int _cursorIndexOfOptionD = CursorUtil.getColumnIndexOrThrow(_cursor, "optionD");
          final int _cursorIndexOfCorrectOption = CursorUtil.getColumnIndexOrThrow(_cursor, "correctOption");
          final int _cursorIndexOfExplanation = CursorUtil.getColumnIndexOrThrow(_cursor, "explanation");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfIsBookmarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isBookmarked");
          final List<QuestionEntity> _result = new ArrayList<QuestionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final QuestionEntity _item;
            _item = new QuestionEntity();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            _item.categoryId = _cursor.getInt(_cursorIndexOfCategoryId);
            if (_cursor.isNull(_cursorIndexOfContent)) {
              _item.content = null;
            } else {
              _item.content = _cursor.getString(_cursorIndexOfContent);
            }
            if (_cursor.isNull(_cursorIndexOfOptionA)) {
              _item.optionA = null;
            } else {
              _item.optionA = _cursor.getString(_cursorIndexOfOptionA);
            }
            if (_cursor.isNull(_cursorIndexOfOptionB)) {
              _item.optionB = null;
            } else {
              _item.optionB = _cursor.getString(_cursorIndexOfOptionB);
            }
            if (_cursor.isNull(_cursorIndexOfOptionC)) {
              _item.optionC = null;
            } else {
              _item.optionC = _cursor.getString(_cursorIndexOfOptionC);
            }
            if (_cursor.isNull(_cursorIndexOfOptionD)) {
              _item.optionD = null;
            } else {
              _item.optionD = _cursor.getString(_cursorIndexOfOptionD);
            }
            _item.correctOption = _cursor.getInt(_cursorIndexOfCorrectOption);
            if (_cursor.isNull(_cursorIndexOfExplanation)) {
              _item.explanation = null;
            } else {
              _item.explanation = _cursor.getString(_cursorIndexOfExplanation);
            }
            if (_cursor.isNull(_cursorIndexOfDifficulty)) {
              _item.difficulty = null;
            } else {
              _item.difficulty = _cursor.getString(_cursorIndexOfDifficulty);
            }
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsBookmarked);
            _item.isBookmarked = _tmp != 0;
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public List<QuestionEntity> getQuestionsByCategory(final int categoryId) {
    final String _sql = "SELECT * FROM questions WHERE categoryId = ? ORDER BY id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, categoryId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
      final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
      final int _cursorIndexOfOptionA = CursorUtil.getColumnIndexOrThrow(_cursor, "optionA");
      final int _cursorIndexOfOptionB = CursorUtil.getColumnIndexOrThrow(_cursor, "optionB");
      final int _cursorIndexOfOptionC = CursorUtil.getColumnIndexOrThrow(_cursor, "optionC");
      final int _cursorIndexOfOptionD = CursorUtil.getColumnIndexOrThrow(_cursor, "optionD");
      final int _cursorIndexOfCorrectOption = CursorUtil.getColumnIndexOrThrow(_cursor, "correctOption");
      final int _cursorIndexOfExplanation = CursorUtil.getColumnIndexOrThrow(_cursor, "explanation");
      final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
      final int _cursorIndexOfIsBookmarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isBookmarked");
      final List<QuestionEntity> _result = new ArrayList<QuestionEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final QuestionEntity _item;
        _item = new QuestionEntity();
        _item.id = _cursor.getInt(_cursorIndexOfId);
        _item.categoryId = _cursor.getInt(_cursorIndexOfCategoryId);
        if (_cursor.isNull(_cursorIndexOfContent)) {
          _item.content = null;
        } else {
          _item.content = _cursor.getString(_cursorIndexOfContent);
        }
        if (_cursor.isNull(_cursorIndexOfOptionA)) {
          _item.optionA = null;
        } else {
          _item.optionA = _cursor.getString(_cursorIndexOfOptionA);
        }
        if (_cursor.isNull(_cursorIndexOfOptionB)) {
          _item.optionB = null;
        } else {
          _item.optionB = _cursor.getString(_cursorIndexOfOptionB);
        }
        if (_cursor.isNull(_cursorIndexOfOptionC)) {
          _item.optionC = null;
        } else {
          _item.optionC = _cursor.getString(_cursorIndexOfOptionC);
        }
        if (_cursor.isNull(_cursorIndexOfOptionD)) {
          _item.optionD = null;
        } else {
          _item.optionD = _cursor.getString(_cursorIndexOfOptionD);
        }
        _item.correctOption = _cursor.getInt(_cursorIndexOfCorrectOption);
        if (_cursor.isNull(_cursorIndexOfExplanation)) {
          _item.explanation = null;
        } else {
          _item.explanation = _cursor.getString(_cursorIndexOfExplanation);
        }
        if (_cursor.isNull(_cursorIndexOfDifficulty)) {
          _item.difficulty = null;
        } else {
          _item.difficulty = _cursor.getString(_cursorIndexOfDifficulty);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsBookmarked);
        _item.isBookmarked = _tmp != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public LiveData<List<QuestionEntity>> getBookmarkedQuestionsLive() {
    final String _sql = "SELECT * FROM questions WHERE isBookmarked = 1 ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"questions"}, false, new Callable<List<QuestionEntity>>() {
      @Override
      @Nullable
      public List<QuestionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
          final int _cursorIndexOfOptionA = CursorUtil.getColumnIndexOrThrow(_cursor, "optionA");
          final int _cursorIndexOfOptionB = CursorUtil.getColumnIndexOrThrow(_cursor, "optionB");
          final int _cursorIndexOfOptionC = CursorUtil.getColumnIndexOrThrow(_cursor, "optionC");
          final int _cursorIndexOfOptionD = CursorUtil.getColumnIndexOrThrow(_cursor, "optionD");
          final int _cursorIndexOfCorrectOption = CursorUtil.getColumnIndexOrThrow(_cursor, "correctOption");
          final int _cursorIndexOfExplanation = CursorUtil.getColumnIndexOrThrow(_cursor, "explanation");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfIsBookmarked = CursorUtil.getColumnIndexOrThrow(_cursor, "isBookmarked");
          final List<QuestionEntity> _result = new ArrayList<QuestionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final QuestionEntity _item;
            _item = new QuestionEntity();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            _item.categoryId = _cursor.getInt(_cursorIndexOfCategoryId);
            if (_cursor.isNull(_cursorIndexOfContent)) {
              _item.content = null;
            } else {
              _item.content = _cursor.getString(_cursorIndexOfContent);
            }
            if (_cursor.isNull(_cursorIndexOfOptionA)) {
              _item.optionA = null;
            } else {
              _item.optionA = _cursor.getString(_cursorIndexOfOptionA);
            }
            if (_cursor.isNull(_cursorIndexOfOptionB)) {
              _item.optionB = null;
            } else {
              _item.optionB = _cursor.getString(_cursorIndexOfOptionB);
            }
            if (_cursor.isNull(_cursorIndexOfOptionC)) {
              _item.optionC = null;
            } else {
              _item.optionC = _cursor.getString(_cursorIndexOfOptionC);
            }
            if (_cursor.isNull(_cursorIndexOfOptionD)) {
              _item.optionD = null;
            } else {
              _item.optionD = _cursor.getString(_cursorIndexOfOptionD);
            }
            _item.correctOption = _cursor.getInt(_cursorIndexOfCorrectOption);
            if (_cursor.isNull(_cursorIndexOfExplanation)) {
              _item.explanation = null;
            } else {
              _item.explanation = _cursor.getString(_cursorIndexOfExplanation);
            }
            if (_cursor.isNull(_cursorIndexOfDifficulty)) {
              _item.difficulty = null;
            } else {
              _item.difficulty = _cursor.getString(_cursorIndexOfDifficulty);
            }
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsBookmarked);
            _item.isBookmarked = _tmp != 0;
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
