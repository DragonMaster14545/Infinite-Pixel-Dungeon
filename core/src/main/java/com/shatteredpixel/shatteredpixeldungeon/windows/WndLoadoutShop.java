package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Loadout;
import com.shatteredpixel.shatteredpixeldungeon.items.RubyBank;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemGrid;
import com.shatteredpixel.shatteredpixeldungeon.ui.ListRefresh;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

public class WndLoadoutShop extends Window {

    private static final int WIDTH = 140;
    private static final int GAP = 2;
    private static final int BTN_H = 16;

    private final RenderedTextBlock status;
    private ItemGrid.Grid grid = null;
    private final ScrollPane pane;
    private final Component content;
    private final float listH;

    public WndLoadoutShop() {
        super();
        Loadout.tempLabels();

        float y = 0;
        RenderedTextBlock title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
        title.hardlight(TITLE_COLOR);
        title.maxWidth(WIDTH);
        title.setPos(0, y);
        add(title);
        y += title.height() + GAP;

        RenderedTextBlock info = PixelScene.renderTextBlock(Messages.get(this, "info"), 6);
        info.maxWidth(WIDTH);
        info.setPos(0, y);
        add(info);
        y += info.height() + GAP;

        status = PixelScene.renderTextBlock("", 7);
        status.maxWidth(WIDTH);
        status.hardlight(0xFF4466);
        status.setPos(0, y);
        add(status);
        y += 18 + GAP;

        float full = ItemGrid.rowsHeight(WIDTH, Loadout.STOCK_SIZE);
        float maxList = PixelScene.uiCamera.height - 60 - y - 2 * BTN_H - GAP - chrome.marginVer();
        listH = Math.max(ItemGrid.TILE * 2, Math.min(full, maxList));
        resize(WIDTH, (int) Math.ceil(y + listH + GAP + 2 * BTN_H + GAP));

        pane = new ScrollPane(new Component()) {
            @Override
            public void onClick(float x, float y) {
                if (grid != null) grid.click(x, y);
            }
        };
        add(pane);
        pane.setRect(0, y, WIDTH, listH);
        content = pane.content();
        y += listH + GAP;

        float half = (WIDTH - GAP) / 2f;
        RedButton reroll = new RedButton(Messages.get(this, "reroll", Loadout.REROLL_COST)) {
            @Override
            public void onClick() {
                if (isDestroyed()) return;
                if (RubyBank.spend(java.math.BigInteger.valueOf(Loadout.REROLL_COST))) {
                    Loadout.reroll();
                    Sample.INSTANCE.play(Assets.Sounds.EVOKE);
                    refresh();
                } else {
                    Game.scene().addToFront(new WndMessage(Messages.get(WndLoadoutShop.class, "no_ruby")));
                }
            }
        };
        reroll.setRect(0, y, half, BTN_H);
        add(reroll);

        RedButton mine = new RedButton(Messages.get(this, "my_loadout")) {
            @Override
            public void onClick() {
                Game.scene().addToFront(new WndLoadoutPack(new Runnable() {
                    @Override
                    public void run() {
                        refresh();
                    }
                }));
            }
        };
        mine.setRect(half + GAP, y, half, BTN_H);
        add(mine);
        y += BTN_H + GAP;

        RedButton close = new RedButton(Messages.get(this, "close")) {
            @Override
            public void onClick() {
                WndLoadoutShop.this.hide();
            }
        };
        close.setRect(0, y, WIDTH, BTN_H);
        add(close);

        refresh();
    }

    @Override
    public void hide() {
        super.hide();
        Loadout.clearTempLabels();
    }

    private float checkTimer = 0f;

    @Override
    public void update() {
        super.update();
        if (isDestroyed()) return;
        checkTimer += Game.elapsed;
        if (checkTimer >= 1f) {
            checkTimer = 0f;
            if (Loadout.expired()) {
                refresh();
            } else {
                updateStatus();
            }
        }
    }

    private void updateStatus() {
        if (isDestroyed()) return;
        long ms = Loadout.msLeft();
        long hours = ms / 3600000L;
        long minutes = (ms % 3600000L) / 60000L;
        status.text(Messages.get(this, "status", Big.fmt(RubyBank.get()), Loadout.pack().size(), Loadout.includedCount(), Loadout.MAX_ITEMS)
                + "\n" + Messages.get(this, "restock_in", hours, minutes));
    }

    private void refresh() {
        ListRefresh.defer(this, new Runnable() {
            @Override
            public void run() {
                build();
            }
        });
    }

    private void tap(final Loadout.Entry entry) {
        final Item item = entry.item;
        if (entry.sold) {
            showInfo(item);
            return;
        }
        Game.scene().addToFront(new WndOptions(new ItemSprite(item), Messages.titleCase(safeTitle(item)),
                Messages.get(this, "pick_body"),
                Messages.get(this, "buy", Big.fmt(entry.price)),
                Messages.get(this, "buy_saved", Big.fmt(entry.price)),
                Messages.get(this, "info_btn")) {
            @Override
            protected void onSelect(int index) {
                if (index == 0 || index == 1) {
                    String err;
                    try {
                        err = Loadout.buy(entry, index == 0);
                    } catch (Throwable t) {
                        err = "failed";
                    }
                    if (err != null) {
                        Game.scene().addToFront(new WndMessage(Messages.get(WndLoadoutShop.class, err)));
                    } else {
                        Sample.INSTANCE.play(Assets.Sounds.GOLD);
                    }
                    WndLoadoutShop.this.refresh();
                } else {
                    showInfo(item);
                }
            }
        });
    }

    private static String safeTitle(Item item) {
        try {
            return item.title();
        } catch (Throwable t) {
            try {
                return item.name();
            } catch (Throwable t2) {
                return item.getClass().getSimpleName();
            }
        }
    }

    private static void showInfo(Item item) {
        try {
            Game.scene().addToFront(new WndInfoItem(item));
        } catch (Throwable t) {
            String text;
            try {
                text = item.desc();
            } catch (Throwable t2) {
                text = safeTitle(item);
            }
            Game.scene().addToFront(new WndMessage(text));
        }
    }

    private void build() {
        if (isDestroyed()) return;
        updateStatus();
        float scrollY = content.camera != null ? content.camera.scroll.y : 0;
        ListRefresh.clear(content);
        final ArrayList<Loadout.Entry> list = Loadout.stock();
        ArrayList<Item> items = new ArrayList<>();
        for (Loadout.Entry e : list) items.add(e.item);
        grid = ItemGrid.fill(content, WIDTH, items, new ItemGrid.Listener() {
            @Override
            public void onTap(int index, Item item) {
                if (index >= 0 && index < list.size()) tap(list.get(index));
            }

            @Override
            public int state(int index, Item item) {
                return list.get(index).sold ? ItemGrid.DIMMED : ItemGrid.NORMAL;
            }
        });
        content.setSize(WIDTH, grid.height);
        pane.setSize(WIDTH, listH);
        pane.scrollTo(0, scrollY);
    }
}
