package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.items.Notebook;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ListRefresh;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;

public class WndNotebookList extends Window {

    private static final int WIDTH = 140;
    private static final int GAP = 2;
    private static final int BTN_H = 16;
    private static final int ROW_H = 14;

    private final Notebook nb;
    private final ScrollPane pane;
    private final Component content;
    private final RenderedTextBlock count;
    private final float listH;

    public WndNotebookList(final Notebook nb) {
        super();
        this.nb = nb;

        float y = 0;
        RenderedTextBlock title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
        title.hardlight(TITLE_COLOR);
        title.maxWidth(WIDTH);
        title.setPos(0, y);
        add(title);
        y += title.height() + GAP;

        count = PixelScene.renderTextBlock("", 6);
        count.maxWidth(WIDTH);
        count.setPos(0, y);
        add(count);
        y += 9 + GAP;

        float maxList = PixelScene.uiCamera.height - 60 - y - BTN_H - chrome.marginVer();
        listH = Math.max(ROW_H * 4, Math.min(ROW_H * 12, maxList));
        resize(WIDTH, (int) Math.ceil(y + listH + GAP + BTN_H));

        pane = new ScrollPane(new Component()) {
            @Override
            public void onClick(float x, float yy) {
                if (x < 0 || x > WIDTH || yy < 0) return;
                int index = (int) (yy / ROW_H);
                if (index >= 0 && index < nb.notes.size()) {
                    GameScene.show(new WndNoteView(nb, nb.notes.get(index), new Runnable() {
                        @Override
                        public void run() {
                            refresh();
                        }
                    }));
                }
            }
        };
        add(pane);
        pane.setRect(0, y, WIDTH, listH);
        content = pane.content();
        y += listH + GAP;

        float half = (WIDTH - GAP) / 2f;
        RedButton add = new RedButton(Messages.get(this, "new_note")) {
            @Override
            public void onClick() {
                WndNotebookMenu.newNote(nb, new Runnable() {
                    @Override
                    public void run() {
                        refresh();
                    }
                });
            }
        };
        add.enable(!nb.signed);
        add.setRect(0, y, half, BTN_H);
        add(add);

        RedButton back = new RedButton(Messages.get(this, "back")) {
            @Override
            public void onClick() {
                WndNotebookList.this.hide();
            }
        };
        back.setRect(half + GAP, y, half, BTN_H);
        add(back);

        refresh();
    }

    private void refresh() {
        ListRefresh.defer(this, new Runnable() {
            @Override
            public void run() {
                build();
            }
        });
    }

    private void build() {
        if (isDestroyed()) return;
        count.text(Messages.get(this, "count", nb.notes.size()));
        float scrollY = content.camera != null ? content.camera.scroll.y : 0;
        ListRefresh.clear(content);
        float cy = 0;
        if (nb.notes.isEmpty()) {
            RenderedTextBlock empty = PixelScene.renderTextBlock(Messages.get(this, "empty"), 6);
            empty.maxWidth(WIDTH);
            empty.hardlight(0x808080);
            empty.setPos(0, 2);
            content.add(empty);
            cy = empty.height() + 4;
        }
        for (int i = 0; i < nb.notes.size(); i++) {
            Notebook.Note n = nb.notes.get(i);
            ColorBlock bg = new ColorBlock(WIDTH, ROW_H - 1, 0x9953564D);
            bg.x = 0;
            bg.y = i * ROW_H;
            content.add(bg);
            String t = n.title.length() > 26 ? n.title.substring(0, 25) + "..." : n.title;
            RenderedTextBlock label = PixelScene.renderTextBlock((n.encrypted() ? "[E] " : "") + (i + 1) + ". " + t, 6);
            label.maxWidth(WIDTH - 4);
            label.setPos(2, i * ROW_H + (ROW_H - 1 - label.height()) / 2f);
            content.add(label);
            cy = (i + 1) * ROW_H;
        }
        content.setSize(WIDTH, cy);
        pane.setSize(WIDTH, listH);
        pane.scrollTo(0, scrollY);
    }
}
