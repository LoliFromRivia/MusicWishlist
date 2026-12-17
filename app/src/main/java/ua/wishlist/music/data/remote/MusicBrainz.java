package ua.wishlist.music.data.remote;

import android.net.Uri;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import ua.wishlist.music.BuildConfig;
import ua.wishlist.music.model.Item;

public class MusicBrainz {
    private static final String[] TYPES = {"recording", "release-group", "artist"};
    private static final String[] FIELDS = {"recording", "releasegroup", "artist"};

    private static String all(String field, String text) {
        String[] words = text.trim().toLowerCase(Locale.ROOT).split("\\s+");
        for (int i = 0; i < words.length; i++)
            words[i] = words[i].replaceAll("([+\\-&|!(){}\\[\\]^\"~*?:\\\\/])", "\\\\$1");
        return field + ":(" + String.join(" AND ", words) + ")";
    }

    public static List<Item> search(int kind, String text, String performer) throws Exception {
        String query = all(FIELDS[kind], text);
        if (kind != 2 && !performer.isEmpty()) query += " AND " + all("artist", performer);
        URL url = new URL("https://musicbrainz.org/ws/2/" + TYPES[kind]
                + "?fmt=json&limit=15&query=" + Uri.encode(query));
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestProperty("User-Agent",
                "MusicWishlist/1.2 ( " + BuildConfig.CONTACT_EMAIL + " )");
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);
        try {
            if (connection.getResponseCode() != 200)
                throw new IOException("HTTP " + connection.getResponseCode());
            String body;
            try (InputStream in = connection.getInputStream();
                 Scanner scanner = new Scanner(in, StandardCharsets.UTF_8.name())) {
                body = scanner.useDelimiter("\\A").next();
            }
            JSONArray found = new JSONObject(body).getJSONArray(TYPES[kind] + "s");
            List<Item> result = new ArrayList<>();
            for (int i = 0; i < found.length(); i++) {
                JSONObject o = found.getJSONObject(i);
                Item item = new Item();
                item.kind = kind;
                item.title = o.getString(kind == 2 ? "name" : "title");
                JSONArray credits = o.optJSONArray("artist-credit");
                if (credits != null) {
                    StringBuilder artist = new StringBuilder();
                    for (int j = 0; j < credits.length(); j++) {
                        JSONObject credit = credits.getJSONObject(j);
                        artist.append(credit.getString("name")).append(credit.optString("joinphrase"));
                    }
                    item.artist = artist.toString();
                }
                item.note = o.optString("disambiguation");
                result.add(item);
            }
            return result;
        } finally {
            connection.disconnect();
        }
    }
}