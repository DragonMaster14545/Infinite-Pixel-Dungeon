package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Loadout;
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

import java.math.BigInteger;
import java.util.ArrayList;

public class WndLoadoutPack extends Window {

    private static final int WIDTH = 140;
    private static final int GAP = 2;
    private static final int BTN_H = 16;

    private final Runnable changed;
    private final RenderedTextBlock status;
    private final RenderedTextBlock empty;
    private ItemGrid.Grid grid = null;
    private final ScrollPane pane;
    private final Component content;
    private final float listH;

    public WndLoadoutPack(Runnable changed) {
        super();
        this.changed = changed;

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

        float full = ItemGrid.rowsHeight(WIDTH, 60);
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

        empty = PixelScene.renderTextBlock(Messages.get(this, "empty"), 6);
        empty.maxWidth(WIDTH);
        empty.setPos(0, y + 2);
        add(empty);
        y += listH + GAP;

        float half = (WIDTH - GAP) / 2f;
        RedButton incAll = new RedButton(Messages.get(this, "include_all")) {
            @Override
            public void onClick() {
                Loadout.setAllIncluded(true);
                notifyChanged();
                refresh();
            }
        };
        incAll.setRect(0, y, half, BTN_H);
        add(incAll);

        RedButton outAll = new RedButton(Messages.get(this, "leave_out_all")) {
            @Override
            public void onClick() {
                Loadout.setAllIncluded(false);
                notifyChanged();
                refresh();
            }
        };
        outAll.setRect(half + GAP, y, half, BTN_H);
        add(outAll);
        y += BTN_H + GAP;

        RedButton all = new RedButton(Messages.get(this, "refund_all")) {
            @Override
            public void onClick() {
                if (isDestroyed() || Loadout.pack().isEmpty()) return;
                BigInteger back = Loadout.refundAll();
                if (back == null) {
                    Game.scene().addToFront(new WndMessage(Messages.get(WndLoadoutPack.class, "failed")));
                    return;
                }
                Sample.INSTANCE.play(Assets.Sounds.GOLD);
                notifyChanged();
                refresh();
            }
        };
        all.setRect(0, y, half, BTN_H);
        add(all);

        RedButton back = new RedButton(Messages.get(this, "back")) {
            @Override
            public void onClick() {
                WndLoadoutPack.this.hide();
            }
        };
        back.setRect(half + GAP, y, half, BTN_H);
        add(back);

        refresh();
    }

    private void notifyChanged() {
        if (changed != null) changed.run();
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
        final BigInteger back = Loadout.paidList().get(index);
        final boolean on = Loadout.isIncluded(index);
        final boolean stack = item.stackable && item.quantity().compareTo(BigInteger.ONE) > 0;
        BigInteger t = Loadout.takeOf(index);
        String body = Messages.get(this, on ? "pick_body_on" : "pick_body_off");
        if (stack && on) {
            body += " " + Messages.get(this, "take_now", Big.fmt(t.signum() > 0 ? t : item.quantity()), Big.fmt(item.quantity()));
        }
        final ArrayList<String> opts = new ArrayList<>();
        opts.add(Messages.get(this, on ? "leave_out" : "include"));
        if (stack) opts.add(Messages.get(this, "set_amount"));
        opts.add(Messages.get(this, "refund", Big.fmt(back)));
        opts.add(Messages.get(this, "info_btn"));
        Game.scene().addToFront(new WndOptions(new ItemSprite(item), Messages.titleCase(item.title()), body,
                opts.toArray(new String[0])) {
            @Override
            protected void onSelect(int choice) {
                int c = choice;
                if (c == 0) {
                    if (!Loadout.setIncluded(index, !on)) {
                        Game.scene().addToFront(new WndMessage(Messages.get(WndLoadoutPack.class, "box_full", Loadout.MAX_ITEMS)));
                        return;
                    }
                    notifyChanged();
                    WndLoadoutPack.this.refresh();
                    return;
                }
                if (stack) {
                    if (c == 1) {
                        WndLoadoutPack.this.pickAmount(index, item);
                        return;
                    }
                    c--;
                }
                if (c == 1) {
                    if (Loadout.refund(index) == null) {
                        Game.scene().addToFront(new WndMessage(Messages.get(WndLoadoutPack.class, "failed")));
                        return;
                    }
                    Sample.INSTANCE.play(Assets.Sounds.GOLD);
                    notifyChanged();
                    WndLoadoutPack.this.refresh();
                } else {
                    Game.scene().addToFront(new WndInfoItem(item));
                }
            }
        });
    }

    private void pickAmount(final int index, Item item) {
        final BigInteger q = item.quantity();
        final BigInteger half = q.shiftRight(1).max(BigInteger.ONE);
        Game.scene().addToFront(new WndOptions(new ItemSprite(item), Messages.titleCase(item.title()),
                Messages.get(this, "amount_body", Big.fmt(q)),
                Messages.get(this, "amount_one"),
                Messages.get(this, "amount_half", Big.fmt(half)),
                Messages.get(this, "amount_all")) {
            @Override
            protected void onSelect(int choice) {
                Loadout.setTake(index, choice == 0 ? BigInteger.ONE : choice == 1 ? half : BigInteger.ZERO);
                if (!Loadout.isIncluded(index)) Loadout.setIncluded(index, true);
                notifyChanged();
                WndLoadoutPack.this.refresh();
            }
        });
    }

    private void build() {
        if (isDestroyed()) return;
        final ArrayList<Item> list = Loadout.pack();
        BigInteger worth = BigInteger.ZERO;
        for (BigInteger c : Loadout.paidList()) worth = worth.add(c);
        status.text(Messages.get(this, "status", list.size(), Big.fmt(worth))
                + "\n" + Messages.get(this, "in_box", Loadout.includedCount(), Loadout.MAX_ITEMS));
        final ArrayList<Boolean> flags = Loadout.included();
        empty.visible = list.isEmpty();
        float scrollY = content.camera != null ? content.camera.scroll.y : 0;
        ListRefresh.clear(content);
        grid = ItemGrid.fill(content, WIDTH, list, new ItemGrid.Listener() {
            @Override
            public void onTap(int index, Item item) {
                tap(index, item);
            }

            @Override
            public int state(int index, Item item) {
                return index < flags.size() && flags.get(index) ? ItemGrid.MARKED : ItemGrid.DIMMED;
            }
        });
        content.setSize(WIDTH, grid.height);
        pane.setSize(WIDTH, listH);
        pane.scrollTo(0, scrollY);
    }
}
