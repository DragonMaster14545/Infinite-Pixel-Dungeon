package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Modifiers;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;

public class WndModifiers extends Window {

    private static final int WIDTH = 120;
    private static final int TTL_HEIGHT = 16;
    private static final int ROW_HEIGHT = 24;
    private static final int HEADER_HEIGHT = 12;
    private static final int FOOTER = 38;

    private static final HashSet<String> collapsed = new HashSet<>();

    private final boolean editable;
    private final String filter;
    private final ArrayList<Row> rows = new ArrayList<>();
    private final ArrayList<Header> headers = new ArrayList<>();
    private RenderedTextBlock total;

    public WndModifiers(boolean editable) {
        this(editable, "");
    }

    public WndModifiers(boolean editable, String filter) {
        super();
        this.editable = editable;
        this.filter = filter == null ? "" : filter;
        if (editable) Modifiers.loadFromSettings();

        int visible = 0;
        for (String cat : Modifiers.CATEGORIES) {
            boolean any = false;
            for (Modifiers.Mod mod : Modifiers.ALL) if (matches(mod, cat)) any = true;
            if (any) {
                visible += HEADER_HEIGHT;
                if (!collapsed.contains(cat)) for (Modifiers.Mod mod : Modifiers.ALL) if (matches(mod, cat)) visible += ROW_HEIGHT;
            }
        }
        int height = (int) Math.min(visible + TTL_HEIGHT + FOOTER + 4, PixelScene.uiCamera.height * 0.9f);
        height = Math.max(height, TTL_HEIGHT + FOOTER + 40);
        resize(WIDTH, height);

        RenderedTextBlock title = PixelScene.renderTextBlock(Messages.get(this, editable ? "title" : "title_locked"), 12);
        title.hardlight(TITLE_COLOR);
        title.setPos((WIDTH - title.width()) / 2, (TTL_HEIGHT - title.height()) / 2);
        PixelScene.align(title);
        add(title);

        ScrollPane pane = new ScrollPane(new Component()) {
            @Override
            public void onClick(float x, float y) {
                for (Header header : headers) {
                    if (header.tap(x, y)) return;
                }
                for (Row row : rows) {
                    if (row.tap(x, y)) return;
                }
            }
        };
        add(pane);
        pane.setRect(0, TTL_HEIGHT, WIDTH, height - TTL_HEIGHT - FOOTER);
        Component content = pane.content();

        float pos = 0;
        for (String cat : Modifiers.CATEGORIES) {
            boolean any = false;
            for (Modifiers.Mod mod : Modifiers.ALL) if (matches(mod, cat)) any = true;
            if (!any) continue;
            Header header = new Header(cat);
            content.add(header.text);
            header.layoutAt(pos);
            headers.add(header);
            pos += HEADER_HEIGHT;
            if (collapsed.contains(cat)) continue;
            for (Modifiers.Mod mod : Modifiers.ALL) {
                if (!matches(mod, cat)) continue;
                Row row = new Row(mod);
                content.add(row.name);
                content.add(row.minus);
                content.add(row.value);
                content.add(row.plus);
                row.layoutAt(pos);
                rows.add(row);
                pos += ROW_HEIGHT;
            }
        }
        content.setSize(WIDTH, pos);

        total = PixelScene.renderTextBlock("", 9);
        add(total);

        if (editable) {
            String[] labels = {"presets", "filter", "roll", "reset"};
            float bw = (WIDTH - 3) / 4f;
            for (int i = 0; i < labels.length; i++) {
                final String key = labels[i];
                RedButton button = new RedButton(Messages.get(this, key), 6) {
                    @Override
                    public void onClick() {
                        footer(key);
                    }
                };
                button.setRect(i * (bw + 1), height - 16, bw, 14);
                add(button);
            }
        } else {
            RenderedTextBlock locked = PixelScene.renderTextBlock(Messages.get(this, "locked"), 6);
            locked.setPos(2, height - 14);
            add(locked);
        }
        refreshAll();
    }

    private boolean matches(Modifiers.Mod mod, String cat) {
        if (!mod.category.equals(cat)) return false;
        return filter.isEmpty() || mod.name().toLowerCase().contains(filter.toLowerCase());
    }

    private void footer(String key) {
        switch (key) {
            case "presets":
                openPresets();
                break;
            case "filter":
                ShatteredPixelDungeon.scene().addToFront(new WndTextInput(Messages.get(this, "filter"), "", filter, 20, false, Messages.get(this, "set"), Messages.get(this, "clear")) {
                    @Override
                    public void onSelect(boolean positive, String text) {
                        rebuild(positive ? text.trim() : "");
                    }
                });
                break;
            case "roll":
                Modifiers.roll();
                rebuild(filter);
                break;
            case "reset":
                Modifiers.reset();
                rebuild(filter);
                break;
        }
    }

    private void rebuild(String newFilter) {
        if (isDestroyed()) return;
        if (editable) Modifiers.saveToSettings();
        hide();
        ShatteredPixelDungeon.scene().addToFront(new WndModifiers(editable, newFilter));
    }

