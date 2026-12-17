package ua.wishlist.music.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.room.Room;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;
import java.util.ArrayList;
import java.util.List;
import ua.wishlist.music.data.local.AppDatabase;
import ua.wishlist.music.data.local.ItemDao;
import ua.wishlist.music.model.Item;

public class MainActivity extends Activity {
    private static final String[] SCREENS = {"Треки", "Альбоми", "Виконавці"};
    private static final String[] TABS = {"Усе", "Улюблене", "Дізнатися більше", "Прослухано", "Граю"};
    private static final int ACCENT = Color.rgb(255, 165, 60);

    private static final Migration ADD_LISTS = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE items ADD COLUMN favorite INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE items ADD COLUMN wishlist INTEGER NOT NULL DEFAULT 1");
        }
    };
    private static final Migration ADD_STATUS = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE items ADD COLUMN listened INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE items ADD COLUMN playing INTEGER NOT NULL DEFAULT 0");
            db.execSQL("UPDATE items SET listened = 1 WHERE kind != 2 AND substr(done, 1, 1) = '1'");
        }
    };

    private final List<Item> items = new ArrayList<>();
    private final List<Item> shown = new ArrayList<>();
    private final List<TextView> tabViews = new ArrayList<>();
    private ArrayAdapter<Item> adapter;
    private EditText search;
    private ItemDao dao;
    private int screen = -1;
    private int tab;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        dao = Room.databaseBuilder(getApplicationContext(), AppDatabase.class, "wishlist.db")
                .addMigrations(ADD_LISTS, ADD_STATUS).allowMainThreadQueries().build().items();
        items.addAll(dao.all());
        showHome();
    }

    private void showHome() {
        screen = -1;
        LinearLayout root = column();
        root.addView(header("Моя музика"));
        EditText online = new EditText(this);
        online.setHint("🔍 Пошук музики в інтернеті");
        online.setFocusable(false);
        online.setOnClickListener(v -> new SearchDialog().show(this, this::addFound));
        root.addView(online);
        for (int i = 0; i < SCREENS.length; i++) {
            int index = i;
            Button button = new Button(this);
            button.setText(SCREENS[i]);
            button.setTextSize(20);
            button.setOnClickListener(v -> showScreen(index));
            root.addView(button, new LinearLayout.LayoutParams(-1, dp(88)));
        }
        setContentView(root);
    }

    private void showScreen(int index) {
        screen = index;
        tab = 0;
        LinearLayout root = column();
        TextView title = header("← " + SCREENS[index]);
        title.setOnClickListener(v -> showHome());
        root.addView(title);
        search = new EditText(this);
        search.setHint("Пошук серед доданого");
        search.setSingleLine(true);
        root.addView(search);

        LinearLayout row = new LinearLayout(this);
        tabViews.clear();
        for (int i = 0; i < (index == 2 ? 3 : TABS.length); i++) {
            int number = i;
            TextView view = new TextView(this);
            view.setPadding(dp(10), dp(12), dp(10), dp(12));
            view.setOnClickListener(v -> { tab = number; refresh(); });
            tabViews.add(view);
            row.addView(view);
        }
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.addView(row);
        root.addView(scroll);

        TextView empty = new TextView(this);
        empty.setText("Тут порожньо. Додайте музику через пошук на головному екрані.");
        root.addView(empty);
        ListView list = new ListView(this);
        adapter = new ArrayAdapter<Item>(this, 0, shown) {
            @Override
            public View getView(int position, View old, ViewGroup parent) {
                return card(shown.get(position));
            }
        };
        list.setAdapter(adapter);
        list.setEmptyView(empty);
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);

        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { refresh(); }
            public void afterTextChanged(Editable s) {}
        });
        refresh();
    }

    @Override
    public void onBackPressed() {
        if (screen >= 0) showHome();
        else super.onBackPressed();
    }

    private static boolean inTab(Item item, int tab) {
        if (tab == 1) return item.favorite;
        if (tab == 2) return item.goals[2];
        if (tab == 3) return item.listened;
        if (tab == 4) return item.playing;
        return true;
    }

    private void refresh() {
        if (screen < 0) return;
        String query = search.getText().toString().trim().toLowerCase();
        for (int i = 0; i < tabViews.size(); i++) {
            int count = 0;
            for (Item item : items) if (item.kind == screen && inTab(item, i)) count++;
            tabViews.get(i).setText(TABS[i] + " " + count);
            tabViews.get(i).setTextColor(i == tab ? ACCENT : Color.LTGRAY);
        }
        shown.clear();
        for (Item item : items)
            if (item.kind == screen && inTab(item, tab)
                    && (item.title + " " + item.artist).toLowerCase().contains(query))
                shown.add(item);
        adapter.notifyDataSetChanged();
    }

    private View card(Item item) {
        LinearLayout card = column();
        LinearLayout top = new LinearLayout(this);
        TextView text = new TextView(this);
        String info = item.title;
        if (!item.artist.isEmpty()) info += "\n" + item.artist;
        if (!item.note.isEmpty()) info += "\n" + item.note;
        text.setText(info);
        text.setTextSize(17);
        top.addView(text, new LinearLayout.LayoutParams(0, -2, 1));
        Button more = new Button(this);
        more.setText("⋯");
        more.setOnClickListener(v -> actions(item));
        top.addView(more, new LinearLayout.LayoutParams(dp(56), -2));
        card.addView(top);

        LinearLayout first = new LinearLayout(this);
        toggle(first, "Улюблене", item.favorite, () -> item.favorite = !item.favorite, item);
        toggle(first, "Дізнатися більше", item.goals[2], () -> item.goals[2] = !item.goals[2], item);
        card.addView(first);
        if (item.kind != 2) {
            LinearLayout second = new LinearLayout(this);
            toggle(second, "Прослухано", item.listened, () -> item.listened = !item.listened, item);
            toggle(second, "Граю", item.playing, () -> item.playing = !item.playing, item);
            card.addView(second);
        }
        return card;
    }

    private void toggle(LinearLayout row, String label, boolean on, Runnable change, Item item) {
        Button button = new Button(this);
        button.setText((on ? "✓ " : "") + label);
        button.setTextColor(on ? ACCENT : Color.LTGRAY);
        button.setTextSize(12);
        button.setOnClickListener(v -> { change.run(); dao.put(item); refresh(); });
        row.addView(button, new LinearLayout.LayoutParams(0, -2, 1));
    }

    private void addFound(Item found, int action) {
        Item target = null;
        for (Item item : items)
            if (item.kind == found.kind && item.title.equals(found.title) && item.artist.equals(found.artist))
                target = item;
        if (target == null) {
            target = found;
            target.id = System.currentTimeMillis();
            items.add(0, target);
        }
        if (action == 0) target.favorite = true;
        else if (action == 1) target.goals[2] = true;
        else if (action == 2) target.listened = true;
        else target.playing = true;
        dao.put(target);
        refresh();
        Toast.makeText(this, "Додано", Toast.LENGTH_SHORT).show();
    }

    private void actions(Item item) {
        String[] options = {"Слухати на YouTube", "Шукати акорди й табулатури",
                "Шукати історію створення", "Видалити"};
        new AlertDialog.Builder(this).setTitle(item.title).setItems(options, (d, which) -> {
            if (which == 0) open("https://www.youtube.com/results?search_query=", item, "");
            else if (which == 1) open("https://www.google.com/search?q=", item, "акорди табулатури");
            else if (which == 2) open("https://www.google.com/search?q=", item, "історія створення");
            else new AlertDialog.Builder(this).setMessage("Видалити «" + item.title + "»?")
                        .setPositiveButton("Видалити", (x, w) -> { items.remove(item); dao.delete(item); refresh(); })
                        .setNegativeButton("Скасувати", null).show();
        }).show();
    }

    private void open(String base, Item item, String extra) {
        String query = Uri.encode((item.artist + " " + item.title + " " + extra).trim());
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(base + query)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Не знайдено браузера", Toast.LENGTH_SHORT).show();
        }
    }

    private TextView header(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(24);
        view.setPadding(0, 0, 0, dp(12));
        return view;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(12), dp(12), dp(12), dp(12));
        return layout;
    }
}