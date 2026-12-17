package ua.wishlist.music.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;
import ua.wishlist.music.data.remote.MusicBrainz;
import ua.wishlist.music.model.Item;

class SearchDialog {
    private static final ExecutorService NETWORK = Executors.newSingleThreadExecutor();
    private static long lastRequest;
    private volatile int version;

    void show(Activity activity, BiConsumer<Item, Integer> onAdd) {
        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);
        Spinner kind = new Spinner(activity);
        kind.setAdapter(new ArrayAdapter<>(activity, android.R.layout.simple_spinner_dropdown_item, Item.KINDS));
        EditText input = new EditText(activity);
        input.setHint("Почніть вводити назву");
        input.setSingleLine(true);
        EditText performer = new EditText(activity);
        performer.setHint("Виконавець (необов’язково)");
        performer.setSingleLine(true);
        TextView status = new TextView(activity);
        ListView list = new ListView(activity);
        List<Item> results = new ArrayList<>();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_list_item_1);
        list.setAdapter(adapter);
        form.addView(kind);
        form.addView(input);
        form.addView(performer);
        form.addView(status);
        form.addView(list);

        Runnable request = () -> {
            int mine = version;
            int type = kind.getSelectedItemPosition();
            String text = input.getText().toString().trim();
            String by = performer.getText().toString().trim();
            if (text.length() < 2) return;
            status.setText("Шукаю…");
            NETWORK.execute(() -> {
                SystemClock.sleep(Math.max(0, lastRequest + 1100 - SystemClock.elapsedRealtime()));
                if (mine != version) return;
                lastRequest = SystemClock.elapsedRealtime();
                try {
                    List<Item> found = MusicBrainz.search(type, text, by);
                    activity.runOnUiThread(() -> {
                        if (mine != version) return;
                        status.setText(found.isEmpty() ? "Нічого не знайдено" : "Джерело: MusicBrainz");
                        results.addAll(found);
                        for (Item item : found)
                            adapter.add(item.title + (item.artist.isEmpty() ? "" : "\n" + item.artist)
                                    + (item.note.isEmpty() ? "" : "\n" + item.note));
                    });
                } catch (Exception e) {
                    android.util.Log.e("MusicSearch", "search failed", e);
                    activity.runOnUiThread(() -> {
                        if (mine == version) status.setText("Помилка пошуку: "
                                + e.getClass().getSimpleName() + ": " + e.getMessage());
                    });
                }
            });
        };
        Runnable changed = () -> {
            version++;
            results.clear();
            adapter.clear();
            status.setText("");
            input.removeCallbacks(request);
            input.postDelayed(request, 800);
        };
        TextWatcher watcher = new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { changed.run(); }
            public void afterTextChanged(Editable s) {}
        };
        input.addTextChangedListener(watcher);
        performer.addTextChangedListener(watcher);
        kind.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int position, long id) {
                performer.setVisibility(position == 2 ? View.GONE : View.VISIBLE);
                changed.run();
            }
            public void onNothingSelected(AdapterView<?> p) {}
        });
        list.setOnItemClickListener((p, v, position, id) -> {
            Item item = results.get(position);
            new AlertDialog.Builder(activity).setTitle(item.title)
                    .setItems(item.kind == 2
                                    ? new String[]{"♥ В улюблене", "Дізнатися більше"}
                                    : new String[]{"♥ В улюблене", "Дізнатися більше", "Прослухано", "Граю"},
                            (d, which) -> onAdd.accept(item, which))
                    .show();
        });

        new AlertDialog.Builder(activity).setTitle("Пошук музики").setView(form)
                .setNegativeButton("Закрити", null)
                .setOnDismissListener(d -> { version++; input.removeCallbacks(request); })
                .show();
    }
}