package ua.wishlist.music.data.local;

import androidx.room.TypeConverter;

public class Flags {
    @TypeConverter
    public static String write(boolean[] flags) {
        StringBuilder text = new StringBuilder();
        for (boolean flag : flags) text.append(flag ? '1' : '0');
        return text.toString();
    }

    @TypeConverter
    public static boolean[] read(String text) {
        boolean[] flags = new boolean[text.length()];
        for (int i = 0; i < flags.length; i++) flags[i] = text.charAt(i) == '1';
        return flags;
    }
}