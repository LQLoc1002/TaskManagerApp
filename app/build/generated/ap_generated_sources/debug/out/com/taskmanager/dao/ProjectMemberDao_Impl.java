package com.taskmanager.dao;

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
import com.taskmanager.model.ProjectMember;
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
public final class ProjectMemberDao_Impl implements ProjectMemberDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ProjectMember> __insertionAdapterOfProjectMember;

  private final EntityDeletionOrUpdateAdapter<ProjectMember> __deletionAdapterOfProjectMember;

  private final EntityDeletionOrUpdateAdapter<ProjectMember> __updateAdapterOfProjectMember;

  private final SharedSQLiteStatement __preparedStmtOfRemoveMember;

  public ProjectMemberDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfProjectMember = new EntityInsertionAdapter<ProjectMember>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `project_members` (`id`,`projectId`,`userId`,`role`,`joinedAt`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ProjectMember entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.projectId);
        statement.bindLong(3, entity.userId);
        if (entity.role == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.role);
        }
        if (entity.joinedAt == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.joinedAt);
        }
      }
    };
    this.__deletionAdapterOfProjectMember = new EntityDeletionOrUpdateAdapter<ProjectMember>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `project_members` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ProjectMember entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfProjectMember = new EntityDeletionOrUpdateAdapter<ProjectMember>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `project_members` SET `id` = ?,`projectId` = ?,`userId` = ?,`role` = ?,`joinedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ProjectMember entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.projectId);
        statement.bindLong(3, entity.userId);
        if (entity.role == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.role);
        }
        if (entity.joinedAt == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.joinedAt);
        }
        statement.bindLong(6, entity.id);
      }
    };
    this.__preparedStmtOfRemoveMember = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM project_members WHERE projectId = ? AND userId = ?";
        return _query;
      }
    };
  }

  @Override
  public long insert(final ProjectMember member) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfProjectMember.insertAndReturnId(member);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final ProjectMember member) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfProjectMember.handle(member);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final ProjectMember member) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfProjectMember.handle(member);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void removeMember(final int projectId, final int userId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfRemoveMember.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, projectId);
    _argIndex = 2;
    _stmt.bindLong(_argIndex, userId);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfRemoveMember.release(_stmt);
    }
  }

  @Override
  public LiveData<List<ProjectMember>> getMembersByProject(final int projectId) {
    final String _sql = "SELECT * FROM project_members WHERE projectId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, projectId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"project_members"}, false, new Callable<List<ProjectMember>>() {
      @Override
      @Nullable
      public List<ProjectMember> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectId");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
          final int _cursorIndexOfJoinedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "joinedAt");
          final List<ProjectMember> _result = new ArrayList<ProjectMember>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProjectMember _item;
            _item = new ProjectMember();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            _item.projectId = _cursor.getInt(_cursorIndexOfProjectId);
            _item.userId = _cursor.getInt(_cursorIndexOfUserId);
            if (_cursor.isNull(_cursorIndexOfRole)) {
              _item.role = null;
            } else {
              _item.role = _cursor.getString(_cursorIndexOfRole);
            }
            if (_cursor.isNull(_cursorIndexOfJoinedAt)) {
              _item.joinedAt = null;
            } else {
              _item.joinedAt = _cursor.getString(_cursorIndexOfJoinedAt);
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
  public List<ProjectMember> getMembersByProjectSync(final int projectId) {
    final String _sql = "SELECT * FROM project_members WHERE projectId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, projectId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfProjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectId");
      final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
      final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
      final int _cursorIndexOfJoinedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "joinedAt");
      final List<ProjectMember> _result = new ArrayList<ProjectMember>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ProjectMember _item;
        _item = new ProjectMember();
        _item.id = _cursor.getInt(_cursorIndexOfId);
        _item.projectId = _cursor.getInt(_cursorIndexOfProjectId);
        _item.userId = _cursor.getInt(_cursorIndexOfUserId);
        if (_cursor.isNull(_cursorIndexOfRole)) {
          _item.role = null;
        } else {
          _item.role = _cursor.getString(_cursorIndexOfRole);
        }
        if (_cursor.isNull(_cursorIndexOfJoinedAt)) {
          _item.joinedAt = null;
        } else {
          _item.joinedAt = _cursor.getString(_cursorIndexOfJoinedAt);
        }
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public ProjectMember getMember(final int projectId, final int userId) {
    final String _sql = "SELECT * FROM project_members WHERE projectId = ? AND userId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, projectId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, userId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfProjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectId");
      final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
      final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
      final int _cursorIndexOfJoinedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "joinedAt");
      final ProjectMember _result;
      if (_cursor.moveToFirst()) {
        _result = new ProjectMember();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        _result.projectId = _cursor.getInt(_cursorIndexOfProjectId);
        _result.userId = _cursor.getInt(_cursorIndexOfUserId);
        if (_cursor.isNull(_cursorIndexOfRole)) {
          _result.role = null;
        } else {
          _result.role = _cursor.getString(_cursorIndexOfRole);
        }
        if (_cursor.isNull(_cursorIndexOfJoinedAt)) {
          _result.joinedAt = null;
        } else {
          _result.joinedAt = _cursor.getString(_cursorIndexOfJoinedAt);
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
  public ProjectMember getMemberSync(final int projectId, final int userId) {
    final String _sql = "SELECT * FROM project_members WHERE projectId = ? AND userId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, projectId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, userId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfProjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectId");
      final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
      final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
      final int _cursorIndexOfJoinedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "joinedAt");
      final ProjectMember _result;
      if (_cursor.moveToFirst()) {
        _result = new ProjectMember();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        _result.projectId = _cursor.getInt(_cursorIndexOfProjectId);
        _result.userId = _cursor.getInt(_cursorIndexOfUserId);
        if (_cursor.isNull(_cursorIndexOfRole)) {
          _result.role = null;
        } else {
          _result.role = _cursor.getString(_cursorIndexOfRole);
        }
        if (_cursor.isNull(_cursorIndexOfJoinedAt)) {
          _result.joinedAt = null;
        } else {
          _result.joinedAt = _cursor.getString(_cursorIndexOfJoinedAt);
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
  public int getMemberCount(final int projectId) {
    final String _sql = "SELECT COUNT(*) FROM project_members WHERE projectId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, projectId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getInt(0);
      } else {
        _result = 0;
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
