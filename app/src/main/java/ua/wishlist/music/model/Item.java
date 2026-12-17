package ua.wishlist.music.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "items")
public class Item {
    public static final String[] KINDS = {"Трек", "Альбом", "Виконавець"};

    @PrimaryKey
    public long id = System.currentTimeMillis();
    public int kind;
    public String title = "", artist = "", note = "";
    public boolean[] goals = new boolean[3];
    public boolean[] done = new boolean[3];
    public boolean favorite;
    public boolean wishlist;
    public boolean listened;
    public boolean playing;
}
