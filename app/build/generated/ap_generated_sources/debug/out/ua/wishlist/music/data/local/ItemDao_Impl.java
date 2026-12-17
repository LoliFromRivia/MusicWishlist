package ua.wishlist.music.data.local;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.processing.Generated;
import ua.wishlist.music.model.Item;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class ItemDao_Impl implements ItemDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Item> __insertionAdapterOfItem;

  private final EntityDeletionOrUpdateAdapter<Item> __deletionAdapterOfItem;

  public ItemDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfItem = new EntityInsertionAdapter<Item>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `items` (`id`,`kind`,`title`,`artist`,`note`,`goals`,`done`,`favorite`,`wishlist`,`listened`,`playing`) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Item entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.kind);
        if (entity.title == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.title);
        }
        if (entity.artist == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.artist);
        }
        if (entity.note == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.note);
        }
        final String _tmp = Flags.write(entity.goals);
        if (_tmp == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, _tmp);
        }
        final String _tmp_1 = Flags.write(entity.done);
        if (_tmp_1 == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, _tmp_1);
        }
        final int _tmp_2 = entity.favorite ? 1 : 0;
        statement.bindLong(8, _tmp_2);
        final int _tmp_3 = entity.wishlist ? 1 : 0;
        statement.bindLong(9, _tmp_3);
        final int _tmp_4 = entity.listened ? 1 : 0;
        statement.bindLong(10, _tmp_4);
        final int _tmp_5 = entity.playing ? 1 : 0;
        statement.bindLong(11, _tmp_5);
      }
    };
    this.__deletionAdapterOfItem = new EntityDeletionOrUpdateAdapter<Item>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `items` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Item entity) {
        statement.bindLong(1, entity.id);
      }
    };
  }

  @Override
  public void put(final Item item) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfItem.insert(item);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final Item item) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfItem.handle(item);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public List<Item> all() {
    final String _sql = "SELECT * FROM items ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfKind = CursorUtil.getColumnIndexOrThrow(_cursor, "kind");
      final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
      final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
      final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
      final int _cursorIndexOfGoals = CursorUtil.getColumnIndexOrThrow(_cursor, "goals");
      final int _cursorIndexOfDone = CursorUtil.getColumnIndexOrThrow(_cursor, "done");
      final int _cursorIndexOfFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "favorite");
      final int _cursorIndexOfWishlist = CursorUtil.getColumnIndexOrThrow(_cursor, "wishlist");
      final int _cursorIndexOfListened = CursorUtil.getColumnIndexOrThrow(_cursor, "listened");
      final int _cursorIndexOfPlaying = CursorUtil.getColumnIndexOrThrow(_cursor, "playing");
      final List<Item> _result = new ArrayList<Item>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final Item _item;
        _item = new Item();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        _item.kind = _cursor.getInt(_cursorIndexOfKind);
        if (_cursor.isNull(_cursorIndexOfTitle)) {
          _item.title = null;
        } else {
          _item.title = _cursor.getString(_cursorIndexOfTitle);
        }
        if (_cursor.isNull(_cursorIndexOfArtist)) {
          _item.artist = null;
        } else {
          _item.artist = _cursor.getString(_cursorIndexOfArtist);
        }
        if (_cursor.isNull(_cursorIndexOfNote)) {
          _item.note = null;
        } else {
          _item.note = _cursor.getString(_cursorIndexOfNote);
        }
        final String _tmp;
        if (_cursor.isNull(_cursorIndexOfGoals)) {
          _tmp = null;
        } else {
          _tmp = _cursor.getString(_cursorIndexOfGoals);
        }
        _item.goals = Flags.read(_tmp);
        final String _tmp_1;
        if (_cursor.isNull(_cursorIndexOfDone)) {
          _tmp_1 = null;
        } else {
          _tmp_1 = _cursor.getString(_cursorIndexOfDone);
        }
        _item.done = Flags.read(_tmp_1);
        final int _tmp_2;
        _tmp_2 = _cursor.getInt(_cursorIndexOfFavorite);
        _item.favorite = _tmp_2 != 0;
        final int _tmp_3;
        _tmp_3 = _cursor.getInt(_cursorIndexOfWishlist);
        _item.wishlist = _tmp_3 != 0;
        final int _tmp_4;
        _tmp_4 = _cursor.getInt(_cursorIndexOfListened);
        _item.listened = _tmp_4 != 0;
        final int _tmp_5;
        _tmp_5 = _cursor.getInt(_cursorIndexOfPlaying);
        _item.playing = _tmp_5 != 0;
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
