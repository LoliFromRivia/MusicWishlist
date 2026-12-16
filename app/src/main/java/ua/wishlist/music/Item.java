package ua.wishlist.music;

import androidx.room.Entity;
import androidx.room.PrimaryKey;


@Entity(tableName = "items")
class Item {
    static final String[] KINDS = {"Трек", "Альбом", "Виконавець"};
    static final String[] KIND_KEYS = {"TRACK", "ALBUM", "ARTIST"};
    static final String[] GOALS = {"Послухати", "Зіграти", "Хочу дізнатися"};
    static final String[] GOAL_KEYS = {"LISTEN", "PLAY", "LEARN"};

    @PrimaryKey
    long id = System.currentTimeMillis();
    int kind;
    String title = "", artist = "", note = "";
    boolean[] goals = new boolean[3];
    boolean[] done = new boolean[3];
    boolean favorite;
    boolean wishlist;
    boolean listened;
    boolean playing;

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder(title).append('\n').append(KINDS[kind]);
        if (!artist.isEmpty()) text.append(", ").append(artist);
        if (!note.isEmpty()) text.append('\n').append(note);
        for (int i = 0; i < 3; i++)
            if (goals[i]) text.append('\n').append("• ").append(GOALS[i]);
        return text.toString();
    }
}
