package ua.wishlist.music;

import androidx.room.*;

@Database(entities = {Item.class}, version = 3, exportSchema = false)
@TypeConverters(Flags.class)
abstract class AppDatabase extends RoomDatabase {
    abstract ItemDao items();
}
