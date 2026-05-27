package com.taskmanager.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.taskmanager.model.TaskProgress;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

@SuppressWarnings({"unchecked", "deprecation"})
public final class TaskProgressDao_Impl implements TaskProgressDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<TaskProgress> __insertionAdapterOfTaskProgress;

  private final EntityDeletionOrUpdateAdapter<TaskProgress> __updateAdapterOfTaskProgress;

  public TaskProgressDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTaskProgress = new EntityInsertionAdapter<TaskProgress>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `task_progress` (`id`,`taskId`,`userId`,`progressPercent`,`note`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final TaskProgress entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.taskId);
        statement.bindLong(3, entity.userId);
        statement.bindLong(4, entity.progressPercent);
        if (entity.note == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.note);
        }
        if (entity.updatedAt == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.updatedAt);
        }
      }
    };
    this.__updateAdapterOfTaskProgress = new EntityDeletionOrUpdateAdapter<TaskProgress>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `task_progress` SET `id` = ?,`taskId` = ?,`userId` = ?,`progressPercent` = ?,`note` = ?,`updatedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final TaskProgress entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.taskId);
        statement.bindLong(3, entity.userId);
        statement.bindLong(4, entity.progressPercent);
        if (entity.note == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.note);
        }
        if (entity.updatedAt == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.updatedAt);
        }
        statement.bindLong(7, entity.id);
      }
    };
  }

  @Override
  public long insert(final TaskProgress progress) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfTaskProgress.insertAndReturnId(progress);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final TaskProgress progress) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfTaskProgress.handle(progress);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public LiveData<List<TaskProgress>> getProgressByTask(final int taskId) {
    final String _sql = "SELECT * FROM task_progress WHERE taskId = ? ORDER BY updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, taskId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"task_progress"}, false, new Callable<List<TaskProgress>>() {
      @Override
      @Nullable
      public List<TaskProgress> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTaskId = CursorUtil.getColumnIndexOrThrow(_cursor, "taskId");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfProgressPercent = CursorUtil.getColumnIndexOrThrow(_cursor, "progressPercent");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<TaskProgress> _result = new ArrayList<TaskProgress>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TaskProgress _item;
            _item = new TaskProgress();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            _item.taskId = _cursor.getInt(_cursorIndexOfTaskId);
            _item.userId = _cursor.getInt(_cursorIndexOfUserId);
            _item.progressPercent = _cursor.getInt(_cursorIndexOfProgressPercent);
            if (_cursor.isNull(_cursorIndexOfNote)) {
              _item.note = null;
            } else {
              _item.note = _cursor.getString(_cursorIndexOfNote);
            }
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _item.updatedAt = null;
            } else {
              _item.updatedAt = _cursor.getString(_cursorIndexOfUpdatedAt);
            }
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
  public TaskProgress getLatestProgressSync(final int taskId) {
    final String _sql = "SELECT * FROM task_progress WHERE taskId = ? ORDER BY updatedAt DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, taskId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTaskId = CursorUtil.getColumnIndexOrThrow(_cursor, "taskId");
      final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
      final int _cursorIndexOfProgressPercent = CursorUtil.getColumnIndexOrThrow(_cursor, "progressPercent");
      final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final TaskProgress _result;
      if (_cursor.moveToFirst()) {
        _result = new TaskProgress();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        _result.taskId = _cursor.getInt(_cursorIndexOfTaskId);
        _result.userId = _cursor.getInt(_cursorIndexOfUserId);
        _result.progressPercent = _cursor.getInt(_cursorIndexOfProgressPercent);
        if (_cursor.isNull(_cursorIndexOfNote)) {
          _result.note = null;
        } else {
          _result.note = _cursor.getString(_cursorIndexOfNote);
        }
        if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
          _result.updatedAt = null;
        } else {
          _result.updatedAt = _cursor.getString(_cursorIndexOfUpdatedAt);
        }
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<TaskProgress> getProgressHistorySync(final int taskId) {
    final String _sql = "SELECT * FROM task_progress WHERE taskId = ? ORDER BY updatedAt ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, taskId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTaskId = CursorUtil.getColumnIndexOrThrow(_cursor, "taskId");
      final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
      final int _cursorIndexOfProgressPercent = CursorUtil.getColumnIndexOrThrow(_cursor, "progressPercent");
      final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final List<TaskProgress> _result = new ArrayList<TaskProgress>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final TaskProgress _item;
        _item = new TaskProgress();
        _item.id = _cursor.getInt(_cursorIndexOfId);
        _item.taskId = _cursor.getInt(_cursorIndexOfTaskId);
        _item.userId = _cursor.getInt(_cursorIndexOfUserId);
        _item.progressPercent = _cursor.getInt(_cursorIndexOfProgressPercent);
        if (_cursor.isNull(_cursorIndexOfNote)) {
          _item.note = null;
        } else {
          _item.note = _cursor.getString(_cursorIndexOfNote);
        }
        if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
          _item.updatedAt = null;
        } else {
          _item.updatedAt = _cursor.getString(_cursorIndexOfUpdatedAt);
        }
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
