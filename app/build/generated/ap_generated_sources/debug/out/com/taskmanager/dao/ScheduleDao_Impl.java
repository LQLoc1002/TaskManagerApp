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
import com.taskmanager.model.Schedule;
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
public final class ScheduleDao_Impl implements ScheduleDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Schedule> __insertionAdapterOfSchedule;

  private final EntityDeletionOrUpdateAdapter<Schedule> __deletionAdapterOfSchedule;

  private final EntityDeletionOrUpdateAdapter<Schedule> __updateAdapterOfSchedule;

  public ScheduleDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfSchedule = new EntityInsertionAdapter<Schedule>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `schedules` (`id`,`userId`,`title`,`type`,`startDateTime`,`endDateTime`,`googleCalendarId`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Schedule entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.userId);
        if (entity.title == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.title);
        }
        if (entity.type == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.type);
        }
        if (entity.startDateTime == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.startDateTime);
        }
        if (entity.endDateTime == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.endDateTime);
        }
        if (entity.googleCalendarId == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.googleCalendarId);
        }
      }
    };
    this.__deletionAdapterOfSchedule = new EntityDeletionOrUpdateAdapter<Schedule>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `schedules` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Schedule entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfSchedule = new EntityDeletionOrUpdateAdapter<Schedule>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `schedules` SET `id` = ?,`userId` = ?,`title` = ?,`type` = ?,`startDateTime` = ?,`endDateTime` = ?,`googleCalendarId` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Schedule entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.userId);
        if (entity.title == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.title);
        }
        if (entity.type == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.type);
        }
        if (entity.startDateTime == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.startDateTime);
        }
        if (entity.endDateTime == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.endDateTime);
        }
        if (entity.googleCalendarId == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.googleCalendarId);
        }
        statement.bindLong(8, entity.id);
      }
    };
  }

  @Override
  public long insert(final Schedule schedule) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfSchedule.insertAndReturnId(schedule);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final Schedule schedule) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfSchedule.handle(schedule);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final Schedule schedule) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfSchedule.handle(schedule);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public LiveData<List<Schedule>> getSchedulesByUser(final int userId) {
    final String _sql = "SELECT * FROM schedules WHERE userId = ? ORDER BY startDateTime ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, userId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"schedules"}, false, new Callable<List<Schedule>>() {
      @Override
      @Nullable
      public List<Schedule> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfStartDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startDateTime");
          final int _cursorIndexOfEndDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endDateTime");
          final int _cursorIndexOfGoogleCalendarId = CursorUtil.getColumnIndexOrThrow(_cursor, "googleCalendarId");
          final List<Schedule> _result = new ArrayList<Schedule>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Schedule _item;
            _item = new Schedule();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            _item.userId = _cursor.getInt(_cursorIndexOfUserId);
            if (_cursor.isNull(_cursorIndexOfTitle)) {
              _item.title = null;
            } else {
              _item.title = _cursor.getString(_cursorIndexOfTitle);
            }
            if (_cursor.isNull(_cursorIndexOfType)) {
              _item.type = null;
            } else {
              _item.type = _cursor.getString(_cursorIndexOfType);
            }
            if (_cursor.isNull(_cursorIndexOfStartDateTime)) {
              _item.startDateTime = null;
            } else {
              _item.startDateTime = _cursor.getString(_cursorIndexOfStartDateTime);
            }
            if (_cursor.isNull(_cursorIndexOfEndDateTime)) {
              _item.endDateTime = null;
            } else {
              _item.endDateTime = _cursor.getString(_cursorIndexOfEndDateTime);
            }
            if (_cursor.isNull(_cursorIndexOfGoogleCalendarId)) {
              _item.googleCalendarId = null;
            } else {
              _item.googleCalendarId = _cursor.getString(_cursorIndexOfGoogleCalendarId);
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
  public LiveData<List<Schedule>> getSchedulesByType(final int userId, final String type) {
    final String _sql = "SELECT * FROM schedules WHERE userId = ? AND type = ? ORDER BY startDateTime ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, userId);
    _argIndex = 2;
    if (type == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, type);
    }
    return __db.getInvalidationTracker().createLiveData(new String[] {"schedules"}, false, new Callable<List<Schedule>>() {
      @Override
      @Nullable
      public List<Schedule> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfStartDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startDateTime");
          final int _cursorIndexOfEndDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endDateTime");
          final int _cursorIndexOfGoogleCalendarId = CursorUtil.getColumnIndexOrThrow(_cursor, "googleCalendarId");
          final List<Schedule> _result = new ArrayList<Schedule>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Schedule _item;
            _item = new Schedule();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            _item.userId = _cursor.getInt(_cursorIndexOfUserId);
            if (_cursor.isNull(_cursorIndexOfTitle)) {
              _item.title = null;
            } else {
              _item.title = _cursor.getString(_cursorIndexOfTitle);
            }
            if (_cursor.isNull(_cursorIndexOfType)) {
              _item.type = null;
            } else {
              _item.type = _cursor.getString(_cursorIndexOfType);
            }
            if (_cursor.isNull(_cursorIndexOfStartDateTime)) {
              _item.startDateTime = null;
            } else {
              _item.startDateTime = _cursor.getString(_cursorIndexOfStartDateTime);
            }
            if (_cursor.isNull(_cursorIndexOfEndDateTime)) {
              _item.endDateTime = null;
            } else {
              _item.endDateTime = _cursor.getString(_cursorIndexOfEndDateTime);
            }
            if (_cursor.isNull(_cursorIndexOfGoogleCalendarId)) {
              _item.googleCalendarId = null;
            } else {
              _item.googleCalendarId = _cursor.getString(_cursorIndexOfGoogleCalendarId);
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
  public Schedule getScheduleByIdSync(final int id) {
    final String _sql = "SELECT * FROM schedules WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
      final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
      final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
      final int _cursorIndexOfStartDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startDateTime");
      final int _cursorIndexOfEndDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endDateTime");
      final int _cursorIndexOfGoogleCalendarId = CursorUtil.getColumnIndexOrThrow(_cursor, "googleCalendarId");
      final Schedule _result;
      if (_cursor.moveToFirst()) {
        _result = new Schedule();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        _result.userId = _cursor.getInt(_cursorIndexOfUserId);
        if (_cursor.isNull(_cursorIndexOfTitle)) {
          _result.title = null;
        } else {
          _result.title = _cursor.getString(_cursorIndexOfTitle);
        }
        if (_cursor.isNull(_cursorIndexOfType)) {
          _result.type = null;
        } else {
          _result.type = _cursor.getString(_cursorIndexOfType);
        }
        if (_cursor.isNull(_cursorIndexOfStartDateTime)) {
          _result.startDateTime = null;
        } else {
          _result.startDateTime = _cursor.getString(_cursorIndexOfStartDateTime);
        }
        if (_cursor.isNull(_cursorIndexOfEndDateTime)) {
          _result.endDateTime = null;
        } else {
          _result.endDateTime = _cursor.getString(_cursorIndexOfEndDateTime);
        }
        if (_cursor.isNull(_cursorIndexOfGoogleCalendarId)) {
          _result.googleCalendarId = null;
        } else {
          _result.googleCalendarId = _cursor.getString(_cursorIndexOfGoogleCalendarId);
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
  public LiveData<List<Schedule>> getSchedulesInRange(final int userId, final String from,
      final String to) {
    final String _sql = "SELECT * FROM schedules WHERE userId = ? AND startDateTime >= ? AND endDateTime <= ? ORDER BY startDateTime ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, userId);
    _argIndex = 2;
    if (from == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, from);
    }
    _argIndex = 3;
    if (to == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, to);
    }
    return __db.getInvalidationTracker().createLiveData(new String[] {"schedules"}, false, new Callable<List<Schedule>>() {
      @Override
      @Nullable
      public List<Schedule> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfStartDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startDateTime");
          final int _cursorIndexOfEndDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endDateTime");
          final int _cursorIndexOfGoogleCalendarId = CursorUtil.getColumnIndexOrThrow(_cursor, "googleCalendarId");
          final List<Schedule> _result = new ArrayList<Schedule>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Schedule _item;
            _item = new Schedule();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            _item.userId = _cursor.getInt(_cursorIndexOfUserId);
            if (_cursor.isNull(_cursorIndexOfTitle)) {
              _item.title = null;
            } else {
              _item.title = _cursor.getString(_cursorIndexOfTitle);
            }
            if (_cursor.isNull(_cursorIndexOfType)) {
              _item.type = null;
            } else {
              _item.type = _cursor.getString(_cursorIndexOfType);
            }
            if (_cursor.isNull(_cursorIndexOfStartDateTime)) {
              _item.startDateTime = null;
            } else {
              _item.startDateTime = _cursor.getString(_cursorIndexOfStartDateTime);
            }
            if (_cursor.isNull(_cursorIndexOfEndDateTime)) {
              _item.endDateTime = null;
            } else {
              _item.endDateTime = _cursor.getString(_cursorIndexOfEndDateTime);
            }
            if (_cursor.isNull(_cursorIndexOfGoogleCalendarId)) {
              _item.googleCalendarId = null;
            } else {
              _item.googleCalendarId = _cursor.getString(_cursorIndexOfGoogleCalendarId);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
