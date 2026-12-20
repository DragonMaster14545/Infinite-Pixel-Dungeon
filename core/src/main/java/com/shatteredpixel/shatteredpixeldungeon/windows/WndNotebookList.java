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
import com.shatteredpixel.shatteredpixeldungeon.utils.Folders;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;
import java.util.ArrayList;

public class WndNotebookList extends Window {

    private static final int WIDTH = 140;
    private static final int GAP = 2;
    private static final int BTN_H = 16;
    private static final int ROW_H = 14;

    private static String lastFolder = "";

    private final Notebook nb;
    private final ScrollPane pane;
    private final Component content;
    private final RenderedTextBlock count;
    private final float listH;
    private final RedButton moveBtn;
    private final RedButton upBtn;
    private String cur;
    private boolean moveMode = false;

    private final ArrayList<String> rowFolders = new ArrayList<>();
    private final ArrayList<Notebook.Note> rowNotes = new ArrayList<>();

    public WndNotebookList(final Notebook nb) {
        super();
        this.nb = nb;
        cur = Folders.exists(nb.allFolders(), lastFolder) ? lastFolder : "";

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

        float maxList = PixelScene.uiCamera.height - 60 - y - 2 * BTN_H - GAP - chrome.marginVer();
        listH = Math.max(ROW_H * 4, Math.min(ROW_H * 12, maxList));
        resize(WIDTH, (int) Math.ceil(y + listH + GAP + 2 * BTN_H + GAP));

        pane = new ScrollPane(new Component()) {
            @Override
            public void onClick(float x, float yy) {
                if (x < 0 || x > WIDTH || yy < 0) return;
                int index = (int) (yy / ROW_H);
                if (index < 0) return;
                if (index < rowFolders.size()) {
                    String f = rowFolders.get(index);
                    if (moveMode) {
                        moveFolderPick(f);
                    } else {
                        cur = f;
                        lastFolder = cur;
                        refresh();
                    }
                    return;
                }
                index -= rowFolders.size();
                if (index < rowNotes.size()) {
                    Notebook.Note note = rowNotes.get(index);
                    if (moveMode) {
                        moveNotePick(note);
                    } else {
                        GameScene.show(new WndNoteView(nb, note, new Runnable() {
                            @Override
                            public void run() {
                                refresh();
                            }
                        }));
                    }
                }
            }
        };
        add(pane);
        pane.setRect(0, y, WIDTH, listH);
        content = pane.content();
        y += listH + GAP;

        float third = (WIDTH - 2 * GAP) / 3f;
        RedButton add = new RedButton(Messages.get(this, "new_note")) {
            @Override
            public void onClick() {
                WndNotebookMenu.newNoteIn(nb, cur, new Runnable() {
                    @Override
                    public void run() {
                        refresh();
                    }
                });
            }
        };
        add.enable(!nb.signed);
        add.setRect(0, y, third, BTN_H);
        add(add);

        RedButton folderBtn = new RedButton(Messages.get(this, "folders"), 7) {
            @Override
            public void onClick() {
                WndFolderMenu.show(nb, cur, new WndFolderMenu.Callback() {
                    @Override
                    public void onDone(String newCurrent) {
                        cur = newCurrent;
                        lastFolder = cur;
                        refresh();
                    }
                });
            }
        };
        folderBtn.setRect(third + GAP, y, third, BTN_H);
        add(folderBtn);

        moveBtn = new RedButton("", 7) {
            @Override
            public void onClick() {
                if (nb.signed) return;
                moveMode = !moveMode;
                refresh();
            }
        };
        moveBtn.setRect((third + GAP) * 2, y, third, BTN_H);
        add(moveBtn);
        y += BTN_H + GAP;

        float half = (WIDTH - GAP) / 2f;
        upBtn = new RedButton(Messages.get(this, "up"), 7) {
            @Override
            public void onClick() {
                if (cur.isEmpty()) return;
                cur = Folders.parent(cur);
                lastFolder = cur;
                refresh();
            }
        };
        upBtn.setRect(0, y, half, BTN_H);
        add(upBtn);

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

    private void moveNotePick(final Notebook.Note note) {
        GameScene.show(new WndFolderPick(Messages.get(this, "move_note"), nb.allFolders(), note.folder, null, new WndFolderPick.Callback() {
            @Override
            public void onPick(String path) {
                note.folder = path;
                refresh();
            }
        }));
    }

    private void moveFolderPick(final String f) {
        GameScene.show(new WndFolderPick(Messages.get(this, "move_folder"), nb.allFolders(), Folders.parent(f), f, new WndFolderPick.Callback() {
            @Override
            public void onPick(String path) {
                WndFolderMenu.moveFolder(nb, f, path, new WndFolderMenu.Callback() {
                    @Override
                    public void onDone(String newCurrent) {
                        refresh();
                    }
                });
            }
        }));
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
        if (!Folders.exists(nb.allFolders(), cur) && !cur.isEmpty()) cur = "";
        rowFolders.clear();
        rowNotes.clear();
        rowFolders.addAll(Folders.children(nb.allFolders(), cur));
        for (Notebook.Note n : nb.notes) {
            if ((n.folder == null ? "" : n.folder).equals(cur)) rowNotes.add(n);
        }
        count.text(Messages.get(this, "count", nb.notes.size()) + "  " + Folders.label(cur));
        moveBtn.text(Messages.get(this, moveMode ? "move_on" : "move_off"));
        moveBtn.enable(!nb.signed);
        upBtn.enable(!cur.isEmpty());
        float scrollY = content.camera != null ? content.camera.scroll.y : 0;
        ListRefresh.clear(content);
        float cy = 0;
        if (rowFolders.isEmpty() && rowNotes.isEmpty()) {
            RenderedTextBlock empty = PixelScene.renderTextBlock(Messages.get(this, "empty"), 6);
            empty.maxWidth(WIDTH);
            empty.hardlight(0x808080);
            empty.setPos(0, 2);
            content.add(empty);
            cy = empty.height() + 4;
        }
        int row = 0;
        for (String f : rowFolders) {
            ColorBlock bg = new ColorBlock(WIDTH, ROW_H - 1, moveMode ? 0x99524A1A : 0x99404A52);
            bg.x = 0;
            bg.y = row * ROW_H;
            content.add(bg);
            RenderedTextBlock label = PixelScene.renderTextBlock("[+] " + Folders.leaf(f) + " (" + nb.countIn(f) + ")", 6);
            label.maxWidth(WIDTH - 4);
            label.setPos(2, row * ROW_H + (ROW_H - 1 - label.height()) / 2f);
            content.add(label);
            row++;
        }
        for (int i = 0; i < rowNotes.size(); i++) {
            Notebook.Note n = rowNotes.get(i);
            ColorBlock bg = new ColorBlock(WIDTH, ROW_H - 1, moveMode ? 0x99524A1A : 0x9953564D);
            bg.x = 0;
            bg.y = row * ROW_H;
            content.add(bg);
            String t = n.title.length() > 26 ? n.title.substring(0, 25) + "..." : n.title;
            RenderedTextBlock label = PixelScene.renderTextBlock((n.encrypted() ? "[E] " : "") + (i + 1) + ". " + t, 6);
            label.maxWidth(WIDTH - 4);
            label.setPos(2, row * ROW_H + (ROW_H - 1 - label.height()) / 2f);
            content.add(label);
            row++;
        }
        cy = Math.max(cy, row * ROW_H);
        content.setSize(WIDTH, cy);
        pane.setSize(WIDTH, listH);
        pane.scrollTo(0, scrollY);
    }
}
