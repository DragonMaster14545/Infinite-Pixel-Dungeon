package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Notebook;
import com.shatteredpixel.shatteredpixeldungeon.items.NotebookEncryption;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

public class WndNotebookMenu extends WndOptions {

    private final Notebook nb;

    private static ArrayList<String> ids(Notebook nb) {
        ArrayList<String> ids = new ArrayList<>();
        if (nb.signed) {
            if (nb.locked) ids.add("close");
            ids.add("cancel");
            return ids;
        }
        ids.add("new");
        if (!nb.notes.isEmpty() && !nb.notes.get(nb.notes.size() - 1).encrypted()) ids.add("edit_last");
        if (nb.locked) {
            ids.add("close");
            ids.add("unlock");
        } else {
            ids.add("lock");
        }
        ids.add("sign");
        ids.add("cancel");
        return ids;
    }

    private static String[] labels(Notebook nb) {
        ArrayList<String> ids = ids(nb);
        String[] out = new String[ids.size()];
        for (int i = 0; i < out.length; i++) out[i] = Messages.get(WndNotebookMenu.class, "opt_" + ids.get(i));
        return out;
    }

    public WndNotebookMenu(Notebook nb) {
        super(new ItemSprite(nb), Messages.titleCase(nb.name()), Messages.get(WndNotebookMenu.class, nb.signed ? "body_signed" : "body", nb.signed ? nb.signer : nb.notes.size()), labels(nb));
        this.nb = nb;
    }

    @Override
    protected void onSelect(int index) {
        ArrayList<String> ids = ids(nb);
        if (index < 0 || index >= ids.size()) return;
        String id = ids.get(index);
        final Runnable noop = new Runnable() {
            @Override
            public void run() {
            }
        };
        switch (id) {
            case "sign":
                GameScene.show(new WndOptions(Messages.get(WndNotebookMenu.class, "sign_title"),
                        Messages.get(WndNotebookMenu.class, "sign_body"),
                        Messages.get(WndNotebookMenu.class, "sign_yes"), Messages.get(WndNotebookMenu.class, "opt_cancel")) {
                    @Override
                    protected void onSelect(int i) {
                        if (i == 0) {
                            nb.sign(Dungeon.hero != null ? Dungeon.hero.name() : "");
                            GLog.p(Messages.get(WndNotebookMenu.class, "signed"));
                        }
                    }
                });
                break;
            case "new":
                pendingFolder = "";
                newNote(nb, noop);
                break;
            case "edit_last":
                editNote(nb, nb.notes.get(nb.notes.size() - 1), noop);
                break;
            case "lock":
                GameScene.show(new WndTextInput(Messages.get(WndNotebookMenu.class, "lock_title"),
                        Messages.get(WndNotebookMenu.class, "lock_body"), "", 200, false,
                        Messages.get(WndNotebookMenu.class, "lock_ok"), Messages.get(WndNotebookMenu.class, "opt_cancel")) {
                    @Override
                    public void onSelect(boolean positive, String text) {
                        if (positive && !text.isEmpty()) {
                            nb.lock(text);
                            GLog.p(Messages.get(WndNotebookMenu.class, "locked"));
                        }
                    }
                });
                break;
            case "unlock":
                nb.removeLock();
                GLog.p(Messages.get(WndNotebookMenu.class, "unlocked"));
                break;
            case "close":
                nb.closeSession();
                GLog.p(Messages.get(WndNotebookMenu.class, "closed"));
                break;
            default:
                break;
        }
    }

    private static String pendingFolder = "";

    public static void newNoteIn(final Notebook nb, String folder, final Runnable done) {
        pendingFolder = folder == null ? "" : folder;
        newNote(nb, done);
    }

    public static void newNote(final Notebook nb, final Runnable done) {
        if (nb.signed) return;
        askTitle(nb, null, "", done);
    }

    public static void editNote(final Notebook nb, final Notebook.Note note, final Runnable done) {
        if (nb.signed) return;
        askTitle(nb, note, note.title, done);
    }

    private static void askTitle(final Notebook nb, final Notebook.Note note, String initial, final Runnable done) {
        GameScene.show(new WndTextInput(Messages.get(WndNotebookMenu.class, "title_prompt"), null, initial, 350, false,
                Messages.get(WndNotebookMenu.class, "next"), Messages.get(WndNotebookMenu.class, "opt_cancel")) {
            @Override
            public void onSelect(boolean positive, String text) {
                if (!positive) return;
                String t = text.trim();
                if (t.isEmpty()) t = Messages.get(WndNotebookMenu.class, "untitled");
                askBody(nb, note, t, done);
            }
        });
    }

    private static void askBody(final Notebook nb, final Notebook.Note note, final String title, final Runnable done) {
        String initial = note == null ? "" : note.text;
        GameScene.show(new WndTextInput(title, null, initial, Notebook.MAX_LEN, true,
                Messages.get(WndNotebookMenu.class, "save"), Messages.get(WndNotebookMenu.class, "opt_cancel")) {
            @Override
            public void onSelect(boolean positive, String text) {
                if (!positive) return;
                if (note == null) {
                    Notebook.Note n = new Notebook.Note();
                    n.title = title;
                    n.text = text;
                    n.author = Dungeon.hero != null ? Dungeon.hero.name() : "";
                    n.time = System.currentTimeMillis();
                    n.folder = pendingFolder;
                    nb.notes.add(n);
                } else {
                    note.title = title;
                    note.text = text;
                    note.time = System.currentTimeMillis();
                }
                GLog.p(Messages.get(WndNotebookMenu.class, "saved"));
                done.run();
            }
        });
    }

    public static void askPass(String titleKey, final PassCall call) {
        GameScene.show(new WndTextInput(Messages.get(WndNotebookMenu.class, titleKey),
                Messages.get(WndNotebookMenu.class, "pass_body"), "", 200, false,
                Messages.get(WndNotebookMenu.class, "ok"), Messages.get(WndNotebookMenu.class, "opt_cancel")) {
            @Override
            public void onSelect(boolean positive, String text) {
                if (positive && !text.isEmpty()) call.pass(text);
            }
        });
    }

    public interface PassCall {
        void pass(String password);
    }

    static String encrypt(String text, String pass) {
        return NotebookEncryption.encrypt(text, pass);
    }
}
