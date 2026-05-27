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
import com.taskmanager.model.GroupChat;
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
public final class GroupChatDao_Impl implements GroupChatDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<GroupChat> __insertionAdapterOfGroupChat;

  private final EntityDeletionOrUpdateAdapter<GroupChat> __deletionAdapterOfGroupChat;

  public GroupChatDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfGroupChat = new EntityInsertionAdapter<GroupChat>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `group_chats` (`id`,`projectId`,`senderId`,`messageType`,`content`,`fileUri`,`taskRefId`,`sentAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final GroupChat entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.projectId);
        statement.bindLong(3, entity.senderId);
        if (entity.messageType == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.messageType);
        }
        if (entity.content == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.content);
        }
        if (entity.fileUri == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.fileUri);
        }
        if (entity.taskRefId == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.taskRefId);
        }
        if (entity.sentAt == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.sentAt);
        }
      }
    };
    this.__deletionAdapterOfGroupChat = new EntityDeletionOrUpdateAdapter<GroupChat>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `group_chats` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final GroupChat entity) {
        statement.bindLong(1, entity.id);
      }
    };
  }

  @Override
  public long insert(final GroupChat chat) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfGroupChat.insertAndReturnId(chat);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final GroupChat chat) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfGroupChat.handle(chat);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public LiveData<List<GroupChat>> getChatsByProject(final int projectId) {
    final String _sql = "SELECT * FROM group_chats WHERE projectId = ? ORDER BY sentAt ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, projectId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"group_chats"}, false, new Callable<List<GroupChat>>() {
      @Override
      @Nullable
      public List<GroupChat> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectId");
          final int _cursorIndexOfSenderId = CursorUtil.getColumnIndexOrThrow(_cursor, "senderId");
          final int _cursorIndexOfMessageType = CursorUtil.getColumnIndexOrThrow(_cursor, "messageType");
          final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
          final int _cursorIndexOfFileUri = CursorUtil.getColumnIndexOrThrow(_cursor, "fileUri");
          final int _cursorIndexOfTaskRefId = CursorUtil.getColumnIndexOrThrow(_cursor, "taskRefId");
          final int _cursorIndexOfSentAt = CursorUtil.getColumnIndexOrThrow(_cursor, "sentAt");
          final List<GroupChat> _result = new ArrayList<GroupChat>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final GroupChat _item;
            _item = new GroupChat();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            _item.projectId = _cursor.getInt(_cursorIndexOfProjectId);
            _item.senderId = _cursor.getInt(_cursorIndexOfSenderId);
            if (_cursor.isNull(_cursorIndexOfMessageType)) {
              _item.messageType = null;
            } else {
              _item.messageType = _cursor.getString(_cursorIndexOfMessageType);
            }
            if (_cursor.isNull(_cursorIndexOfContent)) {
              _item.content = null;
            } else {
              _item.content = _cursor.getString(_cursorIndexOfContent);
            }
            if (_cursor.isNull(_cursorIndexOfFileUri)) {
              _item.fileUri = null;
            } else {
              _item.fileUri = _cursor.getString(_cursorIndexOfFileUri);
            }
            if (_cursor.isNull(_cursorIndexOfTaskRefId)) {
              _item.taskRefId = null;
            } else {
              _item.taskRefId = _cursor.getInt(_cursorIndexOfTaskRefId);
            }
            if (_cursor.isNull(_cursorIndexOfSentAt)) {
              _item.sentAt = null;
            } else {
              _item.sentAt = _cursor.getString(_cursorIndexOfSentAt);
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
  public GroupChat getLastMessage(final int projectId) {
    final String _sql = "SELECT * FROM group_chats WHERE projectId = ? ORDER BY sentAt DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, projectId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfProjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectId");
      final int _cursorIndexOfSenderId = CursorUtil.getColumnIndexOrThrow(_cursor, "senderId");
      final int _cursorIndexOfMessageType = CursorUtil.getColumnIndexOrThrow(_cursor, "messageType");
      final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
      final int _cursorIndexOfFileUri = CursorUtil.getColumnIndexOrThrow(_cursor, "fileUri");
      final int _cursorIndexOfTaskRefId = CursorUtil.getColumnIndexOrThrow(_cursor, "taskRefId");
      final int _cursorIndexOfSentAt = CursorUtil.getColumnIndexOrThrow(_cursor, "sentAt");
      final GroupChat _result;
      if (_cursor.moveToFirst()) {
        _result = new GroupChat();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        _result.projectId = _cursor.getInt(_cursorIndexOfProjectId);
        _result.senderId = _cursor.getInt(_cursorIndexOfSenderId);
        if (_cursor.isNull(_cursorIndexOfMessageType)) {
          _result.messageType = null;
        } else {
          _result.messageType = _cursor.getString(_cursorIndexOfMessageType);
        }
        if (_cursor.isNull(_cursorIndexOfContent)) {
          _result.content = null;
        } else {
          _result.content = _cursor.getString(_cursorIndexOfContent);
        }
        if (_cursor.isNull(_cursorIndexOfFileUri)) {
          _result.fileUri = null;
        } else {
          _result.fileUri = _cursor.getString(_cursorIndexOfFileUri);
        }
        if (_cursor.isNull(_cursorIndexOfTaskRefId)) {
          _result.taskRefId = null;
        } else {
          _result.taskRefId = _cursor.getInt(_cursorIndexOfTaskRefId);
        }
        if (_cursor.isNull(_cursorIndexOfSentAt)) {
          _result.sentAt = null;
        } else {
          _result.sentAt = _cursor.getString(_cursorIndexOfSentAt);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