    private void openPresets() {
        final LinkedHashMap<String, String> map = Modifiers.presets();
        final ArrayList<String> names = new ArrayList<>(map.keySet());
        String[] options = new String[names.size() + 1];
        for (int i = 0; i < names.size(); i++) {
            options[i] = names.get(i) + " " + Modifiers.format(Modifiers.multiplierOf(map.get(names.get(i))));
        }
        options[names.size()] = Messages.get(this, "save_current");
        ShatteredPixelDungeon.scene().addToFront(new WndOptions(Messages.get(this, "presets"), Messages.get(this, "presets_desc"), options) {
            @Override
            protected void onSelect(int index) {
                if (index == names.size()) {
                    ShatteredPixelDungeon.scene().addToFront(new WndTextInput(Messages.get(WndModifiers.class, "save_current"), "", "", 20, false, Messages.get(WndModifiers.class, "set"), Messages.get(WndModifiers.class, "cancel")) {
                        @Override
                        public void onSelect(boolean positive, String text) {
                            if (positive) {
                                Modifiers.savePreset(text);
                            }
                        }
                    });
                    return;
                }
                final String name = names.get(index);
                final String data = map.get(name);
                String[] actions = Modifiers.isBuiltin(name)
                        ? new String[]{Messages.get(WndModifiers.class, "load")}
                        : new String[]{Messages.get(WndModifiers.class, "load"), Messages.get(WndModifiers.class, "delete")};
                ShatteredPixelDungeon.scene().addToFront(new WndOptions(name, "", actions) {
                    @Override
                    protected void onSelect(int action) {
                        if (action == 0) {
                            Modifiers.decode(data);
                            rebuild(filter);
                        } else {
                            Modifiers.deletePreset(name);
                        }
                    }
                });
            }
        });
    }

    private void refreshAll() {
        if (isDestroyed()) return;
        for (Row row : rows) row.refresh();
        total.text(Messages.get(this, "total", Modifiers.multiplierText()));
        total.setPos(2, height - FOOTER + 4);
    }

    @Override
    public void onBackPressed() {
        if (editable) Modifiers.saveToSettings();
        super.onBackPressed();
    }

    private class Header {
        final String cat;
        final RenderedTextBlock text;
        float top;

        Header(String cat) {
            this.cat = cat;
            text = PixelScene.renderTextBlock("", 7);
        }

        void layoutAt(float y) {
            top = y;
            text.text((collapsed.contains(cat) ? "+ " : "- ") + Messages.get(Modifiers.class, "cat_" + cat));
            text.hardlight(TITLE_COLOR);
            text.setPos(2, y + 2);
        }

        boolean tap(float x, float y) {
            if (y < top || y > top + HEADER_HEIGHT) return false;
            if (collapsed.contains(cat)) collapsed.remove(cat);
            else collapsed.add(cat);
            rebuild(filter);
            return true;
        }
    }

    private static class Tap extends RedButton {
        Tap(String label) {
            super(label, 7);
        }

        @Override
        protected void layout() {
            super.layout();
            hotArea.width = hotArea.height = 0;
        }

        boolean tap(float x, float y) {
            if (!inside(x, y)) return false;
            Sample.INSTANCE.play(Assets.Sounds.CLICK);
            onClick();
            return true;
        }
    }

    private class Row {
        final Modifiers.Mod mod;
        final RenderedTextBlock name;
        final Tap minus;
        final Tap value;
        final Tap plus;

        Row(Modifiers.Mod mod) {
            this.mod = mod;
            name = PixelScene.renderTextBlock("", 6);
            name.maxWidth(54);
            minus = new Tap("-") {
                @Override
                public void onClick() {
                    if (editable) change(Modifiers.raw(mod) - mod.step);
                }
            };
            plus = new Tap("+") {
                @Override
                public void onClick() {
                    if (editable) change(Modifiers.raw(mod) + mod.step);
                }
            };
            value = new Tap("") {
                @Override
                public void onClick() {
                    if (editable) askValue();
                }
            };
        }

        void layoutAt(float y) {
            name.setPos(2, y + 2);
            minus.setRect(58, y + 3, 12, 18);
            value.setRect(71, y + 3, 34, 18);
            plus.setRect(106, y + 3, 12, 18);
        }

        boolean tap(float x, float y) {
            if (minus.tap(x, y) || plus.tap(x, y) || value.tap(x, y)) return true;
            if (x < 57 && y >= name.top() - 2 && y <= name.top() + ROW_HEIGHT - 2) {
                ShatteredPixelDungeon.scene().add(new WndTitledMessage(Icons.get(Icons.CHALLENGE_ON), Messages.titleCase(mod.name()), mod.desc()));
                return true;
            }
            return false;
        }

        void change(float v) {
            Modifiers.set(mod, v);
            refreshAll();
        }

        void askValue() {
            ShatteredPixelDungeon.scene().addToFront(new WndTextInput(mod.name(), Modifiers.format(mod.min) + " - " + Modifiers.format(mod.max), Modifiers.format(Modifiers.raw(mod)), 8, false, Messages.get(WndModifiers.class, "set"), Messages.get(WndModifiers.class, "cancel")) {
                @Override
                public void onSelect(boolean positive, String text) {
                    if (!positive) return;
                    try {
                        change(Float.parseFloat(text.trim()));
                    } catch (NumberFormatException ignored) {
                    }
                }
            });
        }

        void refresh() {
            if (Modifiers.disabled(mod)) {
                name.text(mod.name() + "\n" + Modifiers.blockedText(mod));
                name.hardlight(0x888888);
                value.text(Modifiers.format(Modifiers.raw(mod)));
                return;
            }
            float c = Modifiers.contribution(mod);
            String sign = c > 0 ? "+" : "";
            name.text(mod.name() + "\n" + sign + Modifiers.format(c));
            name.resetColor();
            value.text(Modifiers.format(Modifiers.raw(mod)));
        }
    }
}
