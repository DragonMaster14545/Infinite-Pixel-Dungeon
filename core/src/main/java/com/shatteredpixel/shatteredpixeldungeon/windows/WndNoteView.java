package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.items.Notebook;
import com.shatteredpixel.shatteredpixeldungeon.items.NotebookEncryption;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.ui.Component;

import java.text.SimpleDateFormat;
import java.util.Date;

public class WndNoteView extends Window {

    private static final int WIDTH = 140;
    private static final int GAP = 2;
    private static final int BTN_H = 16;

    public WndNoteView(final Notebook nb, final Notebook.Note note, final Runnable changed) {
        this(nb, note, changed, null);
    }

    public WndNoteView(final Notebook nb, final Notebook.Note note, final Runnable changed, final String plain) {
        super();

        float y = 0;
        RenderedTextBlock title = PixelScene.renderTextBlock(note.title, 9);
        title.hardlight(TITLE_COLOR);
        title.maxWidth(WIDTH);
        title.setPos(0, y);
        add(title);
        y += title.height() + GAP;

        String meta = "";
        if (note.author != null && !note.author.isEmpty()) meta += note.author;
        if (note.time > 0) meta += (meta.isEmpty() ? "" : ", ") + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date(note.time));
        if (!meta.isEmpty()) {
            RenderedTextBlock m = PixelScene.renderTextBlock(meta, 5);
            m.hardlight(0x888888);
            m.maxWidth(WIDTH);
            m.setPos(0, y);
            add(m);
            y += m.height() + GAP;
        }

        String body = plain != null ? plain : (note.encrypted() ? Messages.get(WndNoteView.class, "encrypted") : note.text);
        Component box = new Component();
        RenderedTextBlock text = PixelScene.renderTextBlock(body.isEmpty() ? Messages.get(WndNoteView.class, "blank") : body, 6);
        text.maxWidth(WIDTH);
        text.setPos(0, 0);
        box.add(text);
        box.setSize(WIDTH, text.height());

        float maxText = PixelScene.uiCamera.height - 60 - y - 2 * BTN_H - GAP * 2 - chrome.marginVer();
        float textH = Math.max(24, Math.min(text.height(), maxText));
        ScrollPane pane = new ScrollPane(box);
        add(pane);
        final float paneY = y;
        pane.setRect(0, paneY, WIDTH, textH);
        y += textH + GAP;

        float half = (WIDTH - GAP) / 2f;
        if (plain != null) {
            if (nb.signed) {
                RedButton close = new RedButton(Messages.get(WndNoteView.class, "back")) {
                    @Override
                    public void onClick() {
                        hide();
                    }
                };
                close.setRect(0, y, WIDTH, BTN_H);
                add(close);
                resize(WIDTH, (int) Math.ceil(y + BTN_H));
                pane.setRect(0, paneY, WIDTH, textH);
                return;
            }
            RedButton remove = new RedButton(Messages.get(WndNoteView.class, "remove_enc")) {
                @Override
                public void onClick() {
                    note.text = plain;
                    note.cipher = "";
                    hide();
                    changed.run();
                }
            };
            remove.setRect(0, y, half, BTN_H);
            add(remove);
            RedButton back = new RedButton(Messages.get(WndNoteView.class, "back")) {
                @Override
                public void onClick() {
                    hide();
                }
            };
            back.setRect(half + GAP, y, half, BTN_H);
            add(back);
            resize(WIDTH, (int) Math.ceil(y + BTN_H));
            pane.setRect(0, paneY, WIDTH, textH);
            return;
        }

        RedButton edit = new RedButton(Messages.get(WndNoteView.class, "edit")) {
            @Override
            public void onClick() {
                hide();
                WndNotebookMenu.editNote(nb, note, changed);
            }
        };
        edit.enable(!note.encrypted() && !nb.signed);
        edit.setRect(0, y, half, BTN_H);
        add(edit);

        RedButton enc = new RedButton(Messages.get(WndNoteView.class, note.encrypted() ? "decrypt" : "encrypt")) {
            @Override
            public void onClick() {
                if (note.encrypted()) {
                    WndNotebookMenu.askPass("pass_read", new WndNotebookMenu.PassCall() {
                        @Override
                        public void pass(String password) {
                            String p = NotebookEncryption.decrypt(note.cipher, password);
                            if (p == null) {
                                GLog.w(Messages.get(Notebook.class, "wrong_pass"));
                            } else {
                                hide();
                                GameScene.show(new WndNoteView(nb, note, changed, p));
                            }
                        }
                    });
                } else {
                    WndNotebookMenu.askPass("pass_set", new WndNotebookMenu.PassCall() {
                        @Override
                        public void pass(String password) {
                            note.cipher = NotebookEncryption.encrypt(note.text, password);
                            note.text = "";
                            GLog.p(Messages.get(WndNoteView.class, "encrypted_done"));
                            hide();
                            changed.run();
                        }
                    });
                }
            }
        };
        enc.enable(!nb.signed || note.encrypted());
        enc.setRect(half + GAP, y, half, BTN_H);
        add(enc);
        y += BTN_H + GAP;

        RedButton del = new RedButton(Messages.get(WndNoteView.class, "delete")) {
            @Override
            public void onClick() {
                GameScene.show(new WndOptions(Messages.get(WndNoteView.class, "delete_title"),
                        Messages.get(WndNoteView.class, "delete_body", note.title),
                        Messages.get(WndNoteView.class, "yes"), Messages.get(WndNoteView.class, "no")) {
                    @Override
                    protected void onSelect(int index) {
                        if (index == 0) {
                            nb.notes.remove(note);
                            WndNoteView.this.hide();
                            changed.run();
                        }
                    }
                });
            }
        };
        del.enable(!nb.signed);
        del.setRect(0, y, half, BTN_H);
        add(del);

        RedButton back = new RedButton(Messages.get(WndNoteView.class, "back")) {
            @Override
            public void onClick() {
                hide();
            }
        };
        back.setRect(half + GAP, y, half, BTN_H);
        add(back);
        resize(WIDTH, (int) Math.ceil(y + BTN_H));
        pane.setRect(0, paneY, WIDTH, textH);
    }
}
