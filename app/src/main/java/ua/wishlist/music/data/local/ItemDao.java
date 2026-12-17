package ua.wishlist.music.data.local;

import androidx.room.*;
import java.util.List;
import ua.wishlist.music.model.Item;

@Dao
public interface ItemDao {
    @Query("SELECT * FROM items ORDER BY id DESC")
    List<Item> all();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void put(Item item);

    @Delete
    void delete(Item item);
}