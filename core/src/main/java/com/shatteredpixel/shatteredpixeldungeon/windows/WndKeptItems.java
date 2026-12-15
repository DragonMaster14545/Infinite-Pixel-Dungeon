package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KeptItems;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemGrid;
import com.shatteredpixel.shatteredpixeldungeon.ui.ListRefresh;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Game;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

public class WndKeptItems extends Window {

    private static final int WIDTH = 140;
    private static final int GAP = 2;
    private static final int BTN_H = 16;

    private final Component content;
    private ItemGrid.Grid grid = null;
    private final ScrollPane pane;
    private final float listH;

    public WndKeptItems() {
        super();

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
        y += info.height() + GAP + 4;

        float full = ItemGrid.rowsHeight(WIDTH, KeptItems.MAX_STORED);
        float maxList = PixelScene.uiCamera.height - 60 - y - BTN_H - chrome.marginVer();
        listH = Math.max(ItemGrid.TILE * 2, Math.min(full, maxList));
        resize(WIDTH, (int) Math.ceil(y + listH + GAP + BTN_H));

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
        RedButton all = new RedButton(Messages.get(this, "all")) {
            @Override
            public void onClick() {
                if (isDestroyed()) return;
                while (!KeptItems.stored().isEmpty()) claim(0);
                hide();
            }
        };
        all.setRect(0, y, half, BTN_H);
        add(all);

        RedButton later = new RedButton(Messages.get(this, "later")) {
            @Override
            public void onClick() {
                hide();
            }
        };
        later.setRect(half + GAP, y, half, BTN_H);
        add(later);

        refresh();
    }

    private void claim(int index) {
        if (isDestroyed()) return;
        Item item = KeptItems.take(index);
        if (item == null) return;
        item.keptBound = true;
        if (!item.collect(Dungeon.hero.belongings.backpack)) {
            Dungeon.level.drop(item, Dungeon.hero.pos).sprite.drop();
        }
    }

    private void refresh() {
        ListRefresh.defer(this, new Runnable() {
            @Override
            public void run() {
                build();
            }
        });
    }

    private void tap(final int index, final Item item) {
        Game.scene().addToFront(new WndOptions(new ItemSprite(item), Messages.titleCase(item.title()),
                Messages.get(this, "pick_body"),
                Messages.get(this, "claim"),
                Messages.get(this, "info_btn")) {
            @Override
            protected void onSelect(int choice) {
                if (choice == 0) {
                    if (WndKeptItems.this.isDestroyed()) return;
                    claim(index);
                    if (KeptItems.stored().isEmpty()) WndKeptItems.this.hide(); else WndKeptItems.this.refresh();
                } else {
                    Game.scene().addToFront(new WndInfoItem(item));
                }
            }
        });
    }

    private void build() {
        if (isDestroyed()) return;
        ArrayList<Item> list = KeptItems.stored();
        float scrollY = content.camera != null ? content.camera.scroll.y : 0;
        ListRefresh.clear(content);
        grid = ItemGrid.fill(content, WIDTH, list, new ItemGrid.Listener() {
            @Override
            public void onTap(int index, Item item) {
                tap(index, item);
            }

            @Override
            public int state(int index, Item item) {
                return ItemGrid.NORMAL;
            }
        });
        content.setSize(WIDTH, grid.height);
        pane.setSize(WIDTH, listH);
        pane.scrollTo(0, scrollY);
    }
}
