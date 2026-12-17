package ua.wishlist.music.data.local;

import androidx.room.*;
import ua.wishlist.music.model.Item;

@Database(entities = {Item.class}, version = 3, exportSchema = false)
@TypeConverters(Flags.class)
public abstract class AppDatabase extends RoomDatabase {
    public abstract ItemDao items();
}