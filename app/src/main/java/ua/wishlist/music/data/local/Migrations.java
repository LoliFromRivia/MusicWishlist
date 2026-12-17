package ua.wishlist.music.data.local;

import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

public class Migrations {
    public static final Migration ADD_LISTS = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE items ADD COLUMN favorite INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE items ADD COLUMN wishlist INTEGER NOT NULL DEFAULT 1");
        }
    };

    public static final Migration ADD_STATUS = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE items ADD COLUMN listened INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE items ADD COLUMN playing INTEGER NOT NULL DEFAULT 0");
            db.execSQL("UPDATE items SET listened = 1 WHERE kind != 2 AND substr(done, 1, 1) = '1'");
        }
    };
}