package ua.wishlist.music;

import androidx.room.*;
import java.util.List;

@Dao
interface ItemDao {
    @Query("SELECT * FROM items ORDER BY id DESC")
    List<Item> all();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void put(Item item);

    @Delete
    void delete(Item item);
}
